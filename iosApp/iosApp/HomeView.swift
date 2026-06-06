import SwiftUI
import SharedLogic

struct HomeView: View {
    @EnvironmentObject private var container: AppContainer
    @StateObject private var viewModel: HomeViewModelObservable

    init(container: AppContainer) {
        _viewModel = StateObject(wrappedValue: HomeViewModelObservable(container: container.shared))
    }

    var body: some View {
        ZStack {
            PopCornColors.background.ignoresSafeArea()

            switch viewModel.state {
            case .loading:
                ProgressView()
                    .tint(PopCornColors.accent)
            case .failure(let message):
                ErrorView(message: message) {
                    viewModel.retry()
                }
            case .success(let movies):
                MovieSections(movies: movies)
            }
        }
        .navigationBarTitleDisplayMode(.inline)
        .toolbar(.hidden, for: .navigationBar)
    }
}

private struct MovieSections: View {
    let movies: HomeMovies

    private var popular: [Movie] {
        movies.popular
    }

    var body: some View {
        ScrollView {
            LazyVStack(alignment: .leading, spacing: 36) {
                HomeHeader()

                if !popular.isEmpty {
                    HeroCarousel(movies: Array(popular.prefix(5)))
                }

                MovieCarousel(
                    title: "Em alta",
                    movies: popular
                )
                MovieCarousel(
                    title: "Aclamados pela crítica",
                    movies: movies.topRated
                )
                MovieCarousel(
                    title: "Em breve",
                    movies: movies.upcoming
                )
                MovieCarousel(
                    title: "Agora nos cinemas",
                    movies: movies.nowPlaying
                )
            }
            .padding(.bottom, 48)
        }
        .scrollIndicators(.hidden)
    }
}

private struct HomeHeader: View {
    var body: some View {
        HStack {
            HStack(spacing: 8) {
                Text("POPCORN")
                    .font(.system(size: 24, weight: .black, design: .rounded))
                    .tracking(1.4)

                Image(systemName: "movieclapper")
                    .font(.system(size: 22, weight: .bold))
            }
            .foregroundColor(PopCornColors.accent)

            Spacer()

            Image(systemName: "person.fill")
                .font(.system(size: 18, weight: .medium))
                .foregroundColor(.white.opacity(0.85))
                .frame(width: 38, height: 38)
                .background(PopCornColors.surface, in: Circle())
                .overlay {
                    Circle()
                        .stroke(.white.opacity(0.15), lineWidth: 1)
                }
        }
        .padding(.horizontal, 16)
        .padding(.top, 12)
    }
}

private struct HeroCarousel: View {
    let movies: [Movie]

    var body: some View {
        VStack(alignment: .leading, spacing: 14) {
            Text("Destaques")
                .font(.system(size: 22, weight: .bold))
                .foregroundColor(.white)
                .padding(.horizontal, 16)

            ScrollView(.horizontal, showsIndicators: false) {
                LazyHStack(spacing: 16) {
                    ForEach(movies, id: \.id) { movie in
                        NavigationLink(value: Int(movie.id)) {
                            HeroCard(movie: movie)
                        }
                        .buttonStyle(CardInteractionStyle())
                        .containerRelativeFrame(.horizontal, count: 1, spacing: 16)
                    }
                }
                .scrollTargetLayout()
            }
            .contentMargins(.horizontal, 16, for: .scrollContent)
            .scrollTargetBehavior(.viewAligned)
        }
    }
}

private struct HeroCard: View {
    let movie: Movie

    var body: some View {
        MovieArtwork(movie: movie, style: .backdrop)
            .aspectRatio(16 / 9, contentMode: .fit)
            .overlay {
                LinearGradient(
                    colors: [.clear, .black.opacity(0.18), .black.opacity(0.92)],
                    startPoint: .top,
                    endPoint: .bottom
                )
            }
            .overlay(alignment: .bottomLeading) {
                VStack(alignment: .leading, spacing: 7) {
                    Text("FILME EM DESTAQUE")
                        .font(.system(size: 11, weight: .bold))
                        .tracking(1.2)
                        .foregroundColor(PopCornColors.accent)

                    Text(movie.title)
                        .font(.system(size: 27, weight: .bold))
                        .foregroundColor(.white)
                        .lineLimit(2)

                    Text("Popular  •  Assista agora")
                        .font(.system(size: 13, weight: .medium))
                        .foregroundColor(.white.opacity(0.78))
                }
                .padding(20)
            }
            .clipShape(RoundedRectangle(cornerRadius: 12, style: .continuous))
            .shadow(color: .black.opacity(0.4), radius: 14, y: 8)
    }
}

private struct MovieCarousel: View {
    let title: String
    let movies: [Movie]

    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack(alignment: .firstTextBaseline) {
                Text(title)
                    .font(.system(size: 18, weight: .semibold))
                    .foregroundColor(.white)

                Spacer()

                Text("Ver todos")
                    .font(.system(size: 12, weight: .medium))
                    .foregroundColor(.white.opacity(0.48))
            }
            .padding(.horizontal, 16)

            ScrollView(.horizontal, showsIndicators: false) {
                LazyHStack(spacing: 10) {
                    ForEach(movies, id: \.id) { movie in
                        NavigationLink(value: Int(movie.id)) {
                            MovieCard(movie: movie)
                        }
                        .buttonStyle(CardInteractionStyle())
                    }
                }
                .padding(.horizontal, 16)
            }
        }
    }
}

private struct MovieCard: View {
    let movie: Movie

    var body: some View {
        MovieArtwork(movie: movie, style: .poster)
            .frame(width: 116, height: 174)
            .clipShape(RoundedRectangle(cornerRadius: 7, style: .continuous))
            .overlay {
                RoundedRectangle(cornerRadius: 7, style: .continuous)
                    .stroke(.white.opacity(0.1), lineWidth: 0.5)
            }
            .shadow(color: .black.opacity(0.35), radius: 7, y: 4)
            .accessibilityLabel(movie.title)
    }
}

private struct MovieArtwork: View {
    enum Style {
        case backdrop
        case poster
    }

    let movie: Movie
    let style: Style

    var body: some View {
        AsyncImage(url: artworkURL) { phase in
            switch phase {
            case .empty:
                placeholder
                    .overlay {
                        ProgressView()
                            .tint(.white.opacity(0.7))
                    }
            case .success(let image):
                image
                    .resizable()
                    .scaledToFill()
            case .failure:
                placeholder
            @unknown default:
                placeholder
            }
        }
        .clipped()
    }

    private var artworkURL: URL? {
        let urlString: String?
        switch style {
        case .backdrop:
            urlString = movie.backdropUrl ?? movie.posterUrl
        case .poster:
            urlString = movie.posterUrl ?? movie.backdropUrl
        }

        guard let urlString else {
            return nil
        }
        return URL(string: urlString)
    }

    private var placeholder: some View {
        ZStack {
            PopCornColors.surface
            Image(systemName: "film")
                .font(.system(size: 28, weight: .light))
                .foregroundColor(.white.opacity(0.32))
        }
    }
}

private struct CardInteractionStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .scaleEffect(configuration.isPressed ? 0.97 : 1)
            .opacity(configuration.isPressed ? 0.9 : 1)
            .animation(.easeOut(duration: 0.16), value: configuration.isPressed)
    }
}

private struct ErrorView: View {
    let message: String
    let onRetry: () -> Void

    var body: some View {
        VStack(spacing: 16) {
            Text(message)
                .foregroundColor(PopCornColors.onBackground)
                .multilineTextAlignment(.center)
            Button(action: onRetry) {
                Text("Tentar novamente")
                    .padding(.horizontal, 20)
                    .padding(.vertical, 10)
                    .background(PopCornColors.accent)
                    .foregroundColor(.white)
                    .clipShape(Capsule())
            }
        }
        .padding(24)
    }
}

#Preview {
    NavigationStack {
        HomeView(container: AppContainer())
            .environmentObject(AppContainer())
    }
}
