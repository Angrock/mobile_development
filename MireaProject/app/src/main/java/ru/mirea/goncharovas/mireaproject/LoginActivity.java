package ru.mirea.goncharovas.mireaproject;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";
    private FirebaseAuth mAuth;

    private EditText editTextEmail, editTextPassword;
    private Button buttonSignIn, buttonRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();

        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPassword = findViewById(R.id.editTextPassword);
        buttonSignIn = findViewById(R.id.buttonSignIn);
        buttonRegister = findViewById(R.id.buttonRegister);

        buttonSignIn.setOnClickListener(v -> signIn());
        buttonRegister.setOnClickListener(v -> register());
    }

    @Override
    protected void onStart() {
        super.onStart();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            goToMain();
        }
    }

    private void signIn() {
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();

        if (!validate(email, password)) return;

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        Log.d(TAG, "signIn:success");
                        goToMain();
                    } else {
                        Log.w(TAG, "signIn:failure", task.getException());
                        Toast.makeText(LoginActivity.this,
                                "Ошибка входа: " + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void register() {
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();

        if (!validate(email, password)) return;

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        Log.d(TAG, "createAccount:success");
                        Toast.makeText(LoginActivity.this,
                                "Аккаунт создан", Toast.LENGTH_SHORT).show();
                        goToMain();
                    } else {
                        Log.w(TAG, "createAccount:failure", task.getException());
                        Toast.makeText(LoginActivity.this,
                                "Ошибка: " + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private boolean validate(String email, String password) {
        if (TextUtils.isEmpty(email)) {
            editTextEmail.setError("Введите email");
            return false;
        }
        if (TextUtils.isEmpty(password)) {
            editTextPassword.setError("Введите пароль");
            return false;
        }
        if (password.length() < 6) {
            editTextPassword.setError("Минимум 6 символов");
            return false;
        }
        return true;
    }

    private void goToMain() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}