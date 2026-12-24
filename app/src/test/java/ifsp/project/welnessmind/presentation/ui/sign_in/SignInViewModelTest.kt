package ifsp.project.welnessmind.presentation.ui.sign_in

import ifsp.project.welnessmind.HOME_SCREEN
import ifsp.project.welnessmind.domain.model.AuthError
import ifsp.project.welnessmind.domain.model.AuthException
import ifsp.project.welnessmind.domain.model.User
import ifsp.project.welnessmind.domain.repository.AccountService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SignInViewModelTest {

    private val accountService = FakeAccountService()
    private val routes = mutableListOf<String>()

    // viewModelScope usa o Dispatchers.Main, que não existe no teste unitário
    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `login com Google envia o token e abre a Home`() {
        val viewModel = SignInViewModel(accountService)

        viewModel.onGoogleSignIn("token-de-teste") { routes.add(it) }

        assertEquals("token-de-teste", accountService.receivedIdToken)
        assertEquals(listOf(HOME_SCREEN), routes)
        assertNull(viewModel.errorMessage.value)
    }

    @Test
    fun `erro do Firebase mostra a mensagem e nao navega`() {
        accountService.googleFailure = AuthException(AuthError.NO_CONNECTION)
        val viewModel = SignInViewModel(accountService)

        viewModel.onGoogleSignIn("token-de-teste") { routes.add(it) }

        assertEquals("Sem conexão. Verifique a internet", viewModel.errorMessage.value)
        assertEquals(emptyList<String>(), routes)
    }

    @Test
    fun `credencial invalida nao fala em e-mail e senha`() {
        accountService.googleFailure = AuthException(AuthError.INVALID_CREDENTIALS)
        val viewModel = SignInViewModel(accountService)

        viewModel.onGoogleSignIn("token-de-teste") { routes.add(it) }

        assertEquals(
            "Não foi possível entrar com o Google. Tente novamente",
            viewModel.errorMessage.value
        )
        assertEquals(emptyList<String>(), routes)
    }

    private class FakeAccountService : AccountService {
        var receivedIdToken: String? = null
        var googleFailure: AuthException? = null

        override suspend fun signInWithGoogle(idToken: String) {
            receivedIdToken = idToken
            googleFailure?.let { throw it }
        }

        override val currentUser: Flow<User?> = emptyFlow()
        override val currentUserId: String = ""
        override fun hasUser() = false
        override suspend fun signIn(email: String, password: String) = Unit
        override suspend fun signUp(email: String, password: String) = Unit
        override suspend fun signOut() = Unit
        override suspend fun deleteAccount() = Unit
        override suspend fun sendRecoveryEmail(email: String) = Unit
        override suspend fun updatePassword(newPassword: String) = Unit
    }
}
