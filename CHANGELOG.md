# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [2.0.0] - 2026-12-31

### Added
- **Audio Recitation Download Manager** - New dialog for downloading and managing Quran audio recitations
  - Support for two renowned reciters: Mishary Alafasy and Mohamed Siddiq El-Minshawi
  - Download all 114 Surahs for offline listening
  - Real-time download progress tracking with visual progress bars
  - Individual and bulk delete functionality for downloaded recitations
  - Storage space validation before downloads (requires 100 MB minimum free space)
  - File validation after downloads to ensure integrity
  - Downloaded recitation count and storage usage display
- **New Audio Button in Toolbar** - Quick access to Download Manager from any screen
- **Recitation Database** - Room database table for managing audio metadata
  - Tracks download status (NOT_DOWNLOADED, DOWNLOADING, DOWNLOADED, FAILED)
  - Stores download progress, file paths, and file sizes
  - Integrates with Android DownloadManager for reliable downloads
- **Download Infrastructure**
  - `DownloadManagerHelper` utility for Android DownloadManager integration
  - `StorageHelper` utility for space checking and file size formatting
  - `DownloadCompleteBroadcastReceiver` for handling download completion events
- **New UI Components**
  - `DownloadManagerFragment` - Full-screen dialog with TabLayout for reciter selection
  - `RecitationDownloadAdapter` - RecyclerView adapter with download status indicators
  - `DownloadManagerViewModel` - Manages download state and operations
  - Custom icons: `ic_audio_download.xml`, `ic_download.xml`
- **Audio String Resources** - Comprehensive localization for audio features (50+ strings)
- **Reading progress bar on the surah page** - A thin bar under the surah header fills as you scroll and is full at the end of the surah
  - Visible in both light and dark mode
  - Fills from the right in Arabic mode and from the left in English mode
  - A surah that fits on one screen shows the bar full

### Changed
- **Mecca icon in dark mode** - The black Kaaba icon is now shown inverted (white) on the dark background, in the surah list and the surah page header; the Madina icon and light mode are unchanged
- **Database Schema Updated** - Version 1 → 2
  - Added `recitations` table with 9 fields
  - Uses fallbackToDestructiveMigration strategy
- **Repository Pattern Extended**
  - New `RecitationRepository` for audio data operations
  - Integrated with `QuranRepository` via getter method
  - Follows existing MVVM architecture pattern
- **ViewModelFactory Updated** - Registered `DownloadManagerViewModel`
- **Navigation Enhanced** - Download Manager accessible from toolbar
- **Permissions Added**
  - INTERNET permission for downloading audio files
  - FOREGROUND_SERVICE permission for future audio playback service

### Technical Details
- Audio source: EveryAyah.com API (128 kbps MP3 files)
- Storage location: Internal storage (`/data/data/com.example.quran/files/recitations/`)
- Estimated size: ~150-200 MB per reciter, ~300-400 MB total for both
- Download progress polling: 500ms interval for real-time updates
- File storage pattern: Zero-padded 3-digit surah numbers (001.mp3 - 114.mp3)
- Minimum file size validation: 50 KB to detect corrupted downloads
- Database entities: `RecitationEntity` with 9 fields
- Domain models: `Recitation` with `DownloadStatus` enum
- DAOs: `RecitationDao` with 16 query methods
- New packages created: `ui.downloadmanager`, `receiver`

### Notes
- Audio playback features are planned for a future release
- This version focuses on download management and offline storage
- Downloaded files are automatically deleted when app is uninstalled
- No external storage permissions required (uses internal storage)

## [1.5.3] - 2026-12-30

### Changed
- **Surah page header matches the surah list** - Same column order (number, name, verses, type) and column widths

### Fixed
- **Right-to-left layout in Arabic mode** - The surah page header now follows the selected language
- **Comment box Save button** - No longer covered by the keyboard
- **Image editor Save & Share button** - No longer hidden behind the navigation bar
- **Surah list header** - Dividers line up with the rows below, and "Verses" fits on one line
- **Release builds** - Added the missing R8 keep rules for loading the Quran text with Gson, and removed two unused dark-mode colours that failed lint

### Added
- Tests for the screens, adapters, settings, database, repository and JSON parsing (365 tests in total)

## [1.5.2] - 2026-02-24

### Changed
- **Home screen ayah info display updated with Quranic ornamental brackets** - Replaced regular parentheses with ﴿﴾
- **Surah list column order improved for better readability**
  - English (LTR): No | Surah | Verses | Type
  - Arabic (RTL): Type | Verses | Surah | No
- **Arabic header text updated in surah list**
  - Number column: "رقم" → "رقمها"
  - Type column: "نوع" → "البیان"
- **Column widths adjusted in surah list** - Number column increased, Type column decreased for better balance
- **Home screen RTL support improved** - Ayah info now properly displays right-to-left in Arabic mode

### Fixed
- **Surah name sorting bug fixed** - Now correctly sorts by English names in English mode and Arabic names in Arabic mode
- **Quranic ornamental bracket display fixed** - Brackets now display correctly as ﴾5﴿ in English mode with proper Unicode bidirectional formatting
- **Font consistency in home screen** - Ornamental brackets and ayah numbers now use Uthman Taha font matching the main ayah text

### Added
- **Custom font support in home screen ayah info** - SpannableString implementation for mixed font display (Uthman Taha for brackets/numbers, calligraphy for surah names)
- **Language-aware sorting in SurahListViewModel** - Added `setLanguage()` method to respect current language when sorting
- **Dynamic layout direction for surah list** - Headers and items automatically adjust to LTR/RTL based on language

### Technical Details
- Updated `HomeFragment.java` with CustomTypefaceSpan for mixed font styling
- Modified `SurahListViewModel.java` to use `getNameEnglish()` vs `getNameArabic()` based on language
- Removed hardcoded `layoutDirection="ltr"` from `header_surah_list.xml` to enable dynamic direction
- Applied Unicode bidirectional formatting characters (RLE, LRE, RLM) for proper bracket display
- Column weights adjusted: No (0.6→0.9), Type (1.0→0.7) in both header and item layouts

## [1.5.1] - 2026-02-24

### Changed
- **Tajweed highlighting default changed from ON to OFF** - Users can still enable it in settings
- Extracted `ArabicNumeralConverter` utility class to eliminate duplication across 5 files
- Created `AyahTextFormatter` utility for centralized text formatting and Tajweed application
- Created `AyahViewHelper` utility for common UI binding logic (Bismillah visibility, font sizes, typefaces, icon updates)
- Refactored `AyahAdapter` to use new utilities (reduced from 245 to 206 lines)
- Refactored `BookmarkedAyahAdapter` to use new utilities (reduced from 220 to 177 lines)
- Refactored `CommentedAyahAdapter` to use new utilities (reduced from 257 to 217 lines)
- Refactored `SurahAdapter` to use `ArabicNumeralConverter` (reduced from 171 to 158 lines)
- Refactored `HomeFragment` to use `ArabicNumeralConverter` and `AyahTextFormatter` (reduced from 141 to 114 lines)

### Added
- `ArabicNumeralConverter` utility class with comprehensive string and integer conversion methods
- `AyahTextFormatter` utility class for formatting ayah text with ornamental brackets and Tajweed styling
- `AyahViewHelper` utility class for common view operations (Bismillah visibility, font application, icon updates)
- 30 unit tests for `ArabicNumeralConverter` covering all conversion scenarios
- 20 unit tests for `AyahTextFormatter` covering text formatting and Tajweed application
- 33 unit tests for `AyahViewHelper` covering all view helper methods

### Technical Details
- Removed 160+ lines of duplicated code across 8 files
- Added 160 lines of well-tested utility code (100% test coverage on new utilities)
- Added 300+ lines of comprehensive unit tests (83 total test cases)
- Improved code maintainability through DRY (Don't Repeat Yourself) principle
- No functional changes - all existing features work identically
- Test coverage maintained above 80% threshold
- All adapter bind() methods simplified from ~40 lines to ~15 lines

## [1.5.0] - 2026-02-24

### Added
- Tajweed highlighting feature with traditional Mushaf al-Tajweed color scheme
- TajweedHelper utility class for detecting 7 Tajweed recitation rules
- Tajweed Highlighting toggle in settings (ON by default for new users)
- Support for Noon Sakinah rules: Iqlaab (purple) and Ikhfaa (orange)
- Support for Meem Sakinah rules: Idghaam Shafawi (dark green) and Ikhfaa Shafawi (orange)
- Qalqalah highlighting for ق ط ب ج د with Sukun (dark green)
- Madd (prolongation) highlighting for vowel letters (red)
- Heavy letter highlighting for ص ض ط ظ خ غ ق (blue)
- Lam in Allah's name highlighting (golden)
- Comprehensive unit tests for TajweedHelper (20 test cases covering all rules and edge cases)

### Changed
- Arabic text in AyahAdapter applies Tajweed colors when enabled
- Arabic text in BookmarkedAyahAdapter applies Tajweed colors when enabled
- Arabic text in CommentedAyahAdapter applies Tajweed colors when enabled
- Arabic text in HomeFragment random ayah applies Tajweed colors when enabled
- SettingsDialogFragment extended with Tajweed Highlighting section (On/Off toggle)
- SettingsManager extended with Tajweed toggle methods (getTajweed, setTajweed, isTajweedEnabled)

### Technical Details
- Character-by-character Unicode analysis with diacritic-aware parsing
- ForegroundColorSpan for colored text rendering via SpannableString
- Rule detection follows traditional Tajweed recitation standards
- Performance optimized with lazy evaluation during view binding
- Test coverage maintained at 80%+ with new TajweedHelper tests
- Color resources added for 7 Tajweed colors (consistent across light and dark themes)
- String resources added for Tajweed settings (tajweed_highlighting, tajweed_on, tajweed_off)

## [1.4.1] - 2026-02-24

### Added
- Resize text overlay using pinch-to-zoom gesture in image editor
- Rotate text overlay using two-finger rotation gesture in image editor
- Scale factor support (0.5x to 3.0x) for flexible text sizing
- Updated help text with gesture instructions: "Drag • Pinch to resize • Two fingers to rotate"

### Changed
- ImageView scaleType changed from `centerCrop` to `fitCenter` for accurate orientation display
- Text overlay now supports multi-touch gestures (drag, scale, rotate) simultaneously
- Scale and rotation parameters now applied to final saved image matching preview exactly

### Fixed
- Image preview orientation in edit mode now correctly displays landscape images
- ImageEditorActivity now uses EXIF-aware image loading to match final output orientation
- Preview and final saved image now show consistent orientation for all image types
- Text overlay transformations (scale, rotation) properly applied during image generation

## [1.4.0] - 2026-02-23

### Added
- Create Image feature for sharing ayahs as beautiful images with custom backgrounds
- New image creation icon (24dp) in ayah items for generating shareable images positioned after share icon
- Image picker with Camera and Gallery options for selecting background images
- ImageEditorActivity screen with draggable text positioning for customizing image layout
- Semi-transparent text background (50% black, 16dp rounded corners) for readability on any image background
- Automatic save to Pictures/Quran directory with MediaStore API for proper gallery integration
- Share functionality for generated images with Android share dialog
- Arabic text overlay using custom calligraphy font (uthmantaha.ttf) for authentic Quran text rendering
- Surah name and ayah number display on images below Arabic text
- FileProvider configuration for camera photo capture on Android 7+ (prevents FileUriExposedException)
- PermissionHelper utility for camera and storage permissions across different Android versions (API 23-34+)
- ImageOverlayHelper utility for Canvas-based image generation with text overlay
- Camera permission (android.permission.CAMERA) for taking photos with camera
- Read Media Images permission (android.permission.READ_MEDIA_IMAGES) for accessing gallery photos (Android 13+)
- Read External Storage permission (android.permission.READ_EXTERNAL_STORAGE) for accessing gallery photos (Android 12 and below)
- Write External Storage permission (android.permission.WRITE_EXTERNAL_STORAGE) for saving images (Android 9 and below)
- Scoped storage support for Android 10+ using MediaStore API with proper IS_PENDING flag handling
- Image scaling to max 2048x2048 pixels to prevent OutOfMemoryError with large images
- Progress indicator during image generation with AsyncTask background processing
- Text box padding (24dp) and positioning constraints to keep text within image bounds
- Multi-line text support with StaticLayout for proper Arabic text wrapping
- Maximum text width set to 80% of image width for proper readability

### Changed
- Updated ayah item layout to include create image icon positioned after share icon and before comment icon
- Extended AyahAdapter with OnCreateImageClickListener callback interface for image creation
- SurahDetailFragment now handles image picker and editor activity launches with ActivityResultLauncher
- Share icon constraint updated to position before create image icon instead of comment icon
- Comment icon constraint updated to position after create image icon instead of share icon

### Fixed
- Permission flow bug where camera/gallery would not launch immediately after granting permission on first attempt
- Replaced deprecated permission callback pattern with modern ActivityResultLauncher for reliable permission handling
- Image rotation bug where camera photos with EXIF orientation metadata would be misaligned with text overlay
- Implemented native ExifInterface (API 24+) to properly read and apply image rotation before text overlay
- Text overlay now correctly aligns with rotated camera images in all orientations (portrait, landscape, and flipped)

### Added Permissions
- CAMERA - For taking photos with device camera
- READ_MEDIA_IMAGES - For accessing gallery photos (Android 13+)
- READ_EXTERNAL_STORAGE - For accessing gallery photos (Android 12 and below)
- WRITE_EXTERNAL_STORAGE - For saving images (Android 9 and below)

## [1.3.0] - 2026-02-22

### Added
- Share functionality for individual ayahs to share through SMS, Bluetooth, or other installed apps
- Share icon (24dp filled) in ayah items positioned before comment and bookmark icons
- Share text includes Arabic text, English translation, ayah address (Surah name and ayah number), app name (Tilawah+), and GitHub repository link
- Android Intent chooser for selecting sharing method (SMS, Bluetooth, WhatsApp, email, etc.)
- Custom Arabic calligraphy font (`surah_names.ttf`) for displaying all 114 Surah names with beautiful glyphs
- SurahFontHelper utility class for managing surah font loading and unicode character mapping
- Unicode-based surah name display using Private Use Area characters (U+E900 to U+E972)
- Telegram-style overscroll navigation in Surah detail view for quick navigation between Surahs
- Pull down at bottom of Surah to navigate to next Surah (works for Surahs 1-113)
- Pull up at top of Surah to navigate to previous Surah (works for Surahs 2-114)
- Pull-to-reveal mechanism: page physically moves up/down during overscroll, revealing indicator in the space created
- Visual feedback indicators showing progress toward threshold (150dp) in revealed space
- Percentage display during overscroll with confirmation message when threshold is reached
- Haptic feedback vibration when navigation threshold is reached
- Smooth spring-back animation when releasing before threshold or canceling
- RecyclerView translation with background color to create physical pull effect
- Directional slide animations: next Surah slides up from bottom, previous Surah slides down from top
- Two separate navigation actions with matching animations for intuitive directional transitions

### Changed
- Updated ayah item layout to include share icon with proper constraint positioning
- Extended AyahAdapter to handle share icon click events with formatted share text
- Share icon uses primary color for filled appearance consistent with app theme
- Share text format now promotes the app with "Shared from Tilawah+" and GitHub link (https://github.com/Roohollah419/Quran)
- Bookmark and comment outline icons now use primary color (green) instead of text_secondary for better visibility in both light and dark themes
- All ayah action icons (share, comment, bookmark) now consistently use primary color regardless of their state
- All Arabic surah names throughout the app now display with custom calligraphy font for enhanced visual appeal
- Surah list, surah detail header, bookmarks, comments, and home screen now show decorative Arabic calligraphy for surah names
- Surah name font size increased by 1.5x compared to other text for better prominence and readability
- Share functionality continues to use plain text Arabic names for better compatibility across apps
- Comment dialog preserves plain text surah names for readability in dialog context
- Bookmark and comment views now show only surah name in address (ayah number removed to avoid redundancy since it appears in the ayah text)
- Comment dialog toolbar now has 32dp top margin to prevent title from overlapping with Android status bar icons
- Comment dialog button layout now has 32dp bottom margin to prevent save button from overlapping with Android navigation buttons
- Comment dialog title (Add Comment/Edit Comment) is now hidden for a cleaner interface
- Comment dialog toolbar background is now transparent with no elevation/shadow
- Comment dialog close button now uses primary color (green) for better visibility and consistency
- Bookmarks view title is now hidden for a cleaner, more spacious layout
- Comments view title is now hidden for a cleaner, more spacious layout
- RecyclerView content in bookmarks and comments now starts from the top of the screen

### Fixed
- Navigation bug where clicking comment icon from bookmarks view (and vice versa) did nothing
- Added missing navigation actions between bookmarksFragment and commentsFragment in nav_graph.xml
- Toolbar buttons now work correctly from all fragments including bookmarks and comments views
- Overscroll navigation bug where consecutive navigation in the same direction would alternate between two surahs
- surahNumber variable now updates when new surah data loads, ensuring correct sequential navigation
- Overscroll navigation race condition where navigation would sometimes fail to trigger
- Added overscroll direction tracking to prevent RecyclerView state changes from interfering with navigation
- Boundary checks now prevent overscroll indicators from appearing at first/last Surah

## [1.2.0] - 2026-02-22

### Added
- Bookmarks feature for saving favorite ayahs for quick access
- Bookmark icon (24dp outlined/filled) in ayah items that toggles between outline and filled state
- Bookmarks toolbar button (40dp filled icon) for quick access to all bookmarked ayahs
- Bookmarks list view showing all bookmarked ayahs with Arabic text, translation, and address
- Navigation from bookmarks list to specific ayah in surah detail view with automatic scrolling
- BookmarkManager utility class for managing bookmark storage using SharedPreferences
- Comments feature for adding personal notes to any ayah
- Comment icon (24dp outlined/filled) in ayah items that toggles between outline and filled state based on whether a comment exists
- Comment dialog for entering and editing comment text with Save and Delete buttons (max 500 characters)
- Comments toolbar button (40dp filled icon) positioned between bookmarks and settings for quick access to all comments
- Comments list view showing all commented ayahs with Arabic text, translation, address, and comment text
- Navigation from comments list to specific ayah in surah detail view with automatic scrolling
- Edit and delete functionality for comments directly from the comments list
- CommentManager utility class for managing comment storage using SharedPreferences with JSON serialization
- Theme-aware comment text display with subtle background and border styling
- Full test coverage for CommentManager and CommentsViewModel (80%+ line coverage maintained)

### Changed
- Updated ayah item layout to include bookmark and comment icons
- Extended AyahAdapter to handle bookmark and comment icon clicks and state updates
- Updated toolbar layout in activity_main.xml to include bookmarks and comments buttons
- Extended navigation graph with bookmarksFragment and commentsFragment destinations and navigation actions
- Updated ViewModelFactory to register BookmarksViewModel and CommentsViewModel for dependency injection

### Fixed
- Bookmark icon state synchronization in bookmark list view
- Navigation from bookmarked ayah to correct position in surah detail view

## [1.1] - 2026-02-21

### Added
- Consistent toolbar at the top of all pages for settings and future action buttons
- Smooth slide-up/slide-down animations for all navigation transitions (Skip, I'm Feeling Lucky, Settings, Surah navigation)
- Dialog animations for settings panel

### Changed
- Increased Arabic text size in Ayah detail cards from 20sp to 24sp base size
- Updated Surah List header to use surface color instead of primary green color, matching app theme
- Reduced Surah List header height from 52dp to 12dp for a more compact design
- Redesigned Surah Detail header to match Surah List row style exactly (same layout, height, and appearance)
- Updated Surah Detail header and list item font sizes to be consistent (18sp for names, 16sp for numbers)
- Adjusted toolbar spacing with 24dp top margin to prevent overlap with status bar
- Reduced toolbar height from 56dp to 40dp for a more compact appearance

### Fixed
- Settings dialog crash caused by missing color resource reference (replaced removed orange color with primary color)
- Removed elevation/shadow from settings dialog in both light and dark themes

### Removed
- Unused image resource `surah_frame.png` (179KB)
- Unused color resources: `orange`, `orange_light`
- Unused string resources: `welcome_message`, `total_surahs`, `view_surahs`, `apply`, `cancel`, `loading`, `error`

### Optimized
- Enabled resource shrinking and code minification for release builds
- Reduced APK size through removal of unused resources

## [1.0] - Initial Release

### Added
- Native Android Quran reading application
- Access to all 114 Surahs with 6,236 verses
- Arabic text with English translations
- Offline access through local Room database
- Light and dark theme support
- Font size customization (S, M, L, XL)
- Language selection (English/Arabic)
- Random Ayah display on home screen
- Surah list with search and filtering
- Detailed Surah view with all verses
- Material Design UI with green theme
- GitHub repository link in settings
