package com.example.openstreetmap;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class SharedPrefsManager {

    private static final String PREF_NAME = "OpenStreetMapPrefs";
    private static final String KEY_HISTORY = "location_history";
    private static final int MAX_HISTORY = 10;

    private SharedPreferences sharedPreferences;
    private Gson gson;

    public SharedPrefsManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    // Guardar ubicación en el historial
    public void saveLocation(Location location) {
        List<Location> history = getHistory();

        // Eliminar duplicados (mismo nombre)
        history.removeIf(loc -> loc.getName().equals(location.getName()));

        // Agregar al inicio
        history.add(0, location);

        // Limitar a MAX_HISTORY elementos
        if (history.size() > MAX_HISTORY) {
            history = history.subList(0, MAX_HISTORY);
        }

        // Guardar en SharedPreferences
        String json = gson.toJson(history);
        sharedPreferences.edit().putString(KEY_HISTORY, json).apply();
    }

    // Obtener historial
    public List<Location> getHistory() {
        String json = sharedPreferences.getString(KEY_HISTORY, null);
        if (json == null) {
            return new ArrayList<>();
        }

        Type type = new TypeToken<List<Location>>() {}.getType();
        List<Location> history = gson.fromJson(json, type);
        return history != null ? history : new ArrayList<>();
    }

    // Eliminar una ubicación del historial
    public void deleteLocation(Location location) {
        List<Location> history = getHistory();
        history.removeIf(loc -> loc.getName().equals(location.getName()));

        String json = gson.toJson(history);
        sharedPreferences.edit().putString(KEY_HISTORY, json).apply();
    }

    // Limpiar todo el historial
    public void clearHistory() {
        sharedPreferences.edit().remove(KEY_HISTORY).apply();
    }
}
