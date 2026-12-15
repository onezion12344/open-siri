#!/bin/sh
# Fetch the exact, upstream ARM64 archive used as inert data for preview QA.
set -eu
if [ "$#" -ne 0 ]; then
    printf '%s\n' 'The v1 preview verifies only the pinned ARM64 archive.' >&2
    exit 2
fi

repo=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
path="$repo/app/src/main/assets/bootstrap-aarch64.zip"
url='https://github.com/termux/termux-packages/releases/download/bootstrap-2026.02.12-r1%2Bapt.android-7/bootstrap-aarch64.zip'
sha='ea2aeba8819e517db711f8c32369e89e7c52cee73e07930ff91185e1ab93f4f3'
digest() {
    if command -v sha256sum >/dev/null 2>&1; then
        sha256sum "$1"
    else
        shasum -a 256 "$1"
    fi | awk '{print $1}'
}

mkdir -p "$(dirname -- "$path")"
if [ -f "$path" ]; then
    if [ "$(digest "$path")" = "$sha" ]; then
        printf '%s\n' 'Verified existing ARM64 archive.'
        exit 0
    fi
    printf '%s\n' 'Existing archive checksum mismatch. Move it aside before retrying.' >&2
    exit 1
fi

tmp=$(mktemp "${path}.part.XXXXXX")
trap 'rm -f "$tmp"' EXIT
curl --fail --silent --show-error --location --proto '=https' --proto-redir '=https' --retry 2 --max-time 150 -o "$tmp" "$url"
if [ "$(digest "$tmp")" != "$sha" ]; then
    printf '%s\n' 'Downloaded archive failed SHA-256 check. Nothing was installed or retained.' >&2
    exit 1
fi
mv "$tmp" "$path"
printf '%s\n' 'Verified ARM64 archive saved as an APK build input.'
