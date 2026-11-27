package com.smartparking.app

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject

data class Slot(val id: Int, val price: Int)

data class Booking(
    val id: String, val slot: Int, val vehicle: String,
    val hours: Int, val amount: Int, val status: String, val time: Long
)

/** Local storage (SharedPreferences). Slot data is DEMO data - no live sensors. */
class Store(context: Context) {
    private val prefs = context.getSharedPreferences("smart_parking", Context.MODE_PRIVATE)

    val slots: List<Slot> = (1..12).map { Slot(it, 20 + (it % 3) * 10) }
    private val demoOccupied = setOf(2, 5, 8, 11)

    val bookings = mutableStateListOf<Booking>()
    var name by mutableStateOf(prefs.getString("name", "Guest User") ?: "Guest User")
    var email by mutableStateOf(prefs.getString("email", "") ?: "")
    var phone by mutableStateOf(prefs.getString("phone", "") ?: "")

    init {
        val arr = JSONArray(prefs.getString("bookings", "[]") ?: "[]")
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            bookings.add(
                Booking(
                    o.getString("id"), o.getInt("slot"), o.getString("vehicle"),
                    o.getInt("hours"), o.getInt("amount"), o.getString("status"), o.getLong("time")
                )
            )
        }
    }

    fun isOccupied(slotId: Int): Boolean =
        slotId in demoOccupied || bookings.any { it.slot == slotId && it.status == "Active" }

    fun book(slotId: Int, vehicle: String, hours: Int): Booking? {
        if (isOccupied(slotId)) return null
        val n = prefs.getInt("counter", 1000) + 1
        prefs.edit().putInt("counter", n).apply()
        val price = slots.first { it.id == slotId }.price
        val b = Booking("BK$n", slotId, vehicle, hours, price * hours, "Active", System.currentTimeMillis())
        bookings.add(0, b)
        save()
        return b
    }

    fun cancel(id: String) = setStatus(id, "Cancelled")
    fun checkOut(id: String) = setStatus(id, "Completed")

    private fun setStatus(id: String, status: String) {
        val i = bookings.indexOfFirst { it.id == id }
        if (i >= 0) {
            bookings[i] = bookings[i].copy(status = status)
            save()
        }
    }

    fun saveProfile(n: String, e: String, p: String) {
        name = n; email = e; phone = p
        prefs.edit().putString("name", n).putString("email", e).putString("phone", p).apply()
    }

    private fun save() {
        val arr = JSONArray()
        bookings.forEach {
            arr.put(
                JSONObject().put("id", it.id).put("slot", it.slot).put("vehicle", it.vehicle)
                    .put("hours", it.hours).put("amount", it.amount)
                    .put("status", it.status).put("time", it.time)
            )
        }
        prefs.edit().putString("bookings", arr.toString()).apply()
    }
}
