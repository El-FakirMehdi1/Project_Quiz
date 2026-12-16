package com.example.quiz.persistence.dao;

import com.example.quiz.model.Round;

import java.util.List;

public interface QuizDao {
    long insert(Round round);
    Round getById(String id);
    List<Round> getAll();
    boolean update(Round round);
    boolean deleteById(String id);
}
