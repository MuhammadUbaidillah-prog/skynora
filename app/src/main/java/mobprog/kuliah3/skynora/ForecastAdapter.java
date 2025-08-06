package mobprog.kuliah3.skynora;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat; // <--- Tambahkan ini
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import mobprog.kuliah3.skynora.model.ForecastResponse;

public class ForecastAdapter extends RecyclerView.Adapter<ForecastAdapter.ForecastViewHolder> {

    private List<ForecastResponse.ForecastDay> forecastList;

    public ForecastAdapter(List<ForecastResponse.ForecastDay> forecastList) {
        this.forecastList = forecastList;
    }

    @NonNull
    @Override
    public ForecastViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_forecast, parent, false);
        return new ForecastViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ForecastViewHolder holder, int position) {
        ForecastResponse.ForecastDay item = forecastList.get(position);

        String date = item.getDate();
        float temp = item.getDay().getAvgTempC();
        String desc = item.getDay().getCondition().getText();

        holder.dateText.setText(date);
        holder.tempText.setText(String.format("Suhu: %.1f°C", temp));
        holder.descText.setText(desc);

        // Tambahkan warna teks yang cocok dengan dark theme
        Context context = holder.itemView.getContext();
        holder.dateText.setTextColor(ContextCompat.getColor(context, R.color.text_secondary));
        holder.tempText.setTextColor(ContextCompat.getColor(context, R.color.text_primary));
        holder.descText.setTextColor(ContextCompat.getColor(context, R.color.text_secondary));
    }

    @Override
    public int getItemCount() {
        return forecastList.size();
    }

    public static class ForecastViewHolder extends RecyclerView.ViewHolder {
        TextView dateText, tempText, descText;

        public ForecastViewHolder(@NonNull View itemView) {
            super(itemView);
            dateText = itemView.findViewById(R.id.dateText);
            tempText = itemView.findViewById(R.id.tempText);
            descText = itemView.findViewById(R.id.descText);
        }
    }
}
