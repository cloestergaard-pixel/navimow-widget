package dk.navimowwidget

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.ViewGroup
import android.widget.*

class HelpActivity : Activity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.BLACK)
            setPadding(40, 80, 40, 60)
        }
        root.addView(TextView(this).apply { text = "Vejledning"; textSize = 34f; setTextColor(Color.YELLOW) })
        for ((title, body) in Help.sections) {
            root.addView(TextView(this).apply {
                text = title; textSize = 28f; setTextColor(Color.YELLOW); setPadding(0, 50, 0, 10)
            })
            root.addView(TextView(this).apply {
                text = body; textSize = 22f; setTextColor(Color.WHITE); setLineSpacing(8f, 1f)
            })
        }
        root.addView(Button(this).apply {
            text = "LUK"; textSize = 28f; setTextColor(Color.BLACK); setBackgroundColor(Color.YELLOW)
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 190).apply { topMargin = 60 }
            setOnClickListener { Fb.tap(this@HelpActivity); finish() }
        })
        setContentView(ScrollView(this).apply { setBackgroundColor(Color.BLACK); addView(root) })
    }
}
