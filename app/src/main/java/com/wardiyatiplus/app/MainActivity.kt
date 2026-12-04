package com.wardiyatiplus.app

import android.app.Activity
import android.os.Bundle
import android.content.Context
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.*
import android.graphics.Color
import java.time.LocalDate
import java.time.temporal.ChronoUnit

private object ShiftCycle {
    // Match source HTML: reference date 2026-11-23, position 0; MM AA NN OO.
    private val anchor = LocalDate.of(2026, 11, 23)
    private val cycle = listOf("الأولى", "الأولى", "الثانية", "الثانية", "الثالثة", "الثالثة", "إجازة", "إجازة")
    fun position(date: LocalDate): Int = Math.floorMod(ChronoUnit.DAYS.between(anchor, date), 8).toInt()
    fun shift(date: LocalDate): String = cycle[position(date)]
    fun hours(date: LocalDate): Pair<Int, Int>? = when (shift(date)) {
        "الأولى" -> 7 to 15
        "الثانية" -> 15 to 23
        "الثالثة" -> 23 to 31
        else -> null
    }
}

class MainActivity : Activity() {
    private val bg = Color.rgb(237,241,244)
    private val ink = Color.rgb(18,32,42)
    private val teal = Color.rgb(14,116,144)
    private lateinit var status: TextView
    private lateinit var breakLabel: TextView
    private lateinit var duration: SeekBar
    private var breakMinutes = 30

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("wardiyat-native", Context.MODE_PRIVATE)
        breakMinutes = prefs.getInt("break_minutes", 30).coerceIn(1,60)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(20,24,20,24); setBackgroundColor(bg) }
        val title = TextView(this).apply { text = "الورديات بلس"; textSize = 27f; setTextColor(ink); typeface = Typeface.DEFAULT_BOLD; gravity = Gravity.CENTER; setPadding(0,8,0,18) }
        root.addView(title)
        val today = LocalDate.now()
        val card = panel()
        card.addView(label("وردية اليوم", 16f, true))
        status = label("${today.dayOfWeek.getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale("ar"))}  ${today.dayOfMonth}/${today.monthValue}/${today.year}\n${ShiftCycle.shift(today)}", 22f, true)
        status.gravity = Gravity.CENTER
        status.setPadding(8,20,8,20)
        card.addView(status)
        val next = label("الأيام السبعة القادمة",16f,true)
        card.addView(next)
        for (i in 1..7) {
            val d = today.plusDays(i.toLong())
            card.addView(label("${d.dayOfMonth}/${d.monthValue}  —  ${ShiftCycle.shift(d)}",15f,false))
        }
        root.addView(card)
        val breakCard = panel()
        breakCard.addView(label("البريك",20f,true))
        breakLabel = label("المدة المحددة: $breakMinutes دقيقة",16f,false)
        breakCard.addView(breakLabel)
        duration = SeekBar(this).apply { max = 59; progress = breakMinutes - 1 }
        duration.setOnSeekBarChangeListener(object: SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) { breakMinutes = progress + 1; breakLabel.text = "المدة المحددة: $breakMinutes دقيقة"; prefs.edit().putInt("break_minutes", breakMinutes).apply() }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
        breakCard.addView(duration)
        val quick = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER; setPadding(0,6,0,6) }
        listOf(10,15,20,25,30,40,45).forEach { m ->
            val b = Button(this).apply { text = m.toString(); textSize = 11f; minWidth = 0; setPadding(4,0,4,0); setOnClickListener { duration.progress = m-1 } }
            quick.addView(b, LinearLayout.LayoutParams(0, -2, 1f))
        }
        breakCard.addView(quick)
        val note = label("النسخة الحالية هي نواة Kotlin أصلية قيد التطوير؛ لم تُنقل بعد وظائف الحضور والرواتب والتنبيهات وكود التفعيل كاملة.",13f,false)
        note.setTextColor(Color.DKGRAY); note.setPadding(0,12,0,0)
        breakCard.addView(note)
        root.addView(breakCard)
        val scroll = ScrollView(this).apply { addView(root) }
        setContentView(scroll)
    }

    private fun panel() = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(16,16,16,16); setBackgroundColor(Color.WHITE); elevation = 3f; val p = LinearLayout.LayoutParams(-1,-2); p.bottomMargin = 16; layoutParams = p }
    private fun label(textValue: String, size: Float, bold: Boolean) = TextView(this).apply { text = textValue; textSize = size; setTextColor(ink); if (bold) typeface = Typeface.DEFAULT_BOLD; gravity = Gravity.RIGHT; setPadding(0,7,0,7) }
}
