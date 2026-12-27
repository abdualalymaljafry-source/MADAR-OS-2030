# نهضة المسلم — Nahda Royal Experience (v0.7)

Approved display identity replaces MADAR in the active Android interface. This is a visual integration branch, not a new app or a production release.

- Base: `development/v0.6-open-source-integration`, commit `2651b2074aacea270b92c1b9e7987bbdb2d7f224`.
- Branch: `development/v0.7-nahda-royal-experience`.
- Name: نهضة المسلم / Nahdat Al-Muslim; Arabic/English and RTL/LTR remain supported.
- Brand: emerald #12483F, night #091B20, gold #D5AD59, ivory #F4EBDD, sapphire #234267. Slogan: علمٌ يرتقي بك، وعملٌ يصنع مستقبلك.
- Original emblem: an eight-point geometric frame around an open book and rising light; launcher uses an adaptive icon. The historical logo resource remains in source.
- Home: nine existing destinations, new colored gradient medallions, native Lucide vector artwork, correctly directed chevrons, responsive single-column layout for narrow displays or increased font scale. The existing search and all existing section workflows remain active. Hero counters use the actual loaded catalog and private records; unavailable/loading values use an em dash, not synthetic data.
- Motion: finite 260 ms emblem reveal and 100 ms press/tilt response using existing Compose animation APIs and the system animation scale. Settings adds a persistent Reduce motion switch for new decorative motions and existing card expansion/record color animations. No continuous decoration, Lottie/Rive SDK, new network request or new runtime dependency.
- Assets: exact pinned Lucide 1.96.0 source (ISC/retained Feather MIT notices); conversions and SHA-256 in `reference/v07-lucide-assets.json`. Existing Noto Sans Arabic and license are reused.
- Preservation: app ID `com.madar.os`, internal Gradle project name, database names, storage preferences, backup file format, historical export names and remote repository URL retain compatibility. Internal versionCode/versionName remain 4/0.4.0-recovery pending a separately approved release/version upgrade. No data migration, destructive fallback, permissions, dependency or release gate change; source catalog stays byte-identical.
- Device QA: test the nine navigation tiles, persistent motion setting, first-launch math workflow, RTL/LTR, font scale, adaptive icon on launchers, animation scale 0, dark/light contrast and TalkBack on Android. Actual screenshots and instrumented results are required before accepting the visual design. Source contrast tests are not device accessibility certification.

See TEST_REPORT.md and RELEASE_READINESS.md for actual evidence and remaining release blockers.
