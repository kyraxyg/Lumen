<p align="center"><img src="docs/logo/icon-512.png" width="128" alt="Lumen logo"></p>

<h1 align="center">Lumen · Odin edition</h1>

<p align="center">
  <a href="https://github.com/kyraxyg/Lumen/releases"><img src="https://img.shields.io/github/v/release/kyraxyg/Lumen?include_prereleases&amp;style=for-the-badge&amp;label=Get%20Lumen%20Odin%20edition&amp;labelColor=202938&amp;color=9CCBFF" height="28" alt="Get the latest Lumen, Odin edition build"></a> <a href="https://github.com/mattxslv/Lumen"><img src="https://img.shields.io/badge/Based%20on-Lumen%202.1.1-9CCBFF?style=for-the-badge&amp;labelColor=202938" height="28" alt="Based on Lumen 2.1.1 by mattxslv"></a> <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-9CCBFF?style=for-the-badge&amp;labelColor=202938" height="28" alt="Code license: MIT"></a> <a href="https://github.com/kyraxyg/Lumen/releases"><img src="https://img.shields.io/github/downloads/kyraxyg/Lumen/total?style=for-the-badge&amp;label=Downloads&amp;labelColor=202938&amp;color=9CCBFF" height="28" alt="Total file downloads across this edition's releases"></a>
</p>

<p align="center">
  <b>The console-style Android launcher, tuned for the AYN Odin 3.</b><br>
  A fork of <a href="https://github.com/mattxslv/Lumen">Lumen by mattxslv</a> that keeps everything you love about it and adds<br>
  six languages, automatic per-game ClusterTune profiles, family profiles with PINs, iiDB art for your ROMs and more.
</p>

<p align="center">
  <a href="#whats-new-in-the-odin-edition">What's new</a> ·
  <a href="#lumen-vs-lumen-odin-edition">Compare</a> ·
  <a href="#install">Install</a> ·
  <a href="#everything-from-lumen">Lumen's features</a> ·
  <a href="https://github.com/kyraxyg/Lumen/issues">Report a bug</a> ·
  <a href="CHANGELOG.md">Changelog</a>
</p>

<p align="center">
  <img src="docs/odin/turkish-home.jpg" alt="Lumen, Odin edition's Spotlight home in Turkish on the AYN Odin 3" width="100%">
</p>

> **This is a fork.** Lumen, Odin edition is a community edition of [mattxslv/Lumen](https://github.com/mattxslv/Lumen),
> built and tested on the AYN Odin 3 Max. Every upstream release is merged in, so you never miss what Lumen gets; the
> features below are what this edition adds on top. Please report problems with this edition
> [here](https://github.com/kyraxyg/Lumen/issues), not to the upstream project.

## What's new in the Odin edition

### Speaks your language

Lumen now comes in **English, Türkçe, Italiano, Español, Français and Deutsch**. Pick one in
**Settings → System → Language**, or let Lumen follow your device; it's Android's own per-app language, so
Settings → Apps → Lumen → Language works too. Dates, play times, genres and the Activity page all follow your choice,
and it sticks, even after a game changes the screen. Game names, descriptions, news and achievements always show
exactly as written.

<table>
  <tr>
    <td width="50%"><img src="docs/odin/turkish-settings.jpg" alt="Home screen settings in Turkish"><p align="center"><sub><b>Settings in Türkçe</b></sub></p></td>
    <td width="50%"><img src="docs/odin/turkish-home.jpg" alt="Spotlight in Turkish"><p align="center"><sub><b>Spotlight in Türkçe</b> Play, Details and figures in your language</sub></p></td>
  </tr>
</table>

### The right performance profile for every game, automatically

Choose your thermal companion in **Settings → System → Thermal management tool**: PULSE or
[ClusterTune](https://github.com/kyraxyg/clustertune).

With ClusterTune, every game can have **its own CPU, GPU and fan profile**, ROMs and PC streaming games included. The
moment you press Play, Lumen hands the game's profile to the app that runs it (the game, the emulator or the PC
runner); come back to Lumen and that app's own setting is restored, so every game in the same emulator keeps its own
profile. Lumen even has a calm profile of its own while you browse (Settings → System → Lumen's profile). Your saved
ClusterTune tuning is never overwritten.

### A home for the whole family

- Every player gets a profile, and each profile can have its own **PIN**.
- The **first profile is the admin**: its PIN is the parental PIN, and it can't be turned into a kids' profile or removed.
- **Kids' profiles see only games the admin approved** (Game options → *Approved for kids*), with a daily play time
  limit and the admin's PIN to leave. Their lists, Activity, suggestions and *More like this* show only their games,
  and empty tabs and collections are hidden.
- *Who's playing?* at start-up can't be skipped without signing in.

<table>
  <tr>
    <td width="50%"><img src="docs/odin/profile-pin.jpg" alt="Profile PIN pad"><p align="center"><sub><b>Profile PIN</b> Controller-friendly PIN pad</sub></p></td>
    <td width="50%"><img src="docs/odin/quick-panel.jpg" alt="Quick panel"><p align="center"><sub><b>Quick panel</b> Profile, settings and more one press away</sub></p></td>
  </tr>
</table>

### Beautiful art for your ROMs, from iiDB

Add your own [iiDB](https://iisu.network) key (on the setup check, or **Settings → Art and Downloads → Add iiDB key**)
and your ROM collection fills with box art, backgrounds and logos from iiSU's game database; other games get its art
when no other source found any. The key is checked when you save it. Not the right picture? **Game options → Artwork**
lets you choose the cover, tile, background and logo from iiDB yourself, and **Y** searches a different name when a game
was matched wrong.

### More Switch choices

**Lemon** and **Lemon Nightly** join Eden and Eden Nightly for your `switch` dumps (`.nsp`, `.xci`). *Play with* and
platform icons are now a simple one-tap list of radio buttons.

### Closing a game means closed

**Close game** checks that the game has really stopped (and tries once more if it hasn't), and **Now Playing** clears
itself as soon as Android shows the game is gone, no Shizuku needed.

<p align="center"><img src="docs/odin/now-playing.jpg" alt="Now Playing with Resume and Close game" width="70%"></p>

### Smoother with a controller

Focus never gets lost when you move fast or a game is hidden, held D-pad directions stop before they run into the next
menu, and L1 / R1 skip past empty tabs.

### Always in step with upstream

Includes Lumen 2.1.1 and upstream fixes that hadn't shipped yet: artwork now saves for shortcuts and ROMs with very
long names, and Shizuku pause and resume no longer gets stuck. Versions are named after the upstream release they're
built on, plus an `+odin.N` suffix (for example `2.1.1+odin.1`).

## Lumen vs. Lumen, Odin edition

| | Lumen (upstream) | Lumen, Odin edition |
|---|:---:|:---:|
| Four home layouts, themes, store, achievements, trailers | ✅ | ✅ |
| Every upstream release merged in | ✅ | ✅ |
| Languages | English | English, Türkçe, Italiano, Español, Français, Deutsch |
| Thermal tool choice (PULSE / ClusterTune) | | ✅ |
| Automatic per-game ClusterTune profiles, ROMs and PC games included | | ✅ |
| Profile PINs, admin profile, kids see only approved games | | ✅ |
| iiDB art for ROMs, pick art from iiDB, search another name | | ✅ |
| Lemon and Lemon Nightly for Switch | | ✅ |
| Verified Close game, self-clearing Now Playing | | ✅ |
| Controller focus and held-button fixes | | ✅ |
| Tested on | many devices | AYN Odin 3 Max |

## Install

1. Download the APK (`Lumen-<version>.apk`) from this repository's [Releases](https://github.com/kyraxyg/Lumen/releases)
   page and open it on your device. Builds are published as **pre-releases** and install as updates over each other.
   Using [Obtainium](https://github.com/ImranR98/Obtainium)? Add `https://github.com/kyraxyg/Lumen` and turn on
   *Include prereleases*.
2. Open Lumen from your app drawer. It runs as a normal app and walks you through the rest: your game sources, Usage
   access for play time, and the loading cover.
3. To make it your home screen: Lumen's **Settings → Use Lumen as home**.

The Odin edition installs as its own app (`dev.odinportal.lumen.home.dev`), right next to upstream Lumen, so you can
keep both and try it without losing anything.

Works on Android 13 or newer, best with a controller. The layout scales to fit handhelds, phones and tablets, from
small 4:3 screens to large 16:10 ones. Nothing to root, unlock or flash. [Shizuku](https://shizuku.rikka.app) is optional.

Where games come from: Android games and any app you add from Apps, GameNative, DroidDeck, PC streaming through
Moonlight or Artemis (Sunshine, Apollo, Vibepollo, with Playnite and folder games added for you), a ROMs folder for
emulators (RetroArch, Dolphin, DuckStation, NetherSX2, PPSSPP, melonDS, Azahar, Flycast, Eden, and Switch ports in
Peanuts Native or Banana Native), a RomM server, and any app's home screen shortcuts. Group them your way with
platforms of your own (Game options → Platform).

Back to the stock launcher: Android **Settings → Apps → Default apps → Home app**. If Lumen stops several times in a
row, a recovery screen opens instead. No account, no telemetry: [PRIVACY.md](PRIVACY.md) lists what goes online.

## Everything from Lumen

Everything below comes from upstream Lumen and works the same in this edition.

### In motion

<table>
  <tr>
    <td width="50%"><img src="docs/readme/spotlight.gif" alt="Spotlight"><p align="center"><sub><b>Spotlight</b> One row: your cards, then your games</sub></p></td>
    <td width="50%"><img src="docs/readme/trailer.gif" alt="Trailers"><p align="center"><sub><b>Trailers</b> Rest on a game and its trailer plays</sub></p></td>
  </tr>
  <tr>
    <td width="50%"><img src="docs/readme/collection.gif" alt="Shelf"><p align="center"><sub><b>Shelf</b> The whole library on one row, filtered with L2 / R2</sub></p></td>
    <td width="50%"><img src="docs/readme/sources.gif" alt="Sources"><p align="center"><sub><b>Sources</b> L1 / R1: Android, GameNative, DroidDeck, Moonlight, emulators</sub></p></td>
  </tr>
  <tr>
    <td width="50%"><img src="docs/readme/launch.gif" alt="Play"><p align="center"><sub><b>Play</b> The game's art fades in at once and stays until the game is really on screen</sub></p></td>
    <td width="50%"><img src="docs/readme/store.gif" alt="Store"><p align="center"><sub><b>Store</b> Free games and sales from Steam, Epic, GOG and Xbox</sub></p></td>
  </tr>
  <tr>
    <td width="50%"><img src="docs/readme/profile.gif" alt="Profile and achievements"><p align="center"><sub><b>Your profile</b> Achievements, switching and editing from the top bar</sub></p></td>
    <td width="50%"><img src="docs/readme/search.gif" alt="Find a game"><p align="center"><sub><b>Find a game</b> Type and it's there</sub></p></td>
  </tr>
</table>

### Screens

Four home layouts, picked in Settings → Home Screen → Layout (with a full-screen preview of each):

<table>
  <tr>
    <td width="50%"><img src="docs/screenshots/spotlight.png" alt="Spotlight"><p align="center"><sub><b>Spotlight</b> Your cards and games on one row, the trailer beside the focused game</sub></p></td>
    <td width="50%"><img src="docs/screenshots/library.png" alt="Library"><p align="center"><sub><b>Library</b> A PS5-style grid with the focused game's logo, figures and achievements</sub></p></td>
  </tr>
  <tr>
    <td width="50%"><img src="docs/screenshots/shelf.png" alt="Shelf"><p align="center"><sub><b>Shelf</b> Selene's Collection: the game's art, logo and figures over a row of covers</sub></p></td>
    <td width="50%"><img src="docs/screenshots/artbook.png" alt="Art Book"><p align="center"><sub><b>Art Book</b> Slanted pixel-art panels for every source, console and collection</sub></p></td>
  </tr>
</table>

<table>
  <tr>
    <td width="50%"><img src="docs/screenshots/details.png" alt="Game details"><p align="center"><sub><b>Details</b></sub></p></td>
    <td width="50%"><img src="docs/screenshots/store.png" alt="Store"><p align="center"><sub><b>Store</b></sub></p></td>
  </tr>
  <tr>
    <td width="50%"><img src="docs/screenshots/profile-menu.png" alt="Profile menu"><p align="center"><sub><b>Profile menu</b></sub></p></td>
    <td width="50%"><img src="docs/screenshots/achievements.png" alt="Achievements"><p align="center"><sub><b>Achievements</b></sub></p></td>
  </tr>
  <tr>
    <td width="50%"><img src="docs/screenshots/trophies.png" alt="A game's achievements"><p align="center"><sub><b>A game's achievements</b></sub></p></td>
    <td width="50%"><img src="docs/readme/intro.gif" alt="Lumen starting up"><p align="center"><sub><b>Start-up</b></sub></p></td>
  </tr>
  <tr>
    <td width="50%"><img src="docs/screenshots/activity.png" alt="Activity"><p align="center"><sub><b>Activity</b></sub></p></td>
    <td width="50%"><img src="docs/screenshots/themes.png" alt="Themes"><p align="center"><sub><b>Themes</b></sub></p></td>
  </tr>
</table>

### Themes

**23 color themes**, dark and light, each with its own wallpaper (Lumen's own has a moving backdrop). Pick one per
profile; every screen follows it.

![All themes](docs/readme/themes-strip.jpg)

![Avatars](docs/readme/avatars.jpg)

## Building from source

JDK 17 or newer and the Android SDK with platform 37.2.

```bash
./gradlew :app:assembleDebug   # installs next to a release build as dev.odinportal.lumen.home.dev
```

Release builds: [docs/RELEASING.md](docs/RELEASING.md).

## Development

Lumen, Odin edition is developed on `main` in this repository and tested on an AYN Odin 3 Max. Bugs and ideas for this
edition go to [this repository's issues](https://github.com/kyraxyg/Lumen/issues). New UI text needs an entry in every
file under `tools/l10n/` (see `tools/l10n/generate.py`).

Upstream Lumen started as mattxslv's personal project: the Selene experience they wanted on their handheld. Upstream
fixes and releases are merged here as they come out.

## Credits

**Lumen** is created by [Matthew Silva (mattxslv)](https://github.com/mattxslv): this edition is built on their work and
wouldn't exist without it. If you enjoy Lumen, star and follow [the original project](https://github.com/mattxslv/Lumen).
Odin edition additions by [kyraxyg](https://github.com/kyraxyg). Game art for ROMs from [iiDB](https://iisu.network) by iiSU.

Lumen's look recreates [Selene](https://github.com/mattxslv/Selene) (MIT), by the same author. Sounds: Selene's menu
sounds from SQUARE ENIX games, (c) SQUARE ENIX. Music: Selene's soundtrack. Avatars: Xbox gamer pictures, property of
Microsoft and the respective game publishers. Wallpapers: Selene's, from the theme collection of
[Omarchy](https://github.com/basecamp/omarchy) and its contributors, each the property of its artist. Font:
[Noto Sans](https://notofonts.github.io) (SIL OFL 1.1). Game info from [IGDB](https://www.igdb.com) (via Playnite's
service) and [RAWG](https://rawg.io) through Lumen's own relay, artwork from Steam and
[SteamGridDB](https://www.steamgriddb.com), deals from [CheapShark](https://www.cheapshark.com), GameNative
compatibility from GameNative's public [compatibility list](https://github.com/GameNative/gamenative-compat). The AYN
PServer connection is adapted from [ClusterTune](https://github.com/AurelioB/ClusterTune) by Aurelio Bernal (MIT, see
[privileged/NOTICE](privileged/NOTICE)). Built with AndroidX and Jetpack Compose, Media3, Coil, Room, ZXing
(Apache-2.0) and the Shizuku API. Lumen is not affiliated with or endorsed by AYN, Valve/Steam, Sony, SQUARE ENIX,
Microsoft, Epic Games or GOG. All trademarks and game art belong to their owners.

The Art Book layout recreates [Art Book Next](https://github.com/anthonycaccese/art-book-next-es-de) by Anthony
Caccese and ships its system artwork and logos (most logos modified from Dan Patrick's redrawn console logos; some
artwork by theUnBurn) under [CC BY-NC-SA 2.0](https://creativecommons.org/licenses/by-nc-sa/2.0/), not MIT: see
[app/src/main/assets/artbook/LICENSE.txt](app/src/main/assets/artbook/LICENSE.txt).

## License

The code is [MIT](LICENSE). Copyright (c) 2026 Matthew Silva. The Art Book artwork and logos in
`app/src/main/assets/artbook/` are CC BY-NC-SA 2.0 (see Credits).
