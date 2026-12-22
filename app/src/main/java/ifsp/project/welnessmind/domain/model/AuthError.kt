package ifsp.project.welnessmind.domain.model

// Erros de autenticação na "língua" do app, sem depender do Firebase
enum class AuthError {
    EMAIL_ALREADY_IN_USE,
    INVALID_CREDENTIALS, // e-mail sem conta ou senha errada: de propósito, não diferenciamos
    INVALID_EMAIL,
    WEAK_PASSWORD,
    NO_CONNECTION,
    TOO_MANY_REQUESTS,
    UNKNOWN
}

class AuthException(val error: AuthError, cause: Throwable? = null) : Exception(error.name, cause)
