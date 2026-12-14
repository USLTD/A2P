# In-app updates

Open Tools > Updates. Debug builds default to Development; release builds default to Stable. Development includes stable releases. Channel choice persists locally and is independent of Xposed availability.

Only main can publish development releases. Publishing workflows fetch full Git history and use the number of commits reachable from HEAD as a shared version code. This increases along main's ancestry without separate workflow counters; reruns of the same commit keep the same code. Stable tags must be on main's history and match the catalog versionName. Do not rewrite published history or publish older commits as newer updates. Local builds default to the catalog version code; use -Pa2pVersionCode="$(git rev-list --count HEAD)" to match CI. A stable and development APK built from the same commit have the same code and are not offered as updates to each other.

CI extracts package, code, name, minimum SDK, size and SHA-256 from the signed APK and attaches update-<versionCode>.json. Legacy releases without metadata are ignored. The updater uses GitHub's latest stable release and up to 100 recent releases for Development, validates asset URLs, compares version codes, streams the APK to private cache, verifies its digest, package, version, minimum SDK and exact current signing-certificate set, then opens the native Android APK installer through a restricted FileProvider and system-only installer resolution. Certificate rotation is not supported yet. Android still enforces the final installation checks.

No root installation, automatic background downloads, silent installation or GitHub credentials. If unknown-source permission is denied, grant it in Android Settings and return to Install. Downloads are cancellable between reads; network timeouts bound blocked reads. Downloaded files are not guaranteed to survive process death. This first implementation uses explicit checks on the Updates screen, not scheduled checks, and does not report installation success or restart the hooked processes automatically.

SystemUI follow-up: validate the native QS fragment registration and Axion shade policy as a combined experimental option before exposing it; preserve native tiles, notifications and gestures. Keep volume, QS/shade and later appearance options independent.

