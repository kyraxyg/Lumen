<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/logo/yasmin-logo-dark.svg">
    <img src="docs/logo/yasmin-logo.svg" width="300" alt="Yasmin: a white jasmine over the sea under a rising sun, a tiny game console on every petal">
  </picture>
</p>

<p align="center">
  <b>A console-style Android home screen for your games, in six languages, tuned for the AYN Odin 3.</b><br>
  Yasmin is a fork of <a href="https://github.com/mattxslv/Lumen">Lumen by mattxslv</a>: everything Lumen does, plus the best of
  the other Lumen forks, plus a lot of its own.
</p>

<p align="center">
  <a href="https://github.com/kyraxyg/Yasmin/releases/latest"><img src="https://img.shields.io/github/v/release/kyraxyg/Yasmin?style=for-the-badge&amp;label=Download&amp;labelColor=14314B&amp;color=D8A23C" height="28" alt="Download the latest Yasmin release"></a>
  <img src="https://img.shields.io/badge/Languages-EN%20%C2%B7%20TR%20%C2%B7%20IT%20%C2%B7%20ES%20%C2%B7%20FR%20%C2%B7%20DE-3F6E3C?style=for-the-badge&amp;labelColor=14314B" height="28" alt="Languages: English, Turkish, Italian, Spanish, French, German">
  <a href="https://github.com/mattxslv/Lumen"><img src="https://img.shields.io/badge/Fork%20of-Lumen%202.1.1-4F86A8?style=for-the-badge&amp;labelColor=14314B" height="28" alt="A fork of Lumen 2.1.1 by mattxslv"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-4F86A8?style=for-the-badge&amp;labelColor=14314B" height="28" alt="Code license: MIT"></a>
</p>

<p align="center">
  <a href="#what-yasmin-adds-to-lumen">What's different</a> ·
  <a href="#six-languages">Languages</a> ·
  <a href="#backported-from-other-lumen-forks">Backports</a> ·
  <a href="#install">Install</a> ·
  <a href="#everything-from-lumen">Lumen's features</a> ·
  <a href="CHANGELOG.md">Changelog</a> ·
  <a href="https://github.com/kyraxyg/Yasmin/issues">Report a bug</a>
</p>

<p align="center">
  <img src="docs/odin/turkish-home.jpg" alt="Yasmin's Spotlight home in Turkish on the AYN Odin 3" width="100%">
</p>

> **Yasmin is a fork of [Lumen](https://github.com/mattxslv/Lumen).** It was called *Lumen, Odin edition* until
> 1.0.0. Lumen is mattxslv's controller-first launcher that recreates their Selene theme for Playnite; Yasmin keeps all
> of it, merges every upstream release, and adds what's listed below. Please report problems with Yasmin
> [here](https://github.com/kyraxyg/Yasmin/issues), not to the upstream project.

## What Yasmin adds to Lumen

Everything in this table that Lumen doesn't have was built for Yasmin or brought in from another Lumen fork.

| | Lumen 2.1.1 | Yasmin 1.0.0 |
|---|:---:|:---:|
| Four home layouts, 23 themes, store, achievements, trailers, Quick Access Menu | ✅ | ✅ |
| **Languages** | English | **English, Türkçe, Italiano, Español, Français, Deutsch** |
| Thermal tool choice: PULSE or ClusterTune | | ✅ |
| Automatic per-game ClusterTune profiles, ROMs and PC games included | | ✅ |
| Profile PINs, admin profile, kids see only approved games | | ✅ |
| iiDB art for ROMs, choose art from iiDB, search another name | | ✅ |
| Lemon and Lemon Nightly for Switch | | ✅ |
| PS3, Wii U, Xbox 360, Xbox, Winlator and ARMSX2 *(backport)* | | ✅ |
| RetroArch core per system and per game *(backport)* | | ✅ |
| ZIP / 7z ROMs and compressed 3DS formats *(backport)* | | ✅ |
| Faster library refresh and filtering *(backport)* | | ✅ |
| Verified Close game, self-clearing Now Playing | | ✅ |
| Controller focus and held-button fixes | | ✅ |
| Upstream fixes not yet released by Lumen (long art names, Shizuku pause) | | ✅ |
| Updates and bug reports | mattxslv/Lumen | kyraxyg/Yasmin |
| Tested on | many devices | AYN Odin 3 Max |

## Six languages

Yasmin speaks **English, Türkçe, Italiano, Español, Français and Deutsch**, every menu, hint and message. Pick one in
**Settings → System → Language**, or let Yasmin follow your device; it's Android's own per-app language, so Android
Settings → Apps → Yasmin → Language works too. Dates, play times, genres and the Activity page follow your choice, and
it sticks, even after a game changes the screen. Game names, descriptions, news and achievements always show exactly
as written.

<table>
  <tr>
    <td width="50%"><img src="docs/odin/turkish-settings.jpg" alt="Home screen settings in Turkish"><p align="center"><sub><b>Settings in Türkçe</b></sub></p></td>
    <td width="50%"><img src="docs/odin/turkish-home.jpg" alt="Spotlight in Turkish"><p align="center"><sub><b>Spotlight in Türkçe</b> Play, Details and figures in your language</sub></p></td>
  </tr>
</table>

Want another language? Every text lives in one file per language under [`tools/l10n/`](tools/l10n); add a file and
open a pull request.

## Built for the Odin 3

### The right performance profile for every game, automatically

Choose your thermal companion in **Settings → System → Thermal management tool**: PULSE or
[ClusterTune](https://github.com/kyraxyg/clustertune). With ClusterTune, every game can have **its own CPU, GPU and fan
profile**, ROMs and PC streaming games included. The moment you press Play, Yasmin hands the game's profile to the app
that runs it (the game, the emulator or the PC runner); come back and that app's own setting is restored, so every game
in the same emulator keeps its own profile. Yasmin has a calm profile of its own while you browse (Settings → System →
Yasmin's profile), and your saved ClusterTune tuning is never overwritten.

### A home for the whole family

- Every player gets a profile, and each profile can have its own **PIN**.
- The **first profile is the admin**: its PIN is the parental PIN, and it can't become a kids' profile or be removed.
- **Kids' profiles see only games the admin approved** (Game options → *Approved for kids*), with a daily play time
  limit. Their lists, Activity, suggestions and *More like this* show only their games; empty tabs hide themselves.
- *Who's playing?* at start-up can't be skipped without signing in.

<table>
  <tr>
    <td width="50%"><img src="docs/odin/profile-pin.jpg" alt="Profile PIN pad"><p align="center"><sub><b>Profile PIN</b> Controller-friendly PIN pad</sub></p></td>
    <td width="50%"><img src="docs/odin/quick-panel.jpg" alt="Quick panel"><p align="center"><sub><b>Quick panel</b> Profile, settings and more one press away</sub></p></td>
  </tr>
</table>

### Beautiful art for your ROMs, from iiDB

Add your own [iiDB](https://iisu.network) key (on the setup check, or **Settings → Art and Downloads → Add iiDB key**)
and your ROM collection fills with box art, backgrounds and logos from iiSU's game database. Not the right picture?
**Game options → Artwork** lets you choose the cover, tile, background and logo yourself, and **Y** searches a different
name when a game was matched wrong.

### More systems, more emulators

- **Switch:** Lemon and Lemon Nightly join Eden and Eden Nightly, in a clear one-tap *Play with* list.
- **PS3** (aPS3e, ARMSX3, EmuCoreC), **Wii U** (Cemu), **Xbox 360** (XenDroid+, XenDroid, aX360e, Xenra), **Xbox**
  (hakuX, X1 BOX, Xenra), **Windows games** through Winlator shortcuts and **ARMSX2** for PS2.
- **RetroArch core per system** (Settings → Emulators) or **per game** (Game options → Core).
- **ZIP and 7z ROMs** for cartridge systems, and Azahar's compressed 3DS formats.

### Closing a game means closed

**Close game** checks that the game has really stopped (and tries once more if it hasn't), and **Now Playing** clears
itself as soon as Android shows the game is gone, no Shizuku needed. Focus never gets lost when you move fast or hide a
game, held D-pad directions stop before they run into the next menu, and L1 / R1 skip past empty tabs.

<p align="center"><img src="docs/odin/now-playing.jpg" alt="Now Playing with Resume and Close game" width="70%"></p>

## Backported from other Lumen forks

Lumen has a lively family of forks. Yasmin picks the safest, most useful work from them; every cherry-picked commit keeps
its author. Thank you all!

| From | What it brings | Commit |
|---|---|---|
| [howtheflip](https://github.com/howtheflip/Lumen) | ZIP and 7z ROMs for cartridge systems; Azahar's zcci, zcxi, z3dsx | [cacc504](https://github.com/howtheflip/Lumen/commit/cacc5043a4771c84149b195959e6319f1905821f) |
| [howtheflip](https://github.com/howtheflip/Lumen) | Trailers fit without cropping or stretching | [09494ec](https://github.com/howtheflip/Lumen/commit/09494ec40e1dbdab61ba0d9fa351bac4b3302888) |
| [howtheflip](https://github.com/howtheflip/Lumen) | Fast filtering of large console libraries | [ad70c3e](https://github.com/howtheflip/Lumen/commit/ad70c3e04b1b6dd4ead414f6cc49cad76a8eb7f5) |
| [JohnBarbounis](https://github.com/JohnBarbounis/Lumen) | Manually added Android games follow app updates and uninstalls | [a56f64d](https://github.com/JohnBarbounis/Lumen/commit/a56f64d1ccbfa7702d6381eb426de14bea306f7c) |
| [quinoesteban555](https://github.com/quinoesteban555/Lumen) | Returning home no longer rewrites every game | [dc788d9](https://github.com/quinoesteban555/Lumen/commit/dc788d914e2550c9e29bab183439aa27b9bb6920) |
| [quinoesteban555](https://github.com/quinoesteban555/Lumen) | PS3, Wii U, Xbox 360, Xbox, Winlator and ARMSX2 (ported by hand) | [tree](https://github.com/quinoesteban555/Lumen/tree/1b364df7950c517d057c9ced3b2a54a431d5bec4) |
| [RunAway189](https://github.com/RunAway189/Lumen) | RetroArch core per system and per game | [26a0415](https://github.com/RunAway189/Lumen/commit/26a04154a75c44532a2f7329fb6c974ebbcffaba) |

From upstream Lumen itself, Yasmin also carries two fixes that weren't released yet: artwork saving for very long names
([#17](https://github.com/mattxslv/Lumen/pull/17)) and Shizuku pause and resume ([#18](https://github.com/mattxslv/Lumen/pull/18)).

## Install

1. Download `Yasmin-<version>.apk` from the [latest release](https://github.com/kyraxyg/Yasmin/releases/latest) and open it on your device. Using
   [Obtainium](https://github.com/ImranR98/Obtainium)? Add `https://github.com/kyraxyg/Yasmin`.
2. Open Yasmin from your app drawer. It walks you through the rest: your game sources, Usage access for play time, and
   the loading cover.
3. To make it your home screen: Yasmin's **Settings → Use Yasmin as home**.

Coming from *Lumen, Odin edition*? Yasmin installs over it as an update, so your profiles, library and play history
stay. Yasmin installs as its own app (`dev.odinportal.lumen.home.dev`), right next to upstream Lumen, so you can keep
both. Updates arrive in Settings → Check for updates.

Works on Android 13 or newer, best with a controller. The layout scales to fit handhelds, phones and tablets. Nothing to
root, unlock or flash. [Shizuku](https://shizuku.rikka.app) is optional.

Where games come from: Android games and any app you add from Apps, GameNative, DroidDeck, PC streaming through
Moonlight or Artemis (Sunshine, Apollo, Vibepollo, with Playnite and folder games added for you), a ROMs folder for
emulators (RetroArch, Dolphin, DuckStation, NetherSX2, PPSSPP, melonDS, Azahar, Flycast, Eden, Lemon, Cemu, aPS3e and
more), a RomM server, and any app's home screen shortcuts.

Back to the stock launcher: Android **Settings → Apps → Default apps → Home app**. If Yasmin stops several times in a
row, a recovery screen opens instead. No account, no telemetry: [PRIVACY.md](PRIVACY.md) lists what goes online.

## Everything from Lumen

Everything below comes from upstream Lumen and works the same in Yasmin.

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
    <td width="50%"><img src="docs/readme/intro.gif" alt="Starting up"><p align="center"><sub><b>Start-up</b></sub></p></td>
  </tr>
  <tr>
    <td width="50%"><img src="docs/screenshots/activity.png" alt="Activity"><p align="center"><sub><b>Activity</b></sub></p></td>
    <td width="50%"><img src="docs/screenshots/themes.png" alt="Themes"><p align="center"><sub><b>Themes</b></sub></p></td>
  </tr>
</table>

### Themes

**23 color themes**, dark and light, each with its own wallpaper (Selene's own has a moving backdrop). Pick one per
profile; every screen follows it.

![All themes](docs/readme/themes-strip.jpg)

![Avatars](docs/readme/avatars.jpg)

## Building from source

JDK 17 or newer and the Android SDK with platform 37.2.

```bash
./gradlew :app:assembleDebug   # the build every release ships: dev.odinportal.lumen.home.dev
```

Releases are published by the [Release workflow](.github/workflows/release.yml) when `versionName` in
`app/build.gradle.kts` changes on `main`, with that version's [CHANGELOG](CHANGELOG.md) section as the notes.

## Development

Yasmin is developed on `main` in this repository and tested on an AYN Odin 3 Max. Bugs and ideas go to
[this repository's issues](https://github.com/kyraxyg/Yasmin/issues). New UI text needs an entry in every file under `tools/l10n/` (see
`tools/l10n/generate.py`). The source keeps Lumen's package and class names (`dev.odinportal.lumen`), so upstream
releases keep merging cleanly.

The logo lives in [`docs/logo/`](docs/logo): `yasmin-emblem.svg` (the emblem), `yasmin-logo.svg` /
`yasmin-logo-dark.svg` (emblem and wordmark) and `yasmin-banner.svg` (social preview). Each of the jasmine's five petals carries a tiny console: a hybrid handheld, two
home consoles, a PC-gaming disc and a little droid for DroidDeck, drawn as generic silhouettes rather than any maker's logo.

## Credits

**Yasmin is built on [Lumen](https://github.com/mattxslv/Lumen) by [Matthew Silva (mattxslv)](https://github.com/mattxslv)**
and wouldn't exist without it. If you enjoy Yasmin, star and follow [the original project](https://github.com/mattxslv/Lumen) too.
Yasmin's additions by [kyraxyg](https://github.com/kyraxyg); backports from the Lumen forks of howtheflip, JohnBarbounis,
quinoesteban555 and RunAway189 (see [above](#backported-from-other-lumen-forks)). Game art for ROMs from
[iiDB](https://iisu.network) by iiSU. Wordmark set in [Spectral SC](https://github.com/productiontype/Spectral) (SIL OFL 1.1).

Yasmin's look recreates [Selene](https://github.com/mattxslv/Selene) (MIT), by the same author. Sounds: Selene's menu
sounds from SQUARE ENIX games, (c) SQUARE ENIX. Music: Selene's soundtrack. Avatars: Xbox gamer pictures, property of
Microsoft and the respective game publishers. Wallpapers: Selene's, from the theme collection of
[Omarchy](https://github.com/basecamp/omarchy) and its contributors, each the property of its artist. Font:
[Noto Sans](https://notofonts.github.io) (SIL OFL 1.1). Game info from [IGDB](https://www.igdb.com) (via Playnite's
service) and [RAWG](https://rawg.io) through upstream Lumen's relay, artwork from Steam and
[SteamGridDB](https://www.steamgriddb.com), deals from [CheapShark](https://www.cheapshark.com), GameNative
compatibility from GameNative's public [compatibility list](https://github.com/GameNative/gamenative-compat). The AYN
PServer connection is adapted from [ClusterTune](https://github.com/AurelioB/ClusterTune) by Aurelio Bernal (MIT, see
[privileged/NOTICE](privileged/NOTICE)). Built with AndroidX and Jetpack Compose, Media3, Coil, Room, ZXing
(Apache-2.0) and the Shizuku API. Yasmin is not affiliated with or endorsed by AYN, Valve/Steam, Sony, SQUARE ENIX,
Microsoft, Epic Games or GOG. All trademarks and game art belong to their owners.

The Art Book layout recreates [Art Book Next](https://github.com/anthonycaccese/art-book-next-es-de) by Anthony
Caccese and ships its system artwork and logos (most logos modified from Dan Patrick's redrawn console logos; some
artwork by theUnBurn) under [CC BY-NC-SA 2.0](https://creativecommons.org/licenses/by-nc-sa/2.0/), not MIT: see
[app/src/main/assets/artbook/LICENSE.txt](app/src/main/assets/artbook/LICENSE.txt).

## License

The code is [MIT](LICENSE). Copyright (c) 2026 Matthew Silva; Yasmin's changes are offered under the same license. The Art Book artwork and logos in
`app/src/main/assets/artbook/` are CC BY-NC-SA 2.0 (see Credits).
