package android.opengl;
import java.nio.*;
public class GLES20 {
    public static final int GL_VERTEX_SHADER = 0x8B31, GL_FRAGMENT_SHADER = 0x8B30, GL_COLOR_BUFFER_BIT = 0x4000,
            GL_DEPTH_BUFFER_BIT = 0x100, GL_DEPTH_TEST = 0xB71, GL_CULL_FACE = 0xB44, GL_BLEND = 0xBE2,
            GL_SRC_ALPHA = 0x302, GL_ONE_MINUS_SRC_ALPHA = 0x303, GL_TEXTURE_2D = 0xDE1, GL_TEXTURE0 = 0x84C0,
            GL_TEXTURE_MIN_FILTER = 0x2801, GL_TEXTURE_MAG_FILTER = 0x2800, GL_NEAREST = 0x2600, GL_LINEAR = 0x2601,
            GL_TEXTURE_WRAP_S = 0x2802, GL_TEXTURE_WRAP_T = 0x2803, GL_CLAMP_TO_EDGE = 0x812F,
            GL_FLOAT = 0x1406, GL_UNSIGNED_SHORT = 0x1403, GL_TRIANGLES = 4, GL_COMPILE_STATUS = 0x8B81, GL_LINK_STATUS = 0x8B82;
    public static void glClearColor(float r, float g, float b, float a) {}
    public static void glClear(int mask) {}
    public static void glViewport(int x, int y, int w, int h) {}
    public static void glEnable(int cap) {}
    public static void glDisable(int cap) {}
    public static void glBlendFunc(int s, int d) {}
    public static int glCreateProgram() { return 1; }
    public static int glCreateShader(int type) { return 1; }
    public static void glShaderSource(int shader, String src) {}
    public static void glCompileShader(int shader) {}
    public static void glGetShaderiv(int s, int p, int[] params, int off) { if (params != null && params.length > off) params[off] = 1; }
    public static String glGetShaderInfoLog(int s) { return ""; }
    public static void glAttachShader(int p, int s) {}
    public static void glLinkProgram(int p) {}
    public static void glGetProgramiv(int p, int pname, int[] params, int off) { if (params != null && params.length > off) params[off] = 1; }
    public static void glUseProgram(int p) {}
    public static void glDeleteShader(int s) {}
    public static void glDeleteProgram(int p) {}
    public static int glGetAttribLocation(int p, String name) { return 0; }
    public static int glGetUniformLocation(int p, String name) { return 0; }
    public static void glEnableVertexAttribArray(int i) {}
    public static void glDisableVertexAttribArray(int i) {}
    public static void glVertexAttribPointer(int idx, int size, int type, boolean norm, int stride, Buffer ptr) {}
    public static void glUniformMatrix4fv(int loc, int count, boolean transpose, float[] value, int offset) {}
    public static void glUniform1i(int loc, int x) {}
    public static void glUniform1f(int loc, float x) {}
    public static void glUniform3f(int loc, float x, float y, float z) {}
    public static void glUniform4f(int loc, float x, float y, float z, float w) {}
    public static void glGenTextures(int n, int[] textures, int offset) {}
    public static void glDeleteTextures(int n, int[] textures, int offset) {}
    public static void glActiveTexture(int tex) {}
    public static void glBindTexture(int target, int tex) {}
    public static void glTexParameteri(int target, int pname, int param) {}
    public static void glDrawArrays(int mode, int first, int count) {}
    public static void glDrawElements(int mode, int count, int type, Buffer indices) {}


    public static final int GL_ARRAY_BUFFER = 0x8892, GL_ELEMENT_ARRAY_BUFFER = 0x8893,
            GL_STATIC_DRAW = 0x88E4, GL_DYNAMIC_DRAW = 0x88E8, GL_RGBA = 0x1908, GL_UNSIGNED_BYTE = 0x1401,
            GL_FRAMEBUFFER = 0x8D40, GL_COLOR_ATTACHMENT0 = 0x8CE0, GL_RENDERBUFFER = 0x8D41,
            GL_DEPTH_ATTACHMENT = 0x8D00, GL_DEPTH_COMPONENT16 = 0x81A5, GL_NO_ERROR = 0;
    public static void glGenBuffers(int n, int[] buffers, int offset) {}
    public static void glDeleteBuffers(int n, int[] buffers, int offset) {}
    public static void glBindBuffer(int target, int buffer) {}
    public static void glBufferData(int target, int size, Buffer data, int usage) {}
    public static void glVertexAttribPointer(int idx, int size, int type, boolean norm, int stride, int offset) {}
    public static void glDrawElements(int mode, int count, int type, int offset) {}
    public static int glGetError() { return 0; }



    public static final int GL_LEQUAL = 0x0203, GL_LESS = 0x0201;
    public static void glDepthFunc(int func) {}
    public static void glDepthMask(boolean flag) {}



    public static final int GL_RENDERER = 0x1F01, GL_VENDOR = 0x1F00, GL_VERSION = 0x1F02, GL_EXTENSIONS = 0x1F03;
    public static String glGetString(int name) { return "Apple GPU (ANGLE)"; }



    public static final int GL_ONE = 1;
    public static void glVertexAttrib3f(int index, float x, float y, float z) {}
    public static String glGetProgramInfoLog(int program) { return ""; }

}
