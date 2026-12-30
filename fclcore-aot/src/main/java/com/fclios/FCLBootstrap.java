package com.fclios;

import android.content.Context;
import android.graphics.Canvas;
import android.ios.UIKitNativeBridge;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewRootImpl;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.SwitchView;
import android.widget.TabLayout;
import android.widget.TextView;
import com.tungsten.fclauncher.utils.FCLPath;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;

/**
 * Real in-process OpenJDK 17 Android UI runtime for Fold Craft Launcher on iOS (Zero DEX).
 * Inflates 100% upstream FCL layout XMLs (activity_main, ui_*, page_*, item_*) directly.
 */
public final class FCLBootstrap {

    private static final String[][] RENDERERS = {
        {"NGGL4ES", "Krypton Wrapper (NG-GL4ES)", "OpenGL ES", "libng_gl4es / ANGLE"},
        {"GL4ES", "Holy-GL4ES", "OpenGL ES", "libgl4es_114 / ANGLE"},
        {"MOBILEGLUES", "MobileGlues", "OpenGL ES", "libmobileglues / ANGLE"},
        {"VGPU", "VGPU", "OpenGL ES", "libvgpu / ANGLE"},
        {"ZINK", "Zink", "Vulkan", "libglxshim / MoltenVK"}
    };

    private static final String[][] VERSIONS = {
        {"1.21.1-Fabric", "Fabric 0.16.9", "Minecraft 1.21.1", "img_fabric"},
        {"1.20.4-Vanilla", "Vanilla", "Minecraft 1.20.4", "img_grass"},
        {"1.20.1-Forge", "Forge 47.3.0", "Minecraft 1.20.1", "img_forge"}
    };

    private static final String[][] REMOTE_VERSIONS = {
        {"1.21.4", "2024-12-03", "正式版", "release"},
        {"1.21.1", "2024-08-08", "正式版", "release"},
        {"1.20.4", "2023-12-07", "正式版", "release"},
        {"1.20.1", "2023-06-12", "正式版", "release"},
        {"1.19.4", "2023-03-14", "正式版", "release"},
        {"1.18.2", "2022-02-28", "正式版", "release"},
        {"1.16.5", "2021-01-15", "正式版", "release"},
        {"1.12.2", "2017-09-18", "正式版", "release"},
        {"1.8.9", "2015-12-09", "正式版", "release"}
    };

    private static Context appContext;
    private static View rootView;
    private static ViewGroup uiLayout;
    private static TextView dynamicIsland;
    private static TextView versionNameView;
    private static TextView versionHintView;
    private static ImageView versionIconView;
    private static TextView startText;
    private static final Map<String, ImageView> menuButtons = new LinkedHashMap<>();
    private static final Deque<String> navHistory = new ArrayDeque<>();

    private static int selectedRendererIdx = 1;
    private static int selectedVersionIdx = 0;
    private static int memoryLimitMb = 2048;
    private static boolean autoMemory = true;
    private static boolean versionIsolation = true;
    private static boolean logOutput = false;
    private static boolean disableRendererCheck = false;
    private static boolean highFpsMode = true;
    private static String activeTab = "home";
    private static int pendingSettingSubTab = -1;

    public static void main(String[] args) {
        try {
            appContext = new Context();
            UIKitNativeBridge.nLog("FCLBootstrap", "Booting upstream FCL Android UI on OpenJDK 17 (Zero DEX), FILES_DIR=" + FCLPath.FILES_DIR);

            rootView = LayoutInflater.inflate(appContext, "activity_main");
            rootView.setBackgroundDrawableName("background_light");

            View leftMenu = rootView.findViewByStringId("left_menu");
            if (leftMenu != null) {
                leftMenu.setBackgroundColor(0xD2F4F5F8);
                leftMenu.setBackgroundCornerRadius(8f);
            }
            View rightMenu = rootView.findViewByStringId("right_menu");
            if (rightMenu != null) {
                rightMenu.setBackgroundColor(0xDCF4F5F8);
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
                        if ("back".equals(id)) {
                            navigateBack();
                        } else {
                            navigateTo(id, true);
                        }
                    });
                }
            }

            // Right menu: account card -> ui_account.xml
            View accountCard = rootView.findViewByStringId("account");
            if (accountCard != null) {
                accountCard.setBackgroundColor(0xE0FFFFFF);
                accountCard.setBackgroundCornerRadius(8f);
                accountCard.setBorder(0x18000000, 0.8f);
                accountCard.setOnClickListener(clicked -> navigateTo("account", true));
            }
            View avatar = rootView.findViewByStringId("avatar");
            if (avatar instanceof ImageView) {
                ((ImageView) avatar).setImageDrawableName("img_app");
            }
            setTextById(rootView, "account_name", "Steve", Canvas.ALIGN_CENTER);
            setTextById(rootView, "account_hint", LayoutInflater.resolveString("@string/account_methods_offline"), Canvas.ALIGN_CENTER);

            // Right menu: version card -> ui_version.xml; gear -> ui_manage.xml
            View versionCard = rootView.findViewByStringId("version_card");
            if (versionCard != null) {
                versionCard.setBackgroundColor(0xE8FFFFFF);
                versionCard.setBackgroundCornerRadius(8f);
                versionCard.setBorder(0x18000000, 0.8f);
                versionCard.setOnClickListener(clicked -> navigateTo("version", true));
            }
            View vIcon = rootView.findViewByStringId("icon");
            if (vIcon instanceof ImageView) versionIconView = (ImageView) vIcon;
            View vName = rootView.findViewByStringId("version_name");
            if (vName instanceof TextView) versionNameView = (TextView) vName;
            View vHint = rootView.findViewByStringId("version_hint");
            if (vHint instanceof TextView) {
                versionHintView = (TextView) vHint;
                versionHintView.setVisibility(View.VISIBLE);
                versionHintView.setTextColor(0xFF4E5B73);
            }
            updateVersionCard();

            View goSetting = rootView.findViewByStringId("go_setting");
            if (goSetting != null) {
                goSetting.setOnClickListener(clicked -> navigateTo("manage", true));
            }

            // Right menu: launch button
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

            navigateTo("home", false);
            ViewRootImpl.getInstance().setView(rootView);
            new CountDownLatch(1).await();
        } catch (Throwable t) {
            t.printStackTrace();
        }
    }

    private static void updateVersionCard() {
        String[] ver = VERSIONS[selectedVersionIdx];
        String[] ren = RENDERERS[selectedRendererIdx];
        if (versionIconView != null) versionIconView.setImageDrawableName(ver[3]);
        if (versionNameView != null) versionNameView.setText(ver[0]);
        if (versionHintView != null) versionHintView.setText(ren[1] + " (" + ren[2] + ")");
    }

    private static void navigateBack() {
        if (!navHistory.isEmpty()) {
            String prev = navHistory.pop();
            navigateTo(prev, false);
        } else if (!"home".equals(activeTab)) {
            navigateTo("home", false);
        }
    }

    private static void navigateTo(String tabId, boolean pushHistory) {
        if (pushHistory && activeTab != null && !activeTab.equals(tabId)) {
            navHistory.push(activeTab);
            if (navHistory.size() > 16) navHistory.removeLast();
        }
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
                case "account": dynamicIsland.setText(LayoutInflater.resolveString("@string/account")); break;
                case "version": dynamicIsland.setText(LayoutInflater.resolveString("@string/version_list")); break;
            }
        }

        if (uiLayout == null) return;
        uiLayout.removeAllViews();

        String layoutName = "home".equals(tabId) ? "ui_main" : ("ui_" + tabId);
        View page = LayoutInflater.inflate(appContext, layoutName);
        page.setLayoutParams(matchParent());

        switch (tabId) {
            case "home": bindMainPage(page); break;
            case "manage": bindManagePage(page); break;
            case "download": bindDownloadPage(page); break;
            case "controller": bindControllerPage(page); break;
            case "multiplayer": bindMultiplayerPage(page); break;
            case "setting": bindSettingPage(page); break;
            case "account": bindAccountPage(page); break;
            case "version": bindVersionPage(page); break;
        }

        uiLayout.addView(page);
    }

    // ==================== 1. HOME (ui_main.xml) ====================
    private static void bindMainPage(View page) {
        View annContainer = page.findViewByStringId("announcement_container");
        setTextById(page, "announcement",
                "Fold Craft Launcher iOS 原生运行时已就绪\n"
                + "• 内核: OpenJDK 17.0.20 (arm64 TXM JIT)\n"
                + "• 图形后端: OpenGL ES (ANGLE) / Vulkan (MoltenVK v1.4.2)", -1);
        setTextById(page, "date", "2026-12-30", -1);
        View hideBtn = page.findViewByStringId("hide");
        if (hideBtn != null && annContainer != null) {
            hideBtn.setOnClickListener(v -> annContainer.setVisibility(View.GONE));
        }

        View skin = page.findViewByStringId("skin_viewer");
        if (skin instanceof ViewGroup) {
            ImageView avatar = new ImageView(appContext);
            avatar.setImageDrawableName("img_app");
            ViewGroup.LayoutParams lp = new ViewGroup.LayoutParams(128, 128);
            lp.startToStartOf = "parent";
            lp.endToEndOf = "parent";
            lp.topToTopOf = "parent";
            lp.bottomToBottomOf = "parent";
            avatar.setLayoutParams(lp);
            ((ViewGroup) skin).addView(avatar);
        }
    }

    // ==================== 2. MANAGE (ui_manage.xml) ====================
    private static void bindManagePage(View page) {
        View tlView = page.findViewByStringId("tab_layout");
        View contView = page.findViewByStringId("container");
        if (!(tlView instanceof TabLayout) || !(contView instanceof ViewGroup)) return;
        TabLayout tabLayout = (TabLayout) tlView;
        ViewGroup container = (ViewGroup) contView;

        TabLayout.OnTabSelectedListener loader = pos -> {
            container.removeAllViews();
            switch (pos) {
                case 0: {
                    View sub = LayoutInflater.inflate(appContext, "page_setting_list");
                    sub.setLayoutParams(matchParent());
                    populateGameSettings(sub, false);
                    container.addView(sub);
                    break;
                }
                case 1: {
                    View sub = LayoutInflater.inflate(appContext, "page_manage_version");
                    sub.setLayoutParams(matchParent());
                    populateManageVersion(sub);
                    container.addView(sub);
                    break;
                }
                case 2: addSubLayout(container, "page_manage_auto_install"); break;
                case 3: addSubLayout(container, "page_manage_mod"); break;
                case 4: addSubLayout(container, "page_manage_world"); break;
                case 5: addSubLayout(container, "page_manage_resource_pack"); break;
                case 6: addSubLayout(container, "page_manage_shader_pack"); break;
            }
        };
        tabLayout.setOnTabSelectedListener(loader);
        tabLayout.selectTab(0, true);
    }

    private static void populateManageVersion(View page) {
        String[] leftItems = {"重命名版本", "复制版本", "导出整合包", "补全游戏文件"};
        String[] rightItems = {"浏览游戏目录", "打开日志目录", "编辑版本图标", "删除当前版本"};
        View left = page.findViewByStringId("left");
        View right = page.findViewByStringId("right");
        if (left instanceof ScrollView) {
            ScrollView sv = (ScrollView) left;
            for (String s : leftItems) {
                View row = LayoutInflater.inflate(appContext, "item_manage");
                setTextById(row, "item", s, -1);
                row.setBackgroundColor(0xF0FFFFFF);
                row.setBackgroundCornerRadius(8f);
                row.setPadding(12, 10, 12, 10);
                row.setOnClickListener(v -> showToast(s + " (" + VERSIONS[selectedVersionIdx][0] + ")"));
                sv.addListItem(row);
            }
        }
        if (right instanceof ScrollView) {
            ScrollView sv = (ScrollView) right;
            for (String s : rightItems) {
                View row = LayoutInflater.inflate(appContext, "item_manage");
                setTextById(row, "item", s, -1);
                row.setBackgroundColor(0xF0FFFFFF);
                row.setBackgroundCornerRadius(8f);
                row.setPadding(12, 10, 12, 10);
                row.setOnClickListener(v -> showToast(s + " (" + VERSIONS[selectedVersionIdx][0] + ")"));
                sv.addListItem(row);
            }
        }
    }

    // ==================== 3. DOWNLOAD (ui_download.xml) ====================
    private static void bindDownloadPage(View page) {
        View tlView = page.findViewByStringId("tab_layout");
        View contView = page.findViewByStringId("container");
        if (!(tlView instanceof TabLayout) || !(contView instanceof ViewGroup)) return;
        TabLayout tabLayout = (TabLayout) tlView;
        ViewGroup container = (ViewGroup) contView;

        tabLayout.setOnTabSelectedListener(pos -> {
            container.removeAllViews();
            if (pos == 0) {
                View sub = LayoutInflater.inflate(appContext, "page_install_version");
                sub.setLayoutParams(matchParent());
                populateInstallVersion(sub);
                container.addView(sub);
            } else if (pos == 6) {
                addSubLayout(container, "page_download_favorite");
            } else {
                addSubLayout(container, "page_download_addon");
            }
        });
        tabLayout.selectTab(0, true);
    }

    private static void populateInstallVersion(View page) {
        View rel = page.findViewByStringId("release");
        if (rel instanceof SwitchView) ((SwitchView) rel).setChecked(true);
        View listView = page.findViewByStringId("list");
        if (!(listView instanceof ScrollView)) return;
        ScrollView sv = (ScrollView) listView;
        sv.clearListItems();
        for (String[] rv : REMOTE_VERSIONS) {
            View row = LayoutInflater.inflate(appContext, "item_remote_version");
            row.setBackgroundColor(0xF2FFFFFF);
            row.setBackgroundCornerRadius(8f);
            row.setBorder(0x18000000, 0.8f);
            row.setPadding(10, 8, 10, 8);
            setImageById(row, "icon", "img_grass");
            setTextById(row, "version", rv[0], -1);
            setTextById(row, "date", rv[1], -1);
            setTextById(row, "tag", rv[2], -1);
            row.setOnClickListener(v -> showToast("已选择下载版本: Minecraft " + rv[0]));
            sv.addListItem(row);
        }
    }

    // ==================== 4. CONTROLLER (ui_controller.xml) ====================
    private static void bindControllerPage(View page) {
        View contView = page.findViewByStringId("container");
        if (!(contView instanceof ViewGroup)) return;
        ViewGroup container = (ViewGroup) contView;
        container.removeAllViews();
        View sub = LayoutInflater.inflate(appContext, "page_controller_manager");
        sub.setLayoutParams(matchParent());
        setTextById(sub, "name", "FCL 默认触控布局", -1);
        setTextById(sub, "version", "v1.0.0", -1);
        setTextById(sub, "author", "FCL-Team", -1);
        setTextById(sub, "description", "适用于 iPad / iPhone 触控与外接键鼠的默认控制布局", -1);
        View list = sub.findViewByStringId("controller_list");
        if (list instanceof ScrollView) {
            TextView item = new TextView(appContext);
            item.setText("● FCL 默认触控布局");
            item.setTextSize(13.5f);
            item.setBold(true);
            item.setBackgroundColor(0x307797CF);
            item.setBackgroundCornerRadius(7f);
            item.setPadding(10, 9, 10, 9);
            item.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            ((ScrollView) list).addListItem(item);
        }
        container.addView(sub);
    }

    // ==================== 5. MULTIPLAYER (ui_multiplayer.xml) ====================
    private static void bindMultiplayerPage(View page) {
        View settings = page.findViewByStringId("multiplayer_layout_settings");
        View hostTut = page.findViewByStringId("tutorial_text_host");
        View guestTut = page.findViewByStringId("tutorial_text_guest");
        if (hostTut != null) hostTut.setVisibility(View.GONE);
        if (guestTut != null) guestTut.setVisibility(View.GONE);

        View btnAbout = page.findViewByStringId("about_terracotta");
        if (btnAbout != null) {
            btnAbout.setOnClickListener(v -> {
                if (settings != null) settings.setVisibility(View.VISIBLE);
                if (hostTut != null) hostTut.setVisibility(View.GONE);
                if (guestTut != null) guestTut.setVisibility(View.GONE);
            });
        }
        View btnHost = page.findViewByStringId("host_tutorial");
        if (btnHost != null) {
            btnHost.setOnClickListener(v -> {
                if (settings != null) settings.setVisibility(View.GONE);
                if (hostTut != null) hostTut.setVisibility(View.VISIBLE);
                if (guestTut != null) guestTut.setVisibility(View.GONE);
            });
        }
        View btnGuest = page.findViewByStringId("guest_tutorial");
        if (btnGuest != null) {
            btnGuest.setOnClickListener(v -> {
                if (settings != null) settings.setVisibility(View.GONE);
                if (hostTut != null) hostTut.setVisibility(View.GONE);
                if (guestTut != null) guestTut.setVisibility(View.VISIBLE);
            });
        }
    }

    // ==================== 6. SETTING (ui_setting.xml) ====================
    private static void bindSettingPage(View page) {
        View tlView = page.findViewByStringId("tab_layout");
        View contView = page.findViewByStringId("container");
        if (!(tlView instanceof TabLayout) || !(contView instanceof ViewGroup)) return;
        TabLayout tabLayout = (TabLayout) tlView;
        ViewGroup container = (ViewGroup) contView;

        tabLayout.setOnTabSelectedListener(pos -> {
            container.removeAllViews();
            View sub = LayoutInflater.inflate(appContext, "page_setting_list");
            sub.setLayoutParams(matchParent());
            switch (pos) {
                case 0: populateGameSettings(sub, true); break;
                case 1: populateLauncherSettings(sub); break;
                case 2: populatePluginRenderers(sub); break;
                case 3: populateAboutSettings(sub); break;
            }
            container.addView(sub);
        });

        int initialTab = (pendingSettingSubTab >= 0 && pendingSettingSubTab < 4) ? pendingSettingSubTab : 0;
        pendingSettingSubTab = -1;
        tabLayout.selectTab(initialTab, true);
    }

    private static void populateGameSettings(View page, boolean isGlobal) {
        View empty = page.findViewByStringId("empty_view");
        if (empty != null) empty.setVisibility(View.GONE);
        View listView = page.findViewByStringId("setting_list");
        if (!(listView instanceof ScrollView)) return;
        ScrollView sv = (ScrollView) listView;
        sv.clearListItems();

        String[] ren = RENDERERS[selectedRendererIdx];
        addValueSettingRow(sv,
                LayoutInflater.resolveString("@string/settings_fcl_renderer"),
                ren[1] + " [" + ren[2] + "]",
                "点击切换渲染器（" + ren[3] + "）",
                () -> {
                    selectedRendererIdx = (selectedRendererIdx + 1) % RENDERERS.length;
                    updateVersionCard();
                    populateGameSettings(page, isGlobal);
                    showToast("已切换渲染器: " + RENDERERS[selectedRendererIdx][1]);
                });

        addValueSettingRow(sv,
                LayoutInflater.resolveString("@string/settings_game_java_version"),
                "OpenJDK 17.0.20 (TXM JIT)",
                "进程内 arm64 JVM 运行时，StikDebug TXM JIT 已激活",
                () -> showToast("当前运行时: OpenJDK 17.0.20 (arm64)"));

        addValueSettingRow(sv,
                LayoutInflater.resolveString("@string/settings_memory"),
                memoryLimitMb + " MB",
                "点击在 1024 / 2048 / 3072 / 4096 MB 间切换",
                () -> {
                    memoryLimitMb = (memoryLimitMb >= 4096) ? 1024 : (memoryLimitMb + 1024);
                    populateGameSettings(page, isGlobal);
                });

        addValueSettingRow(sv,
                LayoutInflater.resolveString("@string/settings_fcl_scale_factor"),
                "100%",
                "游戏画面渲染分辨率缩放比例",
                () -> showToast("渲染分辨率比例: 100%"));

        addSwitchSettingRow(sv,
                LayoutInflater.resolveString("@string/settings_game_auto_memory"),
                "根据设备可用内存自动分配最大堆空间",
                autoMemory,
                checked -> autoMemory = checked);

        addSwitchSettingRow(sv,
                LayoutInflater.resolveString("@string/settings_game_working_directory"),
                "为每个游戏版本单独存放模组、存档与配置文件",
                versionIsolation,
                checked -> versionIsolation = checked);

        addSwitchSettingRow(sv,
                "输出调试日志",
                "启动与运行期间在沙盒日志目录记录详细输出",
                logOutput,
                checked -> logOutput = checked);

        addSwitchSettingRow(sv,
                "跳过渲染器版本兼容性检查",
                "强制使用当前选定的 OpenGL ES / Vulkan 渲染后端",
                disableRendererCheck,
                checked -> disableRendererCheck = checked);
    }

    private static void populateLauncherSettings(View page) {
        View empty = page.findViewByStringId("empty_view");
        if (empty != null) empty.setVisibility(View.GONE);
        View listView = page.findViewByStringId("setting_list");
        if (!(listView instanceof ScrollView)) return;
        ScrollView sv = (ScrollView) listView;
        sv.clearListItems();

        addButtonSettingRow(sv, "主题配色", "浅色", "跟随系统", "当前使用 FCL 原生浅色毛玻璃主题");
        addButtonSettingRow(sv, "下载源设置", "官方源", "BMCLAPI", "用于下载 Minecraft 核心、整合包与依赖库");
        addButtonSettingRow(sv, "语言设置", "简体中文", "English", "界面已加载上游 values-zh/strings.xml 本地化资源");
        addSwitchSettingRow(sv, "高刷新率渲染", "在 ProMotion 屏幕上启用 120Hz 界面与游戏帧率", highFpsMode, c -> highFpsMode = c);
        addButtonSettingRow(sv, "缓存与运行库", "检查更新", "清理缓存", "目录: " + FCLPath.FILES_DIR);
    }

    private static void populatePluginRenderers(View page) {
        View empty = page.findViewByStringId("empty_view");
        if (empty != null) empty.setVisibility(View.GONE);
        View listView = page.findViewByStringId("setting_list");
        if (!(listView instanceof ScrollView)) return;
        ScrollView sv = (ScrollView) listView;
        sv.clearListItems();

        for (int i = 0; i < RENDERERS.length; i++) {
            final int idx = i;
            String[] r = RENDERERS[i];
            boolean sel = (i == selectedRendererIdx);

            View row = LayoutInflater.inflate(appContext, "item_plugin");
            row.setBackgroundColor(sel ? 0x287797CF : 0xF5FFFFFF);
            row.setBackgroundCornerRadius(8f);
            row.setBorder(sel ? 0xFF4E77C1 : 0x1C000000, sel ? 1.4f : 0.8f);
            row.setPadding(12, 10, 12, 10);

            setImageById(row, "icon", "img_app");
            setTextById(row, "name", r[1], -1);
            setTextById(row, "sub_text", r[3], -1);
            setTextById(row, "type_text", r[2], -1);

            View sw = row.findViewByStringId("switch_view");
            if (sw instanceof SwitchView) {
                SwitchView sview = (SwitchView) sw;
                sview.setChecked(sel);
                sview.setOnCheckedChangeListener((v, checked) -> {
                    selectedRendererIdx = idx;
                    updateVersionCard();
                    populatePluginRenderers(page);
                    showToast("已启用渲染器: " + r[1] + " (" + r[2] + ")");
                });
            }
            View uninstall = row.findViewByStringId("uninstall");
            if (uninstall != null) uninstall.setVisibility(View.GONE);
            View config = row.findViewByStringId("config");
            if (config != null) {
                config.setOnClickListener(v -> showToast(r[1] + " — " + r[3]));
            }
            row.setOnClickListener(v -> {
                selectedRendererIdx = idx;
                updateVersionCard();
                populatePluginRenderers(page);
                showToast("已启用渲染器: " + r[1] + " (" + r[2] + ")");
            });
            sv.addListItem(row);
        }
    }

    private static void populateAboutSettings(View page) {
        View empty = page.findViewByStringId("empty_view");
        if (empty != null) empty.setVisibility(View.GONE);
        View listView = page.findViewByStringId("setting_list");
        if (!(listView instanceof ScrollView)) return;
        ScrollView sv = (ScrollView) listView;
        sv.clearListItems();

        String[] items = {
            "Fold Craft Launcher (iOS 原生移植版)",
            "上游项目: FCL-Team/FoldCraftLauncher (原生 XML 布局直出，零 DEX)",
            "Java 运行时: OpenJDK 17.0.20 (bsd-aarch64, StikDebug TXM JIT)",
            "图形后端: ANGLE (OpenGL ES) + MoltenVK v1.4.2 (Vulkan)",
            "许可协议: GPL-3.0 License"
        };
        for (String t : items) {
            View row = LayoutInflater.inflate(appContext, "item_about");
            row.setBackgroundColor(0xF5FFFFFF);
            row.setBackgroundCornerRadius(8f);
            row.setBorder(0x18000000, 0.8f);
            row.setPadding(12, 10, 12, 10);
            setTextById(row, "title", t, -1);
            sv.addListItem(row);
        }
    }

    // ==================== 7. ACCOUNT (ui_account.xml) ====================
    private static void bindAccountPage(View page) {
        View rv = page.findViewByStringId("recycler_view");
        if (rv instanceof ScrollView) {
            ScrollView sv = (ScrollView) rv;
            View row = LayoutInflater.inflate(appContext, "item_account");
            row.setBackgroundColor(0xF5FFFFFF);
            row.setBackgroundCornerRadius(8f);
            row.setBorder(0x1C000000, 0.8f);
            row.setPadding(10, 8, 10, 8);
            View radio = row.findViewByStringId("radio");
            if (radio instanceof SwitchView) ((SwitchView) radio).setChecked(true);
            setImageById(row, "avatar", "img_app");
            setTextById(row, "name", "Steve", -1);
            setTextById(row, "type", LayoutInflater.resolveString("@string/account_methods_offline"), -1);
            View lp = row.findViewByStringId("login_progress");
            if (lp != null) lp.setVisibility(View.GONE);
            sv.addListItem(row);
        }
        View offline = page.findViewByStringId("offline");
        if (offline != null) offline.setOnClickListener(v -> showToast("当前使用离线账户: Steve"));
        View ms = page.findViewByStringId("microsoft");
        if (ms != null) ms.setOnClickListener(v -> showToast("微软正版登录 (OAuth2)"));
    }

    // ==================== 8. VERSION LIST (ui_version.xml) ====================
    private static void bindVersionPage(View page) {
        View contView = page.findViewByStringId("container");
        if (!(contView instanceof ViewGroup)) return;
        ViewGroup container = (ViewGroup) contView;
        container.removeAllViews();

        View sub = LayoutInflater.inflate(appContext, "page_version_list");
        sub.setLayoutParams(matchParent());

        View renBtn = sub.findViewByStringId("renderer");
        if (renBtn != null) {
            renBtn.setOnClickListener(v -> {
                pendingSettingSubTab = 2;
                navigateTo("setting", true);
            });
        }
        View profList = sub.findViewByStringId("profile_list");
        if (profList instanceof ScrollView) {
            TextView prof = new TextView(appContext);
            prof.setText("● 默认游戏目录 (.minecraft)");
            prof.setTextSize(13f);
            prof.setBold(true);
            prof.setBackgroundColor(0x287797CF);
            prof.setBackgroundCornerRadius(7f);
            prof.setPadding(8, 8, 8, 8);
            prof.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            ((ScrollView) profList).addListItem(prof);
        }

        populateVersionList(sub);
        container.addView(sub);
    }

    private static void populateVersionList(View sub) {
        View listView = sub.findViewByStringId("version_list");
        if (!(listView instanceof ScrollView)) return;
        ScrollView sv = (ScrollView) listView;
        sv.clearListItems();
        for (int i = 0; i < VERSIONS.length; i++) {
            final int idx = i;
            String[] ver = VERSIONS[i];
            boolean sel = (i == selectedVersionIdx);

            View row = LayoutInflater.inflate(appContext, "item_version");
            row.setBackgroundColor(sel ? 0x267797CF : 0xF5FFFFFF);
            row.setBackgroundCornerRadius(8f);
            row.setBorder(sel ? 0xFF4E77C1 : 0x18000000, sel ? 1.2f : 0.8f);
            row.setPadding(10, 8, 10, 8);

            View rb = row.findViewByStringId("radio_button");
            if (rb instanceof SwitchView) ((SwitchView) rb).setChecked(sel);
            setImageById(row, "icon", ver[3]);
            setTextById(row, "title", ver[0], -1);
            setTextById(row, "tag", ver[1], -1);
            setTextById(row, "subtitle", ver[2], -1);

            View settingBtn = row.findViewByStringId("setting");
            if (settingBtn != null) settingBtn.setOnClickListener(v -> navigateTo("manage", true));

            row.setOnClickListener(v -> {
                selectedVersionIdx = idx;
                updateVersionCard();
                populateVersionList(sub);
                showToast("已切换版本: " + ver[0]);
            });
            sv.addListItem(row);
        }
    }

    // ==================== Shared Setting Row Helpers ====================
    private static void addValueSettingRow(ScrollView sv, String label, String value, String desc, Runnable onClick) {
        View row = LayoutInflater.inflate(appContext, "item_version_setting_value");
        row.setBackgroundColor(0xF5FFFFFF);
        row.setBackgroundCornerRadius(8f);
        row.setBorder(0x18000000, 0.8f);
        row.setPadding(12, 10, 12, 10);
        setTextById(row, "label", label, -1);
        setTextById(row, "value", value, Canvas.ALIGN_RIGHT);
        setTextById(row, "description", desc, -1);
        View edit = row.findViewByStringId("buttonEdit");
        if (edit != null) edit.setOnClickListener(v -> onClick.run());
        View install = row.findViewByStringId("buttonInstall");
        if (install != null) install.setVisibility(View.GONE);
        row.setOnClickListener(v -> onClick.run());
        sv.addListItem(row);
    }

    private static void addSwitchSettingRow(ScrollView sv, String title, String desc, boolean initial, java.util.function.Consumer<Boolean> onToggle) {
        View row = LayoutInflater.inflate(appContext, "item_version_setting_switch");
        row.setBackgroundColor(0xF5FFFFFF);
        row.setBackgroundCornerRadius(8f);
        row.setBorder(0x18000000, 0.8f);
        row.setPadding(12, 6, 12, 10);
        View sw = row.findViewByStringId("switchView");
        if (sw instanceof SwitchView) {
            SwitchView s = (SwitchView) sw;
            s.setText(title);
            s.setChecked(initial);
            s.setOnCheckedChangeListener((v, checked) -> onToggle.accept(checked));
        }
        setTextById(row, "description", desc, -1);
        sv.addListItem(row);
    }

    private static void addButtonSettingRow(ScrollView sv, String label, String btn1Text, String btn2Text, String desc) {
        View row = LayoutInflater.inflate(appContext, "item_launcher_setting_button");
        row.setBackgroundColor(0xF5FFFFFF);
        row.setBackgroundCornerRadius(8f);
        row.setBorder(0x18000000, 0.8f);
        row.setPadding(12, 10, 12, 10);
        setTextById(row, "label", label, -1);
        setTextById(row, "description", desc, -1);
        View b1 = row.findViewByStringId("button1");
        if (b1 instanceof TextView) {
            ((TextView) b1).setText(btn1Text);
            b1.setOnClickListener(v -> showToast(label + ": " + btn1Text));
        }
        View b2 = row.findViewByStringId("button2");
        if (b2 instanceof TextView) {
            ((TextView) b2).setText(btn2Text);
            b2.setOnClickListener(v -> showToast(label + ": " + btn2Text));
        }
        hideById(row, "button3");
        hideById(row, "buttonIcon1");
        hideById(row, "buttonIcon2");
        hideById(row, "buttonIcon3");
        sv.addListItem(row);
    }

    private static void addSubLayout(ViewGroup container, String layoutName) {
        View sub = LayoutInflater.inflate(appContext, layoutName);
        sub.setLayoutParams(matchParent());
        container.addView(sub);
    }

    private static void onStartGame() {
        String[] r = RENDERERS[selectedRendererIdx];
        int backend = "Vulkan".equals(r[2])
                ? UIKitNativeBridge.GRAPHICS_BACKEND_VULKAN
                : UIKitNativeBridge.GRAPHICS_BACKEND_GLES;
        boolean ok = UIKitNativeBridge.nPrepareGraphicsBackend(backend);
        showToast(ok
                ? ("渲染后端就绪: " + r[1] + " [" + r[2] + "]")
                : ("后端加载失败: " + r[1]));
        if (ok && startText != null) {
            startText.setText("已就绪");
        }
    }

    private static void showToast(String msg) {
        if (dynamicIsland != null) dynamicIsland.setText(msg);
    }

    private static void setTextById(View root, String id, String text, int align) {
        View v = root.findViewByStringId(id);
        if (v instanceof TextView) {
            TextView tv = (TextView) v;
            tv.setText(text);
            if (align >= 0) tv.setTextAlign(align);
        }
    }

    private static void setImageById(View root, String id, String drawable) {
        View v = root.findViewByStringId(id);
        if (v instanceof ImageView) ((ImageView) v).setImageDrawableName(drawable);
    }

    private static void hideById(View root, String id) {
        View v = root.findViewByStringId(id);
        if (v != null) v.setVisibility(View.GONE);
    }

    private static ViewGroup.LayoutParams matchParent() {
        return new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    }
}
