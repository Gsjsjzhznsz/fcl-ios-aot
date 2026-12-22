#pragma once
#import <UIKit/UIKit.h>

NS_ASSUME_NONNULL_BEGIN

@interface FCLAndroidSurfaceView : UIView

+ (nullable instancetype)sharedSurface;
- (void)notifySurfaceReady;
- (void)setBootStatusText:(NSString *)text;

@end

NS_ASSUME_NONNULL_END
