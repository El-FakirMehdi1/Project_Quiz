package com.example.quiz.persistence.sqlite;

import android.content.ContentValues;
import android.database.Cursor;

import com.example.quiz.model.Category;
import com.example.quiz.persistence.dao.CategoryDao;
import com.example.quiz.persistence.database.SQLiteDatabaseHelper;

import java.util.ArrayList;
import java.util.List;

public final class SQLiteCategoryDao implements CategoryDao {
    private final SQLiteDatabaseHelper helper;

    public SQLiteCategoryDao(SQLiteDatabaseHelper helper) {
        this.helper = helper;
    }

    @Override
    public boolean insert(Category category) {
        return helper.getWritableDatabase().insert("categories", null, categoryValues(category)) != -1;
    }

    @Override
    public Category getById(String id) {
        try (Cursor cursor = helper.getReadableDatabase().query(
                "categories", new String[]{"id", "name"}, "id=?", new String[]{id},
                null, null, null)) {
            return cursor.moveToFirst() ? readCategory(cursor) : null;
        }
    }

    @Override
    public List<Category> getAll() {
        List<Category> categories = new ArrayList<>();
        try (Cursor cursor = helper.getReadableDatabase().query(
                "categories", new String[]{"id", "name"}, null, null, null, null, "name ASC")) {
            while (cursor.moveToNext()) categories.add(readCategory(cursor));
        }
        return categories;
    }

    @Override
    public boolean update(Category category) {
        return helper.getWritableDatabase().update("categories", categoryValues(category),
                "id=?", new String[]{category.getId()}) > 0;
    }

    @Override
    public boolean deleteById(String id) {
        return helper.getWritableDatabase().delete("categories", "id=?", new String[]{id}) > 0;
    }

    private ContentValues categoryValues(Category category) {
        ContentValues values = new ContentValues();
        values.put("id", category.getId());
        values.put("name", category.getName());
        return values;
    }

    private Category readCategory(Cursor cursor) {
        return new Category(cursor.getString(cursor.getColumnIndexOrThrow("id")),
                cursor.getString(cursor.getColumnIndexOrThrow("name")));
    }
}
