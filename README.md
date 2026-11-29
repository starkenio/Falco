# Falco 

## Tech stack
* Kotlin 
* Compose Multiplatform

Project by Ivan Ivanov and Starken.

Port of [RStankov/FocusedTask](https://github.com/RStankov/FocusedTask) (Electron + React + Redux)
to Kotlin + Compose Multiplatform (Desktop). Targets: **Windows** and **Linux** (macOS also works).

## Run / build

Requires JDK 17+ and a Gradle that can run the wrapper (open the folder in IntelliJ IDEA, or run `gradle wrapper` once).

```
./gradlew run                  # start
./gradlew desktopTest          # unit tests (reducers, URI helpers, import/export)
./gradlew packageDistributionForCurrentOS   # .msi/.exe on Windows, .deb/.rpm on Linux
```

GitHub Actions runs `desktopTest` on Linux, Windows, and macOS for each push and pull request. After all three test runs pass, it builds the Windows `.exe` and `.msi`, Linux `.deb` and `.rpm`, and macOS `.dmg` installers. Download them from the workflow run's **Artifacts** section.

To publish a GitHub Release with all five installers attached, push a version tag such as `v1.0.0` after setting the matching version in `build.gradle.kts`:

```
git tag v1.0.0
git push origin v1.0.0
```

The release is published automatically only after the Linux, Windows, and macOS tests and all three packaging jobs succeed. The macOS `.dmg` is not signed or notarized, so macOS may show a security warning when opening it.

## Mapping from the original

| Original (React/Electron)                    | Port                                                          |
|----------------------------------------------|---------------------------------------------------------------|
| `modules/task`, `modules/tasks` (Redux)      | `model/TaskReducer.kt`, `model/TasksReducer.kt`, `AppStore`   |
| undo/redo + merge of typing into new items   | `TasksReducer.kt` (same rules, max 100 steps)                 |
| `utils/isURI`, `utils/bookmarks` (+ tests)   | `util/Uris.kt`, `UrisTest.kt` (+ Windows paths)               |
| `utils/stateRestore` export/import v1-3      | `util/TaskTransfer.kt` (same file format)                     |
| localStorage                                 | `FileStateStorage` (`%APPDATA%\Falco`, `~/.config/Falco`) |
| `components/Sortable` (drag & drop lists)    | `ui/Sortable.kt` (drag handle, hover, undoable)               |
| drop files => bookmarks                      | `fileDropTarget` (`DesktopActuals.kt`)                        |
| menu bar icon / window                       | `Tray` + undecorated window sized to the usable screen height (excluding the taskbar/panel) |
| global shortcut (Electron)                   | `GlobalHotkey.kt` (JNativeHook), default Ctrl+Shift+F, editable in Shortcuts |
| `Cmd` shortcuts                              | `Ctrl` on Windows/Linux, `Cmd` on macOS                       |

## Notes

* Linux: GNOME has no system tray without the "AppIndicator" extension. Without a tray the app
  falls back to a normal window and Esc minimizes it. The global shortcut does not work on pure Wayland.
* Not ported: the Electron auto-updater (the "Check for Updates" button).
* Copy the original `CHANGELOG.md` over `src/desktopMain/resources/CHANGELOG.md` to show the real changelog.
* The old Electron data (localStorage) cannot be read: in the old app use *Save As...*, in the new one *Import...*.
* Existing FocusedTask state files are loaded from their old configuration folder and saved to the new Falco folder.
