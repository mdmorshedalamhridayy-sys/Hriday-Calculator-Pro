package com.example.ads

import android.app.Activity
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicBoolean

data class AdStatus(
    val isInitialized: Boolean = false,
    val canRequestAds: Boolean = false,
    val privacyOptionsRequired: Boolean = false,
    val interstitialReady: Boolean = false,
    val rewardedReady: Boolean = false,
    val lastError: String? = null
)

class AdManager(private val appContext: Context) {

    private val initialized = AtomicBoolean(false)
    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null
    private var consentInfo: ConsentInformation? = null

    private val _status = MutableStateFlow(AdStatus())
    val status: StateFlow<AdStatus> = _status.asStateFlow()

    fun isNetworkAvailable(): Boolean {
        return try {
            val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return false
            val network = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        } catch (_: Throwable) {
            false
        }
    }

    fun gatherConsentAndInitialize(activity: Activity) {
        if (!isNetworkAvailable()) {
            _status.value = _status.value.copy(
                canRequestAds = false,
                lastError = "Offline mode — ads paused"
            )
            return
        }
        try {
            val info = UserMessagingPlatform.getConsentInformation(activity)
            consentInfo = info
            val params = ConsentRequestParameters.Builder().build()

            info.requestConsentInfoUpdate(
                activity,
                params,
                {
                    UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { formError ->
                        if (formError != null) {
                            Log.w(TAG, "UMP form error: ${formError.message}")
                        }
                        val privacyReq = info.privacyOptionsRequirementStatus ==
                            ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
                        _status.value = _status.value.copy(
                            canRequestAds = info.canRequestAds(),
                            privacyOptionsRequired = privacyReq
                        )
                        if (info.canRequestAds()) {
                            initializeMobileAds()
                        }
                    }
                },
                { reqError ->
                    Log.w(TAG, "UMP consent update failed: ${reqError.message}")
                    _status.value = _status.value.copy(lastError = reqError.message)
                    if (info.canRequestAds()) {
                        initializeMobileAds()
                    }
                }
            )
            if (info.canRequestAds()) {
                initializeMobileAds()
            }
        } catch (t: Throwable) {
            Log.w(TAG, "Ad consent init skipped: ${t.message}")
            _status.value = _status.value.copy(lastError = t.message)
        }
    }

    fun showPrivacyOptionsForm(activity: Activity, onComplete: (String?) -> Unit) {
        try {
            UserMessagingPlatform.showPrivacyOptionsForm(activity) { error ->
                onComplete(error?.message)
            }
        } catch (t: Throwable) {
            onComplete(t.message ?: "Consent options unavailable offline")
        }
    }

    private fun initializeMobileAds() {
        if (!initialized.compareAndSet(false, true)) return
        try {
            MobileAds.initialize(appContext) {
                _status.value = _status.value.copy(isInitialized = true, canRequestAds = true)
                preloadInterstitial()
                preloadRewarded()
            }
        } catch (t: Throwable) {
            initialized.set(false)
            Log.w(TAG, "MobileAds init failed: ${t.message}")
            _status.value = _status.value.copy(lastError = t.message)
        }
    }

    fun preloadInterstitial() {
        if (!_status.value.canRequestAds || interstitialAd != null) return
        try {
            InterstitialAd.load(
                appContext,
                AdConfig.interstitialUnitId,
                AdRequest.Builder().build(),
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        interstitialAd = ad
                        _status.value = _status.value.copy(interstitialReady = true)
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        interstitialAd = null
                        _status.value = _status.value.copy(interstitialReady = false, lastError = error.message)
                    }
                }
            )
        } catch (t: Throwable) {
            Log.w(TAG, "Interstitial load error: ${t.message}")
        }
    }

    fun maybeShowInterstitial(
        activity: Activity,
        isAdFree: Boolean,
        toolOpensCount: Int,
        lastShownMillis: Long,
        onShown: () -> Unit
    ) {
        if (isAdFree) return
        val now = System.currentTimeMillis()
        val cooledDown = now - lastShownMillis >= AdConfig.INTERSTITIAL_COOLDOWN_MS
        if (toolOpensCount < AdConfig.MIN_TOOL_OPENS_BEFORE_INTERSTITIAL || !cooledDown) return

        val ad = interstitialAd ?: run {
            preloadInterstitial()
            return
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                _status.value = _status.value.copy(interstitialReady = false)
                preloadInterstitial()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                interstitialAd = null
                _status.value = _status.value.copy(interstitialReady = false)
                preloadInterstitial()
            }

            override fun onAdShowedFullScreenContent() {
                onShown()
            }
        }
        ad.show(activity)
    }

    fun preloadRewarded() {
        if (!_status.value.canRequestAds || rewardedAd != null) return
        try {
            RewardedAd.load(
                appContext,
                AdConfig.rewardedUnitId,
                AdRequest.Builder().build(),
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        rewardedAd = ad
                        _status.value = _status.value.copy(rewardedReady = true)
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        rewardedAd = null
                        _status.value = _status.value.copy(rewardedReady = false, lastError = error.message)
                    }
                }
            )
        } catch (t: Throwable) {
            Log.w(TAG, "Rewarded load error: ${t.message}")
        }
    }

    fun showRewardedForAdFree(
        activity: Activity,
        onRewardEarned: () -> Unit,
        onUnavailable: (String) -> Unit
    ) {
        val ad = rewardedAd ?: run {
            preloadRewarded()
            onUnavailable("Ad not loaded yet (offline or loading). Please try again shortly.")
            return
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                _status.value = _status.value.copy(rewardedReady = false)
                preloadRewarded()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                rewardedAd = null
                _status.value = _status.value.copy(rewardedReady = false)
                preloadRewarded()
                onUnavailable(error.message)
            }
        }
        ad.show(activity) {
            onRewardEarned()
        }
    }

    companion object {
        private const val TAG = "HridayAdManager"
    }
}
