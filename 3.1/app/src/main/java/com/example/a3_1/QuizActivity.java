package com.example.a3_1;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;

public class QuizActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "quiz_app_prefs";
    private static final String KEY_IS_DARK_MODE = "is_dark_mode";
    private static final String EXTRA_USER_NAME = "user_name";
    private static final String EXTRA_SCORE = "score";
    private static final String EXTRA_TOTAL_QUESTIONS = "total_questions";

    private TextView textViewProgress;
    private TextView textViewQuestionNumber;
    private TextView textViewQuestion;
    private ProgressBar progressBar;
    private RadioGroup radioGroupOptions;
    private RadioButton radioOption1;
    private RadioButton radioOption2;
    private RadioButton radioOption3;
    private RadioButton radioOption4;
    private Button buttonSubmit;
    private Button buttonNext;
    private Switch switchTheme;

    private ArrayList<Question> questionList;
    private int currentQuestionIndex = 0;
    private int score = 0;
    private boolean isAnswered = false;
    private String userName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Apply the saved theme before the layout is drawn.
        applySavedTheme();
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        userName = getIntent().getStringExtra(EXTRA_USER_NAME);

        textViewProgress = findViewById(R.id.text_view_progress);
        textViewQuestionNumber = findViewById(R.id.text_view_question_number);
        textViewQuestion = findViewById(R.id.text_view_question);
        progressBar = findViewById(R.id.progress_bar);
        radioGroupOptions = findViewById(R.id.radio_group_options);
        radioOption1 = findViewById(R.id.radio_option_1);
        radioOption2 = findViewById(R.id.radio_option_2);
        radioOption3 = findViewById(R.id.radio_option_3);
        radioOption4 = findViewById(R.id.radio_option_4);
        buttonSubmit = findViewById(R.id.button_submit);
        buttonNext = findViewById(R.id.button_next);
        switchTheme = findViewById(R.id.switch_theme);

        loadQuestions();
        setupThemeSwitch();
        displayQuestion();

        buttonSubmit.setOnClickListener(v -> checkAnswer());
        buttonNext.setOnClickListener(v -> moveToNextQuestion());
    }

    private void setupThemeSwitch() {
        boolean isDarkMode = getThemePreference();
        switchTheme.setChecked(isDarkMode);
        switchTheme.setOnCheckedChangeListener((buttonView, isChecked) -> {
            saveThemePreference(isChecked);
            AppCompatDelegate.setDefaultNightMode(
                    isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
            );
        });
    }

    private void loadQuestions() {
        questionList = new ArrayList<>();

        // Questions are stored directly in code to keep the app simple.
        questionList.add(new Question(
                "Which planet is known as the Red Planet?",
                new String[]{"Earth", "Mars", "Venus", "Jupiter"},
                1
        ));

        questionList.add(new Question(
                "What is the capital city of Japan?",
                new String[]{"Beijing", "Seoul", "Tokyo", "Bangkok"},
                2
        ));

        questionList.add(new Question(
                "Which language is used for Android development in this project?",
                new String[]{"Kotlin", "Swift", "Java", "Python"},
                2
        ));

        questionList.add(new Question(
                "How many days are there in a leap year?",
                new String[]{"365", "366", "364", "367"},
                1
        ));

        questionList.add(new Question(
                "Which ocean is the largest in the world?",
                new String[]{"Atlantic Ocean", "Indian Ocean", "Pacific Ocean", "Arctic Ocean"},
                2
        ));
    }

    private void displayQuestion() {
        Question currentQuestion = questionList.get(currentQuestionIndex);
        String[] options = currentQuestion.getOptions();

        textViewQuestionNumber.setText(getString(R.string.question_number, currentQuestionIndex + 1));
        textViewQuestion.setText(currentQuestion.getQuestionText());

        radioOption1.setText(options[0]);
        radioOption2.setText(options[1]);
        radioOption3.setText(options[2]);
        radioOption4.setText(options[3]);

        // Reset the UI each time a new question is shown.
        radioGroupOptions.clearCheck();
        radioGroupOptions.setEnabled(true);
        setOptionState(true);
        resetOptionColors();

        isAnswered = false;
        buttonSubmit.setEnabled(true);
        buttonNext.setEnabled(false);

        if (currentQuestionIndex == questionList.size() - 1) {
            buttonNext.setText(R.string.view_result);
        } else {
            buttonNext.setText(R.string.next);
        }

        updateProgress();
    }

    private void checkAnswer() {
        if (isAnswered) {
            return;
        }

        int selectedRadioButtonId = radioGroupOptions.getCheckedRadioButtonId();
        if (selectedRadioButtonId == -1) {
            Toast.makeText(this, R.string.please_select_answer, Toast.LENGTH_SHORT).show();
            return;
        }

        isAnswered = true;
        buttonSubmit.setEnabled(false);
        buttonNext.setEnabled(true);
        setOptionState(false);

        // Compare the selected option with the correct answer and update colors.
        RadioButton selectedRadioButton = findViewById(selectedRadioButtonId);
        int selectedIndex = radioGroupOptions.indexOfChild(selectedRadioButton);
        int correctIndex = questionList.get(currentQuestionIndex).getCorrectAnswerIndex();

        RadioButton correctRadioButton = (RadioButton) radioGroupOptions.getChildAt(correctIndex);
        correctRadioButton.setTextColor(ContextCompat.getColor(this, R.color.green_correct));

        if (selectedIndex == correctIndex) {
            score++;
            Toast.makeText(this, R.string.correct_answer_message, Toast.LENGTH_SHORT).show();
        } else {
            selectedRadioButton.setTextColor(ContextCompat.getColor(this, R.color.red_wrong));
            Toast.makeText(this, R.string.wrong_answer_message, Toast.LENGTH_SHORT).show();
        }
    }

    private void moveToNextQuestion() {
        if (currentQuestionIndex < questionList.size() - 1) {
            currentQuestionIndex++;
            displayQuestion();
        } else {
            // Move to the result screen after the final question.
            Intent intent = new Intent(QuizActivity.this, ResultActivity.class);
            intent.putExtra(EXTRA_USER_NAME, userName);
            intent.putExtra(EXTRA_SCORE, score);
            intent.putExtra(EXTRA_TOTAL_QUESTIONS, questionList.size());
            startActivity(intent);
            finish();
        }
    }

    private void updateProgress() {
        int totalQuestions = questionList.size();
        int currentQuestionNumber = currentQuestionIndex + 1;
        int progressPercent = (currentQuestionNumber * 100) / totalQuestions;

        // Show both the progress bar value and readable text.
        progressBar.setMax(100);
        progressBar.setProgress(progressPercent);
        textViewProgress.setText(
                getString(R.string.progress_format, currentQuestionNumber, totalQuestions, progressPercent)
        );
    }

    private void setOptionState(boolean isEnabled) {
        radioOption1.setEnabled(isEnabled);
        radioOption2.setEnabled(isEnabled);
        radioOption3.setEnabled(isEnabled);
        radioOption4.setEnabled(isEnabled);
    }

    private void resetOptionColors() {
        int defaultColor = Color.parseColor("#FF000000");

        if ((getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                == android.content.res.Configuration.UI_MODE_NIGHT_YES) {
            defaultColor = Color.parseColor("#FFFFFFFF");
        }

        radioOption1.setTextColor(defaultColor);
        radioOption2.setTextColor(defaultColor);
        radioOption3.setTextColor(defaultColor);
        radioOption4.setTextColor(defaultColor);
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
