#import "GraphicsBridge.h"
#import <Metal/Metal.h>
#include <dlfcn.h>
#include <stdlib.h>

@interface FCLGraphicsBridge ()
@property (nonatomic, weak, nullable) CAMetalLayer *metalLayer;
@property (nonatomic, assign) void *eglHandle;
@property (nonatomic, assign) void *glesHandle;
@property (nonatomic, assign) void *mvkHandle;
@end

@implementation FCLGraphicsBridge

+ (instancetype)shared {
    static FCLGraphicsBridge *instance = nil;
    static dispatch_once_t onceToken;
    dispatch_once(&onceToken, ^{
        instance = [[FCLGraphicsBridge alloc] init];
    });
    return instance;
}

- (void)attachMetalLayer:(CAMetalLayer *)layer {
    self.metalLayer = layer;
    layer.pixelFormat = MTLPixelFormatBGRA8Unorm;
    layer.framebufferOnly = NO;
}

- (void * _Nullable)nativeMetalLayerPointer {
    return (__bridge void *)self.metalLayer;
}

- (BOOL)prepareRenderer:(FCLRendererBackend)backend error:(NSError **)error {
    NSString *frameworksDir = [[NSBundle mainBundle] privateFrameworksPath];

    if (backend == FCLRendererBackendANGLE) {
        setenv("ANGLE_DEFAULT_PLATFORM", "metal", 1);
        setenv("LIBGL_ES", "3", 1);

        NSString *metalAnglePath = [frameworksDir stringByAppendingPathComponent:@"MetalANGLE.framework/MetalANGLE"];
        if (!self.eglHandle && [[NSFileManager defaultManager] fileExistsAtPath:metalAnglePath]) {
            self.eglHandle = dlopen(metalAnglePath.UTF8String, RTLD_NOW | RTLD_GLOBAL);
            self.glesHandle = self.eglHandle;
        }

        NSString *eglPath = [frameworksDir stringByAppendingPathComponent:@"libEGL.framework/libEGL"];
        NSString *glesPath = [frameworksDir stringByAppendingPathComponent:@"libGLESv2.framework/libGLESv2"];
        if (!self.eglHandle && [[NSFileManager defaultManager] fileExistsAtPath:eglPath]) {
            self.eglHandle = dlopen(eglPath.UTF8String, RTLD_NOW | RTLD_GLOBAL);
        }
        if (!self.glesHandle && [[NSFileManager defaultManager] fileExistsAtPath:glesPath]) {
            self.glesHandle = dlopen(glesPath.UTF8String, RTLD_NOW | RTLD_GLOBAL);
        }

        if (!self.eglHandle || !self.glesHandle) {
            if (error) {
                *error = [NSError errorWithDomain:@"FCLGraphicsBridge"
                                             code:1001
                                         userInfo:@{NSLocalizedDescriptionKey: @"ANGLE / MetalANGLE frameworks not found in App Frameworks."}];
            }
            return NO;
        }
        return YES;
    } else {
        setenv("MVK_CONFIG_USE_METAL_ARGUMENT_BUFFERS", "1", 1);
        setenv("MVK_CONFIG_SYNCHRONOUS_QUEUE_SUBMITS", "0", 1);

        NSString *mvkPath = [frameworksDir stringByAppendingPathComponent:@"libMoltenVK.dylib"];
        if (!self.mvkHandle && [[NSFileManager defaultManager] fileExistsAtPath:mvkPath]) {
            self.mvkHandle = dlopen(mvkPath.UTF8String, RTLD_NOW | RTLD_GLOBAL);
        }

        if (!self.mvkHandle) {
            if (error) {
                *error = [NSError errorWithDomain:@"FCLGraphicsBridge"
                                             code:1002
                                         userInfo:@{NSLocalizedDescriptionKey: @"libMoltenVK.dylib not found in App Frameworks."}];
            }
            return NO;
        }
        return YES;
    }
}

@end
