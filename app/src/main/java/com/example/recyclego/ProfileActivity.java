package com.example.recyclego;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;

public class ProfileActivity extends AppCompatActivity {

    EditText etProfileName;
    TextView tvProfileEmail;
    Button btnUpdateProfile, btnLogout;

    FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        etProfileName = findViewById(R.id.etProfileName);
        tvProfileEmail = findViewById(R.id.tvProfileEmail);
        btnUpdateProfile = findViewById(R.id.btnUpdateProfile);
        btnLogout = findViewById(R.id.btnLogout);

        mAuth = FirebaseAuth.getInstance();

        loadProfile();

        btnUpdateProfile.setOnClickListener(v -> updateProfile());

        btnLogout.setOnClickListener(v -> logoutUser());
    }

    private void loadProfile() {

        FirebaseUser user = mAuth.getCurrentUser();

        if (user != null) {
            etProfileName.setText(user.getDisplayName());
            tvProfileEmail.setText(user.getEmail());
        } else {
            goToLogin();
        }
    }

    private void updateProfile() {

        String name = etProfileName.getText().toString().trim();

        if (name.isEmpty()) {
            etProfileName.setError("Please enter your name");
            return;
        }

        FirebaseUser user = mAuth.getCurrentUser();

        if (user != null) {

            UserProfileChangeRequest updates =
                    new UserProfileChangeRequest.Builder()
                            .setDisplayName(name)
                            .build();

            user.updateProfile(updates)
                    .addOnCompleteListener(task -> {

                        if (task.isSuccessful()) {
                            Toast.makeText(this,
                                    "Profile updated successfully!",
                                    Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this,
                                    "Failed to update profile",
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
        }
    }

    private void logoutUser() {

        mAuth.signOut();
        Toast.makeText(this,
                "Logged out successfully",
                Toast.LENGTH_SHORT).show();

        goToLogin();
    }

    private void goToLogin() {

        Intent intent = new Intent(
                ProfileActivity.this,
                LoginActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }
}
