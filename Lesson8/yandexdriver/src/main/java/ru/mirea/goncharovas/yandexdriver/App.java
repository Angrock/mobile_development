package ru.mirea.goncharovas.yandexdriver;

import android.app.Application;
import com.yandex.mapkit.MapKitFactory;

public class App extends Application {
    // ⚠️ Обязательно замени на свой ключ из кабинета разработчика
    private final String MAPKIT_API_KEY = "85fa3ec2-78f4-44e9-8240-0149707889c7";

    @Override
    public void onCreate() {
        super.onCreate();
        MapKitFactory.setApiKey(MAPKIT_API_KEY);
    }
}