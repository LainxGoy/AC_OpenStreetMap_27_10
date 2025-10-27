package com.example.openstreetmap;

import com.example.openstreetmap.NominatimResponse;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface NominatimApi {

    @GET("search")
    Call<List<NominatimResponse>> searchLocation(
            @Query("q") String query,
            @Query("format") String format,
            @Query("addressdetails") int addressDetails,
            @Query("limit") int limit
    );
}
