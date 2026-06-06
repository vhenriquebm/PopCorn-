import SwiftUI
import SharedLogic

struct ContentView: View {
    @EnvironmentObject private var container: AppContainer

    var body: some View {
        TabView {
            NavigationStack {
                HomeView(container: container)
                    .navigationDestination(for: Int.self) { movieId in
                        MovieDetailsView(movieId: movieId, container: container)
                    }
            }
            .tabItem {
                Label("Início", systemImage: "house")
            }

            NavigationStack {
                TabPlaceholderView(
                    title: "Pesquisar",
                    message: "Encontre filmes para assistir.",
                    systemImage: "magnifyingglass"
                )
            }
            .tabItem {
                Label("Pesquisar", systemImage: "magnifyingglass")
            }

            NavigationStack {
                TabPlaceholderView(
                    title: "Favoritos",
                    message: "Seus filmes favoritos aparecerão aqui.",
                    systemImage: "heart"
                )
            }
            .tabItem {
                Label("Favoritos", systemImage: "heart")
            }
        }
        .tint(PopCornColors.accent)
    }
}

private struct TabPlaceholderView: View {
    let title: String
    let message: String
    let systemImage: String

    var body: some View {
        ZStack {
            PopCornColors.background.ignoresSafeArea()

            VStack(spacing: 14) {
                Image(systemName: systemImage)
                    .font(.system(size: 34, weight: .light))
                    .foregroundColor(PopCornColors.accent)

                Text(title)
                    .font(.system(size: 24, weight: .bold))
                    .foregroundColor(.white)

                Text(message)
                    .font(.system(size: 14))
                    .foregroundColor(.white.opacity(0.55))
            }
            .multilineTextAlignment(.center)
            .padding(24)
        }
        .navigationTitle(title)
        .navigationBarTitleDisplayMode(.inline)
    }
}

#Preview {
    ContentView()
        .environmentObject(AppContainer())
}
