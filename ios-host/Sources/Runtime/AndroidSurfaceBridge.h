#pragma once
#import <UIKit/UIKit.h>

NS_ASSUME_NONNULL_BEGIN

@interface FCLAndroidSurfaceView : UIView

/// Global active surface view bound to Java android.view.ViewRootImpl via JNI.
+ (nullable instancetype)sharedSurface;

/// Notifies Java ViewRootImpl of current logical dp size & scale once JVM is attached.
- (void)notifySurfaceReady;

@end

NS_ASSUME_NONNULL_END
