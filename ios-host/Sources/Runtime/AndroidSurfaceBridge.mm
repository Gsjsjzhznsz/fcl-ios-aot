#import "AndroidSurfaceBridge.h"
#import "GraphicsBridge.h"
#import <CoreGraphics/CoreGraphics.h>
#import <CoreText/CoreText.h>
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

// MARK: - Minimal VectorDrawable XML Parser (CoreGraphics CGPath)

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

static UIImage *loadCachedDrawable(NSString *name, CGSize targetSize, uint32_t tintARGB) {
    if (!gImageCache) gImageCache = [NSMutableDictionary dictionary];
    NSString *key = [NSString stringWithFormat:@"%@_%dx%d_%u", name, (int)targetSize.width, (int)targetSize.height, tintARGB];
    UIImage *cached = gImageCache[key];
    if (cached) return cached;

    NSString *resDir = [[[NSBundle mainBundle] bundlePath] stringByAppendingPathComponent:@"fcl-res/drawable"];
    NSFileManager *fm = [NSFileManager defaultManager];

    // 1. Raster images (.png, .jpg, .webp)
    for (NSString *ext in @[@"png", @"jpg", @"jpeg", @"webp"]) {
        NSString *p = [resDir stringByAppendingPathComponent:[NSString stringWithFormat:@"%@.%@", name, ext]];
        if ([fm fileExistsAtPath:p]) {
            UIImage *img = [UIImage imageWithContentsOfFile:p];
            if (img) {
                gImageCache[key] = img;
                return img;
            }
        }
    }

    // 2. VectorDrawable XML
    NSString *xmlPath = [resDir stringByAppendingPathComponent:[NSString stringWithFormat:@"%@.xml", name]];
    NSData *data = [NSData dataWithContentsOfFile:xmlPath];
    if (data) {
        FCLVectorPathParser *delegate = [[FCLVectorPathParser alloc] init];
        NSXMLParser *parser = [[NSXMLParser alloc] initWithData:data];
        parser.delegate = delegate;
        [parser parse];
        if (delegate.isVector && delegate.pathDatas.count > 0) {
            CGFloat w = MAX(16.0, targetSize.width);
            CGFloat h = MAX(16.0, targetSize.height);
            UIGraphicsImageRendererFormat *fmt = [[UIGraphicsImageRendererFormat alloc] init];
            fmt.scale = gCanvasDensity;
            fmt.opaque = NO;
            UIGraphicsImageRenderer *renderer = [[UIGraphicsImageRenderer alloc] initWithSize:CGSizeMake(w, h) format:fmt];
            UIImage *vecImg = [renderer imageWithActions:^(UIGraphicsImageRendererContext *ctx) {
                CGContextRef cg = ctx.CGContext;
                CGContextScaleCTM(cg, w / MAX(1.0, delegate.viewportW), h / MAX(1.0, delegate.viewportH));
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
            }];
            if (vecImg) {
                gImageCache[key] = vecImg;
                return vecImg;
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

// MARK: - FCLAndroidSurfaceView (Native iOS Framebuffer + Touch Host)

@implementation FCLAndroidSurfaceView

+ (nullable instancetype)sharedSurface {
    return gSurfaceView;
}

- (instancetype)initWithFrame:(CGRect)frame {
    self = [super initWithFrame:frame];
    if (self) {
        gSurfaceView = self;
        self.backgroundColor = [UIColor blackColor];
        self.multipleTouchEnabled = YES;
        self.contentScaleFactor = [UIScreen mainScreen].scale;
    }
    return self;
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

    dispatch_async(dispatch_get_global_queue(QOS_CLASS_USER_INTERACTIVE, 0), ^{
        JNIEnv *env = NULL;
        bool attached = false;
        if (gJavaVM->GetEnv((void **)&env, JNI_VERSION_1_6) != JNI_OK) {
            if (gJavaVM->AttachCurrentThread((void **)&env, NULL) != JNI_OK) return;
            attached = true;
        }
        env->CallStaticVoidMethod(gViewRootClass, gOnSurfaceChangedMethod, (jint)w, (jint)h, (jfloat)density);
        if (env->ExceptionCheck()) env->ExceptionClear();
        if (attached) gJavaVM->DetachCurrentThread();
    });
}

- (void)forwardTouchAction:(int)action touches:(NSSet<UITouch *> *)touches {
    if (!gJavaVM || !gViewRootClass || !gDispatchTouchMethod) return;
    UITouch *t = [touches anyObject];
    if (!t) return;
    CGPoint pt = [t locationInView:self];
    float x = (float)pt.x;
    float y = (float)pt.y;

    dispatch_async(dispatch_get_global_queue(QOS_CLASS_USER_INTERACTIVE, 0), ^{
        JNIEnv *env = NULL;
        bool attached = false;
        if (gJavaVM->GetEnv((void **)&env, JNI_VERSION_1_6) != JNI_OK) {
            if (gJavaVM->AttachCurrentThread((void **)&env, NULL) != JNI_OK) return;
            attached = true;
        }
        env->CallStaticVoidMethod(gViewRootClass, gDispatchTouchMethod, (jint)action, (jfloat)x, (jfloat)y);
        if (env->ExceptionCheck()) env->ExceptionClear();
        if (attached) gJavaVM->DetachCurrentThread();
    });
}

- (void)touchesBegan:(NSSet<UITouch *> *)touches withEvent:(UIEvent *)event {
    [self forwardTouchAction:0 touches:touches]; // MotionEvent.ACTION_DOWN
}
- (void)touchesMoved:(NSSet<UITouch *> *)touches withEvent:(UIEvent *)event {
    [self forwardTouchAction:2 touches:touches]; // MotionEvent.ACTION_MOVE
}
- (void)touchesEnded:(NSSet<UITouch *> *)touches withEvent:(UIEvent *)event {
    [self forwardTouchAction:1 touches:touches]; // MotionEvent.ACTION_UP
}
- (void)touchesCancelled:(NSSet<UITouch *> *)touches withEvent:(UIEvent *)event {
    [self forwardTouchAction:3 touches:touches]; // MotionEvent.ACTION_CANCEL
}

@end

// MARK: - JNI Exports for android.view.ViewRootImpl & android.graphics.Canvas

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
    // Flip to Android top-left coordinate system in dp units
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
            surface.layer.contents = (__bridge id)img;
            surface.layer.contentsScale = gCanvasDensity;
        }
        CGImageRelease(img);
    });
}

FCL_JNI_EXPORT void JNICALL
Java_android_graphics_Canvas_nSave(JNIEnv *env, jclass clazz) {
    (void)env; (void)clazz;
    if (gCanvasCtx) CGContextSaveGState(gCanvasCtx);
}

FCL_JNI_EXPORT void JNICALL
Java_android_graphics_Canvas_nRestore(JNIEnv *env, jclass clazz) {
    (void)env; (void)clazz;
    if (gCanvasCtx) CGContextRestoreGState(gCanvasCtx);
}

FCL_JNI_EXPORT void JNICALL
Java_android_graphics_Canvas_nTranslate(JNIEnv *env, jclass clazz, jfloat dx, jfloat dy) {
    (void)env; (void)clazz;
    if (gCanvasCtx) CGContextTranslateCTM(gCanvasCtx, dx, dy);
}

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

    UIFont *font = bold ? [UIFont boldSystemFontOfSize:textSize] : [UIFont systemFontOfSize:textSize];
    CGFloat a = ((argb >> 24) & 0xFF) / 255.0;
    CGFloat r = ((argb >> 16) & 0xFF) / 255.0;
    CGFloat g = ((argb >> 8) & 0xFF) / 255.0;
    CGFloat b = (argb & 0xFF) / 255.0;
    UIColor *color = [UIColor colorWithRed:r green:g blue:b alpha:a];

    NSMutableParagraphStyle *ps = [[NSMutableParagraphStyle alloc] init];
    ps.alignment = (align == 1) ? NSTextAlignmentCenter : ((align == 2) ? NSTextAlignmentRight : NSTextAlignmentLeft);
    ps.lineBreakMode = NSLineBreakByTruncatingTail;

    NSDictionary *attrs = @{
        NSFontAttributeName: font,
        NSForegroundColorAttributeName: color,
        NSParagraphStyleAttributeName: ps
    };

    UIGraphicsPushContext(gCanvasCtx);
    CGRect drawRect = CGRectMake(x, y, maxW > 0 ? maxW : 2000, 1000);
    [str drawWithRect:drawRect options:NSStringDrawingUsesLineFragmentOrigin | NSStringDrawingTruncatesLastVisibleLine attributes:attrs context:nil];
    UIGraphicsPopContext();
}

FCL_JNI_EXPORT jfloat JNICALL
Java_android_graphics_Canvas_nMeasureTextWidth(JNIEnv *env, jclass clazz, jstring jtext, jfloat textSize, jboolean bold) {
    (void)clazz;
    if (!jtext) return 0;
    const char *utf = env->GetStringUTFChars(jtext, NULL);
    NSString *str = utf ? [NSString stringWithUTF8String:utf] : @"";
    if (utf) env->ReleaseStringUTFChars(jtext, utf);
    UIFont *font = bold ? [UIFont boldSystemFontOfSize:textSize] : [UIFont systemFontOfSize:textSize];
    CGSize sz = [str sizeWithAttributes:@{NSFontAttributeName: font}];
    return (jfloat)ceil(sz.width);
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

    UIImage *img = loadCachedDrawable(name, CGSizeMake(w, h), (uint32_t)tintArgb);
    if (!img) return;

    CGRect dst = CGRectMake(l, t, w, h);
    if (scaleType == 1) {
        // CENTER_CROP (aspectFill, e.g. wallpaper)
        CGFloat iw = img.size.width, ih = img.size.height;
        if (iw > 0 && ih > 0) {
            CGFloat s = MAX(w / iw, h / ih);
            CGFloat dw = iw * s, dh = ih * s;
            dst = CGRectMake(l + (w - dw) * 0.5, t + (h - dh) * 0.5, dw, dh);
        }
    } else if (scaleType == 2) {
        // FIT_CENTER (aspectFit)
        CGFloat iw = img.size.width, ih = img.size.height;
        if (iw > 0 && ih > 0) {
            CGFloat s = MIN(w / iw, h / ih);
            CGFloat dw = iw * s, dh = ih * s;
            dst = CGRectMake(l + (w - dw) * 0.5, t + (h - dh) * 0.5, dw, dh);
        }
    }

    UIGraphicsPushContext(gCanvasCtx);
    CGContextSaveGState(gCanvasCtx);
    CGContextClipToRect(gCanvasCtx, CGRectMake(l, t, w, h));
    [img drawInRect:dst];
    CGContextRestoreGState(gCanvasCtx);
    UIGraphicsPopContext();
}
