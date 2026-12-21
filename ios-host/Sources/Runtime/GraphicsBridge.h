#pragma once
#import <Foundation/Foundation.h>
#import <QuartzCore/CAMetalLayer.h>

typedef NS_ENUM(NSInteger, FCLRendererBackend) {
    FCLRendererBackendANGLE = 0,     // OpenGL -> GL4ES/MobileGlues -> ANGLE (Metal)
    FCLRendererBackendMoltenVK = 1   // Vulkan / Zink -> MoltenVK (Metal)
};

NS_ASSUME_NONNULL_BEGIN

@interface FCLGraphicsBridge : NSObject

+ (instancetype)shared;

/// Binds the active CAMetalLayer used by ANGLE (EGLNativeWindowType) or MoltenVK (VkMetalSurfaceCreateInfoEXT).
- (void)attachMetalLayer:(CAMetalLayer *)layer NS_SWIFT_NAME(attach(_:));

/// Preloads ANGLE (libEGL/libGLESv2) or MoltenVK (libMoltenVK.dylib) from App Frameworks and configures env vars.
- (BOOL)prepareRenderer:(FCLRendererBackend)backend error:(NSError **)error;

/// Returns the native pointer to the attached CAMetalLayer for LWJGL / native renderer bridges.
- (void * _Nullable)nativeMetalLayerPointer;

@end

NS_ASSUME_NONNULL_END
