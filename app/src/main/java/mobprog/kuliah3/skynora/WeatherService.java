package mobprog.kuliah3.skynora;

import mobprog.kuliah3.skynora.model.WeatherResponse;
import mobprog.kuliah3.skynora.model.ForecastResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface WeatherService {

    @GET("current.json")
    Call<WeatherResponse> getCurrentWeather(
            @Query("q") String city,
            @Query("key") String apiKey
    );

    @GET("forecast.json")
    Call<ForecastResponse> getFiveDayForecast(
            @Query("key") String apiKey,
            @Query("q") String city,
            @Query("days") int days
    );
}
