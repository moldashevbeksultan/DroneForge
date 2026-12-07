# DroneForge

DroneForge — оқу мақсатындағы дрон бөлшектерін таңдау, виртуалды жинақ құрастыру және ұшу симуляторын іске қосу жобасы. Жоба үш нұсқадан тұрады: Android қолданбасы, PWA веб-қолданбасы және Windows жүйесіне арналған Electron қолданбасы.

## Жүктеу

- **Барлық шығарылымдар және файлдар:** [GitHub Releases](https://github.com/moldashevbeksultan/DroneForge/releases)
- **Android APK:** [DroneForge-Android-debug.apk жүктеу](https://github.com/moldashevbeksultan/DroneForge/raw/refs/heads/main/downloads/DroneForge-Android-debug.apk). Бұл — сынаққа арналған debug-нұсқа; Google Play үшін қолтаңбасы бар release жинағы емес.
- **Windows орнатқышы:** [Setup x64 жүктеу](https://github.com/moldashevbeksultan/DroneForge/releases/latest/download/DroneForge-1.0.0-Setup-x64.exe).
- **Windows portable-нұсқасы:** [Portable x64 жүктеу](https://github.com/moldashevbeksultan/DroneForge/releases/latest/download/DroneForge-1.0.0-Portable-x64.exe).
- **PWA:** [Веб-қолданбаны ашу](https://moldashevbeksultan.github.io/DroneForge/).

## Жобаның мүмкіндіктері

- SQLite-та сақталатын 30 дрон бөлшегінің каталогы, санат бойынша сүзгілеу және сұрыптау.
- Компоненттерді таңдау, есептік салмақты, тарту күшін, ұшу уақытын және бағасын есептеу.
- Жинақтарды сақтау, өзгерту, жою және мәтіндік есепті экспорттау.
- 2D Canvas ойын-симуляторы, 3D дрон көрінісі, ұшу нәтижелері мен пилот жетістіктері.
- Қазақша, орысша және ағылшынша интерфейс, ашық/қараңғы тақырып.
- PWA офлайн-кэші және Electron арқылы Windows desktop жинағы.

## Құрылым

- `app/` — Java және AndroidX негізіндегі Android жоба.
- `web/` — PWA интерфейсі, деректер, service worker және Electron desktop конфигурациясы.
- `docs/` — курстық жұмыс есебі.

Курстық жұмыс: [DroneForge_kurstyk_zhumys.docx](docs/DroneForge_kurstyk_zhumys.docx).

## Жергілікті іске қосу

### Android

Android Studio арқылы жобаның түбірін ашып, Gradle синхрондауын орындаңыз. Windows-та debug APK құрастыру:

```powershell
.\gradlew.bat lintDebug assembleDebug
```

APK файлы: `app\build\outputs\apk\debug\app-debug.apk`. Құрылғыға орнату үшін Android SDK `adb` қолжетімді болса:

```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

### PWA

Түбір каталогынан:

```powershell
py -m http.server 8000 --directory .\web
```

Браузерде `http://localhost:8000` ашыңыз. Service worker қауіпсіз контекстті қажет ететіндіктен, `index.html` файлын `file://` арқылы ашпаңыз.

### Windows Electron

```powershell
cd .\web
npm ci
npm start
npm run dist
```

Дайын орнатқыш пен portable EXE `web\dist\` ішінде пайда болады.

## Жобаны пайдалану шектеулері

Калькулятордағы ток пен ұшу уақыты — оқу мақсатындағы жуық бағалар; олар нақты ұшу қауіпсіздігіне немесе нақты аппаратқа кепіл болмайды. Жинақтар әр платформаның жергілікті жадында бөлек сақталады және бұл нұсқада бұлт арқылы синхрондалмайды. APK debug-қолтаңбасымен жасалады. Репозиторийге бөлек ашық бастапқы код лицензиясы қосылмаған.
