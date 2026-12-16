package com.example.quiz.presentation.action;

import android.app.Activity;

import com.example.quiz.R;

public final class MainAction {
    public interface NavigationListener {
        void onStartQuiz();
        void onHistory();
        void onManageQuestions();
    }

    private final Activity activity;

    public MainAction(Activity activity) {
        this.activity = activity;
    }

    public void bind(NavigationListener listener) {
        activity.setContentView(R.layout.activity_main);
        activity.findViewById(R.id.startQuizButton).setOnClickListener(v -> {
            if (listener != null) listener.onStartQuiz();
        });
        activity.findViewById(R.id.historyButton).setOnClickListener(v -> {
            if (listener != null) listener.onHistory();
        });
        activity.findViewById(R.id.manageQuestionsButton).setOnClickListener(v -> {
            if (listener != null) listener.onManageQuestions();
        });
    }
}
