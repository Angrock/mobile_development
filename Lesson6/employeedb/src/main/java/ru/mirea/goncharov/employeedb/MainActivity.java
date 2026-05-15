package ru.mirea.goncharov.employeedb;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "EmployeeDB";

    private EditText editTextName;
    private EditText editTextPower;
    private EditText editTextLevel;
    private Button buttonAdd;
    private Button buttonShowAll;
    private TextView textViewResult;

    private SuperheroDao superheroDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextName = findViewById(R.id.editTextName);
        editTextPower = findViewById(R.id.editTextPower);
        editTextLevel = findViewById(R.id.editTextLevel);
        buttonAdd = findViewById(R.id.buttonAdd);
        buttonShowAll = findViewById(R.id.buttonShowAll);
        textViewResult = findViewById(R.id.textViewResult);

        AppDatabase db = App.getInstance().getDatabase();
        superheroDao = db.superheroDao();

        buttonAdd.setOnClickListener(v -> addSuperhero());
        buttonShowAll.setOnClickListener(v -> showAllSuperheroes());
    }

    private void addSuperhero() {
        String name = editTextName.getText().toString().trim();
        String power = editTextPower.getText().toString().trim();
        String levelStr = editTextLevel.getText().toString().trim();

        if (name.isEmpty() || power.isEmpty() || levelStr.isEmpty()) {
            Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }

        int level = Integer.parseInt(levelStr);

        Superhero superhero = new Superhero();
        superhero.name = name;
        superhero.superpower = power;
        superhero.powerLevel = level;

        superheroDao.insert(superhero);

        Log.d(TAG, "Добавлен герой: " + name + " | " + power + " | " + level);
        Toast.makeText(this, "Герой добавлен: " + name, Toast.LENGTH_SHORT).show();

        editTextName.setText("");
        editTextPower.setText("");
        editTextLevel.setText("");
    }

    private void showAllSuperheroes() {
        List<Superhero> heroes = superheroDao.getAll();

        if (heroes.isEmpty()) {
            textViewResult.setText("Список героев пуст");
            return;
        }

        StringBuilder sb = new StringBuilder();
        for (Superhero hero : heroes) {
            sb.append("ID: ").append(hero.id)
                    .append("\nИмя: ").append(hero.name)
                    .append("\nСуперсила: ").append(hero.superpower)
                    .append("\nУровень силы: ").append(hero.powerLevel)
                    .append("\n\n");
        }

        textViewResult.setText(sb.toString());
        Log.d(TAG, "Всего героев: " + heroes.size());
    }
}