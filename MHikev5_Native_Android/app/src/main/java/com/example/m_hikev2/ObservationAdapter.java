package com.example.m_hikev2; // Ensure package is v2

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ObservationAdapter extends RecyclerView.Adapter<ObservationAdapter.ObsViewHolder> {

    private Context context;
    private List<Observation> observationList;
    private OnObservationActionListener listener;

    public interface OnObservationActionListener {
        void onEdit(Observation observation);
        void onDelete(Observation observation);
    }

    public ObservationAdapter(Context context, List<Observation> observationList, OnObservationActionListener listener) {
        this.context = context;
        this.observationList = observationList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ObsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_observation, parent, false);
        return new ObsViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ObsViewHolder holder, int position) {
        Observation currentObs = observationList.get(position);
        holder.tvName.setText(currentObs.getObservation());
        holder.tvTime.setText(currentObs.getTime());

        if (currentObs.getComments() == null || currentObs.getComments().isEmpty()) {
            holder.tvComment.setVisibility(View.GONE);
        } else {
            holder.tvComment.setVisibility(View.VISIBLE);
            holder.tvComment.setText(currentObs.getComments());
        }

        holder.btnEdit.setOnClickListener(v -> listener.onEdit(currentObs));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(currentObs));
    }

    @Override
    public int getItemCount() {
        return observationList.size();
    }

    public static class ObsViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvTime, tvComment;
        ImageView btnEdit, btnDelete;

        public ObsViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvObsName);
            tvTime = itemView.findViewById(R.id.tvObsTime);
            tvComment = itemView.findViewById(R.id.tvObsComment);
            btnEdit = itemView.findViewById(R.id.btnEditObs);
            btnDelete = itemView.findViewById(R.id.btnDeleteObs);
        }
    }
}