package com.foo.mal2017_ass_2;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.foo.mal2017_ass_2.utils.SessionManager;

import java.util.Locale;

public class LoginActivity extends AppCompatActivity {

    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (sessionManager.isLoggedIn()) {
            routeByRole(sessionManager.getUserRole());
            return;
        }

        setContentView(R.layout.activity_login);

        EditText etEmail = findViewById(R.id.etEmail);
        EditText etPassword = findViewById(R.id.etPassword);
        Button btnSignIn = findViewById(R.id.btnSignIn);

        btnSignIn.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show();
                return;
            }

            // Role-Based Access Control: route Manager vs Employee
            String role = email.toLowerCase(Locale.ROOT).contains("manager") ? "Manager" : "Employee";
            String rawName = email.contains("@") ? email.substring(0, email.indexOf("@")) : email;
            String displayName = rawName.isEmpty()
                    ? role
                    : rawName.substring(0, 1).toUpperCase(Locale.ROOT) + rawName.substring(1);

            sessionManager.createLoginSession(email, displayName, role);
            routeByRole(role);
        });
    }

    private void routeByRole(String role) {
        Intent intent = "Manager".equalsIgnoreCase(role)
                ? new Intent(this, ManagerMainActivity.class)
                : new Intent(this, EmployeeMainActivity.class);
        startActivity(intent);
        finish();
    }
}