package com.example.quiz.model;

import java.util.ArrayList;
import java.util.List;

public class Question {
    private String id;
    private String enonce;
    private Field field;
    private final List<Choice> choices = new ArrayList<>(4);

    public Question() {
    }

    public Question(String id, String enonce, Field field) {
        this.id = id;
        this.enonce = enonce;
        setField(field);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getEnonce() {
        return enonce;
    }

    public void setEnonce(String enonce) {
        this.enonce = enonce;
    }

    public Field getField() {
        return field;
    }

    public void setField(Field field) {
        if (this.field == field) {
            return;
        }
        if (this.field != null) {
            this.field.getQuestions().remove(this);
        }
        this.field = field;
        if (field != null && !field.getQuestions().contains(this)) {
            field.getQuestions().add(this);
        }
    }

    public List<Choice> getChoices() {
        return choices;
    }

    public void setChoices(List<Choice> choices) {
        if (choices == null || choices.size() != 4) {
            throw new IllegalArgumentException("A Question must have exactly 4 Choices");
        }

        this.choices.clear();
        for (Choice choice : choices) {
            addChoice(choice);
        }
    }

    public void addChoice(Choice choice) {
        if (choice == null) {
            throw new IllegalArgumentException("Choice cannot be null");
        }
        if (this.choices.size() >= 4) {
            throw new IllegalStateException("A Question cannot have more than 4 Choices");
        }
        if (!this.choices.contains(choice)) {
            this.choices.add(choice);
            choice.setQuestion(this);
        }
    }

    public void removeChoice(Choice choice) {
        if (choice != null && this.choices.remove(choice)
                && choice.getQuestion() == this) {
            choice.setQuestion(null);
        }
    }
}
