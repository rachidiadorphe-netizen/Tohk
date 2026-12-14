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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// COULEURS TOHK 2027
val TohkPurple = Color(0xFF7C3AED)
val TohkBlue = Color(0xFF00C6FF)
val TohkGreen = Color(0xFF25D366)
val TohkDark = Color(0xFF0F0F1A)
val TohkCard = Color(0xFF1A1A2E)

data class Chat(val name: String, val msg: String, val time: String, val init: String, val color: Color, val notif: Int = 0)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TohkApp() }
    }
}

@Composable
fun TohkApp() {
    var tab by remember { mutableStateOf(0) } // 0=Discussions,1=Mises,2=Comm,3=Appels,4=Vous,5=Decouvrir
    var selectedChat by remember { mutableStateOf<Chat?>(null) }
    var groupMode by remember { mutableStateOf(false) }

    val chats = listOf(
        Chat("Ai Tony", "Wiriwe", "10:10", "AT", TohkBlue, 1),
        Chat("Maman", "Oui, mon enfant. Que Dieu te bénisse", "10:16", "MA", Color(0xFFFF8C00)),
        Chat("Boutique Alexis", "Appel vocal manqué - Appuyez pour...", "07:02", "BA", Color(0xFF008080), 1),
        Chat("Rebe", "Salut! Tu vas bien?", "11:20", "R", TohkGreen),
        Chat("Famille", "On se voit dimanche", "Hier", "F", TohkPurple),
        Chat("Groupe Tohk", "Bienvenue sur Tohk!", "Hier", "G", TohkGreen)
    )

    MaterialTheme {
        Box(modifier = Modifier.fillMaxSize().background(TohkDark)) {
            if (selectedChat == null) {
                Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                    // HEADER TOHK 2027
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                            .background(TohkCard).padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(52.dp).clip(RoundedCornerShape(16.dp))
                            .background(Brush.linearGradient(listOf(TohkPurple, TohkBlue))),
                            contentAlignment = Alignment.Center) {
                            Text("⚡", fontSize = 26.sp, color = Color.White)
                        }
                        Column(modifier = Modifier.weight(1f).padding(start = 10.dp)) {
                            Text("Tohk", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Black)
                            Text("2027", color = Color.White, fontSize = 12.sp, modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(TohkBlue).padding(horizontal = 8.dp, vertical = 2.dp))
                            Text("Discute...", color = Color.Gray, fontSize = 12.sp)
                        }
                        Text("🌐", fontSize = 22.sp, modifier = Modifier.padding(6.dp))
                        Text("☁️", fontSize = 22.sp, modifier = Modifier.padding(6.dp))
                        Text("⚙️", fontSize = 22.sp, modifier = Modifier.padding(6.dp))
                        Box(modifier = Modifier.size(44.dp).clip(CircleShape).background(Brush.linearGradient(listOf(TohkPurple, TohkBlue))), contentAlignment = Alignment.Center) {
                            Text("NJ", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("🟢 Connecté • Internet Excellent", color = TohkGreen, fontSize = 13.sp,
                        modifier = Modifier.clip(RoundedCornerShape(20.dp)).background(Color(0xFF1E3A2E)).padding(horizontal = 12.dp, vertical = 6.dp))

                    Spacer(modifier = Modifier.height(14.dp))

                    // ONGLETS DISCUSSIONS / GROUPES
                    Row {
                        Button(onClick = { groupMode = false }, colors = ButtonDefaults.buttonColors(containerColor = if(!groupMode) TohkBlue else Color.DarkGray), shape = RoundedCornerShape(20.dp)) { Text("Discussions") }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(onClick = { groupMode = true }, colors = ButtonDefaults.buttonColors(containerColor = if(groupMode) TohkBlue else Color.DarkGray), shape = RoundedCornerShape(20.dp)) { Text("Groupes") }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // DISCUTER PAR NUMERO
                    Button(onClick = {}, colors = ButtonDefaults.buttonColors(containerColor = TohkGreen), modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(26.dp)) {
                        Text("📞  Discuter par numéro", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // RECHERCHE
                    TextField(value = "", onValueChange = {}, placeholder = { Text("🔍 Rechercher", color = Color.Gray) },
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)),
                        colors = TextFieldDefaults.colors(unfocusedContainerColor = TohkCard, focusedContainerColor = TohkCard, unfocusedTextColor = Color.White))

                    Spacer(modifier = Modifier.height(14.dp))

                    // AI TONY BANNER
                    Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                        .background(Brush.horizontalGradient(listOf(TohkPurple, TohkBlue)))
                        .clickable { selectedChat = chats[0] }.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(52.dp).clip(CircleShape).background(Color(0xFF5B21B6)), contentAlignment = Alignment.Center) { Text("AT", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp) }
                            Column(modifier = Modifier.weight(1f).padding(start = 10.dp)) {
                                Text("Discuter avec Ai Tony ✨", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                Text("En ligne - Répond instantanément", color = Color.White, fontSize = 13.sp)
                            }
                            Text("IA", color = Color.White, modifier = Modifier.clip(CircleShape).background(Color.Black).padding(8.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // LISTE CHATS
                    LazyColumn(modifier = Modifier.weight(1f)) {
                        items(chats.filter { if(groupMode) it.name.contains("Groupe") || it.name.contains("Famille") else true }) { c ->
                            Row(modifier = Modifier.fillMaxWidth().clickable { selectedChat = c }.padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(56.dp).clip(CircleShape).background(c.color), contentAlignment = Alignment.Center) {
                                    Text(c.init, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                                }
                                Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                                    Text(c.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                    Text(c.msg, color = Color.Gray, fontSize = 14.sp, maxLines = 1)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(c.time, color = Color.Gray, fontSize = 12.sp)
                                    if (c.notif > 0) {
                                        Box(modifier = Modifier.size(24.dp).clip(CircleShape).background(TohkBlue), contentAlignment = Alignment.Center) { Text("1", color = Color.White, fontSize = 12.sp) }
                                    }
                                }
                            }
                            Divider(color = Color(0xFF2A2A3A), thickness = 0.5.dp)
                        }
                    }

                    // BOTTOM NAV - SYSTEMS YOSE
                    Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(Color(0xFF1E1E2E)).padding(8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                        BottomItem("💬\nDiscus...", tab == 0) { tab = 0 }
                        BottomItem("🕐\nMises à...", tab == 1) { tab = 1 }
                        BottomItem("👥\nComm...", tab == 2) { tab = 2 }
                        BottomItem("📞\nAppels", tab == 3) { tab = 3 }
                        BottomItem("✅\nVous", tab == 4) { tab = 4 }
                        BottomItem("🧭\nDécou...", tab == 5) { tab = 5 }
                    }

                    if (tab == 1) Text("Mises à jour / Status - Bientôt", color = Color.White)
                    if (tab == 2) Text("Communautés - Groupes Tohk", color = Color.White)
                    if (tab == 3) Text("Appels - Vocal / Vidéo - Clavier / Favoris", color = Color.White)
                    if (tab == 4) Text("Vous - Profil / Paramètres / iCloud 5GB / Sons", color = Color.White)
                    if (tab == 5) Text("Découvrir - YouTube / Nouveautés", color = Color.White)
                }
            } else {
                // ECRAN CHAT OUVERT
                Column(modifier = Modifier.fillMaxSize().background(TohkDark).padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("←", color = Color.White, fontSize = 24.sp, modifier = Modifier.clickable { selectedChat = null }.padding(8.dp))
                        Text(selectedChat!!.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Spacer(modifier = Modifier.weight(1f))
                        Text("📹  📞", color = Color.White, fontSize = 20.sp)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(modifier = Modifier.clip(RoundedCornerShape(16.dp)).background(TohkCard).padding(12.dp)) {
                        Text(selectedChat!!.msg, color = Color.White, fontSize = 16.sp)
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextField(value = "", onValueChange = {}, placeholder = { Text("Message...", color = Color.Gray) }, modifier = Modifier.weight(1f).clip(RoundedCornerShape(24.dp)), colors = TextFieldDefaults.colors(unfocusedContainerColor = TohkCard, focusedContainerColor = TohkCard))
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(onClick = {}, colors = ButtonDefaults.buttonColors(containerColor = TohkGreen), shape = CircleShape) { Text("➤", color = Color.White, fontSize = 20.sp) }
                    }
                    Text("🎤 Voice Note  •  📷 Photo  •  😀 Emoji  •  GIF  •  Ai Tony parle", color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
                }
            }
        }
    }
}

@Composable
fun BottomItem(label: String, active: Boolean, onClick: () -> Unit) {
    Column(modifier = Modifier.clickable { onClick() }.clip(RoundedCornerShape(12.dp))
        .background(if(active) Brush.horizontalGradient(listOf(TohkPurple, TohkBlue)) else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))).padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = Color.White, fontSize = 11.sp, fontWeight = if(active) FontWeight.Bold else FontWeight.Normal)
    }
}
