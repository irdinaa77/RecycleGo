package com.example.recyclego;

import android.content.Intent;
import android.location.Location;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.app.AlertDialog;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MapActivity extends FragmentActivity {

    private static final int LOCATION_PERMISSION_REQUEST = 100;

    private MapView mapView;
    private EditText etSearch;
    private LocationHelper locationHelper;

    private Marker userMarker;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private final List<Marker> centreMarkers = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Configuration.getInstance().setUserAgentValue(
                "RecycleGo/1.0 (Android)"
        );

        setContentView(R.layout.activity_map);

        mapView = findViewById(R.id.osmMap);
        etSearch = findViewById(R.id.etSearch);

        Button btnSortDistance = findViewById(R.id.btnSortDistance);

        locationHelper = new LocationHelper(this);

        // Configure OpenStreetMap
        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setMultiTouchControls(true);
        mapView.getController().setZoom(10.5);

        // Recycling centres will be loaded dynamically from Overpass API

        // Show all centres
        mapView.getController().animateTo(
                new GeoPoint(3.1078, 101.5648)
        );

        // Open centre details when marker is clicked
        mapView.invalidate();

        btnSortDistance.setOnClickListener(
                v -> sortCentresByDistance()
        );

        // Search function
        etSearch.setOnEditorActionListener(
                (view, actionId, event) -> {

                    if (actionId == EditorInfo.IME_ACTION_SEARCH ||
                            actionId == EditorInfo.IME_ACTION_DONE) {

                        searchCentre();
                        return true;
                    }

                    return false;
                }
        );

        // GPS permission
        if (locationHelper.hasLocationPermission()) {
            showCurrentLocation();
        } else {
            locationHelper.requestLocationPermission();
        }
    }

    // Add recycling centre marker
    private void addCentre(
            double latitude,
            double longitude,
            String name,
            String location,
            String materials
    ) {

        GeoPoint position = new GeoPoint(latitude, longitude);

        Marker marker = new Marker(mapView);

        marker.setPosition(position);
        marker.setTitle(name);
        marker.setSnippet(location);
        marker.setRelatedObject(materials);

        marker.setAnchor(
                Marker.ANCHOR_CENTER,
                Marker.ANCHOR_BOTTOM
        );

        marker.setOnMarkerClickListener(
                (clickedMarker, map) -> {

                    openCentreDetails(clickedMarker);
                    return true;
                }
        );

        mapView.getOverlays().add(marker);
        centreMarkers.add(marker);
    }

    // Open centre details page
    private void openCentreDetails(Marker marker) {

        if (!centreMarkers.contains(marker)) {
            return;
        }

        Intent intent = new Intent(
                MapActivity.this,
                CentreDetailsActivity.class
        );

        String materials = (String) marker.getRelatedObject();

        intent.putExtra(
                CentreDetailsActivity.EXTRA_CENTRE_NAME,
                marker.getTitle()
        );

        intent.putExtra(
                CentreDetailsActivity.EXTRA_CENTRE_LOCATION,
                marker.getSnippet()
        );

        intent.putExtra(
                CentreDetailsActivity.EXTRA_CENTRE_MATERIALS,
                materials
        );

        String destinationAddress;
        int imageResId;

        switch (marker.getTitle()) {

            case "Pusat Kitar Semula MBSA Seksyen U2":
                destinationAddress =
                        "Pusat Kitar Semula MBSA Seksyen U2, Taman Perindustrian Saujana Indah, Shah Alam, Selangor, Malaysia";
                imageResId = R.drawable.mbsa_u2;
                break;

            case "Klang Recycle Center - FS":
                destinationAddress =
                        "Klang Recycle Center FS, Meru, Klang, Selangor, Malaysia";
                imageResId = R.drawable.klang_recycle;
                break;

            case "PJ Eco Recycling Plaza":
                destinationAddress =
                        "PJ Eco Recycling Plaza, Jalan SS 8/39, Sungai Way Free Trade Industrial Zone, 47300 Petaling Jaya, Selangor, Malaysia";
                imageResId = R.drawable.pj_eco;
                break;

            case "Pusat Kitar Semula SS17":
                destinationAddress =
                        "Pusat Kitar Semula SS17, 95 Jalan SS 17/2, 47500 Subang Jaya, Selangor, Malaysia";
                imageResId = R.drawable.ss17;
                break;

            case "IPC Recycling & Buy-Back Centre":
                destinationAddress =
                        "IPC Recycling and Buy-Back Centre, IPC Shopping Centre, Mutiara Damansara, Petaling Jaya, Selangor, Malaysia";
                imageResId = R.drawable.ipc;
                break;

            default:
                destinationAddress =
                        marker.getTitle() + ", Selangor, Malaysia";
                imageResId = R.drawable.mbsa_u2;
                break;
        }

        intent.putExtra(
                CentreDetailsActivity.EXTRA_DESTINATION_ADDRESS,
                destinationAddress
        );

        intent.putExtra(
                CentreDetailsActivity.EXTRA_CENTRE_IMAGE,
                imageResId
        );

        startActivity(intent);
    }

    // Display user's current GPS location

    private void showCurrentLocation() {

        if (!locationHelper.hasLocationPermission()) {
            return;
        }

        locationHelper.getCurrentLocation(location -> {

            if (location == null) {

                Toast.makeText(
                        MapActivity.this,
                        "Unable to get current location. Please enable GPS.",
                        Toast.LENGTH_LONG
                ).show();

                return;
            }

            GeoPoint currentPosition = new GeoPoint(
                    location.getLatitude(),
                    location.getLongitude()
            );

            if (userMarker != null) {
                mapView.getOverlays().remove(userMarker);
            }

            userMarker = new Marker(mapView);
            userMarker.setPosition(currentPosition);
            userMarker.setTitle("Your Current Location");

            mapView.getOverlays().add(userMarker);

            mapView.getController().animateTo(currentPosition);
            mapView.getController().setZoom(15.0);

            // Search for recycling centres within 25 km of the user's GPS location
            loadNearbyCentres(
                    location.getLatitude(),
                    location.getLongitude()
            );

            mapView.invalidate();

            Toast.makeText(
                    MapActivity.this,
                    "Current location detected!",
                    Toast.LENGTH_SHORT
            ).show();
        });
    }


    // Handle GPS permission result
    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults
    ) {

        super.onRequestPermissionsResult(
                requestCode, permissions, grantResults
        );

        if (requestCode == LOCATION_PERMISSION_REQUEST) {

            if (locationHelper.hasLocationPermission()) {
                showCurrentLocation();
            } else {

                Toast.makeText(
                        this,
                        "Location permission denied.",
                        Toast.LENGTH_SHORT
                ).show();
            }
        }
    }

    // Search centre by name, location or material
    private void searchCentre() {

        String query = etSearch.getText()
                .toString()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (query.isEmpty()) {

            Toast.makeText(
                    this,
                    "Please enter a search keyword",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        List<Marker> matchedMarkers = new ArrayList<>();

        for (Marker marker : centreMarkers) {

            String name = marker.getTitle() == null
                    ? "" : marker.getTitle().toLowerCase(Locale.ROOT);

            String location = marker.getSnippet() == null
                    ? "" : marker.getSnippet().toLowerCase(Locale.ROOT);

            String materials = marker.getRelatedObject() == null
                    ? "" : marker.getRelatedObject()
                    .toString().toLowerCase(Locale.ROOT);

            if (name.contains(query)
                    || location.contains(query)
                    || materials.contains(query)) {

                matchedMarkers.add(marker);
            }
        }

        if (matchedMarkers.isEmpty()) {

            Toast.makeText(
                    this,
                    "No recycling centre found",
                    Toast.LENGTH_SHORT
            ).show();

        } else if (matchedMarkers.size() == 1) {

            Marker marker = matchedMarkers.get(0);

            mapView.getController().animateTo(
                    marker.getPosition()
            );

            mapView.getController().setZoom(15.0);

            marker.showInfoWindow();

        } else {

            double totalLat = 0;
            double totalLon = 0;

            for (Marker marker : matchedMarkers) {
                totalLat += marker.getPosition().getLatitude();
                totalLon += marker.getPosition().getLongitude();
            }

            GeoPoint centrePosition = new GeoPoint(
                    totalLat / matchedMarkers.size(),
                    totalLon / matchedMarkers.size()
            );

            mapView.getController().animateTo(centrePosition);
            mapView.getController().setZoom(10.5);

            Toast.makeText(
                    this,
                    matchedMarkers.size() +
                            " recycling centres found",
                    Toast.LENGTH_SHORT
            ).show();
        }

        mapView.invalidate();
    }

    // Sort recycling centres by distance

    private void sortCentresByDistance() {

        if (!locationHelper.hasLocationPermission()) {

            Toast.makeText(
                    this,
                    "Location permission is required",
                    Toast.LENGTH_SHORT
            ).show();

            locationHelper.requestLocationPermission();
            return;
        }

        Toast.makeText(
                this,
                "Getting your current location...",
                Toast.LENGTH_SHORT
        ).show();

        locationHelper.getCurrentLocation(userLocation -> {

            if (userLocation == null) {

                Toast.makeText(
                        MapActivity.this,
                        "Unable to get current location. Please enable GPS.",
                        Toast.LENGTH_LONG
                ).show();

                return;
            }

            List<Marker> sortedMarkers =
                    new ArrayList<>(centreMarkers);

            Collections.sort(sortedMarkers, (marker1, marker2) -> {

                float distance1 = locationHelper.calculateDistance(
                        userLocation.getLatitude(),
                        userLocation.getLongitude(),
                        marker1.getPosition().getLatitude(),
                        marker1.getPosition().getLongitude()
                );

                float distance2 = locationHelper.calculateDistance(
                        userLocation.getLatitude(),
                        userLocation.getLongitude(),
                        marker2.getPosition().getLatitude(),
                        marker2.getPosition().getLongitude()
                );

                return Float.compare(distance1, distance2);
            });

            String[] centreList = new String[sortedMarkers.size()];

            for (int i = 0; i < sortedMarkers.size(); i++) {

                Marker marker = sortedMarkers.get(i);

                float distance = locationHelper.calculateDistance(
                        userLocation.getLatitude(),
                        userLocation.getLongitude(),
                        marker.getPosition().getLatitude(),
                        marker.getPosition().getLongitude()
                );

                centreList[i] = marker.getTitle()
                        + "\nDistance: "
                        + String.format(
                        Locale.getDefault(),
                        "%.2f km",
                        distance
                );
            }

            new AlertDialog.Builder(MapActivity.this)
                    .setTitle("Nearest Recycling Centres")
                    .setItems(centreList, (dialog, which) -> {

                        Marker selectedMarker =
                                sortedMarkers.get(which);

                        mapView.getController().animateTo(
                                selectedMarker.getPosition()
                        );

                        mapView.getController().setZoom(15.0);
                        selectedMarker.showInfoWindow();

                        mapView.invalidate();
                    })
                    .setNegativeButton("Close", null)
                    .show();
        });
    }


    // Store recycling centre information from OpenStreetMap
    private static class RecyclingPlace {
        String name;
        String location;
        String materials;
        double latitude;
        double longitude;

        RecyclingPlace(String name, String location,
                       String materials, double latitude,
                       double longitude) {
            this.name = name;
            this.location = location;
            this.materials = materials;
            this.latitude = latitude;
            this.longitude = longitude;
        }
    }

    // Retrieve nearby recycling locations from Overpass API
    private void loadNearbyCentres(double latitude, double longitude) {

        Toast.makeText(
                MapActivity.this,
                "Loading nearby recycling centres...",
                Toast.LENGTH_LONG
        ).show();

        executor.execute(() -> {

            HttpURLConnection connection = null;

            try {
                String query =
                        "[out:json][timeout:25];" +
                                "nwr[\"amenity\"=\"recycling\"]" +
                                "(around:25000," + latitude + "," + longitude + ");" +
                                "out center tags;";

                URL url = new URL(
                        "https://overpass.private.coffee/api/interpreter"
                );

                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setConnectTimeout(20000);
                connection.setReadTimeout(30000);
                connection.setDoOutput(true);
                connection.setRequestProperty(
                        "Content-Type",
                        "application/x-www-form-urlencoded"
                );
                connection.setRequestProperty(
                        "User-Agent",
                        "RecycleGo/1.0 (Android)"
                );

                String postData = "data=" +
                        URLEncoder.encode(query, "UTF-8");

                try (OutputStream output = connection.getOutputStream()) {
                    output.write(postData.getBytes(StandardCharsets.UTF_8));
                }

                int responseCode = connection.getResponseCode();
                runOnUiThread(() -> Toast.makeText(
                        MapActivity.this,
                        "Overpass response: " + responseCode,
                        Toast.LENGTH_LONG
                ).show());

                if (responseCode != HttpURLConnection.HTTP_OK) {
                    throw new Exception(
                            "Overpass API error: " + responseCode
                    );
                }

                StringBuilder response = new StringBuilder();

                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(
                                connection.getInputStream(),
                                StandardCharsets.UTF_8
                        ))) {

                    String line;

                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                }

                JSONObject json = new JSONObject(response.toString());
                JSONArray elements = json.getJSONArray("elements");

                List<RecyclingPlace> places = new ArrayList<>();

                for (int i = 0; i < elements.length(); i++) {

                    JSONObject element = elements.getJSONObject(i);
                    JSONObject tags = element.optJSONObject("tags");

                    if (tags == null) {
                        continue;
                    }

                    double centreLat;
                    double centreLon;

                    if (element.has("lat") && element.has("lon")) {
                        centreLat = element.getDouble("lat");
                        centreLon = element.getDouble("lon");

                    } else if (element.has("center")) {
                        JSONObject center = element.getJSONObject("center");
                        centreLat = center.getDouble("lat");
                        centreLon = center.getDouble("lon");

                    } else {
                        continue;
                    }

                    String name = tags.optString(
                            "name",
                            "Unnamed Recycling Point"
                    );

                    String city = tags.optString("addr:city", "");

                    if (city.isEmpty()) {
                        city = tags.optString("addr:district", "");
                    }

                    String materials = "";

                    java.util.Iterator<String> keys = tags.keys();

                    while (keys.hasNext()) {
                        String key = keys.next();

                        if (key.startsWith("recycling:")
                                && tags.optString(key).equals("yes")) {

                            String material = key.substring(
                                    "recycling:".length()
                            );

                            materials += material + ", ";
                        }
                    }

                    if (materials.isEmpty()) {
                        materials = "Material information not available";
                    } else {
                        materials = materials.substring(
                                0, materials.length() - 2
                        );
                    }

                    places.add(new RecyclingPlace(
                            name,
                            city.isEmpty()
                                    ? "Malaysia"
                                    : city + ", Malaysia",
                            materials,
                            centreLat,
                            centreLon
                    ));
                }

                runOnUiThread(() -> {

                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    // Remove old recycling centre markers
                    for (Marker marker : centreMarkers) {
                        mapView.getOverlays().remove(marker);
                    }

                    centreMarkers.clear();

                    // Add markers retrieved from Overpass
                    for (RecyclingPlace place : places) {
                        addCentre(
                                place.latitude,
                                place.longitude,
                                place.name,
                                place.location,
                                place.materials
                        );
                    }

                    mapView.invalidate();

                    Toast.makeText(
                            MapActivity.this,
                            places.size() + " recycling locations found",
                            Toast.LENGTH_LONG
                    ).show();
                });

            } catch (Exception e) {
                e.printStackTrace();

                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        Toast.makeText(
                                MapActivity.this,
                                "Unable to load recycling centres: "
                                        + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });

            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }

    // Stop background API worker when the Activity is destroyed
    @Override
    protected void onDestroy() {
        executor.shutdownNow();
        super.onDestroy();
    }

    // Map lifecycle
    @Override
    protected void onResume() {
        super.onResume();

        if (mapView != null) {
            mapView.onResume();
        }
    }

    @Override
    protected void onPause() {

        if (mapView != null) {
            mapView.onPause();
        }

        super.onPause();
    }
}
