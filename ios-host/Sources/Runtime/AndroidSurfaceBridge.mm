#import "AndroidSurfaceBridge.h"
#import "GraphicsBridge.h"
#import <CoreGraphics/CoreGraphics.h>
#import <CoreText/CoreText.h>
#include <dlfcn.h>
#include <jni.h>
#include <math.h>
#include <stdint.h>
#include <string>
#include <vector>

#define FCL_JNI_EXPORT extern "C" __attribute__((visibility("default")))

static __weak FCLAndroidSurfaceView *gSurfaceView = nil;
static JavaVM *gJavaVM = NULL;
static jclass gViewRootClass = NULL;
static jmethodID gOnSurfaceChangedMethod = NULL;
static jmethodID gDispatchTouchMethod = NULL;

static CGContextRef gCanvasCtx = NULL;
static int gCanvasWidthPx = 0;
static int gCanvasHeightPx = 0;
static float gCanvasDensity = 2.0f;
static NSMutableDictionary<NSString *, UIImage *> *gImageCache = nil;
static NSMutableDictionary<NSNumber *, id> *gFontCache = nil;
static CGColorSpaceRef gSharedRGBColorSpace = NULL;
static dispatch_queue_t gUIQueue = nil;
static volatile int gPendingMove = 0;
static volatile float gPendingMoveX = 0;
static volatile float gPendingMoveY = 0;

static dispatch_queue_t getUIQueue(void) {
    static dispatch_once_t onceToken;
    dispatch_once(&onceToken, ^{
        dispatch_queue_attr_t attr = dispatch_queue_attr_make_with_qos_class(DISPATCH_QUEUE_SERIAL, QOS_CLASS_USER_INTERACTIVE, 0);
        gUIQueue = dispatch_queue_create("com.fclios.android.ui", attr);
        gSharedRGBColorSpace = CGColorSpaceCreateDeviceRGB();
    });
    return gUIQueue;
}

// Forward declaration for dladdr
FCL_JNI_EXPORT void JNICALL Java_android_view_ViewRootImpl_nRegisterNativeCallbacks(JNIEnv *env, jclass clazz);

// MARK: - Minimal VectorDrawable XML Parser (CoreGraphics CGPath, Thread-Safe)

@interface FCLVectorPathParser : NSObject <NSXMLParserDelegate>
@property (nonatomic, assign) CGFloat viewportW;
@property (nonatomic, assign) CGFloat viewportH;
@property (nonatomic, strong) NSMutableArray<NSString *> *pathDatas;
@property (nonatomic, assign) BOOL isVector;
@end

@implementation FCLVectorPathParser
- (instancetype)init {
    self = [super init];
    if (self) {
        _viewportW = 24.0;
        _viewportH = 24.0;
        _pathDatas = [NSMutableArray array];
    }
    return self;
}
- (void)parser:(NSXMLParser *)parser didStartElement:(NSString *)elementName namespaceURI:(NSString *)namespaceURI qualifiedName:(NSString *)qName attributes:(NSDictionary<NSString *,NSString *> *)attributeDict {
    if ([elementName isEqualToString:@"vector"]) {
        self.isVector = YES;
        if (attributeDict[@"android:viewportWidth"]) self.viewportW = [attributeDict[@"android:viewportWidth"] doubleValue];
        if (attributeDict[@"android:viewportHeight"]) self.viewportH = [attributeDict[@"android:viewportHeight"] doubleValue];
    } else if ([elementName isEqualToString:@"path"]) {
        NSString *d = attributeDict[@"android:pathData"];
        if (d.length > 0) [self.pathDatas addObject:d];
    }
}
@end

static std::vector<std::string> tokenizeSVGPath(const char *s) {
    std::vector<std::string> out;
    size_t i = 0;
    while (s[i]) {
        char c = s[i];
        if (c == ' ' || c == ',' || c == '\t' || c == '\n' || c == '\r') {
            i++;
        } else if (((c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z')) && c != 'e' && c != 'E') {
            out.push_back(std::string(1, c));
            i++;
        } else {
            std::string num;
            if (c == '-' || c == '+') { num.push_back(c); i++; }
            bool hasDot = false;
            while (s[i]) {
                char ch = s[i];
                if (ch >= '0' && ch <= '9') { num.push_back(ch); i++; }
                else if (ch == '.' && !hasDot) { hasDot = true; num.push_back(ch); i++; }
                else if ((ch == 'e' || ch == 'E') && !num.empty()) {
                    num.push_back(ch); i++;
                    if (s[i] == '+' || s[i] == '-') { num.push_back(s[i]); i++; }
                } else break;
            }
            if (!num.empty()) out.push_back(num);
            else i++;
        }
    }
    return out;
}

static CGMutablePathRef buildCGPathFromSVG(const char *d) {
    CGMutablePathRef path = CGPathCreateMutable();
    auto tokens = tokenizeSVGPath(d);
    size_t i = 0;
    char cmd = 'M';
    CGPoint cur = CGPointZero;
    CGPoint start = CGPointZero;
    bool hasLastCtrl = false;
    CGPoint lastCtrl = CGPointZero;

    auto hasNum = [&]() -> bool {
        if (i >= tokens.size()) return false;
        char c = tokens[i][0];
        return (c >= '0' && c <= '9') || c == '-' || c == '+' || c == '.';
    };
    auto nextF = [&]() -> CGFloat {
        if (i >= tokens.size()) return 0;
        CGFloat v = (CGFloat)atof(tokens[i].c_str());
        i++;
        return v;
    };

    while (i < tokens.size()) {
        if (tokens[i].size() == 1 && isalpha((unsigned char)tokens[i][0])) {
            cmd = tokens[i][0];
            i++;
            if (cmd == 'Z' || cmd == 'z') {
                CGPathCloseSubpath(path);
                cur = start;
                hasLastCtrl = false;
                continue;
            }
        }
        bool rel = (cmd >= 'a' && cmd <= 'z');
        switch (cmd) {
            case 'M': case 'm': {
                bool first = true;
                while (hasNum()) {
                    CGFloat x = nextF() + (rel ? cur.x : 0);
                    CGFloat y = nextF() + (rel ? cur.y : 0);
                    cur = CGPointMake(x, y);
                    if (first) { CGPathMoveToPoint(path, NULL, cur.x, cur.y); start = cur; first = false; }
                    else { CGPathAddLineToPoint(path, NULL, cur.x, cur.y); }
                    hasLastCtrl = false;
                }
                break;
            }
            case 'L': case 'l':
                while (hasNum()) {
                    CGFloat x = nextF() + (rel ? cur.x : 0);
                    CGFloat y = nextF() + (rel ? cur.y : 0);
                    cur = CGPointMake(x, y);
                    CGPathAddLineToPoint(path, NULL, cur.x, cur.y);
                    hasLastCtrl = false;
                }
                break;
            case 'H': case 'h':
                while (hasNum()) {
                    CGFloat x = nextF() + (rel ? cur.x : 0);
                    cur = CGPointMake(x, cur.y);
                    CGPathAddLineToPoint(path, NULL, cur.x, cur.y);
                    hasLastCtrl = false;
                }
                break;
            case 'V': case 'v':
                while (hasNum()) {
                    CGFloat y = nextF() + (rel ? cur.y : 0);
                    cur = CGPointMake(cur.x, y);
                    CGPathAddLineToPoint(path, NULL, cur.x, cur.y);
                    hasLastCtrl = false;
                }
                break;
            case 'C': case 'c':
                while (hasNum()) {
                    CGFloat x1 = nextF() + (rel ? cur.x : 0);
                    CGFloat y1 = nextF() + (rel ? cur.y : 0);
                    CGFloat x2 = nextF() + (rel ? cur.x : 0);
                    CGFloat y2 = nextF() + (rel ? cur.y : 0);
                    CGFloat x = nextF() + (rel ? cur.x : 0);
                    CGFloat y = nextF() + (rel ? cur.y : 0);
                    CGPathAddCurveToPoint(path, NULL, x1, y1, x2, y2, x, y);
                    lastCtrl = CGPointMake(x2, y2);
                    hasLastCtrl = true;
                    cur = CGPointMake(x, y);
                }
                break;
            case 'S': case 's':
                while (hasNum()) {
                    CGPoint c1 = hasLastCtrl ? CGPointMake(2 * cur.x - lastCtrl.x, 2 * cur.y - lastCtrl.y) : cur;
                    CGFloat x2 = nextF() + (rel ? cur.x : 0);
                    CGFloat y2 = nextF() + (rel ? cur.y : 0);
                    CGFloat x = nextF() + (rel ? cur.x : 0);
                    CGFloat y = nextF() + (rel ? cur.y : 0);
                    CGPathAddCurveToPoint(path, NULL, c1.x, c1.y, x2, y2, x, y);
                    lastCtrl = CGPointMake(x2, y2);
                    hasLastCtrl = true;
                    cur = CGPointMake(x, y);
                }
                break;
            case 'Q': case 'q':
                while (hasNum()) {
                    CGFloat x1 = nextF() + (rel ? cur.x : 0);
                    CGFloat y1 = nextF() + (rel ? cur.y : 0);
                    CGFloat x = nextF() + (rel ? cur.x : 0);
                    CGFloat y = nextF() + (rel ? cur.y : 0);
                    CGPathAddQuadCurveToPoint(path, NULL, x1, y1, x, y);
                    lastCtrl = CGPointMake(x1, y1);
                    hasLastCtrl = true;
                    cur = CGPointMake(x, y);
                }
                break;
            case 'A': case 'a':
                while (hasNum()) {
                    (void)nextF(); (void)nextF(); (void)nextF(); (void)nextF(); (void)nextF();
                    CGFloat x = nextF() + (rel ? cur.x : 0);
                    CGFloat y = nextF() + (rel ? cur.y : 0);
                    cur = CGPointMake(x, y);
                    CGPathAddLineToPoint(path, NULL, cur.x, cur.y);
                    hasLastCtrl = false;
                }
                break;
            default:
                i++;
                break;
        }
    }
    return path;
}

static CGImageRef loadCachedCGImage(NSString *name, CGSize targetSize, uint32_t tintARGB) {
    if (!gImageCache) gImageCache = [NSMutableDictionary dictionary];
    NSString *key = [NSString stringWithFormat:@"%@_%dx%d_%u", name, (int)targetSize.width, (int)targetSize.height, tintARGB];
    UIImage *cached = gImageCache[key];
    if (cached) return cached.CGImage;

    NSString *resDir = [[[NSBundle mainBundle] bundlePath] stringByAppendingPathComponent:@"fcl-res/drawable"];
    NSFileManager *fm = [NSFileManager defaultManager];

    for (NSString *ext in @[@"png", @"jpg", @"jpeg", @"webp"]) {
        NSString *p = [resDir stringByAppendingPathComponent:[NSString stringWithFormat:@"%@.%@", name, ext]];
        if ([fm fileExistsAtPath:p]) {
            UIImage *img = [UIImage imageWithContentsOfFile:p];
            if (img) {
                // Pre-scale large raster drawables (like background_light) once to exact canvas pixel size
                int dstW = (int)MAX(16.0, targetSize.width * gCanvasDensity);
                int dstH = (int)MAX(16.0, targetSize.height * gCanvasDensity);
                if (img.CGImage && (CGImageGetWidth(img.CGImage) > (size_t)(dstW + 64) || CGImageGetHeight(img.CGImage) > (size_t)(dstH + 64))) {
                    CGContextRef sc = CGBitmapContextCreate(NULL, dstW, dstH, 8, dstW * 4, gSharedRGBColorSpace ?: CGColorSpaceCreateDeviceRGB(),
                                                            kCGImageAlphaPremultipliedFirst | kCGBitmapByteOrder32Little);
                    if (sc) {
                        CGContextSetInterpolationQuality(sc, kCGInterpolationMedium);
                        CGContextDrawImage(sc, CGRectMake(0, 0, dstW, dstH), img.CGImage);
                        CGImageRef scaled = CGBitmapContextCreateImage(sc);
                        CGContextRelease(sc);
                        if (scaled) {
                            img = [UIImage imageWithCGImage:scaled];
                            CGImageRelease(scaled);
                        }
                    }
                }
                gImageCache[key] = img;
                return img.CGImage;
            }
        }
    }

    NSString *xmlPath = [resDir stringByAppendingPathComponent:[NSString stringWithFormat:@"%@.xml", name]];
    NSData *data = [NSData dataWithContentsOfFile:xmlPath];
    if (data) {
        FCLVectorPathParser *delegate = [[FCLVectorPathParser alloc] init];
        NSXMLParser *parser = [[NSXMLParser alloc] initWithData:data];
        parser.delegate = delegate;
        [parser parse];
        if (delegate.isVector && delegate.pathDatas.count > 0) {
            int wPx = (int)MAX(16.0, targetSize.width * gCanvasDensity);
            int hPx = (int)MAX(16.0, targetSize.height * gCanvasDensity);
            CGColorSpaceRef cs = CGColorSpaceCreateDeviceRGB();
            CGContextRef cg = CGBitmapContextCreate(NULL, wPx, hPx, 8, wPx * 4, cs,
                                                    kCGImageAlphaPremultipliedFirst | kCGBitmapByteOrder32Little);
            CGColorSpaceRelease(cs);
            if (cg) {
                CGContextTranslateCTM(cg, 0, hPx);
                CGContextScaleCTM(cg, (CGFloat)wPx / MAX(1.0, delegate.viewportW), -(CGFloat)hPx / MAX(1.0, delegate.viewportH));
                CGFloat a = ((tintARGB >> 24) & 0xFF) / 255.0;
                CGFloat r = ((tintARGB >> 16) & 0xFF) / 255.0;
                CGFloat g = ((tintARGB >> 8) & 0xFF) / 255.0;
                CGFloat b = (tintARGB & 0xFF) / 255.0;
                if (tintARGB == 0) { a = 1; r = 0.1; g = 0.1; b = 0.1; }
                CGContextSetRGBFillColor(cg, r, g, b, a);
                for (NSString *d in delegate.pathDatas) {
                    CGMutablePathRef p = buildCGPathFromSVG(d.UTF8String);
                    CGContextAddPath(cg, p);
                    CGContextFillPath(cg);
                    CGPathRelease(p);
                }
                CGImageRef cgImg = CGBitmapContextCreateImage(cg);
                CGContextRelease(cg);
                if (cgImg) {
                    UIImage *img = [UIImage imageWithCGImage:cgImg];
                    CGImageRelease(cgImg);
                    gImageCache[key] = img;
                    return img.CGImage;
                }
            }
        }
    }
    return nil;
}

static void setCGColorFromARGB(CGContextRef ctx, jint argb, bool fill) {
    CGFloat a = ((argb >> 24) & 0xFF) / 255.0;
    CGFloat r = ((argb >> 16) & 0xFF) / 255.0;
    CGFloat g = ((argb >> 8) & 0xFF) / 255.0;
    CGFloat b = (argb & 0xFF) / 255.0;
    if (fill) CGContextSetRGBFillColor(ctx, r, g, b, a);
    else CGContextSetRGBStrokeColor(ctx, r, g, b, a);
}

static CTFontRef getCachedCTFont(CGFloat size, bool bold) {
    @synchronized([FCLAndroidSurfaceView class]) {
        if (!gFontCache) gFontCache = [NSMutableDictionary dictionary];
        int keyInt = ((int)llround(size * 10.0) << 1) | (bold ? 1 : 0);
        NSNumber *key = @(keyInt);
        id cached = gFontCache[key];
        if (cached) return (__bridge CTFontRef)cached;
        CTFontRef font = CTFontCreateUIFontForLanguage(bold ? kCTFontUIFontEmphasizedSystem : kCTFontUIFontSystem, size, NULL);
        if (font) {
            gFontCache[key] = CFBridgingRelease(font);
            return (__bridge CTFontRef)gFontCache[key];
        }
        return NULL;
    }
}

// MARK: - FCLAndroidSurfaceView

@interface FCLAndroidSurfaceView ()
@property (nonatomic, strong) UILabel *bootStatusLabel;
@property (nonatomic, strong) NSMutableArray<NSString *> *bootLogs;
@end

@implementation FCLAndroidSurfaceView

+ (nullable instancetype)sharedSurface {
    return gSurfaceView;
}

+ (NSString *)nativeBinaryPath {
    Dl_info info;
    if (dladdr((const void *)&Java_android_view_ViewRootImpl_nRegisterNativeCallbacks, &info) && info.dli_fname) {
        return [NSString stringWithUTF8String:info.dli_fname];
    }
    return [[NSBundle mainBundle] executablePath] ?: @"";
}

- (instancetype)initWithFrame:(CGRect)frame {
    self = [super initWithFrame:frame];
    if (self) {
        gSurfaceView = self;
        _bootLogs = [NSMutableArray array];
        self.backgroundColor = [UIColor colorWithWhite:0.08 alpha:1.0];
        self.multipleTouchEnabled = YES;
        self.contentScaleFactor = [UIScreen mainScreen].scale;

        _bootStatusLabel = [[UILabel alloc] initWithFrame:CGRectZero];
        _bootStatusLabel.translatesAutoresizingMaskIntoConstraints = NO;
        _bootStatusLabel.textColor = [UIColor whiteColor];
        _bootStatusLabel.font = [UIFont monospacedSystemFontOfSize:12.5 weight:UIFontWeightMedium];
        _bootStatusLabel.numberOfLines = 0;
        _bootStatusLabel.textAlignment = NSTextAlignmentLeft;
        _bootStatusLabel.text = @"正在初始化原生 Android UI 运行时...";
        [self addSubview:_bootStatusLabel];
        [NSLayoutConstraint activateConstraints:@[
            [_bootStatusLabel.centerXAnchor constraintEqualToAnchor:self.centerXAnchor],
            [_bootStatusLabel.centerYAnchor constraintEqualToAnchor:self.centerYAnchor],
            [_bootStatusLabel.leadingAnchor constraintGreaterThanOrEqualToAnchor:self.leadingAnchor constant:24],
            [_bootStatusLabel.trailingAnchor constraintLessThanOrEqualToAnchor:self.trailingAnchor constant:-24]
        ]];
    }
    return self;
}

- (void)setBootStatusText:(NSString *)text {
    void (^apply)(void) = ^{
        [self.bootLogs removeAllObjects];
        [self.bootLogs addObject:text];
        self.bootStatusLabel.hidden = NO;
        self.bootStatusLabel.text = text;
    };
    if ([NSThread isMainThread]) {
        apply();
    } else {
        dispatch_async(dispatch_get_main_queue(), apply);
    }
}

- (void)appendBootLogLine:(NSString *)line {
    if (line.length == 0) return;
    dispatch_async(dispatch_get_main_queue(), ^{
        if (self.bootStatusLabel.hidden) return;
        [self.bootLogs addObject:line];
        while (self.bootLogs.count > 14) {
            [self.bootLogs removeObjectAtIndex:0];
        }
        self.bootStatusLabel.text = [self.bootLogs componentsJoinedByString:@"\n"];
    });
}

- (void)layoutSubviews {
    [super layoutSubviews];
    [self notifySurfaceReady];
}

- (void)notifySurfaceReady {
    if (!gJavaVM || !gViewRootClass || !gOnSurfaceChangedMethod) return;
    int w = (int)self.bounds.size.width;
    int h = (int)self.bounds.size.height;
    float density = (float)[UIScreen mainScreen].scale;
    if (w <= 0 || h <= 0) return;

    dispatch_async(getUIQueue(), ^{
        JNIEnv *env = NULL;
        if (gJavaVM->GetEnv((void **)&env, JNI_VERSION_1_6) != JNI_OK) {
            if (gJavaVM->AttachCurrentThread((void **)&env, NULL) != JNI_OK) return;
        }
        env->CallStaticVoidMethod(gViewRootClass, gOnSurfaceChangedMethod, (jint)w, (jint)h, (jfloat)density);
        if (env->ExceptionCheck()) env->ExceptionClear();
    });
}

- (void)forwardTouchAction:(int)action touches:(NSSet<UITouch *> *)touches {
    if (!gJavaVM || !gViewRootClass || !gDispatchTouchMethod) return;
    UITouch *t = [touches anyObject];
    if (!t) return;
    CGPoint pt = [t locationInView:self];
    float x = (float)pt.x;
    float y = (float)pt.y;

    if (action == 2) {
        gPendingMoveX = x;
        gPendingMoveY = y;
        if (__sync_lock_test_and_set(&gPendingMove, 1) == 1) {
            return; // Coalesce rapid 120Hz touch move events
        }
    }
    dispatch_async(getUIQueue(), ^{
        float tx = x, ty = y;
        if (action == 2) {
            tx = gPendingMoveX;
            ty = gPendingMoveY;
            __sync_lock_release(&gPendingMove);
        }
        JNIEnv *env = NULL;
        if (gJavaVM->GetEnv((void **)&env, JNI_VERSION_1_6) != JNI_OK) {
            if (gJavaVM->AttachCurrentThread((void **)&env, NULL) != JNI_OK) return;
        }
        env->CallStaticVoidMethod(gViewRootClass, gDispatchTouchMethod, (jint)action, (jfloat)tx, (jfloat)ty);
        if (env->ExceptionCheck()) env->ExceptionClear();
    });
}

- (void)touchesBegan:(NSSet<UITouch *> *)touches withEvent:(UIEvent *)event { [self forwardTouchAction:0 touches:touches]; }
- (void)touchesMoved:(NSSet<UITouch *> *)touches withEvent:(UIEvent *)event { [self forwardTouchAction:2 touches:touches]; }
- (void)touchesEnded:(NSSet<UITouch *> *)touches withEvent:(UIEvent *)event { [self forwardTouchAction:1 touches:touches]; }
- (void)touchesCancelled:(NSSet<UITouch *> *)touches withEvent:(UIEvent *)event { [self forwardTouchAction:3 touches:touches]; }

@end

// MARK: - JNI Exports

FCL_JNI_EXPORT void JNICALL
Java_android_view_ViewRootImpl_nRegisterNativeCallbacks(JNIEnv *env, jclass clazz) {
    env->GetJavaVM(&gJavaVM);
    if (gViewRootClass) env->DeleteGlobalRef(gViewRootClass);
    gViewRootClass = (jclass)env->NewGlobalRef(clazz);
    gOnSurfaceChangedMethod = env->GetStaticMethodID(clazz, "onSurfaceChangedFromNative", "(IIF)V");
    gDispatchTouchMethod = env->GetStaticMethodID(clazz, "dispatchTouchFromNative", "(IFF)V");

    dispatch_async(dispatch_get_main_queue(), ^{
        [[FCLAndroidSurfaceView sharedSurface] notifySurfaceReady];
    });
}

FCL_JNI_EXPORT jstring JNICALL
Java_android_view_ViewRootImpl_nGetResourceRootPath(JNIEnv *env, jclass clazz) {
    (void)clazz;
    NSString *path = [[[NSBundle mainBundle] bundlePath] stringByAppendingPathComponent:@"fcl-res"];
    return env->NewStringUTF(path.UTF8String);
}

FCL_JNI_EXPORT void JNICALL
Java_android_graphics_Canvas_nBeginFrame(JNIEnv *env, jclass clazz, jint widthDp, jint heightDp, jfloat density) {
    (void)env; (void)clazz;
    gCanvasDensity = density > 0 ? density : 2.0f;
    int wPx = (int)(widthDp * gCanvasDensity);
    int hPx = (int)(heightDp * gCanvasDensity);
    if (wPx <= 0 || hPx <= 0) return;

    if (!gCanvasCtx || gCanvasWidthPx != wPx || gCanvasHeightPx != hPx) {
        if (gCanvasCtx) CGContextRelease(gCanvasCtx);
        CGColorSpaceRef cs = CGColorSpaceCreateDeviceRGB();
        gCanvasCtx = CGBitmapContextCreate(NULL, wPx, hPx, 8, wPx * 4, cs,
                                           kCGImageAlphaPremultipliedFirst | kCGBitmapByteOrder32Little);
        CGColorSpaceRelease(cs);
        gCanvasWidthPx = wPx;
        gCanvasHeightPx = hPx;
    }
    CGContextSaveGState(gCanvasCtx);
    CGContextClearRect(gCanvasCtx, CGRectMake(0, 0, wPx, hPx));
    CGContextTranslateCTM(gCanvasCtx, 0, hPx);
    CGContextScaleCTM(gCanvasCtx, gCanvasDensity, -gCanvasDensity);
}

FCL_JNI_EXPORT void JNICALL
Java_android_graphics_Canvas_nEndFrame(JNIEnv *env, jclass clazz) {
    (void)env; (void)clazz;
    if (!gCanvasCtx) return;
    CGContextRestoreGState(gCanvasCtx);
    CGImageRef img = CGBitmapContextCreateImage(gCanvasCtx);
    if (!img) return;
    dispatch_async(dispatch_get_main_queue(), ^{
        FCLAndroidSurfaceView *surface = [FCLAndroidSurfaceView sharedSurface];
        if (surface) {
            surface.bootStatusLabel.hidden = YES;
            surface.layer.contents = (__bridge id)img;
            surface.layer.contentsScale = gCanvasDensity;
        }
        CGImageRelease(img);
    });
}

FCL_JNI_EXPORT void JNICALL
Java_android_graphics_Canvas_nSave(JNIEnv *env, jclass clazz) { (void)env; (void)clazz; if (gCanvasCtx) CGContextSaveGState(gCanvasCtx); }
FCL_JNI_EXPORT void JNICALL
Java_android_graphics_Canvas_nRestore(JNIEnv *env, jclass clazz) { (void)env; (void)clazz; if (gCanvasCtx) CGContextRestoreGState(gCanvasCtx); }
FCL_JNI_EXPORT void JNICALL
Java_android_graphics_Canvas_nTranslate(JNIEnv *env, jclass clazz, jfloat dx, jfloat dy) { (void)env; (void)clazz; if (gCanvasCtx) CGContextTranslateCTM(gCanvasCtx, dx, dy); }
FCL_JNI_EXPORT void JNICALL
Java_android_graphics_Canvas_nClipRect(JNIEnv *env, jclass clazz, jfloat l, jfloat t, jfloat r, jfloat b) {
    (void)env; (void)clazz;
    if (gCanvasCtx) CGContextClipToRect(gCanvasCtx, CGRectMake(l, t, MAX(0, r - l), MAX(0, b - t)));
}

FCL_JNI_EXPORT void JNICALL
Java_android_graphics_Canvas_nDrawRoundRect(JNIEnv *env, jclass clazz, jfloat l, jfloat t, jfloat r, jfloat b, jfloat rx, jfloat ry, jint argb, jboolean isStroke, jfloat strokeWidth) {
    (void)env; (void)clazz;
    if (!gCanvasCtx) return;
    CGRect rect = CGRectMake(l, t, MAX(0, r - l), MAX(0, b - t));
    if (rect.size.width <= 0 || rect.size.height <= 0) return;
    CGFloat radius = MIN(MIN(rx, ry), MIN(rect.size.width, rect.size.height) * 0.5);
    CGPathRef p = (radius > 0.5)
        ? CGPathCreateWithRoundedRect(rect, radius, radius, NULL)
        : CGPathCreateWithRect(rect, NULL);
    CGContextAddPath(gCanvasCtx, p);
    if (isStroke) {
        setCGColorFromARGB(gCanvasCtx, argb, false);
        CGContextSetLineWidth(gCanvasCtx, strokeWidth);
        CGContextStrokePath(gCanvasCtx);
    } else {
        setCGColorFromARGB(gCanvasCtx, argb, true);
        CGContextFillPath(gCanvasCtx);
    }
    CGPathRelease(p);
}

FCL_JNI_EXPORT void JNICALL
Java_android_graphics_Canvas_nDrawText(JNIEnv *env, jclass clazz, jstring jtext, jfloat x, jfloat y, jfloat maxW, jfloat textSize, jint argb, jboolean bold, jint align) {
    (void)clazz;
    if (!gCanvasCtx || !jtext) return;
    const char *utf = env->GetStringUTFChars(jtext, NULL);
    NSString *str = utf ? [NSString stringWithUTF8String:utf] : @"";
    if (utf) env->ReleaseStringUTFChars(jtext, utf);
    if (str.length == 0) return;

    CTFontRef font = getCachedCTFont(textSize, bold != JNI_FALSE);
    if (!font) return;
    CGFloat comps[4] = {
        ((argb >> 16) & 0xFF) / 255.0,
        ((argb >> 8) & 0xFF) / 255.0,
        (argb & 0xFF) / 255.0,
        ((argb >> 24) & 0xFF) / 255.0
    };
    CGColorSpaceRef cs = gSharedRGBColorSpace ?: CGColorSpaceCreateDeviceRGB();
    CGColorRef cgColor = CGColorCreate(cs, comps);

    NSDictionary *attrs = @{
        (__bridge id)kCTFontAttributeName: (__bridge id)font,
        (__bridge id)kCTForegroundColorAttributeName: (__bridge id)cgColor
    };
    NSArray<NSString *> *paragraphs = [str componentsSeparatedByString:@"\n"];
    CGFloat curY = y;
    CGFloat defaultLineH = MAX(textSize * 1.35, 14.0);

    CGContextSaveGState(gCanvasCtx);
    CGContextSetTextMatrix(gCanvasCtx, CGAffineTransformMakeScale(1.0, -1.0));
    for (NSString *para in paragraphs) {
        if (para.length == 0) {
            curY += defaultLineH;
            continue;
        }
        CFAttributedStringRef attrStr = CFAttributedStringCreate(kCFAllocatorDefault, (__bridge CFStringRef)para, (__bridge CFDictionaryRef)attrs);
        if (maxW > 1.0f) {
            CTTypesetterRef ts = CTTypesetterCreateWithAttributedString(attrStr);
            CFIndex start = 0;
            CFIndex len = CFAttributedStringGetLength(attrStr);
            while (start < len) {
                CFIndex count = CTTypesetterSuggestLineBreak(ts, start, (double)maxW);
                if (count <= 0) count = 1;
                CTLineRef line = CTTypesetterCreateLine(ts, CFRangeMake(start, count));
                CGFloat ascent = 0, descent = 0, leading = 0;
                double lineWidth = CTLineGetTypographicBounds(line, &ascent, &descent, &leading);
                CGFloat drawX = x;
                if (align == 1) drawX = x + MAX(0, (maxW - (CGFloat)lineWidth) * 0.5);
                else if (align == 2) drawX = x + MAX(0, maxW - (CGFloat)lineWidth);
                CGContextSetTextPosition(gCanvasCtx, drawX, curY + ascent);
                CTLineDraw(line, gCanvasCtx);
                CFRelease(line);
                curY += MAX(defaultLineH, ascent + descent + leading);
                start += count;
            }
            CFRelease(ts);
        } else {
            CTLineRef line = CTLineCreateWithAttributedString(attrStr);
            CGFloat ascent = 0, descent = 0, leading = 0;
            double lineWidth = CTLineGetTypographicBounds(line, &ascent, &descent, &leading);
            CGFloat drawX = x;
            if (align == 1 && maxW > 0) drawX = x + MAX(0, (maxW - (CGFloat)lineWidth) * 0.5);
            else if (align == 2 && maxW > 0) drawX = x + MAX(0, maxW - (CGFloat)lineWidth);
            CGContextSetTextPosition(gCanvasCtx, drawX, curY + ascent);
            CTLineDraw(line, gCanvasCtx);
            CFRelease(line);
            curY += MAX(defaultLineH, ascent + descent + leading);
        }
        CFRelease(attrStr);
    }
    CGContextRestoreGState(gCanvasCtx);
    CGColorRelease(cgColor);
}

FCL_JNI_EXPORT jfloat JNICALL
Java_android_graphics_Canvas_nMeasureTextWidth(JNIEnv *env, jclass clazz, jstring jtext, jfloat textSize, jboolean bold) {
    (void)clazz;
    if (!jtext) return 0;
    const char *utf = env->GetStringUTFChars(jtext, NULL);
    NSString *str = utf ? [NSString stringWithUTF8String:utf] : @"";
    if (utf) env->ReleaseStringUTFChars(jtext, utf);
    CTFontRef font = getCachedCTFont(textSize, bold != JNI_FALSE);
    if (!font) return 0;
    NSDictionary *attrs = @{ (__bridge id)kCTFontAttributeName: (__bridge id)font };
    CFAttributedStringRef attrStr = CFAttributedStringCreate(kCFAllocatorDefault, (__bridge CFStringRef)str, (__bridge CFDictionaryRef)attrs);
    CTLineRef line = CTLineCreateWithAttributedString(attrStr);
    double w = CTLineGetTypographicBounds(line, NULL, NULL, NULL);
    CFRelease(line);
    CFRelease(attrStr);
    return (jfloat)ceil(w);
}

FCL_JNI_EXPORT void JNICALL
Java_android_graphics_Canvas_nDrawDrawable(JNIEnv *env, jclass clazz, jstring jname, jfloat l, jfloat t, jfloat r, jfloat b, jint scaleType, jint tintArgb) {
    (void)clazz;
    if (!gCanvasCtx || !jname) return;
    const char *utf = env->GetStringUTFChars(jname, NULL);
    NSString *name = utf ? [NSString stringWithUTF8String:utf] : @"";
    if (utf) env->ReleaseStringUTFChars(jname, utf);
    if (name.length == 0) return;

    CGFloat w = MAX(0, r - l);
    CGFloat h = MAX(0, b - t);
    if (w <= 0 || h <= 0) return;

    CGImageRef cgImg = loadCachedCGImage(name, CGSizeMake(w, h), (uint32_t)tintArgb);
    if (!cgImg) return;

    CGFloat iw = (CGFloat)CGImageGetWidth(cgImg);
    CGFloat ih = (CGFloat)CGImageGetHeight(cgImg);
    CGRect dst = CGRectMake(l, t, w, h);
    if (scaleType == 1 && iw > 0 && ih > 0) {
        CGFloat s = MAX(w / iw, h / ih);
        CGFloat dw = iw * s, dh = ih * s;
        dst = CGRectMake(l + (w - dw) * 0.5, t + (h - dh) * 0.5, dw, dh);
    } else if (scaleType == 2 && iw > 0 && ih > 0) {
        CGFloat s = MIN(w / iw, h / ih);
        CGFloat dw = iw * s, dh = ih * s;
        dst = CGRectMake(l + (w - dw) * 0.5, t + (h - dh) * 0.5, dw, dh);
    }

    CGContextSaveGState(gCanvasCtx);
    CGContextClipToRect(gCanvasCtx, CGRectMake(l, t, w, h));
    CGContextTranslateCTM(gCanvasCtx, dst.origin.x, dst.origin.y + dst.size.height);
    CGContextScaleCTM(gCanvasCtx, 1.0, -1.0);
    CGContextDrawImage(gCanvasCtx, CGRectMake(0, 0, dst.size.width, dst.size.height), cgImg);
    CGContextRestoreGState(gCanvasCtx);
}

// Forward declarations for UIKitNativeBridge JNI exports
extern "C" {
jlong JNICALL Java_android_ios_UIKitNativeBridge_nGetRootContainerHandle(JNIEnv *, jclass);
jlong JNICALL Java_android_ios_UIKitNativeBridge_nCreateView(JNIEnv *, jclass, jint);
void JNICALL Java_android_ios_UIKitNativeBridge_nAddSubview(JNIEnv *, jclass, jlong, jlong);
void JNICALL Java_android_ios_UIKitNativeBridge_nRemoveFromSuperview(JNIEnv *, jclass, jlong);
void JNICALL Java_android_ios_UIKitNativeBridge_nSetFrame(JNIEnv *, jclass, jlong, jfloat, jfloat, jfloat, jfloat);
void JNICALL Java_android_ios_UIKitNativeBridge_nSetBackgroundColor(JNIEnv *, jclass, jlong, jint);
void JNICALL Java_android_ios_UIKitNativeBridge_nSetText(JNIEnv *, jclass, jlong, jstring);
void JNICALL Java_android_ios_UIKitNativeBridge_nSetVisibility(JNIEnv *, jclass, jlong, jboolean);
void JNICALL Java_android_ios_UIKitNativeBridge_nBindClickCallback(JNIEnv *, jclass, jlong, jint);
jboolean JNICALL Java_android_ios_UIKitNativeBridge_nPrepareGraphicsBackend(JNIEnv *, jclass, jint);
void JNICALL Java_android_ios_UIKitNativeBridge_nLog(JNIEnv *, jclass, jstring, jstring);
}

extern "C" void fcl_register_all_jni_natives(void *jniEnvPtr) {
    JNIEnv *env = (JNIEnv *)jniEnvPtr;
    if (!env) return;

    jclass vrCls = env->FindClass("android/view/ViewRootImpl");
    if (vrCls) {
        JNINativeMethod vrMethods[] = {
            {(char *)"nRegisterNativeCallbacks", (char *)"()V", (void *)&Java_android_view_ViewRootImpl_nRegisterNativeCallbacks},
            {(char *)"nGetResourceRootPath", (char *)"()Ljava/lang/String;", (void *)&Java_android_view_ViewRootImpl_nGetResourceRootPath},
        };
        env->RegisterNatives(vrCls, vrMethods, (jint)(sizeof(vrMethods) / sizeof(vrMethods[0])));
        env->DeleteLocalRef(vrCls);
    }

    jclass cvCls = env->FindClass("android/graphics/Canvas");
    if (cvCls) {
        JNINativeMethod cvMethods[] = {
            {(char *)"nBeginFrame", (char *)"(IIF)V", (void *)&Java_android_graphics_Canvas_nBeginFrame},
            {(char *)"nEndFrame", (char *)"()V", (void *)&Java_android_graphics_Canvas_nEndFrame},
            {(char *)"nSave", (char *)"()V", (void *)&Java_android_graphics_Canvas_nSave},
            {(char *)"nRestore", (char *)"()V", (void *)&Java_android_graphics_Canvas_nRestore},
            {(char *)"nTranslate", (char *)"(FF)V", (void *)&Java_android_graphics_Canvas_nTranslate},
            {(char *)"nClipRect", (char *)"(FFFF)V", (void *)&Java_android_graphics_Canvas_nClipRect},
            {(char *)"nDrawRoundRect", (char *)"(FFFFFFIZF)V", (void *)&Java_android_graphics_Canvas_nDrawRoundRect},
            {(char *)"nDrawText", (char *)"(Ljava/lang/String;FFFFIZI)V", (void *)&Java_android_graphics_Canvas_nDrawText},
            {(char *)"nMeasureTextWidth", (char *)"(Ljava/lang/String;FZ)F", (void *)&Java_android_graphics_Canvas_nMeasureTextWidth},
            {(char *)"nDrawDrawable", (char *)"(Ljava/lang/String;FFFFII)V", (void *)&Java_android_graphics_Canvas_nDrawDrawable},
        };
        env->RegisterNatives(cvCls, cvMethods, (jint)(sizeof(cvMethods) / sizeof(cvMethods[0])));
        env->DeleteLocalRef(cvCls);
    }

    jclass uiCls = env->FindClass("android/ios/UIKitNativeBridge");
    if (uiCls) {
        JNINativeMethod uiMethods[] = {
            {(char *)"nGetRootContainerHandle", (char *)"()J", (void *)&Java_android_ios_UIKitNativeBridge_nGetRootContainerHandle},
            {(char *)"nCreateView", (char *)"(I)J", (void *)&Java_android_ios_UIKitNativeBridge_nCreateView},
            {(char *)"nAddSubview", (char *)"(JJ)V", (void *)&Java_android_ios_UIKitNativeBridge_nAddSubview},
            {(char *)"nRemoveFromSuperview", (char *)"(J)V", (void *)&Java_android_ios_UIKitNativeBridge_nRemoveFromSuperview},
            {(char *)"nSetFrame", (char *)"(JFFFF)V", (void *)&Java_android_ios_UIKitNativeBridge_nSetFrame},
            {(char *)"nSetBackgroundColor", (char *)"(JI)V", (void *)&Java_android_ios_UIKitNativeBridge_nSetBackgroundColor},
            {(char *)"nSetText", (char *)"(JLjava/lang/String;)V", (void *)&Java_android_ios_UIKitNativeBridge_nSetText},
            {(char *)"nSetVisibility", (char *)"(JZ)V", (void *)&Java_android_ios_UIKitNativeBridge_nSetVisibility},
            {(char *)"nBindClickCallback", (char *)"(JI)V", (void *)&Java_android_ios_UIKitNativeBridge_nBindClickCallback},
            {(char *)"nPrepareGraphicsBackend", (char *)"(I)Z", (void *)&Java_android_ios_UIKitNativeBridge_nPrepareGraphicsBackend},
            {(char *)"nLog", (char *)"(Ljava/lang/String;Ljava/lang/String;)V", (void *)&Java_android_ios_UIKitNativeBridge_nLog},
        };
        env->RegisterNatives(uiCls, uiMethods, (jint)(sizeof(uiMethods) / sizeof(uiMethods[0])));
        env->DeleteLocalRef(uiCls);
    }
}
