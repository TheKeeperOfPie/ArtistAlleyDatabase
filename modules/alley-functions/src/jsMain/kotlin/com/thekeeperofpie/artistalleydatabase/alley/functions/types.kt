package com.thekeeperofpie.artistalleydatabase.alley.functions

import com.thekeeperofpie.artistalleydatabase.alley.functions.cloudflare.CloudflareAccessPlugin
import com.thekeeperofpie.artistalleydatabase.cloudflare.D1Database
import com.thekeeperofpie.artistalleydatabase.cloudflare.DurableObjectNamespace
import com.thekeeperofpie.artistalleydatabase.cloudflare.KeyValueStore
import com.thekeeperofpie.artistalleydatabase.cloudflare.R2Bucket
import org.w3c.fetch.Request

external interface EventContext {
    val request: Request
    val env: Env
    val functionPath: String?
    val data: PluginData?
}

external interface PluginData {
    val cloudflareAccess: CloudflareAccessPlugin?
}

external interface Env {
    val ARTIST_ALLEY_DB: D1Database
    val ARTIST_ALLEY_FORM_DB: D1Database
    val ARTIST_ALLEY_USER_DB: D1Database
    val ARTIST_ALLEY_IMAGES_BUCKET: R2Bucket
    val ARTIST_ALLEY_CACHE_KV: KeyValueStore
    val IMAGES_ACCESS_KEY_ID: String
    val IMAGES_SECRET_ACCESS_KEY_ID: String
    val IMAGES_CLOUDFLARE_URL: String
    val LAST_VIEWED_SERVER: DurableObjectNamespace

    val DISCORD_APP_ID: String
    val DISCORD_CLIENT_SECRET: String
    val DISCORD_TOKEN: String
    val DISCORD_REDIRECT_URL: String

    val USER_ID_PEPPER: String
}
