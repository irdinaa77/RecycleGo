
package com.example.recyclego;

import android.os.Bundle;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;

import android.widget.ImageView;

import androidx.appcompat.app.AlertDialog;

import com.google.firebase.database.DataSnapshot;

public class LogDetailsActivity extends BaseActivity {

    private String recordKey;
    private ImageView photoView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_log_details);

        if (!signed()) {
            return;
        }

        recordKey = getIntent().getStringExtra("key");

        photoView = findViewById(R.id.photo);

        if (recordKey == null || recordKey.isEmpty()) {
            toast("Record not found.");
            finish();
            return;
        }

        // Load selected recycling record
        loadRecord();

        // Edit record
        click(R.id.edit, this::editRecord);

        // Delete record
        click(R.id.delete, this::confirmDelete);

        // Back button
        click(R.id.back, this::back);
    }

    private void loadRecord() {

        own("recycling_logs")
                .child(recordKey)
                .get()
                .addOnSuccessListener(snapshot -> {

                    if (!snapshot.exists()) {
                        toast("Record not found.");
                        finish();
                        return;
                    }

                    text(
                            R.id.material,
                            val(snapshot, "materialType")
                    );

                    text(
                            R.id.weight,
                            val(snapshot, "weight") + " kg"
                    );

                    text(
                            R.id.notes,
                            val(snapshot, "notes")
                    );

                    String image = val(snapshot, "imageBase64");

                    displayImage(image);

                })
                .addOnFailureListener(this::error);
    }

    private void displayImage(String encodedImage) {

        if (encodedImage == null || encodedImage.isEmpty()) {
            photoView.setImageResource(
                    android.R.drawable.ic_menu_gallery
            );
            return;
        }

        try {

            byte[] imageBytes = Base64.decode(
                    encodedImage,
                    Base64.DEFAULT
            );

            Bitmap bitmap = BitmapFactory.decodeByteArray(
                    imageBytes,
                    0,
                    imageBytes.length
            );

            if (bitmap != null) {
                photoView.setImageBitmap(bitmap);
            }

        } catch (IllegalArgumentException e) {
            toast("Unable to display saved photo.");
        }
    }

    private void editRecord() {

        Intent intent = new Intent(
                LogDetailsActivity.this,
                AddLogActivity.class
        );

        intent.putExtra("key", recordKey);

        startActivity(intent);
    }

    private void confirmDelete() {

        new AlertDialog.Builder(this)
                .setTitle("Delete Recycling Record")
                .setMessage(
                        "Are you sure you want to delete this record?"
                )
                .setPositiveButton("Delete", (dialog, which) -> {
                    deleteRecord();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteRecord() {

        own("recycling_logs")
                .child(recordKey)
                .removeValue()
                .addOnSuccessListener(result -> {

                    toast("Record deleted successfully.");
                    finish();

                })
                .addOnFailureListener(this::error);
    }
}
