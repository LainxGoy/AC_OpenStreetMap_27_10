package com.example.openstreetmap;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.openstreetmap.R;
import com.example.openstreetmap.Location;
import java.util.List;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder> {

    private List<Location> historyList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Location location);
        void onDeleteClick(Location location);
    }

    public HistoryAdapter(List<Location> historyList, OnItemClickListener listener) {
        this.historyList = historyList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_history, parent, false);
        return new HistoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        Location location = historyList.get(position);
        holder.bind(location, listener);
    }

    @Override
    public int getItemCount() {
        return historyList.size();
    }

    public void updateData(List<Location> newList) {
        this.historyList = newList;
        notifyDataSetChanged();
    }

    static class HistoryViewHolder extends RecyclerView.ViewHolder {

        TextView tvLocationName;
        TextView tvCoordinates;
        ImageButton btnDelete;

        public HistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvLocationName = itemView.findViewById(R.id.tvHistoryLocationName);
            tvCoordinates = itemView.findViewById(R.id.tvHistoryCoordinates);
            btnDelete = itemView.findViewById(R.id.btnDeleteHistory);
        }

        public void bind(Location location, OnItemClickListener listener) {
            tvLocationName.setText(location.getName());
            tvCoordinates.setText(location.getCoordinatesString());

            // Click en el item completo
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(location);
                }
            });

            // Click en el botón de eliminar
            btnDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDeleteClick(location);
                }
            });
        }
    }
}
