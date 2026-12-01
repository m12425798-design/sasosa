# AURORA TV 0.1

Android TV launcher у стилі tvOS для Xiaomi Mi TV Box (S) Gen 2. Kotlin + Jetpack Compose, без root.

## Збирання APK
Потрібно: Android Studio Koala (2024.1+) або новіша, JDK 17, Android SDK 34.

**Android Studio:** File → Open → папка AuroraTV → дочекайтесь Gradle Sync → Build → Build APK(s).
APK: `app/build/outputs/apk/debug/app-debug.apk`

**Термінал** (потрібен встановлений Gradle 8.7+ для генерації wrapper, лише один раз):
```
gradle wrapper --gradle-version 8.7
./gradlew assembleDebug
```
(Windows: `gradlew.bat assembleDebug`)

## Встановлення через ADB
1. На приставці: Налаштування → Система → Про пристрій → 7 разів натисніть «Збірка ОС» → Параметри розробника → увімкніть «Налагодження USB/мережі».
2. З комп'ютера в тій самій мережі:
```
adb connect IP_ПРИСТАВКИ:5555
adb install -r app-debug.apk
```
3. Зробити AURORA TV лаунчером за замовчуванням:
```
adb shell cmd package set-home-activity com.aurora.tv/.MainActivity
```
Або натисніть Home і оберіть AURORA TV → «Завжди». Також: Налаштування → Додатки → Програми за замовчуванням → Головний екран.

Видалити й повернути стандартний екран: `adb uninstall com.aurora.tv`

## Обмеження
- Google TV може показувати свій екран при довгому натисканні Home / на кнопках з прив'язаним «Дивитись зараз» — це системна поведінка.
- Шпалери — вбудовані (6 штук), вибір власного фото не додано: на ТВ-приставках зазвичай немає системного файлового провідника.
- Рекомендації Google TV, системні контент-провайдери та пошук не використовуються (потребують привілеїв).
- Вигляд програм без TV-банера: іконка на кольоровому тлі, колір береться з іконки.
- Після перезавантаження окремий автозапуск не потрібен: система сама запускає програму з категорією HOME.
