
package tj.meraj.prayertimes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val DeepGreen = Color(0xFF102B26)
private val CardGreen = Color(0xFF20443A)
private val Gold = Color(0xFFE9D29A)
private val Cream = Color(0xFFF5F2E9)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MerajApp() }
    }
}

@Composable
fun MerajApp() {
    var selectedTab by remember { mutableStateOf(0) }
    MaterialTheme(colorScheme = darkColorScheme(
        primary = Gold, background = DeepGreen, surface = CardGreen,
        onPrimary = DeepGreen, onBackground = Color.White, onSurface = Color.White
    )) {
        Scaffold(
            containerColor = DeepGreen,
            bottomBar = {
                NavigationBar(containerColor = Color(0xFF0B211D), contentColor = Gold) {
                    val tabs = listOf(
                        "Асосӣ" to R.drawable.meraj_app_icon,
                        "Қуръон" to R.drawable.quran_icon,
                        "Зикр" to R.drawable.zikr_icon,
                        "Қибла" to R.drawable.qibla_icon
                    )
                    tabs.forEachIndexed { index, pair ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            icon = { Icon(painter = painterResource(id = pair.second), contentDescription = pair.first) },
                            label = { Text(pair.first) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Gold, selectedTextColor = Gold,
                                indicatorColor = CardGreen, unselectedIconColor = Color.LightGray,
                                unselectedTextColor = Color.LightGray
                            )
                        )
                    }
                }
            }
        ) { padding ->
            when (selectedTab) {
                0 -> HomeScreen(Modifier.padding(padding))
                1 -> PlaceholderScreen("Қуръон", "Дар ин бахш 114 сура, матни арабӣ ва тарҷума ҷойгир мешавад.", R.drawable.quran_icon, Modifier.padding(padding))
                2 -> PlaceholderScreen("Зикрҳо", "Тасбеҳи электронӣ ва зикрҳои саҳару шом.", R.drawable.zikr_icon, Modifier.padding(padding))
                else -> PlaceholderScreen("Қибла", "Компас бо истифода аз сенсорҳои телефон ва ҷойгиршавӣ.", R.drawable.qibla_icon, Modifier.padding(padding))
            }
        }
    }
}

@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    val prayers = listOf(
        "Бомдод" to "--:--", "Пешин" to "--:--",
        "Аср" to "--:--", "Шом" to "--:--", "Хуфтан" to "--:--"
    )
    Column(
        modifier.fillMaxSize().background(DeepGreen).padding(horizontal = 18.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("☪  МЕЪРОҶ", color = Gold, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text("Вақти намоз", color = Color.White, fontSize = 17.sp)
        Spacer(Modifier.height(8.dp))
        Text("Душанбе, Тоҷикистон", color = Color(0xFFC7D8D0), fontSize = 14.sp)
        Spacer(Modifier.height(22.dp))
        Card(colors = CardDefaults.cardColors(containerColor = CardGreen), shape = RoundedCornerShape(24.dp)) {
            Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("НАМОЗИ НАВБАТӢ", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Text("Вақти намоз", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                Text("Вақти дақиқ баъд аз пайваст кардани ҳисобкунак нишон дода мешавад",
                    color = Color(0xFFD0DFD7), fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(22.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Вақтҳои намоз", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("Душанбе", color = Gold, fontSize = 13.sp)
        }
        Spacer(Modifier.height(10.dp))
        prayers.forEach { (name, time) ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = CardGreen),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 13.dp),
                    horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(name, color = Color.White, fontSize = 16.sp)
                    Text(time, color = Gold, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text("Намоз — оромии дил", color = Gold, fontSize = 13.sp)
    }
}

@Composable
fun PlaceholderScreen(title: String, description: String, imageRes: Int, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxSize().background(DeepGreen).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = title,
            modifier = Modifier.size(180.dp),
            contentScale = ContentScale.Fit
        )
        Spacer(Modifier.height(12.dp))
        Text(title, color = Gold, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        Text(description, color = Color.White, fontSize = 15.sp)
        Spacer(Modifier.height(12.dp))
        Text("Қисми навбатии лоиҳа", color = Color.LightGray, fontSize = 12.sp)
    }
}
