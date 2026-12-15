package com.foo.mal2017_ass_2.utils;

import android.app.Activity;
import android.content.Intent;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.foo.mal2017_ass_2.LoginActivity;
import com.foo.mal2017_ass_2.repository.UserApiRepository;

public final class ProfileDialogHelper {

    private ProfileDialogHelper() {}

    public static void showProfileDialog(Activity activity, SessionManager session) {
        UserApiRepository apiRepo = new UserApiRepository(activity);

        // Trigger background API READ (read_user/{student_id}/{username})
        apiRepo.fetchUserProfile(session.getUserEmail(), (success, message) -> {});

        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 24, 48, 12);

        TextView tvRoleInfo = new TextView(activity);
        tvRoleInfo.setText("Role: " + session.getUserRole() + "  •  Email: " + session.getUserEmail());
        tvRoleInfo.setPadding(0, 0, 0, 20);
        layout.addView(tvRoleInfo);

        EditText etName = new EditText(activity);
        etName.setHint("Full Name");
        etName.setText(session.getUserName());
        layout.addView(etName);

        EditText etContact = new EditText(activity);
        etContact.setHint("Contact Number");
        etContact.setText(session.getUserContact());
        layout.addView(etContact);

        new AlertDialog.Builder(activity)
                .setTitle("My Account Profile")
                .setView(layout)
                .setNeutralButton("Close", null)
                // API UPDATE (PUT update_user/{student_id}/{username})
                .setPositiveButton("Update Profile", (d, w) -> {
                    String newName = etName.getText().toString().trim();
                    String newContact = etContact.getText().toString().trim();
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
                })
                // API DELETE (DELETE delete_user/{student_id}/{username})
                .setNegativeButton("Delete Account", (d, w) -> confirmDeleteAccount(activity, session, apiRepo))
                .show();
    }

    private static void confirmDeleteAccount(Activity activity, SessionManager session, UserApiRepository apiRepo) {
        new AlertDialog.Builder(activity)
                .setTitle("Delete Account?")
                .setMessage("This will delete your user record via the COMP2000 API and sign you out.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Yes, Delete", (d, w) ->
                        apiRepo.deleteUserAccount(session.getUserEmail(), (success, message) -> {
                            Toast.makeText(activity, message, Toast.LENGTH_SHORT).show();
                            session.logout();
                            activity.startActivity(new Intent(activity, LoginActivity.class));
                            activity.finish();
                        }))
                .show();
    }
}