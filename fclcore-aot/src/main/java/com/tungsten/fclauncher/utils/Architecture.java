package com.tungsten.fclauncher.utils;
public final class Architecture {
    public static final int ARCH_ARM = 1;
    public static final int ARCH_ARM64 = 2;
    public static final int ARCH_X86 = 3;
    public static final int ARCH_X86_64 = 4;
    public static boolean is32BitsDevice() { return false; }
    public static int getDeviceArchitecture() { return ARCH_ARM64; }
}
