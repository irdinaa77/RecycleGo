package com.example.recyclego;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.location.Location;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.CurrentLocationRequest;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;

public class LocationHelper {

    private static final int LOCATION_PERMISSION_REQUEST = 100;

    private final Activity activity;
    private final FusedLocationProviderClient fusedLocationClient;

    public interface LocationResultCallback {
        void onLocationResult(Location location);
    }

    public LocationHelper(Activity activity) {
        this.activity = activity;

        fusedLocationClient =
                LocationServices.getFusedLocationProviderClient(activity);
    }

    public boolean hasLocationPermission() {

        return ContextCompat.checkSelfPermission(
                activity,
                Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(
                activity,
                Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED;
    }

    public void requestLocationPermission() {

        ActivityCompat.requestPermissions(
                activity,
                new String[]{
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                },
                LOCATION_PERMISSION_REQUEST
        );
    }

    // Get current location
    public void getCurrentLocation(LocationResultCallback callback) {

        if (!hasLocationPermission()) {
            callback.onLocationResult(null);
            return;
        }

        try {

            CurrentLocationRequest request =
                    new CurrentLocationRequest.Builder()
                            .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
                            .setMaxUpdateAgeMillis(0)
                            .setDurationMillis(30000)
                            .build();

            CancellationTokenSource cancellationToken =
                    new CancellationTokenSource();

            fusedLocationClient.getCurrentLocation(
                    request,
                    cancellationToken.getToken()
            ).addOnSuccessListener(location -> {

                callback.onLocationResult(location);

            }).addOnFailureListener(error -> {

                callback.onLocationResult(null);

            });

        } catch (SecurityException e) {

            callback.onLocationResult(null);
        }
    }

    // Calculate distance in kilometres
    public float calculateDistance(
            double userLatitude,
            double userLongitude,
            double centreLatitude,
            double centreLongitude) {

        float[] results = new float[1];

        Location.distanceBetween(
                userLatitude,
                userLongitude,
                centreLatitude,
                centreLongitude,
                results
        );

        return results[0] / 1000;
    }
}
