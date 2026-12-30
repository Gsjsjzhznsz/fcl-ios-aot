package android.opengl;
public class EGL14 {
    public static final int EGL_DEFAULT_DISPLAY = 0, EGL_NONE = 0x3038, EGL_RED_SIZE = 0x3024,
            EGL_GREEN_SIZE = 0x3023, EGL_BLUE_SIZE = 0x3022, EGL_ALPHA_SIZE = 0x3021,
            EGL_DEPTH_SIZE = 0x3025, EGL_RENDERABLE_TYPE = 0x3040, EGL_OPENGL_ES2_BIT = 4,
            EGL_CONTEXT_CLIENT_VERSION = 0x3098, EGL_SURFACE_TYPE = 0x3033, EGL_PBUFFER_BIT = 1,
            EGL_WIDTH = 0x3057, EGL_HEIGHT = 0x3056, EGL_SUCCESS = 0x3000;
    public static final EGLDisplay EGL_NO_DISPLAY = new EGLDisplay();
    public static final EGLContext EGL_NO_CONTEXT = new EGLContext();
    public static final EGLSurface EGL_NO_SURFACE = new EGLSurface();
    public static EGLDisplay eglGetDisplay(int id) { return EGL_NO_DISPLAY; }
    public static boolean eglInitialize(EGLDisplay d, int[] maj, int mo, int[] min, int mio) { return false; }
    public static boolean eglChooseConfig(EGLDisplay d, int[] a, int ao, EGLConfig[] c, int co, int cs, int[] n, int no) { return false; }
    public static EGLContext eglCreateContext(EGLDisplay d, EGLConfig c, EGLContext s, int[] a, int ao) { return EGL_NO_CONTEXT; }
    public static EGLSurface eglCreatePbufferSurface(EGLDisplay d, EGLConfig c, int[] a, int ao) { return EGL_NO_SURFACE; }
    public static EGLSurface eglCreateWindowSurface(EGLDisplay d, EGLConfig c, Object win, int[] a, int ao) { return EGL_NO_SURFACE; }
    public static boolean eglMakeCurrent(EGLDisplay d, EGLSurface draw, EGLSurface read, EGLContext ctx) { return false; }
    public static boolean eglSwapBuffers(EGLDisplay d, EGLSurface s) { return false; }
    public static boolean eglDestroySurface(EGLDisplay d, EGLSurface s) { return true; }
    public static boolean eglDestroyContext(EGLDisplay d, EGLContext c) { return true; }
    public static boolean eglTerminate(EGLDisplay d) { return true; }
    public static int eglGetError() { return EGL_SUCCESS; }


    public static boolean eglReleaseThread() { return true; }

}
