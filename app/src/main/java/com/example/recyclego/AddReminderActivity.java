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

public class AddReminderActivity extends BaseActivity {
    public void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_add_reminder);
        if (!signed()) return;
        c.add(Calendar.HOUR, 1);
        c.set(Calendar.SECOND, 0);
        showTime();
        String key = getIntent().getStringExtra("key");
        ref = key == null ? own("reminders").push() : own("reminders").child(key);
        if (key != null) {
            findViewById(R.id.save).setEnabled(false);
            ref.get().addOnSuccessListener(d -> {
                text(R.id.title, val(d, "title"));
                Long t = d.child("time").getValue(Long.class);
                if (t != null) c.setTimeInMillis(t);
                showTime();
                findViewById(R.id.save).setEnabled(true);
            }).addOnFailureListener(this::error);
        }
        click(R.id.date, () -> new DatePickerDialog(
                this, (v, y, m, d) -> { c.set(y, m, d); showTime(); },
                c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show());
        click(R.id.time, () -> new TimePickerDialog(
                this, (v, h, m) -> { c.set(Calendar.HOUR_OF_DAY, h); c.set(Calendar.MINUTE, m); showTime(); },
                c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show());
        click(R.id.back, this::back);
        click(R.id.save, () -> {
            if (input(R.id.title).isEmpty() || c.getTimeInMillis() <= System.currentTimeMillis()) {
                toast("Enter title and future time");
                return;
            }
            if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != 0) {
                requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 30);
                toast("Allow notifications, then save again");
                return;
            }
            String title = input(R.id.title);
            Map<String, Object> data = new HashMap<>();
            data.put("title", title);
            data.put("time", c.getTimeInMillis());
            ref.setValue(data).addOnSuccessListener(x -> {
                alarm(this, uid(), ref.getKey(), title, c.getTimeInMillis(), false);
                saved();
            }).addOnFailureListener(this::error);
        });
    }

    Calendar c = Calendar.getInstance();
    DatabaseReference ref;

    void showTime() {
        text(R.id.selected, new Date(c.getTimeInMillis()).toString());
    }

    static void alarm(Context a, String uid, String key, String title, long time, boolean cancel) {
        Intent i = new Intent(a, ReminderReceiver.class)
                .setData(Uri.parse("recyclego://reminder/" + uid + "/" + key))
                .putExtra("uid", uid)
                .putExtra("title", title);
        PendingIntent pi = PendingIntent.getBroadcast(
                a, 0, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        AlarmManager am = (AlarmManager) a.getSystemService(Context.ALARM_SERVICE);
        if (cancel) am.cancel(pi);
        else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, pi);
    }
}