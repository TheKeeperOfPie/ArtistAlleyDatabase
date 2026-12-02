package com.thekeeperofpie.artistalleydatabase.alley.models

import androidx.compose.ui.graphics.vector.ImageVector
import artistalleydatabase.modules.alley.models.generated.resources.Res
import artistalleydatabase.modules.alley.models.generated.resources.alley_link_label_ao3
import artistalleydatabase.modules.alley.models.generated.resources.alley_link_label_art_station
import artistalleydatabase.modules.alley.models.generated.resources.alley_link_label_big_cartel
import artistalleydatabase.modules.alley.models.generated.resources.alley_link_label_bluesky
import artistalleydatabase.modules.alley.models.generated.resources.alley_link_label_cara
import artistalleydatabase.modules.alley.models.generated.resources.alley_link_label_carrd
import artistalleydatabase.modules.alley.models.generated.resources.alley_link_label_deviant_art
import artistalleydatabase.modules.alley.models.generated.resources.alley_link_label_discord
import artistalleydatabase.modules.alley.models.generated.resources.alley_link_label_etsy
import artistalleydatabase.modules.alley.models.generated.resources.alley_link_label_facebook
import artistalleydatabase.modules.alley.models.generated.resources.alley_link_label_faire
import artistalleydatabase.modules.alley.models.generated.resources.alley_link_label_gallery_nucleus
import artistalleydatabase.modules.alley.models.generated.resources.alley_link_label_game_jolt
import artistalleydatabase.modules.alley.models.generated.resources.alley_link_label_github
import artistalleydatabase.modules.alley.models.generated.resources.alley_link_label_gumroad
import artistalleydatabase.modules.alley.models.generated.resources.alley_link_label_inprnt
import artistalleydatabase.modules.alley.models.generated.resources.alley_link_label_instagram
import artistalleydatabase.modules.alley.models.generated.resources.alley_link_label_itch_io
import artistalleydatabase.modules.alley.models.generated.resources.alley_link_label_kickstarter
import artistalleydatabase.modules.alley.models.generated.resources.alley_link_label_ko_fi
import artistalleydatabase.modules.alley.models.generated.resources.alley_link_label_linktree
import artistalleydatabase.modules.alley.models.generated.resources.alley_link_label_patreon
import artistalleydatabase.modules.alley.models.generated.resources.alley_link_label_picarto
import artistalleydatabase.modules.alley.models.generated.resources.alley_link_label_pixiv
import artistalleydatabase.modules.alley.models.generated.resources.alley_link_label_redbubble
import artistalleydatabase.modules.alley.models.generated.resources.alley_link_label_shopify
import artistalleydatabase.modules.alley.models.generated.resources.alley_link_label_storenvy
import artistalleydatabase.modules.alley.models.generated.resources.alley_link_label_substack
import artistalleydatabase.modules.alley.models.generated.resources.alley_link_label_threadless
import artistalleydatabase.modules.alley.models.generated.resources.alley_link_label_threads
import artistalleydatabase.modules.alley.models.generated.resources.alley_link_label_tik_tok
import artistalleydatabase.modules.alley.models.generated.resources.alley_link_label_tmdb
import artistalleydatabase.modules.alley.models.generated.resources.alley_link_label_toyhouse
import artistalleydatabase.modules.alley.models.generated.resources.alley_link_label_tumblr
import artistalleydatabase.modules.alley.models.generated.resources.alley_link_label_twitch
import artistalleydatabase.modules.alley.models.generated.resources.alley_link_label_unvale
import artistalleydatabase.modules.alley.models.generated.resources.alley_link_label_vgen
import artistalleydatabase.modules.alley.models.generated.resources.alley_link_label_weebly
import artistalleydatabase.modules.alley.models.generated.resources.alley_link_label_x
import artistalleydatabase.modules.alley.models.generated.resources.alley_link_label_you_tube
import com.thekeeperofpie.artistalleydatabase.alley.models.logo.ArtStation
import com.thekeeperofpie.artistalleydatabase.alley.models.logo.BigCartel
import com.thekeeperofpie.artistalleydatabase.alley.models.logo.Bluesky
import com.thekeeperofpie.artistalleydatabase.alley.models.logo.Cara
import com.thekeeperofpie.artistalleydatabase.alley.models.logo.Carrd
import com.thekeeperofpie.artistalleydatabase.alley.models.logo.DeviantArt
import com.thekeeperofpie.artistalleydatabase.alley.models.logo.Discord
import com.thekeeperofpie.artistalleydatabase.alley.models.logo.Etsy
import com.thekeeperofpie.artistalleydatabase.alley.models.logo.Facebook
import com.thekeeperofpie.artistalleydatabase.alley.models.logo.Faire
import com.thekeeperofpie.artistalleydatabase.alley.models.logo.GalleryNucleus
import com.thekeeperofpie.artistalleydatabase.alley.models.logo.GameJolt
import com.thekeeperofpie.artistalleydatabase.alley.models.logo.Github
import com.thekeeperofpie.artistalleydatabase.alley.models.logo.Gumroad
import com.thekeeperofpie.artistalleydatabase.alley.models.logo.Inprnt
import com.thekeeperofpie.artistalleydatabase.alley.models.logo.Instagram
import com.thekeeperofpie.artistalleydatabase.alley.models.logo.ItchIo
import com.thekeeperofpie.artistalleydatabase.alley.models.logo.Kickstarter
import com.thekeeperofpie.artistalleydatabase.alley.models.logo.KoFi
import com.thekeeperofpie.artistalleydatabase.alley.models.logo.Linktree
import com.thekeeperofpie.artistalleydatabase.alley.models.logo.Patreon
import com.thekeeperofpie.artistalleydatabase.alley.models.logo.Picarto
import com.thekeeperofpie.artistalleydatabase.alley.models.logo.Pixiv
import com.thekeeperofpie.artistalleydatabase.alley.models.logo.Redbubble
import com.thekeeperofpie.artistalleydatabase.alley.models.logo.Shopify
import com.thekeeperofpie.artistalleydatabase.alley.models.logo.Storenvy
import com.thekeeperofpie.artistalleydatabase.alley.models.logo.Substack
import com.thekeeperofpie.artistalleydatabase.alley.models.logo.Threadless
import com.thekeeperofpie.artistalleydatabase.alley.models.logo.Threads
import com.thekeeperofpie.artistalleydatabase.alley.models.logo.TikTok
import com.thekeeperofpie.artistalleydatabase.alley.models.logo.Tmdb
import com.thekeeperofpie.artistalleydatabase.alley.models.logo.Toyhouse
import com.thekeeperofpie.artistalleydatabase.alley.models.logo.Tumblr
import com.thekeeperofpie.artistalleydatabase.alley.models.logo.Twitch
import com.thekeeperofpie.artistalleydatabase.alley.models.logo.Unvale
import com.thekeeperofpie.artistalleydatabase.alley.models.logo.Vgen
import com.thekeeperofpie.artistalleydatabase.alley.models.logo.Weebly
import com.thekeeperofpie.artistalleydatabase.alley.models.logo.YouTube
import com.thekeeperofpie.artistalleydatabase.alley.models.logo._AO3
import com.thekeeperofpie.artistalleydatabase.alley.models.logo._X
import org.jetbrains.compose.resources.StringResource

enum class Logo(
    val label: StringResource,
    val icon: ImageVector,
) {

    // https://commons.wikimedia.org/wiki/File:Logo_Archive_of_Our_Own.svg
    AO3(
        label = Res.string.alley_link_label_ao3,
        icon = _AO3,
    ),

    // https://www.artstation.com/about/logo
    ART_STATION(
        label = Res.string.alley_link_label_art_station,
        icon = ArtStation,
    ),

    // Converted using Inkscape from https://www.bigcartel.com/resources/help/article/brand-guide
    BIG_CARTEL(
        label = Res.string.alley_link_label_big_cartel,
        icon = BigCartel,
    ),

    // https://nucleoapp.com/social-media-icons
    BLUESKY(
        label = Res.string.alley_link_label_bluesky,
        icon = Bluesky,
    ),

    // https://blog.cara.app/cara-logos
    CARA(
        label = Res.string.alley_link_label_cara,
        icon = Cara,
    ),

    // https://carrd.co/docs/general/brand-assets
    CARRD(
        label = Res.string.alley_link_label_carrd,
        icon = Carrd,
    ),

    // https://nucleoapp.com/social-media-icons
    DEVIANT_ART(
        label = Res.string.alley_link_label_deviant_art,
        icon = DeviantArt,
    ),

    // https://github.com/twbs/icons/blob/7ea4d7c9dc85433310fecc399f65a8fa3af5162f/icons/discord.svg
    DISCORD(
        label = Res.string.alley_link_label_discord,
        icon = Discord,
    ),

    // Converted using Inkscape from https://www.etsy.com/press
    ETSY(
        label = Res.string.alley_link_label_etsy,
        icon = Etsy,
    ),

    // Manually converted using Inkscape from https://about.meta.com/brand/resources/facebook/logo/
    FACEBOOK(
        label = Res.string.alley_link_label_facebook,
        icon = Facebook,
    ),

    // https://news.faire.com/company-info/
    FAIRE(
        label = Res.string.alley_link_label_faire,
        icon = Faire,
    ),

    // Manually converted using Inkscape from official logo
    GALLERY_NUCLEUS(
        label = Res.string.alley_link_label_gallery_nucleus,
        icon = GalleryNucleus,
    ),

    // https://gamejolt.com/about
    GAME_JOLT(
        label = Res.string.alley_link_label_game_jolt,
        icon = GameJolt,
    ),

    GITHUB(
        label = Res.string.alley_link_label_github,
        icon = Github,
    ),

    // Manually converted using Inkscape from official logo
    GUMROAD(
        label = Res.string.alley_link_label_gumroad,
        icon = Gumroad,
    ),

    // Converted with Inkscape from https://help.inprnt.com/article/72-is-there-a-high-res-version-of-the-inprnt-logo
    INPRNT(
        label = Res.string.alley_link_label_inprnt,
        icon = Inprnt,
    ),

    // https://github.com/twbs/icons/blob/7ea4d7c9dc85433310fecc399f65a8fa3af5162f/icons/instagram.svg
    INSTAGRAM(
        label = Res.string.alley_link_label_instagram,
        icon = Instagram,
    ),

    // https://itch.io/press-kit
    ITCH_IO(
        label = Res.string.alley_link_label_itch_io,
        icon = ItchIo,
    ),

    // Manually converted using Inkscape from https://www.kickstarter.com/help/brand_assets
    KICKSTARTER(
        label = Res.string.alley_link_label_kickstarter,
        icon = Kickstarter,
    ),

    // https://more.ko-fi.com/brand-assets
    KO_FI(
        label = Res.string.alley_link_label_ko_fi,
        icon = KoFi,
    ),

    // https://uxwing.com/linktree-logo-icon/
    LINKTREE(
        label = Res.string.alley_link_label_linktree,
        icon = Linktree,
    ),

    // https://www.patreon.com/brand
    PATREON(
        label = Res.string.alley_link_label_patreon,
        icon = Patreon,
    ),

    // Converted using Inkscape from https://picarto.tv/site/press
    PICARTO(
        label = Res.string.alley_link_label_picarto,
        icon = Picarto,
    ),

    // Converted using Inkscape from https://www.pixiv.co.jp/news/press-kit/
    PIXIV(
        label = Res.string.alley_link_label_pixiv,
        icon = Pixiv,
    ),

    // Converted using Inkscape from https://redbubble.design/brand/logo
    REDBUBBLE(
        label = Res.string.alley_link_label_redbubble,
        icon = Redbubble,
    ),

    // Converted using Inkscape from https://www.shopify.com/brand-assets
    SHOPIFY(
        label = Res.string.alley_link_label_shopify,
        icon = Shopify,
    ),

    // Manually converted using Inkscape from the official logo
    STORENVY(
        label = Res.string.alley_link_label_storenvy,
        icon = Storenvy,
    ),

    // Converted using Inkscape from https://substack.com/brand
    SUBSTACK(
        label = Res.string.alley_link_label_substack,
        icon = Substack,
    ),

    // Converted using Inkscape from https://www.threadless.com/about-us/
    THREADLESS(
        label = Res.string.alley_link_label_threadless,
        icon = Threadless,
    ),

    // https://github.com/twbs/icons/blob/main/icons/threads.svg
    THREADS(
        label = Res.string.alley_link_label_threads,
        icon = Threads,
    ),

    // https://github.com/twbs/icons/blob/7ea4d7c9dc85433310fecc399f65a8fa3af5162f/icons/tiktok.svg
    TIK_TOK(
        label = Res.string.alley_link_label_tik_tok,
        icon = TikTok,
    ),

    TMDB(
        label = Res.string.alley_link_label_tmdb,
        icon = Tmdb,
    ),

    // https://logos.fandom.com/wiki/Toyhouse
    TOYHOUSE(
        label = Res.string.alley_link_label_toyhouse,
        icon = Toyhouse,
    ),

    // https://uxwing.com/tumblr-icon/
    TUMBLR(
        label = Res.string.alley_link_label_tumblr,
        icon = Tumblr,
    ),

    // https://github.com/twbs/icons/blob/7ea4d7c9dc85433310fecc399f65a8fa3af5162f/icons/twitch.svg
    TWITCH(
        label = Res.string.alley_link_label_twitch,
        icon = Twitch,
    ),

    // https://unvale.io/assets/logo/unvale-logo-white.svg
    UNVALE(
        label = Res.string.alley_link_label_unvale,
        icon = Unvale,
    ),

    // Converted using Inkscape from https://help.vgen.co/hc/en-us/articles/12884824880663-VGen-Brand-Assets
    VGEN(
        label = Res.string.alley_link_label_vgen,
        icon = Vgen,
    ),

    // Converted using Inkscape from https://www.weebly.com/press/press-kit
    WEEBLY(
        label = Res.string.alley_link_label_weebly,
        icon = Weebly,
    ),

    // https://github.com/twbs/icons/blob/7ea4d7c9dc85433310fecc399f65a8fa3af5162f/icons/twitter-x.svg
    X(
        label = Res.string.alley_link_label_x,
        icon = _X,
    ),


    // https://github.com/twbs/icons/blob/7ea4d7c9dc85433310fecc399f65a8fa3af5162f/icons/youtube.svg
    YOU_TUBE(
        label = Res.string.alley_link_label_you_tube,
        icon = YouTube,
    ),
}
