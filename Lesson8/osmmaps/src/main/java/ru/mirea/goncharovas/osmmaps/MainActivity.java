package ru.mirea.goncharovas.osmmaps;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.preference.PreferenceManager;

import org.osmdroid.api.IMapController;
import org.osmdroid.config.Configuration;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.ScaleBarOverlay;
import org.osmdroid.views.overlay.compass.CompassOverlay;
import org.osmdroid.views.overlay.compass.InternalCompassOrientationProvider;
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider;
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay;

import ru.mirea.goncharovas.osmmaps.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private MapView mapView;
    private MyLocationNewOverlay locationOverlay;

    private static final int LOCATION_REQ_CODE = 100;
    private static final String[] LOCATION_PERMISSIONS = {
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Инициализация конфигурации OSM (обязательно до создания MapView)
        Configuration.getInstance().load(getApplicationContext(),
                PreferenceManager.getDefaultSharedPreferences(getApplicationContext()));

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mapView = binding.mapView;

        // Настройка жестов и зума
        mapView.setZoomRounding(true);
        mapView.setMultiTouchControls(true);

        // Перемещение камеры в начальную точку
        IMapController mapController = mapView.getController();
        mapController.setZoom(12.0);
        GeoPoint startPoint = new GeoPoint(55.751574, 37.573856); // Москва-центр
        mapController.setCenter(startPoint);

        // Добавление компаса
        CompassOverlay compassOverlay = new CompassOverlay(getApplicationContext(),
                new InternalCompassOrientationProvider(getApplicationContext()), mapView);
        compassOverlay.enableCompass();
        mapView.getOverlays().add(compassOverlay);

        // Добавление шкалы масштаба
        DisplayMetrics dm = getApplicationContext().getResources().getDisplayMetrics();
        ScaleBarOverlay scaleBarOverlay = new ScaleBarOverlay(mapView);
        scaleBarOverlay.setCentred(true);
        scaleBarOverlay.setScaleBarOffset(dm.widthPixels / 2, 10);
        mapView.getOverlays().add(scaleBarOverlay);

        // Запрос разрешений для геолокации
        if (hasLocationPermission()) {
            enableLocationOverlay();
        } else {
            ActivityCompat.requestPermissions(this, LOCATION_PERMISSIONS, LOCATION_REQ_CODE);
        }

        // Добавление маркеров (требование задания)
        addMarkers();
    }

    private boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_REQ_CODE && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            enableLocationOverlay();
        } else {
            Toast.makeText(this, "Геолокация отключена. Карта работает без слоя позиции.", Toast.LENGTH_SHORT).show();
        }
    }

    private void enableLocationOverlay() {
        locationOverlay = new MyLocationNewOverlay(new GpsMyLocationProvider(getApplicationContext()), mapView);
        locationOverlay.enableMyLocation();
        mapView.getOverlays().add(locationOverlay);
        mapView.invalidate();
    }

    private void addMarkers() {
        addMarker(55.794229, 37.700772, "ВДНХ", "Главный вход. Работает с 10:00 до 22:00. Парк, павильоны, фонтаны.");
        addMarker(55.703214, 37.530095, "МГУ им. Ломоносова", "Воробьёвы горы. Смотровая площадка открыта круглосуточно.");
        addMarker(55.752023, 37.617499, "Московский Кремль", "Историко-архитектурный комплекс. Экскурсии по расписанию.");
    }

    private void addMarker(double lat, double lon, String title, String snippet) {
        Marker marker = new Marker(mapView);
        marker.setPosition(new GeoPoint(lat, lon));
        marker.setTitle(title);
        marker.setSnippet(snippet);
        marker.setIcon(ContextCompat.getDrawable(this, android.R.drawable.ic_menu_myplaces));
        marker.setOnMarkerClickListener((m, v) -> {
            Toast.makeText(getApplicationContext(), m.getTitle() + "\n" + m.getSnippet(), Toast.LENGTH_LONG).show();
            return true; // true = событие потреблено, стандартное инфо-окно не показывается
        });
        mapView.getOverlays().add(marker);
    }

    @Override
    public void onResume() {
        super.onResume();
        Configuration.getInstance().load(getApplicationContext(),
                PreferenceManager.getDefaultSharedPreferences(getApplicationContext()));
        if (mapView != null) mapView.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
        Configuration.getInstance().save(getApplicationContext(),
                PreferenceManager.getDefaultSharedPreferences(getApplicationContext()));
        if (mapView != null) mapView.onPause();
    }
}