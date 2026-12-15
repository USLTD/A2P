# Dynamic scope and native volume preview

- Host scope is requested from enabled options, only after explicit user action. A denial does not revert the selected options. A2P core scope is always desired and requested separately once per app ViewModel session if not listed; manual retry remains available.
- Settings and System UI grants are independent. Remote preferences must be available to edit configuration.
- Existing Settings defaults are preserved; native volume defaults to off.
- Only Settings and System UI process names have hook entry paths. Other grants are ignored.
- Settings uses root force-stop. System UI uses an explicit root-only TERM restart with replacement-PID verification. Without root, show pending status; no command copying. Never force-stop persistent System UI.
- Scope grants/revocations and settings changes are tracked per target. The legacy pending-restart flag migrates to Settings.
- Existing schema-1 backups without native_volume import with that feature disabled.
- The volume provider replacement checks the exact Axion Dagger component, provider fields and VolumeDialog types. On a missing member or provider failure it retains the original selection. Runtime initialization, sound-dose warnings, ringer, expanded panel and fallback behavior must be tested on-device before promoting to stable. Native QS and combined shade are a separate experimental option; see native-systemui.md.
- Recovery: disable the module in the Xposed manager or use the framework's documented recovery mode and reboot if System UI fails to start.

No exact host APK hash is required.

A2P, Settings and SystemUI are all recommended in scope.list (staticScope=false). A2P is the unconditional desired core scope even with all restoration options disabled; the manager controls grants and may omit or reject self scope. Modern libxposed reports activation through the framework service, not self-injection. A missing self grant is displayed truthfully but never changes activation status or enters the host restart planner. Core and host requests are separate, and a core request without a response expires in the UI after 30 seconds. Recommended host scopes may be preselected by the manager; disabled features still never install hooks.
