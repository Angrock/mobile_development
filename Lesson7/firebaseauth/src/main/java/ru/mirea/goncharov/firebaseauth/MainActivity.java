package ru.mirea.goncharov.firebaseauth;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import java.util.Objects;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "FirebaseAuth";

    private FirebaseAuth mAuth;

    private EditText editTextEmail, editTextPassword;
    private LinearLayout emailPasswordFields, emailPasswordButtons, signedInButtons;
    private Button buttonSignIn, buttonCreateAccount, buttonVerifyEmail, buttonSignOut;
    private TextView statusTextView, detailTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPassword = findViewById(R.id.editTextPassword);
        emailPasswordFields = findViewById(R.id.emailPasswordFields);
        emailPasswordButtons = findViewById(R.id.emailPasswordButtons);
        signedInButtons = findViewById(R.id.signedInButtons);
        buttonSignIn = findViewById(R.id.buttonSignIn);
        buttonCreateAccount = findViewById(R.id.buttonCreateAccount);
        buttonVerifyEmail = findViewById(R.id.buttonVerifyEmail);
        buttonSignOut = findViewById(R.id.buttonSignOut);
        statusTextView = findViewById(R.id.statusTextView);
        detailTextView = findViewById(R.id.detailTextView);

        mAuth = FirebaseAuth.getInstance();

        buttonSignIn.setOnClickListener(v -> signIn());
        buttonCreateAccount.setOnClickListener(v -> createAccount());
        buttonVerifyEmail.setOnClickListener(v -> sendEmailVerification());
        buttonSignOut.setOnClickListener(v -> signOut());
    }

    @Override
    protected void onStart() {
        super.onStart();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        updateUI(currentUser);
    }

    private void updateUI(FirebaseUser user) {
        if (user != null) {
            statusTextView.setText(getString(R.string.emailpassword_status_fmt,
                    user.getEmail(), user.isEmailVerified()));
            detailTextView.setText(getString(R.string.firebase_status_fmt, user.getUid()));

            emailPasswordFields.setVisibility(View.GONE);
            emailPasswordButtons.setVisibility(View.GONE);
            signedInButtons.setVisibility(View.VISIBLE);
            buttonVerifyEmail.setEnabled(!user.isEmailVerified());
        } else {
            statusTextView.setText(R.string.signed_out);
            detailTextView.setText(null);

            emailPasswordFields.setVisibility(View.VISIBLE);
            emailPasswordButtons.setVisibility(View.VISIBLE);
            signedInButtons.setVisibility(View.GONE);
        }
    }

    private boolean validateForm() {
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            editTextEmail.setError("Введите email");
            return false;
        }
        if (TextUtils.isEmpty(password)) {
            editTextPassword.setError("Введите пароль");
            return false;
        }
        if (password.length() < 6) {
            editTextPassword.setError("Пароль должен быть не менее 6 символов");
            return false;
        }
        return true;
    }

    private void createAccount() {
        if (!validateForm()) return;

        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        Log.d(TAG, "createUserWithEmail:success");
                        FirebaseUser user = mAuth.getCurrentUser();
                        updateUI(user);
                        Toast.makeText(MainActivity.this, "Аккаунт создан",
                                Toast.LENGTH_SHORT).show();
                    } else {
                        Log.w(TAG, "createUserWithEmail:failure", task.getException());
                        Toast.makeText(MainActivity.this, "Ошибка: " +
                                task.getException().getMessage(), Toast.LENGTH_LONG).show();
                        updateUI(null);
                    }
                });
    }

    private void signIn() {
        if (!validateForm()) return;

        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        Log.d(TAG, "signInWithEmail:success");
                        FirebaseUser user = mAuth.getCurrentUser();
                        updateUI(user);
                        Toast.makeText(MainActivity.this, "Вход выполнен",
                                Toast.LENGTH_SHORT).show();
                    } else {
                        Log.w(TAG, "signInWithEmail:failure", task.getException());
                        Toast.makeText(MainActivity.this, "Ошибка входа: " +
                                task.getException().getMessage(), Toast.LENGTH_LONG).show();
                        updateUI(null);
                    }
                });
    }

    private void signOut() {
        mAuth.signOut();
        updateUI(null);
        Toast.makeText(this, "Выход выполнен", Toast.LENGTH_SHORT).show();
    }

    private void sendEmailVerification() {
        buttonVerifyEmail.setEnabled(false);

        FirebaseUser user = mAuth.getCurrentUser();
        Objects.requireNonNull(user).sendEmailVerification()
                .addOnCompleteListener(task -> {
                    buttonVerifyEmail.setEnabled(true);
                    if (task.isSuccessful()) {
                        Toast.makeText(MainActivity.this,
                                "Письмо отправлено на " + user.getEmail(),
                                Toast.LENGTH_SHORT).show();
                    } else {
                        Log.e(TAG, "sendEmailVerification", task.getException());
                        Toast.makeText(MainActivity.this,
                                "Не удалось отправить письмо",
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }
}