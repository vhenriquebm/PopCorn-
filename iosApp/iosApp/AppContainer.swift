import Foundation
import SharedLogic

/// Carrega API key do Info.plist (alimentada via Config.xcconfig).
enum AppSecrets {
    static var tmdbApiKey: String {
        let value = Bundle.main.object(forInfoDictionaryKey: "TMDB_API_KEY") as? String ?? ""
        return value
    }
}

/// Wrapper Swift do container de DI do shared.
final class AppContainer: ObservableObject {
    let shared: DependencyContainer

    init() {
        self.shared = DependencyContainer(apiKey: AppSecrets.tmdbApiKey)
    }
}
