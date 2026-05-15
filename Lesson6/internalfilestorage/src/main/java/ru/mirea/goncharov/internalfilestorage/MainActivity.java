package ru.mirea.goncharov.internalfilestorage;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

public class MainActivity extends AppCompatActivity {

    private static final String LOG_TAG = MainActivity.class.getSimpleName();
    private String fileName = "history_date.txt";

    private EditText editTextDate;
    private EditText editTextDescription;
    private Button buttonSave;
    private TextView textViewData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextDate = findViewById(R.id.editTextDate);
        editTextDescription = findViewById(R.id.editTextDescription);
        buttonSave = findViewById(R.id.buttonSave);
        textViewData = findViewById(R.id.textViewData);

        // Загружаем данные при старте
        loadFromFile();

        buttonSave.setOnClickListener(v -> {
            String date = editTextDate.getText().toString();
            String description = editTextDescription.getText().toString();

            if (date.isEmpty() || description.isEmpty()) {
                Toast.makeText(this, "Заполните оба поля", Toast.LENGTH_SHORT).show();
                return;
            }

            String data = "Дата: " + date + "\nОписание: " + description;
            writeToFile(data);
            loadFromFile();
        });
    }

    private void writeToFile(String data) {
        FileOutputStream outputStream = null;
        try {
            outputStream = openFileOutput(fileName, Context.MODE_PRIVATE);
            outputStream.write(data.getBytes());
            outputStream.flush();
            Toast.makeText(this, "Данные сохранены", Toast.LENGTH_SHORT).show();
            Log.d(LOG_TAG, "Записано в файл: " + data);
        } catch (Exception e) {
            Log.e(LOG_TAG, "Ошибка записи", e);
            Toast.makeText(this, "Ошибка: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        } finally {
            try {
                if (outputStream != null) {
                    outputStream.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void loadFromFile() {
        FileInputStream fin = null;
        try {
            fin = openFileInput(fileName);
            byte[] bytes = new byte[fin.available()];
            fin.read(bytes);
            String text = new String(bytes);
            textViewData.setText(text);
            Log.d(LOG_TAG, "Прочитано из файла: " + text);
        } catch (IOException ex) {
            Log.d(LOG_TAG, "Файл ещё не создан");
            textViewData.setText("Файл пока не создан");
        } finally {
            try {
                if (fin != null) {
                    fin.close();
                }
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }

    public String getTextFromFile() {
        FileInputStream fin = null;
        try {
            fin = openFileInput(fileName);
            byte[] bytes = new byte[fin.available()];
            fin.read(bytes);
            return new String(bytes);
        } catch (IOException ex) {
            return "Файл не найден";
        } finally {
            try {
                if (fin != null)
                    fin.close();
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }
}