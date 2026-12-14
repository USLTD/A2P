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
import struct
import zipfile

parser = argparse.ArgumentParser()
parser.add_argument("apk", type=Path)
parser.add_argument("channel", choices=("stable", "development"))
parser.add_argument("--tag")
parser.add_argument("--version")
parser.add_argument("--code", type=int)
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
if args.tag is not None and args.tag != f"v{version}":
    raise SystemExit("Release tag must match APK versionName")
if args.channel == "stable" and args.tag is None:
    raise SystemExit("Stable release requires a version tag")
if args.version is not None and version != args.version:
    raise SystemExit("APK versionName does not match planned release")
if args.code is not None and code != args.code:
    raise SystemExit("APK versionCode does not match planned release")
# Read the compiled manifest attribute directly, independent of aapt2's badging format.
# Resource ID 0x0101020c is android:minSdkVersion.
with zipfile.ZipFile(apk) as archive:
    manifest = archive.read("AndroidManifest.xml")
def chunks(data):
    kind, header, size = struct.unpack_from("<HHI", data)
    if kind != 0x0003 or size > len(data):
        raise SystemExit("Invalid binary AndroidManifest.xml")
    offset = header
    while offset + 8 <= size:
        kind, header, length = struct.unpack_from("<HHI", data, offset)
        if length < header or header < 8 or offset + length > size:
            raise SystemExit("Invalid manifest chunk")
        yield kind, header, data[offset:offset + length]
        offset += length
resource_ids = []
sdk_values = []
for kind, header, chunk in chunks(manifest):
    if kind == 0x0180:
        resource_ids = [item[0] for item in struct.iter_unpack("<I", chunk[header:])]
    elif kind == 0x0102:
        attr_start, attr_size, attr_count = struct.unpack_from("<HHH", chunk, header + 8)
        if attr_size < 20:
            raise SystemExit("Invalid manifest attribute size")
        for index in range(attr_count):
            offset = header + attr_start + attr_size * index
            if offset + 20 > len(chunk):
                raise SystemExit("Invalid manifest attribute")
            _, name_index, _, _, _, value_type, value = struct.unpack_from("<IIIHBBI", chunk, offset)
            if name_index < len(resource_ids) and resource_ids[name_index] == 0x0101020c:
                if value_type not in (0x10, 0x11):
                    raise SystemExit("Non-integer minimum SDK")
                sdk_values.append(value)
if len(sdk_values) != 1 or sdk_values[0] < 1:
    raise SystemExit("Missing or ambiguous minimum SDK")
sdk = sdk_values[0]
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

