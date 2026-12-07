package com.example.droneforge.dialogs;

import android.app.Dialog;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import com.example.droneforge.R;
import com.google.android.material.textfield.TextInputEditText;

public class BuildNameDialog extends DialogFragment {

    public static final String REQUEST_KEY = "build_name_result";
    public static final String RESULT_NAME = "build_name";
    private static final String ARG_INITIAL_NAME = "initial_name";

    public static BuildNameDialog newInstance(String initialName) {
        BuildNameDialog dialog = new BuildNameDialog();
        Bundle arguments = new Bundle();
        arguments.putString(ARG_INITIAL_NAME, initialName);
        dialog.setArguments(arguments);
        return dialog;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_build_name, null);
        final TextInputEditText editBuildName = dialogView.findViewById(R.id.editBuildName);

        String initialName = getArguments() == null
                ? ""
                : getArguments().getString(ARG_INITIAL_NAME, "");
        editBuildName.setText(initialName);
        if (initialName != null && !initialName.isEmpty()) {
            editBuildName.setSelection(initialName.length());
        }

        final AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle(R.string.build_name_title)
                .setView(dialogView)
                .setNegativeButton(R.string.cancel_button, null)
                .setPositiveButton(R.string.confirm_button, null)
                .create();

        dialog.setOnShowListener(new android.content.DialogInterface.OnShowListener() {
            @Override
            public void onShow(android.content.DialogInterface dialogInterface) {
                Button positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
                positiveButton.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        String name = editBuildName.getText() == null
                                ? ""
                                : editBuildName.getText().toString().trim();
                        if (name.isEmpty()) {
                            editBuildName.setError(getString(R.string.build_name_empty));
                            return;
                        }

                        Log.d("DroneBuildDialog", "Build name confirmed.");
                        Bundle result = new Bundle();
                        result.putString(RESULT_NAME, name);
                        getParentFragmentManager().setFragmentResult(REQUEST_KEY, result);
                        dialog.dismiss();
                    }
                });
            }
        });
        return dialog;
    }
}
