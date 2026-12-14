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
