package com.example.droneforge.dialogs;

import android.app.Dialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import com.example.droneforge.R;
import com.example.droneforge.model.Build;

public class AssemblyProgressDialog extends DialogFragment {

    public static final String REQUEST_KEY = "assembly_progress_complete";
    public static final String RESULT_BUILD = "completed_build";
    private static final String ARG_BUILD = "argument_build";
    private static final long ASSEMBLY_DURATION_MS = 3000;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean completed;

    private final Runnable completionTask = new Runnable() {
        @Override
        public void run() {
            if (completed) {
                return;
            }
            if (getParentFragmentManager().isStateSaved()) {
                handler.postDelayed(this, 500);
                return;
            }
            completed = true;
            Log.d("DroneBuilder", "Assembly progress completed.");
            Build build = getBuildArgument();
            Bundle result = new Bundle();
            result.putSerializable(RESULT_BUILD, build);
            getParentFragmentManager().setFragmentResult(REQUEST_KEY, result);
            dismiss();
        }
    };

    public static AssemblyProgressDialog newInstance(Build build) {
        AssemblyProgressDialog dialog = new AssemblyProgressDialog();
        Bundle arguments = new Bundle();
        arguments.putSerializable(ARG_BUILD, build);
        dialog.setArguments(arguments);
        return dialog;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_assembly_progress, null);
        return new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .setCancelable(false)
                .create();
    }

    @Override
    public void onStart() {
        super.onStart();
        Log.d("DroneBuilder", "Assembly progress started.");
        handler.removeCallbacks(completionTask);
        handler.postDelayed(completionTask, ASSEMBLY_DURATION_MS);
    }

    @Override
    public void onStop() {
        handler.removeCallbacks(completionTask);
        super.onStop();
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    @SuppressWarnings("deprecation")
    private Build getBuildArgument() {
        Bundle arguments = getArguments();
        if (arguments == null) {
            throw new IllegalStateException("Данные сборки для диалога прогресса не переданы.");
        }
        return (Build) arguments.getSerializable(ARG_BUILD);
    }
}
