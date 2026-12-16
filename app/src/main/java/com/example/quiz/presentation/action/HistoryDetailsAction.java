package com.example.quiz.presentation.action;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.quiz.R;
import com.example.quiz.model.Choice;
import com.example.quiz.model.Round;

import java.util.List;

public final class HistoryDetailsAction {
    private final Activity activity;

    public HistoryDetailsAction(Activity activity) {
        this.activity = activity;
    }

    public void bind(Round round) {
        activity.setContentView(R.layout.activity_history_details);

        LinearLayout container
                = activity.findViewById(R.id.detailsContainer);
        container.removeAllViews();

        if (round == null) {
            TextView empty = new TextView(activity);
            empty.setText("Round introuvable");
            container.addView(empty);
            return;
        }

        LayoutInflater inflater = LayoutInflater.from(activity);
        List<Choice> choices = round.getChoices();
        for (int i = 0; i < choices.size(); i++) {
            Choice choice = choices.get(i);
            View itemView = inflater.inflate(R.layout.item_answer_review,
                    container, false);

            ((TextView) itemView.findViewById(R.id.reviewStatus)).setText(
                    choice.isCorrect() ? "Réponse correcte" : "Réponse incorrecte");
            ((TextView) itemView.findViewById(R.id.reviewQuestion)).setText(
                    (i + 1) + ". "
                            + (choice.getQuestion() == null
                            ? "" : choice.getQuestion().getEnonce()));
            ((TextView) itemView.findViewById(R.id.reviewChoices)).setText(
                    choice.getReponse());
            ((TextView) itemView.findViewById(R.id.reviewAnswer)).setText(
                    choice.isCorrect() ? "Bonne réponse" : "Réponse incorrecte");
            ((TextView) itemView.findViewById(R.id.reviewExplanation)).setText(
                    choice.getExplanation() == null ? "" : choice.getExplanation());

            container.addView(itemView);
        }
    }
}
