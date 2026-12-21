#pragma once
#import <Foundation/Foundation.h>

NS_ASSUME_NONNULL_BEGIN

@interface FCLInProcessJVM : NSObject

/// Launches bundled iOS arm64 OpenJDK (libjli.dylib) in-process on a dedicated pthread (no fork/exec).
+ (BOOL)launchWithJavaHome:(NSString *)javaHome
                 arguments:(NSArray<NSString *> *)arguments
                     error:(NSError **)error;

@end

NS_ASSUME_NONNULL_END
