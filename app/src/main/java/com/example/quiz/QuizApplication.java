package com.example.quiz;

import android.app.Application;

import com.example.quiz.application.AppContainer;
import com.example.quiz.business.QuizService;
import com.example.quiz.business.QuizServiceImpl;
import com.example.quiz.persistence.dao.CategoryDao;
import com.example.quiz.persistence.dao.QuestionDao;
import com.example.quiz.persistence.dao.QuizDao;

/** Application entry point and application-scoped dependency owner. */
public final class QuizApplication extends Application {
    private QuizService quizService;

    @Override
    public void onCreate() {
        super.onCreate();

        AppContainer container = AppContainer.getInstance(this);

        CategoryDao categoryDao = container.getCategoryDao();
        QuestionDao questionDao = container.getQuestionDao();
        QuizDao quizDao = container.getQuizDao();

        QuizServiceImpl implementation = QuizServiceImpl.getInstance();
        implementation.initialize(categoryDao, questionDao, quizDao);
        quizService = implementation;
    }

    public QuizService getQuizService() {
        return quizService;
    }

    public AppContainer getContainer() {
        return AppContainer.getInstance(this);
    }
}
