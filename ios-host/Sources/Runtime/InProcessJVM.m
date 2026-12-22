#import "InProcessJVM.h"
#import "StikDebugJIT.h"
#import "AndroidSurfaceBridge.h"
#include <dlfcn.h>
#include <stdbool.h>
#include <pthread.h>
#include <signal.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>

typedef int (*JLI_Launch_func)(
    int argc, char **argv,
    int jargc, const char **jargv,
    int appclassc, const char **appclassv,
    const char *fullversion,
    const char *dotversion,
    const char *pname,
    const char *lname,
    bool javaargs,
    bool cpwildcard,
    bool javaw,
    int ergo
);

typedef struct {
    JLI_Launch_func launchFn;
    int argc;
    char **argv;
} JVMThreadArgs;

static void startStdioCapturePipe(void) {
    static dispatch_once_t onceToken;
    dispatch_once(&onceToken, ^{
        int pipefd[2];
        if (pipe(pipefd) != 0) return;
        dup2(pipefd[1], STDOUT_FILENO);
        dup2(pipefd[1], STDERR_FILENO);
        setvbuf(stdout, NULL, _IONBF, 0);
        setvbuf(stderr, NULL, _IONBF, 0);
        int readFd = pipefd[0];
        dispatch_async(dispatch_get_global_queue(QOS_CLASS_UTILITY, 0), ^{
            char buf[512];
            ssize_t n;
            while ((n = read(readFd, buf, sizeof(buf) - 1)) > 0) {
                buf[n] = '\0';
                NSString *chunk = [NSString stringWithUTF8String:buf];
                if (!chunk) continue;
                for (NSString *line in [chunk componentsSeparatedByCharactersInSet:[NSCharacterSet newlineCharacterSet]]) {
                    NSString *trimmed = [line stringByTrimmingCharactersInSet:[NSCharacterSet whitespaceAndNewlineCharacterSet]];
                    if (trimmed.length > 0) {
                        [[FCLAndroidSurfaceView sharedSurface] appendBootLogLine:trimmed];
                    }
                }
            }
        });
    });
}

static void *jvm_thread_entry(void *ctx) {
    JVMThreadArgs *args = (JVMThreadArgs *)ctx;
    [[FCLAndroidSurfaceView sharedSurface] appendBootLogLine:@"[JVM] 重置信号处理并调用 JLI_Launch..."];

    // Match PojavLauncher iOS: reset signal handlers so HotSpot can install its own
    signal(SIGSEGV, SIG_DFL);
    signal(SIGPIPE, SIG_DFL);
    signal(SIGBUS, SIG_DFL);
    signal(SIGILL, SIG_DFL);
    signal(SIGFPE, SIG_DFL);

    int rc = args->launchFn(
        args->argc, args->argv,
        0, NULL,
        0, NULL,
        "17.0-ios",
        "17.0",
        "java",
        "openjdk",
        false,
        true,
        false,
        1
    );
    [[FCLAndroidSurfaceView sharedSurface] appendBootLogLine:[NSString stringWithFormat:@"[JVM] JLI_Launch 已退出，返回码=%d", rc]];
    for (int i = 0; i < args->argc; i++) {
        free(args->argv[i]);
    }
    free(args->argv);
    free(args);
    return NULL;
}

static NSString *locateJliDylib(NSString *javaHome) {
    NSFileManager *fm = [NSFileManager defaultManager];
    NSArray<NSString *> *candidates = @[
        [javaHome stringByAppendingPathComponent:@"lib/libjli.dylib"],
        [javaHome stringByAppendingPathComponent:@"lib/jli/libjli.dylib"],
        [javaHome stringByAppendingPathComponent:@"lib/aarch64/jli/libjli.dylib"]
    ];
    for (NSString *p in candidates) {
        if ([fm fileExistsAtPath:p]) return p;
    }
    NSString *runtimesDir = [javaHome stringByDeletingLastPathComponent];
    NSDirectoryEnumerator *en = [fm enumeratorAtPath:runtimesDir];
    NSString *rel = nil;
    while ((rel = [en nextObject])) {
        if ([[rel lastPathComponent] isEqualToString:@"libjli.dylib"]) {
            return [runtimesDir stringByAppendingPathComponent:rel];
        }
    }
    return nil;
}

@implementation FCLInProcessJVM

+ (BOOL)launchWithJavaHome:(NSString *)javaHome
                 arguments:(NSArray<NSString *> *)arguments
                     error:(NSError **)error {
    startStdioCapturePipe();
    if (!fcl_ios_prepare_jit_substrate()) {
        if (error) {
            *error = [NSError errorWithDomain:@"FCLInProcessJVM"
                                         code:2001
                                     userInfo:@{NSLocalizedDescriptionKey: @"JIT 未开启，请先通过 StikDebug 附加调试。"}];
        }
        return NO;
    }

    [[FCLAndroidSurfaceView sharedSurface] appendBootLogLine:@"[1/3] 正在定位 libjli.dylib..."];
    NSString *jliPath = locateJliDylib(javaHome);
    if (!jliPath) {
        NSString *msg = [NSString stringWithFormat:@"未在 %@ 中找到 libjli.dylib", javaHome];
        [[FCLAndroidSurfaceView sharedSurface] appendBootLogLine:msg];
        if (error) {
            *error = [NSError errorWithDomain:@"FCLInProcessJVM"
                                         code:2002
                                     userInfo:@{NSLocalizedDescriptionKey: msg}];
        }
        return NO;
    }

    NSString *resolvedHome = javaHome;
    NSRange libRange = [jliPath rangeOfString:@"/lib/"];
    if (libRange.location != NSNotFound) {
        resolvedHome = [jliPath substringToIndex:libRange.location];
    }

    setenv("JAVA_HOME", resolvedHome.UTF8String, 1);
    setenv("INTERNAL_JLI_PATH", jliPath.UTF8String, 1);
    NSString *libDir = [resolvedHome stringByAppendingPathComponent:@"lib"];
    NSString *serverDir = [libDir stringByAppendingPathComponent:@"server"];
    NSString *dyldPath = [NSString stringWithFormat:@"%@:%@", libDir, serverDir];
    setenv("DYLD_LIBRARY_PATH", dyldPath.UTF8String, 1);

    [[FCLAndroidSurfaceView sharedSurface] appendBootLogLine:[NSString stringWithFormat:@"[2/3] dlopen %@", jliPath.lastPathComponent]];
    void *jliHandle = dlopen(jliPath.UTF8String, RTLD_GLOBAL);
    if (!jliHandle) {
        NSString *msg = [NSString stringWithFormat:@"dlopen(%@) 失败: %s", jliPath, dlerror()];
        [[FCLAndroidSurfaceView sharedSurface] appendBootLogLine:msg];
        if (error) {
            *error = [NSError errorWithDomain:@"FCLInProcessJVM"
                                         code:2002
                                     userInfo:@{NSLocalizedDescriptionKey: msg}];
        }
        return NO;
    }

    JLI_Launch_func launchFn = (JLI_Launch_func)dlsym(jliHandle, "JLI_Launch");
    if (!launchFn) {
        NSString *msg = @"libjli.dylib 中缺少 JLI_Launch 符号";
        [[FCLAndroidSurfaceView sharedSurface] appendBootLogLine:msg];
        if (error) {
            *error = [NSError errorWithDomain:@"FCLInProcessJVM"
                                         code:2003
                                     userInfo:@{NSLocalizedDescriptionKey: msg}];
        }
        return NO;
    }

    // Mandatory Darwin/iOS OpenJDK 17 flags (aligned with PojavLauncher iOS)
    NSMutableArray<NSString *> *fullArgs = [NSMutableArray array];
    [fullArgs addObject:@"-XstartOnFirstThread"];
    [fullArgs addObject:@"-XX:+UnlockExperimentalVMOptions"];
    [fullArgs addObject:@"-XX:+DisablePrimordialThreadGuardPages"];
    [fullArgs addObject:@"-XX:-UseCompressedClassPointers"];
    [fullArgs addObject:[NSString stringWithFormat:@"-Djava.home=%@", resolvedHome]];
    [fullArgs addObject:@"-Djava.awt.headless=true"];
    [fullArgs addObjectsFromArray:arguments];

    NSString *javaBin = [resolvedHome stringByAppendingPathComponent:@"bin/java"];
    int argc = (int)fullArgs.count + 1;
    char **argv = calloc((size_t)argc + 1, sizeof(char *));
    argv[0] = strdup(javaBin.UTF8String);
    for (NSUInteger i = 0; i < fullArgs.count; i++) {
        argv[i + 1] = strdup(fullArgs[i].UTF8String);
    }

    JVMThreadArgs *ctx = calloc(1, sizeof(JVMThreadArgs));
    ctx->launchFn = launchFn;
    ctx->argc = argc;
    ctx->argv = argv;

    [[FCLAndroidSurfaceView sharedSurface] appendBootLogLine:@"[3/3] 启动 JVM 线程..."];
    pthread_t thread;
    pthread_attr_t attr;
    pthread_attr_init(&attr);
    pthread_attr_setstacksize(&attr, 8 * 1024 * 1024);
    int rc = pthread_create(&thread, &attr, jvm_thread_entry, ctx);
    pthread_attr_destroy(&attr);

    if (rc != 0) {
        if (error) {
            *error = [NSError errorWithDomain:@"FCLInProcessJVM"
                                         code:2004
                                     userInfo:@{NSLocalizedDescriptionKey: @"无法创建 JVM pthread"}];
        }
        return NO;
    }
    pthread_detach(thread);
    return YES;
}

@end
