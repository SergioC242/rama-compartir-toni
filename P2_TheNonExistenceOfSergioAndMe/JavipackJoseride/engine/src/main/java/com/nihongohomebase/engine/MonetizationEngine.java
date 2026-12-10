package com.nihongohomebase.engine;

public interface MonetizationEngine {
    void programPeriodicNotification(String tag, String title, String message, double secondsPeriod);
    long rewardedAd();
    boolean isRewardEarned(long id);
    long bannerAd();
}
