package com.example.quiz.persistence.sqlite;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.quiz.model.AnswerChoice;
import com.example.quiz.model.Question;
import com.example.quiz.model.QuizAnswer;
import com.example.quiz.model.QuizResult;
import com.example.quiz.model.QuizSession;
import com.example.quiz.persistence.dao.QuizDao;
import com.example.quiz.persistence.database.SQLiteDatabaseHelper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class SQLiteQuizDao implements QuizDao {
    private final SQLiteDatabaseHelper helper;

    public SQLiteQuizDao(SQLiteDatabaseHelper helper) {
        this.helper = helper;
    }

    @Override
    public long insert(QuizSession session) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        try {
            long id = db.insertOrThrow("quizzes", null, quizValues(session));
            insertAnswers(db, id, session.getAnswers());
            session.setId("quiz-" + id);
            db.setTransactionSuccessful();
            return id;
        } finally {
            db.endTransaction();
        }
    }

    @Override
    public QuizSession getById(String id) {
        long databaseId = parseId(id);
        if (databaseId <= 0) return null;
        try (Cursor cursor = helper.getReadableDatabase().rawQuery(
                "SELECT id, category_id, started_at, total_questions, correct_answers, incorrect_answers, unanswered_questions, duration_seconds FROM quizzes WHERE id=?",
                new String[]{String.valueOf(databaseId)})) {
            return cursor.moveToFirst() ? readSession(cursor, true) : null;
        }
    }

    @Override
    public List<QuizSession> getAll() {
        List<QuizSession> sessions = new ArrayList<>();
        try (Cursor cursor = helper.getReadableDatabase().rawQuery(
                "SELECT id, category_id, started_at, total_questions, correct_answers, incorrect_answers, unanswered_questions, duration_seconds FROM quizzes ORDER BY started_at DESC",
                null)) {
            while (cursor.moveToNext()) sessions.add(readSession(cursor, true));
        }
        return sessions;
    }

    @Override
    public boolean update(QuizSession session) {
        long id = parseId(session.getId());
        if (id <= 0) return false;
        SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        try {
            int updated = db.update("quizzes", quizValues(session), "id=?",
                    new String[]{String.valueOf(id)});
            if (updated == 0) return false;
            db.delete("quiz_answers", "quiz_id=?", new String[]{String.valueOf(id)});
            insertAnswers(db, id, session.getAnswers());
            db.setTransactionSuccessful();
            return true;
        } finally {
            db.endTransaction();
        }
    }

    @Override
    public boolean deleteById(String id) {
        long databaseId = parseId(id);
        if (databaseId <= 0) return false;
        return helper.getWritableDatabase().delete("quizzes", "id=?",
                new String[]{String.valueOf(databaseId)}) > 0;
    }

    private ContentValues quizValues(QuizSession session) {
        QuizResult result = session.getResult();
        ContentValues values = new ContentValues();
        values.put("category_id", session.getCategoryId());
        values.put("started_at", session.getStartedAtEpochMillis());
        values.put("finished_at", session.getStartedAtEpochMillis()
                + result.getDurationSeconds() * 1000L);
        values.put("total_questions", result.getTotalQuestions());
        values.put("correct_answers", result.getCorrectAnswers());
        values.put("incorrect_answers", result.getIncorrectAnswers());
        values.put("unanswered_questions", result.getUnansweredQuestions());
        values.put("score", result.getCorrectAnswers());
        values.put("duration_seconds", result.getDurationSeconds());
        return values;
    }

    private void insertAnswers(SQLiteDatabase db, long quizId, List<QuizAnswer> answers) {
        for (int i = 0; i < answers.size(); i++) {
            QuizAnswer answer = answers.get(i);
            Question question = answer.getQuestionSnapshot();
            ContentValues values = new ContentValues();
            values.put("quiz_id", quizId);
            try {
                values.put("question_id", Long.parseLong(question.getId()));
            } catch (NumberFormatException | NullPointerException ignored) {
                values.putNull("question_id");
            }
            values.put("question_number", i + 1);
            values.put("question_text_snapshot", question.getText());
            values.put("choice_a_snapshot", question.getChoices().get(0));
            values.put("choice_b_snapshot", question.getChoices().get(1));
            values.put("choice_c_snapshot", question.getChoices().get(2));
            values.put("choice_d_snapshot", question.getChoices().get(3));
            values.put("explanation_snapshot", question.getExplanation());
            AnswerChoice selected = answer.getSelectedChoice();
            if (selected == null) values.putNull("selected_answer");
            else values.put("selected_answer", selected.name());
            AnswerChoice correct = question.getCorrectChoice();
            values.put("correct_answer", correct.name());
            values.put("is_correct", selected != null && selected == correct ? 1 : 0);
            values.put("time_taken_seconds", answer.getTimeTakenSeconds());
            db.insertOrThrow("quiz_answers", null, values);
        }
    }

    private QuizSession readSession(Cursor cursor, boolean includeAnswers) {
        long id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
        String categoryId = cursor.getString(cursor.getColumnIndexOrThrow("category_id"));
        long startedAt = cursor.getLong(cursor.getColumnIndexOrThrow("started_at"));
        QuizResult result = new QuizResult(
                cursor.getInt(cursor.getColumnIndexOrThrow("total_questions")),
                cursor.getInt(cursor.getColumnIndexOrThrow("correct_answers")),
                cursor.getInt(cursor.getColumnIndexOrThrow("incorrect_answers")),
                cursor.getInt(cursor.getColumnIndexOrThrow("unanswered_questions")),
                cursor.getInt(cursor.getColumnIndexOrThrow("duration_seconds")));
        List<QuizAnswer> answers = includeAnswers
                ? readAnswers(id, categoryId) : new ArrayList<>();
        return new QuizSession("quiz-" + id, categoryId, startedAt, result, answers);
    }

    private List<QuizAnswer> readAnswers(long quizId, String categoryId) {
        List<QuizAnswer> answers = new ArrayList<>();
        try (Cursor cursor = helper.getReadableDatabase().rawQuery(
                "SELECT * FROM quiz_answers WHERE quiz_id=? ORDER BY question_number",
                new String[]{String.valueOf(quizId)})) {
            while (cursor.moveToNext()) {
                String questionId = cursor.getString(cursor.getColumnIndexOrThrow("question_id"));
                if (questionId == null) {
                    questionId = "historic-" + cursor.getLong(cursor.getColumnIndexOrThrow("id"));
                }
                List<String> choices = Arrays.asList(
                        cursor.getString(cursor.getColumnIndexOrThrow("choice_a_snapshot")),
                        cursor.getString(cursor.getColumnIndexOrThrow("choice_b_snapshot")),
                        cursor.getString(cursor.getColumnIndexOrThrow("choice_c_snapshot")),
                        cursor.getString(cursor.getColumnIndexOrThrow("choice_d_snapshot")));
                Question question = new Question(questionId, categoryId,
                        cursor.getString(cursor.getColumnIndexOrThrow("question_text_snapshot")),
                        choices,
                        AnswerChoice.valueOf(cursor.getString(cursor.getColumnIndexOrThrow("correct_answer"))),
                        cursor.getString(cursor.getColumnIndexOrThrow("explanation_snapshot")));
                String selected = cursor.getString(cursor.getColumnIndexOrThrow("selected_answer"));
                AnswerChoice selectedChoice = selected == null ? null : AnswerChoice.valueOf(selected);
                answers.add(new QuizAnswer(question, selectedChoice,
                        cursor.getInt(cursor.getColumnIndexOrThrow("time_taken_seconds"))));
            }
        }
        return answers;
    }

    private long parseId(String id) {
        if (id == null) return -1;
        String normalized = id.startsWith("quiz-") ? id.substring("quiz-".length()) : id;
        try {
            return Long.parseLong(normalized);
        } catch (NumberFormatException ignored) {
            return -1;
        }
    }
}
