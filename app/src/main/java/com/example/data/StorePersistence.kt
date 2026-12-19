package com.example.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

data class PersistedStoreSnapshot(
    val cartQuantities: Map<String, Int> = emptyMap(),
    val appliedCouponCode: String? = null,
    val rageMeter: Int = 8,
    val secretUnlocked: Boolean = false
)

class StorePersistence(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("inconvenience_store_prefs", Context.MODE_PRIVATE)

    fun load(): PersistedStoreSnapshot {
        val raw = prefs.getString(KEY_SNAPSHOT, null) ?: return PersistedStoreSnapshot()
        return runCatching {
            val json = JSONObject(raw)
            val quantities = mutableMapOf<String, Int>()
            val arr = json.optJSONArray("cart") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val id = obj.optString("id")
                val qty = obj.optInt("qty", 0)
                if (id.isNotBlank() && qty > 0) {
                    quantities[id] = qty
                }
            }
            val coupon = json.optString("coupon").takeIf { it.isNotBlank() }
            val rage = json.optInt("rage", 8).coerceIn(0, 100)
            val secret = json.optBoolean("secret", false)
            PersistedStoreSnapshot(
                cartQuantities = quantities,
                appliedCouponCode = coupon,
                rageMeter = rage,
                secretUnlocked = secret
            )
        }.getOrDefault(PersistedStoreSnapshot())
    }

    fun save(snapshot: PersistedStoreSnapshot) {
        val arr = JSONArray()
        snapshot.cartQuantities.forEach { (id, qty) ->
            if (qty > 0) {
                arr.put(JSONObject().put("id", id).put("qty", qty))
            }
        }
        val json = JSONObject()
            .put("cart", arr)
            .put("coupon", snapshot.appliedCouponCode ?: "")
            .put("rage", snapshot.rageMeter)
            .put("secret", snapshot.secretUnlocked)
        prefs.edit().putString(KEY_SNAPSHOT, json.toString()).apply()
    }

    fun clear() {
        prefs.edit().remove(KEY_SNAPSHOT).apply()
    }

    private companion object {
        const val KEY_SNAPSHOT = "store_snapshot_v1"
    }
}
