package com.example.project;

import android.app.Dialog;
import android.content.DialogInterface;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

public class DeleteConfirmDialogFragment extends DialogFragment {

    public interface OnDeleteConfirmedListener {
        /** Called when the user taps "Delete" in the confirmation dialog. */
        void onDeleteConfirmed(long taskId);
    }

    private static final String ARG_TASK_ID = "task_id";

    public static DeleteConfirmDialogFragment newInstance(long taskId) {
        DeleteConfirmDialogFragment fragment = new DeleteConfirmDialogFragment();
        Bundle args = new Bundle();
        args.putLong(ARG_TASK_ID, taskId);
        fragment.setArguments(args);
        return fragment;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        long taskId = 0;
        if (getArguments() != null) {
            taskId = getArguments().getLong(ARG_TASK_ID);
        }
        final long finalTaskId = taskId;

        AlertDialog.Builder builder = new com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext());

        builder.setTitle("Delete Task")
               .setMessage("Are you sure you want to delete this task?\nThis action cannot be undone.")
               .setIcon(android.R.drawable.ic_dialog_alert)
               .setPositiveButton("Delete", new DialogInterface.OnClickListener() {
                   @Override
                   public void onClick(DialogInterface dialog, int which) {
                       if (getActivity() instanceof OnDeleteConfirmedListener) {
                           ((OnDeleteConfirmedListener) getActivity()).onDeleteConfirmed(finalTaskId);
                       }
                   }
               })
               .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                   @Override
                   public void onClick(DialogInterface dialog, int which) {
                       dismiss();
                   }
               });

        return builder.create();
    }
}
