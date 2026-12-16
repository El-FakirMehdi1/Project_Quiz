package com.example.quiz.persistence.sqlite;

import android.content.ContentValues;
import android.database.Cursor;

import com.example.quiz.model.AnswerChoice;
import com.example.quiz.model.Question;
import com.example.quiz.model.QuizAnswer;
import com.example.quiz.persistence.dao.QuizAnswerDao;
import com.example.quiz.persistence.database.SQLiteDatabaseHelper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class SQLiteQuizAnswerDao implements QuizAnswerDao {
    private final SQLiteDatabaseHelper helper;

    public SQLiteQuizAnswerDao(SQLiteDatabaseHelper helper) {
        this.helper = helper;
    }

    @Override
    public boolean insert(long quizId, int questionNumber, QuizAnswer answer) {
        ContentValues values = answerValues(quizId, questionNumber, answer);
        return helper.getWritableDatabase().insert("quiz_answers", null, values) != -1;
    }

    @Override
    public QuizAnswer getById(long quizId, int questionNumber) {
        String sql = answerSelect() + " WHERE qa.quiz_id=? AND qa.question_number=?";
        try (Cursor cursor = helper.getReadableDatabase().rawQuery(sql,
                new String[]{String.valueOf(quizId), String.valueOf(questionNumber)})) {
            return cursor.moveToFirst() ? readAnswer(cursor) : null;
        }
    }

    @Override
    public List<QuizAnswer> getAllByQuizId(long quizId) {
        List<QuizAnswer> answers = new ArrayList<>();
        String sql = answerSelect() + " WHERE qa.quiz_id=? ORDER BY qa.question_number";
        try (Cursor cursor = helper.getReadableDatabase().rawQuery(sql,
                new String[]{String.valueOf(quizId)})) {
            while (cursor.moveToNext()) answers.add(readAnswer(cursor));
        }
        return answers;
    }

    @Override
    public boolean update(long quizId, int questionNumber, QuizAnswer answer) {
        return helper.getWritableDatabase().update("quiz_answers",
                answerValues(quizId, questionNumber, answer),
                "quiz_id=? AND question_number=?",
                new String[]{String.valueOf(quizId), String.valueOf(questionNumber)}) > 0;
    }

    @Override
    public boolean deleteById(long quizId, int questionNumber) {
        return helper.getWritableDatabase().delete("quiz_answers",
                "quiz_id=? AND question_number=?",
                new String[]{String.valueOf(quizId), String.valueOf(questionNumber)}) > 0;
    }

    private ContentValues answerValues(long quizId, int questionNumber, QuizAnswer answer) {
        Question question = answer.getQuestionSnapshot();
        ContentValues values = new ContentValues();
        values.put("quiz_id", quizId);
        try {
            values.put("question_id", Long.parseLong(question.getId()));
        } catch (NumberFormatException | NullPointerException ignored) {
            values.putNull("question_id");
        }
        values.put("question_number", questionNumber);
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
        return values;
    }

    private String answerSelect() {
        return "SELECT qa.*, q.category_id FROM quiz_answers qa "
                + "JOIN quizzes q ON q.id=qa.quiz_id";
    }

    private QuizAnswer readAnswer(Cursor cursor) {
        String questionId = cursor.getString(cursor.getColumnIndexOrThrow("question_id"));
        if (questionId == null) {
            questionId = "historic-" + cursor.getLong(cursor.getColumnIndexOrThrow("id"));
        }
        List<String> choices = Arrays.asList(
                cursor.getString(cursor.getColumnIndexOrThrow("choice_a_snapshot")),
                cursor.getString(cursor.getColumnIndexOrThrow("choice_b_snapshot")),
                cursor.getString(cursor.getColumnIndexOrThrow("choice_c_snapshot")),
                cursor.getString(cursor.getColumnIndexOrThrow("choice_d_snapshot")));
        Question question = new Question(questionId,
                cursor.getString(cursor.getColumnIndexOrThrow("category_id")),
                cursor.getString(cursor.getColumnIndexOrThrow("question_text_snapshot")),
                choices,
                AnswerChoice.valueOf(cursor.getString(cursor.getColumnIndexOrThrow("correct_answer"))),
                cursor.getString(cursor.getColumnIndexOrThrow("explanation_snapshot")));
        String selected = cursor.getString(cursor.getColumnIndexOrThrow("selected_answer"));
        AnswerChoice selectedChoice = selected == null ? null : AnswerChoice.valueOf(selected);
        return new QuizAnswer(question, selectedChoice,
                cursor.getInt(cursor.getColumnIndexOrThrow("time_taken_seconds")));
    }
}
