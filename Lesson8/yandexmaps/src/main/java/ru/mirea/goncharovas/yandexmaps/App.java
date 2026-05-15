package ru.mirea.goncharovas.yandexmaps; // ← точно такой же, как в AndroidManifest и build.gradle

import android.app.Application;
import com.yandex.mapkit.MapKitFactory; // ← после синка эта строка перестанет быть красной

public class App extends Application {
    private final String MAPKIT_API_KEY = "85fa3ec2-78f4-44e9-8240-0149707889c7";

    @Override
    public void onCreate() {
        super.onCreate();
        MapKitFactory.setApiKey(MAPKIT_API_KEY);
    }
}