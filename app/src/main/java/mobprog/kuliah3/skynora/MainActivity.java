package mobprog.kuliah3.skynora;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.bumptech.glide.Glide;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import java.util.ArrayList;
import java.util.List;

import mobprog.kuliah3.skynora.model.ForecastResponse;
import mobprog.kuliah3.skynora.model.WeatherResponse;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity {

    private EditText searchCity;
    private Button btnSearch;
    private TextView todayTemp, weatherDesc, humidityText, windText;
    private ImageView weatherIcon;
    private RecyclerView forecastRecycler;
    private ForecastAdapter adapter;
    private SwipeRefreshLayout swipeRefresh;
    private LineChart hourlyChart;

    private FusedLocationProviderClient fusedLocationClient;

    private final String API_KEY = "8bd891aa4f6240f69aa25742252005";
    private final String BASE_URL = "https://api.weatherapi.com/v1/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        setContentView(R.layout.activity_main);

        // Inisialisasi view
        windText = findViewById(R.id.windText);
        searchCity = findViewById(R.id.searchCity);
        btnSearch = findViewById(R.id.btnSearch);
        todayTemp = findViewById(R.id.todayTemp);
        weatherDesc = findViewById(R.id.weatherDesc);
        humidityText = findViewById(R.id.humidityText);
        weatherIcon = findViewById(R.id.weatherIcon);
        forecastRecycler = findViewById(R.id.forecastRecycler);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        hourlyChart = findViewById(R.id.hourlyChart);

        forecastRecycler.setLayoutManager(new LinearLayoutManager(this));

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        getUserLocation(); // Deteksi lokasi saat pertama kali buka

        btnSearch.setOnClickListener(view -> {
            String city = searchCity.getText().toString().trim();
            if (!city.isEmpty()) {
                fetchWeatherData(city);
            }
        });

        swipeRefresh.setOnRefreshListener(() -> {
            String city = searchCity.getText().toString().trim();
            if (!city.isEmpty()) {
                fetchWeatherData(city);
            } else {
                getUserLocation(); // Refresh pakai lokasi kalau kota kosong
            }
        });
    }

    private void getUserLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 100);
            return;
        }

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(location -> {
                    if (location != null) {
                        double lat = location.getLatitude();
                        double lon = location.getLongitude();
                        fetchWeatherByCoordinates(lat, lon);
                    } else {
                        fetchWeatherData("Jakarta"); // fallback
                    }
                });
    }

    private void fetchWeatherByCoordinates(double lat, double lon) {
        String query = lat + "," + lon;
        fetchWeatherData(query);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 100 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            getUserLocation();
        } else {
            fetchWeatherData("Jakarta"); // fallback jika izin ditolak
        }
    }

    private void fetchWeatherData(String city) {
        fetchCurrentWeather(city);
        fetchForecast(city);
    }

    private void fetchCurrentWeather(String city) {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        WeatherService service = retrofit.create(WeatherService.class);
        Call<WeatherResponse> call = service.getCurrentWeather(city, API_KEY);

        call.enqueue(new Callback<WeatherResponse>() {
            @Override
            public void onResponse(Call<WeatherResponse> call, Response<WeatherResponse> response) {
                swipeRefresh.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null) {
                    WeatherResponse data = response.body();
                    todayTemp.setText(String.format("%.1f °C", data.getCurrent().getTempC()));
                    String condition = data.getCurrent().getCondition().getText();
                    weatherDesc.setText(WeatherTranslator.translate(condition));
                    windText.setText("Angin: " + data.getCurrent().getWindKph() + " km/jam");
                    humidityText.setText("Kelembapan: " + data.getCurrent().getHumidity() + "%");

                    String iconUrl = "https:" + data.getCurrent().getCondition().getIcon();
                    Glide.with(MainActivity.this).load(iconUrl).into(weatherIcon);
                } else {
                    todayTemp.setText("");
                    weatherDesc.setText("Kota tidak ditemukan.");
                }
            }

            @Override
            public void onFailure(Call<WeatherResponse> call, Throwable t) {
                swipeRefresh.setRefreshing(false);
                todayTemp.setText("");
                weatherDesc.setText("Gagal memuat data.");
            }
        });
    }

    private void fetchForecast(String city) {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        WeatherService service = retrofit.create(WeatherService.class);
        Call<ForecastResponse> call = service.getFiveDayForecast(API_KEY, city, 5);

        call.enqueue(new Callback<ForecastResponse>() {
            @Override
            public void onResponse(Call<ForecastResponse> call, Response<ForecastResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<ForecastResponse.ForecastDay> forecastList = response.body()
                            .getForecast().getForecastDay();

                    adapter = new ForecastAdapter(forecastList);
                    forecastRecycler.setAdapter(adapter);

                    if (!forecastList.isEmpty() && forecastList.get(0).getHour() != null) {
                        showHourlyChart(forecastList.get(0).getHour());
                    }
                }
            }

            @Override
            public void onFailure(Call<ForecastResponse> call, Throwable t) {
                // log error
            }
        });
    }

    private void showHourlyChart(List<ForecastResponse.ForecastHour> hours) {
        List<Entry> humidityEntries = new ArrayList<>();
        List<Entry> windEntries = new ArrayList<>();

        for (int i = 0; i < hours.size(); i++) {
            humidityEntries.add(new Entry(i, hours.get(i).getHumidity()));
            windEntries.add(new Entry(i, hours.get(i).getWindKph()));
        }

        LineDataSet humiditySet = new LineDataSet(humidityEntries, "Kelembapan");
        humiditySet.setColor(Color.parseColor("#29B6F6"));
        humiditySet.setCircleColor(Color.parseColor("#29B6F6"));
        humiditySet.setLineWidth(2f);
        humiditySet.setCircleRadius(3f);
        humiditySet.setValueTextColor(Color.WHITE);
        humiditySet.setValueTextSize(9f);

        LineDataSet windSet = new LineDataSet(windEntries, "Angin");
        windSet.setColor(Color.parseColor("#FFA726"));
        windSet.setCircleColor(Color.parseColor("#FFA726"));
        windSet.setLineWidth(2f);
        windSet.setCircleRadius(3f);
        windSet.setValueTextColor(Color.WHITE);
        windSet.setValueTextSize(9f);

        LineData data = new LineData(humiditySet, windSet);

        // Tambahkan ini di bagian paling bawah dari MainActivity.java,
// tetap DI DALAM kurung kurawal penutup class MainActivity
        private void styleHourlyChart(LineChart chart) {
            chart.setBackgroundColor(Color.parseColor("#0D1B2A")); // Dark blue background
            chart.setDrawGridBackground(false);
            chart.setDrawBorders(false);

            chart.getDescription().setEnabled(false);
            chart.setNoDataText("Data tidak tersedia");
            chart.setNoDataTextColor(Color.WHITE);
            chart.getLegend().setTextColor(Color.WHITE);

            chart.getXAxis().setTextColor(Color.WHITE);
            chart.getXAxis().setGridColor(Color.parseColor("#294769"));
            chart.getXAxis().setAxisLineColor(Color.WHITE);
            chart.getXAxis().setPosition(com.github.mikephil.charting.components.XAxis.XAxisPosition.BOTTOM);

            chart.getAxisLeft().setTextColor(Color.WHITE);
            chart.getAxisLeft().setGridColor(Color.parseColor("#294769"));
            chart.getAxisLeft().setAxisLineColor(Color.WHITE);

            chart.getAxisRight().setEnabled(false);
        }

        styleHourlyChart(hourlyChart); // 🌟 Tambahkan ini
        hourlyChart.setData(data);

        hourlyChart.animateX(1000);
        hourlyChart.invalidate();
    }

}
