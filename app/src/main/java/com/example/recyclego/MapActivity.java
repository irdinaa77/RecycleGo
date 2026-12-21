package com.example.recyclego;

import android.os.Bundle;
import androidx.fragment.app.FragmentActivity;

import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.MarkerOptions;

public class MapActivity extends FragmentActivity
        implements OnMapReadyCallback {

    private GoogleMap mMap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager()
                        .findFragmentById(R.id.mapFragment);

        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {

        mMap = googleMap;

        // Initial map location: Kuala Lumpur
        LatLng malaysia = new LatLng(3.1390, 101.6869);

        mMap.moveCamera(
                CameraUpdateFactory.newLatLngZoom(malaysia, 10)
        );

        LatLng mbsaU2 = new LatLng(3.1120, 101.5750);
        mMap.addMarker(new MarkerOptions()
                .position(mbsaU2)
                .title("Pusat Kitar Semula MBSA Seksyen U2"));

        LatLng klangRecycle = new LatLng(3.1100, 101.4420);
        mMap.addMarker(new MarkerOptions()
                .position(klangRecycle)
                .title("Klang Recycle Center - FS")
                .snippet("Meru, Klang"));

        LatLng pjEco = new LatLng(3.0830, 101.6100);
        mMap.addMarker(new MarkerOptions()
                .position(pjEco)
                .title("PJ Eco Recycling Plaza")
                .snippet("Petaling Jaya"));

        LatLng ss17 = new LatLng(3.0770, 101.5870);
        mMap.addMarker(new MarkerOptions()
                .position(ss17)
                .title("Pusat Kitar Semula SS17")
                .snippet("Subang Jaya"));

        LatLng ipc = new LatLng(3.1570, 101.6100);
        mMap.addMarker(new MarkerOptions()
                .position(ipc)
                .title("IPC Recycling & Buy-Back Centre")
                .snippet("Mutiara Damansara"));

        // AUTOMATIC ZOOM TO ALL FIVE CENTRES
        LatLngBounds.Builder builder = new LatLngBounds.Builder();

        builder.include(mbsaU2);
        builder.include(klangRecycle);
        builder.include(pjEco);
        builder.include(ss17);
        builder.include(ipc);

        LatLngBounds bounds = builder.build();

        mMap.setOnMapLoadedCallback(() -> {
            mMap.animateCamera(
                    CameraUpdateFactory.newLatLngBounds(bounds, 100)
            );
        });

        // SHOW MARKER INFORMATION
        mMap.setOnMarkerClickListener(marker -> {
            marker.showInfoWindow();
            return true;
        });

    }
}
