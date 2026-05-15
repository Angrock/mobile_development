package ru.mirea.goncharovas.mireaproject;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class FragmentProfile extends Fragment {

    private EditText editTextName, editTextAge, editTextCity;
    private Button buttonSave, buttonLoad, buttonClear;
    private SharedPreferences sharedPreferences;
    private static final String PREFS_NAME = "ProfilePrefs";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        editTextName = view.findViewById(R.id.editTextName);
        editTextAge = view.findViewById(R.id.editTextAge);
        editTextCity = view.findViewById(R.id.editTextCity);
        buttonSave = view.findViewById(R.id.buttonSaveProfile);
        buttonLoad = view.findViewById(R.id.buttonLoadProfile);
        buttonClear = view.findViewById(R.id.buttonClearProfile);

        sharedPreferences = requireActivity().getSharedPreferences(PREFS_NAME, 0);

        buttonSave.setOnClickListener(v -> {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString("name", editTextName.getText().toString());
            editor.putString("age", editTextAge.getText().toString());
            editor.putString("city", editTextCity.getText().toString());
            editor.apply();
            Toast.makeText(getContext(), "Профиль сохранён", Toast.LENGTH_SHORT).show();
        });

        buttonLoad.setOnClickListener(v -> {
            editTextName.setText(sharedPreferences.getString("name", ""));
            editTextAge.setText(sharedPreferences.getString("age", ""));
            editTextCity.setText(sharedPreferences.getString("city", ""));
            Toast.makeText(getContext(), "Профиль загружен", Toast.LENGTH_SHORT).show();
        });

        buttonClear.setOnClickListener(v -> {
            sharedPreferences.edit().clear().apply();
            editTextName.setText("");
            editTextAge.setText("");
            editTextCity.setText("");
            Toast.makeText(getContext(), "Профиль очищен", Toast.LENGTH_SHORT).show();
        });

        return view;
    }
}