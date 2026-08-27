package com.shimuappstudio.tubetask.utils;

import android.content.Context;
import java.util.Locale;

public class CurrencyFormatter {

    private static final String COUNTRY_BANGLADESH = "Bangladesh";
    private static final String CURRENCY_SYMBOL_BDT = "৳";
    private static final String CURRENCY_SYMBOL_USD = "$";
    
    // Default rate if not provided by server
    private static double usdToBdtRate = 110.0; 

    public static void setUsdToBdtRate(double rate) {
        if (rate > 0) {
            usdToBdtRate = rate;
        }
    }

    public static String formatByLocation(Context context, String amountInUsd) {
        try {
            double amount = Double.parseDouble(amountInUsd);
            String userLocation = SharedPrefManager.getInstance(context).getLocation();

            if (COUNTRY_BANGLADESH.equalsIgnoreCase(userLocation)) {
                double bdtAmount = amount * usdToBdtRate;
                return CURRENCY_SYMBOL_BDT + String.format(Locale.US, "%.2f", bdtAmount);
            } else {
                return CURRENCY_SYMBOL_USD + String.format(Locale.US, "%.2f", amount);
            }
        } catch (Exception e) {
            return CURRENCY_SYMBOL_USD + amountInUsd;
        }
    }
    
    public static String formatByLocation(Context context, double amountInUsd) {
        String userLocation = SharedPrefManager.getInstance(context).getLocation();

        if (COUNTRY_BANGLADESH.equalsIgnoreCase(userLocation)) {
            double bdtAmount = amountInUsd * usdToBdtRate;
            return CURRENCY_SYMBOL_BDT + String.format(Locale.US, "%.2f", bdtAmount);
        } else {
            return CURRENCY_SYMBOL_USD + String.format(Locale.US, "%.2f", amountInUsd);
        }
    }
}
