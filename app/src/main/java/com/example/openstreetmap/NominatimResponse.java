package com.example.openstreetmap;

import com.google.gson.annotations.SerializedName;

public class NominatimResponse {

    @SerializedName("lat")
    private String latitude;

    @SerializedName("lon")
    private String longitude;

    @SerializedName("display_name")
    private String displayName;

    @SerializedName("place_id")
    private long placeId;

    @SerializedName("type")
    private String type;

    // Getters
    public String getLatitude() {
        return latitude;
    }

    public String getLongitude() {
        return longitude;
    }

    public String getDisplayName() {
        return displayName;
    }

    public long getPlaceId() {
        return placeId;
    }

    public String getType() {
        return type;
    }

    // Método helper para obtener latitud como double
    public double getLatitudeAsDouble() {
        try {
            return Double.parseDouble(latitude);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    // Método helper para obtener longitud como double
    public double getLongitudeAsDouble() {
        try {
            return Double.parseDouble(longitude);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
}
