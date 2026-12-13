package app.bahthtakharuj.kafeel

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.database.database

private val LightColors = lightColorScheme(
    primary = Color(0xFF2B78BB),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE1EFFA),
    background = Color(0xFFEEF5FB),
    surface = Color.White,
    onSurface = Color(0xFF16324B),
    error = Color(0xFFC4493B)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF5EAAF0),
    onPrimary = Color(0xFF07203A),
    primaryContainer = Color(0xFF1A3350),
    background = Color(0xFF0E1B29),
    surface = Color(0xFF152638),
    onSurface = Color(0xFFE6F0FA),
    error = Color(0xFFEF7B6E)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val auth = Firebase.auth
        val db = Firebase.database("https://project-12ffe-default-rtdb.asia-southeast1.firebasedatabase.app")

        setContent {
            val systemDark = isSystemInDarkTheme()
            var darkTheme by remember { mutableStateOf(systemDark) }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MaterialTheme(colorScheme = if (darkTheme) DarkColors else LightColors) {
                    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                        GraduationApp(
                            auth = auth,
                            db = db,
                            darkTheme = darkTheme,
                            onToggleTheme = { darkTheme = !darkTheme }
                        )
                    }
                }
            }
        }
    }
}
