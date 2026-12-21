import SwiftUI
import QuartzCore

final class MetalHostUIView: UIView {
    override class var layerClass: AnyClass { CAMetalLayer.self }
}

struct FCLMainActivityHostView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> FCLMainActivityController {
        return FCLMainActivityController()
    }

    func updateUIViewController(_ uiViewController: FCLMainActivityController, context: Context) {}
}

struct ContentView: View {
    var body: some View {
        FCLMainActivityHostView()
            .ignoresSafeArea()
    }
}
