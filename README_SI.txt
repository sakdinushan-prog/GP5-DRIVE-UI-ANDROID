GP5 DRIVE UI - Android Launcher Project

මෙය HONDA_R07 / Android 10 / 2GB RAM / Landscape player සඳහා සකස් කළ ආරම්භක Android Studio project එකකි.

වැදගත්:
- මෙය දැනට source project එකක් පමණි; APK එක compile කර නැත.
- Screen resolution 600x1024 ලෙස දුන් නමුත් landscape නිසා app එක responsive layout එකක් භාවිතා කරයි. සාමාන්‍ය landscape mode එකේ 1024x600 විය හැක.
- Speed 60 KM/H යනු demo display එකක් පමණි. වාහනයේ සැබෑ speed/CAN data කියවන්නේ නැත.
- Radio app එක සහ music app එක player එකේ vendor firmware අනුව වෙනස් විය හැක. Radio shortcut එක දැනට factory radio app එකට යොමු කර නැත.
- Music previous/play/next buttons දැනට music app එක විවෘත කරයි; media-session controls තවම සම්බන්ධ කර නැත.
- Navigation shortcut එක Google Maps තිබේ නම් එය විවෘත කරයි.

APK build කිරීම:
1. Android Studio එකකින් මෙම folder එක open කරන්න.
2. Gradle sync සම්පූර්ණ වීමට ඉඩ දෙන්න (internet අවශ්‍ය විය හැක).
3. Build > Build Bundle(s) / APK(s) > Build APK(s) තෝරන්න.
4. APK එක player එකට copy කර install කරන්න.
5. Install කළ පසු Home button ඔබා GP5 DRIVE UI තෝරන්න. "Always" තෝරන්න.

Player එකේ system firmware එක HOME launcher වෙනස් කිරීමට ඉඩ නොදෙන්නේ නම් default launcher ලෙස තෝරාගැනීම සීමා විය හැක.


Dashboard update:
- Preserves the existing black/orange GP5 DRIVE UI theme and music/navigation/app panels.
- Adds the supplied white Honda Fit GP5 photo in the center panel.
- Adds a GPS speedometer using Android location updates; grant location permission and enable GPS.
- Fuel, engine temperature and gear remain '--' until a compatible OBD-II adapter/data integration is configured.
