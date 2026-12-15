# Restarts and module status

A2P is the unconditional desired core scope; Settings and System UI are also recommended in scope.list (staticScope=false). Missing core scope is requested separately once per ViewModel session and can be retried manually. The framework service reports module activation independently of self-scope listing. Modern libxposed does not self-hook, and the manager controls grants. Settings and System UI grants remain feature-driven and optional; no self hook or self force-stop.

Apply uses only fixed root commands. Settings is force-stopped, persistent System UI is signalled and verified by replacement PID. A root refusal leaves pending changes intact and displays pending restart/reboot. Retry root is explicit. No ADB strings, copy buttons or manual success confirmations. A verified later boot clears persisted pending state. External per-package restarts without root cannot be verified reliably and may leave the pending indicator until reboot.

CI keeps unit tests enabled, removes the unused coroutines-test dependency and retries dependency resolution once with refreshed dependencies. The previous PR's failure was Maven dependency resolution, not Kotlin compilation. Configuration cache is disabled for verification only, avoiding the misleading KSP cache serialization error. JUnit remains at 4.13.2.
