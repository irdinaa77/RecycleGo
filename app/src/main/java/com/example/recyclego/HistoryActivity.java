
package com.example.recyclego;

import android.os.Bundle;
import android.content.Intent;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import com.google.firebase.database.DataSnapshot;

import java.util.ArrayList;

public class HistoryActivity extends BaseActivity {

    private ArrayList<DataSnapshot> rows = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        if (!signed()) {
            return;
        }

        // Open Add Recycling Record page
        click(R.id.add, () -> go(AddLogActivity.class));

        // Return to previous page
        click(R.id.back, this::back);

        // Open selected recycling record
        ListView list = findViewById(R.id.list);

        list.setOnItemClickListener((parent, view, position, id) -> {

            DataSnapshot selectedRecord = rows.get(position);

            Intent intent = new Intent(
                    HistoryActivity.this,
                    LogDetailsActivity.class
            );

            intent.putExtra("key", selectedRecord.getKey());

            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (auth.getCurrentUser() == null) {
            return;
        }

        loadHistory();
    }

    private void loadHistory() {

        own("recycling_logs")
                .get()
                .addOnSuccessListener(snapshot -> {

                    rows.clear();

                    ArrayList<String> labels = new ArrayList<>();

                    for (DataSnapshot record : snapshot.getChildren()) {

                        rows.add(record);

                        String material = val(record, "materialType");
                        String weight = val(record, "weight");

                        labels.add(
                                material + " • " + weight + " kg"
                        );
                    }

                    ListView list = findViewById(R.id.list);

                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            this,
                            android.R.layout.simple_list_item_1,
                            labels
                    );

                    list.setAdapter(adapter);

                })
                .addOnFailureListener(this::error);
    }
}
