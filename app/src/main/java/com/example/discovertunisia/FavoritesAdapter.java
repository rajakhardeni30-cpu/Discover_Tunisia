package com.example.discovertunisia;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.List;

public class FavoritesAdapter extends RecyclerView.Adapter<FavoritesAdapter.FavViewHolder> {

    public interface OnFavoriteActionListener {
        void onRemoveClicked(DestinationItem item, int position);
    }

    private final Context context;
    private final List<DestinationItem> items;
    private final OnFavoriteActionListener listener;

    public FavoritesAdapter(Context context, List<DestinationItem> items, OnFavoriteActionListener listener) {
        this.context = context;
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public FavViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_favorite_destination, parent, false);
        return new FavViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FavViewHolder holder, int position) {
        DestinationItem item = items.get(position);
        holder.tvName.setText(item.getName());
        holder.tvRegion.setText("📍 " + item.getRegion() + ", Tunisie");
        holder.tvCategory.setText(item.getCategory());
        holder.tvRating.setText("★ " + item.getRating());
        holder.imgDestination.setImageResource(item.getImageResId());

        holder.btnRemove.setOnClickListener(v -> {
            v.animate().scaleX(0.75f).scaleY(0.75f).setDuration(110).withEndAction(() -> {
                v.setScaleX(1f);
                v.setScaleY(1f);
                int currentPos = holder.getAdapterPosition();
                if (currentPos != RecyclerView.NO_POSITION && listener != null) {
                    listener.onRemoveClicked(items.get(currentPos), currentPos);
                }
            }).start();
        });

        holder.btnMap.setOnClickListener(v -> {
            try {
                String uri = "geo:" + item.getLatitude() + "," + item.getLongitude()
                        + "?q=" + Uri.encode(item.getName() + ", Tunisia");
                Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
                context.startActivity(mapIntent);
            } catch (Exception e) {
                Toast.makeText(context, "Aucune application de carte disponible", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class FavViewHolder extends RecyclerView.ViewHolder {
        ImageView imgDestination;
        TextView tvCategory, tvName, tvRating, tvRegion;
        ImageButton btnRemove;
        MaterialButton btnMap;

        FavViewHolder(@NonNull View itemView) {
            super(itemView);
            imgDestination = itemView.findViewById(R.id.imgDestination);
            tvCategory = itemView.findViewById(R.id.tvCategoryBadge);
            tvName = itemView.findViewById(R.id.tvDestinationName);
            tvRating = itemView.findViewById(R.id.tvRating);
            tvRegion = itemView.findViewById(R.id.tvRegion);
            btnRemove = itemView.findViewById(R.id.btnRemoveFavorite);
            btnMap = itemView.findViewById(R.id.btnMap);
        }
    }
}