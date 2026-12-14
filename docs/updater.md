# In-app updates

Open Tools > Updates. Debug builds default to Development; release builds default to Stable. Development includes stable releases. Channel choice persists locally and is independent of Xposed availability.

Only main can publish development releases. The catalog supplies the base version. CI uses the full Git SHA and commit count: development names are MAJOR.MINOR.PATCH-<12-character hash>, and stable names are MAJOR.MINOR.PATCH. Both tags are prefixed with v. For N reachable commits, development versionCode = 2*N and stable versionCode = 2*N+1. Reruns keep the same identity; a stable build of the same commit can replace a development build. Do not rewrite published history. Local builds default to the catalog version code and debug names end in -local unless a2pGitHash is provided. Stable tags must match the catalog and be on main's history.

Release notes list commit subjects since the closest published ancestor (stable-only for stable releases, either channel for development). Legacy debug-N-M tags are eligible changelog baselines. Drafts and same-commit releases are excluded. Existing publications are not overwritten. APK asset names remain unchanged for older updater clients.

CI extracts package, code, name, minimum SDK, size and SHA-256 from the signed APK and attaches update-<versionCode>.json. Legacy releases without metadata are ignored. The updater uses GitHub's latest stable release and up to 100 recent releases for Development, validates asset URLs, compares version codes, streams the APK to private cache, verifies its digest, package, version, minimum SDK and exact current signing-certificate set, then opens the native Android APK installer through a restricted FileProvider and system-only installer resolution. Certificate rotation is not supported yet. Android still enforces the final installation checks.

No root installation, automatic background downloads, silent installation or GitHub credentials. If unknown-source permission is denied, grant it in Android Settings and return to Install. Downloads are cancellable between reads; network timeouts bound blocked reads. Downloaded files are not guaranteed to survive process death. This first implementation uses explicit checks on the Updates screen, not scheduled checks, and does not report installation success or restart the hooked processes automatically.

SystemUI: see native-systemui.md for the opt-in native QS/shade implementation and restart workflow.

