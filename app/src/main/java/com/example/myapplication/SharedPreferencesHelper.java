package com.example.myapplication;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class SharedPreferencesHelper {
    private static final String PREFS_NAME = "TripPlanningPrefs";
    private static final String TRIPS_KEY = "trips";
    private SharedPreferences sharedPreferences;
    private Gson gson;

    public SharedPreferencesHelper(Context context) {
        sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    public void saveTrips(List<Trip> trips) {
        String json = gson.toJson(trips);
        sharedPreferences.edit().putString(TRIPS_KEY, json).apply();
    }

    public List<Trip> getTrips() {
        String json = sharedPreferences.getString(TRIPS_KEY, null);
        if (json == null) {
            return new ArrayList<>();
        }
        Type type = new TypeToken<List<Trip>>(){}.getType();
        return gson.fromJson(json, type);
    }

    public void addTrip(Trip trip) {
        List<Trip> trips = getTrips();
        trips.add(trip);
        saveTrips(trips);
    }

    public void updateTrip(Trip updatedTrip) {
        List<Trip> trips = getTrips();
        for (int i = 0; i < trips.size(); i++) {
            if (trips.get(i).getId().equals(updatedTrip.getId())) {
                trips.set(i, updatedTrip);
                break;
            }
        }
        saveTrips(trips);
    }

    public void deleteTrip(String tripId) {
        List<Trip> trips = getTrips();
        trips.removeIf(trip -> trip.getId().equals(tripId));
        saveTrips(trips);
    }

    public Trip getTripById(String tripId) {
        List<Trip> trips = getTrips();
        for (Trip trip : trips) {
            if (trip.getId().equals(tripId)) {
                return trip;
            }
        }
        return null;
    }
}

