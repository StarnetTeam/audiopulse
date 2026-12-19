# AudioPulse Play

واجهة Android TV خفيفة لمزامنة الصوت الرسمي للقناة مع IP Audio، مبنية على تحليل DTVPlayer الخاص بجهاز Play Android 12 وواجهة AudioPulse Enigma2 المرجعية.

## البناء على GitHub

ارفع المشروع إلى GitHub. ملف `.github/workflows/automate.yml` يثبت Java 17 وGradle 8.9، ثم يبني `app:assembleDebug` ويرفع APK كـArtifact.

```bash
gradle assembleDebug
```

## ما تم تنفيذه في النسخة الموسعة

- لوحة TV عربية RTL ببطاقات الصوت الرسمي وIP Audio وVideo Delay.
- اختيار مسار DVB، إدخال رابط IP Audio، وضبط Video Delay بالثواني مع تحويله إلى مللي ثانية.
- أربع ثيمات: Broadcast Dark وMidnight Blue وStadium Green وRoyal Purple.
- لوحة مباريات ونتائج مهيأة لإضافة مزود بيانات وشعارات الفرق.
- محرك normalized cross-correlation خفيف لحساب offset والثقة عند وصول PCM من المصدرين.
- جسر Play يحاول تحميل `libjnitvmboxdevice` وعقد `TVDeviceImpl` تلقائيًا، ثم يعود لوضع توافق آمن على الأجهزة العادية.

## الربط الأصلي من DTVPlayer

تم تثبيت أسماء الربط المستخرجة من APK داخل:

```text
app/src/main/java/com/tec/tvservice/TVDeviceImpl.kt
app/src/main/java/com/audiopulse/play/play/PlayDvbBridge.kt
```

المسارات المستهدفة هي:

- الصوت الرسمي: `native_switch_dtv_audio` / `AM_AV_SwitchTSAudio`.
- Video Delay: `native_video_delay_ms` و`native_video_delay_close` / `AM_AV_VideoDelayMS`.
- IP Audio: `setIpAudioParam` وطبقة TS Buffer/Timeshift داخل `libam_mw`.

مهم: مكتبة Play الأصلية تسجل دوالًا كثيرة على `com.tec.tvservice.TVDeviceImpl` وتعتمد على `libam_mw` و`libporting` ومكتبات نظام/vendor، لذلك لا يتم نسخها عشوائيًا إلى APK مستقل. عند تثبيت التطبيق على Play بصلاحيات vendor/SDK الصحيحة يحاول الجسر الاتصال تلقائيًا، وعلى غير ذلك يعرض حالة عدم توفر الربط بدل الانهيار. لا تعتبر وظائف DVB وVideo Delay مؤكدة فعليًا قبل اختبار APK على جهاز Play نفسه.
