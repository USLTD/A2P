# Native UI audit — AxionOS Android 16

## Scope and evidence

Inspected the supplied SystemUI.apk (37,191 DEX class definitions), the Settings.apk from PixelSettingsUI-inspection.zip (28,899 class definitions, 388 res/xml files), the four Settings overlay APKs and their idmap dump, and SettingsGoogle.apk from the Pixel 7 Pro reference (39,448 definitions, 426 res/xml files). Compared matching XML preference keys, fragments and controllers. Inspected selected DEX method signatures and instruction references. These are static observations, not proof of which flags are enabled on a running device. The Pixel Settings reference is Android 17; Axion is Android 16. SystemUI has no matching Pixel reference APK in the supplied archive.

## Settings

- The Pixel expressive homepage account category has order -140. Axion has -90; connectivity remains -130. A2P retains only the fixed -90 -> -140 correction for that exact layout, not arbitrary order overrides.
- Common homepage categories have matching fragment paths except About phone. Pixel selects MyDeviceInfoFragment, Axion selects AxionAboutFragment. The native fragment remains present. Both old and expressive homepage XMLs have this difference. The existing redirect is retained.
- AxionAboutPreferenceController and TopLevelAboutDevicePreferenceController both construct DeviceNamePreferenceController with the host context and "unused_key" and return its getSummary result. The Axion implementation adds a null check (Object.getClass call). The availability, slice metadata and worker method bodies are shared in the inspected DEX. No redundant controller replacement is needed.
- Axion's ComposeHomepageController includes custom launchPersonalizeFragment, launchAboutFragment and avatar/name handling. The Pixel reference lacks this class. Keep native expressive homepage selection and automatic icon geometry correction; do not load copied Pixel assets or force colors.
- The Pixel reference includes AccountsAndBackupDashboardFragment and PersonalContextSettings. The Axion APK lacks those classes. Do not copy Android 17 or Google-specific destinations into Android 16.
- PersonalizeFragment, the AxionParts composables, AxionEasterEggActivity, custom status bar padding and shake gesture preferences are present. Personalize is a ROM feature hub rather than a replacement for every stock screen; keep its optional access separate and never pretend it is stock Pixel UI.
- Other matched XML controller differences include Google battery saver reminders, AdaptiveChargingPreferenceController, Google diagnostics/update/reset controllers, newer auto-rotate, NFC and regional preferences. These are not established Axion UI replacements; many are Google-specific or Android-version differences. Preserve hardware support and system management.

## Settings overlays

- Vendor overlay: eight resource names, including color mode IDs, battery health/cycle support and vibration intensity. Four map in the supplied idmap dump.
- Product overlay: 18 resource names, including capability flags, wallpaper/clock/calendar integration, carrier 5G artwork, biometric onboarding colors and UDFPS offset. Some entries do not map on the device.
- AOSPA Sense: 95 resource names, including face-enrollment configuration, animation/video and consent/accessibility text.
- Axion GMS Settings: two accessibility/slice allowlist resources.
- These are not general homepage theme replacements. Do not disable static overlays wholesale, alter biometric consent or defeat vendor/GMS compatibility.

## System UI

| Area | APK evidence | Decision |
| --- | --- | --- |
| Volume dialog | AxionVolumeDialogPlugin selected instead of the retained VolumeDialogPlugin | Existing experimental native-provider hook |
| Expanded volume | Native VolumePanelFactory and VolumeDialogSettingsButtonInteractor with native visible-state path | Already reached through native dialog; test on device |
| Quick Settings | AxQsFragmentCompose, AxQsStartable, custom grid, brightness/volume, Bluetooth and media composables; QSFragmentCompose retained | Existing experimental native QS hook |
| Notification shade | AxQsShadePolicy and AxNotificationStackVisibility modify the combined-shade behavior | Existing coupled QS/shade hook; device validation required |
| Status bar Dynamic Bar | AxDynamicBarManager, AxDynamicBarChipsRefiner, AxDynamicBarSettings, custom chip/expanded-panel composables; native OngoingActivityChipsViewModel and chip UI classes retained | Highest next candidate: inspect routing and verify standard chips survive. Existing Axion setting gate ax_dynamic_bar_enabled is read by refresh(); no new hook yet |
| Smart Pixels | AxSmartPixelSettings.refresh reads ax_smart_pixel_filter_enabled and ax_smart_pixel_filter_percent; custom overlay and tile classes | Optional display feature, not a stock UI replacement. Leave off if stock appearance is desired; do not disable hardware features automatically |
| Backdrop blur | AxBlurSupport, AxWindowBlurController and AxBackdropBlurSettingsRepository | Compare actual shade/scrim appearance and runtime gate. Do not disable all platform blur |
| QuickLook | QuickLookClient, IAxQuickLookService and Smartspace-related models | Service/data integration, not evidence that native Smartspace is replaced. No hook |
| Animation boost | AxShadeExpansionBoostStartable, AxVolumeDialogBoostStartable and other boost startables | Performance policies, not UI replacements. Preserve |

Power menu and lockscreen work remains explicitly out of scope. Do not remove security/privacy indicators, ongoing activity notifications, emergency behavior, accessibility or power/thermal policies.

## Further inputs

To close the audit of the full ROM, obtain the actual Pixel/AOSP SystemUI APK from a comparable Android version, SystemUI and framework overlay lists and idmaps, and the Axion launcher, permission controller, system package installer and wallpaper picker packages. Runtime screenshots and hook logs are necessary to verify selection and rendering. Presence of a custom class alone is not proof of active replacement. No new SystemUI hooks are introduced by this refactor.

## Follow-up: native status-bar chips and blur

The supplied APK's AxDynamicBarSettings.refresh() calls UserSettingsProxy.getIntForUser(1, "ax_dynamic_bar_enabled", -2). That default interface method obtains the value through getStringForUser(int, String); the concrete SecureSettingsImpl reads the actual Secure setting. Its _isEnabled state starts false. The ongoing-activity chips model pipeline passes the original model through when this shared flag is false; the Compose status-bar root's false branch calls OngoingActivityChipsKt.OngoingActivityChips when the existing areChipsAllowed policy permits it. The true branch renders AxDynamicBarChip. The original model's active, overflow and inactive lists remain available. No generated lambda is hooked.

A2P now validates the exact Axion classes, field types, native method signature and secure-settings implementation. It intercepts only the exact key ax_dynamic_bar_enabled in SystemUI's concrete getStringForUser(int, String), returning "0". No setting is written; other keys and processes are unchanged. This option is default-off and experimental. The shared gate disables Dynamic Bar, including any surface relying on that same enable flag; this is not a lockscreen-specific hook and does not change the separate keyguard settings. It cannot guarantee that every upstream status-bar behavior is restored. Test regular calls, recording, projection, notifications, privacy indicators, rotation and Dynamic Bar restoration after disabling the option.

The Axion blur call sites include custom volume RingerCircleButton, VolumeDialogContent and VolumePanelCard, a shared SystemUIDialogFactoryExtKt composable, native VolumeSliderKt.ActiveSliderTrackBlur, and GlobalActionsDialogLite / GlobalActionsPowerDialog. A scan of direct references in SystemUI shade and scrim code did not find an Axion backdrop-blur call; stock BlurUtils and ScrimController retain platform blur policy and BlurConfig. AxBackdropBlurInteractor.settings() shares disable_window_blurs with Android. Do not globally disable this setting, cross-window support, or shared blur surfaces. Native expanded-volume sliders and dialogs still contain Axion blur code; a matching reference and device comparison are needed before replacing their rendering. Power-menu and lockscreen work remain excluded.

This is static bytecode evidence, not a runtime test. No blur hook is added.
