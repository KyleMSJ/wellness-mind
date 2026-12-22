package ifsp.project.welnessmind.presentation.ui

import ifsp.project.welnessmind.domain.model.AuthError

// fallback: cada tela tem a sua mensagem genérica
fun AuthError.toMessage(fallback: String): String = when (this) {
    AuthError.EMAIL_ALREADY_IN_USE -> "Email já cadastrado"
    AuthError.INVALID_CREDENTIALS -> "E-mail ou senha incorretos"
    AuthError.INVALID_EMAIL -> "Email inválido"
    AuthError.WEAK_PASSWORD -> "Senha muito fraca"
    AuthError.NO_CONNECTION -> "Sem conexão. Verifique a internet"
    AuthError.TOO_MANY_REQUESTS -> "Muitas tentativas. Aguarde um pouco e tente de novo"
    AuthError.UNKNOWN -> fallback
}
