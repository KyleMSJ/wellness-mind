package ifsp.project.welnessmind.presentation.ui.sign_up

import android.util.Log
import dagger.hilt.android.lifecycle.HiltViewModel
import ifsp.project.welnessmind.ERROR_TAG
import ifsp.project.welnessmind.EDIT_SCREEN
import ifsp.project.welnessmind.SIGN_IN_SCREEN
import ifsp.project.welnessmind.SIGN_UP_SCREEN
import ifsp.project.welnessmind.data.remote.FirestoreService
import ifsp.project.welnessmind.domain.model.AuthException
import ifsp.project.welnessmind.domain.repository.AccountService
import ifsp.project.welnessmind.presentation.ui.WelnessAppViewModel
import ifsp.project.welnessmind.presentation.ui.toMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class SignUpViewModel @Inject constructor(
    private val accountService: AccountService,
    private val firestoreService: FirestoreService
) : WelnessAppViewModel() {
    val name = MutableStateFlow("")
    val email = MutableStateFlow("")
    val password = MutableStateFlow("")
    val confirmPassword = MutableStateFlow("")

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _passwordVisible = MutableStateFlow(false)
    val passwordVisible: StateFlow<Boolean> = _passwordVisible.asStateFlow()

    private val _confirmPasswordVisible = MutableStateFlow(false)
    val confirmPasswordVisible: StateFlow<Boolean> = _confirmPasswordVisible.asStateFlow()

    fun updateNome(newNome: String) {
        name.value = newNome
    }
    fun updateEmail(newEmail: String) {
        email.value = newEmail
    }

    fun updatePassword(newPassword: String) {
        password.value = newPassword
    }

    fun updateConfirmPassword(newConfirmPassword: String) {
        confirmPassword.value = newConfirmPassword
    }

    private fun validatePassword(password: String): String? {
        return when {
            password.length < 6 -> "A senha deve ter pelo menos 6 caracteres"
            !password.any { it.isDigit() } -> "A senha deve conter pelo menos 1 número"
            !password.any { it.isUpperCase() } -> "A senha deve conter pelo menos 1 letra maiúscula"
            !password.any { it.isLowerCase() } -> "A senha deve conter pelo menos 1 letra minúscula"
            else -> null
        }
    }

    fun onSignUpClick(clearAndNavigate: (String) -> Unit) {
        launchCatching {
            if (email.value.isEmpty()) {
                _errorMessage.value = "Email não pode ser vazio"
                return@launchCatching
            }

            validatePassword(password.value)?.let { error ->
                _errorMessage.value = error
                return@launchCatching
            }

            if (password.value != confirmPassword.value) {
                _errorMessage.value = "As senhas não coincidem"
                return@launchCatching
            }

            // 1. Criação da conta
            try {
                accountService.signUp(email.value, password.value)
                val uid = accountService.currentUserId
                firestoreService.saveUserData(
                    uid = uid,
                    name = name.value,
                    email = email.value
                )
            } catch (e: AuthException) {
                _errorMessage.value = e.error.toMessage("Erro ao fazer cadastro. Tente novamente")
                return@launchCatching
            } catch (e: Exception) {
                Log.e(ERROR_TAG, "Falha inesperada no cadastro", e)
                _errorMessage.value = "Erro ao fazer cadastro. Tente novamente"
                return@launchCatching
            }
            _errorMessage.value = null

            // 2. Navegação
            navigateSafely(
                onError = { _errorMessage.value = "Conta criada, mas não foi possível abrir a próxima tela" }
            ) { clearAndNavigate(EDIT_SCREEN) }
        }
    }

    fun onSignInClick(openAndPopUp: (String, String) -> Unit) {
        openAndPopUp(SIGN_IN_SCREEN, SIGN_UP_SCREEN)
    }

    fun togglePasswordVisibility() {
        _passwordVisible.value = !_passwordVisible.value
    }

    fun toggleConfirmPasswordVisibility() {
        _confirmPasswordVisible.value = !_confirmPasswordVisible.value
    }

    /** TODO
     *  1. Visualizar senha clicado no ícone no final do campo ✔
     * 2. Regras para criação de senha ✔
     **/



}
