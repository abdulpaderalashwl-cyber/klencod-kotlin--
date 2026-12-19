package com.wealthacademy.app
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.navigation.compose.*
import com.wealthacademy.app.data.Store
import com.wealthacademy.app.ui.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Store.init(applicationContext)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                WealthTheme { Surface { App() } }
            }
        }
    }
}

private val tabs = listOf("home" to "الرئيسية", "courses" to "الدورات", "sim" to "المحاكاة", "calc" to "الحاسبات", "ai" to "المعلم")

@Composable
fun App() {
    if (Store.name.isBlank()) { WelcomeScreen(); return }
    val nav = rememberNavController()
    val route = nav.currentBackStackEntryAsState().value?.destination?.route
    Scaffold(bottomBar = {
        NavigationBar {
            tabs.forEach { (r, label) ->
                NavigationBarItem(selected = route == r, onClick = { nav.navigate(r) { launchSingleTop = true } },
                    icon = { Icon(tabIcon(r), null) }, label = { Text(label) })
            }
        }
    }) { pad ->
        NavHost(nav, "home", Modifier.padding(pad)) {
            composable("home") { HomeScreen() }
            composable("courses") { CoursesScreen() }
            composable("sim") { SimulatorScreen() }
            composable("calc") { CalculatorsScreen() }
            composable("ai") { AiTutorScreen() }
        }
    }
}