#pragma once
#import <UIKit/UIKit.h>

NS_ASSUME_NONNULL_BEGIN

@interface FCLAndroidUIKitBridge : NSObject

/// Registers the root UIView container owned by FCLMainActivityController so Java android.view.View
/// instances created inside OpenJDK 17 can attach directly to iOS UIKit via JNI.
+ (void)setRootContainerView:(UIView *)view;

/// Returns the opaque handle for the root UIView container.
+ (int64_t)rootContainerHandle;

@end

NS_ASSUME_NONNULL_END
