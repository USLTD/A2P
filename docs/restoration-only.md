# A2P: native restoration, not customization

The goal is to select and repair the native Android implementations retained inside AxionOS, using the Pixel reference where compatible. A2P no longer provides arbitrary homepage order, glyph or color changes, fake previews, a layout editor, or custom groups. The reorderable dependency is removed. Native account placement and icon geometry are fixed restoration rules, not user-configurable styles.

## Migration

Only the seven current restoration/master feature keys are read. Old homepage JSON and retired flags are ignored, not destroyed in remote preferences, for downgrade recovery. Schema-2 backups store restoration flags only; schema-1 imports preserve supported switches and discard retired layout settings. First refresh after upgrading conservatively marks Settings pending if its native homepage is enabled and granted. Scope remains dynamic. The app does not force root or reboot automatically.

The dashboard groups Settings and System UI switches together, without sparse one-switch pages. The optional Axion features shortcut preserves access to ROM-specific functionality; it is not represented as a native Pixel feature. Existing experimental volume and QS/shade restoration is unchanged.

## Verified APK differences and further audit

See native-ui-audit.md. A2P should not remove capabilities, privileged services, gestures, security checks, power management, or vendor compatibility code merely because their names are Axion-specific. Native selection must be established before adding a hook.
