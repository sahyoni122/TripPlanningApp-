package com.example.myapplication;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Switch;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Calendar;

public class EditTripActivity extends AppCompatActivity {
    private EditText etDestination, etStartDate, etEndDate, etBudget, etNotes;
    private RadioGroup rgTripType;
    private RadioButton rbBusiness, rbLeisure, rbAdventure;
    private CheckBox cbInternational;
    private Switch switchNotifications;
    private Button btnUpdate, btnCancel, btnDelete;
    private SharedPreferencesHelper prefsHelper;
    private Trip currentTrip;
    private Calendar calendar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_trip);

        prefsHelper = new SharedPreferencesHelper(this);
        calendar = Calendar.getInstance();

        // Get trip from intent
        currentTrip = (Trip) getIntent().getSerializableExtra("trip");
        if (currentTrip == null) {
            Toast.makeText(this, "Trip not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize views
        etDestination = findViewById(R.id.etDestination);
        etStartDate = findViewById(R.id.etStartDate);
        etEndDate = findViewById(R.id.etEndDate);
        etBudget = findViewById(R.id.etBudget);
        etNotes = findViewById(R.id.etNotes);
        rgTripType = findViewById(R.id.rgTripType);
        rbBusiness = findViewById(R.id.rbBusiness);
        rbLeisure = findViewById(R.id.rbLeisure);
        rbAdventure = findViewById(R.id.rbAdventure);
        cbInternational = findViewById(R.id.cbInternational);
        switchNotifications = findViewById(R.id.switchNotifications);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnCancel = findViewById(R.id.btnCancel);
        btnDelete = findViewById(R.id.btnDelete);

        // Populate fields with current trip data
        loadTripData();

        // Date picker for start date
        etStartDate.setOnClickListener(v -> showDatePicker(etStartDate, true));

        // Date picker for end date
        etEndDate.setOnClickListener(v -> showDatePicker(etEndDate, false));

        // Update button
        btnUpdate.setOnClickListener(v -> updateTrip());

        // Cancel button
        btnCancel.setOnClickListener(v -> finish());

        // Delete button
        btnDelete.setOnClickListener(v -> showDeleteConfirmation());
    }

    private void loadTripData() {
        etDestination.setText(currentTrip.getDestination());
        etStartDate.setText(currentTrip.getStartDate());
        etEndDate.setText(currentTrip.getEndDate());
        etBudget.setText(currentTrip.getBudget());
        etNotes.setText(currentTrip.getNotes());

        // Set trip type
        String tripType = currentTrip.getTripType();
        if ("Business".equals(tripType)) {
            rbBusiness.setChecked(true);
        } else if ("Adventure".equals(tripType)) {
            rbAdventure.setChecked(true);
        } else {
            rbLeisure.setChecked(true);
        }

        cbInternational.setChecked(currentTrip.isInternational());
        switchNotifications.setChecked(currentTrip.isNotificationsEnabled());
    }

    private void showDatePicker(EditText editText, boolean isStartDate) {
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        // Try to parse existing date
        String existingDate = editText.getText().toString();
        if (!existingDate.isEmpty()) {
            try {
                String[] parts = existingDate.split("/");
                day = Integer.parseInt(parts[0]);
                month = Integer.parseInt(parts[1]) - 1;
                year = Integer.parseInt(parts[2]);
            } catch (Exception e) {
                // Use current date if parsing fails
            }
        }

        DatePickerDialog datePickerDialog = new DatePickerDialog(
            this,
            (view, selectedYear, selectedMonth, selectedDay) -> {
                String date = String.format("%02d/%02d/%04d", selectedDay, selectedMonth + 1, selectedYear);
                editText.setText(date);
            },
            year, month, day
        );

        // If selecting end date, set minimum date to start date
        if (!isStartDate && !etStartDate.getText().toString().isEmpty()) {
            try {
                String[] startParts = etStartDate.getText().toString().split("/");
                int startDay = Integer.parseInt(startParts[0]);
                int startMonth = Integer.parseInt(startParts[1]) - 1;
                int startYear = Integer.parseInt(startParts[2]);
                Calendar minDate = Calendar.getInstance();
                minDate.set(startYear, startMonth, startDay);
                datePickerDialog.getDatePicker().setMinDate(minDate.getTimeInMillis());
            } catch (Exception e) {
                // Ignore parsing errors
            }
        }

        datePickerDialog.show();
    }

    private void updateTrip() {
        // Validate inputs
        String destination = etDestination.getText().toString().trim();
        String startDate = etStartDate.getText().toString().trim();
        String endDate = etEndDate.getText().toString().trim();
        String budget = etBudget.getText().toString().trim();
        String notes = etNotes.getText().toString().trim();

        if (destination.isEmpty()) {
            Toast.makeText(this, "Please enter a destination", Toast.LENGTH_SHORT).show();
            return;
        }

        if (startDate.isEmpty()) {
            Toast.makeText(this, "Please select a start date", Toast.LENGTH_SHORT).show();
            return;
        }

        if (endDate.isEmpty()) {
            Toast.makeText(this, "Please select an end date", Toast.LENGTH_SHORT).show();
            return;
        }

        // Get trip type
        String tripType = "Leisure";
        int selectedId = rgTripType.getCheckedRadioButtonId();
        if (selectedId == R.id.rbBusiness) {
            tripType = "Business";
        } else if (selectedId == R.id.rbAdventure) {
            tripType = "Adventure";
        }

        // Get other values
        boolean isInternational = cbInternational.isChecked();
        boolean notificationsEnabled = switchNotifications.isChecked();
        if (budget.isEmpty()) {
            budget = "0";
        }

        // Update trip
        currentTrip.setDestination(destination);
        currentTrip.setStartDate(startDate);
        currentTrip.setEndDate(endDate);
        currentTrip.setTripType(tripType);
        currentTrip.setInternational(isInternational);
        currentTrip.setNotificationsEnabled(notificationsEnabled);
        currentTrip.setBudget(budget);
        currentTrip.setNotes(notes);

        prefsHelper.updateTrip(currentTrip);
        Toast.makeText(this, "Trip updated successfully!", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void showDeleteConfirmation() {
        new AlertDialog.Builder(this)
            .setTitle("Delete Trip")
            .setMessage("Are you sure you want to delete this trip?")
            .setPositiveButton("Delete", (dialog, which) -> {
                prefsHelper.deleteTrip(currentTrip.getId());
                Toast.makeText(this, "Trip deleted successfully!", Toast.LENGTH_SHORT).show();
                finish();
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        // Save form state
        outState.putString("destination", etDestination.getText().toString());
        outState.putString("startDate", etStartDate.getText().toString());
        outState.putString("endDate", etEndDate.getText().toString());
        outState.putString("budget", etBudget.getText().toString());
        outState.putString("notes", etNotes.getText().toString());
        outState.putInt("tripType", rgTripType.getCheckedRadioButtonId());
        outState.putBoolean("international", cbInternational.isChecked());
        outState.putBoolean("notifications", switchNotifications.isChecked());
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        // Restore form state
        etDestination.setText(savedInstanceState.getString("destination", ""));
        etStartDate.setText(savedInstanceState.getString("startDate", ""));
        etEndDate.setText(savedInstanceState.getString("endDate", ""));
        etBudget.setText(savedInstanceState.getString("budget", ""));
        etNotes.setText(savedInstanceState.getString("notes", ""));
        rgTripType.check(savedInstanceState.getInt("tripType", R.id.rbLeisure));
        cbInternational.setChecked(savedInstanceState.getBoolean("international", false));
        switchNotifications.setChecked(savedInstanceState.getBoolean("notifications", true));
    }
}

