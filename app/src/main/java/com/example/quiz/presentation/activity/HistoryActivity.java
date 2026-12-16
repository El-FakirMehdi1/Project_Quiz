package com.example.quiz.presentation.activity;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quiz.QuizApplication;
import com.example.quiz.business.QuizService;
import com.example.quiz.presentation.action.HistoryAction;

public final class HistoryActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        QuizService quizService
                = ((QuizApplication) getApplicationContext()).getQuizService();

        HistoryAction action = new HistoryAction(this);
        action.bind(quizService.getRoundHistory(), round -> {
            Intent intent = new Intent(this,
                    HistoryDetailsActivity.class);
            intent.putExtra(HistoryDetailsActivity.EXTRA_ROUND_ID,
                    round.getId());
            startActivity(intent);
        });
    }
}
