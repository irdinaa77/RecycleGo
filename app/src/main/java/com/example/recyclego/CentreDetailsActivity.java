
package com.example.recyclego;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class CentreDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_CENTRE_NAME = "centre_name";
    public static final String EXTRA_CENTRE_LOCATION = "centre_location";
    public static final String EXTRA_CENTRE_MATERIALS = "centre_materials";
    public static final String EXTRA_CENTRE_IMAGE = "centre_image";
    public static final String EXTRA_DESTINATION_ADDRESS = "destination_address";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_centre_details);

        ImageView imgCentre = findViewById(R.id.imgCentre);
        TextView txtCentreName = findViewById(R.id.txtCentreName);
        TextView txtCentreLocation = findViewById(R.id.txtCentreLocation);
        TextView txtCentreMaterials = findViewById(R.id.txtCentreMaterials);
        Button btnGetDirections = findViewById(R.id.btnGetDirections);

        String centreName = getIntent().getStringExtra(EXTRA_CENTRE_NAME);
        String centreLocation = getIntent().getStringExtra(EXTRA_CENTRE_LOCATION);
        String centreMaterials = getIntent().getStringExtra(EXTRA_CENTRE_MATERIALS);
        String destinationAddress = getIntent().getStringExtra(EXTRA_DESTINATION_ADDRESS);

        txtCentreName.setText(
                centreName != null ? centreName : "Recycling Centre"
        );

        txtCentreLocation.setText(
                centreLocation != null ? centreLocation : "Location unavailable"
        );

        txtCentreMaterials.setText(
                centreMaterials != null ? centreMaterials : "Materials not available"
        );

        int imageResId = getIntent().getIntExtra(EXTRA_CENTRE_IMAGE, 0);

        if (imageResId != 0) {
            imgCentre.setImageResource(imageResId);
        }


        btnGetDirections.setOnClickListener(view -> {

            if (centreName == null || centreName.trim().isEmpty()) {
                Toast.makeText(
                        this,
                        "Destination unavailable",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            String destination = centreName;

            if (centreLocation != null && !centreLocation.trim().isEmpty()) {
                destination += ", " + centreLocation;
            }

            String url = "https://www.google.com/maps/dir/?api=1"
                    + "&destination=" + Uri.encode(destination)
                    + "&travelmode=driving";

            Intent intent = new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(url)
            );

            startActivity(intent);
        });

    }
}
