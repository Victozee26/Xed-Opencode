#!/usr/bin/env bash
# OpenCode TUI bootstrap/update script for Xed's Ubuntu sandbox.
# Usage: opencode.sh [--update]

set -u

UPDATE=0
for arg in "$@"; do
    case "$arg" in
        --update)
            UPDATE=1
            ;;
        *)
            printf 'Unknown option: %s\nUsage: opencode.sh [--update]\n' "$arg" >&2
            exit 2
            ;;
    esac
done

section() {
    printf '\n==> %s\n' "$1"
}

fail() {
    printf '\n==> ERROR: %s\n' "$1" >&2
}

verify_cli() {
    opencode --version >/dev/null 2>&1
}

section "Checking Node.js/npm"
if ! command -v node >/dev/null 2>&1 || ! command -v npm >/dev/null 2>&1; then
    echo "Node.js and/or npm not found. Installing via apt-get..."
    export DEBIAN_FRONTEND=noninteractive
    if ! apt-get update; then
        fail "apt-get update failed. Check network access and retry."
        exit 1
    fi
    if ! apt-get install -y nodejs npm; then
        fail "Failed to install nodejs and npm via apt-get. Check network access and retry."
        exit 1
    fi
    if ! command -v node >/dev/null 2>&1 || ! command -v npm >/dev/null 2>&1; then
        fail "node/npm are still unavailable after apt-get install."
        exit 1
    fi
    echo "Installed Node.js $(node --version) and npm $(npm --version)."
else
    echo "Found Node.js $(node --version) and npm $(npm --version)."
fi

if [ "$UPDATE" -eq 1 ]; then
    section "Removing previous OpenCode CLI"
    npm uninstall -g opencode-ai @opencode/cli || true
fi

if [ "$UPDATE" -eq 1 ] || ! verify_cli; then
    section "Installing OpenCode CLI"
    npm install -g --loglevel verbose --include=optional --foreground-scripts --ignore-scripts=false @opencode/cli || true
fi

if ! verify_cli; then
    section "Retrying OpenCode CLI install with --allow-scripts"
    npm install -g --loglevel verbose --include=optional --foreground-scripts --ignore-scripts=false --allow-scripts=@opencode/cli @opencode/cli || true

    if ! verify_cli; then
        section "Running OpenCode CLI postinstall repair"
        node "$(npm root -g)/@opencode/cli/postinstall.mjs" || true
    fi
fi

if ! VERSION="$(opencode --version 2>&1)"; then
    fail "'opencode --version' failed after installation. Check npm/node and network connectivity, then retry."
    exit 1
fi

section "OpenCode CLI ready"
printf 'Version: %s\n' "$VERSION"
exec opencode
