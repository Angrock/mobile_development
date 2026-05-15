package ru.mirea.goncharovas.mireaproject.ui.establishments;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.preference.PreferenceManager;

import org.osmdroid.api.IMapController;
import org.osmdroid.config.Configuration;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider;
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay;

import java.util.Arrays;
import java.util.List;

import ru.mirea.goncharovas.mireaproject.databinding.FragmentEstablishmentsBinding;
import ru.mirea.goncharovas.mireaproject.Establishment;

public class FragmentEstablishments extends Fragment {

    private FragmentEstablishmentsBinding binding;
    private MapView mapView;
    private MyLocationNewOverlay locationOverlay;

    private static final int LOCATION_REQ_CODE = 200;
    private static final String[] LOCATION_PERMISSIONS = {
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
    };

    // Список заведений (можно вынести в ViewModel/Repository)
    private final List<Establishment> establishments = Arrays.asList(
            new Establishment("Кофейня «Уголок»", "ул. Строителей, 15", "Свежая обжарка, авторские десерты. Работает с 8:00 до 22:00.", 55.751574, 37.573856),
            new Establishment("Ресторан «Вкусно»", "пр. Мира, 42", "Европейская кухня, живая музыка по выходным.", 55.794229, 37.700772),
            new Establishment("Бар «Ночь»", "ул. Тверская, 8", "Коктейли, кальян, после 23:00 — диджей-сеты.", 55.755826, 37.617300)
    );

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Инициализация osmdroid (обязательно до создания MapView)
        Context ctx = requireContext();
        Configuration.getInstance().load(ctx, PreferenceManager.getDefaultSharedPreferences(ctx));

        binding = FragmentEstablishmentsBinding.inflate(inflater, container, false);
        mapView = binding.mapView;

        // Настройка карты
        mapView.setMultiTouchControls(true);
        mapView.setZoomRounding(true);

        // Центрирование на Москве
        IMapController mapController = mapView.getController();
        mapController.setZoom(12.0);
        mapController.setCenter(new GeoPoint(55.751574, 37.573856));

        // Добавление маркеров
        addMarkers();

        // Кнопка "Моя позиция" (дополнительная функция)
        binding.btnMyLocation.setOnClickListener(v -> focusOnUserLocation());

        // Запрос разрешений
        if (hasLocationPermission()) {
            enableLocationOverlay();
        }

        return binding.getRoot();
    }

    private boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestLocationPermission() {
        ActivityCompat.requestPermissions(requireActivity(), LOCATION_PERMISSIONS, LOCATION_REQ_CODE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_REQ_CODE && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            enableLocationOverlay();
        } else {
            Toast.makeText(getContext(), "Геолокация отключена. Карта работает без слоя позиции.", Toast.LENGTH_SHORT).show();
        }
    }

    private void enableLocationOverlay() {
        locationOverlay = new MyLocationNewOverlay(new GpsMyLocationProvider(requireContext()), mapView);
        locationOverlay.enableMyLocation();
        mapView.getOverlays().add(locationOverlay);
        mapView.invalidate();
    }

    private void addMarkers() {
        for (Establishment e : establishments) {
            Marker marker = new Marker(mapView);
            marker.setPosition(e.getLocation());
            marker.setTitle(e.getName());
            marker.setSnippet(e.getAddress() + "\n" + e.getDescription());
            marker.setIcon(ContextCompat.getDrawable(requireContext(), android.R.drawable.ic_menu_myplaces));
            marker.setOnMarkerClickListener((m, v) -> {
                Toast.makeText(getContext(), m.getTitle() + "\n" + m.getSnippet(), Toast.LENGTH_LONG).show();
                return true; // подавляем стандартное инфо-окно
            });
            mapView.getOverlays().add(marker);
        }
    }

    // Дополнительная функция: центрирование на пользователе
    private void focusOnUserLocation() {
        if (!hasLocationPermission()) {
            requestLocationPermission();
            return;
        }
        if (locationOverlay == null) {
            enableLocationOverlay();
        }
        GeoPoint userPos = locationOverlay.getMyLocation();
        if (userPos != null) {
            IMapController controller = mapView.getController();
            controller.setZoom(15.0);
            controller.setCenter(userPos);
        } else {
            Toast.makeText(getContext(), "Определение позиции... Подождите несколько секунд.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        Configuration.getInstance().load(requireContext(), PreferenceManager.getDefaultSharedPreferences(requireContext()));
        if (mapView != null) mapView.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
        if (mapView != null) mapView.onPause();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}