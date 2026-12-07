package com.example.droneforge.receivers;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.StringRes;

import com.example.droneforge.R;

public class BatteryReceiver extends BroadcastReceiver {

    public interface StatusListener {
        void onDeviceStatusChanged(@StringRes int messageResource);
    }

    private final StatusListener statusListener;

    public BatteryReceiver() {
        statusListener = null;
    }

    public BatteryReceiver(StatusListener statusListener) {
        this.statusListener = statusListener;
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || intent.getAction() == null) {
            Log.w("DroneBattery", "Получен broadcast без action.");
            return;
        }

        @StringRes int messageResource;
        if (Intent.ACTION_BATTERY_LOW.equals(intent.getAction())) {
            messageResource = R.string.battery_low_status;
        } else if (Intent.ACTION_AIRPLANE_MODE_CHANGED.equals(intent.getAction())) {
            boolean airplaneModeEnabled = intent.getBooleanExtra("state", false);
            messageResource =
                    airplaneModeEnabled
                            ? R.string.airplane_mode_on_status
                            : R.string.airplane_mode_off_status;
        } else {
            return;
        }

        String statusMessage = context.getString(messageResource);
        Log.i("DroneBattery", statusMessage);
        Toast.makeText(context.getApplicationContext(), statusMessage, Toast.LENGTH_LONG).show();
        if (statusListener != null) {
            statusListener.onDeviceStatusChanged(messageResource);
        }
    }
}
