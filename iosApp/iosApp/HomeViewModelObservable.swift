import Foundation
import SharedLogic

/// Wrapper SwiftUI em volta do HomeViewModel do shared.
/// Observa o StateFlow via FlowWrapper e republica em @Published.
@MainActor
final class HomeViewModelObservable: ObservableObject {

    @Published private(set) var state: HomeUiState = .loading

    private let shared: HomeViewModel
    private var subscription: Cancellable?

    init(container: DependencyContainer) {
        self.shared = container.makeHomeViewModel()
        observe()
    }

    deinit {
        subscription?.cancel()
    }

    func retry() {
        shared.load()
    }

    private func observe() {
        let wrapper = FlowWrapper<UiState>(flow: shared.state)
        subscription = wrapper.subscribe { [weak self] value in
            guard let self else { return }
            Task { @MainActor in
                self.state = HomeUiState.from(value)
            }
        }
    }
}

enum HomeUiState {
    case loading
    case success(HomeMovies)
    case failure(String)

    static func from(_ raw: UiState) -> HomeUiState {
        if raw is UiStateLoading {
            return .loading
        }
        if let success = raw as? UiStateSuccess<AnyObject>, let data = success.data as? HomeMovies {
            return .success(data)
        }
        if let error = raw as? UiStateError {
            return .failure(error.message)
        }
        return .loading
    }
}
