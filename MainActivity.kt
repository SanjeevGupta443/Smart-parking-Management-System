package com.smartparking.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SmartParkingTheme {
                val store = remember { Store(applicationContext) }
                App(store)
            }
        }
    }
}

private data class Tab(val route: String, val label: String, val icon: ImageVector)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App(store: Store) {
    var screen by rememberSaveable { mutableStateOf("splash") }
    var selectedSlot by rememberSaveable { mutableIntStateOf(1) }
    var lastId by rememberSaveable { mutableStateOf("") }

    val tabs = listOf(
        Tab("home", "Home", Icons.Default.Home),
        Tab("slots", "Slots", Icons.Default.Place),
        Tab("bookings", "Bookings", Icons.Default.DateRange),
        Tab("history", "History", Icons.Default.Refresh),
        Tab("profile", "Profile", Icons.Default.Person)
    )
    val isTab = tabs.any { it.route == screen }

    BackHandler(enabled = screen != "splash" && screen != "home") {
        screen = when (screen) {
            "booking" -> "slots"
            "confirm" -> "bookings"
            "about" -> "profile"
            else -> "home"
        }
    }

    if (screen == "splash") {
        SplashScreen { screen = "home" }
        return
    }

    val title = when (screen) {
        "home" -> "Smart Parking System"
        "slots" -> "Parking Slots"
        "booking" -> "Book Parking"
        "confirm" -> "Booking Confirmation"
        "bookings" -> "My Bookings"
        "history" -> "Parking History"
        "profile" -> "Profile"
        else -> "About Us"
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    if (!isTab) {
                        IconButton(onClick = {
                            screen = when (screen) {
                                "booking" -> "slots"
                                "confirm" -> "bookings"
                                else -> "profile"
                            }
                        }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White) }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Blue, titleContentColor = Color.White
                )
            )
        },
        bottomBar = {
            if (isTab) {
                NavigationBar {
                    tabs.forEach { t ->
                        NavigationBarItem(
                            selected = screen == t.route,
                            onClick = { screen = t.route },
                            icon = { Icon(t.icon, t.label) },
                            label = { Text(t.label) }
                        )
                    }
                }
            }
        }
    ) { pad ->
        Box(Modifier.padding(pad)) {
            when (screen) {
                "home" -> HomeScreen(store, { screen = "slots" }, { screen = "bookings" })
                "slots" -> SlotsScreen(store) { selectedSlot = it; screen = "booking" }
                "booking" -> BookingScreen(store, selectedSlot, { selectedSlot = it }) {
                    lastId = it; screen = "confirm"
                }
                "confirm" -> ConfirmScreen(store, lastId, { screen = "bookings" }, { screen = "home" })
                "bookings" -> MyBookingsScreen(store)
                "history" -> HistoryScreen(store)
                "profile" -> ProfileScreen(store) { screen = "about" }
                else -> AboutScreen()
            }
        }
    }
}
