package com.example.quiz.presentation.activity;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quiz.QuizApplication;
import com.example.quiz.R;
import com.example.quiz.business.QuizService;
import com.example.quiz.model.Field;
import com.example.quiz.presentation.action.CategoryAction;

public final class CategoryActivity extends AppCompatActivity {
    private QuizService quizService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        quizService = ((QuizApplication) getApplicationContext()).getQuizService();

        CategoryAction action = new CategoryAction(this);
        action.drawFields(quizService.getFields(),
                field -> openQuiz(field));
    }

    public void openQuiz(Field field) {
        Intent intent = new Intent(this, QuizActivity.class);
        intent.putExtra(QuizActivity.EXTRA_FIELD_ID, field.getId());
        startActivity(intent);
    }
}
