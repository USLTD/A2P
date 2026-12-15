package io.github.usltd.a2p

import io.github.usltd.a2p.core.config.*
import io.github.usltd.a2p.core.update.ReleaseNotes
import io.github.usltd.a2p.ui.screens.dashboard.DashboardUiState
import io.github.usltd.a2p.ui.screens.dashboard.TargetScopeStatus
import org.junit.Assert.*
import org.junit.Test

class AppUiPolicyTest {
    @Test fun unknownScopeIsNotMissing() {
        assertTrue(DashboardUiState().missingScopes.isEmpty())
        assertEquals(TargetScopeStatus.UNKNOWN, DashboardUiState().targetScopeStatus(HookTarget.SETTINGS))
    }

    @Test fun coreScopeIsIndependentOfMasterAndHostGrants() {
        val state = DashboardUiState(service = true, moduleActive = true, scopeAvailable = true,
            selfScopeGranted = false, preferencesAvailable = true,
            config = Config(mapOf(Feature.ENABLED to false)))
        assertTrue(state.coreScopeMissing)
        assertTrue(state.missingScopes.isEmpty())
        assertFalse(state.copy(selfScopeGranted = true).coreScopeMissing)
        assertFalse(state.copy(selfScopeGranted = null).coreScopeMissing)
        assertFalse(state.copy(moduleActive = false).coreScopeMissing)
        assertFalse(state.copy(service = false).coreScopeMissing)
        assertTrue(state.copy(requestingCoreScope = true).scopeRequestInProgress)
        assertTrue(state.copy(requestingScope = true).scopeRequestInProgress)
    }

    @Test fun reportsRequiredAndUnusedGrantsSeparately() {
        val state = DashboardUiState(scopeAvailable = true, preferencesAvailable = true,
            grantedScopes = setOf(HookTarget.SYSTEM_UI))
        assertEquals(setOf(HookTarget.SETTINGS), state.missingScopes)
        assertEquals(TargetScopeStatus.REQUIRED, state.targetScopeStatus(HookTarget.SETTINGS))
        assertEquals(TargetScopeStatus.UNUSED, state.targetScopeStatus(HookTarget.SYSTEM_UI))
        assertEquals(TargetScopeStatus.GRANTED, state.copy(grantedScopes = setOf(HookTarget.SETTINGS)).targetScopeStatus(HookTarget.SETTINGS))
    }

    @Test fun generatedReleaseNotesAreReadable() {
        val sha = "a".repeat(40)
        val raw = "## Changes\n- Fix &amp; verify ([`aaaaaaa`](https://github.com/USLTD/A2P/commit/$sha))"
        val lines = ReleaseNotes.display(raw)
        assertTrue(lines[0].heading)
        assertTrue(lines[1].bullet)
        assertEquals("Fix & verify", lines[1].text)
        assertEquals("Legacy release", ReleaseNotes.display("Legacy release").single().text)
    }
}
