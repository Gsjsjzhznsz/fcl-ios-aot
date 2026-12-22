#import "InProcessJVM.h"
#import "StikDebugJIT.h"
#include <dlfcn.h>
#include <stdbool.h>
#include <pthread.h>
#include <stdlib.h>
#include <string.h>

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

static void *jvm_thread_entry(void *ctx) {
    JVMThreadArgs *args = (JVMThreadArgs *)ctx;
    int rc = args->launchFn(
        args->argc, args->argv,
        0, NULL,
        0, NULL,
        "17.0-ios",
        "17.0",
        "java",
        "java",
        false, false, false, 0
    );
    NSLog(@"[InProcessJVM] JLI_Launch exited with code %d", rc);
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
    // Fallback: recursive scan inside java_runtimes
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
    if (!fcl_ios_prepare_jit_substrate()) {
        if (error) {
            *error = [NSError errorWithDomain:@"FCLInProcessJVM"
                                         code:2001
                                     userInfo:@{NSLocalizedDescriptionKey: @"JIT 未开启，请先通过 StikDebug 附加调试。"}];
        }
        return NO;
    }

    NSString *jliPath = locateJliDylib(javaHome);
    if (!jliPath) {
        NSString *msg = [NSString stringWithFormat:@"未在 %@ 中找到 libjli.dylib", javaHome];
        if (error) {
            *error = [NSError errorWithDomain:@"FCLInProcessJVM"
                                         code:2002
                                     userInfo:@{NSLocalizedDescriptionKey: msg}];
        }
        return NO;
    }

    // Derive real JAVA_HOME from located libjli.dylib
    NSString *resolvedHome = javaHome;
    NSRange libRange = [jliPath rangeOfString:@"/lib/"];
    if (libRange.location != NSNotFound) {
        resolvedHome = [jliPath substringToIndex:libRange.location];
    }

    void *jliHandle = dlopen(jliPath.UTF8String, RTLD_NOW | RTLD_GLOBAL);
    if (!jliHandle) {
        NSString *msg = [NSString stringWithFormat:@"dlopen(%@) 失败: %s", jliPath, dlerror()];
        if (error) {
            *error = [NSError errorWithDomain:@"FCLInProcessJVM"
                                         code:2002
                                     userInfo:@{NSLocalizedDescriptionKey: msg}];
        }
        return NO;
    }

    JLI_Launch_func launchFn = (JLI_Launch_func)dlsym(jliHandle, "JLI_Launch");
    if (!launchFn) {
        if (error) {
            *error = [NSError errorWithDomain:@"FCLInProcessJVM"
                                         code:2003
                                     userInfo:@{NSLocalizedDescriptionKey: @"libjli.dylib 中缺少 JLI_Launch 符号"}];
        }
        return NO;
    }

    setenv("JAVA_HOME", resolvedHome.UTF8String, 1);

    int argc = (int)arguments.count + 1;
    char **argv = calloc((size_t)argc + 1, sizeof(char *));
    argv[0] = strdup("java");
    for (NSUInteger i = 0; i < arguments.count; i++) {
        argv[i + 1] = strdup(arguments[i].UTF8String);
    }

    JVMThreadArgs *ctx = calloc(1, sizeof(JVMThreadArgs));
    ctx->launchFn = launchFn;
    ctx->argc = argc;
    ctx->argv = argv;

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
