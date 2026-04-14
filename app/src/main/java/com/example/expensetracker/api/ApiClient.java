package com.example.expensetracker.api;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
<<<<<<< HEAD
import java.util.concurrent.TimeUnit;

public class ApiClient {

    private static final String BASE_URL = "https://expensetracker-backend-h434.onrender.com/";
=======

public class ApiClient {


    private static final String BASE_URL = "http://10.176.36.208:8080/";
>>>>>>> 49d51c50316b1dd7a737895592367413496df059

    private static Retrofit retrofit = null;

    public static Retrofit getClient() {
        if (retrofit == null) {
<<<<<<< HEAD
            HttpLoggingInterceptor interceptor =
                    new HttpLoggingInterceptor();
            interceptor.setLevel(
                    HttpLoggingInterceptor.Level.BODY);

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(interceptor)
                    .connectTimeout(60, TimeUnit.SECONDS)
                    .readTimeout(60, TimeUnit.SECONDS)
                    .writeTimeout(60, TimeUnit.SECONDS)
=======
            HttpLoggingInterceptor interceptor = new HttpLoggingInterceptor();
            interceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(interceptor)
>>>>>>> 49d51c50316b1dd7a737895592367413496df059
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(client)
                    .build();
        }
        return retrofit;
    }

    public static ApiService getApiService() {
        return getClient().create(ApiService.class);
    }
<<<<<<< HEAD
}
=======
}
>>>>>>> 49d51c50316b1dd7a737895592367413496df059
