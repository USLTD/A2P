> Historical implementation notes. The restoration-only refactor removes homepage ordering, glyph and color customization. See [restoration-only.md](restoration-only.md).

# Host resources and reflection

A2P uses compiled R identifiers for its own resources and android.R for public platform resources. Host IDs cannot be linked against A2P's R class.

- HostResources is the only getIdentifier boundary. It is scoped to a target, caches positive IDs for each Resources/AssetManager identity and uses weak Resources keys. Missing resources are retried; colors and drawables are resolved with the active host context each time.
- SettingsHost is shared by the Settings feature instances. Host classes, Preference members and fragment methods are resolved lazily and cached. The icon binding lookup is resolved at registration.
- Icon centering skips the mutation/refresh sequence only if the existing sizes, gravity and insets already match. Changed icons retain the previous refresh sequence.
- HomepageGlyph validates persisted names without changing the home_layout_v1 or backup representation. Color parsing and catalog indices avoid redundant allocations.

No numeric host IDs, no new dependencies, no project-wide lint suppression. Device regression testing remains required.
