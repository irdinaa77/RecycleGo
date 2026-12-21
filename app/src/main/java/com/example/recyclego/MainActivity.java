
package com.example.recyclego;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    Button btnExploreMap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnExploreMap = findViewById(R.id.btnExploreMap);

        btnExploreMap.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    MapActivity.class
            );

            startActivity(intent);
        });
    }
}
