package ifsp.project.welnessmind.presentation.ui.recovery

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import ifsp.project.welnessmind.presentation.theme.Blue

@Composable
fun RecoveryScreen(
    openAndPopUp: (String, String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RecoveryViewModel = hiltViewModel()
) {
    val email = viewModel.email.collectAsState()
    val errorMessage = viewModel.errorMessage.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.padding(32.dp))

        Text(
            text = "Recuperar Senha",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.padding(20.dp))

        Text(
            text = "Digite seu e-mail para receber\nas instruções de recuperação de senha",
            fontSize = 18.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.padding(32.dp))

        Text(
            text = "Email",
            color = Color(0xFF8C8C8C),
            modifier = Modifier.offset((-120).dp)
        )

        Spacer(modifier = Modifier.padding(4.dp))

        TextField(
            value = email.value,
            onValueChange = { viewModel.updateEmail(it) },
            colors = TextFieldDefaults.colors(
                focusedTextColor = Color.Black,
                unfocusedContainerColor = Color.White,
                focusedContainerColor = Color.White,
                focusedIndicatorColor = Blue,
                unfocusedIndicatorColor = Blue
            ),
            modifier = Modifier
                .heightIn(min = 40.dp)
                .fillMaxWidth(0.8f)
        )

        errorMessage.value?.let { error ->
            Text(
                text = error,
                color = Color.Red,
                modifier = Modifier.padding(16.dp)
            )
        }

        Spacer(modifier = Modifier.padding(32.dp))

        Button(
            onClick = { viewModel.onRecoveryClick(openAndPopUp) },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF1E98D7),
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 40.dp)
        ) {
            Text("Enviar".uppercase())
        }

        TextButton(
            onClick = { viewModel.onBackToLoginClick(openAndPopUp) },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = Color(0xFF1E98D7)
            )
        ) {
            Text("Voltar para o login")
        }
    }
} 