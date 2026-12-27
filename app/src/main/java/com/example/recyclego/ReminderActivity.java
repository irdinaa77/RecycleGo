package com.example.recyclego;

import android.app.*;
import android.os.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.graphics.*;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.*;
import android.widget.*;
import android.location.Location;
import com.google.firebase.auth.*;
import com.google.firebase.database.*;
import com.google.android.gms.maps.*;
import com.google.android.gms.maps.model.*;
import com.google.android.gms.location.*;
import java.util.*;
import java.text.*;

public class ReminderActivity extends BaseActivity {
    public void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_reminder);
        if (!signed()) return;
        click(R.id.add, () -> go(AddReminderActivity.class));
        click(R.id.back, this::back);
        ((ListView) findViewById(R.id.list)).setOnItemClickListener((a, v, pos, id) -> {
            DataSnapshot d = rows.get(pos);
            new AlertDialog.Builder(this)
                    .setTitle(val(d, "title"))
                    .setItems(new String[]{"Edit", "Delete"}, (dialog, which) -> {
                        if (which == 0) {
                            startActivity(new Intent(this, AddReminderActivity.class).putExtra("key", d.getKey()));
                        } else {
                            new AlertDialog.Builder(this)
                                    .setMessage("Delete reminder?")
                                    .setPositiveButton("Delete", (x, y) -> d.getRef().removeValue().addOnSuccessListener(z -> {
                                        AddReminderActivity.alarm(this, uid(), d.getKey(), "", 0, true);
                                        load();
                                    }).addOnFailureListener(this::error))
                                    .setNegativeButton("Cancel", null)
                                    .show();
                        }
                    })
                    .show();
        });
    }

    ArrayList<DataSnapshot> rows = new ArrayList<>();

    protected void onResume() {
        super.onResume();
        if (auth.getCurrentUser() != null) load();
    }

    void load() {
        own("reminders").get().addOnSuccessListener(d -> {
            rows.clear();
            ArrayList<String> labels = new ArrayList<>();
            for (DataSnapshot x : d.getChildren()) {
                rows.add(x);
                Long t = x.child("time").getValue(Long.class);
                labels.add(val(x, "title") + "\n" + (t == null ? "" : new Date(t).toString()));
            }
            ((ListView) findViewById(R.id.list)).setAdapter(
                    new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, labels));
        }).addOnFailureListener(this::error);
    }
}