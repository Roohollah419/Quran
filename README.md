# Tilawah+

An Android app for reading the Holy Quran offline, with bookmarks, personal notes, shareable verse images and downloadable audio recitations.

The Quran text itself needs no internet connection. A connection is only used to download audio recitations.

## Features

### Reading

- **Complete Arabic text** – all 114 surahs and 6,236 ayahs, stored on the device.
- **Uthman Taha Naskh font** for the ayah text, and a calligraphy font for surah names.
- **Bismillah** shown at the start of each surah (except surahs 1 and 9).
- **Tajweed highlighting** – optional colour coding of tajweed rules.
- **Reading progress bar** – a thin bar under the surah header fills as you scroll and is full at the end of the surah.
- **Pull to change surah** – pull past the end of a surah to open the next one, or past the top for the previous one.

### Finding your way

- **Home screen** with a random ayah on every launch, and **I'm Feeling Lucky** to open a random surah.
- **Surah list** showing number, name, ayah count and a Meccan/Medinan icon. Tap a column header to sort by it.
- **Bookmarks** – mark any ayah and return to it from the bookmarks screen.
- **Comments** – write a personal note on any ayah and browse all notes in one place.

### Sharing

- **Share an ayah** as text.
- **Create an image** – put an ayah over a photo from the camera or gallery, then save or share it.

### Audio

- **Recitation download manager** – download surahs recited by Mishary Alafasy or Mohamed Siddiq El-Minshawi, with progress, storage usage, and single or bulk delete.
- **Playback bar** on the surah page for a surah whose recitation has been downloaded.

### Appearance

- **Light and dark themes.**
- **Four font sizes** – S, M, L and XL.
- **Arabic or English display** – switches surah names, numerals and the right-to-left or left-to-right layout. It does not change the phone's language.

Settings open from the gear icon in the toolbar and apply immediately.

> The app does not include translations. `quran.json` contains the Arabic text only.

## Requirements

| | |
|---|---|
| JDK | 17 |
| Android SDK | Platform 36, build-tools 36.1.0 |
| Gradle | 8.7 (via the wrapper) |
| Android Gradle Plugin | 8.5.0 |
| Minimum Android version | 7.0 (API 24) |
| Target / compile SDK | API 36 |

Point the build at your SDK with the `ANDROID_HOME` environment variable, or with `sdk.dir` in a `local.properties` file in the project root.

Only the Windows wrapper script (`gradlew.bat`) is in the repository.

## Building and running

```powershell
git clone https://github.com/Roohollah419/Quran.git
cd Quran

.\gradlew.bat assembleDebug      # builds app/build/outputs/apk/debug/app-debug.apk
.\gradlew.bat installDebug       # installs on a connected device or emulator
.\gradlew.bat build              # debug + release, lint and unit tests
```

`assembleDebug` and `assembleRelease` run their unit tests first, so a failing test blocks the APK.

To run on a phone, enable **USB debugging** in the phone's developer options, connect it by USB and run `installDebug`. You can also open the project in Android Studio and press **Run**.

Release builds use R8 with resource shrinking. No release signing is configured in the repository.

## Tests

All tests are local JVM tests in `app/src/test`; none need a device.

```powershell
.\gradlew.bat testDebugUnitTest
.\gradlew.bat testDebugUnitTest --tests "*.SurahListViewModelTest"
.\gradlew.bat jacocoTestReport   # coverage report (XML + HTML)
.\gradlew.bat lintDebug
```

Screen tests run the real activity and navigation graph under Robolectric. The first run downloads about 250 MB of Robolectric Android jars.

## Architecture

A single `:app` module written in Java 17 with XML layouts. It uses MVVM:

```
Fragment  →  ViewModel  →  Repository  →  Room DAO
```

- **Navigation Component** hosts the screens in `MainActivity`: home, surah list, surah detail, bookmarks and comments.
- **Room** stores surahs, ayahs and recitation download records. Reads return `LiveData`.
- **SharedPreferences** hold settings, bookmarks and comments.
- **No dependency-injection framework** – each fragment builds its repository and `ViewModelFactory` itself.

### Project structure

```
app/src/main/
├── java/com/example/quran/
│   ├── MainActivity.java
│   ├── data/
│   │   ├── local/            # Room database, DAOs, entities
│   │   ├── model/            # Models used by the UI
│   │   └── repository/       # QuranRepository, RecitationRepository
│   ├── ui/
│   │   ├── base/             # BaseActivity, BaseFragment, BaseViewModel
│   │   ├── home/             # Random ayah
│   │   ├── surahlist/        # Sortable list of surahs
│   │   ├── surahdetail/      # Ayahs of one surah
│   │   ├── bookmarks/
│   │   ├── comments/
│   │   ├── imageeditor/      # Ayah-on-photo editor
│   │   ├── downloadmanager/  # Recitation downloads
│   │   ├── audio/            # Audio player ViewModel
│   │   └── settings/
│   ├── service/              # Audio playback service
│   ├── receiver/             # Download-complete receiver
│   └── utils/                # Settings, parsing, fonts, tajweed, helpers
├── res/                      # Layouts, drawables, strings, navigation graph
└── assets/
    ├── quran.json            # Quran text
    ├── mecca.png, madina.png # Revelation type icons
    └── fonts/
```

### Data

On first launch the app reads `assets/quran.json`, fills the Room database in the background, and uses the database from then on. Changing `quran.json` only reaches existing installs if `Constants.DATABASE_VERSION` is increased, which wipes and reloads the database.

Audio files are downloaded from `download.quranicaudio.com` and kept in the app's internal storage, so they are removed when the app is uninstalled.

### Permissions

| Permission | Used for |
|---|---|
| `INTERNET` | Downloading recitations |
| `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK` | Audio playback |
| `CAMERA` | Taking a photo for an ayah image |
| `READ_MEDIA_IMAGES`, `READ_EXTERNAL_STORAGE`, `WRITE_EXTERNAL_STORAGE` | Picking and saving images |
| `VIBRATE` | Feedback when pulling to change surah |

## Main dependencies

| Library | Version |
|---|---|
| AndroidX AppCompat | 1.6.1 |
| Material Components | 1.11.0 |
| ConstraintLayout | 2.1.4 |
| Room | 2.6.1 |
| Lifecycle (ViewModel, LiveData) | 2.7.0 |
| Navigation | 2.7.6 |
| RecyclerView | 1.3.2 |
| Gson | 2.10.1 |

Tests use JUnit 4, Mockito and Robolectric. `app/build.gradle` is the source of truth for versions.

## Version

- **Version name**: 2.0.0
- **Version code**: 12
- **Package name**: `com.example.quran`

Release notes are in [CHANGELOG.md](CHANGELOG.md).

## Ideas for later

- Translations and transliteration
- Highlighting the ayah being recited
- Search by keyword, surah or juz
- Tafsir
- Reading statistics
- Home screen widget

## Contributing

Issues and pull requests are welcome.

## License

MIT – see [LICENSE](LICENSE).
