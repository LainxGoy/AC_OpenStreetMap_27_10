package com.example.openstreetmap;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SearchFragment extends Fragment implements HistoryAdapter.OnItemClickListener {

    private EditText etSearchLocation;
    private ImageButton btnSearch;
    private Button btnGetCurrentLocation;
    private Button btnClearHistory;
    private RecyclerView rvHistory;
    private ProgressBar progressBar;

    private HistoryAdapter historyAdapter;
    private SharedPrefsManager prefsManager;
    private FusedLocationProviderClient fusedLocationClient;

    private static final int LOCATION_PERMISSION_REQUEST = 100;

    public interface OnLocationSelectedListener {
        void onLocationSelected(Location location);
    }

    private OnLocationSelectedListener locationListener;

    public void setOnLocationSelectedListener(OnLocationSelectedListener listener) {
        this.locationListener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_search, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);

        // 1) Inicializa dependencias PRIMERO
        prefsManager = new SharedPrefsManager(requireContext());
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());

        // 2) Luego configura el RecyclerView (ya con prefsManager no-nulo)
        setupRecyclerView();

        // 3) Listeners al final
        setupListeners();

        // 4) Carga historial
        loadHistory();
    }

    private void initViews(View view) {
        etSearchLocation = view.findViewById(R.id.etSearchLocation);
        btnSearch = view.findViewById(R.id.btnSearch);
        btnGetCurrentLocation = view.findViewById(R.id.btnGetCurrentLocation);
        btnClearHistory = view.findViewById(R.id.btnClearHistory);
        rvHistory = view.findViewById(R.id.rvHistory);
        progressBar = view.findViewById(R.id.progressBar);
    }

    private void setupRecyclerView() {
        rvHistory.setLayoutManager(new LinearLayoutManager(requireContext()));
        List<Location> data = (prefsManager != null) ? prefsManager.getHistory() : new ArrayList<>();
        historyAdapter = new HistoryAdapter(data, this);
        rvHistory.setAdapter(historyAdapter);
    }

    private void setupListeners() {
        btnSearch.setOnClickListener(v -> searchLocation());

        btnGetCurrentLocation.setOnClickListener(v -> getCurrentLocation());

        btnClearHistory.setOnClickListener(v -> {
            if (prefsManager != null) {
                prefsManager.clearHistory();
            }
            loadHistory();
            Toast.makeText(requireContext(), "Historial limpiado", Toast.LENGTH_SHORT).show();
        });

        etSearchLocation.setOnEditorActionListener((v, actionId, event) -> {
            searchLocation();
            return true;
        });
    }

    private void searchLocation() {
        String query = etSearchLocation.getText().toString().trim();

        if (query.isEmpty()) {
            Toast.makeText(requireContext(), "Ingresa un lugar", Toast.LENGTH_SHORT).show();
            return;
        }

        showLoading(true);

        Call<List<NominatimResponse>> call = RetrofitClient.getApi()
                .searchLocation(query, "json", 1, 1);

        call.enqueue(new Callback<List<NominatimResponse>>() {
            @Override
            public void onResponse(Call<List<NominatimResponse>> call,
                                   Response<List<NominatimResponse>> response) {
                showLoading(false);

                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    NominatimResponse result = response.body().get(0);

                    Location location = new Location(
                            result.getDisplayName(),
                            result.getLatitudeAsDouble(),
                            result.getLongitudeAsDouble()
                    );

                    if (prefsManager != null) {
                        prefsManager.saveLocation(location);
                    }
                    loadHistory();

                    if (locationListener != null) {
                        locationListener.onLocationSelected(location);
                    }

                    Toast.makeText(requireContext(), "Ubicación encontrada", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(requireContext(), "No se encontró la ubicación", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<NominatimResponse>> call, Throwable t) {
                showLoading(false);
                Toast.makeText(requireContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST);
            return;
        }

        showLoading(true);
        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(location -> {
                    showLoading(false);
                    if (location != null) {
                        Location currentLoc = new Location(
                                "Mi ubicación actual",
                                location.getLatitude(),
                                location.getLongitude()
                        );

                        if (prefsManager != null) {
                            prefsManager.saveLocation(currentLoc);
                        }
                        loadHistory();

                        if (locationListener != null) {
                            locationListener.onLocationSelected(currentLoc);
                        }
                    } else {
                        Toast.makeText(requireContext(), "No se pudo obtener ubicación",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    Toast.makeText(requireContext(), "Error al obtener ubicación",
                            Toast.LENGTH_SHORT).show();
                });
    }

    private void loadHistory() {
        if (historyAdapter != null && prefsManager != null) {
            historyAdapter.updateData(prefsManager.getHistory());
        }
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onItemClick(Location location) {
        if (locationListener != null) {
            locationListener.onLocationSelected(location);
        }
        Toast.makeText(requireContext(), "Mostrando: " + location.getName(), Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDeleteClick(Location location) {
        if (prefsManager != null) {
            prefsManager.deleteLocation(location);
        }
        loadHistory();
        Toast.makeText(requireContext(), "Eliminado del historial", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getCurrentLocation();
            } else {
                Toast.makeText(requireContext(), "Permiso de ubicación denegado",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }
}
