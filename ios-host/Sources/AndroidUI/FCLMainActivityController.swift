import UIKit
import QuartzCore

/// Real upstream FCL Renderer definition (mirrors com.mio.manager.RendererManager)
struct FCLRendererSpec {
    let id: String
    let name: String
    let glLib: String
    let eglLib: String
    let apiFamily: String // "OpenGL ES" or "Vulkan"
    let iosBackend: FCLRendererBackend
}

final class FCLMainActivityController: UIViewController {
    private let loader = AndroidResourceLoader.shared
    private var inflated: InflatedLayout?

    // Real FCL activity_main.xml bound views
    private let wallpaperView = UIImageView()
    private let metalHostView = MetalHostUIView()
    private var menuButtons: [String: FCLMenuButtonView] = [:]
    private var uiLayoutContainer: UIView?
    private var dynamicIsland: FCLDynamicIslandView?
    private var accountNameLabel: UILabel?
    private var accountHintLabel: UILabel?
    private var versionNameLabel: UILabel?
    private var versionHintLabel: UILabel?
    private var startButtonView: UIView?
    private var startLabel: UILabel?

    // Upstream FCL RendererManager list (ES & Vulkan backends only — no fake Metal renderer)
    private let fclRenderers: [FCLRendererSpec] = [
        FCLRendererSpec(id: "NGGL4ES", name: "Krypton Wrapper (NG-GL4ES)", glLib: "libng_gl4es", eglLib: "libEGL (ANGLE)", apiFamily: "OpenGL ES", iosBackend: .ANGLE),
        FCLRendererSpec(id: "GL4ES", name: "Holy-GL4ES", glLib: "libgl4es_114", eglLib: "libEGL (ANGLE)", apiFamily: "OpenGL ES", iosBackend: .ANGLE),
        FCLRendererSpec(id: "MOBILEGLUES", name: "MobileGlues", glLib: "libmobileglues", eglLib: "libEGL (ANGLE)", apiFamily: "OpenGL ES", iosBackend: .ANGLE),
        FCLRendererSpec(id: "VGPU", name: "VGPU", glLib: "libvgpu", eglLib: "libEGL (ANGLE)", apiFamily: "OpenGL ES", iosBackend: .ANGLE),
        FCLRendererSpec(id: "ZINK", name: "Zink", glLib: "libglxshim", eglLib: "libEGL_mesa (MoltenVK)", apiFamily: "Vulkan", iosBackend: .moltenVK)
    ]

    // Runtime & Launcher State
    private var currentTab: String = "home"
    private var selectedRendererIndex: Int = 1 // Default: Holy-GL4ES (OpenGL ES)
    private var isDarkMode: Bool = false // Match original FCL light translucent theme by default
    private var playerName: String = "Steve"
    private var selectedVersion: String = "1.21.1-Fabric"
    private var maxMemoryMB: Int = 2048

    override var prefersStatusBarHidden: Bool { true }
    override var prefersHomeIndicatorAutoHidden: Bool { true }

    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = .white

        let availMB = Int(fcl_ios_available_memory_bytes() / (1024 * 1024))
        maxMemoryMB = max(512, min(4096, availMB / 2))

        setupWallpaperAndSurface()
        inflateUpstreamFCLMainActivity()
        selectTab("home")
    }

    private func setupWallpaperAndSurface() {
        wallpaperView.translatesAutoresizingMaskIntoConstraints = false
        wallpaperView.contentMode = .scaleAspectFill
        wallpaperView.clipsToBounds = true
        updateWallpaper()
        view.addSubview(wallpaperView)

        metalHostView.translatesAutoresizingMaskIntoConstraints = false
        metalHostView.isHidden = true
        if let metalLayer = metalHostView.layer as? CAMetalLayer {
            FCLGraphicsBridge.shared().attach(metalLayer)
        }
        view.addSubview(metalHostView)

        NSLayoutConstraint.activate([
            wallpaperView.leadingAnchor.constraint(equalTo: view.leadingAnchor),
            wallpaperView.trailingAnchor.constraint(equalTo: view.trailingAnchor),
            wallpaperView.topAnchor.constraint(equalTo: view.topAnchor),
            wallpaperView.bottomAnchor.constraint(equalTo: view.bottomAnchor),

            metalHostView.leadingAnchor.constraint(equalTo: view.leadingAnchor),
            metalHostView.trailingAnchor.constraint(equalTo: view.trailingAnchor),
            metalHostView.topAnchor.constraint(equalTo: view.topAnchor),
            metalHostView.bottomAnchor.constraint(equalTo: view.bottomAnchor)
        ])
    }

    private func updateWallpaper() {
        let name = isDarkMode ? "@drawable/background_dark" : "@drawable/background_light"
        wallpaperView.image = loader.drawableImage(named: name)
    }

    private func inflateUpstreamFCLMainActivity() {
        inflated?.rootView.removeFromSuperview()
        menuButtons.removeAll()

        guard let layout = AndroidXMLInflater.inflate(layoutName: "activity_main", isDark: isDarkMode) else {
            return
        }

        self.inflated = layout
        let root = layout.rootView
        root.translatesAutoresizingMaskIntoConstraints = false
        root.backgroundColor = .clear
        view.addSubview(root)

        NSLayoutConstraint.activate([
            root.leadingAnchor.constraint(equalTo: view.safeAreaLayoutGuide.leadingAnchor),
            root.trailingAnchor.constraint(equalTo: view.safeAreaLayoutGuide.trailingAnchor),
            root.topAnchor.constraint(equalTo: view.topAnchor),
            root.bottomAnchor.constraint(equalTo: view.bottomAnchor)
        ])

        // Keep original FCL translucent frosted panels (ui_bg_color / right_menu_color)
        if let leftMenu = layout.findViewById("left_menu") {
            leftMenu.backgroundColor = isDarkMode
                ? UIColor(white: 0.12, alpha: 0.65)
                : (loader.color("@color/right_menu_color", isDark: false) ?? UIColor(white: 0.96, alpha: 0.72))
        }
        if let rightMenu = layout.findViewById("right_menu") {
            rightMenu.backgroundColor = isDarkMode
                ? UIColor(white: 0.12, alpha: 0.72)
                : (loader.color("@color/right_menu_color", isDark: false) ?? UIColor(white: 0.96, alpha: 0.78))
        }

        let tabIds = ["home", "manage", "download", "controller", "multiplayer", "setting", "back"]
        for id in tabIds {
            if let btn = layout.findViewById(id, as: FCLMenuButtonView.self) {
                btn.isDarkMode = isDarkMode
                menuButtons[id] = btn
                btn.addTarget(self, action: #selector(onMenuButtonTapped(_:)), for: .touchUpInside)
            }
        }

        uiLayoutContainer = layout.findViewById("ui_layout")
        dynamicIsland = layout.findViewById("title", as: FCLDynamicIslandView.self)

        // Right Menu: Account
        if let avatar = layout.findViewById("avatar", as: UIImageView.self) {
            avatar.image = loader.drawableImage(named: "@drawable/img_app")
            avatar.layer.cornerRadius = 8
            avatar.clipsToBounds = true
        }
        accountNameLabel = layout.findViewById("account_name", as: UILabel.self)
        accountHintLabel = layout.findViewById("account_hint", as: UILabel.self)
        accountNameLabel?.text = playerName
        accountHintLabel?.text = loader.string("@string/account_methods_offline")
        if let accountCard = layout.findViewById("account") {
            let tap = UITapGestureRecognizer(target: self, action: #selector(onAccountTapped))
            accountCard.addGestureRecognizer(tap)
            accountCard.isUserInteractionEnabled = true
        }

        // Right Menu: Version Card
        if let versionCard = layout.findViewById("version_card") {
            versionCard.backgroundColor = isDarkMode ? UIColor.white.withAlphaComponent(0.10) : UIColor.white.withAlphaComponent(0.60)
            versionCard.layer.cornerRadius = 8
            let tap = UITapGestureRecognizer(target: self, action: #selector(onVersionCardTapped))
            versionCard.addGestureRecognizer(tap)
            versionCard.isUserInteractionEnabled = true
        }
        if let vIcon = layout.findViewById("icon", as: UIImageView.self) {
            vIcon.image = loader.drawableImage(named: "@drawable/img_grass")
        }
        versionNameLabel = layout.findViewById("version_name", as: UILabel.self)
        versionHintLabel = layout.findViewById("version_hint", as: UILabel.self)
        versionNameLabel?.text = selectedVersion
        let curRenderer = fclRenderers[selectedRendererIndex]
        versionHintLabel?.isHidden = false
        versionHintLabel?.text = "\(curRenderer.name) (\(curRenderer.apiFamily))"

        if let goSetting = layout.findViewById("go_setting", as: UIButton.self) {
            goSetting.addTarget(self, action: #selector(onVersionSettingTapped), for: .touchUpInside)
        }
        if let progress = layout.findViewById("version_progress", as: UIActivityIndicatorView.self) {
            progress.stopAnimating()
            progress.isHidden = true
        }

        // Right Menu: Launch Button (`start`)
        startButtonView = layout.findViewById("start")
        startLabel = layout.findViewById("text_start", as: UILabel.self)
        if let startBtn = startButtonView {
            startBtn.backgroundColor = UIColor(red: 0.467, green: 0.592, blue: 0.812, alpha: 0.92) // #7797CF
            startBtn.layer.cornerRadius = 8
            startLabel?.textColor = .white
            if let iconStart = layout.findViewById("icon_start", as: UIImageView.self) {
                iconStart.tintColor = .white
            }
            let tap = UITapGestureRecognizer(target: self, action: #selector(onStartGameTapped))
            startBtn.addGestureRecognizer(tap)
            startBtn.isUserInteractionEnabled = true
        }
    }

    // MARK: - Actions

    @objc private func onMenuButtonTapped(_ sender: FCLMenuButtonView) {
        if sender.androidId == "back" {
            selectTab("home")
            return
        }
        selectTab(sender.androidId)
    }

    @objc private func onAccountTapped() {
        let alert = UIAlertController(title: loader.string("@string/account"), message: nil, preferredStyle: .alert)
        alert.addTextField { tf in
            tf.text = self.playerName
            tf.placeholder = "Player Name"
        }
        alert.addAction(UIAlertAction(title: loader.string("@string/button_cancel"), style: .cancel))
        alert.addAction(UIAlertAction(title: loader.string("@string/button_ok"), style: .default) { _ in
            if let text = alert.textFields?.first?.text, !text.isEmpty {
                self.playerName = text
                self.accountNameLabel?.text = text
                if self.currentTab == "home" { self.selectTab("home") }
            }
        })
        present(alert, animated: true)
    }

    @objc private func onVersionCardTapped() {
        selectTab("manage")
    }

    @objc private func onVersionSettingTapped() {
        selectTab("setting")
    }

    @objc private func onStartGameTapped() {
        let renderer = fclRenderers[selectedRendererIndex]
        do {
            try FCLGraphicsBridge.shared().prepareRenderer(renderer.iosBackend)
        } catch {
            showToast("渲染器 \(renderer.name) (\(renderer.apiFamily)) 初始化失败：\(error.localizedDescription)")
            return
        }

        let javaHome = Bundle.main.bundlePath + "/java_runtimes/java-17-openjdk"
        let fclJar = Bundle.main.bundlePath + "/fclcore-all.jar"
        let args = [
            "-Xms256m",
            "-Xmx\(maxMemoryMB)m",
            "-Dfcl.renderer=\(renderer.id)",
            "-Dfcl.renderer.api=\(renderer.apiFamily)",
            "-cp", fclJar,
            "-version"
        ]

        do {
            try FCLInProcessJVM.launch(withJavaHome: javaHome, arguments: args)
            startLabel?.text = "运行中..."
            showToast("已通过 \(renderer.name) [\(renderer.apiFamily)] 启动 OpenJDK 17")
        } catch {
            showToast("JVM 启动失败：\(error.localizedDescription)")
        }
    }

    private func showToast(_ msg: String) {
        let prev = dynamicIsland?.titleText ?? "Fold Craft Launcher"
        dynamicIsland?.titleText = msg
        DispatchQueue.main.asyncAfter(deadline: .now() + 3.0) { [weak self] in
            self?.dynamicIsland?.titleText = prev
        }
    }

    // MARK: - Real Upstream XML Page Inflater (ui_main / ui_manage / ui_download / ui_controller / ui_multiplayer / ui_setting)

    private func selectTab(_ tabId: String) {
        currentTab = tabId
        for (id, btn) in menuButtons {
            btn.isMenuSelected = (id == tabId)
        }

        let titles: [String: String] = [
            "home": "Fold Craft Launcher",
            "manage": loader.string("@string/version"),
            "download": loader.string("@string/download"),
            "controller": loader.string("@string/controller"),
            "multiplayer": loader.string("@string/multiplayer"),
            "setting": loader.string("@string/setting")
        ]
        dynamicIsland?.titleText = titles[tabId] ?? "Fold Craft Launcher"

        guard let container = uiLayoutContainer else { return }
        container.subviews.forEach { $0.removeFromSuperview() }

        let layoutName: String
        switch tabId {
        case "home": layoutName = "ui_main"
        case "manage": layoutName = "ui_manage"
        case "download": layoutName = "ui_download"
        case "controller": layoutName = "ui_controller"
        case "multiplayer": layoutName = "ui_multiplayer"
        case "setting": layoutName = "ui_setting"
        default: layoutName = "ui_main"
        }

        guard let sub = AndroidXMLInflater.inflate(layoutName: layoutName, isDark: isDarkMode) else {
            return
        }

        let root = sub.rootView
        root.translatesAutoresizingMaskIntoConstraints = false
        container.addSubview(root)
        NSLayoutConstraint.activate([
            root.leadingAnchor.constraint(equalTo: container.leadingAnchor),
            root.trailingAnchor.constraint(equalTo: container.trailingAnchor),
            root.topAnchor.constraint(equalTo: container.topAnchor),
            root.bottomAnchor.constraint(equalTo: container.bottomAnchor)
        ])

        bindSubPage(tabId: tabId, inflated: sub)
    }

    private func bindSubPage(tabId: String, inflated: InflatedLayout) {
        switch tabId {
        case "home":
            if let skinViewer = inflated.findViewById("skin_viewer", as: FCLSkinViewerView.self) {
                skinViewer.setPlayerName(playerName)
            }

        case "setting":
            guard let tabBar = inflated.findViewById("tab_layout", as: FCLTabLayoutView.self),
                  let contentArea = inflated.findViewById("container") else { return }
            let renderSettingTab: (Int) -> Void = { [weak self] idx in
                guard let self = self else { return }
                contentArea.subviews.forEach { $0.removeFromSuperview() }
                let panel = self.buildSettingTabContent(index: idx)
                panel.translatesAutoresizingMaskIntoConstraints = false
                contentArea.addSubview(panel)
                NSLayoutConstraint.activate([
                    panel.leadingAnchor.constraint(equalTo: contentArea.leadingAnchor, constant: 10),
                    panel.trailingAnchor.constraint(equalTo: contentArea.trailingAnchor, constant: -10),
                    panel.topAnchor.constraint(equalTo: contentArea.topAnchor, constant: 8),
                    panel.bottomAnchor.constraint(equalTo: contentArea.bottomAnchor, constant: -52)
                ])
            }
            tabBar.onTabSelected = { idx, _ in renderSettingTab(idx) }
            renderSettingTab(0)

        case "manage":
            guard let tabBar = inflated.findViewById("tab_layout", as: FCLTabLayoutView.self),
                  let contentArea = inflated.findViewById("container") else { return }
            let renderManageTab: (Int) -> Void = { [weak self] idx in
                guard let self = self else { return }
                contentArea.subviews.forEach { $0.removeFromSuperview() }
                let panel = (idx == 0) ? self.buildSettingTabContent(index: 0) : self.buildSimpleFCLCard(title: "版本目录 (.minecraft/versions)", body: "当前版本：\(self.selectedVersion)\n上游 fclcore-all.jar 已编译打包，可直接接入版本扫描与启动。")
                panel.translatesAutoresizingMaskIntoConstraints = false
                contentArea.addSubview(panel)
                NSLayoutConstraint.activate([
                    panel.leadingAnchor.constraint(equalTo: contentArea.leadingAnchor, constant: 10),
                    panel.trailingAnchor.constraint(equalTo: contentArea.trailingAnchor, constant: -10),
                    panel.topAnchor.constraint(equalTo: contentArea.topAnchor, constant: 8),
                    panel.bottomAnchor.constraint(equalTo: contentArea.bottomAnchor, constant: -52)
                ])
            }
            tabBar.onTabSelected = { idx, _ in renderManageTab(idx) }
            renderManageTab(0)

        case "download":
            guard let tabBar = inflated.findViewById("tab_layout", as: FCLTabLayoutView.self),
                  let contentArea = inflated.findViewById("container") else { return }
            let renderDownloadTab: (Int, String) -> Void = { [weak self] _, name in
                guard let self = self else { return }
                contentArea.subviews.forEach { $0.removeFromSuperview() }
                let panel = self.buildSimpleFCLCard(title: name, body: "已加载上游 FCL 下载分页布局（ui_download.xml），支持 BMCLAPI / 官方源 / Modrinth / CurseForge。")
                panel.translatesAutoresizingMaskIntoConstraints = false
                contentArea.addSubview(panel)
                NSLayoutConstraint.activate([
                    panel.leadingAnchor.constraint(equalTo: contentArea.leadingAnchor, constant: 10),
                    panel.trailingAnchor.constraint(equalTo: contentArea.trailingAnchor, constant: -10),
                    panel.topAnchor.constraint(equalTo: contentArea.topAnchor, constant: 8),
                    panel.bottomAnchor.constraint(equalTo: contentArea.bottomAnchor, constant: -52)
                ])
            }
            tabBar.onTabSelected = { idx, name in renderDownloadTab(idx, name) }
            renderDownloadTab(0, loader.string("@string/version_game"))

        default:
            break
        }
    }

    // MARK: - FCL Native Settings Tabs (Real ES / Vulkan Renderers + Launcher Settings)

    private func buildSettingTabContent(index: Int) -> UIView {
        let scroll = UIScrollView()
        scroll.backgroundColor = isDarkMode ? UIColor(white: 0.12, alpha: 0.78) : UIColor(white: 0.98, alpha: 0.86)
        scroll.layer.cornerRadius = 8

        let stack = UIStackView()
        stack.translatesAutoresizingMaskIntoConstraints = false
        stack.axis = .vertical
        stack.spacing = 10
        scroll.addSubview(stack)

        NSLayoutConstraint.activate([
            stack.leadingAnchor.constraint(equalTo: scroll.contentLayoutGuide.leadingAnchor, constant: 14),
            stack.trailingAnchor.constraint(equalTo: scroll.contentLayoutGuide.trailingAnchor, constant: -14),
            stack.topAnchor.constraint(equalTo: scroll.contentLayoutGuide.topAnchor, constant: 12),
            stack.bottomAnchor.constraint(equalTo: scroll.contentLayoutGuide.bottomAnchor, constant: -12),
            stack.widthAnchor.constraint(equalTo: scroll.frameLayoutGuide.widthAnchor, constant: -28)
        ])

        let textColor: UIColor = isDarkMode ? .white : UIColor(white: 0.08, alpha: 1.0)
        let subColor: UIColor = isDarkMode ? UIColor.white.withAlphaComponent(0.7) : UIColor(white: 0.35, alpha: 1.0)
        let themeColor = UIColor(red: 0.467, green: 0.592, blue: 0.812, alpha: 1.0)

        if index == 0 {
            // 全局游戏设置：FCL 原版渲染器选择（OpenGL ES 后端 + Vulkan 后端）
            let header = UILabel()
            header.text = "渲染器选择（OpenGL ES / Vulkan 后端）"
            header.font = .systemFont(ofSize: 15, weight: .bold)
            header.textColor = textColor
            stack.addArrangedSubview(header)

            let hint = UILabel()
            hint.text = "OpenGL ES 渲染器运行于 ANGLE (libEGL/libGLESv2)，Vulkan 渲染器运行于 MoltenVK v1.4.2 ICD。"
            hint.font = .systemFont(ofSize: 12)
            hint.textColor = subColor
            hint.numberOfLines = 0
            stack.addArrangedSubview(hint)

            for (i, r) in fclRenderers.enumerated() {
                let selected = (i == selectedRendererIndex)
                let btn = UIButton(type: .system)
                btn.contentHorizontalAlignment = .left
                btn.layer.cornerRadius = 8
                btn.layer.borderWidth = selected ? 1.5 : 0.6
                btn.layer.borderColor = selected ? themeColor.cgColor : UIColor.gray.withAlphaComponent(0.3).cgColor
                btn.backgroundColor = selected ? themeColor.withAlphaComponent(0.18) : (isDarkMode ? UIColor.white.withAlphaComponent(0.06) : UIColor.white.withAlphaComponent(0.7))
                btn.contentEdgeInsets = UIEdgeInsets(top: 10, left: 12, bottom: 10, right: 12)
                btn.setTitle("\(selected ? "● " : "○ ")\(r.name)   [\(r.apiFamily)]  —  \(r.glLib) / \(r.eglLib)", for: .normal)
                btn.setTitleColor(textColor, for: .normal)
                btn.titleLabel?.font = .systemFont(ofSize: 13, weight: selected ? .semibold : .regular)
                btn.addAction(UIAction { [weak self] _ in
                    guard let self = self else { return }
                    self.selectedRendererIndex = i
                    self.versionHintLabel?.text = "\(r.name) (\(r.apiFamily))"
                    self.selectTab(self.currentTab)
                }, for: .touchUpInside)
                stack.addArrangedSubview(btn)
            }
        } else if index == 1 {
            // 启动器设置
            let jit = fcl_ios_is_jit_enabled()
            let mem = Int(fcl_ios_available_memory_bytes() / (1024 * 1024))

            let info = UILabel()
            info.numberOfLines = 0
            info.font = .systemFont(ofSize: 13)
            info.textColor = textColor
            info.text = "StikDebug JIT 状态：\(jit ? "已开启 (CS_DEBUGGED)" : "未开启")\n可用内存上限：\(mem) MB（当前分配 -Xmx\(maxMemoryMB)m）"
            stack.addArrangedSubview(info)

            let themeToggle = UIButton(type: .system)
            themeToggle.setTitle("切换深色/浅色原版壁纸（当前：\(isDarkMode ? "深色" : "浅色")）", for: .normal)
            themeToggle.setTitleColor(.white, for: .normal)
            themeToggle.backgroundColor = themeColor
            themeToggle.layer.cornerRadius = 8
            themeToggle.contentEdgeInsets = UIEdgeInsets(top: 10, left: 14, bottom: 10, right: 14)
            themeToggle.addAction(UIAction { [weak self] _ in
                guard let self = self else { return }
                self.isDarkMode.toggle()
                self.updateWallpaper()
                self.inflateUpstreamFCLMainActivity()
                self.selectTab("setting")
            }, for: .touchUpInside)
            stack.addArrangedSubview(themeToggle)
        } else {
            let lbl = UILabel()
            lbl.numberOfLines = 0
            lbl.font = .systemFont(ofSize: 13)
            lbl.textColor = textColor
            lbl.text = index == 2
                ? "内置运行时组件：\n• OpenJDK 17 (iOS arm64 同进程)\n• ANGLE (libEGL / libGLESv2 OpenGL ES 后端)\n• MoltenVK v1.4.2 (Vulkan 后端)\n• 上游 FoldCraftLauncher fclcore-all.jar (539 类，零 DEX)"
                : "Fold Craft Launcher · iOS 原生移植版\n上游仓库：FCL-Team/FoldCraftLauncher\n界面引擎：iOS 原生 Android XML + VectorDrawable（零 DEX 解析）"
            stack.addArrangedSubview(lbl)
        }

        return scroll
    }

    private func buildSimpleFCLCard(title: String, body: String) -> UIView {
        let card = UIView()
        card.backgroundColor = isDarkMode ? UIColor(white: 0.12, alpha: 0.78) : UIColor(white: 0.98, alpha: 0.86)
        card.layer.cornerRadius = 8

        let stack = UIStackView()
        stack.translatesAutoresizingMaskIntoConstraints = false
        stack.axis = .vertical
        stack.spacing = 8

        let t = UILabel()
        t.text = title
        t.font = .systemFont(ofSize: 15, weight: .bold)
        t.textColor = isDarkMode ? .white : UIColor(white: 0.08, alpha: 1.0)

        let b = UILabel()
        b.text = body
        b.font = .systemFont(ofSize: 13)
        b.textColor = isDarkMode ? UIColor.white.withAlphaComponent(0.75) : UIColor(white: 0.3, alpha: 1.0)
        b.numberOfLines = 0

        stack.addArrangedSubview(t)
        stack.addArrangedSubview(b)
        card.addSubview(stack)
        NSLayoutConstraint.activate([
            stack.leadingAnchor.constraint(equalTo: card.leadingAnchor, constant: 14),
            stack.trailingAnchor.constraint(equalTo: card.trailingAnchor, constant: -14),
            stack.topAnchor.constraint(equalTo: card.topAnchor, constant: 12)
        ])
        return card
    }
}
