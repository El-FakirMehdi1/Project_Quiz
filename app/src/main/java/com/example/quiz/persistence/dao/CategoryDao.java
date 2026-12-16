package com.example.quiz.persistence.dao;

import com.example.quiz.model.Field;

import java.util.List;

public interface CategoryDao {
    boolean insert(Field field);
    Field getById(String id);
    List<Field> getAll();
    boolean update(Field field);
    boolean deleteById(String id);
}
