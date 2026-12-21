package com.tungsten.fclauncher.utils;
import android.content.Context;
public final class FCLPath {
    public static String FILES_DIR = System.getProperty("user.home", "/tmp") + "/Documents/fcl";
    public static String CACHE_DIR = FILES_DIR + "/cache";
    public static String LOG_DIR = FILES_DIR + "/logs";
    public static String RUNTIME_DIR = FILES_DIR + "/runtime";
    public static String JAVA_PATH = RUNTIME_DIR + "/java";
    public static String LWJGL_DIR = RUNTIME_DIR + "/lwjgl";
    public static String CACIOCAVALLO_8_DIR = RUNTIME_DIR + "/caciocavallo";
    public static String CACIOCAVALLO_17_DIR = RUNTIME_DIR + "/caciocavallo17";
    public static String LIB_PATCHER_PATH = RUNTIME_DIR + "/MioLibPatcher.jar";
    public static String MIO_LAUNCH_WRAPPER = RUNTIME_DIR + "/MioLaunchWrapper.jar";
    public static void loadPaths(Context context) {}
}
