package mobprog.kuliah3.skynora;

// WeatherTranslator.java
import java.util.HashMap;
import java.util.Map;

public class WeatherTranslator {
    private static final Map<String, String> weatherTranslations = new HashMap<>();

    static {
        weatherTranslations.put("Sunny", "Cerah");
        weatherTranslations.put("Clear", "Cerah");
        weatherTranslations.put("Partly cloudy", "Berawan Sebagian");
        weatherTranslations.put("Cloudy", "Berawan");
        weatherTranslations.put("Overcast", "Mendung");
        weatherTranslations.put("Mist", "Berkabut");
        weatherTranslations.put("Patchy rain possible", "Kemungkinan Hujan Ringan");
        weatherTranslations.put("Rain", "Hujan");
        weatherTranslations.put("Heavy rain", "Hujan Lebat");
        weatherTranslations.put("Thunderstorm", "Badai Petir");
        weatherTranslations.put("Snow", "Salju");
        // Tambah terus sesuai kondisi dari WeatherAPI
    }

    public static String translate(String english) {
        String result = weatherTranslations.get(english);
        return result != null ? result : english;
    }
}

