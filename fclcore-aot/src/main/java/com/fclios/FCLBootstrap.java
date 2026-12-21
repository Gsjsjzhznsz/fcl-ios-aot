package com.fclios;

import android.ios.UIKitNativeBridge;
import com.tungsten.fclauncher.utils.FCLPath;

/**
 * In-process OpenJDK 17 entry point for FCL iOS (Zero DEX).
 * Boots upstream FCLCore + OpenGL ES (ANGLE) / Vulkan (MoltenVK) backend and connects to iOS UIKit via JNI.
 */
public final class FCLBootstrap {
    public static void main(String[] args) {
        String rendererId = System.getProperty("fcl.renderer", "GL4ES");
        String apiFamily = System.getProperty("fcl.renderer.api", "OpenGL ES");
        int backendCode = "Vulkan".equalsIgnoreCase(apiFamily)
                ? UIKitNativeBridge.GRAPHICS_BACKEND_VULKAN
                : UIKitNativeBridge.GRAPHICS_BACKEND_GLES;

        try {
            UIKitNativeBridge.nLog("FCLBootstrap",
                    "In-process OpenJDK 17 started (Zero DEX). Renderer=" + rendererId + " [" + apiFamily + "]");
            boolean gfxReady = UIKitNativeBridge.nPrepareGraphicsBackend(backendCode);
            UIKitNativeBridge.nLog("FCLBootstrap",
                    "Graphics backend prepared=" + gfxReady + ", SHARED_COMMON_DIR=" + FCLPath.SHARED_COMMON_DIR);
        } catch (UnsatisfiedLinkError e) {
            System.out.println("[FCLBootstrap] JNI UIKit bridge not bound yet: " + e.getMessage());
        }
    }
}
