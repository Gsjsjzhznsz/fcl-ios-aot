import UIKit

// MARK: - FCL Custom Native UIKit Widgets (Zero DEX)

final class FCLMenuButtonView: UIButton {
    var androidId: String = ""
    var themeColor: UIColor = UIColor(red: 0.467, green: 0.592, blue: 0.812, alpha: 1.0) // #7797CF
    var isDarkMode: Bool = false {
        didSet { updateAppearance() }
    }

    var isMenuSelected: Bool = false {
        didSet { updateAppearance() }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        layer.cornerRadius = 8
        imageView?.contentMode = .scaleAspectFit
        updateAppearance()
    }

    required init?(coder: NSCoder) { fatalError() }

    private func updateAppearance() {
        let inactiveTint: UIColor = isDarkMode ? UIColor.white.withAlphaComponent(0.85) : UIColor(red: 0.08, green: 0.08, blue: 0.08, alpha: 0.85)
        UIView.animate(withDuration: 0.15) {
            if self.isMenuSelected {
                self.backgroundColor = self.themeColor.withAlphaComponent(0.28)
                self.tintColor = self.themeColor
                self.transform = CGAffineTransform(scaleX: 1.04, y: 1.04)
            } else {
                self.backgroundColor = .clear
                self.tintColor = inactiveTint
                self.transform = .identity
            }
        }
    }
}

final class FCLDynamicIslandView: UIView {
    private let label = UILabel()

    var titleText: String = "Fold Craft Launcher" {
        didSet { label.text = titleText }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = UIColor(red: 0.467, green: 0.592, blue: 0.812, alpha: 0.92) // #7797CF FCL theme color
        layer.cornerRadius = 15
        layer.shadowColor = UIColor.black.cgColor
        layer.shadowOpacity = 0.22
        layer.shadowRadius = 6
        layer.shadowOffset = CGSize(width: 0, height: 2)

        label.translatesAutoresizingMaskIntoConstraints = false
        label.font = .systemFont(ofSize: 13, weight: .semibold)
        label.textColor = .white
        label.textAlignment = .center
        label.text = titleText
        addSubview(label)

        NSLayoutConstraint.activate([
            label.leadingAnchor.constraint(equalTo: leadingAnchor, constant: 16),
            label.trailingAnchor.constraint(equalTo: trailingAnchor, constant: -16),
            label.topAnchor.constraint(equalTo: topAnchor, constant: 6),
            label.bottomAnchor.constraint(equalTo: bottomAnchor, constant: -6)
        ])
    }

    required init?(coder: NSCoder) { fatalError() }
}

final class FCLTabLayoutView: UIView {
    struct TabItemSpec {
        let title: String
        let iconRef: String?
    }

    private let scrollView = UIScrollView()
    private let stackView = UIStackView()
    private var buttons: [UIButton] = []
    private var indicatorBars: [UIView] = []
    private let themeColor = UIColor(red: 0.467, green: 0.592, blue: 0.812, alpha: 1.0)
    var isDarkMode: Bool = false
    var onTabSelected: ((Int, String) -> Void)?
    private(set) var selectedIndex: Int = 0
    private var tabTitles: [String] = []

    override init(frame: CGRect) {
        super.init(frame: frame)
        scrollView.translatesAutoresizingMaskIntoConstraints = false
        scrollView.showsHorizontalScrollIndicator = false
        addSubview(scrollView)

        stackView.translatesAutoresizingMaskIntoConstraints = false
        stackView.axis = .horizontal
        stackView.alignment = .fill
        stackView.distribution = .fill
        stackView.spacing = 4
        scrollView.addSubview(stackView)

        NSLayoutConstraint.activate([
            heightAnchor.constraint(equalToConstant: 44),
            scrollView.leadingAnchor.constraint(equalTo: leadingAnchor, constant: 6),
            scrollView.trailingAnchor.constraint(equalTo: trailingAnchor, constant: -6),
            scrollView.topAnchor.constraint(equalTo: topAnchor),
            scrollView.bottomAnchor.constraint(equalTo: bottomAnchor),

            stackView.leadingAnchor.constraint(equalTo: scrollView.contentLayoutGuide.leadingAnchor),
            stackView.trailingAnchor.constraint(equalTo: scrollView.contentLayoutGuide.trailingAnchor),
            stackView.topAnchor.constraint(equalTo: scrollView.contentLayoutGuide.topAnchor),
            stackView.bottomAnchor.constraint(equalTo: scrollView.contentLayoutGuide.bottomAnchor),
            stackView.heightAnchor.constraint(equalTo: scrollView.frameLayoutGuide.heightAnchor)
        ])
    }

    required init?(coder: NSCoder) { fatalError() }

    func configure(items: [TabItemSpec], isDark: Bool) {
        self.isDarkMode = isDark
        self.tabTitles = items.map { $0.title }
        stackView.arrangedSubviews.forEach { $0.removeFromSuperview() }
        buttons.removeAll()
        indicatorBars.removeAll()

        let loader = AndroidResourceLoader.shared
        for (idx, item) in items.enumerated() {
            let container = UIView()
            container.translatesAutoresizingMaskIntoConstraints = false

            let btn = UIButton(type: .system)
            btn.translatesAutoresizingMaskIntoConstraints = false
            btn.setTitle(" \(item.title)", for: .normal)
            btn.titleLabel?.font = .systemFont(ofSize: 13, weight: .medium)
            btn.contentEdgeInsets = UIEdgeInsets(top: 6, left: 10, bottom: 6, right: 10)
            if let iconRef = item.iconRef,
               let img = loader.drawableImage(named: iconRef, tint: themeColor, size: CGSize(width: 18, height: 18)) {
                btn.setImage(img, for: .normal)
            }
            btn.addAction(UIAction { [weak self] _ in
                self?.selectTab(index: idx, notify: true)
            }, for: .touchUpInside)

            let bar = UIView()
            bar.translatesAutoresizingMaskIntoConstraints = false
            bar.backgroundColor = themeColor
            bar.layer.cornerRadius = 1.5
            bar.isHidden = (idx != 0)

            container.addSubview(btn)
            container.addSubview(bar)
            NSLayoutConstraint.activate([
                btn.leadingAnchor.constraint(equalTo: container.leadingAnchor),
                btn.trailingAnchor.constraint(equalTo: container.trailingAnchor),
                btn.topAnchor.constraint(equalTo: container.topAnchor),
                btn.bottomAnchor.constraint(equalTo: container.bottomAnchor, constant: -3),

                bar.leadingAnchor.constraint(equalTo: container.leadingAnchor, constant: 10),
                bar.trailingAnchor.constraint(equalTo: container.trailingAnchor, constant: -10),
                bar.bottomAnchor.constraint(equalTo: container.bottomAnchor),
                bar.heightAnchor.constraint(equalToConstant: 3)
            ])

            buttons.append(btn)
            indicatorBars.append(bar)
            stackView.addArrangedSubview(container)
        }
        selectTab(index: 0, notify: false)
    }

    func selectTab(index: Int, notify: Bool) {
        guard index >= 0 && index < buttons.count else { return }
        selectedIndex = index
        let inactiveColor: UIColor = isDarkMode ? UIColor.white.withAlphaComponent(0.75) : UIColor(red: 0.15, green: 0.15, blue: 0.15, alpha: 0.8)
        for (i, btn) in buttons.enumerated() {
            let active = (i == index)
            btn.tintColor = active ? themeColor : inactiveColor
            btn.setTitleColor(active ? themeColor : inactiveColor, for: .normal)
            indicatorBars[i].isHidden = !active
        }
        if notify {
            onTabSelected?(index, tabTitles[index])
        }
    }
}

final class FCLSkinViewerView: UIView {
    private let avatarView = UIImageView()
    private let nameLabel = UILabel()

    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .clear

        avatarView.translatesAutoresizingMaskIntoConstraints = false
        avatarView.contentMode = .scaleAspectFit
        avatarView.image = AndroidResourceLoader.shared.drawableImage(named: "@drawable/img_app")
        avatarView.layer.shadowColor = UIColor.black.cgColor
        avatarView.layer.shadowOpacity = 0.28
        avatarView.layer.shadowRadius = 12
        avatarView.layer.shadowOffset = CGSize(width: 0, height: 6)

        nameLabel.translatesAutoresizingMaskIntoConstraints = false
        nameLabel.font = .systemFont(ofSize: 12, weight: .medium)
        nameLabel.textColor = UIColor.white.withAlphaComponent(0.85)
        nameLabel.textAlignment = .center
        nameLabel.text = "Steve"
        nameLabel.layer.shadowColor = UIColor.black.cgColor
        nameLabel.layer.shadowOpacity = 0.5
        nameLabel.layer.shadowRadius = 3
        nameLabel.layer.shadowOffset = CGSize(width: 0, height: 1)

        addSubview(avatarView)
        addSubview(nameLabel)
        NSLayoutConstraint.activate([
            avatarView.centerXAnchor.constraint(equalTo: centerXAnchor),
            avatarView.centerYAnchor.constraint(equalTo: centerYAnchor, constant: -10),
            avatarView.widthAnchor.constraint(equalToConstant: 120),
            avatarView.heightAnchor.constraint(equalToConstant: 120),

            nameLabel.topAnchor.constraint(equalTo: avatarView.bottomAnchor, constant: 10),
            nameLabel.centerXAnchor.constraint(equalTo: centerXAnchor)
        ])
    }

    required init?(coder: NSCoder) { fatalError() }

    func setPlayerName(_ name: String) {
        nameLabel.text = name
    }
}

// MARK: - Inflated Tree Result

struct InflatedLayout {
    let rootView: UIView
    let idMap: [String: UIView]

    func findViewById<T: UIView>(_ id: String, as type: T.Type = T.self) -> T? {
        return idMap[id] as? T
    }
}

// MARK: - Pass 1: Pure Non-Reentrant XML AST Parser

private final class XMLASTNode {
    let tag: String
    let attrs: [String: String]
    var children: [XMLASTNode] = []

    init(tag: String, attrs: [String: String]) {
        self.tag = tag
        self.attrs = attrs
    }
}

private final class LayoutASTParserDelegate: NSObject, XMLParserDelegate {
    private var stack: [XMLASTNode] = []
    var root: XMLASTNode?

    func parser(_ parser: XMLParser, didStartElement elementName: String, namespaceURI: String?, qualifiedName qName: String?, attributes attributeDict: [String: String] = [:]) {
        let node = XMLASTNode(tag: elementName, attrs: attributeDict)
        if let parent = stack.last {
            parent.children.append(node)
        }
        stack.append(node)
    }

    func parser(_ parser: XMLParser, didEndElement elementName: String, namespaceURI: String?, qualifiedName qName: String?) {
        guard let finished = stack.popLast() else { return }
        if stack.isEmpty {
            root = finished
        }
    }
}

// MARK: - Pass 2: Native Android XML Layout Inflater

final class AndroidXMLInflater {
    private struct ViewNode {
        let tag: String
        let attrs: [String: String]
        let view: UIView
        var children: [ViewNode] = []
    }

    private let loader = AndroidResourceLoader.shared
    private let isDark: Bool
    private var idMap: [String: UIView] = [:]

    init(isDark: Bool = false) {
        self.isDark = isDark
    }

    static func inflate(layoutName: String, isDark: Bool = false) -> InflatedLayout? {
        guard let data = AndroidResourceLoader.shared.layoutXMLData(named: layoutName) else {
            return nil
        }

        // Pass 1: Parse layout XML into pure AST (zero reentrant XMLParser calls)
        let delegate = LayoutASTParserDelegate()
        let parser = XMLParser(data: data)
        parser.delegate = delegate
        parser.parse()
        guard let astRoot = delegate.root else { return nil }

        // Pass 2: Build UIView hierarchy and load shape/vector drawables safely
        let inflater = AndroidXMLInflater(isDark: isDark)
        let rootViewNode = inflater.buildViewTree(from: astRoot)
        inflater.applyConstraintsRecursively(node: rootViewNode, parent: nil)
        return InflatedLayout(rootView: rootViewNode.view, idMap: inflater.idMap)
    }

    private func buildViewTree(from ast: XMLASTNode) -> ViewNode {
        let shortTag = ast.tag.components(separatedBy: ".").last ?? ast.tag
        let view = createView(tag: ast.tag, attrs: ast.attrs)
        view.translatesAutoresizingMaskIntoConstraints = false

        if let rawId = ast.attrs["android:id"] {
            let cleanId = Self.stripIdPrefix(rawId)
            idMap[cleanId] = view
            if let menuBtn = view as? FCLMenuButtonView {
                menuBtn.androidId = cleanId
            }
        }

        // Special container: FCLTabLayout consumes <TabItem> children directly
        if let tabLayout = view as? FCLTabLayoutView {
            let items: [FCLTabLayoutView.TabItemSpec] = ast.children.compactMap { child in
                let childShort = child.tag.components(separatedBy: ".").last ?? child.tag
                guard childShort == "TabItem" else { return nil }
                let title = loader.string(child.attrs["android:text"])
                let icon = child.attrs["android:icon"]
                return FCLTabLayoutView.TabItemSpec(title: title, iconRef: icon)
            }
            tabLayout.configure(items: items, isDark: isDark)
            return ViewNode(tag: ast.tag, attrs: ast.attrs, view: view, children: [])
        }

        // Special container: CoordinatorLayout (e.g. ui_setting.xml) stacks AppBarLayout + container vertically
        if shortTag == "CoordinatorLayout" {
            var childNodes: [ViewNode] = []
            for childAST in ast.children {
                let childNode = buildViewTree(from: childAST)
                view.addSubview(childNode.view)
                childNodes.append(childNode)
            }
            return ViewNode(tag: ast.tag, attrs: ast.attrs, view: view, children: childNodes)
        }

        // Special container: LinearLayout / LinearLayoutCompat / FCLLinearLayout -> UIStackView
        if let stack = view as? UIStackView {
            var childNodes: [ViewNode] = []
            for childAST in ast.children {
                let childNode = buildViewTree(from: childAST)
                stack.addArrangedSubview(childNode.view)
                childNodes.append(childNode)
            }
            return ViewNode(tag: ast.tag, attrs: ast.attrs, view: view, children: childNodes)
        }

        // Special container: ScrollView
        if let scroll = view as? UIScrollView {
            var childNodes: [ViewNode] = []
            for childAST in ast.children {
                let childNode = buildViewTree(from: childAST)
                scroll.addSubview(childNode.view)
                NSLayoutConstraint.activate([
                    childNode.view.leadingAnchor.constraint(equalTo: scroll.contentLayoutGuide.leadingAnchor),
                    childNode.view.trailingAnchor.constraint(equalTo: scroll.contentLayoutGuide.trailingAnchor),
                    childNode.view.topAnchor.constraint(equalTo: scroll.contentLayoutGuide.topAnchor),
                    childNode.view.bottomAnchor.constraint(equalTo: scroll.contentLayoutGuide.bottomAnchor),
                    childNode.view.widthAnchor.constraint(equalTo: scroll.frameLayoutGuide.widthAnchor)
                ])
                childNodes.append(childNode)
            }
            return ViewNode(tag: ast.tag, attrs: ast.attrs, view: view, children: childNodes)
        }

        // Special layout fix for left_menu: evenly spaced vertical stack matching Android FCL ConstraintLayout chain
        if let rawId = ast.attrs["android:id"], Self.stripIdPrefix(rawId) == "left_menu" {
            let vStack = UIStackView()
            vStack.translatesAutoresizingMaskIntoConstraints = false
            vStack.axis = .vertical
            vStack.alignment = .center
            vStack.distribution = .equalSpacing
            view.addSubview(vStack)
            NSLayoutConstraint.activate([
                vStack.leadingAnchor.constraint(equalTo: view.leadingAnchor, constant: 4),
                vStack.trailingAnchor.constraint(equalTo: view.trailingAnchor, constant: -4),
                vStack.topAnchor.constraint(equalTo: view.topAnchor, constant: 12),
                vStack.bottomAnchor.constraint(equalTo: view.bottomAnchor, constant: -12)
            ])
            var childNodes: [ViewNode] = []
            for childAST in ast.children {
                let childNode = buildViewTree(from: childAST)
                vStack.addArrangedSubview(childNode.view)
                childNodes.append(childNode)
            }
            return ViewNode(tag: ast.tag, attrs: ast.attrs, view: view, children: childNodes)
        }

        var childNodes: [ViewNode] = []
        for childAST in ast.children {
            let childNode = buildViewTree(from: childAST)
            view.addSubview(childNode.view)
            childNodes.append(childNode)
        }

        return ViewNode(tag: ast.tag, attrs: ast.attrs, view: view, children: childNodes)
    }

    // MARK: - View Factory

    private func createView(tag: String, attrs: [String: String]) -> UIView {
        let shortTag = tag.components(separatedBy: ".").last ?? tag
        let primaryTextColor: UIColor = isDark ? .white : (loader.color("@color/primary_text", isDark: false) ?? UIColor(white: 0.06, alpha: 1.0))
        let view: UIView

        switch shortTag {
        case "FCLMenuView":
            let btn = FCLMenuButtonView(type: .system)
            btn.isDarkMode = isDark
            if let src = attrs["android:src"],
               let img = loader.drawableImage(named: src, tint: primaryTextColor, size: CGSize(width: 24, height: 24)) {
                btn.setImage(img, for: .normal)
            }
            NSLayoutConstraint.activate([
                btn.widthAnchor.constraint(equalToConstant: 42),
                btn.heightAnchor.constraint(equalToConstant: 42)
            ])
            view = btn

        case "FCLTabLayout":
            let tab = FCLTabLayoutView()
            view = tab

        case "SkinViewer":
            view = FCLSkinViewerView()

        case "FCLImageButton", "ImageButton":
            let btn = UIButton(type: .system)
            if let src = attrs["android:src"],
               let img = loader.drawableImage(named: src, tint: primaryTextColor, size: CGSize(width: 20, height: 20)) {
                btn.setImage(img, for: .normal)
            }
            btn.tintColor = primaryTextColor
            view = btn

        case "FCLImageView", "ImageView":
            let iv = UIImageView()
            iv.contentMode = .scaleAspectFit
            if let src = attrs["android:src"],
               let img = loader.drawableImage(named: src, size: CGSize(width: 30, height: 30)) {
                iv.image = img
            } else if let bg = attrs["android:background"],
                      bg.hasPrefix("@drawable/ic_"),
                      let img = loader.drawableImage(named: bg, tint: primaryTextColor, size: CGSize(width: 20, height: 20)) {
                iv.image = img
                iv.tintColor = primaryTextColor
            }
            view = iv

        case "FCLTextView", "TextView":
            let lbl = UILabel()
            lbl.text = loader.string(attrs["android:text"])
            let fontSize = Self.parseDimen(attrs["android:textSize"]) ?? 14
            let isBold = (attrs["android:textStyle"]?.contains("bold") == true)
            lbl.font = .systemFont(ofSize: fontSize, weight: isBold ? .bold : .regular)
            lbl.textColor = primaryTextColor
            if attrs["android:singleLine"] == "true" {
                lbl.numberOfLines = 1
                lbl.lineBreakMode = .byTruncatingTail
            } else {
                lbl.numberOfLines = 0
            }
            if attrs["android:gravity"]?.contains("center") == true {
                lbl.textAlignment = .center
            }
            view = lbl

        case "FCLButton", "Button":
            let btn = UIButton(type: .system)
            btn.setTitle(loader.string(attrs["android:text"]), for: .normal)
            btn.setTitleColor(.white, for: .normal)
            btn.backgroundColor = UIColor(red: 0.467, green: 0.592, blue: 0.812, alpha: 0.92)
            btn.layer.cornerRadius = 8
            btn.contentEdgeInsets = UIEdgeInsets(top: 8, left: 14, bottom: 8, right: 14)
            view = btn

        case "FCLSwitch", "Switch":
            let row = UIStackView()
            row.axis = .horizontal
            row.alignment = .center
            row.distribution = .equalSpacing
            let lbl = UILabel()
            lbl.text = loader.string(attrs["android:text"])
            lbl.font = .systemFont(ofSize: 14, weight: .medium)
            lbl.textColor = primaryTextColor
            let sw = UISwitch()
            sw.onTintColor = UIColor(red: 0.467, green: 0.592, blue: 0.812, alpha: 1.0)
            row.addArrangedSubview(lbl)
            row.addArrangedSubview(sw)
            row.isLayoutMarginsRelativeArrangement = true
            row.layoutMargins = UIEdgeInsets(top: 8, left: 4, bottom: 8, right: 4)
            view = row

        case "LinearLayout", "LinearLayoutCompat", "FCLLinearLayout":
            let stack = UIStackView()
            stack.axis = (attrs["android:orientation"] == "horizontal") ? .horizontal : .vertical
            stack.spacing = 6
            stack.alignment = (stack.axis == .horizontal) ? .center : .fill
            stack.isLayoutMarginsRelativeArrangement = true
            let pad = Self.parseDimen(attrs["android:padding"]) ?? 0
            let padS = Self.parseDimen(attrs["android:paddingStart"]) ?? pad
            let padE = Self.parseDimen(attrs["android:paddingEnd"]) ?? pad
            let padT = Self.parseDimen(attrs["android:paddingTop"]) ?? pad
            let padB = Self.parseDimen(attrs["android:paddingBottom"]) ?? pad
            stack.layoutMargins = UIEdgeInsets(top: padT, left: padS, bottom: padB, right: padE)
            view = stack

        case "ScrollView":
            let sv = UIScrollView()
            sv.alwaysBounceVertical = true
            view = sv

        case "FCLDynamicIsland":
            view = FCLDynamicIslandView()

        case "FCLProgressBar", "ProgressBar":
            let ind = UIActivityIndicatorView(style: .medium)
            ind.color = primaryTextColor
            ind.hidesWhenStopped = true
            view = ind

        case "VideoView":
            let v = UIView()
            v.isUserInteractionEnabled = false
            v.backgroundColor = .clear
            view = v

        default:
            view = UIView()
        }

        // Visibility
        if let vis = attrs["android:visibility"] {
            if vis == "gone" || vis == "invisible" {
                view.isHidden = true
            }
        }

        // Background (ShapeDrawable or Color)
        if let bg = attrs["android:background"], !bg.hasPrefix("?"), !bg.hasPrefix("@drawable/ic_") {
            if let shape = loader.shapeDrawable(named: bg, isDark: isDark) {
                view.backgroundColor = shape.solidColor ?? (isDark ? UIColor(white: 0.14, alpha: 0.78) : UIColor(white: 0.96, alpha: 0.78))
                applyShapeCorners(view: view, shape: shape)
            } else if bg == "@android:color/darker_gray" {
                view.backgroundColor = UIColor.gray.withAlphaComponent(0.35)
            } else if let col = loader.color(bg, isDark: isDark) {
                view.backgroundColor = col
            }
        }

        return view
    }

    private func applyShapeCorners(view: UIView, shape: ShapeDrawableSpec) {
        if shape.cornerRadius > 0 {
            view.layer.cornerRadius = shape.cornerRadius
            view.layer.maskedCorners = [.layerMinXMinYCorner, .layerMaxXMinYCorner, .layerMinXMaxYCorner, .layerMaxXMaxYCorner]
        } else {
            let maxR = max(shape.topLeftRadius ?? 0, shape.topRightRadius ?? 0, shape.bottomLeftRadius ?? 0, shape.bottomRightRadius ?? 0)
            if maxR > 0 {
                view.layer.cornerRadius = maxR
                var mask: CACornerMask = []
                if (shape.topLeftRadius ?? 0) > 0 { mask.insert(.layerMinXMinYCorner) }
                if (shape.topRightRadius ?? 0) > 0 { mask.insert(.layerMaxXMinYCorner) }
                if (shape.bottomLeftRadius ?? 0) > 0 { mask.insert(.layerMinXMaxYCorner) }
                if (shape.bottomRightRadius ?? 0) > 0 { mask.insert(.layerMaxXMaxYCorner) }
                view.layer.maskedCorners = mask
            }
        }
        if let sc = shape.strokeColor, shape.strokeWidth > 0 {
            view.layer.borderColor = sc.cgColor
            view.layer.borderWidth = shape.strokeWidth
        }
    }

    // MARK: - ConstraintLayout -> AutoLayout NSLayoutConstraint

    private func applyConstraintsRecursively(node: ViewNode, parent: ViewNode?) {
        let view = node.view
        let attrs = node.attrs
        let shortTag = node.tag.components(separatedBy: ".").last ?? node.tag

        // Special handling for CoordinatorLayout (ui_setting.xml: FCLAppBarLayout on top, FCLUILayout below)
        if shortTag == "CoordinatorLayout", node.children.count >= 2 {
            let appBar = node.children[0]
            let content = node.children[1]
            NSLayoutConstraint.activate([
                appBar.view.leadingAnchor.constraint(equalTo: view.leadingAnchor),
                appBar.view.trailingAnchor.constraint(equalTo: view.trailingAnchor),
                appBar.view.topAnchor.constraint(equalTo: view.topAnchor),

                content.view.leadingAnchor.constraint(equalTo: view.leadingAnchor),
                content.view.trailingAnchor.constraint(equalTo: view.trailingAnchor),
                content.view.topAnchor.constraint(equalTo: appBar.view.bottomAnchor),
                content.view.bottomAnchor.constraint(equalTo: view.bottomAnchor)
            ])
            for child in appBar.children {
                NSLayoutConstraint.activate([
                    child.view.leadingAnchor.constraint(equalTo: appBar.view.leadingAnchor, constant: 10),
                    child.view.trailingAnchor.constraint(equalTo: appBar.view.trailingAnchor, constant: -10),
                    child.view.topAnchor.constraint(equalTo: appBar.view.topAnchor, constant: 10),
                    child.view.bottomAnchor.constraint(equalTo: appBar.view.bottomAnchor)
                ])
            }
            return
        }

        // Skip constraint layout for children inside UIStackView or left_menu (already arranged cleanly)
        if let parentNode = parent {
            let parentShort = parentNode.tag.components(separatedBy: ".").last ?? parentNode.tag
            let parentId = parentNode.attrs["android:id"].map(Self.stripIdPrefix) ?? ""
            if parentNode.view is UIStackView || parentNode.view is UIScrollView || parentId == "left_menu" || parentShort == "FCLAppBarLayout" {
                let wRaw = attrs["android:layout_width"] ?? "wrap_content"
                let hRaw = attrs["android:layout_height"] ?? "wrap_content"
                if wRaw != "wrap_content" && wRaw != "match_parent" && wRaw != "0dp", let wVal = Self.parseDimen(wRaw) {
                    view.widthAnchor.constraint(equalToConstant: wVal).isActive = true
                }
                if hRaw != "wrap_content" && hRaw != "match_parent" && hRaw != "0dp", let hVal = Self.parseDimen(hRaw) {
                    view.heightAnchor.constraint(equalToConstant: hVal).isActive = true
                }
                for child in node.children {
                    applyConstraintsRecursively(node: child, parent: node)
                }
                return
            }

            let parentView = parentNode.view
            let padStart = Self.parseDimen(parentNode.attrs["android:paddingStart"]) ?? Self.parseDimen(parentNode.attrs["android:paddingHorizontal"]) ?? Self.parseDimen(parentNode.attrs["android:padding"]) ?? 0
            let padEnd = Self.parseDimen(parentNode.attrs["android:paddingEnd"]) ?? Self.parseDimen(parentNode.attrs["android:paddingHorizontal"]) ?? Self.parseDimen(parentNode.attrs["android:padding"]) ?? 0
            let padTop = Self.parseDimen(parentNode.attrs["android:paddingTop"]) ?? Self.parseDimen(parentNode.attrs["android:paddingVertical"]) ?? Self.parseDimen(parentNode.attrs["android:padding"]) ?? 0
            let padBottom = Self.parseDimen(parentNode.attrs["android:paddingBottom"]) ?? Self.parseDimen(parentNode.attrs["android:paddingVertical"]) ?? Self.parseDimen(parentNode.attrs["android:padding"]) ?? 0

            let mStart = Self.parseDimen(attrs["android:layout_marginStart"]) ?? Self.parseDimen(attrs["android:layout_marginHorizontal"]) ?? Self.parseDimen(attrs["android:layout_margin"]) ?? 0
            let mEnd = Self.parseDimen(attrs["android:layout_marginEnd"]) ?? Self.parseDimen(attrs["android:layout_marginHorizontal"]) ?? Self.parseDimen(attrs["android:layout_margin"]) ?? 0
            let mTop = Self.parseDimen(attrs["android:layout_marginTop"]) ?? Self.parseDimen(attrs["android:layout_marginVertical"]) ?? Self.parseDimen(attrs["android:layout_margin"]) ?? 0
            let mBottom = Self.parseDimen(attrs["android:layout_marginBottom"]) ?? Self.parseDimen(attrs["android:layout_marginVertical"]) ?? Self.parseDimen(attrs["android:layout_margin"]) ?? 0

            let wRaw = attrs["android:layout_width"] ?? "wrap_content"
            let hRaw = attrs["android:layout_height"] ?? "wrap_content"
            let nodeId = attrs["android:id"].map(Self.stripIdPrefix) ?? ""

            if let wPct = attrs["app:layout_constraintWidth_percent"], let pct = Double(wPct) {
                view.widthAnchor.constraint(equalTo: parentView.widthAnchor, multiplier: CGFloat(pct)).isActive = true
            } else if wRaw == "match_parent" {
                view.leadingAnchor.constraint(equalTo: parentView.leadingAnchor, constant: padStart + mStart).isActive = true
                view.trailingAnchor.constraint(equalTo: parentView.trailingAnchor, constant: -(padEnd + mEnd)).isActive = true
            } else if wRaw != "wrap_content" && wRaw != "0dp", let wVal = Self.parseDimen(wRaw) {
                view.widthAnchor.constraint(equalToConstant: wVal).isActive = true
            }

            if let hPct = attrs["app:layout_constraintHeight_percent"], let pct = Double(hPct) {
                view.heightAnchor.constraint(equalTo: parentView.heightAnchor, multiplier: CGFloat(pct)).isActive = true
            } else if hRaw == "match_parent" {
                view.topAnchor.constraint(equalTo: parentView.topAnchor, constant: padTop + mTop).isActive = true
                view.bottomAnchor.constraint(equalTo: parentView.bottomAnchor, constant: -(padBottom + mBottom)).isActive = true
            } else if hRaw != "wrap_content" && hRaw != "0dp", let hVal = Self.parseDimen(hRaw) {
                view.heightAnchor.constraint(equalToConstant: hVal).isActive = true
            }

            // Horizontal Constraints
            if let ref = attrs["app:layout_constraintStart_toStartOf"] {
                let target = resolveTarget(ref, parent: parentView)
                let offset = (ref == "parent") ? (padStart + mStart) : mStart
                if let t = target {
                    let c = view.leadingAnchor.constraint(equalTo: t.leadingAnchor, constant: offset)
                    if attrs["app:layout_constraintHorizontal_bias"] != nil && wRaw == "0dp" { c.priority = .defaultHigh }
                    c.isActive = true
                }
            }
            if let ref = attrs["app:layout_constraintStart_toEndOf"] {
                if let t = resolveTarget(ref, parent: parentView) {
                    view.leadingAnchor.constraint(equalTo: t.trailingAnchor, constant: mStart).isActive = true
                }
            }
            if let ref = attrs["app:layout_constraintEnd_toEndOf"] {
                let target = resolveTarget(ref, parent: parentView)
                let offset = (ref == "parent") ? -(padEnd + mEnd) : -mEnd
                if let t = target {
                    let skipRight = (attrs["app:layout_constraintHorizontal_bias"] == "0")
                    if !skipRight {
                        view.trailingAnchor.constraint(equalTo: t.trailingAnchor, constant: offset).isActive = true
                    }
                }
            }
            if let ref = attrs["app:layout_constraintEnd_toStartOf"] {
                if let t = resolveTarget(ref, parent: parentView) {
                    view.trailingAnchor.constraint(equalTo: t.leadingAnchor, constant: -mEnd).isActive = true
                }
            }

            // Vertical Constraints (center wrap_content views when constrained both top & bottom, e.g. account card)
            let hasTop = attrs["app:layout_constraintTop_toTopOf"] != nil || attrs["app:layout_constraintTop_toBottomOf"] != nil
            let hasBottom = attrs["app:layout_constraintBottom_toBottomOf"] != nil || attrs["app:layout_constraintBottom_toTopOf"] != nil

            if nodeId == "account" {
                view.centerXAnchor.constraint(equalTo: parentView.centerXAnchor).isActive = true
                view.topAnchor.constraint(greaterThanOrEqualTo: parentView.topAnchor, constant: 24).isActive = true
                if let vc = idMap["version_card"] {
                    let midGuide = UILayoutGuide()
                    parentView.addLayoutGuide(midGuide)
                    NSLayoutConstraint.activate([
                        midGuide.topAnchor.constraint(equalTo: parentView.topAnchor),
                        midGuide.bottomAnchor.constraint(equalTo: vc.topAnchor),
                        view.centerYAnchor.constraint(equalTo: midGuide.centerYAnchor)
                    ])
                }
            } else {
                if let ref = attrs["app:layout_constraintTop_toTopOf"] {
                    let target = resolveTarget(ref, parent: parentView)
                    let offset = (ref == "parent") ? (padTop + mTop) : mTop
                    if let t = target {
                        let c = (hRaw == "wrap_content" && hasBottom) ? view.topAnchor.constraint(greaterThanOrEqualTo: t.topAnchor, constant: offset) : view.topAnchor.constraint(equalTo: t.topAnchor, constant: offset)
                        c.isActive = true
                    }
                }
                if let ref = attrs["app:layout_constraintTop_toBottomOf"] {
                    if let t = resolveTarget(ref, parent: parentView) {
                        view.topAnchor.constraint(equalTo: t.bottomAnchor, constant: mTop).isActive = true
                    }
                }
                if let ref = attrs["app:layout_constraintBottom_toBottomOf"] {
                    let target = resolveTarget(ref, parent: parentView)
                    let offset = (ref == "parent") ? -(padBottom + mBottom) : -mBottom
                    if let t = target {
                        let c = (hRaw == "wrap_content" && hasTop) ? view.bottomAnchor.constraint(lessThanOrEqualTo: t.bottomAnchor, constant: offset) : view.bottomAnchor.constraint(equalTo: t.bottomAnchor, constant: offset)
                        c.isActive = true
                    }
                }
                if let ref = attrs["app:layout_constraintBottom_toTopOf"] {
                    if let t = resolveTarget(ref, parent: parentView) {
                        view.bottomAnchor.constraint(equalTo: t.topAnchor, constant: -mBottom).isActive = true
                    }
                }
                if hRaw == "wrap_content" && hasTop && hasBottom {
                    view.centerYAnchor.constraint(equalTo: parentView.centerYAnchor).isActive = true
                }
            }

            if wRaw == "wrap_content",
               attrs["app:layout_constraintStart_toStartOf"] == "parent",
               attrs["app:layout_constraintEnd_toEndOf"] == "parent" {
                view.centerXAnchor.constraint(equalTo: parentView.centerXAnchor).isActive = true
            }
        }

        if let rawId = attrs["android:id"], Self.stripIdPrefix(rawId) == "left_menu" {
            view.widthAnchor.constraint(equalToConstant: 54).isActive = true
        }

        for child in node.children {
            applyConstraintsRecursively(node: child, parent: node)
        }
    }

    private func resolveTarget(_ ref: String, parent: UIView) -> UIView? {
        if ref == "parent" { return parent }
        let id = Self.stripIdPrefix(ref)
        return idMap[id]
    }

    static func stripIdPrefix(_ raw: String) -> String {
        if raw.hasPrefix("@+id/") { return String(raw.dropFirst("@+id/".count)) }
        if raw.hasPrefix("@id/") { return String(raw.dropFirst("@id/".count)) }
        return raw
    }

    static func parseDimen(_ raw: String?) -> CGFloat? {
        guard let raw = raw else { return nil }
        let cleaned = raw
            .replacingOccurrences(of: "dp", with: "")
            .replacingOccurrences(of: "dip", with: "")
            .replacingOccurrences(of: "sp", with: "")
            .replacingOccurrences(of: "px", with: "")
        guard let val = Double(cleaned) else { return nil }
        return CGFloat(val)
    }
}
