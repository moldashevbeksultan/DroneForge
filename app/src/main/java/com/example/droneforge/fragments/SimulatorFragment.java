package com.example.droneforge.fragments;

import android.annotation.SuppressLint;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.net.Uri;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.LinearInterpolator;
import android.widget.MediaController;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.example.droneforge.R;
import com.example.droneforge.activities.GameActivity;
import com.example.droneforge.activities.Model3DActivity;
import com.example.droneforge.databinding.FragmentSimulatorContentBinding;
import com.example.droneforge.db.BuildDao;
import com.example.droneforge.db.PartDao;
import com.example.droneforge.model.Build;
import com.example.droneforge.model.Part;
import com.example.droneforge.utils.AnimationHelper;
import com.example.droneforge.utils.LanguageManager;
import com.example.droneforge.utils.PilotProgress;

import java.util.List;

public class SimulatorFragment extends BasePlaceholderFragment {

    private static final String PREFERENCES_NAME = "DroneForgePrefs";
    private static final String MOTOR_POWER_KEY = "motorPowerPercent";
    private static final int DEFAULT_MOTOR_POWER = 70;

    private FragmentSimulatorContentBinding simulatorBinding;
    private MediaPlayer motorPlayer;
    private int motorPowerPercent = DEFAULT_MOTOR_POWER;
    private int tutorialVideoResourceId;

    @Override
    protected String getScreenName() {
        return getString(R.string.simulator_screen_title);
    }

    @Override
    @SuppressLint("DiscouragedApi")
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding.customContent.setVisibility(View.VISIBLE);
        simulatorBinding = FragmentSimulatorContentBinding.inflate(
                getLayoutInflater(), binding.customContent, true);

        tutorialVideoResourceId = getResources().getIdentifier(
                "drone_build_tutorial", "raw", requireContext().getPackageName());
        simulatorBinding.videoTutorial.setVisibility(View.GONE);
        simulatorBinding.textVideoStatus.setVisibility(View.VISIBLE);
        simulatorBinding.textVideoStatus.setText(R.string.video_resource_missing);

        AnimationHelper.addButtonPressScale(simulatorBinding.buttonStartMotors);
        AnimationHelper.addButtonPressScale(simulatorBinding.buttonStopMotors);
        AnimationHelper.addButtonPressScale(simulatorBinding.buttonVideoLesson);
        AnimationHelper.addButtonPressScale(simulatorBinding.buttonWatch3d);

        simulatorBinding.buttonStartMotors.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startMotors();
            }
        });
        simulatorBinding.buttonStopMotors.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                stopMotors(true);
            }
        });
        simulatorBinding.buttonVideoLesson.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                playTutorialVideo();
            }
        });
        simulatorBinding.buttonPlayGame.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showGameBuildSelection();
            }
        });
        simulatorBinding.buttonWatch3d.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(requireContext(), Model3DActivity.class));
            }
        });
        simulatorBinding.videoTutorial.setOnErrorListener(
                new MediaPlayer.OnErrorListener() {
                    @Override
                    public boolean onError(MediaPlayer player, int what, int extra) {
                        Log.e("DroneSimulator", "Ошибка VideoView: " + what + ", " + extra);
                        if (simulatorBinding == null || !isAdded()) {
                            return true;
                        }
                        simulatorBinding.textVideoStatus.setText(R.string.video_playback_error);
                        simulatorBinding.textVideoStatus.setVisibility(View.VISIBLE);
                        Toast.makeText(requireContext(), R.string.video_playback_error,
                                Toast.LENGTH_LONG).show();
                        return true;
                    }
                });
    }

    private void showGameBuildSelection() {
        List<Build> builds = new BuildDao(requireContext()).getAll();
        if (builds.isEmpty()) {
            launchGame(null);
            return;
        }

        String[] buildNames = new String[builds.size() + 1];
        buildNames[0] = getString(R.string.game_without_build);
        for (int index = 0; index < builds.size(); index++) {
            buildNames[index + 1] = builds.get(index).getName();
        }

        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.game_choose_build)
                .setItems(buildNames, (dialog, which) -> {
                    if (which == 0) {
                        launchGame(null);
                    } else {
                        launchGame(builds.get(which - 1));
                    }
                })
                .show();
    }

    private void launchGame(Build selectedBuild) {
        int motorPowerPercent = requireContext().getSharedPreferences(
                PREFERENCES_NAME, android.content.Context.MODE_PRIVATE)
                .getInt(MOTOR_POWER_KEY, DEFAULT_MOTOR_POWER);
        float thrustFactor = 1f;
        long buildId = 0;

        if (selectedBuild != null) {
            buildId = selectedBuild.getId();
            Part motor = new PartDao(requireContext()).getById(selectedBuild.getMotorId());
            if (motor != null && selectedBuild.getTotalWeight() > 0) {
                double thrustToWeight = motor.getThrustG() * 4.0
                        / selectedBuild.getTotalWeight();
                thrustFactor = (float) Math.max(0.5, Math.min(1.5, thrustToWeight / 5.0));
            }
        }

        Intent intent = new Intent(requireContext(), GameActivity.class);
        intent.putExtra(GameActivity.EXTRA_BUILD_ID, buildId);
        intent.putExtra(GameActivity.EXTRA_MOTOR_POWER_PERCENT, motorPowerPercent);
        intent.putExtra(GameActivity.EXTRA_THRUST_FACTOR, thrustFactor);
        startActivity(intent);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (simulatorBinding != null) {
            motorPowerPercent = requireContext().getSharedPreferences(
                    PREFERENCES_NAME, android.content.Context.MODE_PRIVATE)
                    .getInt(MOTOR_POWER_KEY, DEFAULT_MOTOR_POWER);
            simulatorBinding.textSimulatorMotorPower.setText(
                    LanguageManager.getString(requireContext(),
                            R.string.motor_power_percentage, motorPowerPercent));
        }
    }

    @SuppressLint("DiscouragedApi")
    private void startMotors() {
        motorPowerPercent = requireContext().getSharedPreferences(
                PREFERENCES_NAME, android.content.Context.MODE_PRIVATE)
                .getInt(MOTOR_POWER_KEY, DEFAULT_MOTOR_POWER);
        simulatorBinding.textSimulatorMotorPower.setText(
                LanguageManager.getString(requireContext(),
                        R.string.motor_power_percentage, motorPowerPercent));

        if (motorPowerPercent <= 0) {
            Toast.makeText(requireContext(), R.string.motor_power_zero, Toast.LENGTH_SHORT).show();
            return;
        }

        releaseMotorPlayer();
        startPropellerAnimations();

        int motorSoundResource = getResources().getIdentifier(
                "motor_start", "raw", requireContext().getPackageName());
        boolean usingSystemSound = motorSoundResource == 0;
        if (usingSystemSound) {
            Uri systemSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
            if (systemSound != null) {
                motorPlayer = MediaPlayer.create(requireContext(), systemSound);
            }
        } else {
            motorPlayer = MediaPlayer.create(requireContext(), motorSoundResource);
        }

        if (motorPlayer == null) {
            Log.e("DroneSimulator", "Не удалось создать MediaPlayer для звука мотора.");
            simulatorBinding.textMotorSoundStatus.setText(R.string.motor_sound_unavailable);
            Toast.makeText(requireContext(), R.string.motor_sound_unavailable,
                    Toast.LENGTH_LONG).show();
            return;
        }

        motorPlayer.setAudioAttributes(new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build());
        float volume = motorPowerPercent / 100.0f;
        motorPlayer.setVolume(volume, volume);
        motorPlayer.setLooping(true);
        motorPlayer.setOnErrorListener(new MediaPlayer.OnErrorListener() {
            @Override
            public boolean onError(MediaPlayer player, int what, int extra) {
                Log.e("DroneSimulator", "Ошибка звука мотора: " + what + ", " + extra);
                releaseMotorPlayer();
                return true;
            }
        });
        motorPlayer.start();

        if (usingSystemSound) {
            simulatorBinding.textMotorSoundStatus.setText(R.string.motor_sound_fallback);
            Toast.makeText(requireContext(), R.string.motor_sound_fallback,
                    Toast.LENGTH_LONG).show();
        } else {
            simulatorBinding.textMotorSoundStatus.setText(
                    LanguageManager.getString(requireContext(),
                            R.string.motor_sound_started, motorPowerPercent));
            Toast.makeText(requireContext(), R.string.start_motors, Toast.LENGTH_SHORT).show();
        }
    }

    private void startPropellerAnimations() {
        long animationDuration = Math.max(100, 1200 - motorPowerPercent * 10L);
        ImageViewAnimator.start(simulatorBinding.propellerTopLeft, animationDuration);
        ImageViewAnimator.start(simulatorBinding.propellerTopRight, animationDuration);
        ImageViewAnimator.start(simulatorBinding.propellerBottomLeft, animationDuration);
        ImageViewAnimator.start(simulatorBinding.propellerBottomRight, animationDuration);
    }

    private void stopMotors(boolean showToast) {
        releaseMotorPlayer();
        if (simulatorBinding != null) {
            simulatorBinding.propellerTopLeft.clearAnimation();
            simulatorBinding.propellerTopRight.clearAnimation();
            simulatorBinding.propellerBottomLeft.clearAnimation();
            simulatorBinding.propellerBottomRight.clearAnimation();
            simulatorBinding.textMotorSoundStatus.setText(R.string.motors_stopped);
        }
        if (showToast && isAdded()) {
            Toast.makeText(requireContext(), R.string.motors_stopped, Toast.LENGTH_SHORT).show();
        }
    }

    private void releaseMotorPlayer() {
        if (motorPlayer == null) {
            return;
        }
        MediaPlayer player = motorPlayer;
        motorPlayer = null;
        try {
            if (player.isPlaying()) {
                player.stop();
            }
        } catch (IllegalStateException exception) {
            Log.w("DroneSimulator", "MediaPlayer уже остановлен.", exception);
        } finally {
            player.release();
        }
    }

    private void playTutorialVideo() {
        if (tutorialVideoResourceId == 0) {
            simulatorBinding.textVideoStatus.setText(R.string.video_resource_missing);
            simulatorBinding.textVideoStatus.setVisibility(View.VISIBLE);
            Toast.makeText(requireContext(), R.string.video_resource_missing,
                    Toast.LENGTH_LONG).show();
            return;
        }

        simulatorBinding.textVideoStatus.setVisibility(View.GONE);
        simulatorBinding.videoTutorial.setVisibility(View.VISIBLE);
        MediaController mediaController = new MediaController(requireContext());
        mediaController.setAnchorView(simulatorBinding.videoTutorial);
        simulatorBinding.videoTutorial.setMediaController(mediaController);
        simulatorBinding.videoTutorial.setOnPreparedListener(
                new MediaPlayer.OnPreparedListener() {
                    @Override
                    public void onPrepared(MediaPlayer player) {
                        if (simulatorBinding != null && isAdded()) {
                            simulatorBinding.videoTutorial.start();
                        }
                    }
                });
        simulatorBinding.videoTutorial.setOnCompletionListener(
                new MediaPlayer.OnCompletionListener() {
                    @Override
                    public void onCompletion(MediaPlayer player) {
                        if (isAdded()) {
                            PilotProgress.showUnlockedToast(
                                    requireContext(),
                                    PilotProgress.recordVideoWatched(requireContext()));
                        }
                    }
                });

        Uri videoUri = Uri.parse("android.resource://"
                + requireContext().getPackageName() + "/" + tutorialVideoResourceId);
        simulatorBinding.videoTutorial.setVideoURI(videoUri);
    }

    @Override
    public void onPause() {
        stopMotors(false);
        if (simulatorBinding != null) {
            simulatorBinding.videoTutorial.stopPlayback();
        }
        super.onPause();
    }

    @Override
    public void onDestroyView() {
        stopMotors(false);
        simulatorBinding = null;
        super.onDestroyView();
    }

    private static class ImageViewAnimator {
        private static void start(android.widget.ImageView imageView, long duration) {
            Animation animation = AnimationUtils.loadAnimation(
                    imageView.getContext(), R.anim.anim_rotate);
            animation.setDuration(duration);
            animation.setInterpolator(new LinearInterpolator());
            imageView.startAnimation(animation);
        }
    }
}
