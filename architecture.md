# AudioPulse Play — Architecture

مشروع Android TV Native خفيف لـAndroid 9–14، يستخدم XML Views حتى يبقى مناسبًا للريموت وذاكرة الجهاز.

## الطبقات

- `MainActivity`: لوحة RTL، حوارات اختيار مسار DVB ورابط IP Audio وVideo Delay.
- `ui/ThemeCatalog`: أربع ثيمات accent/background قابلة للتبديل.
- `audio/AudioSyncEngine`: normalized cross-correlation على نوافذ PCM وحساب offset بالمللي ثانية والثقة.
- `play/PlayDvbBridge`: جسر آمن يحاول عقد Play الأصلي ويعود إلى fallback عند غياب مكتبات vendor.
- `com/tec/tvservice/TVDeviceImpl`: سطح توافق بأسماء JNI التي سجلتها مكتبة DTVPlayer.
- `data` مستقبلًا: مزود النتائج، تخزين إعدادات القناة، وشعارات الفرق.

## خريطة DTVPlayer المستخرجة

- بيانات القناة: `aud_pids`, `aud_fmts`, `aud_langs`, `aud_types`, `aud_track`, `current_aud`, `aud_exten`.
- اختيار الصوت الرسمي: `native_switch_dtv_audio` / `AM_AV_SwitchTSAudio`.
- وضع الصوت: `native_set_dtv_audio_mode` / `AM_AV_SetAudioMode`.
- IP Audio: `setIpAudioParam`, `AmIpAudio`, `mIpAudioTimeShiftParam`, وواجهات server/user/TS delay.
- Video Delay: `native_video_delay_ms`, `native_video_delay_close` / `AM_AV_VideoDelayMS`, والوحدة الداخلية milliseconds.

## حدود الربط

`libjnitvmboxdevice.so` تسجل واجهات كثيرة على `TVDeviceImpl` وتحتاج تبعيات vendor مثل `libam_mw`, `libporting`, `libam_adp_fend` ومكتبات نظام Play. لذلك لا يجوز افتراض أن نسخ ملف SO وحده يجعل التحكم يعمل. الربط النهائي يحتاج اختبارًا على Firmware Play أو SDK/صلاحية system signing. الجسر الحالي يحاول التحميل تلقائيًا ويمنع crash عند عدم توفر العقد.

## الواجهة

اللوحة تحتوي بطاقات الصوت الرسمي وIP Audio وVideo Delay، نتيجة التطابق، قائمة مباريات ونتائج، شاشة إعدادات المصدر، وتبديل الثيمات. يمكن إضافة API النتائج والشعارات دون تغيير طبقة الصوت.
