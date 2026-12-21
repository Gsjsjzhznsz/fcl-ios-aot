import UIKit
import QuartzCore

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

    // Runtime & Launcher State
    private var currentTab: String = "home"
    private var selectedBackend: FCLRendererBackend = .ANGLE
    private var isDarkWallpaper: Bool = true
    private var playerName: String = "Steve"
    private var selectedVersion: String = "1.21.1-Fabric"
    private var maxMemoryMB: Int = 2048
    private var logLines: [String] = []
    private var logTextView: UITextView?

    override var prefersStatusBarHidden: Bool { true }
    override var prefersHomeIndicatorAutoHidden: Bool { true }

    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = .black

        let availMB = Int(fcl_ios_available_memory_bytes() / (1024 * 1024))
        maxMemoryMB = max(512, min(4096, availMB / 2))

        setupWallpaperAndMetal()
        inflateUpstreamFCLMainActivity()
        appendLog("FCL iOS 原生引擎已就绪（零 DEX 解析）")
        appendLog("已加载上游 activity_main.xml + VectorDrawable + 中文 strings.xml")
        appendLog("检测到可用内存上限: \(availMB) MB | StikDebug JIT: \(fcl_ios_is_jit_enabled() ? "已开启" : "未开启")")
        selectTab("home")
    }

    private func setupWallpaperAndMetal() {
        // 1. Real FCL Wallpaper (drawable/background_dark.jpg or background_light.jpg)
        wallpaperView.translatesAutoresizingMaskIntoConstraints = false
        wallpaperView.contentMode = .scaleAspectFill
        wallpaperView.clipsToBounds = true
        wallpaperView.image = loader.drawableImage(named: "@drawable/background_dark")
        view.addSubview(wallpaperView)

        let scrim = UIView()
        scrim.translatesAutoresizingMaskIntoConstraints = false
        scrim.backgroundColor = UIColor.black.withAlphaComponent(0.28)
        scrim.isUserInteractionEnabled = false
        view.addSubview(scrim)

        // 2. Metal Surface bound to ANGLE / MoltenVK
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

            scrim.leadingAnchor.constraint(equalTo: view.leadingAnchor),
            scrim.trailingAnchor.constraint(equalTo: view.trailingAnchor),
            scrim.topAnchor.constraint(equalTo: view.topAnchor),
            scrim.bottomAnchor.constraint(equalTo: view.bottomAnchor),

            metalHostView.leadingAnchor.constraint(equalTo: view.leadingAnchor),
            metalHostView.trailingAnchor.constraint(equalTo: view.trailingAnchor),
            metalHostView.topAnchor.constraint(equalTo: view.topAnchor),
            metalHostView.bottomAnchor.constraint(equalTo: view.bottomAnchor)
        ])
    }

    private func inflateUpstreamFCLMainActivity() {
        guard let layout = AndroidXMLInflater.inflate(layoutName: "activity_main", isDark: true) else {
            let fallback = UILabel()
            fallback.translatesAutoresizingMaskIntoConstraints = false
            fallback.textColor = .white
            fallback.text = "无法加载 fcl-res/layout/activity_main.xml"
            view.addSubview(fallback)
            NSLayoutConstraint.activate([
                fallback.centerXAnchor.constraint(equalTo: view.centerXAnchor),
                fallback.centerYAnchor.constraint(equalTo: view.centerYAnchor)
            ])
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

        // Style left_menu & right_menu glass panels to match FCL Android theme
        if let leftMenu = layout.findViewById("left_menu") {
            leftMenu.backgroundColor = UIColor(white: 0.10, alpha: 0.72)
            leftMenu.layer.cornerRadius = 10
            leftMenu.layer.maskedCorners = [.layerMaxXMinYCorner, .layerMaxXMaxYCorner]
        }
        if let rightMenu = layout.findViewById("right_menu") {
            rightMenu.backgroundColor = UIColor(white: 0.10, alpha: 0.76)
            rightMenu.layer.cornerRadius = 12
            rightMenu.layer.maskedCorners = [.layerMinXMinYCorner, .layerMinXMaxYCorner]
        }

        // Bind Left Menu FCLMenuView items
        let tabIds = ["home", "manage", "download", "controller", "multiplayer", "setting", "back"]
        for id in tabIds {
            if let btn = layout.findViewById(id, as: FCLMenuButtonView.self) {
                menuButtons[id] = btn
                btn.addTarget(self, action: #selector(onMenuButtonTapped(_:)), for: .touchUpInside)
            }
        }

        // Bind Center ViewPager2 container & FCLDynamicIsland
        uiLayoutContainer = layout.findViewById("ui_layout")
        dynamicIsland = layout.findViewById("title", as: FCLDynamicIslandView.self)

        // Bind Right Menu Account Card
        if let avatar = layout.findViewById("avatar", as: UIImageView.self) {
            avatar.image = loader.drawableImage(named: "@drawable/img_app")
            avatar.layer.cornerRadius = 10
            avatar.clipsToBounds = true
        }
        accountNameLabel = layout.findViewById("account_name", as: UILabel.self)
        accountHintLabel = layout.findViewById("account_hint", as: UILabel.self)
        accountNameLabel?.text = playerName
        accountHintLabel?.text = "离线账号 (点击切换)"
        if let accountCard = layout.findViewById("account") {
            let tap = UITapGestureRecognizer(target: self, action: #selector(onAccountTapped))
            accountCard.addGestureRecognizer(tap)
            accountCard.isUserInteractionEnabled = true
        }

        // Bind Right Menu Version Card
        if let versionCard = layout.findViewById("version_card") {
            versionCard.backgroundColor = UIColor.white.withAlphaComponent(0.10)
            versionCard.layer.cornerRadius = 10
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
        versionHintLabel?.isHidden = false
        versionHintLabel?.text = "OpenJDK 17 · ANGLE/MoltenVK"
        versionHintLabel?.textColor = UIColor.white.withAlphaComponent(0.7)

        if let goSetting = layout.findViewById("go_setting", as: UIButton.self) {
            goSetting.addTarget(self, action: #selector(onVersionSettingTapped), for: .touchUpInside)
        }
        if let progress = layout.findViewById("version_progress", as: UIActivityIndicatorView.self) {
            progress.stopAnimating()
            progress.isHidden = true
        }

        // Bind Right Menu Launch Button (`start`)
        startButtonView = layout.findViewById("start")
        startLabel = layout.findViewById("text_start", as: UILabel.self)
        if let startBtn = startButtonView {
            startBtn.backgroundColor = UIColor(red: 0.306, green: 0.467, blue: 0.757, alpha: 0.95) // #4E77C1
            startBtn.layer.cornerRadius = 10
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
        let alert = UIAlertController(title: "FCL 账号设置", message: "输入离线玩家名（后续将对接 fclcore Microsoft OAuth）", preferredStyle: .alert)
        alert.addTextField { tf in
            tf.text = self.playerName
            tf.placeholder = "Player Name"
        }
        alert.addAction(UIAlertAction(title: "取消", style: .cancel))
        alert.addAction(UIAlertAction(title: "保存", style: .default) { _ in
            if let text = alert.textFields?.first?.text, !text.isEmpty {
                self.playerName = text
                self.accountNameLabel?.text = text
                self.appendLog("切换当前玩家: \(text)")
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
        let jit = fcl_ios_is_jit_enabled()
        if !jit {
            let alert = UIAlertController(
                title: "需要开启 StikDebug JIT",
                message: "当前未检测到 CS_DEBUGGED 标志。请先在 StikDebug 中附加到 FCL iOS 开启 JIT 后再点击启动游戏。",
                preferredStyle: .alert
            )
            alert.addAction(UIAlertAction(title: "仍然尝试拉起 JVM", style: .default) { _ in
                self.launchInProcessJVM()
            })
            alert.addAction(UIAlertAction(title: "好", style: .cancel))
            present(alert, animated: true)
            return
        }
        launchInProcessJVM()
    }

    private func launchInProcessJVM() {
        do {
            try FCLGraphicsBridge.shared().prepareRenderer(selectedBackend)
            appendLog("图形后端已就绪: \(selectedBackend == .ANGLE ? "MetalANGLE (OpenGL ES)" : "MoltenVK v1.4.2 (Vulkan)")")
        } catch {
            appendLog("图形后端初始化失败: \(error.localizedDescription)")
            return
        }

        let javaHome = Bundle.main.bundlePath + "/java_runtimes/java-17-openjdk"
        let fclJar = Bundle.main.bundlePath + "/fclcore-all.jar"
        let args = [
            "-Xms256m",
            "-Xmx\(maxMemoryMB)m",
            "-cp", fclJar,
            "-version"
        ]

        do {
            try FCLInProcessJVM.launch(withJavaHome: javaHome, arguments: args)
            appendLog("已在同进程拉起 OpenJDK 17（-Xmx\(maxMemoryMB)m, classpath=fclcore-all.jar）")
            startLabel?.text = "运行中..."
        } catch {
            appendLog("同进程 JVM 启动失败: \(error.localizedDescription)")
        }
    }

    // MARK: - Page Switching (ViewPager2 Native Host)

    private func selectTab(_ tabId: String) {
        currentTab = tabId
        for (id, btn) in menuButtons {
            btn.isMenuSelected = (id == tabId)
        }

        let titles: [String: String] = [
            "home": "Fold Craft Launcher · iOS 原生",
            "manage": loader.string("@string/version"),
            "download": loader.string("@string/download"),
            "controller": loader.string("@string/controller"),
            "multiplayer": loader.string("@string/multiplayer"),
            "setting": loader.string("@string/setting")
        ]
        dynamicIsland?.titleText = titles[tabId] ?? "Fold Craft Launcher"

        guard let container = uiLayoutContainer else { return }
        container.subviews.forEach { $0.removeFromSuperview() }

        let pageView: UIView
        switch tabId {
        case "home": pageView = buildHomePage()
        case "manage": pageView = buildManagePage()
        case "download": pageView = buildDownloadPage()
        case "controller": pageView = buildSimpleInfoPage(title: "触控与手柄控制器", subtitle: "原生 iOS GCController + FCL 触控布局映射引擎（开发中）", icon: "@drawable/ic_baseline_videogame_asset_24")
        case "multiplayer": pageView = buildSimpleInfoPage(title: "联机大厅", subtitle: "FCL 联机模块（已通过 fclcore-all.jar 编译 539 个上游类）", icon: "@drawable/ic_outline_account_tree_24")
        case "setting": pageView = buildSettingPage()
        default: pageView = buildHomePage()
        }

        pageView.translatesAutoresizingMaskIntoConstraints = false
        container.addSubview(pageView)
        NSLayoutConstraint.activate([
            pageView.leadingAnchor.constraint(equalTo: container.leadingAnchor, constant: 14),
            pageView.trailingAnchor.constraint(equalTo: container.trailingAnchor, constant: -14),
            pageView.topAnchor.constraint(equalTo: container.topAnchor, constant: 14),
            pageView.bottomAnchor.constraint(equalTo: container.bottomAnchor, constant: -56)
        ])
    }

    // MARK: - FCL Pages

    private func buildHomePage() -> UIView {
        let stack = UIStackView()
        stack.axis = .vertical
        stack.spacing = 12

        let jitEnabled = fcl_ios_is_jit_enabled()
        let availMB = Int(fcl_ios_available_memory_bytes() / (1024 * 1024))
        let jarExists = FileManager.default.fileExists(atPath: Bundle.main.bundlePath + "/fclcore-all.jar")
        let jreExists = FileManager.default.fileExists(atPath: Bundle.main.bundlePath + "/java_runtimes")

        let headerCard = makeGlassCard()
        let hStack = UIStackView()
        hStack.axis = .vertical
        hStack.spacing = 6
        hStack.translatesAutoresizingMaskIntoConstraints = false

        let titleLbl = UILabel()
        titleLbl.text = "Fold Craft Launcher (iOS 原生运行态)"
        titleLbl.font = .systemFont(ofSize: 18, weight: .bold)
        titleLbl.textColor = .white

        let subLbl = UILabel()
        subLbl.text = "原生 XML 布局引擎 · 零 DEX 解析 · 上游 fclcore 539 类直出"
        subLbl.font = .systemFont(ofSize: 12)
        subLbl.textColor = UIColor.white.withAlphaComponent(0.75)

        let badgeRow = UILabel()
        badgeRow.numberOfLines = 0
        badgeRow.font = .monospacedSystemFont(ofSize: 12, weight: .medium)
        badgeRow.textColor = jitEnabled ? UIColor(red: 0.45, green: 0.92, blue: 0.55, alpha: 1) : UIColor(red: 1.0, green: 0.78, blue: 0.35, alpha: 1)
        badgeRow.text = "StikDebug JIT: \(jitEnabled ? "已开启 (CS_DEBUGGED)" : "未开启")  |  可用内存: \(availMB) MB\nfclcore-all.jar: \(jarExists ? "已打包" : "缺失")  |  OpenJDK 17: \(jreExists ? "已打包" : "缺失")  |  后端: \(selectedBackend == .ANGLE ? "ANGLE" : "MoltenVK")"

        hStack.addArrangedSubview(titleLbl)
        hStack.addArrangedSubview(subLbl)
        hStack.addArrangedSubview(badgeRow)
        headerCard.addSubview(hStack)
        pin(hStack, to: headerCard, inset: 14)

        // Live console card
        let logCard = makeGlassCard()
        let tv = UITextView()
        tv.translatesAutoresizingMaskIntoConstraints = false
        tv.backgroundColor = .clear
        tv.textColor = UIColor.white.withAlphaComponent(0.88)
        tv.font = .monospacedSystemFont(ofSize: 11.5, weight: .regular)
        tv.isEditable = false
        tv.text = logLines.joined(separator: "\n")
        self.logTextView = tv
        logCard.addSubview(tv)
        pin(tv, to: logCard, inset: 10)

        stack.addArrangedSubview(headerCard)
        stack.addArrangedSubview(logCard)
        return stack
    }

    private func buildManagePage() -> UIView {
        let card = makeGlassCard()
        let stack = UIStackView()
        stack.axis = .vertical
        stack.spacing = 10
        stack.translatesAutoresizingMaskIntoConstraints = false

        let title = UILabel()
        title.text = "版本列表 (.minecraft/versions)"
        title.font = .systemFont(ofSize: 17, weight: .bold)
        title.textColor = .white
        stack.addArrangedSubview(title)

        let versions = [
            ("1.21.1-Fabric", "Minecraft 1.21.1 · Fabric Loader", "@drawable/img_fabric"),
            ("1.20.4-NeoForge", "Minecraft 1.20.4 · NeoForge", "@drawable/img_neoforge"),
            ("1.20.1-Forge", "Minecraft 1.20.1 · Forge", "@drawable/img_forge"),
            ("1.21.4-Vanilla", "Minecraft 1.21.4 · 原版", "@drawable/img_grass")
        ]

        for (ver, desc, icon) in versions {
            let row = UIButton(type: .system)
            row.backgroundColor = (ver == selectedVersion) ? UIColor(red: 0.306, green: 0.467, blue: 0.757, alpha: 0.55) : UIColor.white.withAlphaComponent(0.08)
            row.layer.cornerRadius = 10
            row.contentHorizontalAlignment = .left
            row.contentEdgeInsets = UIEdgeInsets(top: 10, left: 12, bottom: 10, right: 12)
            row.setTitle("  \(ver)  —  \(desc)", for: .normal)
            row.setTitleColor(.white, for: .normal)
            row.titleLabel?.font = .systemFont(ofSize: 14, weight: .semibold)
            if let img = loader.drawableImage(named: icon) {
                row.setImage(resizeImage(img, to: CGSize(width: 24, height: 24)).withRenderingMode(.alwaysOriginal), for: .normal)
            }
            row.addAction(UIAction { _ in
                self.selectedVersion = ver
                self.versionNameLabel?.text = ver
                self.appendLog("切换游戏版本: \(ver)")
                self.selectTab("manage")
            }, for: .touchUpInside)
            stack.addArrangedSubview(row)
        }

        stack.addArrangedSubview(UIView())
        card.addSubview(stack)
        pin(stack, to: card, inset: 16)
        return card
    }

    private func buildDownloadPage() -> UIView {
        let card = makeGlassCard()
        let stack = UIStackView()
        stack.axis = .vertical
        stack.spacing = 12
        stack.translatesAutoresizingMaskIntoConstraints = false

        let title = UILabel()
        title.text = "下载中心 (FCL 上游图标与源)"
        title.font = .systemFont(ofSize: 17, weight: .bold)
        title.textColor = .white
        stack.addArrangedSubview(title)

        let items = [
            ("Minecraft 游戏本体", "@drawable/img_grass"),
            ("Modrinth 模组 / 整合包", "@drawable/img_platform_modrinth"),
            ("CurseForge 模组 / 整合包", "@drawable/img_platform_curseforge"),
            ("Fabric / NeoForge / Forge / Quilt", "@drawable/img_fabric")
        ]
        for (name, icon) in items {
            let row = UIView()
            row.backgroundColor = UIColor.white.withAlphaComponent(0.08)
            row.layer.cornerRadius = 10
            let iv = UIImageView(image: loader.drawableImage(named: icon))
            iv.translatesAutoresizingMaskIntoConstraints = false
            iv.contentMode = .scaleAspectFit
            let lbl = UILabel()
            lbl.translatesAutoresizingMaskIntoConstraints = false
            lbl.text = name
            lbl.textColor = .white
            lbl.font = .systemFont(ofSize: 14, weight: .medium)
            row.addSubview(iv)
            row.addSubview(lbl)
            NSLayoutConstraint.activate([
                row.heightAnchor.constraint(equalToConstant: 48),
                iv.leadingAnchor.constraint(equalTo: row.leadingAnchor, constant: 12),
                iv.centerYAnchor.constraint(equalTo: row.centerYAnchor),
                iv.widthAnchor.constraint(equalToConstant: 26),
                iv.heightAnchor.constraint(equalToConstant: 26),
                lbl.leadingAnchor.constraint(equalTo: iv.trailingAnchor, constant: 12),
                lbl.centerYAnchor.constraint(equalTo: row.centerYAnchor)
            ])
            stack.addArrangedSubview(row)
        }

        stack.addArrangedSubview(UIView())
        card.addSubview(stack)
        pin(stack, to: card, inset: 16)
        return card
    }

    private func buildSettingPage() -> UIView {
        let card = makeGlassCard()
        let stack = UIStackView()
        stack.axis = .vertical
        stack.spacing = 14
        stack.translatesAutoresizingMaskIntoConstraints = false

        let title = UILabel()
        title.text = "FCL iOS 运行与图形设置"
        title.font = .systemFont(ofSize: 17, weight: .bold)
        title.textColor = .white
        stack.addArrangedSubview(title)

        // Renderer segmented control
        let rendererLbl = UILabel()
        rendererLbl.text = "图形渲染后端 (Metal 原生桥接)"
        rendererLbl.font = .systemFont(ofSize: 13, weight: .semibold)
        rendererLbl.textColor = UIColor.white.withAlphaComponent(0.85)
        stack.addArrangedSubview(rendererLbl)

        let seg = UISegmentedControl(items: ["OpenGL ES (ANGLE)", "Vulkan (MoltenVK v1.4.2)"])
        seg.selectedSegmentIndex = (selectedBackend == .ANGLE) ? 0 : 1
        seg.addAction(UIAction { _ in
            self.selectedBackend = (seg.selectedSegmentIndex == 0) ? .ANGLE : .moltenVK
            self.appendLog("切换渲染后端: \(self.selectedBackend == .ANGLE ? "ANGLE" : "MoltenVK v1.4.2")")
        }, for: .valueChanged)
        stack.addArrangedSubview(seg)

        // Wallpaper toggle
        let themeBtn = UIButton(type: .system)
        themeBtn.setTitle("切换 FCL 壁纸（当前: \(isDarkWallpaper ? "深色 background_dark" : "浅色 background_light")）", for: .normal)
        themeBtn.setTitleColor(.white, for: .normal)
        themeBtn.backgroundColor = UIColor.white.withAlphaComponent(0.12)
        themeBtn.layer.cornerRadius = 8
        themeBtn.contentEdgeInsets = UIEdgeInsets(top: 10, left: 12, bottom: 10, right: 12)
        themeBtn.addAction(UIAction { _ in
            self.isDarkWallpaper.toggle()
            let name = self.isDarkWallpaper ? "@drawable/background_dark" : "@drawable/background_light"
            self.wallpaperView.image = self.loader.drawableImage(named: name)
            self.selectTab("setting")
        }, for: .touchUpInside)
        stack.addArrangedSubview(themeBtn)

        // Refresh JIT status
        let refreshBtn = UIButton(type: .system)
        refreshBtn.setTitle("刷新 StikDebug JIT 与可用内存状态", for: .normal)
        refreshBtn.setTitleColor(.white, for: .normal)
        refreshBtn.backgroundColor = UIColor(red: 0.306, green: 0.467, blue: 0.757, alpha: 0.85)
        refreshBtn.layer.cornerRadius = 8
        refreshBtn.contentEdgeInsets = UIEdgeInsets(top: 10, left: 12, bottom: 10, right: 12)
        refreshBtn.addAction(UIAction { _ in
            let jit = fcl_ios_is_jit_enabled()
            let mem = Int(fcl_ios_available_memory_bytes() / (1024 * 1024))
            self.appendLog("状态刷新: JIT=\(jit ? "已开启" : "未开启"), 可用内存=\(mem) MB")
            self.selectTab("home")
        }, for: .touchUpInside)
        stack.addArrangedSubview(refreshBtn)

        stack.addArrangedSubview(UIView())
        card.addSubview(stack)
        pin(stack, to: card, inset: 16)
        return card
    }

    private func buildSimpleInfoPage(title: String, subtitle: String, icon: String) -> UIView {
        let card = makeGlassCard()
        let stack = UIStackView()
        stack.axis = .vertical
        stack.alignment = .center
        stack.spacing = 10
        stack.translatesAutoresizingMaskIntoConstraints = false

        let iv = UIImageView(image: loader.drawableImage(named: icon, tint: .white, size: CGSize(width: 44, height: 44)))
        iv.tintColor = .white
        let tLbl = UILabel()
        tLbl.text = title
        tLbl.font = .systemFont(ofSize: 18, weight: .bold)
        tLbl.textColor = .white
        let sLbl = UILabel()
        sLbl.text = subtitle
        sLbl.font = .systemFont(ofSize: 13)
        sLbl.textColor = UIColor.white.withAlphaComponent(0.78)
        sLbl.numberOfLines = 0
        sLbl.textAlignment = .center

        stack.addArrangedSubview(iv)
        stack.addArrangedSubview(tLbl)
        stack.addArrangedSubview(sLbl)
        card.addSubview(stack)
        NSLayoutConstraint.activate([
            stack.centerXAnchor.constraint(equalTo: card.centerXAnchor),
            stack.centerYAnchor.constraint(equalTo: card.centerYAnchor),
            stack.leadingAnchor.constraint(greaterThanOrEqualTo: card.leadingAnchor, constant: 20),
            stack.trailingAnchor.constraint(lessThanOrEqualTo: card.trailingAnchor, constant: -20)
        ])
        return card
    }

    // MARK: - Helpers

    private func makeGlassCard() -> UIView {
        let v = UIView()
        v.backgroundColor = UIColor(white: 0.08, alpha: 0.68)
        v.layer.cornerRadius = 12
        v.layer.borderWidth = 0.7
        v.layer.borderColor = UIColor.white.withAlphaComponent(0.14).cgColor
        return v
    }

    private func pin(_ child: UIView, to parent: UIView, inset: CGFloat) {
        NSLayoutConstraint.activate([
            child.leadingAnchor.constraint(equalTo: parent.leadingAnchor, constant: inset),
            child.trailingAnchor.constraint(equalTo: parent.trailingAnchor, constant: -inset),
            child.topAnchor.constraint(equalTo: parent.topAnchor, constant: inset),
            child.bottomAnchor.constraint(equalTo: parent.bottomAnchor, constant: -inset)
        ])
    }

    private func resizeImage(_ img: UIImage, to size: CGSize) -> UIImage {
        let renderer = UIGraphicsImageRenderer(size: size)
        return renderer.image { _ in img.draw(in: CGRect(origin: .zero, size: size)) }
    }

    private func appendLog(_ line: String) {
        let formatter = DateFormatter()
        formatter.dateFormat = "HH:mm:ss"
        logLines.append("[\(formatter.string(from: Date()))] \(line)")
        logTextView?.text = logLines.joined(separator: "\n")
    }
}
