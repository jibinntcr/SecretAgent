package com.example.secretagent

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.secretagent.ui.theme.SecretAgentTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SecretAgentTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    SecretAgentApp(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun SecretAgentApp(modifier: Modifier = Modifier) {
    var secretMessage by remember { mutableStateOf("") }
    var currentScreen by remember { mutableStateOf("screen_a") }

    Box(modifier = modifier.fillMaxSize()) {
        if (currentScreen == "screen_a") {
            ScreenA(
                onTransmit = { message ->
                    secretMessage = message
                    currentScreen = "screen_b"
                }
            )
        } else {
            ScreenB(
                messageText = secretMessage,
                onBack = { currentScreen = "screen_a" }
            )
        }
    }
}

@Composable
fun ScreenA(onTransmit: (String) -> Unit) {
    var textInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "🕵️‍♂️ AGENT TERMINAL: SCREEN A",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        OutlinedTextField(
            value = textInput,
            onValueChange = { textInput = it },
            label = { Text("Enter top-secret message...") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        )

        Button(
            onClick = { onTransmit(textInput) },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E88E5))
        ) {
            Text("Transmit to Screen B (Explicit)", color = Color.White)
        }
    }
}

@Composable
fun ScreenB(messageText: String, onBack: () -> Unit) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "📡 DECRYPTED HQ: SCREEN B",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Text(
                text = if (messageText.isNotEmpty()) messageText else "No message received.",
                fontSize = 18.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            )
        }

        Button(
            onClick = { shareMessageImplicitly(context, messageText) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF43A047))
        ) {
            Text("Broadcast to World (Implicit)", color = Color.White)
        }

        TextButton(onClick = onBack) {
            Text("← Back to Terminal", color = Color.DarkGray)
        }
    }
}

private fun shareMessageImplicitly(context: Context, message: String) {
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, message)
    }
    val chooser = Intent.createChooser(shareIntent, "Secure transmission via:")
    context.startActivity(chooser)
}