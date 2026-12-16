package com.example.quiz.presentation.activity;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quiz.presentation.action.ResultAction;

public final class ResultActivity extends AppCompatActivity {
    public static final String EXTRA_ROUND_ID = "round_id";
    public static final String EXTRA_SCORE = "score";
    public static final String EXTRA_TOTAL = "total";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        int score = getIntent().getIntExtra(EXTRA_SCORE, 0);
        int total = getIntent().getIntExtra(EXTRA_TOTAL, 10);

        ResultAction action = new ResultAction(this);
        action.bind(score, total, new ResultAction.NavigationListener() {
            @Override
            public void onRestart() {
                Intent intent = new Intent(ResultActivity.this,
                        CategoryActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
            }

            @Override
            public void onHome() {
                Intent intent = new Intent(ResultActivity.this,
                        MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            }
        });
    }
}
