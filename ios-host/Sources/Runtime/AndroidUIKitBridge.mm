#import "AndroidUIKitBridge.h"
#import "GraphicsBridge.h"
#include <jni.h>
#include <stdint.h>

#define FCL_JNI_EXPORT extern "C" __attribute__((visibility("default")))

static __weak UIView *gRootContainerView = nil;
static NSMutableDictionary<NSNumber *, UIView *> *gViewRegistry = nil;
static int64_t gNextHandle = 1000;

static void ensureRegistry(void) {
    static dispatch_once_t onceToken;
    dispatch_once(&onceToken, ^{
        gViewRegistry = [NSMutableDictionary dictionary];
    });
}

static UIColor *colorFromARGB(jint argb) {
    CGFloat a = ((argb >> 24) & 0xFF) / 255.0;
    CGFloat r = ((argb >> 16) & 0xFF) / 255.0;
    CGFloat g = ((argb >> 8) & 0xFF) / 255.0;
    CGFloat b = (argb & 0xFF) / 255.0;
    return [UIColor colorWithRed:r green:g blue:b alpha:a];
}

static UIView *lookupView(int64_t handle) {
    if (handle == 1) return gRootContainerView;
    ensureRegistry();
    return gViewRegistry[@(handle)];
}

@implementation FCLAndroidUIKitBridge

+ (void)setRootContainerView:(UIView *)view {
    gRootContainerView = view;
}

+ (int64_t)rootContainerHandle {
    return gRootContainerView ? 1 : 0;
}

@end

// MARK: - JNI Exports for android.ios.UIKitNativeBridge

FCL_JNI_EXPORT jlong JNICALL
Java_android_ios_UIKitNativeBridge_nGetRootContainerHandle(JNIEnv *env, jclass clazz) {
    (void)env; (void)clazz;
    return [FCLAndroidUIKitBridge rootContainerHandle];
}

FCL_JNI_EXPORT jlong JNICALL
Java_android_ios_UIKitNativeBridge_nCreateView(JNIEnv *env, jclass clazz, jint viewType) {
    (void)env; (void)clazz;
    ensureRegistry();
    __block int64_t handle = 0;
    void (^createBlock)(void) = ^{
        UIView *v = nil;
        switch (viewType) {
            case 1: v = [[UILabel alloc] initWithFrame:CGRectZero]; break;
            case 2: v = [UIButton buttonWithType:UIButtonTypeSystem]; break;
            case 3: v = [[UIImageView alloc] initWithFrame:CGRectZero]; break;
            default: v = [[UIView alloc] initWithFrame:CGRectZero]; break;
        }
        handle = ++gNextHandle;
        gViewRegistry[@(handle)] = v;
    };
    if ([NSThread isMainThread]) {
        createBlock();
    } else {
        dispatch_sync(dispatch_get_main_queue(), createBlock);
    }
    return handle;
}

FCL_JNI_EXPORT void JNICALL
Java_android_ios_UIKitNativeBridge_nAddSubview(JNIEnv *env, jclass clazz, jlong parentHandle, jlong childHandle) {
    (void)env; (void)clazz;
    dispatch_async(dispatch_get_main_queue(), ^{
        UIView *parent = lookupView(parentHandle);
        UIView *child = lookupView(childHandle);
        if (parent && child) {
            [parent addSubview:child];
        }
    });
}

FCL_JNI_EXPORT void JNICALL
Java_android_ios_UIKitNativeBridge_nRemoveFromSuperview(JNIEnv *env, jclass clazz, jlong handle) {
    (void)env; (void)clazz;
    dispatch_async(dispatch_get_main_queue(), ^{
        UIView *v = lookupView(handle);
        [v removeFromSuperview];
        if (handle > 1) {
            [gViewRegistry removeObjectForKey:@(handle)];
        }
    });
}

FCL_JNI_EXPORT void JNICALL
Java_android_ios_UIKitNativeBridge_nSetFrame(JNIEnv *env, jclass clazz, jlong handle, jfloat x, jfloat y, jfloat w, jfloat h) {
    (void)env; (void)clazz;
    dispatch_async(dispatch_get_main_queue(), ^{
        UIView *v = lookupView(handle);
        if (v) {
            v.frame = CGRectMake(x, y, w, h);
        }
    });
}

FCL_JNI_EXPORT void JNICALL
Java_android_ios_UIKitNativeBridge_nSetBackgroundColor(JNIEnv *env, jclass clazz, jlong handle, jint argb) {
    (void)env; (void)clazz;
    UIColor *col = colorFromARGB(argb);
    dispatch_async(dispatch_get_main_queue(), ^{
        UIView *v = lookupView(handle);
        if (v) {
            v.backgroundColor = col;
        }
    });
}

FCL_JNI_EXPORT void JNICALL
Java_android_ios_UIKitNativeBridge_nSetText(JNIEnv *env, jclass clazz, jlong handle, jstring text) {
    (void)clazz;
    if (!text) return;
    const char *utf = env->GetStringUTFChars(text, NULL);
    NSString *str = utf ? [NSString stringWithUTF8String:utf] : @"";
    if (utf) env->ReleaseStringUTFChars(text, utf);

    dispatch_async(dispatch_get_main_queue(), ^{
        UIView *v = lookupView(handle);
        if ([v isKindOfClass:[UILabel class]]) {
            ((UILabel *)v).text = str;
        } else if ([v isKindOfClass:[UIButton class]]) {
            [(UIButton *)v setTitle:str forState:UIControlStateNormal];
        }
    });
}

FCL_JNI_EXPORT void JNICALL
Java_android_ios_UIKitNativeBridge_nSetVisibility(JNIEnv *env, jclass clazz, jlong handle, jboolean hidden) {
    (void)env; (void)clazz;
    dispatch_async(dispatch_get_main_queue(), ^{
        UIView *v = lookupView(handle);
        if (v) {
            v.hidden = (hidden != JNI_FALSE);
        }
    });
}

FCL_JNI_EXPORT void JNICALL
Java_android_ios_UIKitNativeBridge_nBindClickCallback(JNIEnv *env, jclass clazz, jlong handle, jint callbackId) {
    (void)env; (void)clazz; (void)handle; (void)callbackId;
    // Reserved for JavaVM->AttachCurrentThread dispatchClickFromNative callback
}

FCL_JNI_EXPORT jboolean JNICALL
Java_android_ios_UIKitNativeBridge_nPrepareGraphicsBackend(JNIEnv *env, jclass clazz, jint backendType) {
    (void)env; (void)clazz;
    FCLRendererBackend backend = (backendType == 1) ? FCLRendererBackendMoltenVK : FCLRendererBackendANGLE;
    NSError *err = nil;
    BOOL ok = [[FCLGraphicsBridge shared] prepareRenderer:backend error:&err];
    if (!ok) {
        NSLog(@"[AndroidUIKitBridge] Graphics backend init failed: %@", err.localizedDescription);
    }
    return ok ? JNI_TRUE : JNI_FALSE;
}

FCL_JNI_EXPORT void JNICALL
Java_android_ios_UIKitNativeBridge_nLog(JNIEnv *env, jclass clazz, jstring tag, jstring message) {
    (void)clazz;
    const char *t = tag ? env->GetStringUTFChars(tag, NULL) : "FCL";
    const char *m = message ? env->GetStringUTFChars(message, NULL) : "";
    NSLog(@"[%s] %s", t ? t : "FCL", m ? m : "");
    if (tag && t) env->ReleaseStringUTFChars(tag, t);
    if (message && m) env->ReleaseStringUTFChars(message, m);
}
