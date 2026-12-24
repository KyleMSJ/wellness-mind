package ifsp.project.welnessmind.presentation.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ifsp.project.welnessmind.ERROR_TAG
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

open class WelnessAppViewModel : ViewModel() {
    // Navegação fica fora do try da autenticação: se a tela falhar, a mensagem não acusa o login
    protected fun navigateSafely(onError: () -> Unit, navigate: () -> Unit) {
        try {
            navigate()
        } catch (e: Exception) {
            Log.e(ERROR_TAG, "Falha ao navegar", e)
            onError()
        }
    }

    fun launchCatching(block: suspend CoroutineScope.() -> Unit) =
        viewModelScope.launch(
            CoroutineExceptionHandler { _, throwable ->
                Log.d(ERROR_TAG, throwable.message.orEmpty())
            },
            block = block
        )
}