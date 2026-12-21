import UIKit

// MARK: - FCL Custom Native UIKit Widgets (Zero DEX)

final class FCLMenuButtonView: UIButton {
    var androidId: String = ""
    var accentColor: UIColor = UIColor(red: 0.467, green: 0.592, blue: 0.812, alpha: 1.0) // #7797CF

    var isMenuSelected: Bool = false {
        didSet { updateAppearance() }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        layer.cornerRadius = 10
        imageView?.contentMode = .scaleAspectFit
        tintColor = .white
        updateAppearance()
    }

    required init?(coder: NSCoder) { fatalError() }

    private func updateAppearance() {
        UIView.animate(withDuration: 0.16) {
            if self.isMenuSelected {
                self.backgroundColor = self.accentColor.withAlphaComponent(0.92)
                self.tintColor = .white
                self.transform = CGAffineTransform(scaleX: 1.04, y: 1.04)
            } else {
                self.backgroundColor = .clear
                self.tintColor = UIColor.white.withAlphaComponent(0.85)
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
        backgroundColor = UIColor(white: 0.08, alpha: 0.82)
        layer.cornerRadius = 16
        layer.borderWidth = 0.8
        layer.borderColor = UIColor.white.withAlphaComponent(0.16).cgColor
        layer.shadowColor = UIColor.black.cgColor
        layer.shadowOpacity = 0.35
        layer.shadowRadius = 8
        layer.shadowOffset = CGSize(width: 0, height: 3)

        label.translatesAutoresizingMaskIntoConstraints = false
        label.font = .systemFont(ofSize: 13, weight: .semibold)
        label.textColor = .white
        label.textAlignment = .center
        label.text = titleText
        addSubview(label)

        NSLayoutConstraint.activate([
            label.leadingAnchor.constraint(equalTo: leadingAnchor, constant: 16),
            label.trailingAnchor.constraint(equalTo: trailingAnchor, constant: -16),
            label.topAnchor.constraint(equalTo: topAnchor, constant: 7),
            label.bottomAnchor.constraint(equalTo: bottomAnchor, constant: -7)
        ])
    }

    required init?(coder: NSCoder) { fatalError() }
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

    init(isDark: Bool = true) {
        self.isDark = isDark
    }

    static func inflate(layoutName: String, isDark: Bool = true) -> InflatedLayout? {
        guard let data = AndroidResourceLoader.shared.layoutXMLData(named: layoutName) else {
            return nil
        }

        // Pass 1: Parse layout XML into pure AST without triggering any nested XMLParser calls
        let delegate = LayoutASTParserDelegate()
        let parser = XMLParser(data: data)
        parser.delegate = delegate
        parser.parse()
        guard let astRoot = delegate.root else { return nil }

        // Pass 2: Build UIView hierarchy and load shape/vector drawables safely after layout parser exits
        let inflater = AndroidXMLInflater(isDark: isDark)
        let rootViewNode = inflater.buildViewTree(from: astRoot)
        inflater.applyConstraintsRecursively(node: rootViewNode, parent: nil)
        return InflatedLayout(rootView: rootViewNode.view, idMap: inflater.idMap)
    }

    private func buildViewTree(from ast: XMLASTNode) -> ViewNode {
        let view = createView(tag: ast.tag, attrs: ast.attrs)
        view.translatesAutoresizingMaskIntoConstraints = false

        if let rawId = ast.attrs["android:id"] {
            let cleanId = Self.stripIdPrefix(rawId)
            idMap[cleanId] = view
            if let menuBtn = view as? FCLMenuButtonView {
                menuBtn.androidId = cleanId
            }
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
        let view: UIView

        switch shortTag {
        case "FCLMenuView":
            let btn = FCLMenuButtonView(type: .system)
            if let src = attrs["android:src"],
               let img = loader.drawableImage(named: src, tint: .white, size: CGSize(width: 24, height: 24)) {
                btn.setImage(img, for: .normal)
            }
            NSLayoutConstraint.activate([
                btn.widthAnchor.constraint(equalToConstant: 44),
                btn.heightAnchor.constraint(equalToConstant: 44)
            ])
            view = btn

        case "FCLImageButton", "ImageButton":
            let btn = UIButton(type: .system)
            if let src = attrs["android:src"],
               let img = loader.drawableImage(named: src, tint: .white, size: CGSize(width: 22, height: 22)) {
                btn.setImage(img, for: .normal)
            }
            btn.tintColor = .white
            view = btn

        case "FCLImageView", "ImageView":
            let iv = UIImageView()
            iv.contentMode = .scaleAspectFit
            if let src = attrs["android:src"],
               let img = loader.drawableImage(named: src, size: CGSize(width: 32, height: 32)) {
                iv.image = img
            } else if let bg = attrs["android:background"],
                      bg.hasPrefix("@drawable/ic_"),
                      let img = loader.drawableImage(named: bg, tint: .white, size: CGSize(width: 22, height: 22)) {
                iv.image = img
                iv.tintColor = .white
            }
            view = iv

        case "FCLTextView", "TextView":
            let lbl = UILabel()
            lbl.text = loader.string(attrs["android:text"])
            let fontSize = Self.parseDimen(attrs["android:textSize"]) ?? 14
            let isBold = (attrs["android:textStyle"]?.contains("bold") == true)
            lbl.font = .systemFont(ofSize: fontSize, weight: isBold ? .bold : .regular)
            lbl.textColor = isDark ? .white : UIColor(white: 0.1, alpha: 1.0)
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

        case "FCLDynamicIsland":
            view = FCLDynamicIslandView()

        case "FCLProgressBar", "ProgressBar":
            let ind = UIActivityIndicatorView(style: .medium)
            ind.color = .white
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
                view.backgroundColor = shape.solidColor ?? UIColor(white: 0.12, alpha: 0.65)
                applyShapeCorners(view: view, shape: shape)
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

        if let parentNode = parent {
            let parentView = parentNode.view
            let padStart = Self.parseDimen(parentNode.attrs["android:paddingStart"]) ?? Self.parseDimen(parentNode.attrs["android:paddingHorizontal"]) ?? Self.parseDimen(parentNode.attrs["android:padding"]) ?? 0
            let padEnd = Self.parseDimen(parentNode.attrs["android:paddingEnd"]) ?? Self.parseDimen(parentNode.attrs["android:paddingHorizontal"]) ?? Self.parseDimen(parentNode.attrs["android:padding"]) ?? 0
            let padTop = Self.parseDimen(parentNode.attrs["android:paddingTop"]) ?? Self.parseDimen(parentNode.attrs["android:paddingVertical"]) ?? Self.parseDimen(parentNode.attrs["android:padding"]) ?? 0
            let padBottom = Self.parseDimen(parentNode.attrs["android:paddingBottom"]) ?? Self.parseDimen(parentNode.attrs["android:paddingVertical"]) ?? Self.parseDimen(parentNode.attrs["android:padding"]) ?? 0

            let mStart = Self.parseDimen(attrs["android:layout_marginStart"]) ?? Self.parseDimen(attrs["android:layout_marginHorizontal"]) ?? Self.parseDimen(attrs["android:layout_margin"]) ?? 0
            let mEnd = Self.parseDimen(attrs["android:layout_marginEnd"]) ?? Self.parseDimen(attrs["android:layout_marginHorizontal"]) ?? Self.parseDimen(attrs["android:layout_margin"]) ?? 0
            let mTop = Self.parseDimen(attrs["android:layout_marginTop"]) ?? Self.parseDimen(attrs["android:layout_marginVertical"]) ?? Self.parseDimen(attrs["android:layout_margin"]) ?? 0
            let mBottom = Self.parseDimen(attrs["android:layout_marginBottom"]) ?? Self.parseDimen(attrs["android:layout_marginVertical"]) ?? Self.parseDimen(attrs["android:layout_margin"]) ?? 0

            // Width / Height
            let wRaw = attrs["android:layout_width"] ?? "wrap_content"
            let hRaw = attrs["android:layout_height"] ?? "wrap_content"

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
                if let t = target { view.leadingAnchor.constraint(equalTo: t.leadingAnchor, constant: offset).isActive = true }
            }
            if let ref = attrs["app:layout_constraintStart_toEndOf"] {
                if let t = resolveTarget(ref, parent: parentView) {
                    view.leadingAnchor.constraint(equalTo: t.trailingAnchor, constant: mStart).isActive = true
                }
            }
            if let ref = attrs["app:layout_constraintEnd_toEndOf"] {
                let target = resolveTarget(ref, parent: parentView)
                let offset = (ref == "parent") ? -(padEnd + mEnd) : -mEnd
                if let t = target { view.trailingAnchor.constraint(equalTo: t.trailingAnchor, constant: offset).isActive = true }
            }
            if let ref = attrs["app:layout_constraintEnd_toStartOf"] {
                if let t = resolveTarget(ref, parent: parentView) {
                    view.trailingAnchor.constraint(equalTo: t.leadingAnchor, constant: -mEnd).isActive = true
                }
            }

            // Vertical Constraints
            if let ref = attrs["app:layout_constraintTop_toTopOf"] {
                let target = resolveTarget(ref, parent: parentView)
                let offset = (ref == "parent") ? (padTop + mTop) : mTop
                if let t = target { view.topAnchor.constraint(equalTo: t.topAnchor, constant: offset).isActive = true }
            }
            if let ref = attrs["app:layout_constraintTop_toBottomOf"] {
                if let t = resolveTarget(ref, parent: parentView) {
                    view.topAnchor.constraint(equalTo: t.bottomAnchor, constant: mTop).isActive = true
                }
            }
            if let ref = attrs["app:layout_constraintBottom_toBottomOf"] {
                let target = resolveTarget(ref, parent: parentView)
                let offset = (ref == "parent") ? -(padBottom + mBottom) : -mBottom
                if let t = target { view.bottomAnchor.constraint(equalTo: t.bottomAnchor, constant: offset).isActive = true }
            }
            if let ref = attrs["app:layout_constraintBottom_toTopOf"] {
                if let t = resolveTarget(ref, parent: parentView) {
                    view.bottomAnchor.constraint(equalTo: t.topAnchor, constant: -mBottom).isActive = true
                }
            }

            // Center wrap_content children constrained to both start and end of parent
            if wRaw == "wrap_content",
               attrs["app:layout_constraintStart_toStartOf"] == "parent",
               attrs["app:layout_constraintEnd_toEndOf"] == "parent" {
                view.centerXAnchor.constraint(equalTo: parentView.centerXAnchor).isActive = true
            }
        }

        // Ensure left_menu wraps its 44pt FCLMenuView icons cleanly
        if let rawId = attrs["android:id"], Self.stripIdPrefix(rawId) == "left_menu" {
            view.widthAnchor.constraint(equalToConstant: 56).isActive = true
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
