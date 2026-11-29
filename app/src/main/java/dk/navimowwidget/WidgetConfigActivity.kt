package dk.navimowwidget

import android.app.Activity
import android.app.AlertDialog
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.*

class WidgetConfigActivity : Activity() {
    private var widgetId = AppWidgetManager.INVALID_APPWIDGET_ID
    private lateinit var p: SharedPreferences
    private var devs: List<Nv.Dev> = emptyList()
    private var devIdx = 0
    private var count = 4
    private var slots: MutableList<Cfg.Slot> = Cfg.defaults().toMutableList()
    private lateinit var root: LinearLayout

    private val options = listOf(
        Cfg.Slot("START", "cmd", "start"), Cfg.Slot("PAUSE", "cmd", "pause"),
        Cfg.Slot("FORTSÆT", "cmd", "resume"), Cfg.Slot("STOP", "cmd", "stop"),
        Cfg.Slot("HJEM", "cmd", "dock"), Cfg.Slot("STATUS", "cmd", "status")
    )

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        widgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
        setResult(RESULT_CANCELED, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId))
        p = getSharedPreferences("cfg", MODE_PRIVATE)
        devs = Nv.devices(p)
        val old = Cfg.load(p, widgetId)
        if (old != null) {
            devIdx = devs.indexOfFirst { it.id == old.duid }.coerceAtLeast(0)
            count = old.slots.size.coerceIn(1, 6)
            val l = Cfg.defaults().toMutableList()
            old.slots.forEachIndexed { i, s -> if (i < 6) l[i] = s }
            slots = l
        }
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.BLACK)
            setPadding(40, 80, 40, 40)
        }
        setContentView(ScrollView(this).apply { setBackgroundColor(Color.BLACK); addView(root) })
        build()
    }

    private fun pick(title: String, items: List<String>, onPick: (Int) -> Unit) {
        val adapter = object : ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, items) {
            override fun getView(pos: Int, cv: View?, parent: ViewGroup): View {
                val v = super.getView(pos, cv, parent) as TextView
                v.textSize = 26f
                v.setPadding(30, 30, 30, 30)
                return v
            }
        }
        AlertDialog.Builder(this).setTitle(title).setAdapter(adapter) { _, w -> onPick(w) }.show()
    }

    private fun label(t: String) = TextView(this).apply {
        text = t; textSize = 24f; setTextColor(Color.YELLOW); setPadding(0, 36, 0, 8)
    }

    private fun choice(t: String, onClick: () -> Unit) = Button(this).apply {
        text = t; textSize = 26f; setTextColor(Color.BLACK); setBackgroundColor(Color.YELLOW)
        layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 180)
        setOnClickListener { onClick() }
    }

    private fun build() {
        root.removeAllViews()
        root.addView(TextView(this).apply { text = "Indstil widget"; textSize = 32f; setTextColor(Color.YELLOW) })
        if (devs.isEmpty()) {
            root.addView(TextView(this).apply {
                text = "Ingen klippere. Åbn appen Navimow, og følg vejledningen for at logge ind."
                textSize = 26f; setTextColor(Color.WHITE); setPadding(0, 40, 0, 40)
            })
            root.addView(choice("LUK") { finish() })
            return
        }
        root.addView(label("Klipper"))
        root.addView(choice(devs[devIdx].name) {
            pick("Vælg klipper", devs.map { it.name }) { i -> devIdx = i; build() }
        })
        root.addView(label("Antal knapper"))
        root.addView(choice("$count") {
            pick("Antal knapper", (1..6).map { it.toString() }) { i -> count = i + 1; build() }
        })
        for (i in 0 until count) {
            root.addView(label("Knap ${i + 1}"))
            root.addView(choice(slots[i].label) {
                pick("Knap ${i + 1}", options.map { it.label }) { w -> slots[i] = options[w]; build() }
            })
        }
        root.addView(choice("GEM") { save() }.apply {
            (layoutParams as LinearLayout.LayoutParams).topMargin = 50
        })
    }

    private fun save() {
        Cfg.save(p, widgetId, Cfg.W(devs[devIdx].id, slots.take(count)))
        NavimowWidget.refresh(this, AppWidgetManager.getInstance(this), widgetId)
        setResult(RESULT_OK, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId))
        finish()
    }
}
