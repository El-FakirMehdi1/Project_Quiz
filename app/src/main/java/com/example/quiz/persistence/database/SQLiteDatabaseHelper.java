package com.example.quiz.persistence.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public final class SQLiteDatabaseHelper extends SQLiteOpenHelper {
    public static final String DATABASE_NAME = "offline_quiz.db";
    private static final int DATABASE_VERSION = 1;

    public SQLiteDatabaseHelper(Context context) {
        super(context.getApplicationContext(), DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE categories (id TEXT PRIMARY KEY, name TEXT NOT NULL UNIQUE)");
        db.execSQL("CREATE TABLE questions (id INTEGER PRIMARY KEY AUTOINCREMENT, category_id TEXT NOT NULL, question_text TEXT NOT NULL, choice_a TEXT NOT NULL, choice_b TEXT NOT NULL, choice_c TEXT NOT NULL, choice_d TEXT NOT NULL, correct_answer TEXT NOT NULL CHECK(correct_answer IN ('A','B','C','D')), explanation TEXT NOT NULL, is_active INTEGER NOT NULL DEFAULT 1 CHECK(is_active IN (0,1)), created_at INTEGER NOT NULL, FOREIGN KEY(category_id) REFERENCES categories(id))");
        db.execSQL("CREATE TABLE quizzes (id INTEGER PRIMARY KEY AUTOINCREMENT, category_id TEXT NOT NULL, started_at INTEGER NOT NULL, finished_at INTEGER, total_questions INTEGER NOT NULL, correct_answers INTEGER NOT NULL, incorrect_answers INTEGER NOT NULL, unanswered_questions INTEGER NOT NULL, score INTEGER NOT NULL, duration_seconds INTEGER NOT NULL, FOREIGN KEY(category_id) REFERENCES categories(id))");
        db.execSQL("CREATE TABLE quiz_answers (id INTEGER PRIMARY KEY AUTOINCREMENT, quiz_id INTEGER NOT NULL, question_id INTEGER, question_number INTEGER NOT NULL, question_text_snapshot TEXT NOT NULL, choice_a_snapshot TEXT NOT NULL, choice_b_snapshot TEXT NOT NULL, choice_c_snapshot TEXT NOT NULL, choice_d_snapshot TEXT NOT NULL, explanation_snapshot TEXT NOT NULL DEFAULT '', selected_answer TEXT CHECK(selected_answer IS NULL OR selected_answer IN ('A','B','C','D')), correct_answer TEXT NOT NULL CHECK(correct_answer IN ('A','B','C','D')), is_correct INTEGER NOT NULL CHECK(is_correct IN (0,1)), time_taken_seconds INTEGER NOT NULL, FOREIGN KEY(quiz_id) REFERENCES quizzes(id) ON DELETE CASCADE)");

        db.execSQL("CREATE INDEX idx_questions_category ON questions(category_id, is_active)");
        db.execSQL("CREATE INDEX idx_quizzes_started ON quizzes(started_at DESC)");
        db.execSQL("CREATE INDEX idx_quiz_answers_quiz ON quiz_answers(quiz_id)");

        db.execSQL("INSERT INTO categories(id, name) VALUES ('programming','Programming')");
        db.execSQL("INSERT INTO categories(id, name) VALUES ('networking','Networking')");
        db.execSQL("INSERT INTO categories(id, name) VALUES ('database','Database')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Version 1 is the initial schema. Future migrations must preserve existing data.
    }
}
