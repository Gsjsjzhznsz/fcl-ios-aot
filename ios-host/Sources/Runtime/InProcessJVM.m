#import "InProcessJVM.h"
#import "StikDebugJIT.h"
#import "AndroidSurfaceBridge.h"
#include <dirent.h>
#include <dlfcn.h>
#include <jni.h>
#include <limits.h>
#include <mach/mach.h>
#include <pthread.h>
#include <signal.h>
#include <stdbool.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/mman.h>
#include <unistd.h>

typedef jint (*JNI_CreateJavaVM_func)(JavaVM **pvm, void **penv, void *args);

typedef struct {
    JNI_CreateJavaVM_func createVmFn;
    int optionCount;
    char **options;
    char *mainClass;
} JVMCreateArgs;

static BOOL detectDeviceHasTXM(void) {
    if (@available(iOS 26.0, *)) {
        DIR *d = opendir("/private/preboot");
        if (!d) {
            NSUInteger (*mgGetSInt64)(NSString *) = dlsym(RTLD_DEFAULT, "MGGetSInt64Answer");
            if (mgGetSInt64) {
                NSUInteger chipID = mgGetSInt64(@"ChipID");
                switch (chipID) {
                    case 0x8020: // A12
                    case 0x8027: // A12X/Z
                        return NO;
                    case 0x8030: // A13
                    case 0x8101: // A14
                    case 0x8103: // M1
                        if (@available(iOS 27.0, *)) return YES;
                        return NO;
                    default:
                        return YES;
                }
            }
            return YES;
        }
        struct dirent *dir;
        char txmPath[PATH_MAX] = {0};
        while ((dir = readdir(d)) != NULL) {
            if (strlen(dir->d_name) == 96) {
                snprintf(txmPath, sizeof(txmPath),
                         "/private/preboot/%s/usr/standalone/firmware/FUD/Ap,TrustedExecutionMonitor.img4",
                         dir->d_name);
                break;
            }
        }
        closedir(d);
        if (txmPath[0] != '\0') {
            return access(txmPath, F_OK) == 0;
        }
        return YES;
    }
    return NO;
}

// Exported symbol queried by AngelAuraMC OpenJDK 17.0.20 libjvm.dylib via dlsym(RTLD_DEFAULT, "DeviceHasTXM")
// so that MirrorMappedCodeCache invokes BreakGetJITMapping (brk #0x69) instead of raw mmap(PROT_READ|PROT_EXEC).
__attribute__((visibility("default"), used))
BOOL DeviceHasTXM(void) {
    static BOOL cached = NO;
    static dispatch_once_t onceToken;
    dispatch_once(&onceToken, ^{
        cached = detectDeviceHasTXM();
    });
    return cached;
}

#if defined(__arm64__)
__attribute__((noinline, optnone, naked))
static void *JIT26CreateRegionLegacy(size_t len) {
    __asm__ volatile(
        "brk #0x69\n"
        "ret\n"
    );
}

__attribute__((noinline, optnone, naked))
static void BreakSendJITScript(const char *script, size_t len) {
    __asm__ volatile(
        "mov x16, #2\n"
        "brk #0xf00d\n"
        "ret\n"
    );
}

__attribute__((noinline, optnone, naked))
static void JIT26SetDetachAfterFirstBr(BOOL value) {
    __asm__ volatile(
        "mov x16, #3\n"
        "brk #0xf00d\n"
        "ret\n"
    );
}
#endif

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

static BOOL prepareTXMJITIfNeeded(NSError **error) {
    BOOL hasTXM = DeviceHasTXM();
    if (@available(iOS 26.0, *)) {
        setenv("XNU_HAS_TXM", hasTXM ? "1" : "0", 1);
#if defined(__arm64__)
        if (!hasTXM) {
            return YES;
        }
        NSString *bundlePath = [[NSBundle mainBundle] bundlePath];
        NSString *universalScriptPath = [bundlePath stringByAppendingPathComponent:@"UniversalJIT26.js"];
        NSString *extensionScriptPath = [bundlePath stringByAppendingPathComponent:@"UniversalJIT26Extension.js"];
        NSString *lcAppInfoPath = [bundlePath stringByAppendingPathComponent:@"LCAppInfo.plist"];

        // In LiveContainer, automatically install UniversalJIT26.js into LCAppInfo.plist if not yet set
        if ([[NSFileManager defaultManager] fileExistsAtPath:lcAppInfoPath] &&
            [[NSFileManager defaultManager] fileExistsAtPath:universalScriptPath]) {
            NSMutableDictionary *lcAppInfo = [NSMutableDictionary dictionaryWithContentsOfFile:lcAppInfoPath];
            NSData *scriptData = [NSData dataWithContentsOfFile:universalScriptPath];
            NSString *expectedB64 = [scriptData base64EncodedStringWithOptions:0];
            NSString *currentB64 = lcAppInfo[@"jitLaunchScriptJs"];
            if (lcAppInfo && expectedB64.length > 0 && ![currentB64 isEqualToString:expectedB64]) {
                lcAppInfo[@"jitLaunchScriptJs"] = expectedB64;
                if ([lcAppInfo writeToFile:lcAppInfoPath atomically:YES]) {
                    NSString *msg = @"已自动将 iOS 26/27 TXM UniversalJIT26.js 写入 LiveContainer (LCAppInfo.plist)。请完全关闭并重新启动 FCLiOS 以使 TXM JIT 脚本生效。";
                    [[FCLAndroidSurfaceView sharedSurface] appendBootLogLine:msg];
                    if (error) {
                        *error = [NSError errorWithDomain:@"FCLInProcessJVM"
                                                     code:2026
                                                 userInfo:@{NSLocalizedDescriptionKey: msg}];
                    }
                    return NO;
                }
            }
        }

        // Probe UniversalJIT26 debugger script via brk #0x69
        if (getppid() != 1) {
            [[FCLAndroidSurfaceView sharedSurface] appendBootLogLine:@"[TXM] 正在与 StikDebug UniversalJIT26 握手 (XNU_HAS_TXM=1)..."];
            void *probe = JIT26CreateRegionLegacy((size_t)getpagesize());
            if ((uint32_t)(uintptr_t)probe == 0x690000E0) {
                NSString *extScript = [NSString stringWithContentsOfFile:extensionScriptPath
                                                                encoding:NSUTF8StringEncoding
                                                                   error:nil];
                if (extScript.length > 0) {
                    BreakSendJITScript(extScript.UTF8String, (size_t)extScript.length);
                    // Keep debugger attached for all brk #0x69 / #0xf00d calls during CodeCache allocation
                    JIT26SetDetachAfterFirstBr(NO);
                    [[FCLAndroidSurfaceView sharedSurface] appendBootLogLine:@"[TXM] UniversalJIT26 扩展脚本已注入 (DeviceHasTXM=1)"];
                } else {
                    [[FCLAndroidSurfaceView sharedSurface] appendBootLogLine:@"[TXM] 警告: 缺少 UniversalJIT26Extension.js"];
                }
                // Let HotSpot handle EXC_BAD_ACCESS and all non-breakpoint exceptions directly without debugger stalls
                task_set_exception_ports(mach_task_self(), EXC_MASK_BAD_ACCESS, 0, EXCEPTION_DEFAULT, MACHINE_THREAD_STATE);
                task_set_exception_ports(mach_task_self(), EXC_MASK_ALL & ~EXC_MASK_BREAKPOINT, 0, EXCEPTION_DEFAULT, THREAD_STATE_NONE);
            } else {
                if (probe && probe != MAP_FAILED) {
                    munmap(probe, (size_t)getpagesize());
                }
                NSString *msg = @"未检测到 StikDebug UniversalJIT26 脚本。请在 StikDebug 中为 FCLiOS / LiveContainer 指定 UniversalJIT26.js (或 Amethyst-MeloNX.js) 后重启。";
                [[FCLAndroidSurfaceView sharedSurface] appendBootLogLine:msg];
                if (error) {
                    *error = [NSError errorWithDomain:@"FCLInProcessJVM"
                                                 code:2027
                                             userInfo:@{NSLocalizedDescriptionKey: msg}];
                }
                return NO;
            }
        } else {
            // Detached debugger on iOS 26/27 TXM cannot allocate mirrored JIT regions
            NSString *msg = @"iOS 26/27 TXM 设备需要通过 StikDebug (带 UniversalJIT26 脚本) 保持调试器附加启动。";
            [[FCLAndroidSurfaceView sharedSurface] appendBootLogLine:msg];
            if (error) {
                *error = [NSError errorWithDomain:@"FCLInProcessJVM"
                                             code:2028
                                         userInfo:@{NSLocalizedDescriptionKey: msg}];
            }
            return NO;
        }
#endif
    }
    return YES;
}

static void *jvm_thread_entry(void *ctx) {
    JVMCreateArgs *args = (JVMCreateArgs *)ctx;
    [[FCLAndroidSurfaceView sharedSurface] appendBootLogLine:@"[JVM] 重置信号处理并调用 JNI_CreateJavaVM..."];

    signal(SIGSEGV, SIG_DFL);
    signal(SIGPIPE, SIG_DFL);
    signal(SIGBUS, SIG_DFL);
    signal(SIGILL, SIG_DFL);
    signal(SIGFPE, SIG_DFL);

    JavaVMOption *vmOptions = calloc((size_t)args->optionCount, sizeof(JavaVMOption));
    for (int i = 0; i < args->optionCount; i++) {
        vmOptions[i].optionString = args->options[i];
    }

    JavaVMInitArgs vmInitArgs;
    memset(&vmInitArgs, 0, sizeof(vmInitArgs));
    vmInitArgs.version = JNI_VERSION_1_8;
    vmInitArgs.nOptions = args->optionCount;
    vmInitArgs.options = vmOptions;
    vmInitArgs.ignoreUnrecognized = JNI_TRUE;

    JavaVM *jvm = NULL;
    JNIEnv *env = NULL;
    jint rc = args->createVmFn(&jvm, (void **)&env, &vmInitArgs);
    free(vmOptions);

    if (rc != JNI_OK || !jvm || !env) {
        [[FCLAndroidSurfaceView sharedSurface] appendBootLogLine:[NSString stringWithFormat:@"[JVM] JNI_CreateJavaVM 失败，rc=%d", (int)rc]];
        goto cleanup;
    }

    [[FCLAndroidSurfaceView sharedSurface] appendBootLogLine:@"[JVM] OpenJDK 17 已就绪，注册 JNI 桥接..."];
    fcl_register_all_jni_natives(env);
    if ((*env)->ExceptionCheck(env)) {
        (*env)->ExceptionDescribe(env);
        (*env)->ExceptionClear(env);
    }

    const char *clsName = (args->mainClass && args->mainClass[0]) ? args->mainClass : "com/fclios/FCLBootstrap";
    [[FCLAndroidSurfaceView sharedSurface] appendBootLogLine:[NSString stringWithFormat:@"[JVM] 启动主类 %s...", clsName]];

    jclass mainCls = (*env)->FindClass(env, clsName);
    if (!mainCls) {
        [[FCLAndroidSurfaceView sharedSurface] appendBootLogLine:[NSString stringWithFormat:@"[JVM] 找不到主类 %s", clsName]];
        if ((*env)->ExceptionCheck(env)) {
            (*env)->ExceptionDescribe(env);
            (*env)->ExceptionClear(env);
        }
        goto cleanup;
    }

    jmethodID mainMid = (*env)->GetStaticMethodID(env, mainCls, "main", "([Ljava/lang/String;)V");
    if (!mainMid) {
        [[FCLAndroidSurfaceView sharedSurface] appendBootLogLine:@"[JVM] 找不到 main(String[]) 方法"];
        goto cleanup;
    }

    jclass strCls = (*env)->FindClass(env, "java/lang/String");
    jobjectArray mainArgs = (*env)->NewObjectArray(env, 0, strCls, NULL);
    (*env)->CallStaticVoidMethod(env, mainCls, mainMid, mainArgs);

    if ((*env)->ExceptionCheck(env)) {
        [[FCLAndroidSurfaceView sharedSurface] appendBootLogLine:@"[JVM] Java 主类抛出异常:"];
        (*env)->ExceptionDescribe(env);
        (*env)->ExceptionClear(env);
    }

cleanup:
    for (int i = 0; i < args->optionCount; i++) {
        free(args->options[i]);
    }
    free(args->options);
    free(args->mainClass);
    free(args);
    return NULL;
}

static NSString *locateJvmDylib(NSString *javaHome) {
    NSFileManager *fm = [NSFileManager defaultManager];
    NSArray<NSString *> *candidates = @[
        [javaHome stringByAppendingPathComponent:@"lib/server/libjvm.dylib"],
        [javaHome stringByAppendingPathComponent:@"lib/libjvm.dylib"],
        [javaHome stringByAppendingPathComponent:@"lib/aarch64/server/libjvm.dylib"]
    ];
    for (NSString *p in candidates) {
        if ([fm fileExistsAtPath:p]) return p;
    }
    NSString *runtimesDir = [javaHome stringByDeletingLastPathComponent];
    NSDirectoryEnumerator *en = [fm enumeratorAtPath:runtimesDir];
    NSString *rel = nil;
    while ((rel = [en nextObject])) {
        if ([[rel lastPathComponent] isEqualToString:@"libjvm.dylib"]) {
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

    if (!prepareTXMJITIfNeeded(error)) {
        return NO;
    }

    [[FCLAndroidSurfaceView sharedSurface] appendBootLogLine:@"[1/3] 正在定位 libjvm.dylib..."];
    NSString *jvmPath = locateJvmDylib(javaHome);
    if (!jvmPath) {
        NSString *msg = [NSString stringWithFormat:@"未在 %@ 中找到 libjvm.dylib", javaHome];
        [[FCLAndroidSurfaceView sharedSurface] appendBootLogLine:msg];
        if (error) {
            *error = [NSError errorWithDomain:@"FCLInProcessJVM"
                                         code:2002
                                     userInfo:@{NSLocalizedDescriptionKey: msg}];
        }
        return NO;
    }

    NSString *resolvedHome = javaHome;
    NSRange libRange = [jvmPath rangeOfString:@"/lib/"];
    if (libRange.location != NSNotFound) {
        resolvedHome = [jvmPath substringToIndex:libRange.location];
    }

    setenv("JAVA_HOME", resolvedHome.UTF8String, 1);
    NSString *libDir = [resolvedHome stringByAppendingPathComponent:@"lib"];
    NSString *serverDir = [libDir stringByAppendingPathComponent:@"server"];
    NSString *dyldPath = [NSString stringWithFormat:@"%@:%@", libDir, serverDir];
    setenv("DYLD_LIBRARY_PATH", dyldPath.UTF8String, 1);

    [[FCLAndroidSurfaceView sharedSurface] appendBootLogLine:[NSString stringWithFormat:@"[2/3] dlopen %@", jvmPath.lastPathComponent]];
    void *jvmHandle = dlopen(jvmPath.UTF8String, RTLD_GLOBAL);
    if (!jvmHandle) {
        NSString *msg = [NSString stringWithFormat:@"dlopen(%@) 失败: %s", jvmPath, dlerror()];
        [[FCLAndroidSurfaceView sharedSurface] appendBootLogLine:msg];
        if (error) {
            *error = [NSError errorWithDomain:@"FCLInProcessJVM"
                                         code:2002
                                     userInfo:@{NSLocalizedDescriptionKey: msg}];
        }
        return NO;
    }

    JNI_CreateJavaVM_func createVmFn = (JNI_CreateJavaVM_func)dlsym(jvmHandle, "JNI_CreateJavaVM");
    if (!createVmFn) {
        NSString *msg = @"libjvm.dylib 中缺少 JNI_CreateJavaVM 符号";
        [[FCLAndroidSurfaceView sharedSurface] appendBootLogLine:msg];
        if (error) {
            *error = [NSError errorWithDomain:@"FCLInProcessJVM"
                                         code:2003
                                     userInfo:@{NSLocalizedDescriptionKey: msg}];
        }
        return NO;
    }

    NSMutableArray<NSString *> *opts = [NSMutableArray array];
    [opts addObject:@"-XX:+UnlockExperimentalVMOptions"];
    [opts addObject:@"-XX:+DisablePrimordialThreadGuardPages"];
    [opts addObject:@"-XX:-UseCompressedClassPointers"];
    if (@available(iOS 26.0, *)) {
        // iOS 26/27 TXM + StikDebug RX mirror region is bounded at 64MB.
        [opts addObject:@"-XX:ReservedCodeCacheSize=64m"];
        [opts addObject:@"-XX:InitialCodeCacheSize=48m"];
        [opts addObject:@"-XX:CodeCacheExpansionSize=8m"];
        [opts addObject:@"-XX:+MirrorMappedCodeCache"];
    }
    [opts addObject:[NSString stringWithFormat:@"-Djava.home=%@", resolvedHome]];
    [opts addObject:@"-Djava.awt.headless=true"];

    NSString *mainClass = @"com/fclios/FCLBootstrap";
    for (NSUInteger i = 0; i < arguments.count; i++) {
        NSString *arg = arguments[i];
        if ([arg isEqualToString:@"-cp"] || [arg isEqualToString:@"-classpath"]) {
            if (i + 1 < arguments.count) {
                [opts addObject:[NSString stringWithFormat:@"-Djava.class.path=%@", arguments[++i]]];
            }
        } else if ([arg hasPrefix:@"-"]) {
            [opts addObject:arg];
        } else {
            mainClass = [arg stringByReplacingOccurrencesOfString:@"." withString:@"/"];
        }
    }

    JVMCreateArgs *ctx = calloc(1, sizeof(JVMCreateArgs));
    ctx->createVmFn = createVmFn;
    ctx->optionCount = (int)opts.count;
    ctx->options = calloc((size_t)opts.count, sizeof(char *));
    for (NSUInteger i = 0; i < opts.count; i++) {
        ctx->options[i] = strdup(opts[i].UTF8String);
    }
    ctx->mainClass = strdup(mainClass.UTF8String);

    [[FCLAndroidSurfaceView sharedSurface] appendBootLogLine:@"[3/3] 启动 JVM 线程 (TXM=1, CodeCache=64m)..."];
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
