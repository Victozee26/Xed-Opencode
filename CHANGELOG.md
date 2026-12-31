# Changelogs

## 0.1.0
- Initial release: launch the OpenCode TUI inside Xed-Editor's built-in Terminal.
- Automatically installs Node.js/npm (via apt) and `@opencode/cli` (via npm) on first run, with verification and postinstall repair.
- Starts OpenCode in the active project working directory.
- Re-running OpenCode reattaches to the running TUI session; dead sessions are cleaned up and restarted.
- Added `OpenCode: Update` command to update the CLI and relaunch the TUI.
- Added the OpenCode command to the editor toolbar and global top toolbar.
- The OpenCode button uses the OpenCode logo mark icon.
