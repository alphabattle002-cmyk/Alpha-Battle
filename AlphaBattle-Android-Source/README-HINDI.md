# Alpha Battle Android Starter

Firebase config verified:
- Project ID: alpha-battle-e5c87
- Android package: com.alphabattle.tournament

## Build APK
1. Android Studio aur JDK 17 install karein.
2. Is folder ko Android Studio mein open karein aur Gradle Sync karein.
3. Firebase Console > Authentication > Sign-in method mein Email/Password enable karein.
4. Firestore Database create karein.
5. Build > Build Bundle(s) / APK(s) > Build APK(s).
6. Debug APK: app/build/outputs/apk/debug/app-debug.apk

## Abhi kya included hai
- Android Kotlin starter, Firebase Auth login/register, Firestore tournament list/join flow, basic wallet balance display.
- Separate admin website ka initial UI scaffold.

## Production se pehle zaroori
- Admin website ko Firebase Web app config aur secure admin role/rules ke saath configure karna hoga.
- Firestore Security Rules ko secure karein; public read/write bilkul na rakhein.
- Real-money add/withdraw, payment verification, payouts, notifications, room credentials, dispute handling and server-side validation abhi implemented nahi hain.
- Yeh source starter hai, prebuilt/signed APK nahi. Android Studio se build karna hoga.
- Service-account private keys kabhi app ya website mein na rakhein.
