package com.example.quiz.presentation.action;

import android.app.Activity;
import android.os.CountDownTimer;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.example.quiz.R;
import com.example.quiz.model.Choice;
import com.example.quiz.model.Question;

import java.util.List;

public final class QuizAction {
    public interface AnswerListener {
        void onAnswer(Choice choice, boolean timedOut);
    }

    private final Activity activity;
    private CountDownTimer timer;

    public QuizAction(Activity activity) {
        this.activity = activity;
    }

    public void bind(AnswerListener listener) {
        activity.setContentView(R.layout.activity_quiz);
        activity.findViewById(R.id.submitAnswerButton).setOnClickListener(v -> {
            Choice choice = readSelectedChoice();
            if (choice == null) {
                Toast.makeText(activity, "Sélectionnez une réponse",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            if (listener != null) listener.onAnswer(choice, false);
        });
    }

    public void displayQuestion(Question question, int currentIndex,
                                int total, AnswerListener timeoutListener) {
        if (timer != null) timer.cancel();

        RadioGroup group = activity.findViewById(R.id.answersGroup);
        group.clearCheck();

        ((TextView) activity.findViewById(R.id.questionText))
                .setText(question == null ? "" : question.getEnonce());

        List<Choice> choices = question == null
                ? null : question.getChoices();
        ((RadioButton) activity.findViewById(R.id.answerA)).setText(
                choiceText(choices, 0));
        ((RadioButton) activity.findViewById(R.id.answerB)).setText(
                choiceText(choices, 1));
        ((RadioButton) activity.findViewById(R.id.answerC)).setText(
                choiceText(choices, 2));
        ((RadioButton) activity.findViewById(R.id.answerD)).setText(
                choiceText(choices, 3));

        ((TextView) activity.findViewById(R.id.progressText)).setText(
                "Question " + (currentIndex + 1) + " / " + total);
        ProgressBar progress = activity.findViewById(R.id.quizProgress);
        progress.setMax(total);
        progress.setProgress(currentIndex + 1);

        startTimer(timeoutListener);
    }

    public Choice readSelectedChoice() {
        RadioGroup group = activity.findViewById(R.id.answersGroup);
        int checkedId = group.getCheckedRadioButtonId();
        Question question = (Question) group.getTag();
        if (question == null || question.getChoices() == null) return null;

        if (checkedId == R.id.answerA) return question.getChoices().get(0);
        if (checkedId == R.id.answerB) return question.getChoices().get(1);
        if (checkedId == R.id.answerC) return question.getChoices().get(2);
        if (checkedId == R.id.answerD) return question.getChoices().get(3);
        return null;
    }

    public void setCurrentQuestion(Question question) {
        RadioGroup group = activity.findViewById(R.id.answersGroup);
        group.setTag(question);
    }

    public void cancelTimer() {
        if (timer != null) timer.cancel();
    }

    private void startTimer(AnswerListener listener) {
        timer = new CountDownTimer(20000L, 1000L) {
            @Override
            public void onTick(long millisUntilFinished) {
                ((TextView) activity.findViewById(R.id.timerText)).setText(
                        String.valueOf((millisUntilFinished + 999L) / 1000L));
            }

            @Override
            public void onFinish() {
                ((TextView) activity.findViewById(R.id.timerText)).setText("0");
                if (listener != null) listener.onAnswer(null, true);
            }
        }.start();
    }

    private String choiceText(List<Choice> choices, int index) {
        if (choices == null || choices.size() <= index
                || choices.get(index) == null) return "";
        return String.valueOf((char) ('A' + index))
                + ". " + choices.get(index).getReponse();
    }
}
