package com.nihongohomebase.engine_android;

import android.app.Activity;
import android.content.Context;
import android.util.Log;

import com.google.android.libraries.ads.mobile.sdk.common.AdRequest;
import com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError;
import com.google.android.libraries.ads.mobile.sdk.initialization.InitializationConfig;
import com.google.android.libraries.ads.mobile.sdk.rewarded.RewardedAd;

import androidx.work.Data;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.google.android.libraries.ads.mobile.sdk.MobileAds;
import com.google.android.libraries.ads.mobile.sdk.common.PreloadConfiguration;
import com.google.android.libraries.ads.mobile.sdk.rewarded.RewardedAdEventCallback;
import com.google.android.libraries.ads.mobile.sdk.rewarded.RewardedAdPreloader;
import com.nihongohomebase.engine.MonetizationEngine;
import com.nihongohomebase.engine_android.monetization_engine_android.NotificationWorkerAndroid;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

public class MonetizationEngineAndroid implements MonetizationEngine {
    private static final String TAG = "RewardedAds";
    private static final String APP_ID = "ca-app-pub-3940256099942544~3347511713";
    private static final String AD_UNIT_ID = "ca-app-pub-3940256099942544/5224354917";
    private final Activity activity;
    private final Context context;
    private long nextId = 1;
    private boolean adsInitialized = false;
    private final Set<Long> rewardedIds = ConcurrentHashMap.newKeySet();
    public MonetizationEngineAndroid(Context context, Activity activity) {
        this.activity = activity;
        this.context = context;

    }

    public synchronized void initAds() {
        if (adsInitialized) return;
        adsInitialized = true;

        MobileAds.initialize(
                context.getApplicationContext(),
                new InitializationConfig.Builder(APP_ID).build(),
                status -> {initAdTypes();});
    }

    private void initAdTypes(){
        RewardedAdPreloader.start(AD_UNIT_ID,
                new PreloadConfiguration(new AdRequest.Builder(AD_UNIT_ID).build()));
    }

    // TODO XXX: this function behaviour is a one time notification, implement periodic, read <https://developer.android.com/reference/androidx/work/PeriodicWorkRequest>
    @Override
    public void programPeriodicNotification(String tag, String title, String message, double secondsPeriod) {
        OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(
                        NotificationWorkerAndroid.class
                ).setInitialDelay((long)secondsPeriod, TimeUnit.SECONDS).setInputData(new Data.Builder()
                        // e.g.
                        // .putString("key", key)
                        .putString("title", title)
                        .putString("message", message)
                        .build()
                ).addTag(tag)
                .build();

        WorkManager.getInstance(context).enqueueUniqueWork(
                "MonetizationEngineAndroid.programPeriodicNotification",
                ExistingWorkPolicy.REPLACE,
                request
        );
    }


    @Override
    public long rewardedAd() {
        final RewardedAd ad = RewardedAdPreloader.pollAd(AD_UNIT_ID);
        if (ad == null) {
            Log.e(TAG, "Rewarded ad is not available.");
            return -1;
        }
        Log.d(TAG, "Rewarded ad response info: " + ad.getResponseInfo());
        ad.setAdEventCallback(new RewardedAdEventCallback() {
            @Override
            public void onAdImpression() {
                Log.d(TAG, "Rewarded ad recorded an impression.");
            }

            @Override
            public void onAdFailedToShowFullScreenContent(FullScreenContentError error) {
                Log.e(TAG, "Rewarded ad failed to show: " + error.getMessage());
            }
        });

        final long id = nextId++;
        activity.runOnUiThread(() -> ad.show(activity, rewardItem -> {
            Log.d(TAG, "User earned reward: " + rewardItem.getAmount());
            rewardedIds.add(id);
        }));
        return id;
    }

    @Override
    public boolean isRewardEarned(long id) {
        return rewardedIds.contains(id);
    }

    @Override
    public long bannerAd() {
        return -1;
    }
}
