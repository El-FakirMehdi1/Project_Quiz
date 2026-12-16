package com.example.quiz.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Round {
    private String id;
    private Date date;
    private int score;
    private final List<Choice> choices = new ArrayList<>(10);

    public Round() {
    }

    public Round(String id, Date date, int score) {
        this.id = id;
        this.date = date;
        this.score = score;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public List<Choice> getChoices() {
        return choices;
    }

    public void setChoices(List<Choice> choices) {
        if (choices == null || choices.size() != 10) {
            throw new IllegalArgumentException("A Round must have exactly 10 Choices");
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
        if (this.choices.size() >= 10) {
            throw new IllegalStateException("A Round cannot have more than 10 Choices");
        }
        if (!this.choices.contains(choice)) {
            this.choices.add(choice);
            choice.getRounds().add(this);
        }
    }

    public void removeChoice(Choice choice) {
        if (choice != null && this.choices.remove(choice)) {
            choice.getRounds().remove(this);
        }
    }
}
