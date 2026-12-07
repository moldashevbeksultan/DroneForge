package com.example.droneforge.utils;

import android.content.Context;
import android.content.res.Configuration;
import android.util.Log;

import androidx.annotation.PluralsRes;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

import com.example.droneforge.R;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class LanguageManager {

    private static final String TAG = "DroneForgeLocale";
    private static final String STORAGE_DATE_PATTERN = "yyyy-MM-dd HH:mm:ss";

    private LanguageManager() {
    }

    public static void showLanguageDialog(Context context) {
        String[] languageTags = context.getResources().getStringArray(R.array.app_language_tags);
        String[] languageLabels = context.getResources().getStringArray(R.array.app_language_labels);
        String currentLanguage = getCurrentLanguage(context);
        int selectedIndex = 0;
        for (int index = 0; index < languageTags.length; index++) {
            if (currentLanguage.equals(languageTags[index])) {
                selectedIndex = index;
                break;
            }
        }

        new AlertDialog.Builder(context)
                .setTitle(R.string.language_label)
                .setSingleChoiceItems(languageLabels, selectedIndex, (dialog, which) -> {
                    String selectedLanguage = languageTags[which];
                    dialog.dismiss();
                    if (!selectedLanguage.equals(currentLanguage)) {
                        AppCompatDelegate.setApplicationLocales(
                                LocaleListCompat.forLanguageTags(selectedLanguage));
                    }
                })
                .setNegativeButton(R.string.cancel_button, null)
                .show();
    }

    public static String getCurrentLanguage(Context context) {
        LocaleListCompat applicationLocales = AppCompatDelegate.getApplicationLocales();
        if (!applicationLocales.isEmpty() && applicationLocales.get(0) != null) {
            return supportedLanguage(applicationLocales.get(0).getLanguage());
        }

        Configuration configuration = context.getResources().getConfiguration();
        Locale systemLocale = configuration.getLocales().get(0);
        return supportedLanguage(systemLocale.getLanguage());
    }

    public static Locale getCurrentLocale(Context context) {
        return Locale.forLanguageTag(getCurrentLanguage(context));
    }

    public static String getString(Context context, @StringRes int resourceId, Object... arguments) {
        return String.format(
                getCurrentLocale(context),
                context.getString(resourceId),
                arguments);
    }

    public static String getQuantityString(Context context, @PluralsRes int resourceId,
                                           int quantity, Object... arguments) {
        String format = context.getResources().getQuantityString(resourceId, quantity);
        return String.format(getCurrentLocale(context), format, arguments);
    }

    public static String formatStoredDateTime(Context context, String storedDateTime) {
        SimpleDateFormat storageFormat = new SimpleDateFormat(
                STORAGE_DATE_PATTERN, Locale.ROOT);
        storageFormat.setLenient(false);
        try {
            Date parsedDate = storageFormat.parse(storedDateTime);
            if (parsedDate == null) {
                Log.w(TAG, "Stored date-time could not be parsed.");
                return storedDateTime;
            }
            return DateFormat.getDateTimeInstance(
                    DateFormat.SHORT,
                    DateFormat.SHORT,
                    getCurrentLocale(context)).format(parsedDate);
        } catch (ParseException exception) {
            Log.w(TAG, "Stored date-time could not be parsed.", exception);
            return storedDateTime;
        }
    }

    private static String supportedLanguage(String language) {
        if ("kk".equals(language) || "ru".equals(language) || "en".equals(language)) {
            return language;
        }
        return "en";
    }
}
