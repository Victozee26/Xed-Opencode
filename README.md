# OpenCode AI for Xed-Editor

An extension for Xed-Editor that launches the OpenCode TUI (terminal UI) inside Xed-Editor's built-in Terminal, running in its Ubuntu sandbox. It does not embed the OpenCode web UI.

## Requirements

- Xed-Editor versionCode 107 or newer (3.4.5) with the built-in Terminal feature
- Internet access on first install
- The first terminal launch downloads the Ubuntu rootfs automatically; no manual setup is required

## Installation

1. Obtain `output/com.victozee.opencode.xed` from a build or release.
2. In Xed-Editor, open **Settings → Store → Install from storage** and select the `.xed` file.

## Usage

Tap the **OpenCode** button in the top toolbar (shown in both the editor toolbar while editing and the global toolbar on the Welcome/no-file screen), or run either command from the command palette (`OpenCode`):

- **OpenCode** — launches the OpenCode TUI in the current project directory, or reattaches to the running session if it is already alive.
- **OpenCode: Update** — stops the current session, updates the OpenCode CLI, and relaunches the TUI.

The working directory is the active project root, falling back to the active file's parent directory, then `/home`.

## How it works

A bundled bootstrap script (`app/src/main/assets/opencode.sh`) is copied to the extension's files directory and executed in Xed's Ubuntu sandbox inside the built-in Terminal. The script:

1. Installs `nodejs` and `npm` via `apt-get` if they are missing.
2. Installs `@opencode/cli` globally via `npm`, with verification and a postinstall repair fallback (and a clean reinstall pass for updates).
3. Runs `exec opencode` in the project working directory.

Re-running **OpenCode** reattaches to the live terminal session. Dead sessions are cleaned up and restarted.

## Building

```sh
./compileDebug
```

This produces the extension package at `output/com.victozee.opencode.xed`.

Run unit tests with:

```sh
./gradlew testDebugUnitTest
```

## Project layout

- `app/src/main/java/com/victozee/opencode/Main.kt` — extension entry point; registers commands on load and disposes them on unload
- `app/src/main/java/com/victozee/opencode/config/AppConfig.kt` — extension ids, command labels, session id, script name, and fallback working directory
- `app/src/main/java/com/victozee/opencode/commands/` — `OpenCode` and `OpenCode: Update` command implementations
- `app/src/main/java/com/victozee/opencode/terminal/` — script deployment, working directory resolution, and terminal session launch/reattach helpers
- `app/src/main/assets/opencode.sh` — Ubuntu sandbox bootstrap and update script

## Limitations

- Uses Xed-Editor's built-in Terminal screen, including its top bar and extra keys bar.
- No WebView or settings UI.
- Server/web UI mode is not included.

## License

MIT. OpenCode is a separate project, also licensed under MIT.
