# Dynamic scope and native volume preview

- Scope is requested from enabled options, only after explicit user action. A denial does not revert the selected options.
- Settings and System UI grants are independent. Remote preferences must be available to edit configuration.
- Existing Settings defaults are preserved; native volume defaults to off.
- Only Settings and System UI process names have hook entry paths. Other grants are ignored.
- Settings changes can use the existing libsu force-stop or ADB. System UI changes require reboot and explicit confirmation; no force-stop of the persistent System UI process.
- Scope grants/revocations and settings changes are tracked per target. The legacy pending-restart flag migrates to Settings.
- Existing schema-1 backups without native_volume import with that feature disabled.
- The volume provider replacement checks the exact Axion Dagger component, provider fields and VolumeDialog types. On a missing member or provider failure it retains the original selection. Runtime initialization, sound-dose warnings, ringer, expanded panel and fallback behavior must be tested on-device before promoting to stable. Quick Settings is intentionally not exposed yet.
- Recovery: disable the module in the Xposed manager or use the framework's documented recovery mode and reboot if System UI fails to start.

No exact host APK hash is required.
