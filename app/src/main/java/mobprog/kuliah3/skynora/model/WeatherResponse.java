package mobprog.kuliah3.skynora.model;

public class WeatherResponse {
    private Location location;
    private Current current;

    public Location getLocation() { return location; }
    public Current getCurrent() { return current; }

    public static class Location {
        private String name;
        public String getName() { return name; }
    }

    public static class Current {
        private float temp_c;
        private int humidity;
        private double wind_kph; // ✅ Tambahkan ini
        private Condition condition;

        public float getTempC() { return temp_c; }
        public int getHumidity() { return humidity; }
        public double getWindKph() { return wind_kph; } // ✅ Getter untuk angin
        public Condition getCondition() { return condition; }

        public static class Condition {
            private String text;
            private String icon;

            public String getText() { return text; }
            public String getIcon() { return icon; }
        }
    }
}
