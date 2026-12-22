package com.fclios;

import android.content.Context;
import android.graphics.Canvas;
import android.ios.UIKitNativeBridge;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewRootImpl;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.tungsten.fclauncher.utils.FCLPath;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;

/**
 * Real in-process OpenJDK 17 Android UI runtime for Fold Craft Launcher on iOS (Zero DEX).
 */
public final class FCLBootstrap {
    static {
        // Bind the already-loaded iOS FCLiOS executable into HotSpot's JNI NativeLibraries table
        // so all Java_android_graphics_Canvas_* / ViewRootImpl_* / UIKitNativeBridge_* resolve!
        String execPath = System.getProperty("fcl.ios.exec", "");
        if (execPath != null && !execPath.isEmpty()) {
            try {
                System.load(execPath);
            } catch (Throwable t) {
                System.err.println("[FCLBootstrap] System.load(" + execPath + ") warning: " + t);
            }
        }
    }

    private static final String[][] RENDERERS = {
        {"NGGL4ES", "Krypton Wrapper (NG-GL4ES)", "OpenGL ES", "libng_gl4es / ANGLE"},
        {"GL4ES", "Holy-GL4ES", "OpenGL ES", "libgl4es_114 / ANGLE"},
        {"MOBILEGLUES", "MobileGlues", "OpenGL ES", "libmobileglues / ANGLE"},
        {"VGPU", "VGPU", "OpenGL ES", "libvgpu / ANGLE"},
        {"ZINK", "Zink", "Vulkan", "libglxshim / MoltenVK"}
    };

    private static Context appContext;
    private static View rootView;
    private static ViewGroup uiLayout;
    private static TextView dynamicIsland;
    private static TextView versionHint;
    private static TextView startText;
    private static final Map<String, ImageView> menuButtons = new LinkedHashMap<>();
    private static int selectedRendererIdx = 1;
    private static String activeTab = "home";

    public static void main(String[] args) {
        try {
            appContext = new Context();
            UIKitNativeBridge.nLog("FCLBootstrap", "Booting native Android ViewRootImpl on OpenJDK 17 (Zero DEX), FILES_DIR=" + FCLPath.FILES_DIR);

            rootView = LayoutInflater.inflate(appContext, "activity_main");
            rootView.setBackgroundDrawableName("background_light");

            View leftMenu = rootView.findViewByStringId("left_menu");
            if (leftMenu != null) {
                leftMenu.setBackgroundColor(0xC8F4F4F4);
                leftMenu.setBackgroundCornerRadius(8f);
            }
            View rightMenu = rootView.findViewByStringId("right_menu");
            if (rightMenu != null) {
                rightMenu.setBackgroundColor(0xD8F4F4F4);
                rightMenu.setBackgroundCornerRadius(10f);
            }

            View v = rootView.findViewByStringId("ui_layout");
            if (v instanceof ViewGroup) uiLayout = (ViewGroup) v;
            View island = rootView.findViewByStringId("title");
            if (island instanceof TextView) dynamicIsland = (TextView) island;

            String[] tabs = {"home", "manage", "download", "controller", "multiplayer", "setting", "back"};
            for (String id : tabs) {
                View btn = rootView.findViewByStringId(id);
                if (btn instanceof ImageView) {
                    ImageView iv = (ImageView) btn;
                    menuButtons.put(id, iv);
                    iv.setOnClickListener(clicked -> {
                        if ("back".equals(id)) selectTab("home");
                        else selectTab(id);
                    });
                }
            }

            View avatar = rootView.findViewByStringId("avatar");
            if (avatar instanceof ImageView) {
                ((ImageView) avatar).setImageDrawableName("img_app");
            }
            View accName = rootView.findViewByStringId("account_name");
            if (accName instanceof TextView) {
                ((TextView) accName).setText("Steve");
                ((TextView) accName).setTextAlign(Canvas.ALIGN_CENTER);
            }
            View accHint = rootView.findViewByStringId("account_hint");
            if (accHint instanceof TextView) {
                ((TextView) accHint).setText(LayoutInflater.resolveString("@string/account_methods_offline"));
                ((TextView) accHint).setTextAlign(Canvas.ALIGN_CENTER);
            }

            View versionCard = rootView.findViewByStringId("version_card");
            if (versionCard != null) {
                versionCard.setBackgroundColor(0xDCFFFFFF);
                versionCard.setBackgroundCornerRadius(8f);
                versionCard.setOnClickListener(clicked -> selectTab("manage"));
            }
            View vIcon = rootView.findViewByStringId("icon");
            if (vIcon instanceof ImageView) {
                ((ImageView) vIcon).setImageDrawableName("img_grass");
            }
            View vName = rootView.findViewByStringId("version_name");
            if (vName instanceof TextView) {
                ((TextView) vName).setText("1.21.1-Fabric");
            }
            View vHint = rootView.findViewByStringId("version_hint");
            if (vHint instanceof TextView) {
                versionHint = (TextView) vHint;
                versionHint.setVisibility(View.VISIBLE);
                versionHint.setTextColor(0xFF4E5B73);
                updateRendererHint();
            }
            View goSetting = rootView.findViewByStringId("go_setting");
            if (goSetting != null) {
                goSetting.setOnClickListener(clicked -> selectTab("setting"));
            }
            View vProgress = rootView.findViewByStringId("version_progress");
            if (vProgress != null) vProgress.setVisibility(View.GONE);

            View startBtn = rootView.findViewByStringId("start");
            if (startBtn != null) {
                startBtn.setBackgroundColor(0xF07797CF);
                startBtn.setBackgroundCornerRadius(8f);
                startBtn.setOnClickListener(clicked -> onStartGame());
            }
            View iconStart = rootView.findViewByStringId("icon_start");
            if (iconStart instanceof ImageView) {
                ((ImageView) iconStart).setImageDrawableName("ic_start");
                ((ImageView) iconStart).setImageTintColor(0xFFFFFFFF);
            }
            View ts = rootView.findViewByStringId("text_start");
            if (ts instanceof TextView) {
                startText = (TextView) ts;
                startText.setTextColor(0xFFFFFFFF);
                startText.setText(LayoutInflater.resolveString("@string/launch"));
            }

            selectTab("home");
            ViewRootImpl.getInstance().setView(rootView);
            new CountDownLatch(1).await();
        } catch (Throwable t) {
            t.printStackTrace();
        }
    }

    private static void updateRendererHint() {
        if (versionHint != null) {
            String[] r = RENDERERS[selectedRendererIdx];
            versionHint.setText(r[1] + " (" + r[2] + ")");
        }
    }

    private static void selectTab(String tabId) {
        activeTab = tabId;
        for (Map.Entry<String, ImageView> e : menuButtons.entrySet()) {
            boolean sel = e.getKey().equals(tabId);
            e.getValue().setSelected(sel);
            e.getValue().setBackgroundColor(sel ? 0x387797CF : 0x00000000);
        }

        if (dynamicIsland != null) {
            switch (tabId) {
                case "home": dynamicIsland.setText("Fold Craft Launcher"); break;
                case "manage": dynamicIsland.setText(LayoutInflater.resolveString("@string/version")); break;
                case "download": dynamicIsland.setText(LayoutInflater.resolveString("@string/download")); break;
                case "controller": dynamicIsland.setText(LayoutInflater.resolveString("@string/controller")); break;
                case "multiplayer": dynamicIsland.setText(LayoutInflater.resolveString("@string/multiplayer")); break;
                case "setting": dynamicIsland.setText(LayoutInflater.resolveString("@string/setting")); break;
            }
        }

        if (uiLayout == null) return;
        uiLayout.removeAllViews();

        if ("setting".equals(tabId)) {
            uiLayout.addView(buildRendererSettingView());
            return;
        }

        String layoutName = "ui_" + tabId;
        View page = LayoutInflater.inflate(appContext, layoutName);
        page.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        if ("home".equals(tabId)) {
            View skin = page.findViewByStringId("skin_viewer");
            if (skin instanceof ViewGroup) {
                ImageView avatar = new ImageView(appContext);
                avatar.setImageDrawableName("img_app");
                ViewGroup.LayoutParams lp = new ViewGroup.LayoutParams(120, 120);
                lp.startToStartOf = "parent";
                lp.endToEndOf = "parent";
                lp.topToTopOf = "parent";
                lp.bottomToBottomOf = "parent";
                avatar.setLayoutParams(lp);
                ((ViewGroup) skin).addView(avatar);
            }
        }
        uiLayout.addView(page);
    }

    private static View buildRendererSettingView() {
        LinearLayout panel = new LinearLayout(appContext);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(16, 16, 16, 16);
        panel.setSpacing(10);
        panel.setBackgroundColor(0xE8F8F8F8);
        panel.setBackgroundCornerRadius(10f);
        ViewGroup.LayoutParams plp = new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT);
        plp.marginLeft = 12;
        plp.marginRight = 12;
        plp.marginTop = 12;
        plp.marginBottom = 56;
        panel.setLayoutParams(plp);

        TextView header = new TextView(appContext);
        header.setText("FCL 渲染器设置（OpenGL ES / Vulkan 后端）");
        header.setTextSize(16f);
        header.setBold(true);
        header.setTextColor(0xFF111111);
        header.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        panel.addView(header);

        for (int i = 0; i < RENDERERS.length; i++) {
            final int idx = i;
            String[] r = RENDERERS[i];
            boolean sel = (i == selectedRendererIdx);
            TextView row = new TextView(appContext);
            row.setText((sel ? "● " : "○ ") + r[1] + "  [" + r[2] + "]  —  " + r[3]);
            row.setTextSize(13.5f);
            row.setBold(sel);
            row.setTextColor(sel ? 0xFFFFFFFF : 0xFF1A1A1A);
            row.setBackgroundColor(sel ? 0xEB7797CF : 0xFFFFFFFF);
            row.setBackgroundCornerRadius(8f);
            row.setPadding(12, 10, 12, 10);
            row.setBorder(sel ? 0xFF4E77C1 : 0x33000000, sel ? 1.5f : 0.8f);
            row.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            row.setOnClickListener(clicked -> {
                selectedRendererIdx = idx;
                updateRendererHint();
                selectTab("setting");
            });
            panel.addView(row);
        }
        return panel;
    }

    private static void onStartGame() {
        String[] r = RENDERERS[selectedRendererIdx];
        int backend = "Vulkan".equals(r[2])
                ? UIKitNativeBridge.GRAPHICS_BACKEND_VULKAN
                : UIKitNativeBridge.GRAPHICS_BACKEND_GLES;
        boolean ok = UIKitNativeBridge.nPrepareGraphicsBackend(backend);
        if (dynamicIsland != null) {
            dynamicIsland.setText(ok
                    ? ("渲染后端就绪: " + r[1] + " [" + r[2] + "]")
                    : ("后端加载失败: " + r[1]));
        }
        if (ok && startText != null) {
            startText.setText("已就绪");
        }
    }
}
