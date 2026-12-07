package com.example.droneforge.dialogs;

import android.app.Dialog;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import com.example.droneforge.R;
import com.example.droneforge.utils.LanguageManager;

public class ConfirmDeleteDialog extends DialogFragment {

    public static final String REQUEST_KEY = "confirm_build_delete";
    public static final String RESULT_BUILD_ID = "build_id";
    private static final String ARG_BUILD_ID = "argument_build_id";
    private static final String ARG_BUILD_NAME = "argument_build_name";

    public static ConfirmDeleteDialog newInstance(long buildId, String buildName) {
        ConfirmDeleteDialog dialog = new ConfirmDeleteDialog();
        Bundle arguments = new Bundle();
        arguments.putLong(ARG_BUILD_ID, buildId);
        arguments.putString(ARG_BUILD_NAME, buildName);
        dialog.setArguments(arguments);
        return dialog;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Bundle arguments = getArguments();
        final long buildId = arguments == null ? -1 : arguments.getLong(ARG_BUILD_ID, -1);
        String buildName = arguments == null ? "" : arguments.getString(ARG_BUILD_NAME, "");
        String message = LanguageManager.getString(
                requireContext(), R.string.delete_build_message, buildName);

        return new AlertDialog.Builder(requireContext())
                .setTitle(R.string.delete_build_title)
                .setMessage(message)
                .setNegativeButton(R.string.cancel_button, null)
                .setPositiveButton(R.string.build_delete, new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface dialog, int which) {
                        Bundle result = new Bundle();
                        result.putLong(RESULT_BUILD_ID, buildId);
                        getParentFragmentManager().setFragmentResult(REQUEST_KEY, result);
                    }
                })
                .create();
    }
}
