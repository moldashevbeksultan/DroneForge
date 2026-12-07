package com.example.droneforge.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.droneforge.R;
import com.example.droneforge.databinding.ActivityLoginBinding;

import java.util.ArrayList;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "DroneForgeLifecycle";
    private static final String PREFS_NAME = "DroneForgePrefs";
    private static final String PILOT_NAME_KEY = "pilotName";

    private ActivityLoginBinding binding;
    private final ArrayList<String> lifecycleEvents = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        recordLifecycleEvent("onCreate");
        SharedPreferences preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String savedName = preferences.getString(PILOT_NAME_KEY, "");
        binding.editPilotName.setText(savedName);

        binding.buttonLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String pilotName = binding.editPilotName.getText() == null
                        ? ""
                        : binding.editPilotName.getText().toString().trim();
                if (pilotName.isEmpty()) {
                    Toast.makeText(LoginActivity.this, R.string.enter_pilot_name, Toast.LENGTH_SHORT).show();
                    return;
                }

                SharedPreferences.Editor editor = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
                editor.putString(PILOT_NAME_KEY, pilotName);
                editor.apply();

                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                intent.putExtra("pilotName", pilotName);
                startActivity(intent);
                finish();
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        recordLifecycleEvent("onStart");
    }

    @Override
    protected void onResume() {
        super.onResume();
        recordLifecycleEvent("onResume");
    }

    @Override
    protected void onPause() {
        recordLifecycleEvent("onPause");
        super.onPause();
    }

    @Override
    protected void onStop() {
        recordLifecycleEvent("onStop");
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        recordLifecycleEvent("onDestroy");
        binding = null;
        super.onDestroy();
    }

    private void recordLifecycleEvent(String eventName) {
        lifecycleEvents.add(getLifecycleEventLabel(eventName));
        Log.d(TAG, "LoginActivity." + eventName);
        if (binding != null) {
            StringBuilder text = new StringBuilder();
            for (String event : lifecycleEvents) {
                text.append(event).append('\n');
            }
            binding.textLifecycleEvents.setText(text.toString());
        }
    }

    private String getLifecycleEventLabel(String eventName) {
        switch (eventName) {
            case "onCreate":
                return getString(R.string.lifecycle_event_create);
            case "onStart":
                return getString(R.string.lifecycle_event_start);
            case "onResume":
                return getString(R.string.lifecycle_event_resume);
            case "onPause":
                return getString(R.string.lifecycle_event_pause);
            case "onStop":
                return getString(R.string.lifecycle_event_stop);
            case "onDestroy":
                return getString(R.string.lifecycle_event_destroy);
            default:
                return eventName;
        }
    }
}
