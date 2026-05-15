package ru.mirea.goncharov.httpurlconnection;

import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "HttpURLConnection";

    private Button buttonGetData;
    private TextView textViewIP, textViewCity, textViewRegion, textViewCountry, textViewCoordinates, textViewWeather;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        buttonGetData = findViewById(R.id.buttonGetData);
        textViewIP = findViewById(R.id.textViewIP);
        textViewCity = findViewById(R.id.textViewCity);
        textViewRegion = findViewById(R.id.textViewRegion);
        textViewCountry = findViewById(R.id.textViewCountry);
        textViewCoordinates = findViewById(R.id.textViewCoordinates);
        textViewWeather = findViewById(R.id.textViewWeather);

        buttonGetData.setOnClickListener(v -> {
            ConnectivityManager cm = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
            NetworkInfo networkInfo = cm.getActiveNetworkInfo();
            if (networkInfo != null && networkInfo.isConnected()) {
                new GetDataTask().execute();
            } else {
                Toast.makeText(this, "Нет подключения к интернету", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private class GetDataTask extends AsyncTask<Void, Void, JSONObject> {

        private String errorMessage = null;

        @Override
        protected JSONObject doInBackground(Void... voids) {
            try {
                // Шаг 1: получаем IP и геоданные через ip-api.com
                String geoUrl = "http://ip-api.com/json/?lang=ru";
                String geoResponse = downloadUrl(geoUrl);
                Log.d(TAG, "Geo response: " + geoResponse);

                JSONObject geoJson = new JSONObject(geoResponse);
                return geoJson;

            } catch (Exception e) {
                Log.e(TAG, "Error: " + e.getMessage());
                errorMessage = e.getMessage();
                return null;
            }
        }

        @Override
        protected void onPostExecute(JSONObject geoJson) {
            if (geoJson != null) {
                try {
                    String ip = geoJson.optString("query", "—");
                    String city = geoJson.optString("city", "—");
                    String region = geoJson.optString("regionName", "—");
                    String country = geoJson.optString("country", "—");
                    double lat = geoJson.optDouble("lat", 0);
                    double lon = geoJson.optDouble("lon", 0);

                    textViewIP.setText("IP: " + ip);
                    textViewCity.setText("Город: " + city);
                    textViewRegion.setText("Регион: " + region);
                    textViewCountry.setText("Страна: " + country);
                    textViewCoordinates.setText("Координаты: " + lat + ", " + lon);

                    // Шаг 2: запрашиваем погоду
                    new GetWeatherTask().execute(lat, lon);

                } catch (Exception e) {
                    Log.e(TAG, "Parse error: " + e.getMessage());
                }
            } else {
                Toast.makeText(MainActivity.this, "Ошибка: " + errorMessage, Toast.LENGTH_SHORT).show();
            }
        }
    }

    private class GetWeatherTask extends AsyncTask<Double, Void, String> {

        @Override
        protected String doInBackground(Double... coords) {
            try {
                double lat = coords[0];
                double lon = coords[1];

                String weatherUrl = "https://api.open-meteo.com/v1/forecast?latitude=" + lat +
                        "&longitude=" + lon + "&current_weather=true";
                Log.d(TAG, "Weather URL: " + weatherUrl);

                String weatherResponse = downloadUrl(weatherUrl);
                Log.d(TAG, "Weather response: " + weatherResponse);

                JSONObject weatherJson = new JSONObject(weatherResponse);
                JSONObject currentWeather = weatherJson.getJSONObject("current_weather");

                double temp = currentWeather.getDouble("temperature");
                double windSpeed = currentWeather.getDouble("windspeed");
                int windDir = currentWeather.getInt("winddirection");
                int weatherCode = currentWeather.getInt("weathercode");

                String weatherDesc = getWeatherDescription(weatherCode);

                return "Температура: " + temp + "°C\n" +
                        "Ветер: " + windSpeed + " км/ч, направление " + windDir + "°\n" +
                        "Погода: " + weatherDesc;

            } catch (Exception e) {
                Log.e(TAG, "Weather error: " + e.getMessage());
                return "Не удалось загрузить погоду";
            }
        }

        @Override
        protected void onPostExecute(String weather) {
            textViewWeather.setText(weather);
        }
    }

    private String downloadUrl(String urlString) throws Exception {
        URL url = new URL(urlString);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(10000);
        connection.setReadTimeout(10000);

        BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
        StringBuilder result = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            result.append(line);
        }
        reader.close();
        connection.disconnect();

        return result.toString();
    }

    private String getWeatherDescription(int code) {
        switch (code) {
            case 0: return "Ясно";
            case 1: case 2: case 3: return "Переменная облачность";
            case 45: case 48: return "Туман";
            case 51: case 53: case 55: return "Морось";
            case 61: case 63: case 65: return "Дождь";
            case 71: case 73: case 75: return "Снег";
            case 80: case 81: case 82: return "Ливень";
            case 95: case 96: case 99: return "Гроза";
            default: return "Код: " + code;
        }
    }
}