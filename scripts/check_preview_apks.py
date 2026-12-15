#!/usr/bin/env python3
"""Check the two built previews from a local checkout, without running their payload."""
import hashlib
import os
from pathlib import Path
import subprocess
import sys
from zipfile import ZipFile

NAME = "assets/bootstrap-aarch64.zip"
SHA = "ea2aeba8819e517db711f8c32369e89e7c52cee73e07930ff91185e1ab93f4f3"
SIZE = 30_542_758
EXPECTED = ("com.opensiri.agent.bootstrap.bootstrap", "com.opensiri.agent.bootstrap.complete")


def verify(apk, expected):
    sdk = Path(os.environ.get("ANDROID_HOME") or os.environ["ANDROID_SDK_ROOT"])
    exe = sdk / "build-tools" / "35.0.0" / "aapt2"
    badging = subprocess.check_output([str(exe), "dump", "badging", apk], text=True)
    perms = subprocess.check_output([str(exe), "dump", "permissions", apk], text=True)
    manifest = subprocess.check_output(
        [str(exe), "dump", "xmltree", "--file", "AndroidManifest.xml", apk], text=True)
    assert not any(line.lstrip().startswith(("E: service ", "E: receiver ", "E: provider "))
                   for line in manifest.splitlines()), manifest
    assert f"package: name='{expected}'" in badging, apk
    assert "launchable-activity: name='com.opensiri.agent.bootstrap.MainActivity'" in badging, apk
    assert not any(line.strip().startswith("uses-permission") for line in perms.splitlines()), perms
    with ZipFile(apk) as z:
        assert [n for n in z.namelist() if n.startswith("assets/") and
                (n.endswith((".zip", ".sh", ".deb")) or "/complete/" in n)] == [NAME], apk
        assert z.getinfo(NAME).file_size == SIZE, apk
        with z.open(NAME) as payload:
            assert hashlib.file_digest(payload, "sha256").hexdigest() == SHA, apk
    print(f"{expected}: launcher, no permissions, correct archive; {Path(apk).stat().st_size:,} bytes")


if __name__ == "__main__":
    if len(sys.argv) != 3:
        raise SystemExit("Usage: check_preview_apks.py BOOTSTRAP_APK COMPLETE_APK")
    for apk, expected in zip(sys.argv[1:], EXPECTED):
        verify(apk, expected)
