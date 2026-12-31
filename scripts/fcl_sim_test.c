#include <stdio.h>
#include <stdlib.h>
#include <stdint.h>
#include <string.h>
#include <unistd.h>
#include <dlfcn.h>

typedef void* jobject;
typedef jobject jclass;
typedef jobject jstring;
typedef void* jmethodID;
typedef int32_t jint;
typedef int64_t jlong;
typedef float jfloat;
typedef unsigned char jboolean;

typedef struct { char *name; char *signature; void *fnPtr; } JNINativeMethod;
typedef struct { char *optionString; void *extraInfo; } JavaVMOption;
typedef struct { jint version; jint nOptions; JavaVMOption *options; jboolean ignoreUnrecognized; } JavaVMInitArgs;

typedef const void* const* JNIEnv;
typedef const void* const* JavaVM;

static jclass FindClass(JNIEnv *env, const char *name) {
    return ((jclass (*)(JNIEnv*, const char*))((*env)[6]))(env, name);
}
static jobject ExceptionOccurred(JNIEnv *env) {
    return ((jobject (*)(JNIEnv*))((*env)[15]))(env);
}
static void ExceptionDescribe(JNIEnv *env) {
    ((void (*)(JNIEnv*))((*env)[16]))(env);
}
static void ExceptionClear(JNIEnv *env) {
    ((void (*)(JNIEnv*))((*env)[17]))(env);
}
static jmethodID GetStaticMethodID(JNIEnv *env, jclass cls, const char *name, const char *sig) {
    return ((jmethodID (*)(JNIEnv*, jclass, const char*, const char*))((*env)[113]))(env, cls, name, sig);
}
static void CallStaticVoidMethod_obj(JNIEnv *env, jclass cls, jmethodID mid, jobject arg) {
    ((void (*)(JNIEnv*, jclass, jmethodID, ...))((*env)[141]))(env, cls, mid, arg);
}
static void CallStaticVoidMethod_iif(JNIEnv *env, jclass cls, jmethodID mid, jint a, jint b, double c) {
    ((void (*)(JNIEnv*, jclass, jmethodID, ...))((*env)[141]))(env, cls, mid, a, b, c);
}
static void CallStaticVoidMethod_iff(JNIEnv *env, jclass cls, jmethodID mid, jint a, double b, double c) {
    ((void (*)(JNIEnv*, jclass, jmethodID, ...))((*env)[141]))(env, cls, mid, a, b, c);
}
static jstring NewStringUTF(JNIEnv *env, const char *utf) {
    return ((jstring (*)(JNIEnv*, const char*))((*env)[167]))(env, utf);
}
static const char* GetStringUTFChars(JNIEnv *env, jstring s) {
    return ((const char* (*)(JNIEnv*, jstring, jboolean*))((*env)[169]))(env, s, NULL);
}
static void ReleaseStringUTFChars(JNIEnv *env, jstring s, const char *utf) {
    ((void (*)(JNIEnv*, jstring, const char*))((*env)[170]))(env, s, utf);
}
static jint RegisterNatives(JNIEnv *env, jclass cls, const JNINativeMethod *m, jint n) {
    return ((jint (*)(JNIEnv*, jclass, const JNINativeMethod*, jint))((*env)[215]))(env, cls, m, n);
}

static const char *gResPath = "build/fcl-res";
static int gFrameCount = 0;
static int gDrawCalls = 0;
static int gErrors = 0;
static int gMaxDrawCalls = 0;

static void nRegisterNativeCallbacks(JNIEnv *env, jclass c) { (void)env; (void)c; }
static jstring nGetResourceRootPath(JNIEnv *env, jclass c) { (void)c; return NewStringUTF(env, gResPath); }
static void nBeginFrame(JNIEnv *env, jclass c, jint w, jint h, jfloat d) {
    (void)env; (void)c;
    gFrameCount++;
    gDrawCalls = 0;
    printf("[SIM] === Frame #%d (%dx%d @%.1fx) ===\n", gFrameCount, w, h, d);
    fflush(stdout);
}
static void nEndFrame(JNIEnv *env, jclass c) {
    (void)env; (void)c;
    if (gDrawCalls > gMaxDrawCalls) gMaxDrawCalls = gDrawCalls;
    printf("[SIM] === EndFrame #%d (drawCalls=%d) ===\n", gFrameCount, gDrawCalls);
    fflush(stdout);
}
static void nSave(JNIEnv *env, jclass c) { (void)env; (void)c; }
static void nRestore(JNIEnv *env, jclass c) { (void)env; (void)c; }
static void nTranslate(JNIEnv *env, jclass c, jfloat dx, jfloat dy) { (void)env; (void)c; (void)dx; (void)dy; }
static void nClipRect(JNIEnv *env, jclass c, jfloat l, jfloat t, jfloat r, jfloat b) { (void)env; (void)c; (void)l; (void)t; (void)r; (void)b; }
static void nDrawRoundRect(JNIEnv *env, jclass c, jfloat l, jfloat t, jfloat r, jfloat b, jfloat rx, jfloat ry, jint argb, jboolean stroke, jfloat sw) {
    (void)env; (void)c; (void)l; (void)t; (void)r; (void)b; (void)rx; (void)ry; (void)argb; (void)stroke; (void)sw;
    gDrawCalls++;
}
static void nDrawText(JNIEnv *env, jclass c, jstring jt, jfloat x, jfloat y, jfloat mw, jfloat sz, jint argb, jboolean bold, jint align) {
    (void)c; (void)mw; (void)bold; (void)align; (void)argb;
    gDrawCalls++;
    const char *s = jt ? GetStringUTFChars(env, jt) : "";
    if (gDrawCalls <= 60) printf("  [TEXT] \"%s\" @(%.0f,%.0f) sz=%.0f\n", s, x, y, sz);
    fflush(stdout);
    if (jt) ReleaseStringUTFChars(env, jt, s);
}
static jfloat nMeasureTextWidth(JNIEnv *env, jclass c, jstring jt, jfloat sz, jboolean bold) {
    (void)c; (void)bold;
    if (!jt) return 0.0f;
    const char *s = GetStringUTFChars(env, jt);
    size_t len = strlen(s);
    ReleaseStringUTFChars(env, jt, s);
    return (jfloat)(len * sz * 0.6f);
}
static void nDrawDrawable(JNIEnv *env, jclass c, jstring jn, jfloat l, jfloat t, jfloat r, jfloat b, jint st, jint tint) {
    (void)c; (void)l; (void)t; (void)r; (void)b; (void)st; (void)tint;
    gDrawCalls++;
    if (jn) {
        const char *s = GetStringUTFChars(env, jn);
        ReleaseStringUTFChars(env, jn, s);
    }
}
static void nLog(JNIEnv *env, jclass c, jstring jtag, jstring jmsg) {
    (void)c;
    const char *t = jtag ? GetStringUTFChars(env, jtag) : "";
    const char *m = jmsg ? GetStringUTFChars(env, jmsg) : "";
    printf("[LOG/%s] %s\n", t, m);
    fflush(stdout);
    if (strstr(m, "Uncaught exception") || strstr(m, "FATAL BOOT ERROR")) {
        gErrors++;
    }
    if (jtag) ReleaseStringUTFChars(env, jtag, t);
    if (jmsg) ReleaseStringUTFChars(env, jmsg, m);
}
static jlong nDummyLong(JNIEnv *env, jclass c) { (void)env; (void)c; return 1; }
static void nDummyVoid(JNIEnv *env, jclass c) { (void)env; (void)c; }
static jboolean nDummyBool(JNIEnv *env, jclass c, jint x) { (void)env; (void)c; (void)x; return 1; }

static void tap(JNIEnv *env, jclass vrCls, jmethodID touchMid, const char *label, double x, double y) {
    printf("\n[SIM] >>> TAP %s @(%.0f, %.0f)\n", label, x, y);
    fflush(stdout);
    CallStaticVoidMethod_iff(env, vrCls, touchMid, 0, x, y);
    CallStaticVoidMethod_iff(env, vrCls, touchMid, 1, x, y);
    if (ExceptionOccurred(env)) { ExceptionDescribe(env); ExceptionClear(env); gErrors++; }
    usleep(500000);
}

int main(int argc, char **argv) {
    if (argc < 4) {
        fprintf(stderr, "Usage: %s <libjvm> <fatjar> <fcl-res-dir>\n", argv[0]);
        return 2;
    }
    const char *jvmLib = argv[1];
    const char *fatJar = argv[2];
    gResPath = argv[3];

    void *lib = dlopen(jvmLib, RTLD_NOW | RTLD_GLOBAL);
    if (!lib) { fprintf(stderr, "dlopen(%s) failed: %s\n", jvmLib, dlerror()); return 1; }
    typedef jint (*CreateVMFn)(JavaVM**, void**, void*);
    CreateVMFn createVM = (CreateVMFn)dlsym(lib, "JNI_CreateJavaVM");

    char cpOpt[1024];
    snprintf(cpOpt, sizeof(cpOpt), "-Djava.class.path=%s", fatJar);

    JavaVMOption opts[3];
    opts[0].optionString = cpOpt;
    opts[0].extraInfo = NULL;
    opts[1].optionString = "-Dfcl.ios.data_dir=/tmp/fcl_ci_sim_data";
    opts[1].extraInfo = NULL;
    opts[2].optionString = "-Djava.awt.headless=true";
    opts[2].extraInfo = NULL;

    JavaVMInitArgs args = { 0x00010008, 3, opts, 1 };
    JavaVM *vm = NULL;
    JNIEnv *env = NULL;
    if (createVM(&vm, (void**)&env, &args) != 0) { fprintf(stderr, "CreateJavaVM failed\n"); return 1; }

    jclass vrCls = FindClass(env, "android/view/ViewRootImpl");
    JNINativeMethod vrM[] = {
        {"nRegisterNativeCallbacks", "()V", (void*)nRegisterNativeCallbacks},
        {"nGetResourceRootPath", "()Ljava/lang/String;", (void*)nGetResourceRootPath},
    };
    RegisterNatives(env, vrCls, vrM, 2);

    jclass cvCls = FindClass(env, "android/graphics/Canvas");
    JNINativeMethod cvM[] = {
        {"nBeginFrame", "(IIF)V", (void*)nBeginFrame},
        {"nEndFrame", "()V", (void*)nEndFrame},
        {"nSave", "()V", (void*)nSave},
        {"nRestore", "()V", (void*)nRestore},
        {"nTranslate", "(FF)V", (void*)nTranslate},
        {"nClipRect", "(FFFF)V", (void*)nClipRect},
        {"nDrawRoundRect", "(FFFFFFIZF)V", (void*)nDrawRoundRect},
        {"nDrawText", "(Ljava/lang/String;FFFFIZI)V", (void*)nDrawText},
        {"nMeasureTextWidth", "(Ljava/lang/String;FZ)F", (void*)nMeasureTextWidth},
        {"nDrawDrawable", "(Ljava/lang/String;FFFFII)V", (void*)nDrawDrawable},
    };
    RegisterNatives(env, cvCls, cvM, 10);

    jclass uiCls = FindClass(env, "android/ios/UIKitNativeBridge");
    JNINativeMethod uiM[] = {
        {"nGetRootContainerHandle", "()J", (void*)nDummyLong},
        {"nCreateView", "(I)J", (void*)nDummyLong},
        {"nAddSubview", "(JJ)V", (void*)nDummyVoid},
        {"nRemoveFromSuperview", "(J)V", (void*)nDummyVoid},
        {"nSetFrame", "(JFFFF)V", (void*)nDummyVoid},
        {"nSetBackgroundColor", "(JI)V", (void*)nDummyVoid},
        {"nSetText", "(JLjava/lang/String;)V", (void*)nDummyVoid},
        {"nSetVisibility", "(JZ)V", (void*)nDummyVoid},
        {"nBindClickCallback", "(JI)V", (void*)nDummyVoid},
        {"nPrepareGraphicsBackend", "(I)Z", (void*)nDummyBool},
        {"nLog", "(Ljava/lang/String;Ljava/lang/String;)V", (void*)nLog},
    };
    RegisterNatives(env, uiCls, uiM, 11);

    jclass bootCls = FindClass(env, "com/fclios/FCLBootstrap");
    jmethodID mainMid = GetStaticMethodID(env, bootCls, "main", "([Ljava/lang/String;)V");
    CallStaticVoidMethod_obj(env, bootCls, mainMid, NULL);
    if (ExceptionOccurred(env)) { ExceptionDescribe(env); ExceptionClear(env); gErrors++; }

    jmethodID surfMid = GetStaticMethodID(env, vrCls, "onSurfaceChangedFromNative", "(IIF)V");
    CallStaticVoidMethod_iif(env, vrCls, surfMid, 1194, 834, 2.0);
    if (ExceptionOccurred(env)) { ExceptionDescribe(env); ExceptionClear(env); gErrors++; }
    sleep(1);

    jmethodID touchMid = GetStaticMethodID(env, vrCls, "dispatchTouchFromNative", "(IFF)V");
    tap(env, vrCls, touchMid, "left_menu:manage", 26, 155);
    tap(env, vrCls, touchMid, "left_menu:download", 26, 285);
    tap(env, vrCls, touchMid, "left_menu:controller", 26, 415);
    tap(env, vrCls, touchMid, "left_menu:multiplayer", 26, 545);
    tap(env, vrCls, touchMid, "left_menu:setting", 26, 675);
    tap(env, vrCls, touchMid, "left_menu:home", 26, 31);
    tap(env, vrCls, touchMid, "right_menu:account", 1045, 100);
    tap(env, vrCls, touchMid, "right_menu:start", 1045, 800);

    printf("\n[SIM] SUMMARY: frames=%d maxDrawCalls=%d errors=%d\n", gFrameCount, gMaxDrawCalls, gErrors);
    fflush(stdout);
    return (gErrors == 0 && gFrameCount >= 2) ? 0 : 1;
}
