package com.audiopulse.play

import android.content.DialogInterface
import android.content.Intent
import android.graphics.Color
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.KeyEvent
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.audiopulse.play.audio.AudioSyncEngine
import com.audiopulse.play.data.MatchRepository
import com.audiopulse.play.play.PlayDvbBridge
import com.audiopulse.play.ui.PulseTheme
import com.audiopulse.play.ui.ThemeCatalog

class MainActivity : AppCompatActivity() {
    companion object {
        const val PREFS = "audiopulse_preferences"
        const val OPEN_KEY_CODE = "open_key_code"
        const val SHOW_OVERLAY = "show_overlay"
    }

    private val bridge = PlayDvbBridge()
    private val sync = AudioSyncEngine()
    private val matchRepository = MatchRepository()
    private var themeIndex = 0
    private var player: MediaPlayer? = null
    private lateinit var root: View
    private lateinit var mainCard: ImageView
    private lateinit var result: TextView
    private lateinit var status: TextView
    private lateinit var ipValue: TextView
    private lateinit var matches: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        root = findViewById(R.id.overlayRoot)
        mainCard = findViewById(R.id.mainCard)
        result = findViewById(R.id.result)
        status = findViewById(R.id.status)
        ipValue = findViewById(R.id.ipValue)
        matches = findViewById(R.id.matches)
        status.text = bridge.statusText()

        findViewById<View>(R.id.tabSync).setOnClickListener { showPage(R.id.syncPage, "sync") }
        findViewById<View>(R.id.tabMic).setOnClickListener { showPage(R.id.sourcePage, "mic") }
        findViewById<View>(R.id.tabMoments).setOnClickListener { showPage(R.id.matchesPage, "moments"); loadMatches() }
        findViewById<View>(R.id.tabGear).setOnClickListener { showPage(R.id.settingsPage, "gear") }
        findViewById<Button>(R.id.syncButton).setOnClickListener { runSync() }
        findViewById<Button>(R.id.audioButton).setOnClickListener { chooseAudioTrack() }
        findViewById<Button>(R.id.foxButton).setOnClickListener { chooseProvider("فوكس", "http://vulpfm.cc/%s?token=%s", listOf("Live 1", "Live 2", "beIN 1", "beIN 2", "SSC 1", "Al Kass 1")) }
        findViewById<Button>(R.id.anisButton).setOnClickListener { chooseProvider("أنيس", "http://radio.anisfm.vip/live/%s?token=%s#", listOf("Max 1", "Max 2", "Sport 1", "Sport 2", "Shahid", "Al Kass 1")) }
        findViewById<Button>(R.id.refreshMatches).setOnClickListener { loadMatches() }
        findViewById<Button>(R.id.themeButton).setOnClickListener { cycleTheme() }
        findViewById<Button>(R.id.delayButton).setOnClickListener { editVideoDelay() }
        findViewById<Button>(R.id.settingsButton).setOnClickListener { showAllSettings() }
        findViewById<Button>(R.id.keyButton).setOnClickListener { chooseOpenKey() }
        findViewById<Button>(R.id.permissionButton).setOnClickListener { openOverlayPermissions() }
        updateKeyButton()
        applyTheme(ThemeCatalog.all[themeIndex])
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        if (intent?.getBooleanExtra(SHOW_OVERLAY, false) == true) {
            window.decorView.visibility = View.VISIBLE
            if (::root.isInitialized) root.visibility = View.VISIBLE
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (keyCaptureMode && event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
            keyCaptureMode = false
            getSharedPreferences(PREFS, MODE_PRIVATE).edit().putInt(OPEN_KEY_CODE, event.keyCode).apply()
            updateKeyButton()
            result.text = "تم حفظ مفتاح الفتح: ${KeyEvent.keyCodeToString(event.keyCode)}\nاستخدمه بالضغط المطول."
            return true
        }
        return super.dispatchKeyEvent(event)
    }

    private fun showPage(id: Int, tab: String) {
        listOf(R.id.syncPage, R.id.sourcePage, R.id.matchesPage, R.id.settingsPage).forEach { findViewById<View>(it).visibility = if (it == id) View.VISIBLE else View.GONE }
        val accent = ThemeCatalog.all[themeIndex].accentName
        mapOf("sync" to R.id.tabSync, "mic" to R.id.tabMic, "moments" to R.id.tabMoments, "gear" to R.id.tabGear).forEach { (name, viewId) ->
            val resName = if (name == tab) "tab_${name}_on_${accent}" else "tab_${name}_off"
            resources.getIdentifier(resName, "drawable", packageName).takeIf { it != 0 }?.let { (findViewById<View>(viewId) as ImageButton).setImageResource(it) }
        }
    }

    private fun runSync() {
        val r = sync.measure(FloatArray(0), FloatArray(0))
        result.text = "${r.message}\n\nلم تصل عينات PCM من DVB وIP Audio بعد؛ لن أطبق تأخيرًا تخمينيًا."
        status.text = "${bridge.statusText()} • بانتظار مصدري PCM"
    }

    /** Called by the future Play audio tap once both PCM windows are available. */
    private fun applyMeasuredSync(official: FloatArray, ipAudio: FloatArray) {
        val r = sync.measure(official, ipAudio)
        val applied = bridge.applySyncOffset(r.offsetMs)
        result.text = "${r.message}\n${applied.message}"
        status.text = if (applied.applied) "مزامنة ناجحة • ${applied.target}" else "قياس موجود • التطبيق غير متاح"
    }

    private fun chooseAudioTrack() {
        if (!bridge.nativeAvailable()) {
            result.text = "DVB audio tracks unavailable\nلم تتوفر PMT/JNI من جهاز Play؛ لن أعرض مسارات وهمية."
            status.text = "الصوت الرسمي غير متاح في هذا التشغيل"
            return
        }
        result.text = "تم تحميل مكتبة Play، لكن تعداد مسارات PMT لم يُربط بعد بعقد TVProgram.Audio.\nلن أختار Audio PID بالتخمين."
        status.text = "DVB متاح جزئيًا • نحتاج عقد PMT الحقيقي"
    }

    private fun chooseProvider(name: String, template: String, channels: List<String>) {
        val token = EditText(this).apply { hint = "الصق التوكن من Telegram"; setSingleLine(true) }
        AlertDialog.Builder(this).setTitle("توكن $name").setView(token)
            .setNegativeButton("إلغاء", null).setPositiveButton("اختيار القناة") { _: DialogInterface, _: Int ->
                val t = token.text.toString().trim()
                if (t.length < 5) { result.text = "التوكن غير صالح"; return@setPositiveButton }
                AlertDialog.Builder(this).setTitle("قنوات $name").setItems(channels.toTypedArray()) { _: DialogInterface, which: Int ->
                    val url = template.format((which + 1).toString(), t)
                    if (bridge.setIpAudio(url)) startIpAudio(url, "$name • ${channels[which]}")
                }.show()
            }.show()
    }

    private fun startIpAudio(url: String, label: String) {
        player?.release()
        player = MediaPlayer().apply {
            setAudioAttributes(AudioAttributes.Builder().setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).setUsage(AudioAttributes.USAGE_MEDIA).build())
            setDataSource(url)
            setOnPreparedListener { start(); ipValue.text = "$label\nيعمل الآن"; status.text = "IP Audio • $label" }
            setOnErrorListener { _, _, _ -> result.text = "تعذر تشغيل IP Audio؛ تحقق من التوكن والرابط"; true }
            prepareAsync()
        }
    }

    private fun editVideoDelay() {
        val input = EditText(this).apply { hint = "مثال: 3.0"; inputType = 8194; setSingleLine(true) }
        AlertDialog.Builder(this).setTitle("تأخير الصورة").setMessage("الموجب يؤخر الصورة، والسالب يؤخر التعليق. الوحدة بالثواني.").setView(input)
            .setNegativeButton("إلغاء", null).setPositiveButton("تطبيق") { _: DialogInterface, _: Int ->
                val seconds = input.text.toString().toDoubleOrNull() ?: 0.0
                val ms = (seconds * 1000).toInt().coerceIn(0, 120_000)
                val ok = bridge.setVideoDelayMs(ms)
                findViewById<TextView>(R.id.pictureDelay).text = "${seconds}s"
                result.text = if (ok) "Video Delay مطبق: $ms ms" else "تم رفض التطبيق: مكتبة Play/vendor غير متاحة"
            }.show()
    }

    private fun cycleTheme() {
        themeIndex = (themeIndex + 1) % ThemeCatalog.all.size
        applyTheme(ThemeCatalog.all[themeIndex])
        Toast.makeText(this, "الثيم: ${ThemeCatalog.all[themeIndex].name}", Toast.LENGTH_SHORT).show()
    }

    private fun applyTheme(theme: PulseTheme) {
        resources.getIdentifier("card_main_${theme.assetName}", "drawable", packageName).takeIf { it != 0 }?.let { mainCard.setImageResource(it) }
        root.setBackgroundColor(Color.TRANSPARENT)
        status.setTextColor(Color.parseColor(theme.accent)); result.setTextColor(Color.parseColor(theme.accent))
        val btn = resources.getIdentifier("btn_sync_idle_${theme.accentName}_ar", "drawable", packageName)
        if (btn != 0) findViewById<Button>(R.id.syncButton).background = resources.getDrawable(btn, null)
        showPage(R.id.syncPage, "sync")
    }

    private fun showAllSettings() {
        AlertDialog.Builder(this).setTitle("كل إعدادات AudioPulse").setMessage("التخطيط: Drawer أو Bar\nالشفافية: 100 / 85 / 70 / 55 / 40%\nالتشغيل التلقائي وDrift Guard\nإشعارات الأهداف والصافرة النهائية\nالفرق المفضلة والتذكيرات\nمزودو FOX وANIS وتوكناتهم\nاختيار أيقونة البطاقة ومصدر الصوت").setPositiveButton("إغلاق", null).show()
    }

    private var keyCaptureMode = false

    private fun chooseOpenKey() {
        keyCaptureMode = true
        result.text = "اضغط الآن المفتاح الذي تريد تخصيصه…\nسيتم حفظ أول مفتاح يصل، ثم افتح البطاقة بالضغط المطول عليه."
        status.text = "بانتظار مفتاح الفتح"
    }

    private fun updateKeyButton() {
        val code = getSharedPreferences(PREFS, MODE_PRIVATE).getInt(OPEN_KEY_CODE, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
        findViewById<Button>(R.id.keyButton).text = "مفتاح الفتح: ${KeyEvent.keyCodeToString(code)} • ضغط مطول"
    }

    private fun openOverlayPermissions() {
        val overlayIntent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
        val accessibilityIntent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
        AlertDialog.Builder(this).setTitle("صلاحيات AudioPulse Play")
            .setMessage("فعّل السماح بالظهور فوق التطبيقات، ثم فعّل خدمة AudioPulse Play من خدمات إمكانية الوصول حتى يعمل مفتاح الفتح فوق DTVPlayer.")
            .setPositiveButton("Overlay") { _, _ -> runCatching { startActivity(overlayIntent) } }
            .setNeutralButton("Accessibility") { _, _ -> startActivity(accessibilityIntent) }
            .setNegativeButton("لاحقًا", null).show()
    }

    private fun loadMatches() {
        matches.text = "جاري تحميل مباريات اليوم والقنوات الناقلة…"
        Thread {
            val text = runCatching { matchRepository.render(matchRepository.loadToday()) }
                .getOrElse { "تعذر تحميل جدول المباريات: ${it.message ?: "مصدر النتائج غير متاح"}" }
            runOnUiThread { matches.text = text }
        }.start()
    }

    override fun onBackPressed() {
        // Closing the card must not stop DTVPlayer or the selected IP Audio source.
        finishAndRemoveTask()
    }

    override fun onDestroy() { player?.release(); player = null; super.onDestroy() }
}
