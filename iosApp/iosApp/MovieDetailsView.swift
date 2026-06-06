import SwiftUI
import SharedLogic

struct MovieDetailsView: View {
    @EnvironmentObject private var container: AppContainer
    @StateObject private var viewModel: MovieDetailsViewModelObservable
    private let movieId: Int

    init(movieId: Int, container: AppContainer) {
        self.movieId = movieId
        _viewModel = StateObject(wrappedValue: MovieDetailsViewModelObservable(container: container.shared))
    }

    @Environment(\.dismiss) private var dismiss

    var body: some View {
        ZStack {
            PopCornColors.background.ignoresSafeArea()

            switch viewModel.state {
            case .loading:
                ProgressView().tint(PopCornColors.accent)
            case .failure(let message):
                ErrorBox(message: message) {
                    viewModel.load(movieId: movieId)
                }
            case .success(let details):
                DetailsContent(details: details)
            }
        }
        .overlay(alignment: .topLeading) {
            Button(action: { dismiss() }) {
                Image(systemName: "chevron.left")
                    .font(.system(size: 18, weight: .bold))
                    .foregroundColor(.white)
                    .frame(width: 40, height: 40)
                    .background(Color.black.opacity(0.5))
                    .clipShape(Circle())
            }
            .padding(.leading, 16)
            .padding(.top, 8)
        }
        .navigationBarBackButtonHidden(true)
        .toolbar(.hidden, for: .navigationBar)
        .onAppear { viewModel.load(movieId: movieId) }
    }
}

private struct DetailsContent: View {
    let details: MovieDetails

    var body: some View {
        GeometryReader { geo in
            ScrollView {
                VStack(spacing: 0) {
                    backdropImage
                        .frame(width: geo.size.width, height: 360)
                        .clipped()

                    cardContent
                        .frame(width: geo.size.width - 32, alignment: .leading)
                        .padding(.horizontal, 16)
                        .padding(.vertical, 16)
                }
            }
            .frame(width: geo.size.width)
            .background(PopCornColors.background)
            .ignoresSafeArea(edges: .top)
        }
    }

    private var cardContent: some View {
        VStack(alignment: .leading, spacing: 16) {
            Text(details.title)
                .font(.system(size: 26, weight: .bold))
                .foregroundColor(.white)
                .lineLimit(nil)
                .multilineTextAlignment(.leading)
                .fixedSize(horizontal: false, vertical: true)

            if !details.tagline.isEmpty {
                Text(details.tagline)
                    .font(.system(size: 14, weight: .light))
                    .foregroundColor(.white.opacity(0.8))
                    .lineLimit(nil)
                    .fixedSize(horizontal: false, vertical: true)
            }

            if let genres = details.genres as? [Genre], !genres.isEmpty {
                GenreChips(genres: genres)
            }

            Text(details.overview.isEmpty ? "Sem descrição disponível." : details.overview)
                .font(.system(size: 15))
                .foregroundColor(.white)
                .lineLimit(nil)
                .fixedSize(horizontal: false, vertical: true)

            StarsRow(rating: details.voteAverage)

            DetailRow(label: "Nota média", value: String(format: "%.1f", details.voteAverage))
            DetailRow(label: "Data de lançamento", value: details.releaseDate.isEmpty ? "—" : details.releaseDate)
            DetailRow(
                label: "Duração",
                value: details.runtimeMinutes.map { "\($0.intValue) min" } ?? "—"
            )
            DetailRow(label: "Idioma original", value: details.originalLanguage.uppercased())
            DetailRow(label: "Popularidade", value: String(format: "%.1f", details.popularity))
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(20)
        .background(
            RoundedRectangle(cornerRadius: 16)
                .fill(PopCornColors.surface)
        )
    }

    @ViewBuilder private var backdropImage: some View {
        let urlString = details.backdropUrl ?? details.posterUrl
        if let urlString, let url = URL(string: urlString) {
            AsyncImage(url: url) { phase in
                switch phase {
                case .empty:
                    PopCornColors.surface
                case .success(let image):
                    image.resizable().scaledToFill()
                case .failure:
                    PopCornColors.surface
                @unknown default:
                    PopCornColors.surface
                }
            }
        } else {
            PopCornColors.surface
        }
    }
}

private struct GenreChips: View {
    let genres: [Genre]

    var body: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(spacing: 8) {
                ForEach(genres, id: \.id) { genre in
                    Text(genre.name)
                        .font(.system(size: 12, weight: .medium))
                        .foregroundColor(.white)
                        .padding(.horizontal, 12)
                        .padding(.vertical, 6)
                        .background(PopCornColors.accent)
                        .clipShape(Capsule())
                }
            }
        }
    }
}

private struct StarsRow: View {
    let rating: Double

    private var filledCount: Int {
        let value = Int((rating / 2.0).rounded())
        return max(0, min(5, value))
    }

    var body: some View {
        HStack(spacing: 2) {
            ForEach(0..<5, id: \.self) { i in
                Image(systemName: i < filledCount ? "star.fill" : "star")
                    .foregroundColor(PopCornColors.accent)
            }
        }
    }
}

private struct DetailRow: View {
    let label: String
    let value: String

    var body: some View {
        HStack {
            Text(label)
                .font(.system(size: 14))
                .foregroundColor(.white.opacity(0.7))
            Spacer()
            Text(value)
                .font(.system(size: 14, weight: .semibold))
                .foregroundColor(.white)
        }
    }
}

private struct ErrorBox: View {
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
        MovieDetailsView(movieId: 0, container: AppContainer())
            .environmentObject(AppContainer())
    }
}
