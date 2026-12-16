package com.example.quiz.presentation.action;

import android.app.Activity;
import android.widget.TextView;

import com.example.quiz.R;

import java.util.Locale;

public final class ResultAction {
    public interface NavigationListener {
        void onRestart();
        void onHome();
    }

    private final Activity activity;

    public ResultAction(Activity activity) {
        this.activity = activity;
    }

    public void bind(int score, int total,
                     NavigationListener listener) {
        activity.setContentView(R.layout.activity_result);

        ((TextView) activity.findViewById(R.id.scoreText))
                .setText(score + " / " + total);

        int incorrect = Math.max(0, total - score);
        double percentage = total == 0 ? 0.0 : score * 100.0 / total;
        ((TextView) activity.findViewById(R.id.statisticsText)).setText(
                "Bonnes réponses : " + score
                        + "\nIncorrectes : " + incorrect
                        + "\nPourcentage : "
                        + String.format(Locale.getDefault(), "%.1f%%", percentage));

        activity.findViewById(R.id.restartQuizButton).setOnClickListener(v -> {
            if (listener != null) listener.onRestart();
        });
        activity.findViewById(R.id.homeButton).setOnClickListener(v -> {
            if (listener != null) listener.onHome();
        });
    }
}
