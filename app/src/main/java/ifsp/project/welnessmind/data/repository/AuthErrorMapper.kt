package ifsp.project.welnessmind.data.repository

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthException
import ifsp.project.welnessmind.domain.model.AuthError

// Traduz a exceção do Firebase pelo tipo e pelo errorCode, nunca pelo texto da mensagem
internal fun Exception.toAuthError(): AuthError = when (this) {
    is FirebaseNetworkException -> AuthError.NO_CONNECTION
    is FirebaseTooManyRequestsException -> AuthError.TOO_MANY_REQUESTS
    is FirebaseAuthException -> authErrorFromCode(errorCode)
    else -> AuthError.UNKNOWN
}

// Separada para ser testável sem Firebase nem Android
internal fun authErrorFromCode(errorCode: String): AuthError = when (errorCode) {
    "ERROR_EMAIL_ALREADY_IN_USE" -> AuthError.EMAIL_ALREADY_IN_USE
    "ERROR_INVALID_CREDENTIAL",
    "ERROR_WRONG_PASSWORD",
    "ERROR_USER_NOT_FOUND" -> AuthError.INVALID_CREDENTIALS
    "ERROR_INVALID_EMAIL" -> AuthError.INVALID_EMAIL
    "ERROR_WEAK_PASSWORD" -> AuthError.WEAK_PASSWORD
    "ERROR_TOO_MANY_REQUESTS" -> AuthError.TOO_MANY_REQUESTS
    else -> AuthError.UNKNOWN
}
