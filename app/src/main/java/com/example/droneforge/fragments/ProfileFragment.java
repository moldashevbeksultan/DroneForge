package com.example.droneforge.fragments;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;

import com.example.droneforge.R;
import com.example.droneforge.adapters.FlightLogAdapter;
import com.example.droneforge.adapters.PartAdapter;
import com.example.droneforge.activities.LoginActivity;
import com.example.droneforge.databinding.FragmentProfileContentBinding;
import com.example.droneforge.db.BuildDao;
import com.example.droneforge.db.FlightLogDao;
import com.example.droneforge.db.PartDao;
import com.example.droneforge.model.FlightLog;
import com.example.droneforge.services.MusicService;
import com.example.droneforge.utils.PilotProgress;
import com.example.droneforge.utils.LanguageManager;
import com.example.droneforge.utils.ThemeManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProfileFragment extends BasePlaceholderFragment {
    private FragmentProfileContentBinding profileBinding;
    private ActivityResultLauncher<String> notificationPermissionLauncher;
    private FlightLogAdapter flightLogAdapter;

    @Override
    protected String getScreenName() {
        return getString(R.string.profile_screen_title);
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        notificationPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                new androidx.activity.result.ActivityResultCallback<Boolean>() {
                    @Override
                    public void onActivityResult(Boolean isGranted) {
                        if (Boolean.TRUE.equals(isGranted)) {
                            startMusicService();
                        } else {
                            Toast.makeText(requireContext(), R.string.music_permission_required,
                                    Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.textContent.setVisibility(View.GONE);
        binding.customContent.setVisibility(View.VISIBLE);
        profileBinding = FragmentProfileContentBinding.inflate(
                getLayoutInflater(), binding.customContent, true);

        PartDao partDao = new PartDao(requireContext());
        List<PartDao.CategoryStats> stats = partDao.getStatsByCategory();
        StringBuilder text = new StringBuilder(getString(R.string.category_stats_title));
        List<String> categoryNames = new ArrayList<>();
        for (PartDao.CategoryStats categoryStats : stats) {
            String categoryName = PartAdapter.getCategoryLabel(
                    requireContext(), categoryStats.getCategory());
            text.append(LanguageManager.getString(requireContext(),
                            R.string.category_stats_line,
                            categoryName,
                            categoryStats.getPartCount(),
                            categoryStats.getAveragePrice()))
                    .append('\n');
            categoryNames.add(categoryName);
        }

        String result = text.toString();
        profileBinding.textCategoryStats.setText(result);
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_list_item_1, categoryNames);
        profileBinding.listCategories.setAdapter(categoryAdapter);
        expandListAfterLayout(profileBinding.listCategories);
        flightLogAdapter = new FlightLogAdapter(requireContext());
        profileBinding.listFlightLogs.setAdapter(flightLogAdapter);
        profileBinding.listFlightLogs.setEmptyView(profileBinding.textFlightLogsEmpty);
        configurePreferences();

        profileBinding.buttonStartMusic.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                requestNotificationPermissionOrStart();
            }
        });
        profileBinding.buttonStopMusic.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent serviceIntent = new Intent(requireContext(), MusicService.class);
                serviceIntent.setAction(MusicService.ACTION_STOP);
                requireContext().startService(serviceIntent);
                profileBinding.textMusicStatus.setText(R.string.music_stopped);
                Toast.makeText(requireContext(), R.string.music_stopped, Toast.LENGTH_SHORT).show();
            }
        });
        profileBinding.buttonLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(requireContext(), LoginActivity.class));
                requireActivity().finish();
            }
        });
        Log.d("DroneDB", "Статистика по категориям:\n" + result);
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshPilotProgress();
        refreshFlightLogs();
    }

    private void configurePreferences() {
        profileBinding.switchDarkTheme.setChecked(ThemeManager.isDarkMode(requireContext()));
        profileBinding.switchDarkTheme.setOnCheckedChangeListener((button, checked) ->
                ThemeManager.setDarkMode(requireContext(), checked));

        profileBinding.buttonLanguage.setOnClickListener(
                view -> LanguageManager.showLanguageDialog(requireContext()));
    }

    private void refreshPilotProgress() {
        if (profileBinding == null) {
            return;
        }
        String pilotName = requireContext().getSharedPreferences(
                ThemeManager.PREFERENCES_NAME, android.content.Context.MODE_PRIVATE)
                .getString("pilotName", getString(R.string.pilot_name_fallback));
        long experience = PilotProgress.getExperience(requireContext());
        String levelName = getString(PilotProgress.getLevelName(requireContext()));

        profileBinding.textPilotName.setText(
                LanguageManager.getString(
                        requireContext(), R.string.profile_pilot_name_format, pilotName));
        profileBinding.textPilotLevel.setText(
                LanguageManager.getString(
                        requireContext(), R.string.profile_level_format, levelName));
        profileBinding.progressPilotLevel.setProgress(
                PilotProgress.getProgressToNextLevel(requireContext()));
        if (PilotProgress.isMaxLevel(requireContext())) {
            profileBinding.textPilotExperience.setText(
                    LanguageManager.getString(
                            requireContext(), R.string.profile_experience_max, experience));
        } else {
            profileBinding.textPilotExperience.setText(LanguageManager.getString(
                    requireContext(),
                    R.string.profile_experience_progress,
                    experience,
                    PilotProgress.getNextLevelExperience(requireContext())));
        }
        profileBinding.textAchievements.setText(
                PilotProgress.getAchievementSummary(requireContext()));
    }

    private void refreshFlightLogs() {
        if (profileBinding == null || flightLogAdapter == null) {
            return;
        }

        Map<Long, String> buildNames = new HashMap<>();
        for (com.example.droneforge.model.Build build
                : new BuildDao(requireContext()).getAll()) {
            buildNames.put(build.getId(), build.getName());
        }
        List<FlightLog> topScores = new FlightLogDao(requireContext()).getTopScores();
        flightLogAdapter.setData(topScores, buildNames);
        expandListAfterLayout(profileBinding.listFlightLogs);
    }

    private void expandListAfterLayout(ListView listView) {
        listView.post(() -> {
            ListAdapter adapter = listView.getAdapter();
            if (adapter == null) {
                return;
            }

            int width = listView.getWidth()
                    - listView.getPaddingLeft()
                    - listView.getPaddingRight();
            int widthMeasureSpec = View.MeasureSpec.makeMeasureSpec(
                    Math.max(width, 0), View.MeasureSpec.EXACTLY);
            int totalHeight = listView.getPaddingTop() + listView.getPaddingBottom();
            for (int position = 0; position < adapter.getCount(); position++) {
                View row = adapter.getView(position, null, listView);
                row.measure(widthMeasureSpec,
                        View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
                totalHeight += row.getMeasuredHeight();
            }
            if (adapter.getCount() > 1) {
                totalHeight += listView.getDividerHeight() * (adapter.getCount() - 1);
            }

            ViewGroup.LayoutParams layoutParams = listView.getLayoutParams();
            layoutParams.height = totalHeight;
            listView.setLayoutParams(layoutParams);
        });
    }

    private void requestNotificationPermissionOrStart() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(
                requireContext(), Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            return;
        }
        startMusicService();
    }

    private void startMusicService() {
        Intent serviceIntent = new Intent(requireContext(), MusicService.class);
        serviceIntent.setAction(MusicService.ACTION_START);
        ContextCompat.startForegroundService(requireContext(), serviceIntent);
        if (profileBinding != null) {
            profileBinding.textMusicStatus.setText(R.string.music_started);
        }
        Toast.makeText(requireContext(), R.string.music_started, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroyView() {
        profileBinding = null;
        flightLogAdapter = null;
        super.onDestroyView();
    }
}
