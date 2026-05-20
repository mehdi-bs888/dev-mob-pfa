package com.example.foodscore_bsaila;

import android.app.ActivityOptions;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public abstract class BaseActivity extends AppCompatActivity {

    protected ThemeManager themeManager;
    protected Toolbar toolbar;
    protected LinearLayout bottomNavigationView;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        themeManager = new ThemeManager(this);
        themeManager.applyTheme(this);
        super.onCreate(savedInstanceState);
    }

    @Override
    public void setContentView(int layoutResID) {
        super.setContentView(layoutResID);
        setupToolbar();
        setupBottomNavigation();
    }

    private void setupToolbar() {
        toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            getSupportActionBar().setDisplayShowTitleEnabled(false);

            Button profileButton = findViewById(R.id.profileButton);
            if (profileButton != null) {
                FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
                if (user != null) {
                    // User is logged in - show Profile button
                    profileButton.setText("Profile");
                    profileButton.setOnClickListener(v -> {
                        Intent intent = new Intent(this, ProfileActivity.class);
                        ActivityOptions options = ActivityOptions.makeCustomAnimation(this, R.anim.smooth_fade_in, R.anim.smooth_fade_out);
                        startActivity(intent, options.toBundle());
                    });
                } else {
                    // User not logged in - show Login button
                    profileButton.setText("Login");
                    profileButton.setOnClickListener(v -> {
                        Intent intent = new Intent(this, LoginActivity.class);
                        ActivityOptions options = ActivityOptions.makeCustomAnimation(this, R.anim.smooth_fade_in, R.anim.smooth_fade_out);
                        startActivity(intent, options.toBundle());
                    });
                }
            }
        }
    }

    private void setupBottomNavigation() {
        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        if (bottomNavigationView != null) {
            View homeBtn = bottomNavigationView.findViewById(R.id.nav_home);
            View restaurantsBtn = bottomNavigationView.findViewById(R.id.nav_restaurants);
            View settingsBtn = bottomNavigationView.findViewById(R.id.nav_settings);
            View chatBtn = bottomNavigationView.findViewById(R.id.nav_account);

            if (homeBtn != null) {
                homeBtn.setOnClickListener(v -> onNavigationItemSelected(R.id.nav_home));
            }
            if (restaurantsBtn != null) {
                restaurantsBtn.setOnClickListener(v -> onNavigationItemSelected(R.id.nav_restaurants));
            }
            if (settingsBtn != null) {
                settingsBtn.setOnClickListener(v -> onNavigationItemSelected(R.id.nav_settings));
            }
            if (chatBtn != null) {
                chatBtn.setOnClickListener(v -> onNavigationItemSelected(R.id.nav_account));
            }
        }
    }

    protected boolean onNavigationItemSelected(int itemId) {

        if (itemId == R.id.nav_home) {
            if (!(this instanceof MainActivity)) {
                Intent intent = new Intent(this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                ActivityOptions options = ActivityOptions.makeCustomAnimation(this, R.anim.slide_in_right, R.anim.slide_out_left);
                startActivity(intent, options.toBundle());
            }
            return true;
        } else if (itemId == R.id.nav_restaurants) {
            if (!(this instanceof RestaurantListActivity)) {
                Intent intent = new Intent(this, RestaurantListActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                ActivityOptions options = ActivityOptions.makeCustomAnimation(this, R.anim.slide_in_right, R.anim.slide_out_left);
                startActivity(intent, options.toBundle());
            }
            return true;
        } else if (itemId == R.id.nav_settings) {
            if (!(this instanceof SettingsActivity)) {
                Intent intent = new Intent(this, SettingsActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                ActivityOptions options = ActivityOptions.makeCustomAnimation(this, R.anim.slide_in_right, R.anim.slide_out_left);
                startActivity(intent, options.toBundle());
            }
            return true;
        } else if (itemId == R.id.nav_account) {
            if (!(this instanceof ChatActivity)) {
                Intent intent = new Intent(this, ChatActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                ActivityOptions options = ActivityOptions.makeCustomAnimation(this, R.anim.slide_in_right, R.anim.slide_out_left);
                startActivity(intent, options.toBundle());
            }
            return true;
        }

        return false;
    }

    protected void setToolbarTitle(String title) {
        if (toolbar != null) {
            TextView titleText = toolbar.findViewById(R.id.toolbarTitle);
            if (titleText != null) {
                titleText.setText(title);
            }
        }
    }

    protected void setBottomNavigationSelectedItem(int itemId) {
        if (bottomNavigationView != null) {
            // With simple buttons, we don't need to set selected state
            // The button clicks will handle navigation directly
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh toolbar button state when activity resumes
        setupToolbar();
    }
}
