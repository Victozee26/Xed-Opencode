# Changelogs

## 0.1.2
- The OpenCode toolbar button now uses the OpenCode logo mark.

## 0.1.1
- The OpenCode command now appears as a top-bar button in both the editor toolbar and the global toolbar.

## 0.1.0
- Initial release: launch the OpenCode TUI inside Xed-Editor's built-in Terminal.
- Automatically installs Node.js/npm (via apt) and `@opencode/cli` (via npm) on first run, with verification and postinstall repair.
- Runs OpenCode in the current project working directory.
- Re-running OpenCode reattaches to the live terminal session; dead sessions are cleaned up and restarted.
- Added `OpenCode: Update` command to update the CLI and relaunch the TUI.
