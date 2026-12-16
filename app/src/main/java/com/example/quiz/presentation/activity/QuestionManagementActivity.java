package com.example.quiz.presentation.activity;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quiz.QuizApplication;
import com.example.quiz.business.QuizService;
import com.example.quiz.presentation.action.QuestionManagementAction;

public final class QuestionManagementActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        QuizService quizService
                = ((QuizApplication) getApplicationContext()).getQuizService();

        QuestionManagementAction action
                = new QuestionManagementAction(this);
        action.bind(quizService.getFields(), question -> {
            Toast.makeText(this,
                    "Question créée: " + question.getEnonce(),
                    Toast.LENGTH_LONG).show();
        });
    }
}
