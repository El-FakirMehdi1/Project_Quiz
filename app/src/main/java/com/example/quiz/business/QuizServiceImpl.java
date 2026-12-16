package com.example.quiz.business;

import com.example.quiz.model.Choice;
import com.example.quiz.model.Field;
import com.example.quiz.model.Question;
import com.example.quiz.model.Round;
import com.example.quiz.persistence.dao.CategoryDao;
import com.example.quiz.persistence.dao.QuestionDao;
import com.example.quiz.persistence.dao.QuizDao;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;

public final class QuizServiceImpl implements QuizService {
    private static volatile QuizServiceImpl instance;

    private volatile CategoryDao categoryDao;
    private volatile QuestionDao questionDao;
    private volatile QuizDao quizDao;

    private QuizServiceImpl() {
    }

    public static QuizServiceImpl getInstance() {
        if (instance == null) {
            synchronized (QuizServiceImpl.class) {
                if (instance == null) {
                    instance = new QuizServiceImpl();
                }
            }
        }
        return instance;
    }

    public void initialize(CategoryDao categoryDao,
                           QuestionDao questionDao,
                           QuizDao quizDao) {
        this.categoryDao = categoryDao;
        this.questionDao = questionDao;
        this.quizDao = quizDao;
    }

    @Override
    public List<Field> getFields() {
        return categoryDao.getAll();
    }

    @Override
    public List<Question> getQuestions() {
        return questionDao.getAll();
    }

    @Override
    public List<Question> getQuestionsByField(Field field) {
        Objects.requireNonNull(field, "Field cannot be null");

        List<Question> result = new ArrayList<>();
        for (Question question : questionDao.getAll()) {
            if (question.getField() != null
                    && Objects.equals(question.getField().getId(), field.getId())) {
                result.add(question);
            }
        }
        return result;
    }

    @Override
    public Round createRound(Field field) {
        Objects.requireNonNull(field, "Field cannot be null");

        List<Question> questions = getQuestionsByField(field);
        Collections.shuffle(questions);

        Round round = new Round();
        round.setId("round-" + System.currentTimeMillis());
        round.setDate(new Date());
        round.setScore(0);

        if (questions.size() < 10) {
            throw new IllegalStateException("The field must contain at least 10 questions");
        }

        // The 10 choices are recorded later, when the user answers each question.
        return round;
    }

    @Override
    public boolean saveRound(Round round) {
        Objects.requireNonNull(round, "Round cannot be null");
        if (round.getChoices().size() != 10) {
            throw new IllegalArgumentException("A Round must contain exactly 10 Choices");
        }

        round.setScore(calculateScore(round));
        return quizDao.insert(round) > 0;
    }

    @Override
    public List<Round> getRoundHistory() {
        return quizDao.getAll();
    }

    @Override
    public int getBestScore() {
        int best = 0;
        for (Round round : quizDao.getAll()) {
            best = Math.max(best, round.getScore());
        }
        return best;
    }

    @Override
    public double getBestPercentage() {
        double best = 0.0;
        for (Round round : quizDao.getAll()) {
            if (!round.getChoices().isEmpty()) {
                double percentage = calculateScore(round) * 100.0
                        / round.getChoices().size();
                best = Math.max(best, percentage);
            }
        }
        return best;
    }

    private int calculateScore(Round round) {
        int score = 0;
        for (Choice choice : round.getChoices()) {
            if (choice.isCorrect()) {
                score++;
            }
        }
        return score;
    }
}
