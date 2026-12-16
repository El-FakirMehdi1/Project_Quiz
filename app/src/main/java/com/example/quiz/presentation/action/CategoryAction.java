package com.example.quiz.presentation.action;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;

import com.example.quiz.R;
import com.example.quiz.model.Field;

import java.util.List;

public final class CategoryAction {
    public interface FieldSelectedListener {
        void onFieldSelected(Field field);
    }

    private final Activity activity;

    public CategoryAction(Activity activity) {
        this.activity = activity;
    }

    public void drawFields(List<Field> fields,
                           FieldSelectedListener listener) {
        activity.setContentView(R.layout.activity_category);

        LinearLayout container
                = activity.findViewById(R.id.fieldsContainer);
        container.removeAllViews();

        LayoutInflater inflater = LayoutInflater.from(activity);
        for (Field field : fields) {
            View itemView = inflater.inflate(R.layout.item_field,
                    container, false);

            com.google.android.material.button.MaterialButton fieldButton
                    = itemView.findViewById(R.id.fieldButton);
            fieldButton.setText(getFieldName(field));
            fieldButton.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onFieldSelected(field);
                }
            });

            container.addView(itemView);
        }
    }

    public String getFieldName(Field field) {
        if (field == null || field.getName() == null) {
            return "";
        }
        return field.getName();
    }
}
