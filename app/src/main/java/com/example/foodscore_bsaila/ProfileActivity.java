package com.example.foodscore_bsaila;

import android.app.ActivityOptions;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.Nullable;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class ProfileActivity extends BaseActivity {
    private static final String TAG = "ProfileActivity";
    private TextView nameTextView, emailTextView;
    private Button logoutButton;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            setContentView(R.layout.activity_profile);
            Log.d(TAG, "Layout set successfully");

            setToolbarTitle("Profile");

            nameTextView = findViewById(R.id.profile_name);
            emailTextView = findViewById(R.id.profile_email);
            logoutButton = findViewById(R.id.profile_logout);

            if (nameTextView == null || emailTextView == null || logoutButton == null) {
                Log.e(TAG, "One or more UI elements not found");
                finish();
                return;
            }

            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            if (user == null) {
                Log.d(TAG, "User is null, going back to main");
                finish();
                return;
            }

            Log.d(TAG, "User found: " + user.getEmail());
            nameTextView.setText(user.getDisplayName() != null ? user.getDisplayName() : "No Name");
            emailTextView.setText(user.getEmail());

            logoutButton.setOnClickListener(v -> {
                Log.d(TAG, "Logout clicked");
                FirebaseAuth.getInstance().signOut();
                Intent intent = new Intent(ProfileActivity.this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                ActivityOptions options = ActivityOptions.makeCustomAnimation(ProfileActivity.this, android.R.anim.fade_in, android.R.anim.fade_out);
                startActivity(intent, options.toBundle());
                finish();
            });
        } catch (Exception e) {
            Log.e(TAG, "Error in onCreate", e);
            finish();
        }
    }
}
