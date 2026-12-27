
package com.example.recyclego;

import android.os.Bundle;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.provider.MediaStore;
import android.util.Base64;

import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.DataSnapshot;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class AddLogActivity extends BaseActivity {

    private final String[] types = {
            "Paper", "Plastic", "Glass", "Metal", "E-waste"
    };

    private String image = "";
    private long date = System.currentTimeMillis();
    private DatabaseReference ref;

    private Spinner materialSpinner;
    private ImageView photoPreview;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_log);

        if (!signed()) {
            return;
        }

        materialSpinner = findViewById(R.id.material);
        photoPreview = findViewById(R.id.photo);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                types
        );

        materialSpinner.setAdapter(adapter);

        // Check whether the user is editing an existing record
        String key = getIntent().getStringExtra("key");

        if (key == null) {
            ref = own("recycling_logs").push();
        } else {
            ref = own("recycling_logs").child(key);
            loadExistingRecord();
        }

        // Camera button
        click(R.id.camera, this::openCamera);

        // Save button
        click(R.id.save, this::saveRecord);

        // Back button
        click(R.id.back, this::back);
    }

    private void openCamera() {
        try {
            Intent cameraIntent = new Intent(
                    MediaStore.ACTION_IMAGE_CAPTURE
            );

            startActivityForResult(cameraIntent, 20);

        } catch (Exception e) {
            toast("Camera is not available.");
        }
    }

    @Override
    protected void onActivityResult(
            int requestCode,
            int resultCode,
            Intent data
    ) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 20 &&
                resultCode == RESULT_OK &&
                data != null &&
                data.getExtras() != null) {

            Bitmap bitmap = (Bitmap) data.getExtras().get("data");

            if (bitmap != null) {
                saveImage(bitmap);
            }
        }
    }

    private void saveImage(Bitmap bitmap) {

        ByteArrayOutputStream output = new ByteArrayOutputStream();

        bitmap.compress(
                Bitmap.CompressFormat.JPEG,
                75,
                output
        );

        byte[] imageBytes = output.toByteArray();

        image = Base64.encodeToString(
                imageBytes,
                Base64.NO_WRAP
        );

        photoPreview.setImageBitmap(bitmap);
    }

    private void loadExistingRecord() {

        findViewById(R.id.save).setEnabled(false);

        ref.get().addOnSuccessListener(snapshot -> {

            String material = val(snapshot, "materialType");

            int position = Arrays.asList(types).indexOf(material);

            if (position >= 0) {
                materialSpinner.setSelection(position);
            }

            text(
                    R.id.weight,
                    val(snapshot, "weight")
            );

            text(
                    R.id.notes,
                    val(snapshot, "notes")
            );

            image = val(snapshot, "imageBase64");

            Object savedDate = snapshot.child("date").getValue();

            if (savedDate instanceof Number) {
                date = ((Number) savedDate).longValue();
            }

            displaySavedImage();

            findViewById(R.id.save).setEnabled(true);

        }).addOnFailureListener(this::error);
    }

    private void displaySavedImage() {

        if (!image.isEmpty()) {

            byte[] imageBytes = Base64.decode(
                    image,
                    Base64.DEFAULT
            );

            Bitmap bitmap = BitmapFactory.decodeByteArray(
                    imageBytes,
                    0,
                    imageBytes.length
            );

            if (bitmap != null) {
                photoPreview.setImageBitmap(bitmap);
            }
        }
    }

    private void saveRecord() {

        String weightText = input(R.id.weight);

        double weight;

        try {
            weight = Double.parseDouble(weightText);

        } catch (NumberFormatException e) {
            toast("Please enter a valid recycling weight.");
            return;
        }

        if (weight <= 0 ||
                Double.isNaN(weight) ||
                Double.isInfinite(weight)) {

            toast("Weight must be greater than zero.");
            return;
        }

        Map<String, Object> record = new HashMap<>();

        record.put(
                "materialType",
                materialSpinner.getSelectedItem().toString()
        );

        record.put("weight", weight);
        record.put("notes", input(R.id.notes));
        record.put("imageBase64", image);
        record.put("date", date);

        ref.setValue(record)
                .addOnSuccessListener(result -> saved())
                .addOnFailureListener(this::error);
    }
}
