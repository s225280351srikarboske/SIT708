package com.example.a3_1;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

public class MainActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "quiz_app_prefs";
    private static final String KEY_IS_DARK_MODE = "is_dark_mode";
    private static final String EXTRA_USER_NAME = "user_name";

    private EditText editTextName;
    private Switch switchTheme;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Apply the saved theme before the layout is drawn.
        applySavedTheme();
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextName = findViewById(R.id.edit_text_name);
        switchTheme = findViewById(R.id.switch_theme);
        Button buttonStartQuiz = findViewById(R.id.button_start_quiz);

        showPassedUserName();

        boolean isDarkMode = getThemePreference();
        switchTheme.setChecked(isDarkMode);
        switchTheme.setOnCheckedChangeListener((buttonView, isChecked) -> {
            saveThemePreference(isChecked);
            AppCompatDelegate.setDefaultNightMode(
                    isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
            );
        });

        buttonStartQuiz.setOnClickListener(v -> {
            String userName = editTextName.getText().toString().trim();

            if (TextUtils.isEmpty(userName)) {
                Toast.makeText(this, "Please enter your name", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(MainActivity.this, QuizActivity.class);
            intent.putExtra(EXTRA_USER_NAME, userName);
            startActivity(intent);
        });
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);

        if (editTextName != null) {
            showPassedUserName();
        }
    }

    private void showPassedUserName() {
        String existingName = getIntent().getStringExtra(EXTRA_USER_NAME);
        if (existingName != null) {
            editTextName.setText(existingName);
            editTextName.setSelection(existingName.length());
        }
    }

    private void applySavedTheme() {
        AppCompatDelegate.setDefaultNightMode(
                getThemePreference() ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );
    }

    private boolean getThemePreference() {
        SharedPreferences preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return preferences.getBoolean(KEY_IS_DARK_MODE, false);
    }

    private void saveThemePreference(boolean isDarkMode) {
        SharedPreferences preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        preferences.edit().putBoolean(KEY_IS_DARK_MODE, isDarkMode).apply();
    }
}
