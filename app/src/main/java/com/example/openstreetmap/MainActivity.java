package com.example.openstreetmap;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

public class MainActivity extends AppCompatActivity {

    private SearchFragment searchFragment;
    private MapFragment mapFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        setupFragments();
    }

    private void setupFragments() {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction transaction = fragmentManager.beginTransaction();

        // Crear fragments
        searchFragment = new SearchFragment();
        mapFragment = new MapFragment();

        // Agregar fragments a sus contenedores
        transaction.add(R.id.searchFragmentContainer, searchFragment);
        transaction.add(R.id.mapFragmentContainer, mapFragment);
        transaction.commit();

        // Configurar listener para comunicación entre fragments
        searchFragment.setOnLocationSelectedListener(new SearchFragment.OnLocationSelectedListener() {
            @Override
            public void onLocationSelected(Location location) {
                mapFragment.showLocation(location);
            }
        });

    }
}
