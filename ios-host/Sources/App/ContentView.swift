import SwiftUI
import QuartzCore

struct MetalSurfaceView: UIViewRepresentable {
    func makeUIView(context: Context) -> MetalHostUIView {
        let view = MetalHostUIView()
        if let metalLayer = view.layer as? CAMetalLayer {
            FCLGraphicsBridge.shared().attach(metalLayer)
        }
        return view
    }

    func updateUIView(_ uiView: MetalHostUIView, context: Context) {}
}

final class MetalHostUIView: UIView {
    override class var layerClass: AnyClass { CAMetalLayer.self }
}

struct ContentView: View {
    @State private var jitEnabled = fcl_ios_is_jit_enabled()
    @State private var availMemMB = Int(fcl_ios_available_memory_bytes() / (1024 * 1024))
    @State private var selectedBackend: FCLRendererBackend = .ANGLE
    @State private var statusMessage = "就绪：请先通过 StikDebug 附加 JIT 后启动。"
    @State private var isLaunching = false

    var body: some View {
        ZStack {
            MetalSurfaceView()
                .ignoresSafeArea()
                .opacity(isLaunching ? 1.0 : 0.05)

            if !isLaunching {
                NavigationView {
                    Form {
                        Section(header: Text("运行环境自检")) {
                            HStack {
                                Text("StikDebug JIT 状态")
                                Spacer()
                                Text(jitEnabled ? "已开启 (CS_DEBUGGED)" : "未开启")
                                    .foregroundColor(jitEnabled ? .green : .orange)
                            }
                            HStack {
                                Text("当前可用内存上限")
                                Spacer()
                                Text("\(availMemMB) MB")
                            }
                            Button("刷新状态") {
                                jitEnabled = fcl_ios_is_jit_enabled()
                                availMemMB = Int(fcl_ios_available_memory_bytes() / (1024 * 1024))
                            }
                        }

                        Section(header: Text("图形后端")) {
                            Picker("渲染管线", selection: $selectedBackend) {
                                Text("OpenGL ES (ANGLE → Metal)").tag(FCLRendererBackend.ANGLE)
                                Text("Vulkan (MoltenVK → Metal)").tag(FCLRendererBackend.moltenVK)
                            }
                            .pickerStyle(.segmented)
                        }

                        Section(header: Text("启动控制")) {
                            Button("启动 Minecraft (同进程 OpenJDK)") {
                                launchGame()
                            }
                            .disabled(!jitEnabled)

                            Text(statusMessage)
                                .font(.footnote)
                                .foregroundColor(.secondary)
                        }
                    }
                    .navigationTitle("FCL iOS (AOT)")
                }
            }
        }
    }

    private func launchGame() {
        do {
            try FCLGraphicsBridge.shared().prepareRenderer(selectedBackend)
        } catch {
            statusMessage = "图形后端初始化失败：\(error.localizedDescription)"
            return
        }

        let javaHome = Bundle.main.bundlePath + "/java_runtimes/java-17-openjdk"
        let args = [
            "-Xms256m",
            "-Xmx\(max(512, min(2048, availMemMB / 2)))m",
            "-version"
        ]

        do {
            try FCLInProcessJVM.launch(withJavaHome: javaHome, arguments: args)
            isLaunching = true
            statusMessage = "JVM 已在同进程拉起。"
        } catch {
            statusMessage = "JVM 启动失败：\(error.localizedDescription)"
        }
    }
}
