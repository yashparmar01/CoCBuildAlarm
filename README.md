# CoC Build Alarm - Dynamic Accounts (Android Studio Project)

This project supports dynamic accounts: you can add any number of Clash of Clans accounts (tabs), and each account has its own timers list. Timers are one-shot exact alarms and are re-scheduled after device reboot.

## How to use
1. Unzip and open this folder in Android Studio.
2. Wait for Gradle sync to finish.
3. Run on a device (recommended) or emulator.
4. Use the top-right menu -> Add Account to create new account tabs.
5. Switch tabs and use the + FAB to add timers for the current account. Long-press a timer to delete it.

## APK note
I cannot build a signed APK here because Gradle/Android SDK build requires Android Studio environment. To create an APK in Android Studio:
- Build -> Generate Signed Bundle / APK -> APK
- Follow the wizard to create a keystore (or use existing) and produce a signed APK for distribution.
- For testing, Build -> Build Bundle(s) / APK(s) -> Build APK(s) is fine (unsigned debug apk).

If you want, I can give you exact step-by-step commands to build the APK locally and a checklist to verify the release APK.
