package com.example.quiz.presentation.action;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.quiz.R;
import com.example.quiz.model.Round;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public final class HistoryAction {
    public interface RoundSelectedListener {
        void onRoundSelected(Round round);
    }

    private final Activity activity;

    public HistoryAction(Activity activity) {
        this.activity = activity;
    }

    public void bind(List<Round> rounds,
                     RoundSelectedListener listener) {
        activity.setContentView(R.layout.activity_history);

        LinearLayout container
                = activity.findViewById(R.id.historyContainer);
        container.removeAllViews();

        LayoutInflater inflater = LayoutInflater.from(activity);
        for (Round round : rounds) {
            View itemView = inflater.inflate(R.layout.item_history,
                    container, false);

            ((TextView) itemView.findViewById(R.id.historyCategory))
                    .setText("Quiz");
            ((TextView) itemView.findViewById(R.id.historySummary))
                    .setText(formatScore(round));
            ((TextView) itemView.findViewById(R.id.historyDate))
                    .setText(formatDate(round));

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onRoundSelected(round);
            });
            container.addView(itemView);
        }
    }

    public String formatDate(Round round) {
        if (round == null || round.getDate() == null) return "";
        return new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                .format(round.getDate());
    }

    public String formatScore(Round round) {
        if (round == null) return "Score : 0 / 0";
        return "Score : " + round.getScore() + " / "
                + round.getChoices().size();
    }
}
