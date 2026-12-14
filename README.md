# Меъроҷ — Вақти намоз

Android application for Dushanbe prayer times, Quran reading, tasbih, Qibla direction and prayer reminders.

## Prayer time calculation
- Adhan Java 1.2.1
- Karachi calculation method
- Hanafi madhab
- Dushanbe coordinates and Asia/Dushanbe timezone

Prayer times are calculated locally. They are estimates and should be checked against the local mosque timetable.

## Quran content
Arabic Quran text and Tajik translation (AbdolMohammad Ayati) plus Russian translation are loaded from AlQuran Cloud. Surah lists and opened surahs are cached on-device for later offline reading. First download requires an internet connection.

Source: https://alquran.cloud/api
Tajik translator credit: AbdolMohammad Ayati.
Russian edition: Elmir Kuliev.

## Adhan audio
The bundled app downloads the recording on first playback and stores it locally for later offline playback.
Recording: “Beautiful adhan.ogg” by Adam-synagda, Wikimedia Commons.
License: CC0 1.0 Universal (public-domain dedication).
Source: https://commons.wikimedia.org/wiki/File:Beautiful_adhan.ogg
The recording is streamed/downloaded from Wikimedia Commons the first time; internet is required for that initial download.

## Android permissions
Notifications and exact alarms are controlled by Android system settings. The app offers a settings shortcut for these permissions. If exact-alarm access is unavailable, Android may deliver reminders inexactly.

## Build
GitHub Actions workflow: `.github/workflows/build.yml`
