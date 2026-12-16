package com.example.quiz.presentation.activity;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quiz.QuizApplication;
import com.example.quiz.business.QuizService;
import com.example.quiz.model.Round;
import com.example.quiz.presentation.action.HistoryDetailsAction;

public final class HistoryDetailsActivity extends AppCompatActivity {
    public static final String EXTRA_ROUND_ID = "round_id";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        QuizService quizService
                = ((QuizApplication) getApplicationContext()).getQuizService();
        String roundId = getIntent().getStringExtra(EXTRA_ROUND_ID);

        Round selected = null;
        for (Round round : quizService.getRoundHistory()) {
            if (roundId != null && roundId.equals(round.getId())) {
                selected = round;
                break;
            }
        }

        HistoryDetailsAction action = new HistoryDetailsAction(this);
        action.bind(selected);
    }
}
