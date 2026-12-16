package com.example.quiz.application;

import android.content.Context;

import com.example.quiz.persistence.dao.CategoryDao;
import com.example.quiz.persistence.dao.QuestionDao;
import com.example.quiz.persistence.dao.QuizDao;
import com.example.quiz.persistence.database.SQLiteDatabaseHelper;
import com.example.quiz.persistence.sqlite.SQLiteCategoryDao;
import com.example.quiz.persistence.sqlite.SQLiteQuestionDao;
import com.example.quiz.persistence.sqlite.SQLiteQuizDao;

public final class AppContainer {
    private static volatile AppContainer instance;

    private final SQLiteDatabaseHelper databaseHelper;
    private final CategoryDao categoryDao;
    private final QuestionDao questionDao;
    private final QuizDao quizDao;

    private AppContainer(Context context) {
        Context applicationContext = context.getApplicationContext();
        databaseHelper = new SQLiteDatabaseHelper(applicationContext);
        categoryDao = new SQLiteCategoryDao(databaseHelper);
        questionDao = new SQLiteQuestionDao(databaseHelper);
        quizDao = new SQLiteQuizDao(databaseHelper);
    }

    public static AppContainer getInstance(Context context) {
        if (instance == null) {
            synchronized (AppContainer.class) {
                if (instance == null) {
                    instance = new AppContainer(context);
                }
            }
        }
        return instance;
    }

    public SQLiteDatabaseHelper getDatabaseHelper() {
        return databaseHelper;
    }

    public CategoryDao getCategoryDao() {
        return categoryDao;
    }

    public QuestionDao getQuestionDao() {
        return questionDao;
    }

    public QuizDao getQuizDao() {
        return quizDao;
    }
}
