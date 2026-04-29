package com.grupo5.gettoday;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    // IP y puerto del servidor — misma que ya tenía el LoginActivity con Sockets
    private static final String URL_BASE = "http://143.47.60.81:8080/";
    // Instancia única de Retrofit (patrón Singleton)
    // Solo se crea una vez y se reutiliza siempre
    private static Retrofit retrofit = null;

    public static Retrofit getRetrofit() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(URL_BASE)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }

    // Devuelve el servicio ya listo para usar directamente
    // Uso: ApiService api = RetrofitClient.getApiService();
    public static ApiService getApiService() {
        return getRetrofit().create(ApiService.class);
    }
}