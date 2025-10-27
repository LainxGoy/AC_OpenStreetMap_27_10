package com.example.openstreetmap;

import java.io.IOException;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {
    private static final String BASE_URL = "https://nominatim.openstreetmap.org/";
    private static Retrofit retrofit = null;

    private static OkHttpClient client = new OkHttpClient.Builder()
            .addInterceptor(new Interceptor() {
                @Override
                public Response intercept(Chain chain) throws IOException {
                    Request request = chain.request().newBuilder()
                            .header("User-Agent", "OpenStreetMapDemo/1.0 (contact: tu_correo@ejemplo.com)")
                            .header("Accept-Language", "es-BO")
                            .build();
                    return chain.proceed(request);
                }
            })
            .build();

    public static Retrofit getClient() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }

    public static NominatimApi getApi() {
        return getClient().create(NominatimApi.class);
    }
}
