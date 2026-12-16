package com.example.quiz.presentation.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quiz.QuizApplication;
import com.example.quiz.business.QuizService;
import com.example.quiz.model.Choice;
import com.example.quiz.model.Field;
import com.example.quiz.model.Question;
import com.example.quiz.model.Round;
import com.example.quiz.presentation.action.QuizAction;

import java.util.Collections;
import java.util.List;

public final class QuizActivity extends AppCompatActivity {
    public static final String EXTRA_FIELD_ID = "field_id";

    private QuizService quizService;
    private Round round;
    private List<Question> questions;
    private int currentIndex;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        quizService = ((QuizApplication) getApplicationContext()).getQuizService();

        Field field = findField(getIntent().getStringExtra(EXTRA_FIELD_ID));
        if (field == null) {
            Toast.makeText(this, "Domaine introuvable",
                    Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        questions = quizService.getQuestionsByField(field);
        Collections.shuffle(questions);
        if (questions.size() > 10) {
            questions = questions.subList(0, 10);
        }
        if (questions.size() != 10) {
            Toast.makeText(this, "Pas assez de questions dans ce domaine",
                    Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        round = quizService.createRound(field);

        QuizAction action = new QuizAction(this);
        action.bind((choice, timedOut) -> submitAnswer(action, choice, timedOut));
        displayQuestion(action);
    }

    private Field findField(String fieldId) {
        if (fieldId == null) return null;
        for (Field field : quizService.getFields()) {
            if (fieldId.equals(field.getId())) return field;
        }
        return null;
    }

    private void displayQuestion(QuizAction action) {
        if (currentIndex >= questions.size()) {
            finishRound();
            return;
        }

        Question question = questions.get(currentIndex);
        action.setCurrentQuestion(question);
        action.displayQuestion(question, currentIndex,
                questions.size(), (choice, timedOut) ->
                        submitAnswer(action, choice, timedOut));
    }

    private void submitAnswer(QuizAction action,
                              Choice selected, boolean timedOut) {
        Choice answer = selected;
        if (timedOut) {
            answer = unansweredChoice();
        } else if (answer == null) {
            return;
        }

        round.addChoice(answer);
        currentIndex++;
        displayQuestion(action);
    }

    private Choice unansweredChoice() {
        Choice choice = new Choice();
        choice.setId("unanswered-" + currentIndex);
        choice.setReponse("");
        choice.setCorrect(false);
        choice.setExplanation("");
        choice.setQuestion(questions.get(currentIndex));
        return choice;
    }

    private void finishRound() {
        if (!quizService.saveRound(round)) {
            Toast.makeText(this, "Impossible de sauvegarder le résultat",
                    Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        Intent intent = new Intent(this, ResultActivity.class);
        intent.putExtra(ResultActivity.EXTRA_ROUND_ID, round.getId());
        intent.putExtra(ResultActivity.EXTRA_SCORE, round.getScore());
        intent.putExtra(ResultActivity.EXTRA_TOTAL, round.getChoices().size());
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }
}
