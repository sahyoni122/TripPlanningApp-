package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class TripDetailActivity extends AppCompatActivity {
    private TextView tvDetailDestination, tvDetailDates, tvDetailTripType;
    private TextView tvDetailInternational, tvDetailNotifications, tvDetailBudget, tvDetailNotes;
    private Button btnEdit;
    private Trip trip;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trip_detail);

        // Get trip from intent
        trip = (Trip) getIntent().getSerializableExtra("trip");
        if (trip == null) {
            finish();
            return;
        }

        // Initialize views
        tvDetailDestination = findViewById(R.id.tvDetailDestination);
        tvDetailDates = findViewById(R.id.tvDetailDates);
        tvDetailTripType = findViewById(R.id.tvDetailTripType);
        tvDetailInternational = findViewById(R.id.tvDetailInternational);
        tvDetailNotifications = findViewById(R.id.tvDetailNotifications);
        tvDetailBudget = findViewById(R.id.tvDetailBudget);
        tvDetailNotes = findViewById(R.id.tvDetailNotes);
        btnEdit = findViewById(R.id.btnEdit);

        // Populate views with trip data
        displayTripDetails();

        // Edit button
        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(TripDetailActivity.this, EditTripActivity.class);
            intent.putExtra("trip", trip);
            startActivity(intent);
        });
    }

    private void displayTripDetails() {
        tvDetailDestination.setText(trip.getDestination());
        tvDetailDates.setText(trip.getStartDate() + " to " + trip.getEndDate());
        tvDetailTripType.setText(trip.getTripType());

        String internationalText = trip.isInternational() 
            ? "✓ International Trip" 
            : "✗ Domestic Trip";
        tvDetailInternational.setText(internationalText);

        String notificationsText = trip.isNotificationsEnabled() 
            ? "✓ Notifications Enabled" 
            : "✗ Notifications Disabled";
        tvDetailNotifications.setText(notificationsText);

        tvDetailBudget.setText("Budget: $" + trip.getBudget());
        
        String notes = trip.getNotes();
        if (notes == null || notes.isEmpty()) {
            notes = "No notes available.";
        }
        tvDetailNotes.setText(notes);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh trip data if it was updated
        SharedPreferencesHelper prefsHelper = new SharedPreferencesHelper(this);
        Trip updatedTrip = prefsHelper.getTripById(trip.getId());
        if (updatedTrip != null) {
            trip = updatedTrip;
            displayTripDetails();
        }
    }
}

