
package com.example.recyclego;

import android.app.Activity;
import android.content.Intent;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.FirebaseDatabase;

public class BaseActivity extends Activity {

    // Firebase Authentication
    protected FirebaseAuth auth = FirebaseAuth.getInstance();

    // Firebase Realtime Database
    protected DatabaseReference db =
            FirebaseDatabase.getInstance().getReference();

    // Get current user's ID
    protected String uid() {
        if (auth.getCurrentUser() == null) {
            return "";
        }

        return auth.getCurrentUser().getUid();
    }

    // Access data belonging to current user
    protected DatabaseReference own(String node) {
        return db.child(node).child(uid());
    }

    // Navigate to another activity
    protected void go(Class<?> activity) {
        Intent intent = new Intent(this, activity);
        startActivity(intent);
    }

    // Button click helper
    protected void click(int id, Runnable action) {
        findViewById(id).setOnClickListener(
                view -> action.run()
        );
    }

    // Get input text
    protected String input(int id) {
        return ((EditText) findViewById(id))
                .getText().toString().trim();
    }

    // Display text
    protected void text(int id, String value) {
        ((TextView) findViewById(id)).setText(value);
    }

    // Display short message
    protected void toast(String message) {
        Toast.makeText(
                this,
                message,
                Toast.LENGTH_SHORT
        ).show();
    }

    // Display error message
    protected void error(Exception exception) {
        toast(exception.getMessage());
    }

    // Return to previous page
    protected void back() {
        finish();
    }

    // Check login status
    protected boolean signed() {

        if (auth.getCurrentUser() != null) {
            return true;
        }

        go(LoginActivity.class);
        finish();

        return false;
    }

    // Retrieve Firebase value as String
    protected String val(DataSnapshot snapshot, String key) {

        Object value = snapshot.child(key).getValue();

        return value == null ? "" : value.toString();
    }

    // Show successful save message
    protected void saved() {
        toast("Saved successfully.");
        finish();
    }
}

