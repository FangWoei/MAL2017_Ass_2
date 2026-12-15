package com.foo.mal2017_ass_2.utils;

import android.app.Activity;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.foo.mal2017_ass_2.LoginActivity;
import com.foo.mal2017_ass_2.R;
import com.foo.mal2017_ass_2.repository.UserApiRepository;

public final class ProfileDialogHelper {

    private ProfileDialogHelper() {}

    public static void showProfileDialog(Activity activity, SessionManager session) {
        UserApiRepository apiRepo = new UserApiRepository(activity);

        // Trigger background API READ (read_user/{student_id}/{username})
        apiRepo.fetchUserProfile(session.getUserEmail(), (success, message) -> {});

        View view = LayoutInflater.from(activity).inflate(R.layout.dialog_profile, null, false);
        TextView tvRole = view.findViewById(R.id.tvProfileRole);
        TextView tvEmail = view.findViewById(R.id.tvProfileEmail);
        EditText etName = view.findViewById(R.id.etProfileName);
        EditText etContact = view.findViewById(R.id.etProfileContact);

        if (tvRole != null) tvRole.setText(session.getUserRole());
        if (tvEmail != null) tvEmail.setText(session.getUserEmail());
        if (etName != null) etName.setText(session.getUserName());
        if (etContact != null) etContact.setText(session.getUserContact());

        AlertDialog dialog = RoomlyDialogs.showSheet(activity, view);

        View btnClose = view.findViewById(R.id.btnProfileClose);
        if (btnClose != null) {
            btnClose.setOnClickListener(v -> dialog.dismiss());
        }

        // API UPDATE (PUT update_user/{student_id}/{username})
        View btnUpdate = view.findViewById(R.id.btnProfileUpdate);
        if (btnUpdate != null) {
            btnUpdate.setOnClickListener(v -> {
                String newName = etName != null ? etName.getText().toString().trim() : session.getUserName();
                String newContact = etContact != null ? etContact.getText().toString().trim() : session.getUserContact();
                if (newName.isEmpty()) {
                    Toast.makeText(activity, "Name cannot be empty", Toast.LENGTH_SHORT).show();
                    return;
                }
                apiRepo.updateUserProfile(
                        session.getUserEmail(),
                        session.getUserPassword(),
                        newName,
                        session.getUserEmail(),
                        newContact,
                        session.getUserRole(),
                        (success, message) -> {
                            session.createLoginSession(
                                    session.getUserEmail(),
                                    session.getUserEmail(),
                                    newName,
                                    newContact,
                                    session.getUserRole()
                            );
                            Toast.makeText(activity, message, Toast.LENGTH_SHORT).show();
                        });
                dialog.dismiss();
            });
        }

        // API DELETE (DELETE delete_user/{student_id}/{username})
        View btnDelete = view.findViewById(R.id.btnProfileDelete);
        if (btnDelete != null) {
            btnDelete.setOnClickListener(v -> {
                dialog.dismiss();
                confirmDeleteAccount(activity, session, apiRepo);
            });
        }
    }

    private static void confirmDeleteAccount(Activity activity, SessionManager session, UserApiRepository apiRepo) {
        RoomlyDialogs.confirm(activity, "Delete account?",
                "This will delete your user record via the COMP2000 API and sign you out.",
                () -> apiRepo.deleteUserAccount(session.getUserEmail(), (success, message) -> {
                    Toast.makeText(activity, message, Toast.LENGTH_SHORT).show();
                    session.logout();
                    activity.startActivity(new Intent(activity, LoginActivity.class));
                    activity.finish();
                }));
    }
}