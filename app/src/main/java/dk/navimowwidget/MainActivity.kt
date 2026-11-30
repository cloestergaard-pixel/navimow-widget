package dk.navimowwidget

import android.app.Activity
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.text.InputType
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
        fun readyText(): String {
            val d = Nv.devices(p)
            return if (d.isEmpty()) "Ikke logget ind endnu. Tryk VEJLEDNING, hvis du er i tvivl."
            else "Klar. Klippere: " + d.joinToString(", ") { it.name } +
                "\n\nTilføj widget: hold fingeren på hjemmeskærmen, vælg Widgets og derefter Navimow."
        }
        val status = Ui.body(this, readyText())
        fun say(t: String) = runOnUiThread { status.text = t }

        val help = Ui.button(this, "VEJLEDNING")
        help.setOnClickListener { Fb.tap(this); startActivity(Intent(this, HelpActivity::class.java)) }

        val open = Ui.button(this, "1. ÅBN NAVIMOW LOGIN")
        open.setOnClickListener {
            Fb.tap(this)
            try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(Nv.LOGIN_URL))) }
            catch (e: Exception) { say("Kunne ikke åbne browseren") }
        }

        val pasted = Ui.input(this, "Adressen fra browseren", InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI)
        val paste = Ui.button(this, "INDSÆT FRA UDKLIPSHOLDER")
        paste.setOnClickListener {
            Fb.tap(this)
            val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val t = cm.primaryClip?.getItemAt(0)?.coerceToText(this)?.toString() ?: ""
            if (t.isEmpty()) say("Udklipsholderen er tom. Kopiér adressen fra browseren først.")
            else { pasted.setText(t); say("Adressen er indsat. Tryk 2. LOG IND.") }
        }
        val login = Ui.button(this, "2. LOG IND")
        login.setOnClickListener {
            Fb.tap(this)
            val t = pasted.text.toString()
            if (t.isBlank()) { say("Indsæt adressen fra browseren først."); return@setOnClickListener }
            say("Logger ind...")
            Thread {
                try { Nv.login(p, t); say(readyText()) }
                catch (ex: Exception) { say("Fejl: " + (ex.message ?: "ukendt")) }
            }.start()
        }
        val test = Ui.button(this, "TEST VIBRATION")
        test.setOnClickListener { say(Fb.test(this)) }
        val fb = Ui.button(this, "")
        fun fbUpdate() {
            val on = p.getBoolean("fb", true)
            fb.text = if (on) "LYD OG VIBRATION: TIL" else "LYD OG VIBRATION: FRA"
            fb.setBackgroundColor(if (on) Ui.GREEN else Ui.RED)
        }
        fbUpdate()
        fb.setOnClickListener {
            p.edit().putBoolean("fb", !p.getBoolean("fb", true)).apply()
            fbUpdate()
            Fb.tap(this)
        }

        root.addView(Ui.title(this, "Navimow"))
        root.addView(help)
        root.addView(Ui.label(this, "Log ind"))
        root.addView(open)
        root.addView(pasted)
        root.addView(paste)
        root.addView(login)
        root.addView(test)
        root.addView(fb)
        root.addView(status)
        setContentView(ScrollView(this).apply { setBackgroundColor(Color.BLACK); addView(root) })
    }
}
