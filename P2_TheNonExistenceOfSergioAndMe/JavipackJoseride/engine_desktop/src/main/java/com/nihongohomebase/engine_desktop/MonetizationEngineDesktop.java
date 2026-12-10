package com.nihongohomebase.engine_desktop;

import com.nihongohomebase.engine.MonetizationEngine;
public class MonetizationEngineDesktop implements MonetizationEngine {
    @Override
    public void programPeriodicNotification(String tag, String title, String message, double secondsPeriod) {

    }

    @Override
    public long rewardedAd() {
        return 0;
    }

    @Override
    public boolean isRewardEarned(long id) {
        return false;
    }

    @Override
    public long bannerAd() {
        return 0;
    }
}
