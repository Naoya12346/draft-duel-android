# Draft Duel — 2 Player Football Draft (Android)

A fully offline, local 2-player football draft game built natively with **Kotlin + Jetpack Compose**.

Spin team/era reels, place players into formation slots, battle through 12 game modes, run 6 auction formats, simulate a full match with penalties, and track achievements, history and head-to-head — all on one phone.

## Features

- **12 game modes**: Classic, National, Club, Auction, Blind Draft, Salary Cap, Chemistry, Speed Draft, Legends, Era Clash, Best of 3, Mystery.
- **7 formations**: 4-3-3, 4-4-2, 3-5-2, 4-2-3-1, 4-2-4, 5-3-2, 3-4-3 with position compatibility.
- **Animated draft**: spinning TEAM/ERA reels, re-spins, player sheet with ALL/GK/DEF/MID/FWD tabs, pulsing valid slots, card-style player rows, speed timer with auto-pick.
- **Auction suite**: Classic open bidding, Sealed secret bids (pass-the-phone), Dutch dropping price, Power cards (Snatch / Half Price / Tax), Hot lots (+4 OVR), Mystery lots.
- **Match engine**: minute-by-minute simulation, possession, shots, xG, corners, fouls, cards, commentary, skip, penalty shootouts and sudden death.
- **Meta**: daily challenge with streak, achievements, match history, H2H, coins, level, editable player names, share result via clipboard.
- **Admin panel**: search players, exclude/restore, add custom players (single + bulk), JSON backup/restore, reset.
- **Polish**: screen crossfades, press springs, haptics, animated progress bars, sold stamp, confetti, toast messages, lite mode / reduced motion.
- **Offline**: bundled squad database (53 national + 30 club squads, 800+ players), no backend.

## Build

Requirements: JDK 17, Android SDK 35.

```bash
gradle :app:assembleDebug
# APK -> app/build/outputs/apk/debug/app-debug.apk
```

Or open the project folder in Android Studio (Ladybug or newer) and press Run.

### GitHub Actions

Every push to `main` builds the debug APK and uploads it as the `draft-duel-debug` artifact.

## Admin

Settings → Admin panel. Default password: `duel2026`.

## Project layout

```
app/src/main/java/com/draftduel/
  MainActivity.kt          app entry, navigation crossfade, back handling
  data/Models.kt           players, squads, formations, position rules, stats, prices
  data/Store.kt            SharedPreferences persistence
  game/Game.kt             draft engine, modes, chemistry, economy, achievements
  game/Auction.kt          all six auction formats
  game/Match.kt            match + penalty simulation
  ui/Theme.kt              colors, typography, tokens
  ui/Components.kt         buttons, cards, pitch, reels, toast, confetti
  ui/SetupScreens.kt       home, modes, teams, formation, settings, achievements, history, admin
  ui/DraftScreen.kt        spin/pick/pitch flow
  ui/AuctionScreens.kt     auction setup, live auction, sold screen
  ui/MatchScreens.kt       match day, shootout, full time
app/src/main/assets/       seed national + club squad data
```

## Notes

- 100% local: state is stored in SharedPreferences (`draft_duel`).
- Portrait-first, safe-area aware, 44dp+ touch targets.
- Cards and crests use bundled emoji/SVG-style rendering, so the game works with no network.
