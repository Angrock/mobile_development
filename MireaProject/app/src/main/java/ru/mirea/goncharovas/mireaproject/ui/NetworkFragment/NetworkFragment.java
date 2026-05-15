package ru.mirea.goncharovas.mireaproject.ui.NetworkFragment;

import android.os.AsyncTask;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import ru.mirea.goncharovas.mireaproject.R;

public class NetworkFragment extends Fragment {

    private Button buttonLoadRates;
    private TextView textViewRates;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_network, container, false);

        buttonLoadRates = view.findViewById(R.id.buttonLoadRates);
        textViewRates = view.findViewById(R.id.textViewRates);

        buttonLoadRates.setOnClickListener(v -> new LoadRatesTask().execute());

        return view;
    }

    private class LoadRatesTask extends AsyncTask<Void, Void, String> {

        @Override
        protected String doInBackground(Void... voids) {
            try {
                // Используем открытый API ЦБ РФ
                URL url = new URL("https://www.cbr-xml-daily.ru/daily_json.js");
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(connection.getInputStream(), "windows-1251"));
                StringBuilder result = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    result.append(line);
                }
                reader.close();
                connection.disconnect();

                JSONObject json = new JSONObject(result.toString());
                JSONObject valute = json.getJSONObject("Valute");

                String[] currencies = {"USD", "EUR", "CNY"};
                StringBuilder sb = new StringBuilder();
                sb.append("Дата: ").append(json.getString("Date")).append("\n\n");

                for (String code : currencies) {
                    JSONObject currency = valute.getJSONObject(code);
                    sb.append(currency.getString("Name"))
                            .append(" (").append(currency.getString("CharCode")).append(")")
                            .append("\nКурс: ").append(currency.getDouble("Value"))
                            .append(" ₽\n\n");
                }

                return sb.toString();

            } catch (Exception e) {
                return "Ошибка: " + e.getMessage();
            }
        }

        @Override
        protected void onPostExecute(String result) {
            textViewRates.setText(result);
        }
    }
}