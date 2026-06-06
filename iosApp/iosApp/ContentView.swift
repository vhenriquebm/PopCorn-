import SwiftUI
import SharedLogic

struct ContentView: View {
    @EnvironmentObject private var container: AppContainer

    var body: some View {
        NavigationStack {
            HomeView(container: container)
                .navigationDestination(for: Int.self) { movieId in
                    MovieDetailsView(movieId: movieId, container: container)
                }
        }
        .tint(PopCornColors.accent)
    }
}

#Preview {
    ContentView()
        .environmentObject(AppContainer())
}
