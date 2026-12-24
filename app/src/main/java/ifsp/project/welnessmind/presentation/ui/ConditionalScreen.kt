package ifsp.project.welnessmind.presentation.ui

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.credentials.CustomCredential
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import ifsp.project.welnessmind.ERROR_TAG
import ifsp.project.welnessmind.R
import ifsp.project.welnessmind.SIGN_IN_SCREEN
import ifsp.project.welnessmind.SIGN_UP_SCREEN
import ifsp.project.welnessmind.presentation.ui.sign_in.SignInViewModel
import kotlinx.coroutines.launch

@Composable
fun ConditionalScreen(
    navController: NavController,
    clearAndNavigate: (String) -> Unit,
    viewModel: SignInViewModel = hiltViewModel() // o mesmo ViewModel da tela de login
) {
    val errorMessage by viewModel.errorMessage.collectAsState()

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceAround
        ) {
            // Header Section
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = 48.dp)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo_transparent), //
                    contentDescription = "Logo",
                    modifier = Modifier.size(96.dp)
                )
                // Adiciona um espaço entre a imagem e o texto
                Spacer(modifier = Modifier.width(24.dp))
                Column {
                    Text(
                        text = appName,
                        style = MaterialTheme.typography.headlineMedium,
                        fontFamily = FontFamily.Serif, // TODO 1. trocar pela Segoe
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF41E8CD)
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
            // Central Section
            Column(
                modifier = Modifier.padding(24.dp)
            ) {
                Text(
                    text = "O que você pode fazer no $appName:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Aqui no $appName, acreditamos que cuidar da sua saúde mental pode ser simples e prático.",
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                val taskDescriptions = listOf(
                    "• Monte rotinas que se encaixem no seu dia a dia",
                    "• Reúna suas tarefas e hábitos em um só lugar",
                    "• Consulte relatórios sobre o que você registrou"
                )
                LazyColumn {
                    items(taskDescriptions) { description ->
                        ListItem(
                            headlineContent = { Text(description) }
                        )
                    }
                }
            }

            // Bottom Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(
                    onClick = { navController.navigate(SIGN_UP_SCREEN)},
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF41E8CD),
                        contentColor = Color.White
                    ),
                ) {
                    Text("Primeiro acesso")
                }
                Button(
                    onClick = { navController.navigate(SIGN_IN_SCREEN) },
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF41E8CD),
                        contentColor = Color.White
                    ),
                ) { Text("Já tenho cadastro") }
            }
            LoginWithGoogle(
                buttonText = R.string.login_with_google,
                onIdToken = { idToken -> viewModel.onGoogleSignIn(idToken, clearAndNavigate) },
                onError = { viewModel.onGoogleCredentialError() }
            )
            errorMessage?.let { error ->
                Text(
                    text = error,
                    color = Color.Red,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}

@Composable
fun LoginWithGoogle(
    buttonText: Int,
    onIdToken: (String) -> Unit,
    onError: () -> Unit
) {
    Row {

        val context = LocalContext.current
        val coroutineScope = rememberCoroutineScope()
        val credentialManager = CredentialManager.create(context)

        Button(
            onClick = {
                // Opção própria para clique em botão: abre o "Fazer login com o Google"
                val googleOption = GetSignInWithGoogleOption
                    .Builder(context.getString(R.string.default_web_client_id))
                    .build()

                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleOption)
                    .build()

                coroutineScope.launch {
                    try {
                        val credential = credentialManager.getCredential(
                            request = request,
                            context = context
                        ).credential

                        if (credential is CustomCredential &&
                            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                        ) {
                            onIdToken(GoogleIdTokenCredential.createFrom(credential.data).idToken)
                        } else {
                            Log.e(ERROR_TAG, "LoginWithGoogle: credencial inesperada ${credential.type}")
                            onError()
                        }
                    } catch (e: GetCredentialCancellationException) {
                        // A pessoa fechou a janela do Google: não é erro
                    } catch (e: GetCredentialException) {
                        Log.e(ERROR_TAG, "LoginWithGoogle: falha ao obter a credencial", e)
                        onError()
                    } catch (e: GoogleIdTokenParsingException) {
                        Log.e(ERROR_TAG, "LoginWithGoogle: token do Google inválido", e)
                        onError()
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White,
                contentColor = Color.Black
            )
        ) {
            Icon(
                painter = painterResource(R.drawable.google_g),
                contentDescription = "Login com o Google",
                tint = Color.Unspecified,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Login com o Google")
        }
    }
}
