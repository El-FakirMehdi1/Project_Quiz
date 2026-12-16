package com.example.quiz.model;

import java.util.ArrayList;
import java.util.List;

public class Field {
    private String id;
    private String name;
    private String description;
    private final List<Question> questions = new ArrayList<>();

    public Field() {
    }

    public Field(String id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<Question> getQuestions() {
        return questions;
    }

    public void setQuestions(List<Question> questions) {
        this.questions.clear();
        if (questions != null) {
            for (Question question : questions) {
                addQuestion(question);
            }
        }
    }

    public void addQuestion(Question question) {
        if (question == null || this.questions.contains(question)) {
            return;
        }
        this.questions.add(question);
        question.setField(this);
    }

    public void removeQuestion(Question question) {
        if (question != null && this.questions.remove(question)
                && question.getField() == this) {
            question.setField(null);
        }
    }
}
