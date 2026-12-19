package com.audiopulse.play

import android.content.DialogInterface
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.audiopulse.play.audio.AudioSyncEngine
import com.audiopulse.play.play.PlayDvbBridge
import com.audiopulse.play.ui.PulseTheme
import com.audiopulse.play.ui.ThemeCatalog

class MainActivity : AppCompatActivity() {
    private val bridge = PlayDvbBridge()
    private val sync = AudioSyncEngine()
    private var themeIndex = 0
    private lateinit var root: ScrollView
    private lateinit var result: TextView
    private lateinit var delay: TextView
    private lateinit var ipValue: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        root = findViewById(R.id.rootScroll)
        result = findViewById(R.id.result)
        delay = findViewById(R.id.delayValue)
        ipValue = findViewById(R.id.ipValue)
        findViewById<TextView>(R.id.status).text = bridge.statusText()

        findViewById<Button>(R.id.syncButton).setOnClickListener {
            val r = sync.measure(FloatArray(0), FloatArray(0))
            result.text = r.message + "\n\nسيتم تمرير الفرق إلى IP Audio أو Video Delay عند وصول PCM من المصدرين."
            if (r.offsetMs != 0) {
                bridge.setVideoDelayMs(r.offsetMs)
                delay.text = "${r.offsetMs} ms"
            }
        }
        findViewById<Button>(R.id.audioButton).setOnClickListener { chooseAudioTrack() }
        findViewById<Button>(R.id.ipButton).setOnClickListener { editIpAudio() }
        findViewById<Button>(R.id.delayButton).setOnClickListener { editVideoDelay() }
        findViewById<Button>(R.id.themeButton).setOnClickListener { cycleTheme() }
        findViewById<Button>(R.id.settingsButton).setOnClickListener {
            AlertDialog.Builder(this).setTitle("إعدادات المصدر")
                .setMessage("الصوت الرسمي: DVB Audio PID\nIP Audio: رابط HTTP/HTTPS مع Buffer وTS Delay\nVideo Delay: بالثواني ويحوّل داخليًا إلى ms")
                .setPositiveButton("حسنًا", null).show()
        }
        applyTheme(ThemeCatalog.all[themeIndex])
    }

    private fun chooseAudioTrack() {
        val tracks = arrayOf("المسار الرئيسي • Audio PID", "التعليق الإنجليزي", "المسار الثاني")
        AlertDialog.Builder(this).setTitle("مسارات الصوت الرسمي")
            .setSingleChoiceItems(tracks, 0) { dialog, which ->
                val ok = bridge.setOfficialAudio(which)
                findViewById<TextView>(R.id.officialValue).text = tracks[which]
                result.text = if (ok) "تم اختيار مسار DVB رقم ${which + 1}" else "تم حفظ الاختيار؛ الربط الأصلي يحتاج صلاحية Play"
                dialog.dismiss()
            }.show()
    }

    private fun editIpAudio() {
        val input = EditText(this).apply { hint = "https://example.com/audio"; setSingleLine(true) }
        AlertDialog.Builder(this).setTitle("رابط IP Audio").setView(input)
            .setNegativeButton("إلغاء", null).setPositiveButton("حفظ") { _: DialogInterface, _: Int ->
                val url = input.text.toString().trim()
                if (bridge.setIpAudio(url)) {
                    ipValue.text = url.removePrefix("https://").removePrefix("http://").take(26)
                    result.text = "تم تجهيز IP Audio مع Buffer/TS Delay\n$url"
                } else result.text = "الرابط غير صالح؛ استخدم http أو https"
            }.show()
    }

    private fun editVideoDelay() {
        val input = EditText(this).apply { hint = "مثال: 3.0"; inputType = 8194; setSingleLine(true) }
        AlertDialog.Builder(this).setTitle("Video Delay بالثواني").setMessage("سيتم تحويل الثواني إلى مللي ثانية داخليًا").setView(input)
            .setNegativeButton("إلغاء", null).setPositiveButton("تطبيق") { _: DialogInterface, _: Int ->
                val seconds = input.text.toString().toDoubleOrNull() ?: 0.0
                val ms = (seconds * 1000).toInt().coerceIn(-120_000, 120_000)
                val ok = bridge.setVideoDelayMs(ms)
                delay.text = "$ms ms"
                result.text = if (ok) "تم تطبيق Video Delay: $seconds ثانية ($ms ms)" else "تم حفظ Video Delay: $seconds ثانية؛ الربط الأصلي غير متاح على هذا الجهاز"
            }.show()
    }

    private fun cycleTheme() {
        themeIndex = (themeIndex + 1) % ThemeCatalog.all.size
        applyTheme(ThemeCatalog.all[themeIndex])
        Toast.makeText(this, "الثيم: ${ThemeCatalog.all[themeIndex].name}", Toast.LENGTH_SHORT).show()
    }

    private fun applyTheme(theme: PulseTheme) {
        root.setBackgroundColor(Color.parseColor(theme.background))
        listOf(R.id.audioCard, R.id.ipCard, R.id.delayCard, R.id.matchesPanel).forEach {
            findViewById<View>(it).setBackgroundColor(Color.parseColor(theme.surface))
        }
        delay.setTextColor(Color.parseColor(theme.accent))
    }
}
