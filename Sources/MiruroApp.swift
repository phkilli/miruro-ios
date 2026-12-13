import SwiftUI
import UIKit
import WebKit

@main
struct MiruroApp: App {
    var body: some Scene {
        WindowGroup {
            ContentView()
                .preferredColorScheme(.dark)
        }
    }
}

final class WebViewStore: NSObject, ObservableObject, WKNavigationDelegate, WKUIDelegate {
    let webView: WKWebView
    @Published var canGoBack = false
    @Published var canGoForward = false
    @Published var isLoading = false

    private let startURL = URL(string: "https://www.miruro.cx")!
    private let allowedDomains = [
        "miruro.cx",
        "miruro.com",
        "miruro.moe",
        "miruro.tv",
        "miruro.to",
        "miruro.online",
        "cloudflare.com",
        "anilist.co",
        "myanimelist.net",
        "accounts.google.com",
        "discord.com"
    ]

    override init() {
        let config = WKWebViewConfiguration()
        config.allowsInlineMediaPlayback = true
        config.allowsPictureInPictureMediaPlayback = true
        config.mediaTypesRequiringUserActionForPlayback = []
        config.preferences.javaScriptCanOpenWindowsAutomatically = false

        let wv = WKWebView(frame: .zero, configuration: config)
        let bg = UIColor(red: 0.043, green: 0.043, blue: 0.059, alpha: 1.0)
        wv.isOpaque = false
        wv.backgroundColor = bg
        wv.scrollView.backgroundColor = bg
        wv.allowsBackForwardNavigationGestures = true
        self.webView = wv

        super.init()

        self.webView.navigationDelegate = self
        self.webView.uiDelegate = self
        loadHome()
    }

    func loadHome() {
        webView.load(URLRequest(url: startURL))
    }

    private func isAllowed(_ url: URL) -> Bool {
        guard let scheme = url.scheme?.lowercased() else { return false }
        if scheme == "about" { return true }
        guard (scheme == "http" || scheme == "https"),
              let host = url.host?.lowercased() else {
            return false
        }
        return allowedDomains.contains { domain in
            host == domain || host.hasSuffix("." + domain)
        }
    }

    private func syncState() {
        DispatchQueue.main.async {
            self.canGoBack = self.webView.canGoBack
            self.canGoForward = self.webView.canGoForward
            self.isLoading = self.webView.isLoading
        }
    }

    // Block main-page ad redirects while letting video players and Cloudflare iframes run
    func webView(
        _ webView: WKWebView,
        decidePolicyFor navigationAction: WKNavigationAction,
        decisionHandler: @escaping (WKNavigationActionPolicy) -> Void
    ) {
        guard let url = navigationAction.request.url else {
            decisionHandler(.allow)
            return
        }

        // Kill ad new-tab links; keep allowed links inside the same view
        if navigationAction.targetFrame == nil {
            if isAllowed(url) {
                webView.load(navigationAction.request)
            }
            decisionHandler(.cancel)
            return
        }

        // Main frame navigation
        if navigationAction.targetFrame?.isMainFrame == true {
            decisionHandler(isAllowed(url) ? .allow : .cancel)
            return
        }

        // Subframes (video embeds & Cloudflare Turnstile)
        decisionHandler(.allow)
    }

    // Kill JavaScript pop-ups (window.open)
    func webView(
        _ webView: WKWebView,
        createWebViewWith configuration: WKWebViewConfiguration,
        for navigationAction: WKNavigationAction,
        windowFeatures: WKWindowFeatures
    ) -> WKWebView? {
        if let url = navigationAction.request.url, isAllowed(url) {
            webView.load(navigationAction.request)
        }
        return nil
    }

    func webView(_ webView: WKWebView, didStartProvisionalNavigation navigation: WKNavigation!) {
        syncState()
    }

    func webView(_ webView: WKWebView, didCommit navigation: WKNavigation!) {
        syncState()
    }

    func webView(_ webView: WKWebView, didFinish navigation: WKNavigation!) {
        syncState()
    }

    func webView(_ webView: WKWebView, didFail navigation: WKNavigation!, withError error: Error) {
        syncState()
    }

    func webView(_ webView: WKWebView, didFailProvisionalNavigation navigation: WKNavigation!, withError error: Error) {
        syncState()
    }
}

struct WebViewRepresentable: UIViewRepresentable {
    let webView: WKWebView

    func makeUIView(context: Context) -> WKWebView {
        webView
    }

    func updateUIView(_ uiView: WKWebView, context: Context) {}
}

struct ContentView: View {
    @StateObject private var store = WebViewStore()
    private let bgColor = Color(red: 0.043, green: 0.043, blue: 0.059)

    var body: some View {
        VStack(spacing: 0) {
            WebViewRepresentable(webView: store.webView)

            HStack(spacing: 28) {
                Button {
                    store.webView.goBack()
                } label: {
                    Image(systemName: "chevron.left")
                }
                .disabled(!store.canGoBack)
                .opacity(store.canGoBack ? 1.0 : 0.35)

                Button {
                    store.webView.goForward()
                } label: {
                    Image(systemName: "chevron.right")
                }
                .disabled(!store.canGoForward)
                .opacity(store.canGoForward ? 1.0 : 0.35)

                Spacer()

                Button {
                    store.loadHome()
                } label: {
                    Image(systemName: "house")
                }

                Button {
                    if store.isLoading {
                        store.webView.stopLoading()
                    } else {
                        store.webView.reload()
                    }
                } label: {
                    Image(systemName: store.isLoading ? "xmark" : "arrow.clockwise")
                }
            }
            .font(.system(size: 18, weight: .medium))
            .foregroundColor(.white)
            .padding(.horizontal, 24)
            .padding(.vertical, 10)
            .background(bgColor)
        }
        .background(bgColor.ignoresSafeArea())
    }
}
