package com.tohk.app

import android.content.Context
import android.media.ToneGenerator
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.os.Vibrator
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ===== COULEURS iOS 26 + TOHK 2027 =====
val Purple = Color(0xFF7C3AED)
val Blue = Color(0xFF00C6FF)
val Green = Color(0xFF25D366)
val Dark = Color(0xFF0F0F1A)
val Card = Color(0xFF1C1C2E)
val LightGray = Color(0xFF8E8E93)

data class Chat(val name: String, val msg: String, val time: String, val init: String, val color: Color, val notif: Int = 0)
data class CallItem(val name: String, val type: String, val time: String, val init: String, val color: Color)

// ===== SOUNDS - TOHK =====
fun playMessageSound(context: Context) {
    try { val tg = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 80); tg.startTone(ToneGenerator.TONE_PROP_BEEP, 180); Thread { Thread.sleep(200); tg.release() }.start() } catch (e: Exception) {}
}
fun playCallSound(context: Context) {
    try { val tg = ToneGenerator(AudioManager.STREAM_RING, 90); tg.startTone(ToneGenerator.TONE_SUP_RINGTONE, 1000); Thread { Thread.sleep(1100); tg.release() }.start() } catch (e: Exception) {}
}
fun playNotifSound(context: Context) {
    try { val tg = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 100); tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 250); Thread { Thread.sleep(300); tg.release() }.start(); val v = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator; v.vibrate(120) } catch (e: Exception) {}
}
fun isInternet(context: Context): Boolean {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val n = cm.activeNetwork ?: return false
    val cap = cm.getNetworkCapabilities(n) ?: return false
    return cap.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TohkFullApp() }
    }
}

@Composable
fun TohkFullApp() {
    val ctx = LocalContext.current
    var tab by remember { mutableStateOf(0) } // 0 Chats, 1 Status, 2 Calls, 3 Comm, 4 Vous
    var selectedChat by remember { mutableStateOf<Chat?>(null) }
    var inVideoCall by remember { mutableStateOf(false) }
    var inVoiceCall by remember { mutableStateOf(false) }
    var showByNumber by remember { mutableStateOf(false) }
    var msgText by remember { mutableStateOf("") }
    var search by remember { mutableStateOf("") }
    var online = isInternet(ctx)

    val chats = remember { mutableStateListOf(
        Chat("Ai Tony", "Bonjour! Je suis Ai Tony ✨", "10:10", "AT", Blue, 1),
        Chat("Maman", "Oui, mon enfant. Que Dieu te bénisse", "10:16", "MA", Color(0xFFFF8C00)),
        Chat("Boutique Alexis", "Appel vocal manqué", "07:02", "BA", Color(0xFF008080), 1),
        Chat("Rebe", "Salut! Tu vas bien?", "11:20", "R", Green),
        Chat("Famille", "On se voit dimanche ❤️", "Hier", "F", Purple),
        Chat("Groupe Tohk", "Bienvenue sur Tohk! 🎉", "Hier", "G", Green)
    )}
    val calls = listOf(
        CallItem("Maman", "Vidéo • Entrant", "10:16", "MA", Color(0xFFFF8C00)),
        CallItem("Rebe", "Vocal • Sortant", "Hier", "R", Green),
        CallItem("Ai Tony", "Vidéo • Manqué", "Hier", "AT", Blue)
    )

    MaterialTheme {
        Box(Modifier.fillMaxSize().background(Dark)) {
            // ===== VIDEO CALL SCREEN =====
            if (inVideoCall) {
                Column(Modifier.fillMaxSize().background(Color.Black).padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(Modifier.height(40.dp))
                    Text("📹 APPEL VIDÉO - ${selectedChat?.name ?: "Ai Tony"}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(Modifier.height(20.dp))
                    Box(Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(24.dp)).background(Brush.verticalGradient(listOf(Purple, Blue))), contentAlignment = Alignment.Center) {
                        Text("🎥\nVidéo en cours...\nTohk Vision iOS 26", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(20.dp))
                    Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
                        Button(onClick = {}, colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray), shape = CircleShape, modifier = Modifier.size(64.dp)) { Text("🎤", fontSize = 24.sp) }
                        Button(onClick = { inVideoCall = false; playCallSound(ctx) }, colors = ButtonDefaults.buttonColors(containerColor = Color.Red), shape = CircleShape, modifier = Modifier.size(72.dp)) { Text("📞", fontSize = 28.sp) }
                        Button(onClick = {}, colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray), shape = CircleShape, modifier = Modifier.size(64.dp)) { Text("🔄", fontSize = 24.sp) }
                    }
                }
                return@Box
            }

            // ===== CHAT OUVERT =====
            if (selectedChat != null) {
                Column(Modifier.fillMaxSize().background(Dark).padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("←", color = Color.White, fontSize = 26.sp, modifier = Modifier.clickable { selectedChat = null }.padding(8.dp))
                        Box(Modifier.size(48.dp).clip(CircleShape).background(selectedChat!!.color), contentAlignment = Alignment.Center) { Text(selectedChat!!.init, color = Color.White, fontWeight = FontWeight.Bold) }
                        Column(Modifier.weight(1f).padding(start = 10.dp)) {
                            Text(selectedChat!!.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                            Text(if (online) "🟢 En ligne • Internet" else "Hors ligne", color = Green, fontSize = 12.sp)
                        }
                        Text("📹", fontSize = 24.sp, modifier = Modifier.clickable { inVideoCall = true; playCallSound(ctx) }.padding(6.dp))
                        Text("📞", fontSize = 24.sp, modifier = Modifier.clickable { inVoiceCall = true; playCallSound(ctx) }.padding(6.dp))
                    }
                    if (inVoiceCall) {
                        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Card).padding(12.dp)) {
                            Text("📞 Appel vocal en cours... Tap pour raccrocher", color = Color.White, modifier = Modifier.clickable { inVoiceCall = false })
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Box(Modifier.clip(RoundedCornerShape(16.dp)).background(Card).padding(12.dp)) { Text(selectedChat!!.msg, color = Color.White, fontSize = 16.sp) }
                    Spacer(Modifier.weight(1f))
                    Text("🎤 Voice Note  •  📷 Photo  •  😀 Emoji  •  GIF  •  📎 Fichier", color = LightGray, fontSize = 12.sp)
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextField(value = msgText, onValueChange = { msgText = it }, placeholder = { Text("Message...", color = Color.Gray) }, modifier = Modifier.weight(1f).clip(RoundedCornerShape(24.dp)), colors = TextFieldDefaults.colors(unfocusedContainerColor = Card, focusedContainerColor = Card, unfocusedTextColor = Color.White))
                        Spacer(Modifier.width(8.dp))
                        Button(onClick = { if (msgText.isNotEmpty()) { playMessageSound(ctx); msgText = "" } }, colors = ButtonDefaults.buttonColors(containerColor = Green), shape = CircleShape) { Text("➤", fontSize = 20.sp, color = Color.White) }
                    }
                }
                return@Box
            }

            // ===== ECRAN PRINCIPAL =====
            Column(Modifier.fillMaxSize().padding(12.dp)) {
                // HEADER + LOGO TOHK NZIZA
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Card).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(56.dp).clip(RoundedCornerShape(18.dp)).background(Brush.linearGradient(listOf(Purple, Blue, Green))), contentAlignment = Alignment.Center) {
                        Text("T", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Black)
                    }
                    Column(Modifier.weight(1f).padding(start = 10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Tohk", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Black)
                            Spacer(Modifier.width(6.dp))
                            Text("2027", color = Color.White, fontSize = 11.sp, modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(Blue).padding(horizontal = 8.dp, vertical = 3.dp))
                        }
                        Text("iOS 26 • Vision 2027", color = Color.Gray, fontSize = 12.sp)
                    }
                    Text("🌐", fontSize = 20.sp, modifier = Modifier.padding(4.dp))
                    Text("☁️ 5GB", fontSize = 12.sp, color = Color.White, modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(Color.DarkGray).padding(6.dp))
                    Text("⚙️", fontSize = 20.sp, modifier = Modifier.padding(4.dp))
                    Box(Modifier.size(44.dp).clip(CircleShape).background(Brush.linearGradient(listOf(Purple, Blue))), contentAlignment = Alignment.Center) { Text("NJ", color = Color.White, fontWeight = FontWeight.Bold) }
                }
                Spacer(Modifier.height(10.dp))
                Text(if (online) "🟢 Connecté • Internet Excellent" else "🔴 Hors ligne - Vérifiez Internet", color = if (online) Green else Color.Red, fontSize = 13.sp, modifier = Modifier.clip(RoundedCornerShape(20.dp)).background(Color(0xFF1E3A2E)).padding(horizontal = 12.dp, vertical = 6.dp))
                Spacer(Modifier.height(12.dp))

                if (tab == 0) {
                    Row {
                        Button(onClick = {}, colors = ButtonDefaults.buttonColors(containerColor = Blue), shape = RoundedCornerShape(20.dp)) { Text("Discussions") }
                        Spacer(Modifier.width(8.dp))
                        Button(onClick = {}, colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray), shape = RoundedCornerShape(20.dp)) { Text("Groupes") }
                    }
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { showByNumber = true; playNotifSound(ctx) }, colors = ButtonDefaults.buttonColors(containerColor = Green), modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(26.dp)) { Text("📞  Discuter par numéro", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold) }
                    if (showByNumber) {
                        Spacer(Modifier.height(8.dp))
                        Column(Modifier.clip(RoundedCornerShape(16.dp)).background(Card).padding(12.dp)) {
                            Text("Entrez le numéro sans l'enregistrer:", color = Color.White, fontWeight = FontWeight.Bold)
                            TextField(value = "", onValueChange = {}, placeholder = { Text("+243 ...", color = Color.Gray) }, modifier = Modifier.fillMaxWidth(), colors = TextFieldDefaults.colors(unfocusedContainerColor = Color.DarkGray, focusedContainerColor = Color.DarkGray, unfocusedTextColor = Color.White))
                            Spacer(Modifier.height(8.dp))
                            Button(onClick = { showByNumber = false; playMessageSound(ctx) }, colors = ButtonDefaults.buttonColors(containerColor = Green)) { Text("Commencer le chat") }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    TextField(value = search, onValueChange = { search = it }, placeholder = { Text("🔍 Rechercher", color = Color.Gray) }, modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)), colors = TextFieldDefaults.colors(unfocusedContainerColor = Card, focusedContainerColor = Card, unfocusedTextColor = Color.White))
                    Spacer(Modifier.height(12.dp))
                    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Brush.horizontalGradient(listOf(Purple, Blue))).clickable { selectedChat = chats[0]; playNotifSound(ctx) }.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(52.dp).clip(CircleShape).background(Color(0xFF5B21B6)), contentAlignment = Alignment.Center) { Text("AT", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp) }
                            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                                Text("Discuter avec Ai Tony ✨", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                Text("En ligne - Parle + Répond instantanément", color = Color.White, fontSize = 13.sp)
                            }
                            Text("IA", color = Color.White, modifier = Modifier.clip(CircleShape).background(Color.Black).padding(8.dp))
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    LazyColumn(Modifier.weight(1f)) {
                        items(chats) { c ->
                            Row(Modifier.fillMaxWidth().clickable { selectedChat = c; playNotifSound(ctx) }.padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(56.dp).clip(CircleShape).background(c.color), contentAlignment = Alignment.Center) { Text(c.init, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp) }
                                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                                    Text(c.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                    Text(c.msg, color = Color.Gray, fontSize = 14.sp, maxLines = 1)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(c.time, color = Color.Gray, fontSize = 12.sp)
                                    if (c.notif > 0) Box(Modifier.size(24.dp).clip(CircleShape).background(Blue), contentAlignment = Alignment.Center) { Text("1", color = Color.White, fontSize = 12.sp) }
                                }
                            }
                            Divider(color = Color(0xFF2A2A3A), thickness = 0.5.dp)
                        }
                    }
                }

                if (tab == 1) {
                    Text("🟢 Mises à jour / Status", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    Text("Mon Status - Ajouter photo / vidéo", color = Color.White, modifier = Modifier.clip(RoundedCornerShape(16.dp)).background(Card).padding(14.dp))
                    Spacer(Modifier.height(10.dp))
                    Text("Maman - Il y a 2h • Maman - Il y a 5h • Rebe - Hier", color = Color.Gray)
                }
                if (tab == 2) {
                    Text("📞 Appels - Vocal & Vidéo", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    Button(onClick = { inVideoCall = true; playCallSound(ctx) }, colors = ButtonDefaults.buttonColors(containerColor = Green), modifier = Modifier.fillMaxWidth()) { Text("📹 Nouvel appel vidéo") }
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = {}, colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray), modifier = Modifier.fillMaxWidth()) { Text("⌨️ Clavier / Keypad - Composez un numéro") }
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = {}, colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray), modifier = Modifier.fillMaxWidth()) { Text("⭐ Favoris") }
                    Spacer(Modifier.height(12.dp))
                    LazyColumn { items(calls) { call ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(52.dp).clip(CircleShape).background(call.color), contentAlignment = Alignment.Center) { Text(call.init, color = Color.White, fontWeight = FontWeight.Bold) }
                            Column(Modifier.weight(1f).padding(start = 10.dp)) { Text(call.name, color = Color.White, fontWeight = FontWeight.Bold); Text(call.type, color = Color.Gray, fontSize = 13.sp) }
                            Text("📞", fontSize = 22.sp, modifier = Modifier.clickable { playCallSound(ctx) })
                            Text("📹", fontSize = 22.sp, modifier = Modifier.clickable { inVideoCall = true; playCallSound(ctx) }.padding(start = 8.dp))
                        }
                    }}
                }
                if (tab == 3) {
                    Text("👥 Communautés", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    Text("Groupe Tohk - 128 membres\nFamille - 12 membres\n+ Créer une communauté", color = Color.White, modifier = Modifier.clip(RoundedCornerShape(16.dp)).background(Card).padding(14.dp))
                }
                if (tab == 4) {
                    Text("✅ Vous - Profil & Paramètres", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    Column(Modifier.clip(RoundedCornerShape(16.dp)).background(Card).padding(14.dp)) {
                        Text("👤 Mon Profil - NJ\n📱 Mon numéro +243 ...\n🔒 Confidentialité - Qui voit mon statut?\n☁️ iCloud - 5GB - Sauvegarde\n🔔 Sons - Message / Appel / Notification: ON\n🌐 Langue - Français / Toutes langues\n🎥 YouTube dans Tohk\n🤖 Ai Tony - Voix", color = Color.White, fontSize = 15.sp)
                    }
                }

                // BOTTOM NAV - SYSTEMS ZOSE
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(Color(0xFF1E1E2E)).padding(6.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                    NavItem("💬\nChats", tab == 0) { tab = 0; playNotifSound(ctx) }
                    NavItem("🟢\nStatus", tab == 1) { tab = 1 }
                    NavItem("📞\nAppels", tab == 2) { tab = 2; playCallSound(ctx) }
                    NavItem("👥\nComm.", tab == 3) { tab = 3 }
                    NavItem("✅\nVous", tab == 4) { tab = 4 }
                }
            }
        }
    }
}

@Composable
fun NavItem(la
