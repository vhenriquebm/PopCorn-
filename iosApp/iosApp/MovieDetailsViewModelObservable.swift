import Foundation
import SharedLogic

@MainActor
final class MovieDetailsViewModelObservable: ObservableObject {

    @Published private(set) var state: DetailsUiState = .loading

    private let shared: MovieDetailsViewModel
    private var subscription: Cancellable?

    init(container: DependencyContainer) {
        self.shared = container.makeMovieDetailsViewModel()
        observe()
    }

    deinit {
        subscription?.cancel()
    }

    func load(movieId: Int) {
        shared.load(movieId: Int32(movieId))
    }

    private func observe() {
        let wrapper = FlowWrapper<UiState>(flow: shared.state)
        subscription = wrapper.subscribe { [weak self] value in
            guard let self else { return }
            Task { @MainActor in
                self.state = DetailsUiState.from(value)
            }
        }
    }
}

enum DetailsUiState {
    case loading
    case success(MovieDetails)
    case failure(String)

    static func from(_ raw: UiState) -> DetailsUiState {
        if raw is UiStateLoading {
            return .loading
        }
        if let success = raw as? UiStateSuccess<AnyObject>, let data = success.data as? MovieDetails {
            return .success(data)
        }
        if let error = raw as? UiStateError {
            return .failure(error.message)
        }
        return .loading
    }
}
