import SwiftUI
import UIKit
import ComposeApp

struct ComposeView: UIViewControllerRepresentable {
    @Binding var isDarkTheme: Bool

    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController { mode in
            let darkBool = (mode == "dark")
            DispatchQueue.main.async {
                if self.isDarkTheme != darkBool {
                    self.isDarkTheme = darkBool
                }
            }
        }
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}

struct ContentView: View {
    @State private var isDarkTheme = false

    var body: some View {
        ComposeView(isDarkTheme: $isDarkTheme)
            .ignoresSafeArea(.all)
            .preferredColorScheme(isDarkTheme ? .dark : .light)
    }
}
