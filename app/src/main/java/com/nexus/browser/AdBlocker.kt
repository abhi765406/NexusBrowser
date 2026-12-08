package com.nexus.browser
object AdBlocker {
 private val patterns = listOf("doubleclick.net","googlesyndication.com","ads.","/ads/","popads","adnxs.com","taboola.com","outbrain.com","google-analytics","facebook.net/tr")
 fun shouldBlock(url: String): Boolean { val u=url.lowercase(); return patterns.any { u.contains(it) } }
 fun isEnabled(prefs: android.content.SharedPreferences) = prefs.getBoolean("adblock", true)
}
