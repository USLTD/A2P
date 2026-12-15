# Restart planner

RestartPlan records desired effective feature keys for each package, the baseline at the last known restart boundary, forced pending targets, module version code and boot count. Scope and the master switch affect the effective set. Hidden/dependent features that cannot run do not introduce a restart requirement. An unused scope is equivalent to an empty feature set.

After a known baseline, a toggle reverted before applying cancels its pending restart. A grant followed by revocation cancels if no hooks were loaded at the baseline. Revoking a grant for previously active features remains pending to unload them. Each successful root restart advances only its own baseline. A reboot observed through a higher BOOT_COUNT advances the previous desired baseline and clears forced notices; subsequent changes are compared separately. First migration without a reliable baseline and APK version changes conservatively mark previously/currently active targets pending. Unknown scope or boot state does not establish a new known boundary.

The persisted snapshot is an estimate based on configuration and verified restart action, not host hook acknowledgement. External process restarts, remote preference changes during process startup, failed registration, early boot injection timing and external module updates may differ. No host-to-app channel was added. Never display confirmed hook execution based on a root command alone. If root or configuration access is unavailable, pending status remains. No ADB commands or startup root prompts.

Old backup schemas remain importable; native activity chips defaults off when missing. Only a granted SystemUI scope is needed for this additional hook.
