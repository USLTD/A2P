# Homepage editor and UI

The supplied Axion Settings APK's top_level_settings_expressive.xml was checked: connectivity -130, apps/appearance -120, device -110, security -100, account -90, support 100. Personalize is inserted after Display (-20). The existing native homepage and Settings-only resource strategy are retained.

- A single drag list is displayed at a time. Open a group to reorder rows or edit individual icons; the overflow menu provides accessible move actions. Full draft preview is available without saving. Save, discard, reset and conflicting external writes are handled explicitly.
- Shared HomepageLayoutPolicy computes order for app preview, editor and hooks. Hidden Personalize remains in the serialized order and retains its slot when visible rows move. Optional host entries are never fabricated. The host inserts Personalize first, then applies order/styles once; unique sibling slots are reused and ties resolved without changing unknown siblings' order values. On setter failure the original orders are restored where possible.
- Icon centering follows native homepage automatically; avatar hiding and details reordering follow native About phone. Legacy flag keys remain readable/exportable, but these internal switches no longer control hook registration. The legacy account-first value remains the default order; moving the account group in the editor replaces the standalone switch. Existing layouts and schema-1 backups are unchanged.
- Preview shows grouped category rows and a distinct generic Google account group, not a fake Accounts row. Icon previews use bundled vector approximations and app dynamic color roles; the actual host's availability, drawable shape, text and overlays can differ. The app does not load arbitrary host drawable classes.
- Dashboard uses a dedicated System UI page, compact scope labels, and one pending changes entry point. No new SystemUI hooks.

Device drag, actual preference ordering, optional rows and icon rendering still require regression testing.

Older A2P versions used a2p_personalize instead of personalize. Both local layout reads and backup imports migrate the known legacy key without changing the schema. Native About hooks are registered only when native homepage registration succeeds.
