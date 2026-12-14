# Native System UI preview

Native Quick Settings and the combined notification shade are one opt-in feature, independent of volume. On the inspected Axion Android 16 APK, QSFragmentStartable registers the native QSFragmentCompose provider and AxQsStartable registers AxQsFragmentCompose. The hook validates both entries in FragmentService.mInjectionMap and uses the existing instantiateWithInjections method for the native fragment. If the provider is unavailable or creation fails, use the original selection. The shade policy only overrides isSeparateShade and the two Axion notification-hiding flags after native selection. It preserves requestedVisibility, stock split shade, existing tile settings, and Axion settings storage. No synthetic lambda numbers or host APK hash.

Runtime caveats: the provider fallback cannot recover from errors later in fragment lifecycle, and additional Axion policies may remain. Test normal/two-finger swipes, collapse, lockscreen, rotation/split shade, notification visibility, tile editing, media and brightness. If the module causes SystemUI crashes, disable it using the framework manager/recovery mode and reboot.

Apply changes offers root-only SystemUI TERM restart with replacement PID verification. Without root, retain pending reboot or restart status. No command clipboard or manual acknowledgement. A later observed boot count increase clears pending changes. No automatic reboot or root prompt at startup.

The APK metadata generator now reads the integer android:minSdkVersion attribute from compiled binary AndroidManifest.xml, avoiding aapt2's changing SDK badging text.

Local validation: the restart shell control flow was tested with mock pidof, kill and sleep functions (new PID, unchanged PID, missing PID and denied signal), and the previous ADB fallback was checked with a mock adb before its removal. No real process was signalled. The binary manifest reader returned SDK 36 on the supplied Axion SystemUI APK. Device testing and actual Android compilation remain required.

Standard restart menu is an independent opt-in System UI feature. It suppresses only the advanced-reboot submenu selector. The ROM retains restart execution, lockscreen verification, safe-mode restrictions and emergency actions. Scope and restart policy are shared with other System UI options. See systemui-restoration-audit.md for the expanded-volume and lockscreen-media findings.
