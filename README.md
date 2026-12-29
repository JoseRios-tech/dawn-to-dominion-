# Dawn to Dominion

A real-time strategy game that runs from the Stone Age to the Modern Age. Gather, build, advance through five ages and take the enemy town hall.

**To play:** download `game.html` and open it in a web browser. The whole game is in that one file. There are also Windows and Android apps, which update themselves from this repository.

| Path | What it is |
|---|---|
| `game.html` | The newest release, with everything included |
| `update.json` | Tells the apps which version is newest. It is signed, so do not edit it or `game.html` by hand, or the apps will refuse the update |
| `source/` | The game's source, for making changes |
| `apps/` | The Windows (Electron) and Android wrappers |
| `tools/` | Scripts that pack, sign and build a release |

The signing key is private and is not stored here.

Uses [three.js](https://threejs.org) (MIT) and the Cinzel font (SIL Open Font License).
