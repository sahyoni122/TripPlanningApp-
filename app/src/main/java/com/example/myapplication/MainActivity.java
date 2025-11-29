package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.List;

public class MainActivity extends AppCompatActivity implements TripAdapter.OnTripClickListener {
    private RecyclerView recyclerViewTrips;
    private TripAdapter tripAdapter;
    private SharedPreferencesHelper prefsHelper;
    private EditText etSearch;
    private TextView tvEmptyState;
    private FloatingActionButton fabAddTrip;
    private List<Trip> allTrips;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize SharedPreferences helper
        prefsHelper = new SharedPreferencesHelper(this);

        // Initialize views
        recyclerViewTrips = findViewById(R.id.recyclerViewTrips);
        etSearch = findViewById(R.id.etSearch);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        fabAddTrip = findViewById(R.id.fabAddTrip);

        // Setup RecyclerView
        recyclerViewTrips.setLayoutManager(new LinearLayoutManager(this));
        allTrips = prefsHelper.getTrips();
        tripAdapter = new TripAdapter(allTrips, this);
        recyclerViewTrips.setAdapter(tripAdapter);

        // Setup search functionality
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                tripAdapter.filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Setup FAB click listener
        fabAddTrip.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddTripActivity.class);
            startActivity(intent);
        });

        updateEmptyState();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh the list when returning to this activity
        refreshTripList();
    }

    private void refreshTripList() {
        allTrips = prefsHelper.getTrips();
        tripAdapter.updateTrips(allTrips);
        updateEmptyState();
    }

    private void updateEmptyState() {
        if (allTrips.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
            recyclerViewTrips.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            recyclerViewTrips.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onTripClick(Trip trip) {
        // Open trip detail activity
        Intent intent = new Intent(MainActivity.this, TripDetailActivity.class);
        intent.putExtra("trip", trip);
        startActivity(intent);
    }

    @Override
    public void onTripLongClick(Trip trip) {
        // Open edit activity on long click
        Intent intent = new Intent(MainActivity.this, EditTripActivity.class);
        intent.putExtra("trip", trip);
        startActivity(intent);
    }
}
