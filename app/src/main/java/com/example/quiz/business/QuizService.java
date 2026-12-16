package com.example.quiz.business;

import com.example.quiz.model.Field;
import com.example.quiz.model.Question;
import com.example.quiz.model.Round;

import java.util.List;

public interface QuizService {
    List<Field> getFields();

    List<Question> getQuestions();

    List<Question> getQuestionsByField(Field field);

    Round createRound(Field field);

    boolean saveRound(Round round);

    List<Round> getRoundHistory();

    int getBestScore();

    double getBestPercentage();
}
