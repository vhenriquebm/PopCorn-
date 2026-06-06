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

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 24) {
                Text("PopCorn")
                    .font(.system(size: 32, weight: .bold))
                    .foregroundColor(PopCornColors.accent)
                    .padding(.horizontal, 16)
                    .padding(.top, 16)

                MovieCarousel(title: "Popular Movies", movies: movies.popular as? [Movie] ?? [])
                MovieCarousel(title: "Top Rated Movies", movies: movies.topRated as? [Movie] ?? [])
                MovieCarousel(title: "Upcoming Movies", movies: movies.upcoming as? [Movie] ?? [])
                MovieCarousel(title: "Now Playing Movies", movies: movies.nowPlaying as? [Movie] ?? [])
            }
            .padding(.bottom, 32)
        }
    }
}

private struct MovieCarousel: View {
    let title: String
    let movies: [Movie]

    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text(title)
                .font(.system(size: 20, weight: .semibold))
                .foregroundColor(PopCornColors.onBackground)
                .padding(.horizontal, 16)

            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: 12) {
                    ForEach(movies, id: \.id) { movie in
                        NavigationLink(value: Int(movie.id)) {
                            MovieCard(movie: movie)
                        }
                        .buttonStyle(.plain)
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
        VStack(alignment: .leading, spacing: 8) {
            posterImage
                .frame(width: 140, height: 180)
                .clipShape(RoundedCornerShape8())

            Text(movie.title)
                .font(.system(size: 14, weight: .medium))
                .foregroundColor(.white)
                .lineLimit(2)
                .frame(maxWidth: 140, alignment: .leading)
        }
        .padding(8)
        .background(PopCornColors.surface)
        .clipShape(RoundedCornerShape12())
        .frame(width: 156)
    }

    @ViewBuilder private var posterImage: some View {
        if let urlString = movie.posterUrl, let url = URL(string: urlString) {
            AsyncImage(url: url) { phase in
                switch phase {
                case .empty:
                    PopCornColors.onBackground
                case .success(let image):
                    image.resizable().scaledToFill()
                case .failure:
                    PopCornColors.onBackground
                @unknown default:
                    PopCornColors.onBackground
                }
            }
        } else {
            PopCornColors.onBackground
        }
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

// Helpers para clipShape com cantos arredondados
private struct RoundedCornerShape8: Shape {
    func path(in rect: CGRect) -> Path {
        Path(roundedRect: rect, cornerRadius: 8)
    }
}
private struct RoundedCornerShape12: Shape {
    func path(in rect: CGRect) -> Path {
        Path(roundedRect: rect, cornerRadius: 12)
    }
}

#Preview {
    NavigationStack {
        HomeView(container: AppContainer())
            .environmentObject(AppContainer())
    }
}
