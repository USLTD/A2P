#!/usr/bin/env python3
"""Generate public updater metadata from the actual signed APK."""
import argparse
import hashlib
import json
import os
from pathlib import Path
import re
import subprocess
import sys

parser = argparse.ArgumentParser()
parser.add_argument("apk", type=Path)
parser.add_argument("channel", choices=("stable", "development"))
parser.add_argument("--tag")
args = parser.parse_args()
apk = args.apk
expected_name = "A2P.apk" if args.channel == "stable" else "A2P-debug.apk"
if apk.name != expected_name:
    raise SystemExit("Unexpected APK name")
tools = Path(os.environ["ANDROID_HOME"]) / "build-tools" / "37.0.0"
subprocess.run([str(tools / "apksigner"), "verify", str(apk)], check=True, stdout=sys.stderr)
badging = subprocess.check_output([str(tools / "aapt2"), "dump", "badging", str(apk)], text=True)
package = next(line for line in badging.splitlines() if line.startswith("package:"))
def field(name):
    match = re.search(r"\b" + name + r"='([^']*)'", package)
    if not match:
        raise SystemExit(f"Missing APK field: {name}")
    return match.group(1)
name = field("name")
code = int(field("versionCode"))
version = field("versionName")
if name != "io.github.usltd.a2p" or not 1 < code <= 2100000000:
    raise SystemExit("Invalid package or version code")
if args.channel == "stable" and args.tag != f"v{version}":
    raise SystemExit("Release tag must match APK versionName")
sdk = int(re.search(r"^sdkVersion:'(\d+)'$", badging, re.M).group(1))
with apk.open("rb") as stream:
    digest = hashlib.file_digest(stream, "sha256").hexdigest()
metadata = {
    "schema": 1,
    "packageName": name,
    "versionCode": code,
    "versionName": version,
    "channel": args.channel,
    "minSdk": sdk,
    "apk": apk.name,
    "size": apk.stat().st_size,
    "sha256": digest,
}
path = Path(f"update-{code}.json")
path.write_text(json.dumps(metadata, indent=2) + "\n", encoding="utf-8")
print(path)

