package ru.mirea.goncharovas.yandexdriver;

import android.os.Bundle;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.yandex.mapkit.Animation;
import com.yandex.mapkit.MapKitFactory;
import com.yandex.mapkit.directions.DirectionsFactory;
import com.yandex.mapkit.directions.driving.DrivingOptions;
import com.yandex.mapkit.directions.driving.DrivingRoute;
import com.yandex.mapkit.directions.driving.DrivingRouter;
import com.yandex.mapkit.directions.driving.DrivingSession;
import com.yandex.mapkit.RequestPoint;
import com.yandex.mapkit.RequestPointType;
import com.yandex.mapkit.directions.driving.VehicleOptions;
import com.yandex.mapkit.geometry.Point;
import com.yandex.mapkit.map.CameraPosition;
import com.yandex.mapkit.map.MapObject;
import com.yandex.mapkit.map.MapObjectCollection;
import com.yandex.mapkit.map.MapObjectTapListener;
import com.yandex.mapkit.map.PlacemarkMapObject;
import com.yandex.mapkit.mapview.MapView;
import com.yandex.runtime.Error;
import com.yandex.runtime.image.ImageProvider;
import com.yandex.runtime.network.NetworkError;
import com.yandex.runtime.network.RemoteError;

import java.util.ArrayList;
import java.util.List;

import ru.mirea.goncharovas.yandexdriver.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity implements DrivingSession.DrivingRouteListener {

    private ActivityMainBinding binding;
    private MapView mapView;
    private MapObjectCollection mapObjects;
    private DrivingRouter drivingRouter;
    private DrivingSession drivingSession;

    // Координаты из методички (можно заменить на реальные)
    private final Point ROUTE_START = new Point(55.670005, 37.479894);
    private final Point ROUTE_END   = new Point(55.794229, 37.700772);
    private final Point SCREEN_CENTER = new Point(
            (ROUTE_START.getLatitude() + ROUTE_END.getLatitude()) / 2.0,
            (ROUTE_START.getLongitude() + ROUTE_END.getLongitude()) / 2.0);

    private final int[] ROUTE_COLORS = {0xFFFF0000, 0xFF00FF00, 0xFF0000FF, 0xFFFFFF00};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Инициализация обязательна до создания роутера
        MapKitFactory.initialize(this);
        DirectionsFactory.initialize(this);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mapView = binding.mapview;

        mapView.getMap().setRotateGesturesEnabled(false);
        mapView.getMap().move(new CameraPosition(SCREEN_CENTER, 10.0f, 0.0f, 0.0f),
                new Animation(Animation.Type.SMOOTH, 0), null);

        drivingRouter = DirectionsFactory.getInstance().createDrivingRouter();
        mapObjects = mapView.getMap().getMapObjects().addCollection();

        submitRequest();
    }

    private void submitRequest() {
        DrivingOptions drivingOptions = new DrivingOptions();
        drivingOptions.setRoutesCount(4);
        VehicleOptions vehicleOptions = new VehicleOptions();

        ArrayList<RequestPoint> requestPoints = new ArrayList<>();
        requestPoints.add(new RequestPoint(ROUTE_START, RequestPointType.WAYPOINT, null));
        requestPoints.add(new RequestPoint(ROUTE_END,   RequestPointType.WAYPOINT, null));

        drivingSession = drivingRouter.requestRoutes(requestPoints, drivingOptions, vehicleOptions, this);
    }

    @Override
    public void onDrivingRoutes(@NonNull List<DrivingRoute> routes) {
        mapObjects.clear();
        for (int i = 0; i < routes.size(); i++) {
            int color = ROUTE_COLORS[i % ROUTE_COLORS.length];
            mapObjects.addPolyline(routes.get(i).getGeometry()).setStrokeColor(color);
        }

        // Маркер в конечной точке + обработка тапа (требование контрольного задания)
        PlacemarkMapObject marker = mapObjects.addPlacemark(ROUTE_END,
                ImageProvider.fromResource(this, android.R.drawable.ic_menu_myplaces));
        marker.addTapListener(new MapObjectTapListener() {
            @Override
            public boolean onMapObjectTap(@NonNull MapObject mapObject, @NonNull Point point) {
                Toast.makeText(MainActivity.this, "📍 Любимое заведение\nОткрыто с 10:00 до 23:00", Toast.LENGTH_LONG).show();
                return false;
            }
        });
    }

    @Override
    public void onDrivingRoutesError(@NonNull Error error) {
        String msg = "Неизвестная ошибка маршрутизации";
        if (error instanceof RemoteError) msg = "Ошибка сервера Яндекс.Карт";
        else if (error instanceof NetworkError) msg = "Нет подключения к интернету";
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onStart() {
        super.onStart();
        mapView.onStart();
        MapKitFactory.getInstance().onStart();
    }

    @Override
    protected void onStop() {
        mapView.onStop();
        MapKitFactory.getInstance().onStop();
        super.onStop();
    }
}