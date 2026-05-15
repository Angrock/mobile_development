package ru.mirea.goncharov.securesharedpreferences;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKeys;
import java.io.IOException;
import java.security.GeneralSecurityException;

public class MainActivity extends AppCompatActivity {

    private TextView textViewPoetName;
    private ImageView imageViewPoet;

    private SharedPreferences secureSharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        textViewPoetName = findViewById(R.id.textViewPoetName);
        imageViewPoet = findViewById(R.id.imageViewPoet);

        try {
            String mainKeyAlias = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC);

            secureSharedPreferences = EncryptedSharedPreferences.create(
                    "secret_shared_prefs",
                    mainKeyAlias,
                    getBaseContext(),
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );

            String savedPoet = secureSharedPreferences.getString("secure", "Александр Сергеевич Пушкин");

            if (!secureSharedPreferences.contains("secure")) {
                secureSharedPreferences.edit().putString("secure", "Алексей Румянцев").apply();
            }

            textViewPoetName.setText(savedPoet);
            imageViewPoet.setImageResource(R.drawable.poet);

        } catch (GeneralSecurityException | IOException e) {
            e.printStackTrace();
        }
    }
}