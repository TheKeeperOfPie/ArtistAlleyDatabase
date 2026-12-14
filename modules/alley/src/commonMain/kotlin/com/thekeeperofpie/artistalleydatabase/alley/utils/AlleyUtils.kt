package com.thekeeperofpie.artistalleydatabase.alley.utils

import com.thekeeperofpie.artistalleydatabase.alley.secrets.BuildKonfig

object AlleyUtils {

    const val primaryContactDiscordUsername = BuildKonfig.authorTwoUsername
    const val siteUrl = BuildKonfig.siteUrl
    const val formUrl = BuildKonfig.formUrl
    const val contactLinkBluesky = BuildKonfig.contactLinkBluesky
    const val contactLinkInstagram = BuildKonfig.contactLinkInstagram
    const val contactLinkX = BuildKonfig.contactLinkX
    const val prodImagesUrl = BuildKonfig.prodImagesUrl
    const val serverUrl = BuildKonfig.serverUrl
    const val tmdbApiKey = BuildKonfig.tmdbApiKey
    const val legacySiteDomain = BuildKonfig.legacySiteDomain

    fun discordLoginUrl(isDebug: Boolean) = if (isDebug) {
        BuildKonfig.discordLoginUrlDebug
    } else {
        BuildKonfig.discordLoginUrl
    }

    fun discordDeleteAccountUrl(isDebug: Boolean) = if (isDebug) {
        BuildKonfig.discordDeleteAccountUrlDebug
    } else {
        BuildKonfig.discordDeleteAccountUrl
    }
}
