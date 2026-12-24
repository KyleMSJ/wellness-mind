package ifsp.project.welnessmind.presentation.ui.home

import dagger.hilt.android.lifecycle.HiltViewModel
import ifsp.project.welnessmind.SIGN_IN_SCREEN
import ifsp.project.welnessmind.domain.repository.AccountService
import ifsp.project.welnessmind.presentation.ui.WelnessAppViewModel
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val accountService: AccountService
) : WelnessAppViewModel() {

    fun onSignOutClick(clearAndNavigate: (String) -> Unit) {
        launchCatching {
            accountService.signOut()
            clearAndNavigate(SIGN_IN_SCREEN) // esvazia a pilha: o "voltar" não retorna à Home
        }
    }
}
