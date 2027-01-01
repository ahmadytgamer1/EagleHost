# EagleHub — Fabric 1.21.11 Client Mod

A modern dark glassmorphic Minecraft client mod menu inspired by icy-blue floating client UIs, featuring:
- **Animated glowing borders** (`#91DDFF` cyan → ice white → lavender) on every active `ON` card.
- **Smooth animated toggle switches** (Off ↔ On knob slide & color lerp).
- **Right-side settings drawer** with smooth slide-in & fade-in animation.
- **All 37 modules** across `HUD (19)`, `Visual (11)`, and `Utility (7)`.
- **11 theme presets** (`Daylight`, `Night`, `Mint`, `Lilac`, `Rose`, `Ember`, `Ocean`, `Grape`, `Lime`, `Sand`, `Mono`) with live `Menu size`, `HUD size`, and `HUD corners` sliders.
- **Arrange HUD editor** with drag-and-drop & optional 8px grid snap.
- **JSON config persistence** saved to `config/eaglehub.json`.

## Controls
- Press **`M`** in-game to open/close **EagleHub** (rebindable in Minecraft Controls).
- Click any module card to toggle it ON/OFF.
- Click the gear icon (`o`) on a card to open its right-side settings drawer.
- Click **`Edit HUD`** to drag enabled widgets (`FPS`, `Coordinates`, `Clock`, `CPS`, `Memory`, `Proximity Chat`) anywhere on screen.

## How to Build the `.jar`
This project targets **Minecraft 1.21.11 (Fabric)** and requires **Java 21**.

1. Extract this zip into a folder.
2. Open a terminal in that folder (or open the folder in IntelliJ IDEA).
3. If Gradle Wrapper isn't installed yet, generate it or run with Gradle:
   ```bash
   gradle build
   ```
   *(Or generate wrapper once with `gradle wrapper`, then run `./gradlew build`.)*
4. Copy the compiled file from `build/libs/eaglehub-1.0.0.jar` into your `.minecraft/mods/` folder (alongside **Fabric API 0.141.3+1.21.11**).
