package ru.mirea.goncharov.lesson6;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private EditText editTextGroup;
    private EditText editTextListNumber;
    private EditText editTextMovie;
    private Button buttonSave;

    private SharedPreferences sharedPreferences;
    private static final String PREFS_NAME = "MyPrefs";
    private static final String KEY_GROUP = "group";
    private static final String KEY_LIST_NUMBER = "listNumber";
    private static final String KEY_MOVIE = "movie";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextGroup = findViewById(R.id.editTextGroup);
        editTextListNumber = findViewById(R.id.editTextListNumber);
        editTextMovie = findViewById(R.id.editTextMovie);
        buttonSave = findViewById(R.id.buttonSave);

        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        loadData();

        buttonSave.setOnClickListener(v -> saveData());
    }

    private void saveData() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_GROUP, editTextGroup.getText().toString());
        editor.putString(KEY_LIST_NUMBER, editTextListNumber.getText().toString());
        editor.putString(KEY_MOVIE, editTextMovie.getText().toString());
        editor.apply();
    }

    private void loadData() {
        editTextGroup.setText(sharedPreferences.getString(KEY_GROUP, ""));
        editTextListNumber.setText(sharedPreferences.getString(KEY_LIST_NUMBER, ""));
        editTextMovie.setText(sharedPreferences.getString(KEY_MOVIE, ""));
    }
}