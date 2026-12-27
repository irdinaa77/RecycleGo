
package com.example.recyclego;

import android.os.Bundle;

import com.google.firebase.database.DataSnapshot;

import java.util.Locale;

public class HomeActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Check whether the user is logged in
        if (!signed()) {
            return;
        }

        // Dashboard navigation buttons
        click(R.id.centres, () -> go(MapActivity.class));

        click(R.id.add, () -> go(AddLogActivity.class));

        click(R.id.history, () -> go(HistoryActivity.class));

        click(R.id.reminders, () -> go(ReminderActivity.class));

        click(R.id.guide, () -> go(GuideActivity.class));

        click(R.id.profile, () -> go(ProfileActivity.class));

        // Welcome message
        text(R.id.welcome, "Welcome to RecycleGo!\nSmall Actions, Big Impact.");
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Check login status before loading statistics
        if (auth.getCurrentUser() == null) {
            return;
        }

        loadRecyclingStatistics();
    }

    private void loadRecyclingStatistics() {

        // Retrieve recycling records belonging to the logged-in user
        own("recycling_logs")
                .get()
                .addOnSuccessListener(snapshot -> {

                    int totalRecords = 0;
                    double totalWeight = 0;

                    // Calculate total records and recycled weight
                    for (DataSnapshot record : snapshot.getChildren()) {

                        totalRecords++;

                        Double weight = record.child("weight")
                                .getValue(Double.class);

                        if (weight != null) {
                            totalWeight += weight;
                        }
                    }

                    // Display dashboard statistics
                    String statistics =
                            "Recycling Summary\n\n" +
                                    "Total Records: " + totalRecords + "\n" +
                                    "Total Recycled: " +
                                    String.format(Locale.US, "%.2f kg", totalWeight);

                    text(R.id.stats, statistics);

                })
                .addOnFailureListener(this::error);
    }
}
