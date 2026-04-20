package com.example.aigenerate;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {

    Context context;
    List<HistoryItem> items;

    public HistoryAdapter(Context context, List<HistoryItem> items) {
        this.context = context;
        this.items   = new ArrayList<>(items);
    }

    public void updateList(List<HistoryItem> newItems) {
        this.items = new ArrayList<>(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        HistoryItem item = items.get(position);
        holder.tvCaption.setText(item.caption);
        holder.tvDate.setText(item.date);

        // Show filled/border heart based on favorite state
        holder.imgFav.setImageResource(
                item.isFavorite ? R.drawable.ic_heart_filled : R.drawable.ic_heart_border);

        // Toggle favorite on click
        holder.imgFav.setOnClickListener(v -> {
            item.isFavorite = !item.isFavorite;
            holder.imgFav.setImageResource(
                    item.isFavorite ? R.drawable.ic_heart_filled : R.drawable.ic_heart_border);
        });
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCaption, tvDate;
        ImageView imgFav, imgThumb;

        ViewHolder(View itemView) {
            super(itemView);
            tvCaption = itemView.findViewById(R.id.historyItemCaption);
            tvDate    = itemView.findViewById(R.id.historyItemDate);
            imgFav    = itemView.findViewById(R.id.historyItemFav);
            imgThumb  = itemView.findViewById(R.id.historyItemImage);
        }
    }
}
