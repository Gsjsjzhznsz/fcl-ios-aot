import UIKit
import CoreGraphics

struct ShapeDrawableSpec {
    var solidColor: UIColor?
    var cornerRadius: CGFloat = 0
    var topLeftRadius: CGFloat?
    var topRightRadius: CGFloat?
    var bottomLeftRadius: CGFloat?
    var bottomRightRadius: CGFloat?
    var strokeColor: UIColor?
    var strokeWidth: CGFloat = 0
}

final class AndroidResourceLoader {
    static let shared = AndroidResourceLoader()

    let resRoot: String
    private var strings: [String: String] = [:]
    private var colors: [String: UIColor] = [:]
    private var nightColors: [String: UIColor] = [:]
    private var imageCache: [String: UIImage] = [:]
    private var shapeCache: [String: ShapeDrawableSpec] = [:]

    private init() {
        self.resRoot = Bundle.main.bundlePath + "/fcl-res"
        loadStrings()
        loadColors()
    }

    // MARK: - Strings

    private func loadStrings() {
        parseValuesXML(at: "\(resRoot)/values/strings.xml", intoStrings: true)
        // Prefer Simplified Chinese if present in upstream FCL (values-zh or values-zh-rCN)
        parseValuesXML(at: "\(resRoot)/values-zh/strings.xml", intoStrings: true)
        parseValuesXML(at: "\(resRoot)/values-zh-rCN/strings.xml", intoStrings: true)
    }

    private func loadColors() {
        parseValuesXML(at: "\(resRoot)/values/colors.xml", intoStrings: false, isNight: false)
        parseValuesXML(at: "\(resRoot)/values-night/colors.xml", intoStrings: false, isNight: true)
    }

    private func parseValuesXML(at path: String, intoStrings: Bool, isNight: Bool = false) {
        guard FileManager.default.fileExists(atPath: path),
              let data = FileManager.default.contents(atPath: path) else { return }
        let delegate = SimpleValuesParserDelegate(isStrings: intoStrings)
        let parser = XMLParser(data: data)
        parser.delegate = delegate
        parser.parse()
        if intoStrings {
            for (k, v) in delegate.entries {
                strings[k] = v
            }
        } else {
            for (k, v) in delegate.entries {
                if let c = Self.parseHexColor(v) {
                    if isNight {
                        nightColors[k] = c
                    } else {
                        colors[k] = c
                    }
                }
            }
        }
    }

    func string(_ refOrLiteral: String?) -> String {
        guard let raw = refOrLiteral else { return "" }
        if raw.hasPrefix("@string/") {
            let key = String(raw.dropFirst("@string/".count))
            return strings[key] ?? key
        }
        return raw
    }

    func color(_ refOrHex: String?, isDark: Bool = true) -> UIColor? {
        guard let raw = refOrHex, !raw.isEmpty else { return nil }
        if raw.hasPrefix("#") {
            return Self.parseHexColor(raw)
        }
        if raw.hasPrefix("@color/") {
            let key = String(raw.dropFirst("@color/".count))
            if isDark, let nc = nightColors[key] { return nc }
            if let c = colors[key] { return c }
        }
        if raw == "@android:color/white" { return .white }
        if raw == "@android:color/black" { return .black }
        if raw == "@android:color/transparent" { return .clear }
        return nil
    }

    static func parseHexColor(_ raw: String) -> UIColor? {
        var hex = raw.trimmingCharacters(in: .whitespacesAndNewlines)
        if hex.hasPrefix("#") { hex.removeFirst() }
        var val: UInt64 = 0
        guard Scanner(string: hex).scanHexInt64(&val) else { return nil }
        switch hex.count {
        case 6:
            let r = CGFloat((val >> 16) & 0xFF) / 255.0
            let g = CGFloat((val >> 8) & 0xFF) / 255.0
            let b = CGFloat(val & 0xFF) / 255.0
            return UIColor(red: r, green: g, blue: b, alpha: 1.0)
        case 8:
            let a = CGFloat((val >> 24) & 0xFF) / 255.0
            let r = CGFloat((val >> 16) & 0xFF) / 255.0
            let g = CGFloat((val >> 8) & 0xFF) / 255.0
            let b = CGFloat(val & 0xFF) / 255.0
            return UIColor(red: r, green: g, blue: b, alpha: a)
        default:
            return nil
        }
    }

    // MARK: - Layout XML Data

    func layoutXMLData(named name: String) -> Data? {
        let clean = name.hasSuffix(".xml") ? name : "\(name).xml"
        let path = "\(resRoot)/layout/\(clean)"
        return FileManager.default.contents(atPath: path)
    }

    // MARK: - Drawables (Bitmap, VectorDrawable, ShapeDrawable)

    func drawableImage(named ref: String?, tint: UIColor? = nil, size: CGSize = CGSize(width: 24, height: 24)) -> UIImage? {
        guard let raw = ref, !raw.isEmpty else { return nil }
        let name: String
        if raw.hasPrefix("@drawable/") {
            name = String(raw.dropFirst("@drawable/".count))
        } else if raw.hasPrefix("@mipmap/") {
            name = String(raw.dropFirst("@mipmap/".count))
        } else {
            name = raw
        }

        let cacheKey = "\(name)_\(Int(size.width))x\(Int(size.height))"
        if let cached = imageCache[cacheKey] {
            return tint != nil ? cached.withRenderingMode(.alwaysTemplate) : cached
        }

        // 1. Try raster images in drawable/
        for ext in ["png", "jpg", "jpeg", "webp"] {
            let path = "\(resRoot)/drawable/\(name).\(ext)"
            if FileManager.default.fileExists(atPath: path), let img = UIImage(contentsOfFile: path) {
                imageCache[cacheKey] = img
                return img
            }
        }

        // 2. Try VectorDrawable XML in drawable/
        let xmlPath = "\(resRoot)/drawable/\(name).xml"
        if let data = FileManager.default.contents(atPath: xmlPath),
           let vecImg = VectorDrawableRenderer.render(xmlData: data, targetSize: size) {
            let templateImg = vecImg.withRenderingMode(.alwaysTemplate)
            imageCache[cacheKey] = templateImg
            return templateImg
        }

        return nil
    }

    func shapeDrawable(named ref: String?, isDark: Bool = true) -> ShapeDrawableSpec? {
        guard let raw = ref, raw.hasPrefix("@drawable/") else { return nil }
        let name = String(raw.dropFirst("@drawable/".count))
        let cacheKey = "\(name)_\(isDark)"
        if let cached = shapeCache[cacheKey] { return cached }

        let xmlPath = "\(resRoot)/drawable/\(name).xml"
        guard let data = FileManager.default.contents(atPath: xmlPath) else { return nil }
        let delegate = ShapeXMLParserDelegate(loader: self, isDark: isDark)
        let parser = XMLParser(data: data)
        parser.delegate = delegate
        parser.parse()
        if let spec = delegate.spec {
            shapeCache[cacheKey] = spec
            return spec
        }
        return nil
    }
}

// MARK: - Values XML Parser

private final class SimpleValuesParserDelegate: NSObject, XMLParserDelegate {
    let isStrings: Bool
    var entries: [String: String] = [:]
    private var currentKey: String?
    private var currentValue = ""

    init(isStrings: Bool) {
        self.isStrings = isStrings
    }

    func parser(_ parser: XMLParser, didStartElement elementName: String, namespaceURI: String?, qualifiedName qName: String?, attributes attributeDict: [String: String] = [:]) {
        let targetTag = isStrings ? "string" : "color"
        if elementName == targetTag, let name = attributeDict["name"] {
            currentKey = name
            currentValue = ""
        }
    }

    func parser(_ parser: XMLParser, foundCharacters string: String) {
        if currentKey != nil {
            currentValue += string
        }
    }

    func parser(_ parser: XMLParser, didEndElement elementName: String, namespaceURI: String?, qualifiedName qName: String?) {
        let targetTag = isStrings ? "string" : "color"
        if elementName == targetTag, let key = currentKey {
            let cleaned = currentValue
                .trimmingCharacters(in: .whitespacesAndNewlines)
                .replacingOccurrences(of: "\\n", with: "\n")
                .replacingOccurrences(of: "\\'", with: "'")
                .replacingOccurrences(of: "\\\"", with: "\"")
            entries[key] = cleaned
            currentKey = nil
            currentValue = ""
        }
    }
}

// MARK: - Shape XML Parser

private final class ShapeXMLParserDelegate: NSObject, XMLParserDelegate {
    weak var loader: AndroidResourceLoader?
    let isDark: Bool
    var spec: ShapeDrawableSpec?

    init(loader: AndroidResourceLoader, isDark: Bool) {
        self.loader = loader
        self.isDark = isDark
    }

    func parser(_ parser: XMLParser, didStartElement elementName: String, namespaceURI: String?, qualifiedName qName: String?, attributes attributeDict: [String: String] = [:]) {
        if elementName == "shape" {
            spec = ShapeDrawableSpec()
        } else if elementName == "solid", spec != nil {
            if let col = attributeDict["android:color"] {
                spec?.solidColor = loader?.color(col, isDark: isDark)
            }
        } else if elementName == "corners", spec != nil {
            if let r = attributeDict["android:radius"] { spec?.cornerRadius = parseDimen(r) }
            if let r = attributeDict["android:topLeftRadius"] { spec?.topLeftRadius = parseDimen(r) }
            if let r = attributeDict["android:topRightRadius"] { spec?.topRightRadius = parseDimen(r) }
            if let r = attributeDict["android:bottomLeftRadius"] { spec?.bottomLeftRadius = parseDimen(r) }
            if let r = attributeDict["android:bottomRightRadius"] { spec?.bottomRightRadius = parseDimen(r) }
        } else if elementName == "stroke", spec != nil {
            if let col = attributeDict["android:color"] {
                spec?.strokeColor = loader?.color(col, isDark: isDark)
            }
            if let w = attributeDict["android:width"] {
                spec?.strokeWidth = parseDimen(w)
            }
        }
    }

    private func parseDimen(_ raw: String) -> CGFloat {
        let s = raw.replacingOccurrences(of: "dp", with: "")
            .replacingOccurrences(of: "dip", with: "")
            .replacingOccurrences(of: "px", with: "")
        return CGFloat(Double(s) ?? 0)
    }
}

// MARK: - Native CoreGraphics Android VectorDrawable Renderer

final class VectorDrawableRenderer: NSObject, XMLParserDelegate {
    private var viewportWidth: CGFloat = 24
    private var viewportHeight: CGFloat = 24
    private var paths: [(pathData: String, fillColor: UIColor, evenOdd: Bool)] = []
    private var isVector = false

    static func render(xmlData: Data, targetSize: CGSize) -> UIImage? {
        let renderer = VectorDrawableRenderer()
        let parser = XMLParser(data: xmlData)
        parser.delegate = renderer
        parser.parse()
        guard renderer.isVector, !renderer.paths.isEmpty else { return nil }

        let format = UIGraphicsImageRendererFormat()
        format.scale = UIScreen.main.scale
        format.opaque = false
        let imgRenderer = UIGraphicsImageRenderer(size: targetSize, format: format)
        return imgRenderer.image { ctx in
            let cg = ctx.cgContext
            let sx = targetSize.width / max(renderer.viewportWidth, 1)
            let sy = targetSize.height / max(renderer.viewportHeight, 1)
            cg.scaleBy(x: sx, y: sy)

            for item in renderer.paths {
                let cgPath = Self.buildCGPath(from: item.pathData)
                cg.addPath(cgPath)
                cg.setFillColor(item.fillColor.cgColor)
                if item.evenOdd {
                    cg.fillPath(using: .evenOdd)
                } else {
                    cg.fillPath()
                }
            }
        }
    }

    func parser(_ parser: XMLParser, didStartElement elementName: String, namespaceURI: String?, qualifiedName qName: String?, attributes attributeDict: [String: String] = [:]) {
        if elementName == "vector" {
            isVector = true
            if let vw = attributeDict["android:viewportWidth"], let v = Double(vw) { viewportWidth = CGFloat(v) }
            if let vh = attributeDict["android:viewportHeight"], let v = Double(vh) { viewportHeight = CGFloat(v) }
        } else if elementName == "path", let d = attributeDict["android:pathData"] {
            let fillRaw = attributeDict["android:fillColor"] ?? "#FFFFFFFF"
            let fill = AndroidResourceLoader.parseHexColor(fillRaw) ?? .white
            let evenOdd = (attributeDict["android:fillType"] == "evenOdd")
            paths.append((d, fill, evenOdd))
        }
    }

    // SVG / Android VectorDrawable pathData parser -> CGMutablePath
    static func buildCGPath(from d: String) -> CGPath {
        let path = CGMutablePath()
        let tokens = tokenizePathData(d)
        var i = 0
        var cmd: Character = "M"
        var cur = CGPoint.zero
        var start = CGPoint.zero
        var lastControl: CGPoint? = nil

        func nextFloat() -> CGFloat {
            guard i < tokens.count else { return 0 }
            let val = CGFloat(Double(tokens[i]) ?? 0)
            i += 1
            return val
        }

        func hasNumber() -> Bool {
            guard i < tokens.count else { return false }
            let first = tokens[i].first ?? " "
            return first.isNumber || first == "-" || first == "+" || first == "."
        }

        while i < tokens.count {
            let tok = tokens[i]
            if tok.count == 1, let ch = tok.first, ch.isLetter {
                cmd = ch
                i += 1
                if cmd == "Z" || cmd == "z" {
                    path.closeSubpath()
                    cur = start
                    lastControl = nil
                    continue
                }
            }

            switch cmd {
            case "M", "m":
                let rel = (cmd == "m")
                var firstPair = true
                while hasNumber() {
                    let x = nextFloat() + (rel ? cur.x : 0)
                    let y = nextFloat() + (rel ? cur.y : 0)
                    cur = CGPoint(x: x, y: y)
                    if firstPair {
                        path.move(to: cur)
                        start = cur
                        firstPair = false
                    } else {
                        path.addLine(to: cur)
                    }
                    lastControl = nil
                }
            case "L", "l":
                let rel = (cmd == "l")
                while hasNumber() {
                    let x = nextFloat() + (rel ? cur.x : 0)
                    let y = nextFloat() + (rel ? cur.y : 0)
                    cur = CGPoint(x: x, y: y)
                    path.addLine(to: cur)
                    lastControl = nil
                }
            case "H", "h":
                let rel = (cmd == "h")
                while hasNumber() {
                    let x = nextFloat() + (rel ? cur.x : 0)
                    cur = CGPoint(x: x, y: cur.y)
                    path.addLine(to: cur)
                    lastControl = nil
                }
            case "V", "v":
                let rel = (cmd == "v")
                while hasNumber() {
                    let y = nextFloat() + (rel ? cur.y : 0)
                    cur = CGPoint(x: cur.x, y: y)
                    path.addLine(to: cur)
                    lastControl = nil
                }
            case "C", "c":
                let rel = (cmd == "c")
                while hasNumber() {
                    let x1 = nextFloat() + (rel ? cur.x : 0)
                    let y1 = nextFloat() + (rel ? cur.y : 0)
                    let x2 = nextFloat() + (rel ? cur.x : 0)
                    let y2 = nextFloat() + (rel ? cur.y : 0)
                    let x = nextFloat() + (rel ? cur.x : 0)
                    let y = nextFloat() + (rel ? cur.y : 0)
                    let c1 = CGPoint(x: x1, y: y1)
                    let c2 = CGPoint(x: x2, y: y2)
                    cur = CGPoint(x: x, y: y)
                    path.addCurve(to: cur, control1: c1, control2: c2)
                    lastControl = c2
                }
            case "S", "s":
                let rel = (cmd == "s")
                while hasNumber() {
                    let c1: CGPoint
                    if let lc = lastControl {
                        c1 = CGPoint(x: 2 * cur.x - lc.x, y: 2 * cur.y - lc.y)
                    } else {
                        c1 = cur
                    }
                    let x2 = nextFloat() + (rel ? cur.x : 0)
                    let y2 = nextFloat() + (rel ? cur.y : 0)
                    let x = nextFloat() + (rel ? cur.x : 0)
                    let y = nextFloat() + (rel ? cur.y : 0)
                    let c2 = CGPoint(x: x2, y: y2)
                    cur = CGPoint(x: x, y: y)
                    path.addCurve(to: cur, control1: c1, control2: c2)
                    lastControl = c2
                }
            case "Q", "q":
                let rel = (cmd == "q")
                while hasNumber() {
                    let x1 = nextFloat() + (rel ? cur.x : 0)
                    let y1 = nextFloat() + (rel ? cur.y : 0)
                    let x = nextFloat() + (rel ? cur.x : 0)
                    let y = nextFloat() + (rel ? cur.y : 0)
                    let c1 = CGPoint(x: x1, y: y1)
                    cur = CGPoint(x: x, y: y)
                    path.addQuadCurve(to: cur, control: c1)
                    lastControl = c1
                }
            case "T", "t":
                let rel = (cmd == "t")
                while hasNumber() {
                    let c1: CGPoint
                    if let lc = lastControl {
                        c1 = CGPoint(x: 2 * cur.x - lc.x, y: 2 * cur.y - lc.y)
                    } else {
                        c1 = cur
                    }
                    let x = nextFloat() + (rel ? cur.x : 0)
                    let y = nextFloat() + (rel ? cur.y : 0)
                    cur = CGPoint(x: x, y: y)
                    path.addQuadCurve(to: cur, control: c1)
                    lastControl = c1
                }
            case "A", "a":
                let rel = (cmd == "a")
                while hasNumber() {
                    let rx = abs(nextFloat())
                    let ry = abs(nextFloat())
                    let rot = nextFloat()
                    let largeArc = nextFloat() != 0
                    let sweep = nextFloat() != 0
                    let x = nextFloat() + (rel ? cur.x : 0)
                    let y = nextFloat() + (rel ? cur.y : 0)
                    let dest = CGPoint(x: x, y: y)
                    addSVGArc(to: path, from: cur, to: dest, rx: rx, ry: ry, xAxisRotationDeg: rot, largeArc: largeArc, sweep: sweep)
                    cur = dest
                    lastControl = nil
                }
            default:
                i += 1
            }
        }
        return path
    }

    private static func addSVGArc(to path: CGMutablePath, from p1: CGPoint, to p2: CGPoint, rx: CGFloat, ry: CGFloat, xAxisRotationDeg: CGFloat, largeArc: Bool, sweep: Bool) {
        if rx == 0 || ry == 0 || p1 == p2 {
            path.addLine(to: p2)
            return
        }
        let phi = xAxisRotationDeg * .pi / 180.0
        let cosPhi = cos(phi)
        let sinPhi = sin(phi)
        let dx2 = (p1.x - p2.x) / 2.0
        let dy2 = (p1.y - p2.y) / 2.0
        let x1p = cosPhi * dx2 + sinPhi * dy2
        let y1p = -sinPhi * dx2 + cosPhi * dy2

        var rX = rx
        var rY = ry
        let lambda = (x1p * x1p) / (rX * rX) + (y1p * y1p) / (rY * rY)
        if lambda > 1.0 {
            let s = sqrt(lambda)
            rX *= s
            rY *= s
        }

        let num = max(0, rX * rX * rY * rY - rX * rX * y1p * y1p - rY * rY * x1p * x1p)
        let den = rX * rX * y1p * y1p + rY * rY * x1p * x1p
        let coef = (largeArc == sweep ? -1.0 : 1.0) * sqrt(den > 0 ? num / den : 0)
        let cxp = coef * (rX * y1p / rY)
        let cyp = coef * (-rY * x1p / rX)
        let cx = cosPhi * cxp - sinPhi * cyp + (p1.x + p2.x) / 2.0
        let cy = sinPhi * cxp + cosPhi * cyp + (p1.y + p2.y) / 2.0

        func angle(_ ux: CGFloat, _ uy: CGFloat, _ vx: CGFloat, _ vy: CGFloat) -> CGFloat {
            let dot = ux * vx + uy * vy
            let len = sqrt(ux * ux + uy * uy) * sqrt(vx * vx + vy * vy)
            var ang = acos(max(-1.0, min(1.0, len > 0 ? dot / len : 0)))
            if ux * vy - uy * vx < 0 { ang = -ang }
            return ang
        }

        let theta1 = angle(1, 0, (x1p - cxp) / rX, (y1p - cyp) / rY)
        var dTheta = angle((x1p - cxp) / rX, (y1p - cyp) / rY, (-x1p - cxp) / rX, (-y1p - cyp) / rY)
        if !sweep && dTheta > 0 { dTheta -= 2 * .pi }
        if sweep && dTheta < 0 { dTheta += 2 * .pi }

        let segments = max(1, Int(ceil(abs(dTheta) / (.pi / 2.0))))
        let delta = dTheta / CGFloat(segments)
        let t = (8.0 / 3.0) * sin(delta / 4.0) * sin(delta / 4.0) / sin(delta / 2.0)

        var angleStart = theta1
        for _ in 0..<segments {
            let angleEnd = angleStart + delta
            let cos1 = cos(angleStart), sin1 = sin(angleStart)
            let cos2 = cos(angleEnd), sin2 = sin(angleEnd)
            let q1x = cos1 - sin1 * t, q1y = sin1 + cos1 * t
            let q2x = cos2 + sin2 * t, q2y = sin2 - cos2 * t

            func mapPt(_ ux: CGFloat, _ uy: CGFloat) -> CGPoint {
                let x = cosPhi * (rX * ux) - sinPhi * (rY * uy) + cx
                let y = sinPhi * (rX * ux) + cosPhi * (rY * uy) + cy
                return CGPoint(x: x, y: y)
            }
            path.addCurve(to: mapPt(cos2, sin2), control1: mapPt(q1x, q1y), control2: mapPt(q2x, q2y))
            angleStart = angleEnd
        }
    }

    private static func tokenizePathData(_ d: String) -> [String] {
        var result: [String] = []
        let chars = Array(d)
        var i = 0
        while i < chars.count {
            let c = chars[i]
            if c.isWhitespace || c == "," {
                i += 1
            } else if c.isLetter && c != "e" && c != "E" {
                result.append(String(c))
                i += 1
            } else {
                var num = ""
                if c == "-" || c == "+" {
                    num.append(c)
                    i += 1
                }
                var hasDot = false
                while i < chars.count {
                    let ch = chars[i]
                    if ch.isNumber {
                        num.append(ch)
                        i += 1
                    } else if ch == "." && !hasDot {
                        hasDot = true
                        num.append(ch)
                        i += 1
                    } else if (ch == "e" || ch == "E") && !num.isEmpty {
                        num.append(ch)
                        i += 1
                        if i < chars.count && (chars[i] == "+" || chars[i] == "-") {
                            num.append(chars[i])
                            i += 1
                        }
                    } else {
                        break
                    }
                }
                if !num.isEmpty { result.append(num) }
            }
        }
        return result
    }
}
