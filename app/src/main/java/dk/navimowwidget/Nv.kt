package dk.navimowwidget

import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.UUID

/** Klient til Segway Navimows officielle OpenAPI (samme som Segways Home Assistant-integration). */
object Nv {
    const val LOGIN_URL = "https://navimow-h5-fra.willand.com/smartHome/login?channel=homeassistant" +
        "&client_id=homeassistant&response_type=code&redirect_uri=http%3A%2F%2Flocalhost%3A1%2Fcallback"
    private const val API = "https://navimow-fra.ninebot.com"
    private const val CLIENT_ID = "homeassistant"
    private const val CLIENT_SECRET = "57056e15-722e-42be-bbaa-b0cbfb208a52"
    private const val REDIRECT = "http://localhost:1/callback"

    class Dev(val id: String, val name: String)

    private fun enc(s: String) = URLEncoder.encode(s, "UTF-8")

    private fun http(method: String, url: String, headers: Map<String, String>, body: String?, ctype: String): JSONObject {
        val c = URL(url).openConnection() as HttpURLConnection
        c.requestMethod = method
        c.connectTimeout = 10000
        c.readTimeout = 15000
        headers.forEach { (k, v) -> c.setRequestProperty(k, v) }
        if (body != null) {
            c.doOutput = true
            c.setRequestProperty("Content-Type", ctype)
            c.outputStream.use { it.write(body.toByteArray()) }
        }
        val code = c.responseCode
        val stream = if (code in 200..299) c.inputStream else (c.errorStream ?: c.inputStream)
        val text = stream.bufferedReader().use { it.readText() }
        c.disconnect()
        if (code == 401 || code == 403) throw Exception("HTTP $code")
        return try { JSONObject(text) } catch (e: Exception) { throw Exception("Uventet svar fra Navimow ($code)") }
    }

    /** Finder koden i en indsat adresse (eller bruger teksten som den er). */
    fun extractCode(input: String): String {
        val t = input.trim()
        val m = Regex("[?&]code=([^&#\\s]+)").find(t)
        return m?.groupValues?.get(1) ?: t
    }

    private fun saveToken(p: SharedPreferences, j: JSONObject) {
        val access = j.optString("access_token", "")
        if (access.isEmpty()) throw Exception("Intet adgangsbevis i svaret")
        val exp = j.optLong("expires_in", 1800L)
        val e = p.edit().putString("access", access)
            .putLong("expires_at", System.currentTimeMillis() + exp * 1000)
        val r = j.optString("refresh_token", "")
        if (r.isNotEmpty()) e.putString("refresh", r)
        e.apply()
    }

    private fun tokenCall(form: String): JSONObject =
        http("POST", "$API/openapi/oauth/getAccessToken", emptyMap(), form, "application/x-www-form-urlencoded")

    /** Trin 2 i login: byt koden fra adressen til adgangsbevis og find klippere. */
    fun login(p: SharedPreferences, pasted: String): String {
        val code = extractCode(pasted)
        if (code.isEmpty()) throw Exception("Indsæt adressen fra browseren først")
        val form = "grant_type=authorization_code&code=${enc(code)}&client_id=$CLIENT_ID" +
            "&client_secret=$CLIENT_SECRET&redirect_uri=${enc(REDIRECT)}"
        val r = tokenCall(form)
        if (r.optString("access_token", "").isEmpty()) {
            throw Exception("Koden blev afvist. Den virker kun én gang og kort tid. Start forfra med trin 1")
        }
        saveToken(p, r)
        val list = fetchDevices(p)
        if (list.isEmpty()) throw Exception("Ingen klippere fundet på kontoen")
        return list.joinToString(", ") { it.name }
    }

    private fun refresh(p: SharedPreferences) {
        val rt = p.getString("refresh", "") ?: ""
        if (rt.isEmpty()) throw Exception("Log ind igen i appen (se vejledningen)")
        val r = tokenCall("grant_type=refresh_token&refresh_token=${enc(rt)}&client_id=$CLIENT_ID&client_secret=$CLIENT_SECRET")
        if (r.optString("access_token", "").isEmpty()) throw Exception("Log ind igen i appen (se vejledningen)")
        saveToken(p, r)
    }

    private fun ensureToken(p: SharedPreferences): String {
        val at = p.getString("access", "") ?: ""
        if (at.isEmpty()) throw Exception("Åbn appen og log ind først")
        if (System.currentTimeMillis() > p.getLong("expires_at", 0) - 120000) refresh(p)
        return p.getString("access", "") ?: ""
    }

    private fun call(p: SharedPreferences, method: String, path: String, body: JSONObject?): JSONObject {
        fun once(): JSONObject {
            val tok = ensureToken(p)
            return http(
                method, API + path,
                mapOf("Authorization" to "Bearer $tok", "requestId" to UUID.randomUUID().toString()),
                body?.toString(), "application/json"
            )
        }
        return try { once() } catch (e: Exception) {
            if (e.message?.startsWith("HTTP 40") == true) { refresh(p); once() } else throw e
        }
    }

    fun fetchDevices(p: SharedPreferences): List<Dev> {
        val r = call(p, "GET", "/openapi/smarthome/authList", null)
        if (r.optInt("code") != 1) throw Exception("Kunne ikke hente klippere: " + r.optString("desc"))
        val arr = r.optJSONObject("data")?.optJSONObject("payload")?.optJSONArray("devices") ?: JSONArray()
        val out = ArrayList<Dev>()
        val store = JSONArray()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val id = o.optString("id", "")
            if (id.isEmpty()) continue
            val name = o.optString("name", "").ifEmpty { o.optString("model", "Navimow") }
            out.add(Dev(id, name))
            store.put(JSONObject().put("id", id).put("name", name))
        }
        p.edit().putString("devices", store.toString()).apply()
        return out
    }

    fun devices(p: SharedPreferences): List<Dev> {
        val out = ArrayList<Dev>()
        try {
            val a = JSONArray(p.getString("devices", "[]"))
            for (i in 0 until a.length()) out.add(Dev(a.getJSONObject(i).getString("id"), a.getJSONObject(i).getString("name")))
        } catch (_: Exception) {}
        return out
    }

    private val STATES = mapOf(
        "isRunning" to "Klipper", "isDocked" to "I ladestationen", "isIdle" to "Venter",
        "isPaused" to "På pause", "isDocking" to "Kører hjem", "isMapping" to "Kortlægger",
        "isLifted" to "Løftet op (fejl)", "Error" to "Fejl", "Offline" to "Offline",
        "inSoftwareUpdate" to "Opdaterer software", "Self-Checking" to "Selvtest"
    )

    private fun status(p: SharedPreferences, id: String): String {
        val r = call(p, "POST", "/openapi/smarthome/getVehicleStatus",
            JSONObject().put("devices", JSONArray().put(JSONObject().put("id", id))))
        if (r.optInt("code") != 1) return "Fejl: " + r.optString("desc")
        val d = r.optJSONObject("data")?.optJSONObject("payload")?.optJSONArray("devices")?.optJSONObject(0)
            ?: return "Ingen status"
        val st = d.optString("vehicleState", d.optString("status", ""))
        var bat = ""
        val cap = d.opt("capacityRemaining")
        if (cap is JSONArray && cap.length() > 0) bat = cap.optJSONObject(0)?.opt("rawValue")?.toString() ?: ""
        else if (cap != null && cap != JSONObject.NULL) bat = cap.toString()
        val navn = STATES[st] ?: st.ifEmpty { "ukendt" }
        return navn + if (bat.isNotEmpty()) ", batteri $bat%" else ""
    }

    /** Kør en kommando: start, pause, resume, stop, dock eller status. */
    fun run(p: SharedPreferences, id: String, cmd: String): String {
        if (id.isEmpty()) return "Åbn appen og log ind først"
        if (cmd == "status") return status(p, id)
        val ex = JSONObject()
        when (cmd) {
            "start" -> ex.put("command", "action.devices.commands.StartStop").put("params", JSONObject().put("on", true))
            "stop" -> ex.put("command", "action.devices.commands.StartStop").put("params", JSONObject().put("on", false))
            "pause" -> ex.put("command", "action.devices.commands.PauseUnpause").put("params", JSONObject().put("on", false))
            "resume" -> ex.put("command", "action.devices.commands.PauseUnpause").put("params", JSONObject().put("on", true))
            "dock" -> ex.put("command", "action.devices.commands.Dock")
            else -> return "Ukendt kommando"
        }
        val body = JSONObject().put("commands", JSONArray().put(
            JSONObject().put("devices", JSONArray().put(JSONObject().put("id", id))).put("execution", ex)))
        val r = call(p, "POST", "/openapi/smarthome/sendCommands", body)
        if (r.optInt("code") != 1) return "Fejl: " + r.optString("desc")
        val cmds = r.optJSONObject("data")?.optJSONObject("payload")?.optJSONArray("commands") ?: JSONArray()
        for (i in 0 until cmds.length()) {
            val c = cmds.getJSONObject(i)
            if (c.optString("status") == "ERROR") {
                val ec = c.optString("errorCode", "fejl")
                if (ec == "alreadyInState") return "OK (allerede sådan)"
                return "Fejl: $ec"
            }
        }
        return "OK"
    }
}
