package com.example.quiz.persistence.dao;

import com.example.quiz.model.Question;

import java.util.List;

public interface QuestionDao {
    long insert(Question question);
    Question getById(String id);
    List<Question> getAll();
    boolean update(Question question);
    boolean deleteById(String id);
}
