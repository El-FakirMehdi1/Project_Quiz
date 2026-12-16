package com.example.quiz.model;

import java.util.ArrayList;
import java.util.List;

public class Choice {
    private String id;
    private String reponse;
    private boolean correct;
    private String explanation;
    private Question question;
    private final List<Round> rounds = new ArrayList<>();

    public Choice() {
    }

    public Choice(String id, String reponse, boolean correct, String explanation) {
        this.id = id;
        this.reponse = reponse;
        this.correct = correct;
        this.explanation = explanation;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getReponse() {
        return reponse;
    }

    public void setReponse(String reponse) {
        this.reponse = reponse;
    }

    public boolean isCorrect() {
        return correct;
    }

    public void setCorrect(boolean correct) {
        this.correct = correct;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    public Question getQuestion() {
        return question;
    }

    public void setQuestion(Question question) {
        if (this.question == question) {
            return;
        }
        if (this.question != null) {
            this.question.getChoices().remove(this);
        }
        this.question = question;
        if (question != null && !question.getChoices().contains(this)
                && question.getChoices().size() < 4) {
            question.getChoices().add(this);
        }
    }

    public List<Round> getRounds() {
        return rounds;
    }

    public void setRounds(List<Round> rounds) {
        this.rounds.clear();
        if (rounds != null) {
            for (Round round : rounds) {
                addRound(round);
            }
        }
    }

    public void addRound(Round round) {
        if (round == null || this.rounds.contains(round)) {
            return;
        }
        this.rounds.add(round);
        round.addChoice(this);
    }

    public void removeRound(Round round) {
        if (round != null && this.rounds.remove(round)) {
            round.removeChoice(this);
        }
    }
}
