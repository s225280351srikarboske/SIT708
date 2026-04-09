package com.example.a3_1;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Switch;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

public class ResultActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "quiz_app_prefs";
    private static final String KEY_IS_DARK_MODE = "is_dark_mode";
    private static final String EXTRA_USER_NAME = "user_name";
    private static final String EXTRA_SCORE = "score";
    private static final String EXTRA_TOTAL_QUESTIONS = "total_questions";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Apply the saved theme before the layout is drawn.
        applySavedTheme();
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        TextView textViewUserName = findViewById(R.id.text_view_user_name);
        TextView textViewScore = findViewById(R.id.text_view_score);
        Switch switchTheme = findViewById(R.id.switch_theme);
        Button buttonTakeNewQuiz = findViewById(R.id.button_take_new_quiz);
        Button buttonFinish = findViewById(R.id.button_finish);

        String userName = getIntent().getStringExtra(EXTRA_USER_NAME);
        int score = getIntent().getIntExtra(EXTRA_SCORE, 0);
        int totalQuestions = getIntent().getIntExtra(EXTRA_TOTAL_QUESTIONS, 0);

        textViewUserName.setText(getString(R.string.user_name_format, userName));
        textViewScore.setText(getString(R.string.score_format, userName, score, totalQuestions));

        boolean isDarkMode = getThemePreference();
        switchTheme.setChecked(isDarkMode);
        switchTheme.setOnCheckedChangeListener((buttonView, isChecked) -> {
            saveThemePreference(isChecked);
            AppCompatDelegate.setDefaultNightMode(
                    isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
            );
        });

        buttonTakeNewQuiz.setOnClickListener(v -> {
            // Pass the same name back so it remains in the EditText.
            Intent intent = new Intent(ResultActivity.this, MainActivity.class);
            intent.putExtra(EXTRA_USER_NAME, userName);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        buttonFinish.setOnClickListener(v -> finishAffinity());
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
