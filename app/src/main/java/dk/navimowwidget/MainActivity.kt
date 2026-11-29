package dk.navimowwidget

import android.app.Activity
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.view.ViewGroup
import android.widget.*

class MainActivity : Activity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val p = getSharedPreferences("cfg", MODE_PRIVATE)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.BLACK)
            setPadding(40, 80, 40, 40)
        }
        fun title(t: String) = TextView(this).apply { text = t; textSize = 32f; setTextColor(Color.YELLOW) }
        fun label(t: String) = TextView(this).apply {
            text = t; textSize = 24f; setTextColor(Color.YELLOW); setPadding(0, 40, 0, 8)
        }
        fun bigButton(t: String) = Button(this).apply {
            text = t; textSize = 28f; setTextColor(Color.BLACK); setBackgroundColor(Color.YELLOW)
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 190).apply { topMargin = 30 }
        }
        fun readyText(): String {
            val d = Nv.devices(p)
            return if (d.isEmpty()) "Ikke logget ind endnu. Tryk VEJLEDNING, hvis du er i tvivl."
            else "Klar. Klippere: " + d.joinToString(", ") { it.name } +
                "\n\nTilføj widget: hold fingeren på hjemmeskærmen, vælg Widgets og derefter Navimow."
        }
        val status = TextView(this).apply {
            textSize = 24f; setTextColor(Color.WHITE); setPadding(0, 40, 0, 0); text = readyText()
        }
        fun say(t: String) = runOnUiThread { status.text = t }

        val help = bigButton("VEJLEDNING")
        help.setOnClickListener { startActivity(Intent(this, HelpActivity::class.java)) }

        val open = bigButton("1. ÅBN NAVIMOW LOGIN")
        open.setOnClickListener {
            try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(Nv.LOGIN_URL))) }
            catch (e: Exception) { say("Kunne ikke åbne browseren") }
        }

        val pasted = EditText(this).apply {
            hint = "Adressen fra browseren"; textSize = 22f
            setTextColor(Color.WHITE); setHintTextColor(Color.LTGRAY)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
            setSingleLine(true)
        }
        val paste = bigButton("INDSÆT FRA UDKLIPSHOLDER")
        paste.setOnClickListener {
            val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val t = cm.primaryClip?.getItemAt(0)?.coerceToText(this)?.toString() ?: ""
            if (t.isEmpty()) say("Udklipsholderen er tom. Kopiér adressen fra browseren først.")
            else { pasted.setText(t); say("Adressen er indsat. Tryk 2. LOG IND.") }
        }
        val login = bigButton("2. LOG IND")
        login.setOnClickListener {
            val t = pasted.text.toString()
            if (t.isBlank()) { say("Indsæt adressen fra browseren først."); return@setOnClickListener }
            say("Logger ind...")
            Thread {
                try { Nv.login(p, t); say(readyText()) }
                catch (ex: Exception) { say("Fejl: " + (ex.message ?: "ukendt")) }
            }.start()
        }
        val fb = bigButton("")
        fun fbText() { fb.text = "LYD OG VIBRATION: " + if (p.getBoolean("fb", true)) "TIL" else "FRA" }
        fbText()
        fb.setOnClickListener { p.edit().putBoolean("fb", !p.getBoolean("fb", true)).apply(); fbText() }

        root.addView(title("Navimow"))
        root.addView(help)
        root.addView(label("Log ind"))
        root.addView(open)
        root.addView(pasted)
        root.addView(paste)
        root.addView(login)
        root.addView(fb)
        root.addView(status)
        setContentView(ScrollView(this).apply { setBackgroundColor(Color.BLACK); addView(root) })
    }
}
