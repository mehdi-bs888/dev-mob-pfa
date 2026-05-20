package com.example.foodscore_bsaila;

import android.app.ActivityOptions;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;

public class SettingsActivity extends BaseActivity {

    private ThemeManager themeManager;
    private SettingsManager settingsManager;
    private Switch themeSwitch;
    private Switch fontSwitch;
    private Switch locationSwitch;
    private SeekBar radiusSeekBar;
    private TextView radiusLabel;
    private EditText aiServerUrlInput;
    private Button saveAiUrlButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        setToolbarTitle("Preferences");
        setBottomNavigationSelectedItem(R.id.nav_settings);

        themeManager = new ThemeManager(this);
        settingsManager = new SettingsManager(this);

        themeSwitch = findViewById(R.id.themeSwitch);
        fontSwitch = findViewById(R.id.fontSwitch);
        locationSwitch = findViewById(R.id.locationSwitch);
        radiusSeekBar = findViewById(R.id.radiusSeekBar);
        radiusLabel = findViewById(R.id.radiusLabel);
        aiServerUrlInput = findViewById(R.id.aiServerUrlInput);
        saveAiUrlButton = findViewById(R.id.saveAiUrlButton);

        // Set initial states
        themeSwitch.setChecked(themeManager.getTheme() == ThemeManager.THEME_DARK);
        locationSwitch.setChecked(true); // Assume location is enabled
        radiusSeekBar.setProgress(settingsManager.getSearchRadius());
        updateRadiusLabel(settingsManager.getSearchRadius());

        // Set current AI server URL
        if (aiServerUrlInput != null) {
            aiServerUrlInput.setText(settingsManager.getAiServerUrl());
        }

        // Handle theme toggle
        themeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            themeManager.setTheme(isChecked ? ThemeManager.THEME_DARK : ThemeManager.THEME_LIGHT);
            recreate(); // Recreate activity to apply theme
        });

        // Font switch (placeholder)
        fontSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // TODO: Implement font toggle
        });

        // Location switch (placeholder)
        locationSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // TODO: Implement location toggle
        });

        // Save AI Server URL
        if (saveAiUrlButton != null) {
            saveAiUrlButton.setOnClickListener(v -> {
                String url = aiServerUrlInput.getText().toString().trim();
                if (url.isEmpty()) {
                    Toast.makeText(this, "Please enter a valid URL", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (!url.startsWith("http://") && !url.startsWith("https://")) {
                    url = "http://" + url;
                }
                settingsManager.setAiServerUrl(url);
                Toast.makeText(this, "AI Server URL saved: " + url, Toast.LENGTH_SHORT).show();
            });
        }

        // Radius SeekBar
        radiusSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    int radius = Math.max(1, progress); // Minimum 1 km
                    settingsManager.setSearchRadius(radius);
                    updateRadiusLabel(radius);
                    seekBar.setProgress(radius);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Logout button
        Button logoutButton = findViewById(R.id.logoutButton);
        if (logoutButton != null && FirebaseAuth.getInstance().getCurrentUser() != null) {
            logoutButton.setVisibility(android.view.View.VISIBLE);
            logoutButton.setOnClickListener(v -> {
                FirebaseAuth.getInstance().signOut();
                Intent intent = new Intent(this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                ActivityOptions options = ActivityOptions.makeCustomAnimation(this, android.R.anim.fade_in, android.R.anim.fade_out);
                startActivity(intent, options.toBundle());
                finish();
            });
        } else if (logoutButton != null) {
            logoutButton.setVisibility(android.view.View.GONE);
        }
    }

    private void updateRadiusLabel(int radius) {
        if (radiusLabel != null) {
            radiusLabel.setText("Currently " + radius + " km");
        }
    }
}
