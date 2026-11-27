@file:OptIn(ExperimentalMaterial3Api::class)

package com.smartparking.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Gray = Color(0xFF607080)
private fun fmt(t: Long) = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(t))
private fun slotName(id: Int) = "P-%02d".format(id)
private fun statusColor(s: String) = when (s) { "Active" -> Blue; "Completed" -> Green; else -> Red }

@Composable
fun ParkingBadge(size: Dp = 48.dp, bg: Color = Color.White, fg: Color = Blue) {
    Box(Modifier.size(size).clip(CircleShape).background(bg), contentAlignment = Alignment.Center) {
        Text("P", color = fg, fontWeight = FontWeight.Black, fontSize = (size.value * 0.6f).sp)
    }
}

@Composable
fun SplashScreen(onDone: () -> Unit) {
    LaunchedEffect(Unit) { delay(1800); onDone() }
    Box(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(BlueDark, Blue))),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            ParkingBadge(100.dp)
            Spacer(Modifier.height(20.dp))
            Text("Smart Parking", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
            Text("Management System", color = Color.White.copy(alpha = 0.85f), fontSize = 18.sp)
        }
    }
}

@Composable
private fun StatCard(modifier: Modifier, label: String, value: String, color: Color) {
    Card(
        modifier, shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, fontSize = 30.sp, fontWeight = FontWeight.Bold, color = color)
            Text(label, fontSize = 12.sp, color = Gray)
        }
    }
}

@Composable
private fun InfoCard(content: @Composable () -> Unit) {
    Card(
        Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(3.dp)
    ) { Column(Modifier.padding(16.dp)) { content() } }
}

@Composable
fun HomeScreen(store: Store, onSlots: () -> Unit, onBookings: () -> Unit) {
    val total = store.slots.size
    val occ = store.slots.count { store.isOccupied(it.id) }
    val avail = total - occ
    val active = store.bookings.count { it.status == "Active" }
    val nextFree = store.slots.firstOrNull { !store.isOccupied(it.id) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Blue)
        ) {
            Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                ParkingBadge(56.dp)
                Spacer(Modifier.size(16.dp))
                Column {
                    Text("Hello, ${store.name}", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Find and book your parking slot", color = Color.White.copy(alpha = 0.9f), fontSize = 14.sp)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard(Modifier.weight(1f), "Total Slots", "$total", Blue)
            StatCard(Modifier.weight(1f), "Available", "$avail", Green)
            StatCard(Modifier.weight(1f), "Occupied", "$occ", Red)
        }
        Button(
            onSlots, Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(26.dp)
        ) { Text("Book Parking", fontSize = 16.sp) }
        OutlinedButton(
            onBookings, Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(26.dp)
        ) { Text("My Bookings", fontSize = 16.sp) }

        Text("Parking Status", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = BlueDark)
        InfoCard {
            Text("Occupancy: ${occ * 100 / total}%", fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { occ.toFloat() / total }, Modifier.fillMaxWidth().height(10.dp),
                color = Red, trackColor = Green.copy(alpha = 0.3f)
            )
        }
        InfoCard {
            Text("Your Active Bookings", color = Gray, fontSize = 13.sp)
            Text("$active", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Blue)
        }
        InfoCard {
            Text("Next Free Slot", color = Gray, fontSize = 13.sp)
            Text(
                if (nextFree != null) "${slotName(nextFree.id)}  •  ₹${nextFree.price}/hour" else "No free slots",
                fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Green
            )
        }
        Text(
            "Note: Slot data is demo data. Live sensor-based parking detection is not implemented.",
            fontSize = 12.sp, color = Gray
        )
    }
}

@Composable
fun SlotsScreen(store: Store, onBook: (Int) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2), contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(store.slots) { s ->
            val occ = store.isOccupied(s.id)
            val c = if (occ) Red else Green
            Card(
                shape = RoundedCornerShape(16.dp), border = BorderStroke(2.dp, c),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {
                Column(Modifier.fillMaxWidth().padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    ParkingBadge(44.dp, bg = c, fg = Color.White)
                    Spacer(Modifier.height(6.dp))
                    Text("Slot ${slotName(s.id)}", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text(if (occ) "Occupied" else "Available", color = c, fontWeight = FontWeight.SemiBold)
                    Text("₹${s.price}/hour", color = Gray, fontSize = 13.sp)
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { onBook(s.id) }, enabled = !occ, shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Green)
                    ) { Text(if (occ) "Occupied" else "Book Now") }
                }
            }
        }
    }
}

@Composable
fun BookingScreen(store: Store, slotId: Int, onSelect: (Int) -> Unit, onDone: (String) -> Unit) {
    var vehicle by rememberSaveable { mutableStateOf("") }
    var hours by rememberSaveable { mutableIntStateOf(1) }
    var error by remember { mutableStateOf("") }
    val slot = store.slots.first { it.id == slotId }
    val occ = store.isOccupied(slotId)

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Select Slot", fontWeight = FontWeight.Bold, color = BlueDark, fontSize = 16.sp)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            store.slots.filter { !store.isOccupied(it.id) }.forEach {
                FilterChip(selected = it.id == slotId, onClick = { onSelect(it.id) }, label = { Text(slotName(it.id)) })
            }
        }
        if (occ) Text("This slot is occupied. Please choose an available slot.", color = Red)

        OutlinedTextField(
            value = vehicle,
            onValueChange = { vehicle = it.filter { c -> c.isLetterOrDigit() || c == ' ' || c == '-' }.take(12) },
            label = { Text("Vehicle Number (e.g. MH12AB1234)") }, singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
            modifier = Modifier.fillMaxWidth()
        )

        Text("Duration", fontWeight = FontWeight.Bold, color = BlueDark, fontSize = 16.sp)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(1, 2, 3, 4, 6, 8, 12, 24).forEach {
                FilterChip(selected = hours == it, onClick = { hours = it }, label = { Text("$it hr") })
            }
        }

        InfoCard {
            Text("Booking Summary", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Line("Slot", slotName(slotId))
            Line("Rate", "₹${slot.price}/hour")
            Line("Duration", "$hours hour(s)")
            Line("Total Amount", "₹${slot.price * hours}", Blue)
        }
        if (error.isNotEmpty()) Text(error, color = Red)

        Button(
            onClick = {
                val v = vehicle.trim().uppercase()
                if (v.length < 4) error = "Please enter a valid vehicle number"
                else {
                    val b = store.book(slotId, v, hours)
                    if (b == null) error = "This slot is already occupied" else onDone(b.id)
                }
            },
            enabled = !occ, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(26.dp)
        ) { Text("Confirm Booking", fontSize = 16.sp) }
    }
}

@Composable
private fun Line(k: String, v: String, color: Color = Color.Unspecified) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(k, color = Gray)
        Text(v, fontWeight = FontWeight.SemiBold, color = color)
    }
}

@Composable
private fun BookingCard(b: Booking, actions: @Composable RowScope.() -> Unit = {}) {
    InfoCard {
        Line("Booking ID", b.id)
        Line("Parking Slot", slotName(b.slot))
        Line("Vehicle Number", b.vehicle)
        Line("Duration", "${b.hours} hour(s)")
        Line("Total Amount", "₹${b.amount}")
        Line("Status", b.status, statusColor(b.status))
        Line("Booked On", fmt(b.time))
        Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), content = actions)
    }
}

@Composable
fun ConfirmScreen(store: Store, id: String, onBookings: () -> Unit, onHome: () -> Unit) {
    val b = store.bookings.firstOrNull { it.id == id }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(Modifier.size(80.dp).clip(CircleShape).background(Green), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(48.dp))
        }
        Text("Booking Confirmed!", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Green)
        if (b != null) BookingCard(b)
        Button(onBookings, Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(26.dp)) { Text("View My Bookings") }
        OutlinedButton(onHome, Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(26.dp)) { Text("Back to Home") }
    }
}

@Composable
private fun Empty(msg: String) {
    Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
        Text(msg, color = Gray, textAlign = TextAlign.Center, fontSize = 16.sp)
    }
}

@Composable
fun MyBookingsScreen(store: Store) {
    val list = store.bookings.filter { it.status == "Active" }
    if (list.isEmpty()) { Empty("No active bookings.\nGo to Slots to book a parking spot."); return }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items(list, key = { it.id }) { b ->
            BookingCard(b) {
                Button(
                    { store.cancel(b.id) }, Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Red)
                ) { Text("Cancel") }
                Button({ store.checkOut(b.id) }, Modifier.weight(1f)) { Text("Check Out") }
            }
        }
    }
}

@Composable
fun HistoryScreen(store: Store) {
    val list = store.bookings.filter { it.status != "Active" }
    if (list.isEmpty()) { Empty("No parking history yet.\nCompleted and cancelled bookings appear here."); return }
    val spent = list.filter { it.status == "Completed" }.sumOf { it.amount }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { InfoCard { Line("Total Spent (Completed)", "₹$spent", Blue) } }
        items(list, key = { it.id }) { BookingCard(it) }
    }
}

@Composable
fun ProfileScreen(store: Store, onAbout: () -> Unit) {
    var name by rememberSaveable { mutableStateOf(store.name) }
    var email by rememberSaveable { mutableStateOf(store.email) }
    var phone by rememberSaveable { mutableStateOf(store.phone) }
    var saved by remember { mutableStateOf(false) }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ParkingBadge(84.dp, bg = Blue, fg = Color.White)
        Text("${store.bookings.size} total bookings", color = Gray)
        OutlinedTextField(name, { name = it; saved = false }, label = { Text("Full Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(email, { email = it; saved = false }, label = { Text("Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(phone, { phone = it.filter(Char::isDigit).take(15); saved = false }, label = { Text("Phone") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Button(
            { store.saveProfile(name.trim().ifEmpty { "Guest User" }, email.trim(), phone); saved = true },
            Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(26.dp)
        ) { Text("Save Profile") }
        if (saved) Text("Profile saved ✓", color = Green, fontWeight = FontWeight.SemiBold)
        OutlinedButton(onAbout, Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(26.dp)) { Text("About Us") }
    }
}

@Composable
fun AboutScreen() {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ParkingBadge(90.dp, bg = Blue, fg = Color.White)
        Text("Smart Parking Management System", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = BlueDark, textAlign = TextAlign.Center)
        Text("Version 1.0", color = Gray)
        InfoCard {
            Text(
                "A smart-city parking app to view parking slot availability, book a slot, " +
                    "calculate the parking fee, manage bookings and see parking history.",
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(Modifier.height(10.dp))
            Text(
                "Demo notice: parking data is demo data stored on your device. " +
                    "Live sensor-based parking detection is not implemented. " +
                    "No server or paid API is used.",
                color = Gray, fontSize = 13.sp
            )
        }
    }
}
