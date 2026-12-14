# Remaining SystemUI restoration candidates

Inspected the supplied Axion SystemUI.apk (Android 16) again. The findings below describe code structure, not verified rendering.

## Media

- AxMediaPanelKt.AxMediaPanel is referenced by Ax QS controls and live-grid code, as well as ExpandedIslandContentKt under axdynamicbar. Native QS substitution may replace the QS media surface, but does not restore all media presentations.
- KeyguardMediaController owns both a MediaHost and AxKeyguardMediaContent. Its constructor calls createHost and stores a KeyguardMediaSwipeFrame in composeHost. The actual reattachHostView method reads composeHost, moves it between singlePaneContainer and splitShadeContainer, and adjusts layout parameters.
- refreshMediaPosition combines stock lockscreen/doze/bypass state with AxDynamicBarSettings, including the hide-media-player option. Replacing the whole method would risk breaking lockscreen visibility and the dynamic bar.
- A native lockscreen-media option needs separate verification of MediaHost view initialization, attachment, visibility flows and listener lifecycles. No speculative field replacement is implemented.

## Expanded volume

VolumePanelFactory and the native VolumePanelComponent factory and view-model graph are present. The existing native VolumeDialogPlugin already has its own component factory. Test the expanded panel path before adding a second hook.

## Power menu

GlobalActionsImpl has a GlobalActionsDialogLite field. The latter includes LineageGlobalActions, a restart submenu, and user/power/overflow action collections. There is no separate obvious Axion power-menu provider in this inspection. Preserve emergency and lockscreen behavior; a later restoration should target individual appearance/action policies, not remove the entire global-actions implementation.

No additional SystemUI feature is enabled by this release-versioning change. Current native volume and QS/shade options remain experimental.

## Follow-up bytecode validation

### Lockscreen media (blocked on native view construction)

The supplied MediaHost class has fields currentBounds, currentClipping, state, mediaCarouselController, mediaDataManager, debugLogger, tmpLocationOnScreen and visibleChangedListeners. Its remaining methods are its constructor and state getters; there is no hostView field, getHostView(), or init(location) method. The native MediaHost object alone is therefore not a usable replacement for KeyguardMediaSwipeFrame. KeyguardMediaController.reattachHostView() moves the Axion frame between containers. Its visibility path also retains bypass, dozing and Dynamic Bar checks. Do not construct or attach a speculative native view; preserve existing media until a native view factory and lifecycle are identified.

### Expanded volume

The native VolumeDialogSettingsButtonInteractor holds VolumePanelGlobalStateInteractor, and the native button callback references setVisible(true). This is the existing expanded-panel entry path, not another Axion provider substitution. The existing native volume feature is the appropriate device test for this path; no redundant hook is added.

### Standard restart menu

GlobalActionsDialogLite.shouldShowRestartSubmenu() is a public boolean method reading the Lineage advanced_reboot setting and keyguard/user restrictions. RestartAction's constructor uses it to select presentation; onPress() uses it to choose submenu or ordinary reboot. The ordinary branch still calls the existing power-off verification check and bouncer when necessary. onLongPress() retains no_safe_boot and authentication checks. A2P now optionally returns false from the submenu selector only, with Axion class and exact member validation. No restart action, verification method, emergency behavior, other power menu items or stored setting is changed. The option defaults off; it is not a full Pixel power-menu replacement.

### Existing QS contract

Rechecked both fragment class names, FragmentHostManager.ExtensionFragmentManager.instantiate and instantiateWithInjections signatures, FragmentService.mInjectionMap (ArrayMap of class-name keys to javax.inject.Provider), AxQsShadePolicy.isSeparateShade(), and AxNotificationStackVisibility.apply(View) plus all three relevant fields. The inspected members match the current hook source. This does not establish that the fragment lifecycle or all notification interactions work correctly on the device.
