package com.example.quiz.presentation.action;

import android.app.Activity;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import com.example.quiz.R;
import com.example.quiz.model.Choice;
import com.example.quiz.model.Field;
import com.example.quiz.model.Question;

import java.util.ArrayList;
import java.util.List;

public final class QuestionManagementAction {
    public interface SaveListener {
        void onSave(Question question);
    }

    private final Activity activity;

    public QuestionManagementAction(Activity activity) {
        this.activity = activity;
    }

    public void bind(List<Field> fields, SaveListener listener) {
        activity.setContentView(R.layout.activity_question_management);

        List<String> fieldNames = new ArrayList<>();
        for (Field field : fields) {
            fieldNames.add(field.getName());
        }

        Spinner fieldSpinner = activity.findViewById(R.id.categorySpinner);
        fieldSpinner.setAdapter(new ArrayAdapter<>(activity,
                android.R.layout.simple_spinner_dropdown_item, fieldNames));

        Spinner correctSpinner = activity.findViewById(R.id.correctChoiceSpinner);
        correctSpinner.setAdapter(new ArrayAdapter<>(activity,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"A", "B", "C", "D"}));

        activity.findViewById(R.id.saveQuestionButton).setOnClickListener(v -> {
            int fieldPosition = fieldSpinner.getSelectedItemPosition();
            if (fieldPosition < 0 || fieldPosition >= fields.size()) {
                Toast.makeText(activity, "Sélectionnez un domaine",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            String text = value(R.id.questionTextInput);
            List<String> choiceTexts = new ArrayList<>();
            choiceTexts.add(value(R.id.choiceAInput));
            choiceTexts.add(value(R.id.choiceBInput));
            choiceTexts.add(value(R.id.choiceCInput));
            choiceTexts.add(value(R.id.choiceDInput));
            String explanation = value(R.id.explanationInput);

            if (!validateValues(choiceTexts)
                    || text.isEmpty() || explanation.isEmpty()) {
                Toast.makeText(activity, "Tous les champs sont obligatoires",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            Question question = createQuestion(fields.get(fieldPosition),
                    text, choiceTexts,
                    correctSpinner.getSelectedItemPosition(), explanation);
            if (question != null && listener != null) {
                listener.onSave(question);
            }
        });
    }

    public boolean validateValues(List<String> values) {
        if (values == null) return false;
        for (String value : values) {
            if (value == null || value.trim().isEmpty()) return false;
        }
        return true;
    }

    public Question createQuestion(Field field, String text,
                                   List<String> choiceTexts,
                                   int correctIndex,
                                   String explanation) {
        if (!validateValues(choiceTexts)
                || correctIndex < 0 || correctIndex >= choiceTexts.size()) {
            return null;
        }

        Question question = new Question();
        question.setId("question-" + System.currentTimeMillis());
        question.setEnonce(text.trim());
        question.setField(field);

        List<Choice> choices = new ArrayList<>();
        for (int i = 0; i < choiceTexts.size(); i++) {
            Choice choice = new Choice();
            choice.setId("choice-" + i + "-" + System.currentTimeMillis());
            choice.setReponse(choiceTexts.get(i).trim());
            choice.setCorrect(i == correctIndex);
            choice.setExplanation(explanation);
            choice.setQuestion(question);
            choices.add(choice);
        }
        question.setChoices(choices);
        return question;
    }

    private String value(int viewId) {
        return ((EditText) activity.findViewById(viewId))
                .getText().toString().trim();
    }
}
