package com.fclios;

import android.app.Activity;
import android.content.Context;
import android.ios.UIKitNativeBridge;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewRootImpl;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import com.tungsten.fcl.FCLApp;
import com.tungsten.fcl.activity.MainActivity;
import com.tungsten.fcl.util.LegalAgreement;
import com.tungsten.fclauncher.utils.FCLPath;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Method;

/**
 * Native iOS OpenJDK 17 bootstrapper that boots the 100% REAL upstream
 * FoldCraftLauncher application (FCLApp -> FCLPath -> MainActivity -> UIManager)
 * directly on our CoreGraphics/CoreText Android View/Canvas engine (Zero DEX).
 */
public final class FCLBootstrap {
    private static FCLApp app;
    private static MainActivity mainActivity;

    public static void main(String[] args) {
        try {
            UIKitNativeBridge.nLog("FCLBootstrap", "Booting 100% upstream FoldCraftLauncher (FCLApp + MainActivity) on OpenJDK 17...");

            Toast.setGlobalSink(msg -> {
                if (msg != null && !msg.isEmpty()) {
                    UIKitNativeBridge.nLog("FCLToast", msg);
                }
            });

            // 1. Initialize real upstream FCLApp (attachBaseContext sets FCLApp.instance)
            Context baseContext = new Context();
            app = new FCLApp();
            try {
                Method attach = FCLApp.class.getDeclaredMethod("attachBaseContext", Context.class);
                attach.setAccessible(true);
                attach.invoke(app, baseContext);
            } catch (Throwable t) {
                UIKitNativeBridge.nLog("FCLBootstrap", "attachBaseContext warning: " + t);
            }
            app.onCreate();

            // 2. Initialize real upstream FCLPath (creates Documents/FCL directories)
            FCLPath.loadPaths(app);
            UIKitNativeBridge.nLog("FCLBootstrap", "FCLPath initialized: FILES_DIR=" + FCLPath.FILES_DIR);

            // 2b. Mark LegalAgreement accepted & skip Android-only POST_NOTIFICATIONS dialog on iOS
            // so MainActivity.onCreate() does not early-return to SplashActivity before UIManager.init().
            LegalAgreement.accept(app);
            app.getSharedPreferences("launcher", Context.MODE_PRIVATE)
               .edit()
               .putBoolean("check_notification_permission", false)
               .apply();

            // 3. Instantiate and launch REAL upstream MainActivity (UIManager + all 8 UIs)
            ViewRootImpl.beginBatch();
            try {
                mainActivity = new MainActivity();
                app.onActivityCreated(mainActivity, null);

                Method onCreate = Activity.class.getDeclaredMethod("onCreate", Bundle.class);
                onCreate.setAccessible(true);
                onCreate.invoke(mainActivity, new Object[]{ null });

                try {
                    Method onStart = Activity.class.getDeclaredMethod("onStart");
                    onStart.setAccessible(true);
                    onStart.invoke(mainActivity);
                } catch (Throwable ignored) {}
                app.onActivityStarted(mainActivity);

                try {
                    Method onResume = Activity.class.getDeclaredMethod("onResume");
                    onResume.setAccessible(true);
                    onResume.invoke(mainActivity);
                } catch (Throwable ignored) {}

                View content = mainActivity.getContentView();
                if (content != null) {
                    if (content.getBackgroundDrawableName() == null) {
                        content.setBackgroundDrawableName("background_light");
                    }
                    ViewRootImpl.getInstance().setView(content);
                    UIKitNativeBridge.nLog("FCLBootstrap", "Attached real upstream MainActivity root view: " + content.getClass().getName());
                } else {
                    UIKitNativeBridge.nLog("FCLBootstrap", "MainActivity contentView was null, inflating activity_main fallback");
                    View fallback = LayoutInflater.inflate(mainActivity, "activity_main");
                    fallback.setBackgroundDrawableName("background_light");
                    ViewRootImpl.getInstance().setView(fallback);
                }
            } finally {
                ViewRootImpl.endBatch(true);
            }
        } catch (Throwable t) {
            StringWriter sw = new StringWriter();
            t.printStackTrace(new PrintWriter(sw));
            String stack = sw.toString();
            UIKitNativeBridge.nLog("FCLBootstrap", "FATAL BOOT ERROR:\n" + stack);

            Context ctx = new Context();
            LinearLayout errBox = new LinearLayout(ctx);
            errBox.setOrientation(LinearLayout.VERTICAL);
            errBox.setBackgroundColor(0xFF181A20);
            errBox.setPadding(24, 24, 24, 24);
            TextView tv = new TextView(ctx);
            tv.setText("FoldCraftLauncher Boot Error:\n" + stack);
            tv.setTextColor(0xFFFF6B6B);
            tv.setTextSize(12f);
            errBox.addView(tv);
            ViewRootImpl.getInstance().setView(errBox);
        }
    }
}
