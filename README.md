# AudioPulse Play

هذا المشروع هو إعادة بناء Android TV لواجهة AudioPulse Enigma2 فوق مشغل القنوات، وليس شاشة مشغل مستقلة. النشاط شفاف ويستخدم بطاقات وأيقونات `fhd` الأصلية المستخرجة من ملف الـIPK داخل `app/src/main/res/drawable-nodpi`، لذلك تظهر القناة خلف البطاقة عند تشغيله فوق DTVPlayer.

## ما تم نقله من IPK

تم نقل 2304 أصل PNG تقريبًا بحجم 21MB، وتشمل عائلات `card_main` و`card_panel` و`card_list` و`card_setup` و`card_bar` و`card_mini` و`card_toast`، وأزرار المزامنة، والتبويبات، والـsliders، وحالات النجاح والخطأ، وشعارات ومؤشرات القنوات، وأصول المباريات والفرق والقنوات الناقلة.

لتسهيل الرفع إلى GitHub، جُمعت الصور الأصلية كاملة byte-for-byte داخل `app/src/main/assets/audiopulse_assets.zip` بدل توزيعها كآلاف الملفات. مهمة Gradle `unpackAudioPulseAssets` تفك الملف تلقائيًا إلى موارد `drawable-nodpi` قبل `preBuild`؛ لا يتم حذف أي أيقونة أو تغيير أي بكسل من الواجهة.

الواجهة تحتوي تبويبات المزامنة، مصادر التعليق، مباريات اليوم والقنوات الناقلة، والإعدادات. كما تدعم خلفيات AudioPulse التسع: charcoal وcharcoal_plain وobsidian وmidnight وemerald وburgundy وroyal وcarbon وnoir_gold، مع ألوان green وcyan وpink وblue وorange وviolet. صفحة المباريات تستخدم `MatchRepository` وJsoup لاستخراج الفريقين والنتيجة والحالة والوقت والقناة وروابط الشعارات، ولا تعرض قائمة نتائج وهمية عند فشل المصدر.

## مزودو IP Audio

تم نقل مفهوم مزودي المصدر الموجود في `providers.json`: FOX باستخدام قالب `http://vulpfm.cc/{id}?token={token}`، وANIS باستخدام `http://radio.anisfm.vip/live/{id}?token={token}#`. الواجهة تطلب التوكن ثم القناة وتشغل الرابط عبر `MediaPlayer` مع عرض حالة المصدر. يجب استخدام توكن صالح من مزود الخدمة؛ لا يوجد توكن داخل المشروع.

## Overlay

`MainActivity` يستخدم ثيمًا شفافًا بلا تعتيم، وصلاحية `SYSTEM_ALERT_WINDOW`، وبطاقة FHD فوق الصورة. التشغيل الصحيح هو فتح AudioPulse بينما DTVPlayer يعرض القناة؛ عندها تكون صورة القناة خلف البطاقة. صلاحية الرسم فوق التطبيقات قد تحتاج تفعيلها من إعدادات جهاز Play حسب Firmware.

## البناء على GitHub

ملف `.github/workflows/automate.yml` يثبت Java 17 وGradle 8.9 ثم يبني `app:assembleDebug` ويرفع APK كـArtifact.

## حدود التكامل الأصلي

تم تثبيت مسارات DTVPlayer `native_switch_dtv_audio` و`native_video_delay_ms` و`native_video_delay_close` داخل جسر Play. مكتبات Play نفسها تعتمد على vendor/system signing ولا يصح نسخها عشوائيًا إلى APK مستقل. لذلك يحاول الجسر الاتصال تلقائيًا على Firmware Play، ويعود بأمان إذا لم تتوفر المكتبات أو الصلاحيات. تعداد مسارات PMT و`setIpAudioParam` غير مربوطين لأن التوقيع/العقد vendor غير مؤكد؛ التطبيق يعرض فشلًا صريحًا بدل نجاح وهمي. اختبار APK على جهاز Play هو المرحلة اللازمة لتفعيل PMT Audio PID وVideo Delay وTS Buffer فعليًا.
