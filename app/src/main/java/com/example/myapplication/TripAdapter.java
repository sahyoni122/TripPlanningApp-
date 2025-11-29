package com.example.myapplication;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class TripAdapter extends RecyclerView.Adapter<TripAdapter.TripViewHolder> {
    private List<Trip> trips;
    private List<Trip> tripsFull;
    private OnTripClickListener listener;

    public interface OnTripClickListener {
        void onTripClick(Trip trip);
        void onTripLongClick(Trip trip);
    }

    public TripAdapter(List<Trip> trips, OnTripClickListener listener) {
        this.trips = trips;
        this.tripsFull = new ArrayList<>(trips);
        this.listener = listener;
    }

    @NonNull
    @Override
    public TripViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_trip, parent, false);
        return new TripViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TripViewHolder holder, int position) {
        Trip trip = trips.get(position);
        holder.bind(trip);
    }

    @Override
    public int getItemCount() {
        return trips.size();
    }

    public void filter(String searchText) {
        trips.clear();
        if (searchText.isEmpty()) {
            trips.addAll(tripsFull);
        } else {
            searchText = searchText.toLowerCase();
            for (Trip trip : tripsFull) {
                if (trip.getDestination().toLowerCase().contains(searchText) ||
                    trip.getTripType().toLowerCase().contains(searchText) ||
                    trip.getNotes().toLowerCase().contains(searchText)) {
                    trips.add(trip);
                }
            }
        }
        notifyDataSetChanged();
    }

    public void updateTrips(List<Trip> newTrips) {
        this.trips = new ArrayList<>(newTrips);
        this.tripsFull = new ArrayList<>(newTrips);
        notifyDataSetChanged();
    }

    class TripViewHolder extends RecyclerView.ViewHolder {
        private TextView tvDestination;
        private TextView tvDates;
        private TextView tvTripType;
        private TextView tvBudget;

        public TripViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDestination = itemView.findViewById(R.id.tvDestination);
            tvDates = itemView.findViewById(R.id.tvDates);
            tvTripType = itemView.findViewById(R.id.tvTripType);
            tvBudget = itemView.findViewById(R.id.tvBudget);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onTripClick(trips.get(position));
                }
            });

            itemView.setOnLongClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onTripLongClick(trips.get(position));
                    return true;
                }
                return false;
            });
        }

        public void bind(Trip trip) {
            tvDestination.setText(trip.getDestination());
            tvDates.setText(trip.getStartDate() + " - " + trip.getEndDate());
            tvTripType.setText(trip.getTripType());
            tvBudget.setText("Budget: $" + trip.getBudget());
        }
    }
}

