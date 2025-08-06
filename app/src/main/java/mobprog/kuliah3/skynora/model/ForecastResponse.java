package mobprog.kuliah3.skynora.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class ForecastResponse {
    private Forecast forecast;

    public Forecast getForecast() {
        return forecast;
    }

    public static class Forecast {
        @SerializedName("forecastday")
        private List<ForecastDay> forecastday;

        public List<ForecastDay> getForecastDay() {
            return forecastday;
        }
    }

    public static class ForecastDay {
        private String date;
        private Day day;

        @SerializedName("hour") // ⬅️ tambahkan ini
        private List<ForecastHour> hour; // ⬅️ tambahkan ini juga

        public String getDate() {
            return date;
        }

        public Day getDay() {
            return day;
        }

        public List<ForecastHour> getHour() {
            return hour;
        }
    }

    public static class Day {
        @SerializedName("avgtemp_c")
        private float avgtemp_c;

        private Condition condition;

        public float getAvgTempC() {
            return avgtemp_c;
        }

        public Condition getCondition() {
            return condition;
        }
    }

    public static class Condition {
        private String text;

        public String getText() {
            return text;
        }
    }

    // ⬇️ Tambahkan class ForecastHour di dalam ForecastResponse
    public static class ForecastHour {
        @SerializedName("time")
        private String time;

        @SerializedName("humidity")
        private int humidity;

        @SerializedName("wind_kph")
        private float windKph;

        public String getTime() {
            return time;
        }

        public int getHumidity() {
            return humidity;
        }

        public float getWindKph() {
            return windKph;
        }
    }
}
