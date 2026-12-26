package com.example.ads

import com.example.BuildConfig

/**
 * Centralized Google AdMob configuration.
 * - Release builds use the configured production Banner, Interstitial, and Rewarded unit IDs
 *   (overridable via Gradle properties). Native ads remain disabled in release until ADMOB_NATIVE_ID is set.
 * - Debug builds always use official Google Test Ad Unit IDs to prevent invalid traffic.
 * - Pass -PADMOB_APP_ID=ca-app-pub-XXXXXXXXXXXXXXXX~XXXXXXXXXX before publishing to Google Play.
 */
object AdConfig {
    val appId: String = BuildConfig.ADMOB_APP_ID
    val bannerUnitId: String = BuildConfig.ADMOB_BANNER_ID
    val interstitialUnitId: String = BuildConfig.ADMOB_INTERSTITIAL_ID
    val nativeUnitId: String = BuildConfig.ADMOB_NATIVE_ID
    val rewardedUnitId: String = BuildConfig.ADMOB_REWARDED_ID

    // Strict frequency capping — never intrude during calculation entry
    const val MIN_TOOL_OPENS_BEFORE_INTERSTITIAL = 6
    const val INTERSTITIAL_COOLDOWN_MS = 120_000L
    const val REWARD_AD_FREE_HOURS = 24L
}
