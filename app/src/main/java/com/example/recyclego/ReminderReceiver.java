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

public class ReminderReceiver extends BroadcastReceiver {
    public void onReceive(Context c, Intent i) {
        FirebaseUser u = FirebaseAuth.getInstance().getCurrentUser();
        if (u == null || !u.getUid().equals(i.getStringExtra("uid"))) return;
        NotificationManager n = c.getSystemService(NotificationManager.class);
        if (Build.VERSION.SDK_INT >= 26) {
            n.createNotificationChannel(new NotificationChannel(
                    "recycle", "Recycling reminders", NotificationManager.IMPORTANCE_DEFAULT));
        }
        if (Build.VERSION.SDK_INT >= 33 && c.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != 0) return;
        Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(c, "recycle")
                : new Notification.Builder(c);
        n.notify(i.getDataString().hashCode(), b
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("RecycleGo")
                .setContentText(i.getStringExtra("title"))
                .setAutoCancel(true)
                .build());
    }
}