#pragma once
#import <UIKit/UIKit.h>

NS_ASSUME_NONNULL_BEGIN

@interface FCLAndroidSurfaceView : UIView

+ (nullable instancetype)sharedSurface;

/// Returns the exact Mach-O path containing FCLiOS JNI symbols (works inside LiveContainer too).
+ (NSString *)nativeBinaryPath;

- (void)notifySurfaceReady;
- (void)setBootStatusText:(NSString *)text;
- (void)appendBootLogLine:(NSString *)line;

@end

NS_ASSUME_NONNULL_END
