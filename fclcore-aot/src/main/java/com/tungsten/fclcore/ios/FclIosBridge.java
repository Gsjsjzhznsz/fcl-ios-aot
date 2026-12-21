package com.tungsten.fclcore.ios;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Native AOT entry facade exposed from MobiVM (RoboVM) to the Swift/ObjC iOS host.
 * Responsible for invoking upstream fclcore logic (version resolution, auth, modpacks,
 * and launch argument assembly) and handing the final JVM argument vector to the
 * in-process iOS OpenJDK runner (InProcessJVM.m).
 */
public final class FclIosBridge {

    private static File gameRootDir;

    public static void initialize(String documentsDir) {
        gameRootDir = new File(documentsDir, ".minecraft");
        if (!gameRootDir.exists()) {
            gameRootDir.mkdirs();
        }
        System.out.println("[FclIosBridge] Initialized game root: " + gameRootDir.getAbsolutePath());
    }

    /**
     * Builds the JVM + Minecraft launch arguments for in-process iOS execution.
     * In the next step, wire this directly to upstream DefaultGameRepository / DefaultLauncher
     * once android.* shims for your target FCL commit are finalized.
     */
    public static String[] buildInProcessLaunchArgs(
            String versionId,
            String playerName,
            String rendererMode,
            int maxHeapMb) {
        List<String> args = new ArrayList<>();
        args.add("-Xms256m");
        args.add("-Xmx" + Math.max(512, maxHeapMb) + "m");
        args.add("-Dorg.lwjgl.opengl.libname=" + ("vulkan".equals(rendererMode) ? "libzink_vk.dylib" : "libgl4es_angle.dylib"));
        args.add("-Dfcl.ios.renderer=" + rendererMode);
        args.add("-Dfcl.ios.gameDir=" + (gameRootDir != null ? gameRootDir.getAbsolutePath() : ""));
        args.add("-Dfcl.ios.version=" + versionId);
        args.add("-Dfcl.ios.player=" + playerName);
        return args.toArray(new String[0]);
    }
}
