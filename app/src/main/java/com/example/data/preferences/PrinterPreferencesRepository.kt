package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.PrinterSettings
import com.example.model.TransportType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.printerDataStore: DataStore<Preferences> by preferencesDataStore(name = "printer_settings")

class PrinterPreferencesRepository(private val context: Context) {
    private object Keys {
        val PREFERRED_ADDRESS = stringPreferencesKey("preferred_address")
        val PREFERRED_NAME = stringPreferencesKey("preferred_name")
        val DENSITY = intPreferencesKey("print_density")
        val GAP_MM = intPreferencesKey("gap_mm")
        val FEED_OFFSET_MM = intPreferencesKey("feed_offset_mm")
        val TRANSPORT_PREFERENCE = stringPreferencesKey("transport_preference")
    }

    val settings: Flow<PrinterSettings> = context.printerDataStore.data.map { prefs ->
        PrinterSettings(
            preferredAddress = prefs[Keys.PREFERRED_ADDRESS],
            preferredName = prefs[Keys.PREFERRED_NAME],
            density = prefs[Keys.DENSITY] ?: 8,
            gapMm = prefs[Keys.GAP_MM] ?: 5,
            feedOffsetMm = prefs[Keys.FEED_OFFSET_MM] ?: 0,
            transportPreference = prefs[Keys.TRANSPORT_PREFERENCE]?.let {
                runCatching { TransportType.valueOf(it) }.getOrNull()
            } ?: TransportType.AUTO
        )
    }

    suspend fun setPreferredPrinter(address: String?, name: String?) {
        context.printerDataStore.edit { prefs ->
            if (address.isNullOrBlank()) {
                prefs.remove(Keys.PREFERRED_ADDRESS)
                prefs.remove(Keys.PREFERRED_NAME)
            } else {
                prefs[Keys.PREFERRED_ADDRESS] = address
                prefs[Keys.PREFERRED_NAME] = name ?: "Nelko P21"
            }
        }
    }

    suspend fun updateDensity(density: Int) {
        context.printerDataStore.edit { prefs ->
            prefs[Keys.DENSITY] = density.coerceIn(1, 15)
        }
    }

    suspend fun updateGapMm(gapMm: Int) {
        context.printerDataStore.edit { prefs ->
            prefs[Keys.GAP_MM] = gapMm.coerceIn(1, 10)
        }
    }

    suspend fun updateFeedOffsetMm(offsetMm: Int) {
        context.printerDataStore.edit { prefs ->
            prefs[Keys.FEED_OFFSET_MM] = offsetMm.coerceIn(-4, 4)
        }
    }

    suspend fun updateTransportPreference(transport: TransportType) {
        context.printerDataStore.edit { prefs ->
            prefs[Keys.TRANSPORT_PREFERENCE] = transport.name
        }
    }
}
