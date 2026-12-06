package com.thekeeperofpie.artistalleydatabase.shared.alley.data

import kotlinx.serialization.Serializable
import kotlin.jvm.JvmInline

// TODO: Not actually encrypted yet, will be done in follow-up
@JvmInline
@Serializable
value class EncryptedArtistId(val id: String)

// TODO: Not actually encrypted yet, will be done in follow-up
@JvmInline
@Serializable
value class EncryptedStampRallyId(val id: String)

@JvmInline
@Serializable
value class EncryptedNotes(val notes: String)

