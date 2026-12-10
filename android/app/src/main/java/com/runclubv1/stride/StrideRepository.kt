package com.runclubv1.stride

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant
import java.util.UUID

class StrideRepository(context: Context) {
    private val preferences: SharedPreferences =
        context.getSharedPreferences("stride-native-v1", Context.MODE_PRIVATE)
    private val runnerToken: String = preferences.getString(KEY_TOKEN, null)
        ?: UUID.randomUUID().toString().also { preferences.edit().putString(KEY_TOKEN, it).apply() }

    private val supabase = SupabaseRest(runnerToken)

    fun runnerToken(): String = runnerToken

    fun loadThemeMode(): StrideThemeMode =
        if (preferences.getString(KEY_THEME_MODE, null) == StrideThemeMode.NIGHT.name) {
            StrideThemeMode.NIGHT
        } else {
            StrideThemeMode.DAY
        }

    fun saveThemeMode(themeMode: StrideThemeMode) {
        preferences.edit().putString(KEY_THEME_MODE, themeMode.name).apply()
    }

    fun loadPassport(): RunnerPassport? = preferences.getString(KEY_PASSPORT, null)?.let {
        parsePassport(JSONObject(it))
    }

    fun savePassport(passport: RunnerPassport) {
        preferences.edit().putString(KEY_PASSPORT, passport.toJson().toString()).apply()
    }

    fun loadBookings(): Set<String> = preferences.getString(KEY_BOOKINGS, null)
        ?.let(::JSONArray)
        ?.toStringList()
        ?.toSet()
        ?: emptySet()

    fun saveBookings(bookings: Set<String>) {
        preferences.edit().putString(KEY_BOOKINGS, JSONArray(bookings.toList()).toString()).apply()
    }

    fun loadRuns(): List<LoggedRun> = preferences.getString(KEY_RUNS, null)
        ?.let(::JSONArray)
        ?.toRunList()
        ?: emptyList()

    fun saveRuns(runs: List<LoggedRun>) {
        preferences.edit().putString(KEY_RUNS, runs.toRunJsonArray().toString()).apply()
    }

    suspend fun upsertPassport(passport: RunnerPassport) {
        if (!supabase.configured) return
        supabase.request(
            method = "POST",
            resource = "passports?on_conflict=runner_token",
            body = passport.toJson().toString(),
            prefer = "resolution=merge-duplicates,return=minimal",
        )
    }

    suspend fun fetchBookings(): Set<String> {
        if (!supabase.configured) return emptySet()
        val rows = supabase.request(
            method = "GET",
            resource = "bookings?select=event_id&runner_token=eq.$runnerToken",
        ).toJSONArray()
        return buildSet {
            for (index in 0 until rows.length()) {
                add(rows.getJSONObject(index).getString("event_id"))
            }
        }
    }

    suspend fun upsertBooking(eventId: String) {
        if (!supabase.configured) return
        val body = JSONObject()
            .put("runner_token", runnerToken)
            .put("event_id", eventId)
        supabase.request(
            method = "POST",
            resource = "bookings?on_conflict=runner_token,event_id",
            body = body.toString(),
            prefer = "resolution=merge-duplicates,return=minimal",
        )
    }

    suspend fun deleteBooking(eventId: String) {
        if (!supabase.configured) return
        supabase.request(
            method = "DELETE",
            resource = "bookings?runner_token=eq.$runnerToken&event_id=eq.$eventId",
            prefer = "return=minimal",
        )
    }

    suspend fun fetchRuns(): List<LoggedRun> {
        if (!supabase.configured) return emptyList()
        val rows = supabase.request(
            method = "GET",
            resource = "logged_runs?select=event_id,club_id,distance_km,duration_seconds,run_date&runner_token=eq.$runnerToken",
        ).toJSONArray()
        return buildList {
            for (index in 0 until rows.length()) {
                val row = rows.getJSONObject(index)
                add(
                    LoggedRun(
                        eventId = row.optStringOrNull("event_id"),
                        clubId = row.optStringOrNull("club_id"),
                        distanceKm = row.getDouble("distance_km"),
                        durationSeconds = row.getInt("duration_seconds"),
                        runDate = row.getString("run_date"),
                    ),
                )
            }
        }
    }

    suspend fun insertRun(run: LoggedRun) {
        if (!supabase.configured) return
        val body = JSONObject()
            .put("runner_token", runnerToken)
            .put("event_id", run.eventId ?: JSONObject.NULL)
            .put("club_id", run.clubId ?: JSONObject.NULL)
            .put("source", "manual")
            .put("distance_km", run.distanceKm)
            .put("duration_seconds", run.durationSeconds)
            .put("run_date", run.runDate)
        supabase.request("POST", "logged_runs", body.toString(), "return=minimal")
    }

    suspend fun recordHandleShare(clubId: String, channel: String) {
        if (!supabase.configured) return
        val body = JSONObject()
            .put("runner_token", runnerToken)
            .put("club_id", clubId)
            .put("channel", channel)
        supabase.request("POST", "handle_shares", body.toString(), "return=minimal")
    }

    suspend fun fetchClubStats(clubId: String): List<Double>? {
        if (!supabase.configured) return null
        val rows = supabase.request(
            method = "POST",
            resource = "rpc/club_stats",
            body = JSONObject().put("p_club_id", clubId).toString(),
        ).toJSONArray()
        val row = rows.optJSONObject(0) ?: return null
        return listOf("strength", "vibe", "cooldown", "chemistry", "access")
            .map { row.optDouble(it, 0.0) }
    }

    private fun RunnerPassport.toJson(): JSONObject = JSONObject()
        .put("runner_token", runnerToken)
        .put("full_name", fullName)
        .put("dob", dob)
        .put("email", email)
        .put("whatsapp", whatsapp)
        .put("familiarity", familiarity)
        .put("distance_goal", distanceGoal)
        .put("looking_for", lookingFor.toJsonArray())
        .put("pincode", pincode)
        .put("radius_km", radiusKm)
        .put("active_days", activeDays.toJsonArray())
        .put("active_slots", activeSlots.toJsonArray())
        .put("referrals", referrals.toJsonArray())
        .put("invite_code", inviteCode)
        .put("created_at", createdAt)

    private fun parsePassport(json: JSONObject) = RunnerPassport(
        runnerToken = json.getString("runner_token"),
        fullName = json.getString("full_name"),
        dob = json.getString("dob"),
        email = json.getString("email"),
        whatsapp = json.getString("whatsapp"),
        familiarity = json.getString("familiarity"),
        distanceGoal = json.getString("distance_goal"),
        lookingFor = json.getJSONArray("looking_for").toStringList(),
        pincode = json.getString("pincode"),
        radiusKm = json.getInt("radius_km"),
        activeDays = json.getJSONArray("active_days").toStringList(),
        activeSlots = json.getJSONArray("active_slots").toStringList(),
        referrals = json.getJSONArray("referrals").toStringList(),
        inviteCode = json.optString("invite_code"),
        createdAt = json.optString("created_at", Instant.now().toString()),
    )

    private fun List<String>.toJsonArray() = JSONArray().also { json ->
        forEach(json::put)
    }

    private fun String.toJSONArray() = JSONArray(this)

    private fun JSONArray.toStringList() = buildList {
        for (index in 0 until length()) add(getString(index))
    }

    private fun List<LoggedRun>.toRunJsonArray() = JSONArray().also { rows ->
        forEach { run ->
            rows.put(
                JSONObject()
                    .put("event_id", run.eventId ?: JSONObject.NULL)
                    .put("club_id", run.clubId ?: JSONObject.NULL)
                    .put("distance_km", run.distanceKm)
                    .put("duration_seconds", run.durationSeconds)
                    .put("run_date", run.runDate),
            )
        }
    }

    private fun JSONArray.toRunList() = buildList {
        for (index in 0 until length()) {
            val row = getJSONObject(index)
            add(
                LoggedRun(
                    eventId = row.optStringOrNull("event_id"),
                    clubId = row.optStringOrNull("club_id"),
                    distanceKm = row.getDouble("distance_km"),
                    durationSeconds = row.getInt("duration_seconds"),
                    runDate = row.getString("run_date"),
                ),
            )
        }
    }

    private fun JSONObject.optStringOrNull(name: String): String? =
        if (isNull(name)) null else optString(name).takeIf(String::isNotBlank)

    private class SupabaseRest(private val runnerToken: String) {
        private val baseUrl = BuildConfig.SUPABASE_URL.trimEnd('/')
        private val publishableKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY
        val configured: Boolean
            get() = baseUrl.isNotBlank() && publishableKey.isNotBlank()

        suspend fun request(
            method: String,
            resource: String,
            body: String? = null,
            prefer: String? = null,
        ): String = withContext(Dispatchers.IO) {
            if (!configured) throw IOException("Supabase is not configured.")
            val connection = URL("$baseUrl/rest/v1/$resource").openConnection() as HttpURLConnection
            try {
                connection.requestMethod = method
                connection.connectTimeout = 15_000
                connection.readTimeout = 15_000
                connection.setRequestProperty("apikey", publishableKey)
                connection.setRequestProperty("Authorization", "Bearer $publishableKey")
                connection.setRequestProperty("x-runner-token", runnerToken)
                connection.setRequestProperty("Accept", "application/json")
                prefer?.let { connection.setRequestProperty("Prefer", it) }
                if (body != null) {
                    connection.doOutput = true
                    connection.setRequestProperty("Content-Type", "application/json")
                    connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
                }

                val responseCode = connection.responseCode
                val response = if (responseCode in 200..299) {
                    connection.inputStream.bufferedReader().use { it.readText() }
                } else {
                    connection.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                }
                if (responseCode !in 200..299) {
                    throw IOException("Supabase request failed ($responseCode): $response")
                }
                response
            } finally {
                connection.disconnect()
            }
        }

    }

    companion object {
        private const val KEY_TOKEN = "runner_token"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_PASSPORT = "passport"
        private const val KEY_BOOKINGS = "bookings"
        private const val KEY_RUNS = "logged_runs"
    }
}
