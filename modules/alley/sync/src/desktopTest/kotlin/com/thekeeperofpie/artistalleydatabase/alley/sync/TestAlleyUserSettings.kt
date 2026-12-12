package com.thekeeperofpie.artistalleydatabase.alley.sync

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.thekeeperofpie.artistalleydatabase.alley.user.AlleyUserSettings

internal class TestAlleyUserSettings : AlleyUserSettings {
    override var pendingUserAuthCode: String? by mutableStateOf(null)
    override var lastSyncGeneration: Long? by mutableStateOf(null)
    override var userSalt: String? by mutableStateOf(null)
    override var userPasswordVerifierHash: String? by mutableStateOf(null)
}
