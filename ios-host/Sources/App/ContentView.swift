import SwiftUI
import UIKit
import QuartzCore

final class MetalHostUIView: UIView {
    override class var layerClass: AnyClass { CAMetalLayer.self }
}

final class FCLSurfaceHostViewController: UIViewController {
    private let surfaceView = FCLAndroidSurfaceView(frame: .zero)
    private let metalHostView = MetalHostUIView()
    private let jitOverlay = UIView()
    private let jitLabel = UILabel()
    private var jvmStarted = false

    override var prefersStatusBarHidden: Bool { true }
    override var prefersHomeIndicatorAutoHidden: Bool { true }

    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = .black

        surfaceView.translatesAutoresizingMaskIntoConstraints = false
        view.addSubview(surfaceView)

        metalHostView.translatesAutoresizingMaskIntoConstraints = false
        metalHostView.isHidden = true
        if let metalLayer = metalHostView.layer as? CAMetalLayer {
            FCLGraphicsBridge.shared().attach(metalLayer)
        }
        view.addSubview(metalHostView)

        setupJITOverlay()

        NSLayoutConstraint.activate([
            surfaceView.leadingAnchor.constraint(equalTo: view.leadingAnchor),
            surfaceView.trailingAnchor.constraint(equalTo: view.trailingAnchor),
            surfaceView.topAnchor.constraint(equalTo: view.topAnchor),
            surfaceView.bottomAnchor.constraint(equalTo: view.bottomAnchor),

            metalHostView.leadingAnchor.constraint(equalTo: view.leadingAnchor),
            metalHostView.trailingAnchor.constraint(equalTo: view.trailingAnchor),
            metalHostView.topAnchor.constraint(equalTo: view.topAnchor),
            metalHostView.bottomAnchor.constraint(equalTo: view.bottomAnchor)
        ])

        // Kick off after initial frame renders so status updates are visible immediately
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.15) { [weak self] in
            self?.tryStartAndroidRuntime()
        }
    }

    private func setupJITOverlay() {
        jitOverlay.translatesAutoresizingMaskIntoConstraints = false
        jitOverlay.backgroundColor = UIColor(white: 0.08, alpha: 0.92)
        jitOverlay.layer.cornerRadius = 14
        jitOverlay.isHidden = true

        jitLabel.translatesAutoresizingMaskIntoConstraints = false
        jitLabel.textColor = .white
        jitLabel.font = .systemFont(ofSize: 15, weight: .medium)
        jitLabel.numberOfLines = 0
        jitLabel.textAlignment = .center

        let retryBtn = UIButton(type: .system)
        retryBtn.translatesAutoresizingMaskIntoConstraints = false
        retryBtn.setTitle("检测 JIT 并启动原生 Android UI", for: .normal)
        retryBtn.setTitleColor(.white, for: .normal)
        retryBtn.backgroundColor = UIColor(red: 0.467, green: 0.592, blue: 0.812, alpha: 1.0)
        retryBtn.layer.cornerRadius = 8
        retryBtn.contentEdgeInsets = UIEdgeInsets(top: 10, left: 18, bottom: 10, right: 18)
        retryBtn.addTarget(self, action: #selector(onRetryTapped), for: .touchUpInside)

        jitOverlay.addSubview(jitLabel)
        jitOverlay.addSubview(retryBtn)
        view.addSubview(jitOverlay)

        NSLayoutConstraint.activate([
            jitOverlay.centerXAnchor.constraint(equalTo: view.centerXAnchor),
            jitOverlay.centerYAnchor.constraint(equalTo: view.centerYAnchor),
            jitOverlay.widthAnchor.constraint(lessThanOrEqualToConstant: 420),

            jitLabel.leadingAnchor.constraint(equalTo: jitOverlay.leadingAnchor, constant: 20),
            jitLabel.trailingAnchor.constraint(equalTo: jitOverlay.trailingAnchor, constant: -20),
            jitLabel.topAnchor.constraint(equalTo: jitOverlay.topAnchor, constant: 20),

            retryBtn.topAnchor.constraint(equalTo: jitLabel.bottomAnchor, constant: 16),
            retryBtn.centerXAnchor.constraint(equalTo: jitOverlay.centerXAnchor),
            retryBtn.bottomAnchor.constraint(equalTo: jitOverlay.bottomAnchor, constant: -20)
        ])
    }

    @objc private func onRetryTapped() {
        tryStartAndroidRuntime()
    }

    private func tryStartAndroidRuntime() {
        if jvmStarted { return }

        let jit = fcl_ios_is_jit_enabled()
        let availMB = Int(fcl_ios_available_memory_bytes() / (1024 * 1024))
        if !jit {
            surfaceView.setBootStatusText("等待 StikDebug JIT (可用内存: \(availMB) MB)")
            jitLabel.text = "需要通过 StikDebug 附加 JIT 才能在同进程 OpenJDK 17 中运行原生 Android UI 运行时。\n当前可用内存：\(availMB) MB"
            jitOverlay.isHidden = false
            return
        }

        jvmStarted = true
        jitOverlay.isHidden = true

        let javaHome = Bundle.main.bundlePath + "/java_runtimes/java-17-openjdk"
        let fclJar = Bundle.main.bundlePath + "/fclcore-all.jar"
        let execPath = FCLAndroidSurfaceView.nativeBinaryPath()
        let maxMem = max(512, min(2048, availMB / 3))
        let args = [
            "-Xms128m",
            "-Xmx\(maxMem)m",
            "-Dfcl.ios.exec=\(execPath)",
            "-cp", fclJar,
            "com.fclios.FCLBootstrap"
        ]

        surfaceView.setBootStatusText("准备拉起 OpenJDK 17 (-Xmx\(maxMem)m, JIT=ON)...")
        // Delay 0.1s so UIKit renders the status text before dlopen/JLI_Launch begins
        DispatchQueue.global(qos: .userInitiated).asyncAfter(deadline: .now() + 0.1) { [weak self] in
            do {
                try FCLInProcessJVM.launch(withJavaHome: javaHome, arguments: args)
            } catch {
                DispatchQueue.main.async {
                    self?.jvmStarted = false
                    self?.surfaceView.setBootStatusText("JVM 启动失败：\(error.localizedDescription)")
                    self?.jitLabel.text = "同进程 OpenJDK 17 启动失败：\n\(error.localizedDescription)"
                    self?.jitOverlay.isHidden = false
                }
            }
        }
    }
}

struct FCLSurfaceHostRepresentable: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> FCLSurfaceHostViewController {
        return FCLSurfaceHostViewController()
    }

    func updateUIViewController(_ uiViewController: FCLSurfaceHostViewController, context: Context) {}
}

struct ContentView: View {
    var body: some View {
        FCLSurfaceHostRepresentable()
            .ignoresSafeArea()
    }
}
