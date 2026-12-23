# AudioPulse Play — Architecture

المشروع Android TV Native يعمل كطبقة Overlay شفافة فوق صورة مشغل القنوات. هذا يطابق نموذج AudioPulse Enigma2: القناة تبقى مرئية في الخلفية، والبطاقات تظهر فوقها مع التحكم بالريموت.

## الطبقات

`MainActivity` يدير الـOverlay الشفاف والتبويبات الأربع. صفحة المزامنة تستخدم `card_panel` وزر المزامنة، صفحة المصادر تستخدم `card_list` ومزودي FOX/ANIS، صفحة المباريات تستخدم بطاقات `card_main` وأصول القنوات والفرق، وصفحة الإعدادات تستخدم `card_setup`.

`drawable-nodpi` يحتوي أصول FHD الأصلية من IPK، بما فيها 2304 PNG. `ThemeCatalog` يربط تسع خلفيات IPK بستة ألوان accent ويبدل صورة البطاقة وأزرار التبويب والمزامنة معًا.

`AudioSyncEngine` يحسب فرق PCM والثقة. `PlayDvbBridge` يعزل عقد Play الأصلي. `MediaPlayer` يشغل IP Audio بعد إدخال توكن ورابط مزود صالح. لاحقًا يمكن استبداله بمحرك AudioTrack/ExoPlayer إذا احتجنا Buffer وTimeshift أدق.

## الوظائف المنقولة

تشمل الواجهة اختيار الصوت الرسمي، مصادر IP Audio، تشغيل التعليق، ضبط فرق الصورة/الصوت، Video Delay، التبويبات، الثيمات، الشفافية، إعدادات Dock، جدول مباريات اليوم، القنوات الناقلة، الشعارات، ومكان التذكيرات والفرق المفضلة.

## مصادر البيانات

مصدر مزودي الصوت مأخوذ من `providers.json` داخل IPK. مصدر جدول المباريات في الإضافة الأصلية هو `https://www.yallakora.com/match-center?date=MM/DD/YYYY`، وتوجد طبقة `MatchRepository` مع تحميل داخل Thread وزر تحديث. الـParser يقرأ الفريقين والنتيجة والقناة والحالة والوقت وروابط الشعارات، مع رسالة واضحة عند عدم وجود نتائج.

## حدود Play

`libjnitvmboxdevice.so` يسجل واجهات كثيرة على `com.tec.tvservice.TVDeviceImpl` ويحتاج `libam_mw` و`libporting` ومكتبات نظام Play. لا يمكن تأكيد التحكم في PMT Audio PID أو Video Delay أو mute/timeshift إلا بعد تثبيت APK على جهاز Play بصلاحية vendor أو SDK مناسب. `setIpAudioParam` وقراءة PMT ليسا ضمن سطح التوافق الحالي، لذلك لا يُدّعى تطبيق Audio Delay تلقائيًا قبل توفر العقد الحقيقي.
