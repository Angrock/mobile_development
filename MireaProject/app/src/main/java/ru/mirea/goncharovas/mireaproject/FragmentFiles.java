package ru.mirea.goncharovas.mireaproject;

import android.app.AlertDialog;
import android.content.Context;
import android.os.Bundle;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

public class FragmentFiles extends Fragment {

    private EditText editTextInput, editTextOutput;
    private Button buttonEncrypt, buttonSave, buttonLoad;
    private TextView textViewFileInfo;
    private FloatingActionButton fabCreateFile;
    private String currentFileName = "encrypted_note.txt";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_files, container, false);

        editTextInput = view.findViewById(R.id.editTextInput);
        editTextOutput = view.findViewById(R.id.editTextOutput);
        buttonEncrypt = view.findViewById(R.id.buttonEncrypt);
        buttonSave = view.findViewById(R.id.buttonSaveToFile);
        buttonLoad = view.findViewById(R.id.buttonLoadFromFile);
        textViewFileInfo = view.findViewById(R.id.textViewFileInfo);
        fabCreateFile = view.findViewById(R.id.fabCreateFile);

        buttonEncrypt.setOnClickListener(v -> {
            String input = editTextInput.getText().toString();
            if (input.isEmpty()) {
                Toast.makeText(getContext(), "Введите текст", Toast.LENGTH_SHORT).show();
                return;
            }
            String encoded = Base64.encodeToString(input.getBytes(), Base64.DEFAULT);
            editTextOutput.setText(encoded);
        });

        buttonSave.setOnClickListener(v -> {
            String data = editTextOutput.getText().toString();
            if (data.isEmpty()) {
                Toast.makeText(getContext(), "Нет данных для сохранения", Toast.LENGTH_SHORT).show();
                return;
            }
            try (FileOutputStream fos = requireActivity().openFileOutput(currentFileName, Context.MODE_PRIVATE)) {
                fos.write(data.getBytes());
                Toast.makeText(getContext(), "Сохранено в " + currentFileName, Toast.LENGTH_SHORT).show();
            } catch (IOException e) {
                Toast.makeText(getContext(), "Ошибка: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        buttonLoad.setOnClickListener(v -> {
            try (FileInputStream fis = requireActivity().openFileInput(currentFileName)) {
                byte[] bytes = new byte[fis.available()];
                fis.read(bytes);
                String content = new String(bytes);
                editTextOutput.setText(content);
                textViewFileInfo.setText("Загружен: " + currentFileName);
                Toast.makeText(getContext(), "Загружено из " + currentFileName, Toast.LENGTH_SHORT).show();
            } catch (IOException e) {
                Toast.makeText(getContext(), "Файл не найден", Toast.LENGTH_SHORT).show();
            }
        });

        fabCreateFile.setOnClickListener(v -> showCreateFileDialog());

        return view;
    }

    private void showCreateFileDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_create_file, null);
        EditText editFileName = dialogView.findViewById(R.id.editTextFileName);
        EditText editContent = dialogView.findViewById(R.id.editTextFileContent);

        builder.setTitle("Создать новый файл")
                .setView(dialogView)
                .setPositiveButton("Создать", (dialog, which) -> {
                    String name = editFileName.getText().toString().trim();
                    String content = editContent.getText().toString().trim();

                    if (name.isEmpty()) {
                        Toast.makeText(getContext(), "Введите имя файла", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (!name.endsWith(".txt")) name += ".txt";

                    try (FileOutputStream fos = requireActivity().openFileOutput(name, Context.MODE_PRIVATE)) {
                        fos.write(content.getBytes());
                        currentFileName = name;
                        editTextOutput.setText(content);
                        textViewFileInfo.setText("Создан: " + name);
                        Toast.makeText(getContext(), "Файл создан: " + name, Toast.LENGTH_SHORT).show();
                    } catch (IOException e) {
                        Toast.makeText(getContext(), "Ошибка: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Отмена", null)
                .show();
    }
}