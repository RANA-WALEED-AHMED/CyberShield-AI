package com.cybershield.ai.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.cybershield.ai.R;
import com.cybershield.ai.models.LessonModule;
import com.cybershield.ai.models.QuizQuestion;
import com.cybershield.ai.network.ApiCallback;
import com.cybershield.ai.repositories.AcademyRepository;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

/**
 * Interactive Cyber Academy lesson and 4-option MCQ quiz screen with instant feedback
 * and optional Gemini AI-generated bonus questions.
 */
public class LessonDetailActivity extends AppCompatActivity {

    public static final String EXTRA_MODULE_ID = "extra_module_id";

    private AcademyRepository academyRepository;
    private LessonModule module;
    private List<QuizQuestion> activeQuestions = new ArrayList<>();
    private int currentIndex = 0;
    private int correctCount = 0;
    private boolean answeredCurrent = false;

    private TextView tvQuizHeader;
    private TextView tvQuestion;
    private RadioGroup rgOptions;
    private RadioButton[] radioButtons;
    private TextView tvFeedback;
    private MaterialButton btnQuizAction;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lesson_detail);

        academyRepository = new AcademyRepository(this);
        String moduleId = getIntent().getStringExtra(EXTRA_MODULE_ID);
        module = academyRepository.getModuleById(moduleId != null ? moduleId : "phishing");
        activeQuestions.addAll(module.getQuestions());

        TextView tvTitle = findViewById(R.id.tvLessonTitle);
        TextView tvContent = findViewById(R.id.tvLessonContent);
        tvQuizHeader = findViewById(R.id.tvQuizHeader);
        tvQuestion = findViewById(R.id.tvQuestionText);
        rgOptions = findViewById(R.id.rgQuizOptions);
        radioButtons = new RadioButton[]{
                findViewById(R.id.rbOpt0),
                findViewById(R.id.rbOpt1),
                findViewById(R.id.rbOpt2),
                findViewById(R.id.rbOpt3)
        };
        tvFeedback = findViewById(R.id.tvQuizFeedback);
        btnQuizAction = findViewById(R.id.btnQuizAction);
        Button btnAiQuiz = findViewById(R.id.btnGenerateAiQuiz);

        findViewById(R.id.btnBackLesson).setOnClickListener(v -> finish());
        tvTitle.setText(module.getTitle());
        tvContent.setText(module.getLessonContent());

        btnQuizAction.setOnClickListener(v -> handleQuizAction());
        btnAiQuiz.setOnClickListener(v -> loadAiBonusQuiz());

        renderQuestion();
    }

    private void renderQuestion() {
        if (activeQuestions.isEmpty()) return;
        QuizQuestion q = activeQuestions.get(currentIndex);
        answeredCurrent = false;
        rgOptions.clearCheck();
        tvFeedback.setVisibility(View.GONE);
        tvQuizHeader.setText("Question " + (currentIndex + 1) + " of " + activeQuestions.size());
        tvQuestion.setText(q.getQuestion());

        for (int i = 0; i < 4; i++) {
            radioButtons[i].setEnabled(true);
            if (i < q.getOptions().size()) {
                radioButtons[i].setVisibility(View.VISIBLE);
                radioButtons[i].setText(q.getOptions().get(i));
            } else {
                radioButtons[i].setVisibility(View.GONE);
            }
        }
        btnQuizAction.setText("Submit Answer");
    }

    private void handleQuizAction() {
        if (!answeredCurrent) {
            int checkedId = rgOptions.getCheckedRadioButtonId();
            int selectedIdx = -1;
            for (int i = 0; i < radioButtons.length; i++) {
                if (radioButtons[i].getId() == checkedId) {
                    selectedIdx = i;
                    break;
                }
            }
            if (selectedIdx == -1) {
                Toast.makeText(this, "Please select an option first", Toast.LENGTH_SHORT).show();
                return;
            }

            answeredCurrent = true;
            QuizQuestion q = activeQuestions.get(currentIndex);
            boolean isCorrect = selectedIdx == q.getCorrectIndex();
            if (isCorrect) correctCount++;

            for (RadioButton rb : radioButtons) rb.setEnabled(false);

            tvFeedback.setVisibility(View.VISIBLE);
            tvFeedback.setTextColor(ContextCompat.getColor(
                    this, isCorrect ? R.color.cs_safe_green : R.color.cs_warning_amber));
            tvFeedback.setText((isCorrect ? "Correct! " : "Not quite. ") + q.getExplanation());

            btnQuizAction.setText(currentIndex < activeQuestions.size() - 1
                    ? "Next Question" : "Finish Quiz");
        } else {
            if (currentIndex < activeQuestions.size() - 1) {
                currentIndex++;
                renderQuestion();
            } else {
                finishQuiz();
            }
        }
    }

    private void finishQuiz() {
        academyRepository.saveModuleResult(module, correctCount, activeQuestions.size());
        boolean earned = correctCount >= Math.max(1, (int) Math.ceil(activeQuestions.size() * 0.5));
        new AlertDialog.Builder(this)
                .setTitle("Quiz Complete!")
                .setMessage("Score: " + correctCount + " / " + activeQuestions.size()
                        + "\n\n" + (earned
                        ? "Congratulations! You earned the " + module.getBadgeName() + "."
                        : "Score 50%+ to unlock the " + module.getBadgeName() + "."))
                .setPositiveButton("Done", (d, w) -> finish())
                .setNegativeButton("Retry", (d, w) -> {
                    currentIndex = 0;
                    correctCount = 0;
                    renderQuestion();
                })
                .show();
    }

    private void loadAiBonusQuiz() {
        Toast.makeText(this, "Requesting AI quiz questions from backend...", Toast.LENGTH_SHORT).show();
        academyRepository.fetchAiBonusQuiz(module.getTitle(), new ApiCallback<List<QuizQuestion>>() {
            @Override
            public void onSuccess(List<QuizQuestion> result) {
                if (result != null && !result.isEmpty()) {
                    activeQuestions = new ArrayList<>(result);
                    currentIndex = 0;
                    correctCount = 0;
                    renderQuestion();
                    Toast.makeText(LessonDetailActivity.this, "Loaded AI quiz!", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onError(String errorMessage) {
                Toast.makeText(LessonDetailActivity.this,
                        "Backend offline; continuing with built-in quiz.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
