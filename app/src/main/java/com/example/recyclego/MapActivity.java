
package com.example.recyclego;

import android.content.Intent;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.Toast;

import androidx.fragment.app.FragmentActivity;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MapActivity extends FragmentActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private EditText etSearch;

    private final List<Marker> centreMarkers = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        etSearch = findViewById(R.id.etSearch);

        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager()
                        .findFragmentById(R.id.mapFragment);

        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        etSearch.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH ||
                    actionId == EditorInfo.IME_ACTION_DONE) {
                searchCentre();
                return true;
            }
            return false;
        });
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {

        mMap = googleMap;

        // Centre 1: MBSA U2
        addCentre(
                new LatLng(3.1120, 101.5750),
                "Pusat Kitar Semula MBSA Seksyen U2",
                "Shah Alam",
                "Plastic, Paper, Aluminium"
        );

        // Centre 2: Klang
        addCentre(
                new LatLng(3.1100, 101.4420),
                "Klang Recycle Center - FS",
                "Meru, Klang",
                "Plastic, Paper, Glass"
        );

        // Centre 3: PJ Eco
        addCentre(
                new LatLng(3.0830, 101.6100),
                "PJ Eco Recycling Plaza",
                "Petaling Jaya",
                "Plastic, Aluminium, Glass"
        );

        // Centre 4: SS17
        addCentre(
                new LatLng(3.0770, 101.5870),
                "Pusat Kitar Semula SS17",
                "Subang Jaya",
                "Paper, Plastic, Aluminium"
        );

        // Centre 5: IPC
        addCentre(
                new LatLng(3.1570, 101.6100),
                "IPC Recycling & Buy-Back Centre",
                "Mutiara Damansara",
                "Plastic, Paper, Glass, Aluminium"
        );

        // Show all markers
        LatLngBounds.Builder builder = new LatLngBounds.Builder();

        for (Marker marker : centreMarkers) {
            builder.include(marker.getPosition());
        }

        mMap.moveCamera(
                CameraUpdateFactory.newLatLngBounds(builder.build(), 100)
        );

        // Open centre details
        mMap.setOnInfoWindowClickListener(marker -> {

            Intent intent = new Intent(
                    MapActivity.this,
                    CentreDetailsActivity.class
            );

            String materials = (String) marker.getTag();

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

            // Match centre to its destination address and image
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
                    destinationAddress = marker.getTitle() + ", Selangor, Malaysia";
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
        });
    }

    // Add recycling centre marker
    private void addCentre(
            LatLng position,
            String name,
            String location,
            String materials
    ) {

        Marker marker = mMap.addMarker(
                new MarkerOptions()
                        .position(position)
                        .title(name)
                        .snippet(location)
        );

        if (marker != null) {
            marker.setTag(materials);
            centreMarkers.add(marker);
        }
    }

    // Search by centre name, location or material
    private void searchCentre() {

        if (mMap == null) {
            return;
        }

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

            String materials = marker.getTag() == null
                    ? "" : marker.getTag().toString().toLowerCase(Locale.ROOT);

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

            mMap.animateCamera(
                    CameraUpdateFactory.newLatLngZoom(
                            marker.getPosition(), 15f
                    )
            );

            marker.showInfoWindow();

        } else {

            LatLngBounds.Builder builder = new LatLngBounds.Builder();

            for (Marker marker : matchedMarkers) {
                builder.include(marker.getPosition());
            }

            mMap.animateCamera(
                    CameraUpdateFactory.newLatLngBounds(
                            builder.build(), 100
                    )
            );

            Toast.makeText(
                    this,
                    matchedMarkers.size() + " recycling centres found",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}
