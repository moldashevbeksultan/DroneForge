package com.example.droneforge.activities;

import android.content.SharedPreferences;
import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.droneforge.R;
import com.example.droneforge.db.FlightLogDao;
import com.example.droneforge.graphics.GameView;
import com.example.droneforge.model.FlightLog;
import com.example.droneforge.utils.LanguageManager;
import com.example.droneforge.utils.PilotProgress;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class GameActivity extends AppCompatActivity implements GameView.GameListener {

    public static final String EXTRA_BUILD_ID = "game_build_id";
    public static final String EXTRA_MOTOR_POWER_PERCENT = "game_motor_power_percent";
    public static final String EXTRA_THRUST_FACTOR = "game_thrust_factor";

    private static final String PREFERENCES_NAME = "DroneForgePrefs";
    private static final String PILOT_NAME_KEY = "pilotName";
    private static final String TAG = "DroneGame";

    private GameView gameView;
    private long buildId;
    private String defaultPilotName;
    private boolean gameOverDialogShown;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildId = getIntent().getLongExtra(EXTRA_BUILD_ID, 0);
        int motorPowerPercent = getIntent().getIntExtra(
                EXTRA_MOTOR_POWER_PERCENT, 70);
        float thrustFactor = getIntent().getFloatExtra(EXTRA_THRUST_FACTOR, 1f);
        SharedPreferences preferences = getSharedPreferences(PREFERENCES_NAME, MODE_PRIVATE);
        defaultPilotName = preferences.getString(PILOT_NAME_KEY, "");

        FrameLayout root = new FrameLayout(this);
        root.setForegroundGravity(Gravity.CENTER);
        gameView = new GameView(this, motorPowerPercent, thrustFactor, this);
        if (savedInstanceState != null) {
            gameView.restoreGameState(savedInstanceState);
        }
        root.addView(gameView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
        setContentView(root);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (gameView != null) {
            gameView.resumeGame();
        }
    }

    @Override
    protected void onPause() {
        if (gameView != null) {
            gameView.pauseGame();
        }
        super.onPause();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        if (gameView != null) {
            gameView.saveGameState(outState);
        }
        super.onSaveInstanceState(outState);
    }

    @Override
    public void onGameOver(int score) {
        if (isFinishing() || isDestroyed() || gameOverDialogShown) {
            return;
        }
        gameOverDialogShown = true;
        showGameOverDialog(score);
    }

    private void showGameOverDialog(final int score) {
        final EditText pilotNameInput = new EditText(this);
        pilotNameInput.setSingleLine(true);
        pilotNameInput.setHint(R.string.game_pilot_name_hint);
        pilotNameInput.setText(defaultPilotName);
        int horizontalPadding = (int) (24 * getResources().getDisplayMetrics().density);
        pilotNameInput.setPadding(horizontalPadding, 8, horizontalPadding, 8);

        final AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.game_result_title)
                .setMessage(LanguageManager.getString(
                        this, R.string.game_result_message, score))
                .setView(pilotNameInput)
                .setPositiveButton(R.string.game_save_result, null)
                .setNegativeButton(R.string.game_restart, (dialogInterface, which) -> {
                    gameOverDialogShown = false;
                    gameView.restartGame();
                })
                .create();
        dialog.setOnShowListener(dialogInterface ->
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
                    String pilotName = pilotNameInput.getText() == null
                            ? ""
                            : pilotNameInput.getText().toString().trim();
                    if (pilotName.isEmpty()) {
                        pilotNameInput.setError(getString(R.string.game_pilot_name_required));
                        return;
                    }

                    String playedAt = new SimpleDateFormat(
                            "yyyy-MM-dd HH:mm:ss", Locale.ROOT).format(new Date());
                    FlightLog flightLog = new FlightLog(
                            0, buildId, pilotName, score, playedAt);
                    try {
                        long insertedId = new FlightLogDao(this).insert(flightLog);
                        if (insertedId < 0) {
                            Toast.makeText(this, R.string.game_save_failed,
                                    Toast.LENGTH_LONG).show();
                            return;
                        }
                    } catch (SQLiteException exception) {
                        Log.e(TAG, "Не удалось сохранить результат полёта.", exception);
                        Toast.makeText(this, R.string.game_save_failed,
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    PilotProgress.showUnlockedToast(
                            GameActivity.this,
                            PilotProgress.recordGameScore(GameActivity.this, score));
                    Toast.makeText(this, R.string.game_result_saved, Toast.LENGTH_SHORT).show();
                    gameOverDialogShown = false;
                    dialog.dismiss();
                }));
        dialog.setOnCancelListener(dialogInterface -> gameOverDialogShown = false);
        dialog.show();
    }
}
