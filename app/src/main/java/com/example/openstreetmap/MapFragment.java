package com.example.openstreetmap;

import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.openstreetmap.Location;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.osmdroid.api.IMapController;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

public class MapFragment extends Fragment {

    private MapView mapView;
    private MaterialCardView cardLocationInfo;
    private TextView tvLocationName;
    private TextView tvLatitude;
    private TextView tvLongitude;
    private FloatingActionButton fabZoomIn;
    private FloatingActionButton fabZoomOut;

    private IMapController mapController;
    private Marker currentMarker;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_map, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        setupMap();
        setupListeners();
    }

    private void initViews(View view) {
        mapView = view.findViewById(R.id.mapView);
        cardLocationInfo = view.findViewById(R.id.cardLocationInfo);
        tvLocationName = view.findViewById(R.id.tvLocationName);
        tvLatitude = view.findViewById(R.id.tvLatitude);
        tvLongitude = view.findViewById(R.id.tvLongitude);
        fabZoomIn = view.findViewById(R.id.fabZoomIn);
        fabZoomOut = view.findViewById(R.id.fabZoomOut);
    }

    private void setupMap() {
        // Configurar osmdroid
        Configuration.getInstance().load(requireContext(),
                PreferenceManager.getDefaultSharedPreferences(requireContext()));

        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setMultiTouchControls(true);
        mapView.setBuiltInZoomControls(false);

        mapController = mapView.getController();
        mapController.setZoom(10.0);

        // Posición inicial (Bolivia)
        GeoPoint startPoint = new GeoPoint(-17.7833, -63.1821);
        mapController.setCenter(startPoint);
    }

    private void setupListeners() {
        fabZoomIn.setOnClickListener(v -> mapController.zoomIn());
        fabZoomOut.setOnClickListener(v -> mapController.zoomOut());
    }

    public void showLocation(Location location) {
        if (location == null) return;

        // Crear punto geográfico
        GeoPoint point = new GeoPoint(location.getLatitude(), location.getLongitude());

        // Remover marcador anterior si existe
        if (currentMarker != null) {
            mapView.getOverlays().remove(currentMarker);
        }

        // Crear nuevo marcador
        currentMarker = new Marker(mapView);
        currentMarker.setPosition(point);
        currentMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        currentMarker.setTitle(location.getName());

        // Agregar marcador al mapa
        mapView.getOverlays().add(currentMarker);

        // Centrar y hacer zoom al punto
        mapController.setCenter(point);
        mapController.setZoom(15.0);

        // Mostrar información en el card
        cardLocationInfo.setVisibility(View.VISIBLE);
        tvLocationName.setText(location.getName());
        tvLatitude.setText(String.format("%.6f", location.getLatitude()));
        tvLongitude.setText(String.format("%.6f", location.getLongitude()));

        // Refrescar mapa
        mapView.invalidate();
    }

    @Override
    public void onResume() {
        super.onResume();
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
        if (mapView != null) mapView.onDetach();
    }
}
