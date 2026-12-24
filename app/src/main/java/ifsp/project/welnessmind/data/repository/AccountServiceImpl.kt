package ifsp.project.welnessmind.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import ifsp.project.welnessmind.domain.model.AuthException
import ifsp.project.welnessmind.domain.model.User
import ifsp.project.welnessmind.domain.repository.AccountService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

// O FirebaseAuth vem do FirebaseModule (Hilt), já configurado para o emulador quando ele está ligado
class AccountServiceImpl @Inject constructor(
    private val auth: FirebaseAuth
) : AccountService {
    override val currentUser: Flow<User?>  // Fluxo de dados assíncronos para representar o usuário atual (podendo ser nulo)
        get() = callbackFlow { // emite valores baseado em eventos, como alterações no estado de autenticação do usuário no Firebase Auth
            val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
                this.trySend(firebaseAuth.currentUser?.let { User(it.uid) }) // envia o usuário atual para o fluxo, ou null se não estiver autenticado
            }
            auth.addAuthStateListener(listener)
            awaitClose { auth.removeAuthStateListener(listener) } // remove o listener quando o fluxo é fechado
        }

    override val currentUserId: String
        get() = auth.currentUser?.uid.orEmpty() // retorna o ID do usuário como uma string

    override fun hasUser(): Boolean {
        return auth.currentUser != null
    }

    override suspend fun signIn(email: String, password: String) = translatingErrors {
        auth.signInWithEmailAndPassword(email, password).await()
    }

    override suspend fun signUp(email: String, password: String) = translatingErrors {
        auth.createUserWithEmailAndPassword(email, password).await()
    }

    // Na primeira vez, o Firebase já cria a conta: não existe "cadastro" separado para o Google
    override suspend fun signInWithGoogle(idToken: String) = translatingErrors {
        auth.signInWithCredential(GoogleAuthProvider.getCredential(idToken, null)).await()
    }

    override suspend fun signOut() {
        auth.signOut()
    }

    override suspend fun deleteAccount() {
        auth.currentUser!!.delete().await() // operador !! garante que não seja nulo
    }

    override suspend fun sendRecoveryEmail(email: String) = translatingErrors {
        auth.sendPasswordResetEmail(email).await()
    }

    override suspend fun updatePassword(newPassword: String) {
        try {
            val user = auth.currentUser
            if (user != null) {
                user.updatePassword(newPassword).await()
            } else {
                throw Exception("Usuário não está autenticado")
            }
        } catch (e: Exception) {
            when {
                else -> throw Exception("Erro ao atualizar a senha")
            }
        }
    }

    // Roda a chamada ao Firebase e converte qualquer falha em AuthException
    private suspend fun translatingErrors(call: suspend () -> Any?) {
        try {
            call()
        } catch (e: CancellationException) {
            throw e // cancelamento de coroutine não é erro de login
        } catch (e: Exception) {
            throw AuthException(e.toAuthError(), e)
        }
    }
}