package com.foo.mal2017_ass_2;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.foo.mal2017_ass_2.repository.UserApiRepository;
import com.foo.mal2017_ass_2.utils.SessionManager;

public class LoginActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private UserApiRepository userApiRepo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (sessionManager.isLoggedIn()) {
            routeByRole(sessionManager.getUserRole());
            return;
        }

        setContentView(R.layout.activity_login);
        userApiRepo = new UserApiRepository(this);

        EditText etEmail = findViewById(R.id.etEmail);
        EditText etPassword = findViewById(R.id.etPassword);
        Button btnSignIn = findViewById(R.id.btnSignIn);
        Button btnOpenRegister = findViewById(R.id.btnOpenRegister);

        btnSignIn.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (email.isEmpty()) {
                etEmail.setError("Email is required");
                etEmail.requestFocus();
                return;
            }
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.setError("Enter a valid email address (e.g. name@company.com)");
                etEmail.requestFocus();
                return;
            }
            if (password.isEmpty()) {
                etPassword.setError("Password is required");
                etPassword.requestFocus();
                return;
            }

            btnSignIn.setEnabled(false);
            btnSignIn.setText("Signing in...");

            userApiRepo.authenticateUser(email, password,
                    (success, userId, authEmail, fullName, contact, role, message) -> {
                        btnSignIn.setEnabled(true);
                        btnSignIn.setText("Sign In");
                        if (!success) {
                            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                            return;
                        }
                        sessionManager.createLoginSession(userId, authEmail, fullName, contact, role);
                        sessionManager.setUserPassword(password);
                        Toast.makeText(this, message + " (" + role + ")", Toast.LENGTH_SHORT).show();
                        routeByRole(role);
                    });
        });

        if (btnOpenRegister != null) {
            btnOpenRegister.setOnClickListener(v -> showRegisterDialog());
        }
    }

    private void showRegisterDialog() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 24, 48, 12);

        EditText etName = new EditText(this);
        etName.setHint("Full Name (e.g. Sarah Manager)");
        layout.addView(etName);

        EditText etRegEmail = new EditText(this);
        etRegEmail.setHint("Email (e.g. manager@company.com)");
        layout.addView(etRegEmail);

        EditText etContact = new EditText(this);
        etContact.setHint("Phone Number (e.g. 0123456789)");
        layout.addView(etContact);

        EditText etRegPass = new EditText(this);
        etRegPass.setHint("Password (min 6 chars)");
        layout.addView(etRegPass);

        Spinner spRole = new Spinner(this);
        spRole.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Employee", "Manager"}));
        layout.addView(spRole);

        new AlertDialog.Builder(this)
                .setTitle("Create Account")
                .setView(layout)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Register", (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    String email = etRegEmail.getText().toString().trim();
                    String contact = etContact.getText().toString().trim();
                    String pass = etRegPass.getText().toString().trim();
                    String role = spRole.getSelectedItem().toString();

                    if (name.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches() || pass.length() < 6) {
                        Toast.makeText(this, "Enter valid name, email, and 6+ char password", Toast.LENGTH_LONG).show();
                        return;
                    }
                    if (contact.isEmpty()) contact = "0123456789";

                    userApiRepo.registerUser(name, email, contact, pass, role, (success, message) ->
                            Toast.makeText(this, message, Toast.LENGTH_LONG).show());
                })
                .show();
    }

    private void routeByRole(String role) {
        Intent intent = "Manager".equalsIgnoreCase(role)
                ? new Intent(this, ManagerMainActivity.class)
                : new Intent(this, EmployeeMainActivity.class);
        startActivity(intent);
        finish();
    }
}