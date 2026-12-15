package com.foo.mal2017_ass_2.utils;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import com.foo.mal2017_ass_2.R;

/**
 * Figma-style modals (rounded white sheet over a dimmed screen).
 * The sheet itself is drawn by the layout (@drawable/bg_dialog); the window behind it is transparent.
 */
public final class RoomlyDialogs {

    private RoomlyDialogs() {}

    /** Shows any inflated layout as a Figma modal and returns the dialog so the caller can dismiss it. */
    public static AlertDialog showSheet(Context context, View content) {
        AlertDialog dialog = new AlertDialog.Builder(context).setView(content).create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        dialog.show();
        if (dialog.getWindow() != null) {
            int width = (int) (context.getResources().getDisplayMetrics().widthPixels * 0.9f);
            dialog.getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        return dialog;
    }

    /** "Cancel this booking?"  [ No ] [ Yes ] */
    public static void confirm(Context context, String title, String message, Runnable onYes) {
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_confirm, null, false);
        ((TextView) view.findViewById(R.id.tvConfirmTitle)).setText(title);
        ((TextView) view.findViewById(R.id.tvConfirmMessage)).setText(message);

        AlertDialog dialog = showSheet(context, view);
        view.findViewById(R.id.btnConfirmNo).setOnClickListener(v -> dialog.dismiss());
        view.findViewById(R.id.btnConfirmYes).setOnClickListener(v -> {
            dialog.dismiss();
            onYes.run();
        });
    }
}
