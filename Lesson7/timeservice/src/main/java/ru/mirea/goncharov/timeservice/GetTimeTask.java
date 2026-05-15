package ru.mirea.goncharov.timeservice;

import android.os.AsyncTask;
import android.util.Log;
import java.io.BufferedReader;
import java.net.Socket;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class GetTimeTask extends AsyncTask<Void, Void, String[]> {

    private static final String TAG = "GetTimeTask";
    private static final String TIME_SERVER = "time.nist.gov";
    private static final int TIME_PORT = 13;

    private TimeCallback callback;

    public interface TimeCallback {
        void onTimeReceived(String timeStr, String dateStr);
        void onError(String error);
    }

    public GetTimeTask(TimeCallback callback) {
        this.callback = callback;
    }

    @Override
    protected String[] doInBackground(Void... voids) {
        StringBuilder result = new StringBuilder();
        try {
            Socket socket = new Socket(TIME_SERVER, TIME_PORT);
            BufferedReader reader = SocketUtils.getReader(socket);

            String line;
            while ((line = reader.readLine()) != null) {
                result.append(line).append("\n");
            }

            reader.close();
            socket.close();

            Log.d(TAG, "Full received:\n" + result.toString());

            String[] lines = result.toString().split("\n");

            // Ищем строку, содержащую "UTC(NIST)"
            String dataLine = null;
            for (String l : lines) {
                Log.d(TAG, "Line: '" + l + "'");
                if (l.contains("UTC(NIST)")) {
                    dataLine = l.trim();
                    break;
                }
            }

            if (dataLine == null && lines.length >= 2) {
                // Если не нашли по маркеру, берём вторую строку (первая обычно пустая)
                dataLine = lines[1].trim();
            }

            if (dataLine != null && !dataLine.isEmpty()) {
                Log.d(TAG, "Data line: " + dataLine);

                // Убираем лишние пробелы
                String cleaned = dataLine.replaceAll("\\s+", " ");
                String[] parts = cleaned.split(" ");

                Log.d(TAG, "Parts: " + parts.length);

                if (parts.length >= 3) {
                    String utcDate = parts[1];  // 26-05-11
                    String utcTime = parts[2];  // 16:02:41

                    Log.d(TAG, "Date=" + utcDate + ", Time=" + utcTime);

                    SimpleDateFormat sdf = new SimpleDateFormat("yy-MM-dd HH:mm:ss", Locale.US);
                    sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
                    Date date = sdf.parse(utcDate + " " + utcTime);

                    Calendar calendar = Calendar.getInstance();
                    calendar.setTime(date);
                    calendar.add(Calendar.HOUR_OF_DAY, 3);  // Москва = UTC+3

                    SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy", new Locale("ru"));
                    SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss", new Locale("ru"));

                    String dateResult = "Дата: " + dateFormat.format(calendar.getTime());
                    String timeResult = "Время: " + timeFormat.format(calendar.getTime()) + " (МСК)";

                    Log.d(TAG, dateResult + " | " + timeResult);
                    return new String[]{dateResult, timeResult};
                }
            }

        } catch (Exception e) {
            Log.e(TAG, "Error: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    protected void onPostExecute(String[] result) {
        if (result != null && result.length == 2) {
            callback.onTimeReceived(result[1], result[0]);
        } else {
            callback.onError("Не удалось получить время");
        }
    }
}