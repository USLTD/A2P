#!/usr/bin/env python3
"""Verify modern entry metadata and the A2P-only recommended scope."""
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
    assert [line.strip() for line in scope if line.strip()] == ["io.github.usltd.a2p"], scope
    assert props.get("minApiVersion") == "101", props
    assert props.get("targetApiVersion") == "102", props
    assert props.get("staticScope", "false") == "false", props
    assert "assets/xposed_init" not in apk.namelist(), "Legacy entry"
    print("Core recommended scope and dynamic target scopes verified")
