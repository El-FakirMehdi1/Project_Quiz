package com.example.quiz.persistence.dao;

import com.example.quiz.model.QuizAnswer;
import java.util.List;

public interface QuizAnswerDao {
    boolean insert(long quizId, int questionNumber, QuizAnswer answer);
    QuizAnswer getById(long quizId, int questionNumber);
    List<QuizAnswer> getAllByQuizId(long quizId);
    boolean update(long quizId, int questionNumber, QuizAnswer answer);
    boolean deleteById(long quizId, int questionNumber);
}
