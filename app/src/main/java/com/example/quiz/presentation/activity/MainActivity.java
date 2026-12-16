package com.example.quiz.presentation.activity;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quiz.presentation.action.MainAction;

public final class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        MainAction action = new MainAction(this);
        action.bind(new MainAction.NavigationListener() {
            @Override
            public void onStartQuiz() {
                open(CategoryActivity.class);
            }

            @Override
            public void onHistory() {
                open(HistoryActivity.class);
            }

            @Override
            public void onManageQuestions() {
                open(QuestionManagementActivity.class);
            }
        });
    }

    private void open(Class<?> activityClass) {
        startActivity(new Intent(this, activityClass));
    }
}
