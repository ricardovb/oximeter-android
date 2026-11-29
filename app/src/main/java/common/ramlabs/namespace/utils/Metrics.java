package common.ramlabs.namespace.utils;

import android.graphics.Color;

import java.util.Locale;

public class Metrics {

    public static String LOG_TAG;

    // REST OF METRICS
    public static float Density = 1;
    public static final long MinStatsMilis = 5000;
    public static final float MinWayPointDistance = 0.010f;

    public static String GetTimeStampText(long timestamp, boolean fullText) {
        String text = "";

        if (timestamp <= 0)
            return "0s";

        final int seconds = (int) (timestamp / 1000);
        if (((seconds % 60) > 0) || fullText)
            text = String.format(Locale.ENGLISH, "%02d", seconds % 60) + "s";

        final int minutes = seconds / 60;
        if (((minutes % 60) > 0) || fullText) {
            if (!text.equals(""))
                text = " " + text;
            text = String.format(Locale.ENGLISH, "%02d", minutes % 60) + "m" + text;
        }

        final int hours = minutes / 60;
        if ((hours > 0) || fullText) {
            if (!text.equals(""))
                text = " " + text;
            text = String.format(Locale.ENGLISH, "%02d", hours) + "h" + text;
        }

        return text;
    }

    public static int GetDesnivelColor(int desnivel, double distance) {
        int red = (int) (((desnivel) / (distance * 1000)) * 1500f);
        int green = 0;

        if (red > 255)
            red = 255;
        if (red < 0) {
            if (red < -255)
                red = -255;
            green = -red;
            red = 0;
        }

        return Color.rgb(red, green, 0);
    }

    public static float CropValue(float value, float minValue, float maxValue) {
        if (value < minValue)
            return minValue;

        if (value > maxValue)
            return maxValue;

        return value;
    }

    public static double CropValue(double value, double minValue, double maxValue) {
        if (value < minValue)
            return minValue;

        if (value > maxValue)
            return maxValue;

        return value;
    }

    public static int CropValue(int value, int minValue, int maxValue) {
        if (value < minValue)
            return minValue;

        if (value > maxValue)
            return maxValue;

        return value;
    }

    public static String trim(String string) {
        if (string == null)
            return null;
        string = string.trim();
        if (string.length() == 0)
            return null;
        else
            return string;
    }

    public static Integer parseInteger(String string) {
        String trimmed = trim(string);
        if (trimmed != null) {
            if (trimmed.startsWith("+"))
                trimmed = trimmed.substring(1);
            return Integer.parseInt(trimmed);
        } else
            return null;
    }

    public static String escape(String string, char escape, char replacement, String defaultString) {
        String trimmed = trim(string);
        if (trimmed != null)
            trimmed = trimmed.replaceAll("\\" + escape, String.valueOf(replacement));
        else
            trimmed = defaultString;
        return trimmed;
    }

    public static String escape(String string, char escape, char replacement) {
        return escape(string, escape, replacement, "");
    }

}
