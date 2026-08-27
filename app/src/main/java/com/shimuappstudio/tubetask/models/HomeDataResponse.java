package com.shimuappstudio.tubetask.models;

import java.util.List;

public class HomeDataResponse {
    private boolean error;
    private String marquee;
    private List<SliderItem> sliders;
    private double usd_to_bdt_rate;
    private double max_subscribe_reward;
    private double max_view_reward;

    public boolean isError() {
        return error;
    }

    public String getMarquee() {
        return marquee;
    }

    public List<SliderItem> getSliders() {
        return sliders;
    }

    public double getUsdToBdtRate() {
        return usd_to_bdt_rate;
    }

    public double getMaxSubscribeReward() {
        return max_subscribe_reward;
    }

    public double getMaxViewReward() {
        return max_view_reward;
    }
}
