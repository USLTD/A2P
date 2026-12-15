#!/usr/bin/env python3
"""Verify modern entry metadata and the complete recommended scope."""
import sys
import zipfile

with zipfile.ZipFile(sys.argv[1]) as apk:
    prefix = "META-INF/xposed/"
    def read(name):
        return apk.read(prefix + name).decode("utf-8").strip()

    entry = read("java_init.list")
    props = dict(line.split("=", 1) for line in read("module.prop").splitlines() if "=" in line and not line.startswith("#"))
    scope = read("scope.list").splitlines() if prefix + "scope.list" in apk.namelist() else []
    assert entry, "Missing generated entry"
    packages = [line.strip() for line in scope if line.strip()]
    expected = {"io.github.usltd.a2p", "com.android.settings", "com.android.systemui"}
    assert len(packages) == len(expected) and set(packages) == expected, scope
    assert props.get("minApiVersion") == "101", props
    assert props.get("targetApiVersion") == "102", props
    assert props.get("staticScope", "false") == "false", props
    assert "assets/xposed_init" not in apk.namelist(), "Legacy entry"
    print("Core and recommended host scopes verified; staticScope=false")
