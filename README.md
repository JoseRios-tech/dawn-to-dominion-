# Dawn to Dominion

*A Rivers Gaming game*

**Lead a civilization from the Stone Age to the Modern Age.** Gather, build, raise an army and take the enemy town hall. Pick any troop, make it your captain and lead the battle yourself.

![Six ages, from a Stone Age hut to a modern town hall](docs/ages.jpg)

## Download

### [⬇ Windows app](https://github.com/JoseRios-tech/dawn-to-dominion-/releases/latest/download/Dawn-to-Dominion-Windows.zip)

The full app in its own window (146 MB). It tells you when a new version is ready and updates itself.

1. Download the zip.
2. Right-click it and choose **Extract All**.
3. Open **Dawn to Dominion.exe** inside the new folder. Keep all the files together.

Windows may say "unknown publisher", because the app is not signed.

### [⬇ Play in a browser: Windows, Mac or Linux](https://github.com/JoseRios-tech/dawn-to-dominion-/raw/main/downloads/Dawn-to-Dominion-Play.zip)

The same game in a tiny file (0.3 MB). It opens in your browser and works without internet. When you are online, the main menu tells you when there is a new version to download.

1. Download the zip.
2. Right-click it and choose **Extract All**. On a Mac, double-click it.
3. Open **Dawn to Dominion.html** inside the new folder.

### [⬇ Android](https://github.com/JoseRios-tech/dawn-to-dominion-/raw/main/downloads/Dawn-to-Dominion.apk)

Needs Android 7 or newer. Open the file on your phone and allow installing from this source. The app tells you when a new version is ready.

> Only download the game from this page. If your antivirus ever blocks a file, do not turn the antivirus off.

## The game

![A medieval village by a lake, with its castle, farms and knights](docs/village.jpg)

- **Six ages.** Buildings, villagers and troops change from furs and clubs to steam engines, then tanks and rockets.
- **Play as the captain.** Steer one troop in real time while the formation moves around it.
- **Veterans.** Troops that live to see a new age earn a name, a rank and a special power.
- **A living economy.** Gatherers carry loads home, far camps send convoys, and raiders try to rob them.
- **Five civilizations.** Egypt, Rome, Greece, Persia and China, each with its own leader, strength, special troop and masterwork.
- **Two paths at every age.** Choose one bonus each time you advance. Every civilization has its own ten.
- **A rival with a memory.** The enemy leader talks to you, trades truces for gold, holds grudges and remembers your last match.
- **A world that remembers.** Ruins and old battlefields hide treasure for later ages.
- **Eleven campaign battles,** plus a free battle mode with any army you like.

![A captain leads swordsmen and archers into battle](docs/battle.jpg)

![Choosing a civilization by its leader on the main menu](docs/leaders.jpg)

![The five masterworks: Sun Barge, Eagle Forge, Owl Spring, Lion Bazaar and Dragon Bell](docs/masterworks.jpg)

New to strategy games? The main menu has a beginner page and a full strategy book.

![The strategy book, open at the chapter about veterans](docs/book.jpg)

## Controls

| Action | Mouse and keyboard | Touch |
|---|---|---|
| Move the screen | Drag, or the arrow keys | Drag |
| Zoom | Mouse wheel | Pinch |
| Select a troop | Click it | Tap it |
| Select a group | Shift + drag | Tap a troop card at the bottom |
| Send troops | Click the map | Tap the map |
| Steer troops yourself | W, A, S, D | |
| Attack | Space | Tap an enemy |
| Make a captain | F | Battle tab |
| Retreat | R | Battle tab |

## What's new

- **All-new leaders:** natural faces and proportions, traditional armor, and loose clothes with real folds
- **Sunlight and shadows** on every leader, in the menu and in the arena
- **No more scroll bar** at the bottom of the menu
- **Richer land:** grass, dry patches, bushes, flowers, and lakes with waves, reeds and lily pads
- **A different opponent** each time you start a new match
- **Quieter sound effects,** in balance with the music
- **The Industrial Age**, between the Renaissance and the Modern Age: steam wagons, Gatling guns, bicycles and brick factories
- **Different paths** for each civilization, 50 in all
- **A new campaign battle,** Smoke and Steam
- **A secret** for those whose wars last a very long time
- **Special troops and masterworks** for each civilization
- **Two paths** to choose from at every age
- **Rival leaders** with truces, gifts and grudges
- **Mines** that never run out, and treasure in old ruins and battlefields
- **Bug fixes** and lighter memory use in long sessions
- **Civilization leaders** on the main menu: tap one to choose your people
- **Pickaxes** now swing the right way and stop at the rock
- **Gathering camps** and convoys, and forests that grow back
- **Captains** and smarter formations, with melee in front and ranged behind
- **Better pathfinding** around buildings, lakes and trees
- **Veterans** and the Hall of Ancestors

Saved matches stay on your own device.

<details>
<summary>For developers</summary>

| Path | What it is |
|---|---|
| `game.html` | The newest release, with everything included |
| `update.json` | Tells the apps which version is newest. It is signed, so do not edit it or `game.html` by hand, or the apps will refuse the update |
| `downloads/` | The browser zip and the Android app. The Windows app is under [Releases](https://github.com/JoseRios-tech/dawn-to-dominion-/releases) |
| `docs/` | Pictures for this page |
| `source/` | The game's source, for making changes |
| `apps/` | The Windows (Electron) and Android wrappers |
| `tools/` | Scripts that pack, sign and build a release |

The signing key is private and is not stored here.

Uses [three.js](https://threejs.org) (MIT) and the Cinzel font (SIL Open Font License).

</details>
