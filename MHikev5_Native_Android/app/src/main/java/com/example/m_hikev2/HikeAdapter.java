package com.example.m_hikev2; // Ensure package is v2

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class HikeAdapter extends RecyclerView.Adapter<HikeAdapter.HikeViewHolder> {

    private final Context context;
    private final List<Hike> hikeList;
    private final OnHikeClickListener listener;

    public interface OnHikeClickListener {
        void onHikeClick(Hike hike);
    }

    public HikeAdapter(Context context, List<Hike> hikeList, OnHikeClickListener listener) {
        this.context = context;
        this.hikeList = hikeList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public HikeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_hike_card, parent, false);
        return new HikeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HikeViewHolder holder, int position) {
        Hike currentHike = hikeList.get(position);
        holder.tvName.setText(currentHike.getName());
        holder.tvDate.setText(currentHike.getDate());
        holder.tvLocation.setText(currentHike.getLocation());
        holder.tvLength.setText(currentHike.getLength() + " km");
        holder.ratingDisplay.setRating(currentHike.getRating());

        holder.itemView.setOnClickListener(v -> listener.onHikeClick(currentHike));
    }

    @Override
    public int getItemCount() {
        return hikeList.size();
    }

    public void updateData(List<Hike> newHikes) {
        this.hikeList.clear();
        this.hikeList.addAll(newHikes);
        notifyDataSetChanged();
    }

    public static class HikeViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvDate, tvLocation, tvLength;
        RatingBar ratingDisplay;

        public HikeViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            tvLength = itemView.findViewById(R.id.tvLength);
            ratingDisplay = itemView.findViewById(R.id.ratingDisplay);
        }
    }
}