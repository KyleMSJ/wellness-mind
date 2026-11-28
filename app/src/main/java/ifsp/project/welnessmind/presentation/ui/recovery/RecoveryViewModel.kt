package ifsp.project.welnessmind.presentation.ui.recovery

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import ifsp.project.welnessmind.RECOVERY_SCREEN
import ifsp.project.welnessmind.SIGN_IN_SCREEN
import ifsp.project.welnessmind.domain.repository.AccountService
import ifsp.project.welnessmind.presentation.ui.WelnessAppViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class RecoveryViewModel @Inject constructor(
    private val accountService: AccountService
) : WelnessAppViewModel() {

    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    fun updateEmail(newEmail: String) {
        _email.value = newEmail
    }

    fun onRecoveryClick(openAndPopUp: (String, String) -> Unit) {
        if (email.value.isEmpty()) {
            _errorMessage.value = "Por favor, insira seu e-mail"
            return
        }
        launchCatching {
            try {
                accountService.sendRecoveryEmail(email.value)
                /* TODO retorno visual na UI do tipo: "E-mail de recuperação enviado com sucesso" */
                openAndPopUp(SIGN_IN_SCREEN, RECOVERY_SCREEN)

            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Erro ao enviar e-mail de recuperação"
            }
        }
    }
    fun onBackToLoginClick(openAndPopUp: (String, String) -> Unit) {
        openAndPopUp(SIGN_IN_SCREEN, RECOVERY_SCREEN)
    }
} 