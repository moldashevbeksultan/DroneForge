package com.example.droneforge.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.widget.Toast;

import com.example.droneforge.R;

import java.util.ArrayList;
import java.util.List;

public final class PilotProgress {

    private static final String PREFERENCES_NAME = "DroneForgeProgress";
    private static final String KEY_EXPERIENCE = "experience";
    private static final String KEY_TOTAL_BUILDS = "totalBuilds";
    private static final String KEY_FIRST_BUILD = "achievementFirstBuild";
    private static final String KEY_FIVE_BUILDS = "achievementFiveBuilds";
    private static final String KEY_SCORE_1000 = "achievementScore1000";
    private static final String KEY_VIDEO_WATCHED = "achievementVideoWatched";

    private PilotProgress() {
    }

    public static List<Integer> recordBuild(Context context, int totalBuildCount) {
        SharedPreferences preferences = preferences(context);
        int previousBuildCount = preferences.getInt(
                KEY_TOTAL_BUILDS, Math.max(0, totalBuildCount - 1));
        int recordedBuildCount = Math.max(previousBuildCount + 1, totalBuildCount);
        preferences.edit().putInt(KEY_TOTAL_BUILDS, recordedBuildCount).apply();
        addExperience(preferences, 100);
        List<Integer> unlocked = new ArrayList<>();
        unlock(preferences, KEY_FIRST_BUILD, recordedBuildCount >= 1,
                R.string.achievement_first_build, unlocked);
        unlock(preferences, KEY_FIVE_BUILDS, recordedBuildCount >= 5,
                R.string.achievement_five_builds, unlocked);
        return unlocked;
    }

    public static List<Integer> recordGameScore(Context context, int score) {
        SharedPreferences preferences = preferences(context);
        int positiveScore = Math.max(0, score);
        addExperience(preferences, positiveScore);

        List<Integer> unlocked = new ArrayList<>();
        unlock(preferences, KEY_SCORE_1000, positiveScore >= 1000,
                R.string.achievement_game_score, unlocked);
        return unlocked;
    }

    public static List<Integer> recordVideoWatched(Context context) {
        SharedPreferences preferences = preferences(context);
        List<Integer> unlocked = new ArrayList<>();
        if (unlock(preferences, KEY_VIDEO_WATCHED, true,
                R.string.achievement_video_watched, unlocked)) {
            addExperience(preferences, 50);
        }
        return unlocked;
    }

    public static long getExperience(Context context) {
        return preferences(context).getLong(KEY_EXPERIENCE, 0);
    }

    public static int getLevelName(Context context) {
        long experience = getExperience(context);
        if (experience >= 1500) {
            return R.string.level_ace;
        }
        if (experience >= 500) {
            return R.string.level_pilot;
        }
        return R.string.level_rookie;
    }

    public static int getProgressToNextLevel(Context context) {
        long experience = getExperience(context);
        if (experience >= 1500) {
            return 100;
        }
        long levelStart = experience >= 500 ? 500 : 0;
        long nextLevel = experience >= 500 ? 1500 : 500;
        return (int) ((experience - levelStart) * 100 / (nextLevel - levelStart));
    }

    public static boolean isMaxLevel(Context context) {
        return getExperience(context) >= 1500;
    }

    public static long getNextLevelExperience(Context context) {
        return getExperience(context) >= 500 ? 1500 : 500;
    }

    public static void showUnlockedToast(Context context, List<Integer> unlockedAchievements) {
        if (unlockedAchievements.isEmpty()) {
            return;
        }
        StringBuilder message = new StringBuilder();
        for (int achievement : unlockedAchievements) {
            if (message.length() > 0) {
                message.append('\n');
            }
            message.append(LanguageManager.getString(context,
                    R.string.achievement_unlocked,
                    context.getString(achievement)));
        }
        Toast.makeText(context, message, Toast.LENGTH_LONG).show();
    }

    public static String getAchievementSummary(Context context) {
        SharedPreferences preferences = preferences(context);
        int[] titles = {
                R.string.achievement_first_build,
                R.string.achievement_five_builds,
                R.string.achievement_game_score,
                R.string.achievement_video_watched
        };
        String[] keys = {
                KEY_FIRST_BUILD,
                KEY_FIVE_BUILDS,
                KEY_SCORE_1000,
                KEY_VIDEO_WATCHED
        };

        StringBuilder summary = new StringBuilder();
        for (int index = 0; index < titles.length; index++) {
            if (summary.length() > 0) {
                summary.append('\n');
            }
            int status = preferences.getBoolean(keys[index], false)
                    ? R.string.achievement_status_done
                    : R.string.achievement_status_locked;
            summary.append(LanguageManager.getString(context,
                    R.string.achievement_list_row,
                    context.getString(titles[index]),
                    context.getString(status)));
        }
        return summary.toString();
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    private static void addExperience(SharedPreferences preferences, long amount) {
        long experience = preferences.getLong(KEY_EXPERIENCE, 0);
        preferences.edit()
                .putLong(KEY_EXPERIENCE, experience + amount)
                .apply();
    }

    private static boolean unlock(SharedPreferences preferences, String key, boolean condition,
                                  int titleResource, List<Integer> unlocked) {
        if (!condition || preferences.getBoolean(key, false)) {
            return false;
        }
        preferences.edit().putBoolean(key, true).apply();
        unlocked.add(titleResource);
        return true;
    }
}
