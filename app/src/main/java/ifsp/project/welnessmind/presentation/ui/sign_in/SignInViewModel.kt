package ifsp.project.welnessmind.presentation.ui.sign_in

import android.util.Log
import dagger.hilt.android.lifecycle.HiltViewModel
import ifsp.project.welnessmind.ERROR_TAG
import ifsp.project.welnessmind.HOME_SCREEN
import ifsp.project.welnessmind.RECOVERY_SCREEN
import ifsp.project.welnessmind.SIGN_IN_SCREEN
import ifsp.project.welnessmind.SIGN_UP_SCREEN
import ifsp.project.welnessmind.domain.model.AuthException
import ifsp.project.welnessmind.domain.repository.AccountService
import ifsp.project.welnessmind.presentation.ui.WelnessAppViewModel
import ifsp.project.welnessmind.presentation.ui.toMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class SignInViewModel @Inject constructor(
    private val accountService: AccountService
) : WelnessAppViewModel() {
    val email =
        MutableStateFlow("") // gerenciando o estado do email, inicializado como uma string vazia
    val password = MutableStateFlow("")

    private val _passwordVisible = MutableStateFlow(false)
    val passwordVisible: StateFlow<Boolean> = _passwordVisible.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun updateEmail(newEmail: String) {
        email.value = newEmail
    }

    fun updatePassword(newPassword: String) {
        password.value = newPassword
    }

    fun onSignInClick(clearAndNavigate: (String) -> Unit) { // função para lidar com o clique no botão de login
        launchCatching {
            if (email.value.isEmpty()) {
                _errorMessage.value = "Email não pode ser vazio"
                return@launchCatching
            }
            if (password.value.isEmpty()) {
                _errorMessage.value = "Senha não pode ser vazia"
                return@launchCatching
            }

            // 1. Autenticação. Se signIn não lançar exceção, o Firebase Auth já validou a senha
            try {
                accountService.signIn(email.value, password.value)
            } catch (e: AuthException) {
                _errorMessage.value = e.error.toMessage("Erro ao fazer login. Tente novamente")
                return@launchCatching
            } catch (e: Exception) {
                Log.e(ERROR_TAG, "Falha inesperada no login", e)
                _errorMessage.value = "Erro ao fazer login. Tente novamente"
                return@launchCatching
            }
            _errorMessage.value = null

            // 2. Navegação. Esvazia a pilha: logado, o "voltar" não retorna às telas de entrada
            navigateSafely(
                onError = { _errorMessage.value = "Login feito, mas não foi possível abrir a próxima tela" }
            ) { clearAndNavigate(HOME_SCREEN) }
        }
    }

    fun onSignUpClick(openAndPopUp: (String, String) -> Unit) {
        openAndPopUp(SIGN_UP_SCREEN, SIGN_IN_SCREEN)
    }

    fun togglePasswordVisibility() {
        _passwordVisible.value = !_passwordVisible.value
    }

    fun onForgotPasswordClick(openAndPopUp: (String, String) -> Unit) {
        openAndPopUp(RECOVERY_SCREEN, SIGN_IN_SCREEN)
    }

    /** TODO
     *  1. Validação de senha (retorno visual do erro) ✔
     *  2.  Validação de usuário (retorno visual do erro) ✔
     * **/
}