package com.shimuappstudio.tubetask.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class TimeUtils {

    public static String getTimeAgo(String timestamp) {
        if (timestamp == null || timestamp.isEmpty() || timestamp.equalsIgnoreCase("Online")) {
            return "Online";
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        try {
            Date past = sdf.parse(timestamp);
            Date now = new Date();

            long diff = now.getTime() - past.getTime();
            if (diff < 0) diff = 0;

            long seconds = TimeUnit.MILLISECONDS.toSeconds(diff);
            long minutes = TimeUnit.MILLISECONDS.toMinutes(diff);
            long hours = TimeUnit.MILLISECONDS.toHours(diff);
            long days = TimeUnit.MILLISECONDS.toDays(diff);

            if (seconds < 60) {
                return "Online";
            } else if (minutes < 60) {
                return minutes + (minutes == 1 ? " min ago" : " mins ago");
            } else if (hours < 24) {
                return hours + (hours == 1 ? " hr ago" : " hrs ago");
            } else if (days < 7) {
                return days + (days == 1 ? " day ago" : " days ago");
            } else {
                return new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(past);
            }
        } catch (ParseException e) {
            // If it's not a timestamp, maybe it's already a "time ago" string from server
            return timestamp;
        }
    }
}
