package ifsp.project.welnessmind.data.repository

import ifsp.project.welnessmind.domain.model.AuthError
import org.junit.Assert.assertEquals
import org.junit.Test

class AuthErrorMapperTest {

    @Test
    fun `cada codigo do Firebase vira o erro certo`() {
        val casos = mapOf(
            "ERROR_EMAIL_ALREADY_IN_USE" to AuthError.EMAIL_ALREADY_IN_USE,
            "ERROR_INVALID_CREDENTIAL" to AuthError.INVALID_CREDENTIALS,
            "ERROR_WRONG_PASSWORD" to AuthError.INVALID_CREDENTIALS,
            "ERROR_USER_NOT_FOUND" to AuthError.INVALID_CREDENTIALS,
            "ERROR_INVALID_EMAIL" to AuthError.INVALID_EMAIL,
            "ERROR_WEAK_PASSWORD" to AuthError.WEAK_PASSWORD,
            "ERROR_TOO_MANY_REQUESTS" to AuthError.TOO_MANY_REQUESTS
        )

        casos.forEach { (codigo, esperado) ->
            assertEquals(codigo, esperado, authErrorFromCode(codigo))
        }
    }

    @Test
    fun `codigo desconhecido vira UNKNOWN`() {
        assertEquals(AuthError.UNKNOWN, authErrorFromCode("ERROR_QUALQUER_COISA"))
    }

    @Test
    fun `excecao que nao e do Firebase vira UNKNOWN mesmo com o codigo no texto`() {
        val erro = Exception("ERROR_EMAIL_ALREADY_IN_USE")

        assertEquals(AuthError.UNKNOWN, erro.toAuthError())
    }
}
