#!/usr/bin/env python3
"""Fail CI if KSP did not generate a Settings-only modern module."""

import sys
import zipfile

with zipfile.ZipFile(sys.argv[1]) as apk:

    def read(name):
        return apk.read('META-INF/xposed/' + name).decode('utf-8').strip()

    entry = read('java_init.list')
    scope = read('scope.list').splitlines()
    props = dict(line.split('=', 1) for line in read('module.prop').splitlines() if '=' in line and not line.startswith('#'))
    assert entry, 'Missing generated module entry'
    assert [s.strip() for s in scope if s.strip()] == ['com.android.settings'], scope
    assert props.get('minApiVersion') == '101', props
    assert props.get('targetApiVersion') == '102', props
    assert props.get('staticScope') == 'true', props
    assert 'assets/xposed_init' not in apk.namelist(), 'Unexpected legacy entry'
    print('Generated Xposed metadata verified:', entry, props)
