package br.com.semesperanca.frontendleads.presentation.sensors

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Sinaliza que os vínculos de sensores mudaram para que as telas de listagem
 * recarreguem sem precisar recriar o ViewModel.
 */
class SensorRefreshNotifier {
    private val _revision = MutableStateFlow(0L)
    val revision: StateFlow<Long> = _revision.asStateFlow()

    fun notifyChanged() {
        _revision.update { it + 1 }
    }
}
