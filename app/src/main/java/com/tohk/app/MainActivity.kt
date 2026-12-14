package com.tohk.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TohkApp() }
    }
}

data class Chat(val name: String, val last: String, val time: String)

@Composable
fun TohkApp() {
    var screen by remember { mutableStateOf("login") }
    var phone by remember { mutableStateOf("") }
    var currentChat by remember { mutableStateOf<Chat?>(null) }
    var msgText by remember { mutableStateOf("") }
    val chats = listOf(
        Chat("Rebe", "Salut! Tu vas bien?", "11:20"),
        Chat("Ai Tony", "Bonjour! Je suis Ai Tony", "10:45"),
        Chat("Famille", "On se voit dimanche", "Hier"),
        Chat("Groupe Tohk", "Bienvenue sur Tohk!", "Hier")
    )
    var messages by remember { mutableStateOf(listOf("Salut! Bienvenue sur Tohk")) }

    MaterialTheme {
        when (screen) {
            "login" -> {
                Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Text("Tohk", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = Color(0xFF25D366))
                    Text("Bienvenue sur Tohk", fontSize = 18.sp, color = Color.Gray)
                    Spacer(Modifier.height(32.dp))
                    Text("Entrez votre numéro", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("+243 ...") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = { screen = "chats" }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(Color(0xFF25D366))) {
                        Text("Continuer")
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Congo-Kinshasa  +243", color = Color.Gray, fontSize = 13.sp)
                }
            }
            "chats" -> {
                Column(Modifier.fillMaxSize()) {
                    Box(Modifier.fillMaxWidth().background(Color(0xFF25D366)).padding(16.dp)) {
                        Text("Tohk", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                    LazyColumn {
                        items(chats) { c ->
                            Row(Modifier.fillMaxWidth().clickable { currentChat = c; messages = listOf("Salut! Bienvenue sur Tohk"); screen = "chat" }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(50.dp).clip(CircleShape).background(Color(0xFFDCF8C6)), contentAlignment = Alignment.Center) {
                                    Text(c.name.first().toString(), fontWeight = FontWeight.Bold, fontSize = 22.sp)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(c.name, fontWeight = FontWeight.Bold)
                                    Text(c.last, color = Color.Gray, fontSize = 13.sp)
                                }
                                Text(c.time, color = Color.Gray, fontSize = 12.sp)
                            }
                            Divider()
                        }
                    }
                }
            }
            "chat" -> {
                Column(Modifier.fillMaxSize()) {
                    Row(Modifier.fillMaxWidth().background(Color(0xFF25D366)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("←", color = Color.White, fontSize = 22.sp, modifier = Modifier.clickable { screen = "chats" })
                        Spacer(Modifier.width(12.dp))
                        Text(currentChat?.name ?: "", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                    LazyColumn(Modifier.weight(1f).padding(12.dp)) {
                        items(messages) { m ->
                            Box(Modifier.fillMaxWidth().padding(vertical = 4.dp), contentAlignment = Alignment.CenterEnd) {
                                Surface(color = Color(0xFFDCF8C6), shape = RoundedCornerShape(12.dp)) {
                                    Text(m, modifier = Modifier.padding(10.dp))
                                }
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(value = msgText, onValueChange = { msgText = it }, placeholder = { Text("Message...") }, modifier = Modifier.weight(1f))
                        Spacer(Modifier.width(8.dp))
                        Button(onClick = { if (msgText.isNotBlank()) { messages = messages + msgText; msgText = "" } }, colors = ButtonDefaults.buttonColors(Color(0xFF25D366))) { Text("➤") }
                    }
                }
            }
        }
    }
}
