# Requirements — Version 1 expanded

- Android TV API 28–34، Native lightweight، وبناء GitHub Actions.
- Arabic RTL وواجهة TV قابلة للتحكم بالريموت.
- بطاقات منفصلة للصوت الرسمي DVB وIP Audio وVideo Delay.
- اختيار مسار DVB، إدخال IP Audio URL، وضبط TS/IP delay وVideo Delay.
- Video Delay للمستخدم بالثواني والداخل بالمللي ثانية.
- حساب PCM offset والثقة عند توفر عينات الصوت من المصدرين.
- أربع ثيمات داكنة قابلة للتبديل.
- لوحة مباريات ونتائج ومواضع جاهزة لشعارات الفرق ومزود بيانات مباشر.
- جسر Play يحاول JNI الأصلي تلقائيًا ولا ينهار على الأجهزة غير المدعومة.
- الوظائف الأصلية لا تعتبر مؤكدة حتى يثبتها اختبار على جهاز Play بصلاحيات vendor/SDK؛ IP Audio يحتاج عقد `setIpAudioParam` الكامل من middleware.
- Workflow باسم `.github/workflows/automate.yml` يبني APK Debug ويرفعه كـartifact.
