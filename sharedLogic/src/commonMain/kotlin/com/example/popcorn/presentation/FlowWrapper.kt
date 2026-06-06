package com.example.popcorn.presentation

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/**
 * Bridge para Swift observar um Flow sem precisar de Combine/AsyncSequence interop.
 * Em commonMain mas projetado para uso a partir do iOS.
 */
class FlowWrapper<T : Any>(private val flow: Flow<T>) {

    fun subscribe(onEach: (T) -> Unit): Cancellable {
        val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
        scope.launch {
            flow.collect { value -> onEach(value) }
        }
        return Cancellable { scope.cancel() }
    }
}

class Cancellable(private val onCancel: () -> Unit) {
    fun cancel() = onCancel()
}
