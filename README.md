# VEXORA Client

A client-side Minecraft utility mod for **Minecraft 1.21.11 + Fabric + Java 21**.

## Current direction
- Midnight visual language: near-black surfaces, restrained violet accents, soft borders.
- Compact multi-column ClickGUI inspired by the interaction pattern of CatLean, with original VEXORA implementation and styling.
- ClickGUI keybind: Right Shift.
- Adaptive layout and persisted UI preferences are planned as core requirements.

## Build
Requires JDK 21 and Gradle (or the included Gradle wrapper once generated).

```bash
gradle build
```

The mod JAR will be in `build/libs/`.

## Project status
Initial project scaffold. The GUI and launcher are being implemented in stages; this repository does not yet contain a finished release JAR.

## Credits and licensing
CatLean is an independent open-source project. VEXORA currently uses it only as a visual/interaction reference and does not copy CatLean source files. If CatLean code is incorporated later, its GPL-3.0 terms and required notices/source distribution will be preserved.
