package com.example.careerpath;

import android.content.Context;
import android.content.DialogInterface;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

public class DialogUtils {

    /**
     * Show a reusable custom popup dialog.
     *
     * @param context         The activity context.
     * @param message         Message body of the popup.
     * @param positiveText    Text for the positive button.
     * @param positiveAction  Action for the positive button click.
     * @param negativeText    Text for the negative button (null to hide).
     * @param negativeAction  Action for the negative button click.
     */
    public static void showCustomDialog(Context context,
                                        String message,
                                        String positiveText,
                                        DialogInterface.OnClickListener positiveAction,
                                        String negativeText,
                                        DialogInterface.OnClickListener negativeAction) {

        AlertDialog.Builder builder = new AlertDialog.Builder(context, R.style.CustomAlertDialog);
        LayoutInflater inflater = LayoutInflater.from(context);
        View dialogView = inflater.inflate(R.layout.dialog_custom, null);
        builder.setView(dialogView);


        TextView dialogMessage = dialogView.findViewById(R.id.tvDialogMsg);
        Button btnPositive = dialogView.findViewById(R.id.positiveBtn);
        Button btnNegative = dialogView.findViewById(R.id.negativeBtn);

        dialogMessage.setText(message);

        AlertDialog dialog = builder.create();

        btnPositive.setText(positiveText);
        btnPositive.setOnClickListener(v -> {
            if (positiveAction != null)
                positiveAction.onClick(dialog, DialogInterface.BUTTON_POSITIVE);
            dialog.dismiss();
        });

        if (negativeText != null) {
            btnNegative.setText(negativeText);
            btnNegative.setOnClickListener(v -> {
                if (negativeAction != null)
                    negativeAction.onClick(dialog, DialogInterface.BUTTON_NEGATIVE);
                dialog.dismiss();
            });
        } else {
            btnNegative.setVisibility(View.GONE);
        }

        // make corners rounded, remove default gray box
        if (dialog.getWindow() != null)
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        dialog.show();
    }
}

