> Historical implementation notes. The restoration-only refactor removes homepage ordering, glyph and color customization. See [restoration-only.md](restoration-only.md).

# Application polish

No host hook changes. The power-menu and lockscreen work is discontinued. Scope diagnostics distinguish unknown, required, granted, unused and not requested. Missing scope requests are computed only from known configuration and scope state. The dashboard shows per-target scope and no longer claims readiness if scope is missing or unknown.

Main screen labels and feature labels are localized resource references; feature wire keys and host resource names remain unchanged. The editor and catalog still have remaining string migration work. The updater displays generated release notes as readable text, retries failed downloads without discarding update details, refreshes unknown-source installation permission on resume and detects missing cache files. It does not execute Markdown or create arbitrary link actions. Root-only restart and existing signing and update verification remain unchanged.

Unit tests cover scope display and release notes; Android compilation and on-device UI checks are still required.
