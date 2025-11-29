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
import androidx.appcompat.app.AppCompatActivity;
import java.util.Calendar;

public class AddTripActivity extends AppCompatActivity {
    private EditText etDestination, etStartDate, etEndDate, etBudget, etNotes;
    private RadioGroup rgTripType;
    private RadioButton rbBusiness, rbLeisure, rbAdventure;
    private CheckBox cbInternational;
    private Switch switchNotifications;
    private Button btnSave, btnCancel;
    private SharedPreferencesHelper prefsHelper;
    private Calendar calendar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_trip);

        prefsHelper = new SharedPreferencesHelper(this);
        calendar = Calendar.getInstance();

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
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);

        // Set default trip type
        rbLeisure.setChecked(true);

        // Date picker for start date
        etStartDate.setOnClickListener(v -> showDatePicker(etStartDate, true));

        // Date picker for end date
        etEndDate.setOnClickListener(v -> showDatePicker(etEndDate, false));

        // Save button
        btnSave.setOnClickListener(v -> saveTrip());

        // Cancel button
        btnCancel.setOnClickListener(v -> finish());
    }

    private void showDatePicker(EditText editText, boolean isStartDate) {
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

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

    private void saveTrip() {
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

        // Create and save trip
        Trip trip = new Trip();
        trip.setDestination(destination);
        trip.setStartDate(startDate);
        trip.setEndDate(endDate);
        trip.setTripType(tripType);
        trip.setInternational(isInternational);
        trip.setNotificationsEnabled(notificationsEnabled);
        trip.setBudget(budget);
        trip.setNotes(notes);

        prefsHelper.addTrip(trip);
        Toast.makeText(this, "Trip added successfully!", Toast.LENGTH_SHORT).show();
        finish();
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

