package com.raasipalan.app

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

/**
 * Every outward link the app uses, in one place. Change a value here and rebuild; nothing else
 * in the code hard-codes these URLs. A blank value means "not available yet" and the matching
 * Settings option degrades gracefully instead of opening a broken page.
 *
 * None of this needs the INTERNET permission: the app only hands a URL to another app (Play
 * Store, a browser, WhatsApp...) through a standard Android intent.
 */
object AppLinks {

    /** Raasi Palan's own Play Store listing. Blank until the app is published there. */
    const val PLAY_STORE_LISTING = ""

    /** Direct APK download, used for "Refer a friend" until the Play listing exists. */
    const val APK_DOWNLOAD = "https://github.com/dineshvelu35-sketch/Raasipalan/raw/apk-builds/RaasiPalan.apk"

    /** Developer page for "Explore more apps" (verified from a live Super Apps for India listing). */
    const val DEVELOPER_PAGE = "https://play.google.com/store/apps/developer?id=Super+Apps+for+India"

    private const val PLAY_STORE_PACKAGE = "com.android.vending"

    /** The link a friend should use to get the app: the Play listing once set, otherwise the APK. */
    fun downloadLink(): String? =
        PLAY_STORE_LISTING.trim().ifBlank { APK_DOWNLOAD.trim() }.ifBlank { null }

    /** Localised "Refer a friend" message. Still a complete, useful message if no link is configured. */
    fun referMessage(lang: Int): String {
        val sb = StringBuilder()
        sb.append(L.t("app", lang)).append('\n')
        sb.append(L.t("shareBody", lang))
        downloadLink()?.let { sb.append("\n\n").append(L.t("download", lang)).append(": ").append(it) }
        return sb.toString()
    }

    fun referFriend(ctx: Context, lang: Int) {
        try {
            ShareCard.shareText(ctx, referMessage(lang), L.t("shareVia", lang))
        } catch (e: ActivityNotFoundException) {
            toast(ctx, L.t("noApp", lang))
        }
    }

    /**
     * Opens the developer page in the Play Store app when it's installed, otherwise in any browser.
     * Returns false (and tells the user why) if the link is blank or nothing on the phone can open it.
     */
    fun openDeveloperPage(ctx: Context, lang: Int): Boolean = openUrl(ctx, DEVELOPER_PAGE, lang, preferPlayStore = true)

    fun openUrl(ctx: Context, url: String, lang: Int, preferPlayStore: Boolean = false): Boolean {
        if (url.isBlank()) { toast(ctx, L.t("linkSoon", lang)); return false }
        val uri = Uri.parse(url.trim())
        if (preferPlayStore && tryStart(ctx, Intent(Intent.ACTION_VIEW, uri).setPackage(PLAY_STORE_PACKAGE))) return true
        if (tryStart(ctx, Intent(Intent.ACTION_VIEW, uri))) return true
        toast(ctx, L.t("noApp", lang))
        return false
    }

    private fun tryStart(ctx: Context, intent: Intent): Boolean = try {
        ctx.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); true
    } catch (e: ActivityNotFoundException) {
        false
    } catch (e: SecurityException) {
        false
    }

    private fun toast(ctx: Context, msg: String) = Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show()
}
