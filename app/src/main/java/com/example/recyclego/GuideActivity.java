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

public class GuideActivity extends BaseActivity {
    public void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_guide);
        click(R.id.back, this::back);
    }
}