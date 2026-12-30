package android.opengl;
public class Matrix {
    public static void setIdentityM(float[] sm, int smOffset) {
        for (int i = 0; i < 16; i++) sm[smOffset + i] = (i % 5 == 0) ? 1f : 0f;
    }
    public static void setLookAtM(float[] rm, int rmOffset, float eyeX, float eyeY, float eyeZ, float centerX, float centerY, float centerZ, float upX, float upY, float upZ) { setIdentityM(rm, rmOffset); }
    public static void perspectiveM(float[] m, int offset, float fovy, float aspect, float zNear, float zFar) { setIdentityM(m, offset); }
    public static void frustumM(float[] m, int offset, float l, float r, float b, float t, float n, float f) { setIdentityM(m, offset); }
    public static void multiplyMM(float[] result, int resultOffset, float[] lhs, int lhsOffset, float[] rhs, int rhsOffset) {}
    public static void translateM(float[] m, int mOffset, float x, float y, float z) {}
    public static void rotateM(float[] m, int mOffset, float a, float x, float y, float z) {}
    public static void scaleM(float[] m, int mOffset, float x, float y, float z) {}
}
