import UIKit
import SwiftUI
import Shared

/// Whether the status bar text should be light. Compose sets it while a dark screen
/// (gate, grant, player, up next) is showing.
final class StatusBarModel: ObservableObject {
    @Published var lightText = false
}

struct ComposeView: UIViewControllerRepresentable {
    let statusBar: StatusBarModel

    func makeUIViewController(context: Self.Context) -> UIViewController {
        MainViewControllerKt.MainViewController(onDarkStatusBarChange: { [statusBar] dark in
            // Never publish while SwiftUI is updating views.
            DispatchQueue.main.async { statusBar.lightText = dark.boolValue }
        })
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Self.Context) {}
}

struct ContentView: View {
    @StateObject private var statusBar = StatusBarModel()

    var body: some View {
        ComposeView(statusBar: statusBar)
            .ignoresSafeArea()
            // The app has no dark theme: always light (dark status bar text, even when the phone is
            // in dark mode), and dark only while a dark screen shows, so the status bar text is white.
            .preferredColorScheme(statusBar.lightText ? .dark : .light)
    }
}
