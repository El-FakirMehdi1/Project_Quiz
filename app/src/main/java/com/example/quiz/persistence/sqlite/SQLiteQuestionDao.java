package com.example.quiz.persistence.sqlite;

import android.content.ContentValues;
import android.database.Cursor;

import com.example.quiz.model.AnswerChoice;
import com.example.quiz.model.Question;
import com.example.quiz.persistence.dao.QuestionDao;
import com.example.quiz.persistence.database.SQLiteDatabaseHelper;

import java.util.ArrayList;
import java.util.List;

public final class SQLiteQuestionDao implements QuestionDao {
    private final SQLiteDatabaseHelper helper;

    public SQLiteQuestionDao(SQLiteDatabaseHelper helper) {
        this.helper = helper;
    }

    @Override
    public Question getById(String id) {
        try (Cursor cursor = helper.getReadableDatabase().rawQuery(
            "SELECT id, category_id, question_text, choice_a, choice_b, choice_c, choice_d, correct_answer, explanation FROM questions WHERE id=?",
                new String[]{id})) {
            return cursor.moveToFirst() ? readQuestion(cursor) : null;
        }
    }

    @Override
    public List<Question> getAll() {
        List<Question> questions = new ArrayList<>();
        try (Cursor cursor = helper.getReadableDatabase().rawQuery(
            "SELECT id, category_id, question_text, choice_a, choice_b, choice_c, choice_d, correct_answer, explanation FROM questions",
                null)) {
            while (cursor.moveToNext()) questions.add(readQuestion(cursor));
        }
        return questions;
    }

    @Override
    public long insert(Question question) {
        ContentValues values = questionValues(question);
        values.put("is_active", 1);
        values.put("created_at", System.currentTimeMillis());
        long id = helper.getWritableDatabase().insertOrThrow("questions", null, values);
        question.setId(String.valueOf(id));
        return id;
    }

    @Override
    public boolean update(Question question) {
        ContentValues values = questionValues(question);
        values.put("is_active", 1);
        int count = helper.getWritableDatabase().update("questions", values, "id=?", new String[]{question.getId()});
        return count > 0;
    }

    @Override
    public boolean deleteById(String id) {
        return helper.getWritableDatabase().delete("questions", "id=?", new String[]{id}) > 0;
    }

    private ContentValues questionValues(Question question) {
        ContentValues values = new ContentValues();
        values.put("category_id", question.getCategoryId());
        values.put("question_text", question.getText());
        values.put("choice_a", question.getChoices().get(0));
        values.put("choice_b", question.getChoices().get(1));
        values.put("choice_c", question.getChoices().get(2));
        values.put("choice_d", question.getChoices().get(3));
        values.put("correct_answer", question.getCorrectChoice().name());
        values.put("explanation", question.getExplanation());
        return values;
    }

    private Question readQuestion(Cursor cursor) {
        String id = String.valueOf(cursor.getLong(cursor.getColumnIndexOrThrow("id")));
        String categoryId = cursor.getString(cursor.getColumnIndexOrThrow("category_id"));
        String text = cursor.getString(cursor.getColumnIndexOrThrow("question_text"));
        List<String> choices = java.util.Arrays.asList(
                cursor.getString(cursor.getColumnIndexOrThrow("choice_a")),
                cursor.getString(cursor.getColumnIndexOrThrow("choice_b")),
                cursor.getString(cursor.getColumnIndexOrThrow("choice_c")),
                cursor.getString(cursor.getColumnIndexOrThrow("choice_d")));
        AnswerChoice correct = AnswerChoice.valueOf(cursor.getString(cursor.getColumnIndexOrThrow("correct_answer")));
        String explanation = cursor.getString(cursor.getColumnIndexOrThrow("explanation"));
        return new Question(id, categoryId, text, choices, correct, explanation);
    }
}
