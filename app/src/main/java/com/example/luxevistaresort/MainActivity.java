package com.example.luxevistaresort;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

// Remove the following imports if you are not using RecyclerView, ArrayList, or List elsewhere in this file
// import androidx.recyclerview.widget.RecyclerView;
// import java.util.ArrayList;
// import java.util.List;


public class MainActivity extends AppCompatActivity {

    private static final String CHANNEL_ID = "luxe_vista_notifications";
    private static final int NOTIFICATION_ID = 1;
    private static final String TAG = "MainActivity";

    private TextView textViewLoggedInEmail;
    private Button buttonProfile;
    private Button buttonViewRooms;
    private Button buttonViewServices;
    private Button buttonMyBookings;

    // If DatabaseHelper is not used directly in MainActivity, you can remove this variable:
    private DatabaseHelper databaseHelper;
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize DatabaseHelper if you need it in MainActivity for other purposes:
        // databaseHelper = new DatabaseHelper(this);

        userEmail = getIntent().getStringExtra("USER_EMAIL");

        textViewLoggedInEmail = findViewById(R.id.textViewLoggedInEmail);
        buttonProfile = findViewById(R.id.buttonProfile);
        buttonViewRooms = findViewById(R.id.buttonViewRooms);
        buttonViewServices = findViewById(R.id.buttonViewServices);
        buttonMyBookings = findViewById(R.id.buttonMyBookings);


        if (userEmail != null && !userEmail.isEmpty()) {
            textViewLoggedInEmail.setText("Logged in as: " + userEmail);
            // Show the promotion notification when the user logs in
            showPromotionNotification();
        } else {
            textViewLoggedInEmail.setText("User not logged in");
            // Optionally, handle the case where the user email is not available
        }

        // Set up your button click listeners as they were before:
        buttonProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
                intent.putExtra("USER_EMAIL", userEmail);
                startActivity(intent);
            }
        });

        buttonViewRooms.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, RoomListActivity.class);
                intent.putExtra("USER_EMAIL", userEmail); // Pass user email to RoomListActivity
                startActivity(intent);
            }
        });

        buttonViewServices.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, ServiceListActivity.class);
                intent.putExtra("USER_EMAIL", userEmail); // Pass user email to ServiceListActivity
                startActivity(intent);
            }
        });

        buttonMyBookings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, MyBookingsActivity.class);
                intent.putExtra("USER_EMAIL", userEmail); // Correctly pass user email to MyBookingsActivity
                startActivity(intent);
            }
        });


        // --- Notification Setup ---

        // Create Notification Channel (required for Android 8.0+)
        createNotificationChannel();

        // --- End Notification Setup ---
    }

    // --- Notification Methods ---

    private void createNotificationChannel() {
        // Create the NotificationChannel, but only on API 26+ because
        // the NotificationChannel class is new and not in the support library
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Define these strings in your res/values/strings.xml file
            CharSequence name = getString(R.string.channel_name);
            String description = getString(R.string.channel_description);
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);
            // Register the channel with the system; you can't change the importance
            // or other notification behaviors after this
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }

    private void showPromotionNotification() {
        // --- Check for notification permission (required for Android 13+) ---
        // You also need to add the permission to your AndroidManifest.xml:
        // <uses-permission android:name="android.permission.POST_NOTIFICATIONS"/>
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {

            // Request the permission if it hasn't been granted
            ActivityCompat.requestPermissions(this,
                    new String[]{android.Manifest.permission.POST_NOTIFICATIONS},
                    1); // You can use any integer for the request code
            // Note: The notification will not be shown immediately after granting permission
            // here. It will be shown on the next login or app launch.
            Log.w(TAG, "Notification permission not granted. Requesting permission.");
            return; // Exit the method as we don't have permission yet
        }
        // --- End Permission Check ---


        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification) // **IMPORTANT:** Replace with your notification icon resource (e.g., R.drawable.my_notification_icon)
                .setContentTitle("Special Offer from LuxeVista Resort!") // Notification Title
                .setContentText("Enjoy a 10% discount on all spa services this week! Log in to your profile to learn more.") // Promotional Message
                .setPriority(NotificationCompat.PRIORITY_DEFAULT) // Set the priority
                .setAutoCancel(true); // Make the notification disappear when tapped


        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        // Show the notification
        notificationManager.notify(NOTIFICATION_ID, builder.build());
        Log.d(TAG, "Promotion notification shown.");
    }

    // Handle the permission request result (Optional but recommended)
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1) { // Check if the request code matches your permission request code
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Log.d(TAG, "Notification permission granted.");
                // Permission granted, you can now show notifications on subsequent events or if needed again
            } else {
                Log.w(TAG, "Notification permission denied.");
                // Permission denied, handle accordingly (e.g., show a message to the user)
            }
        }
    }

    // --- End Notification Methods ---


    // Keep any other methods you have in your original MainActivity below this line
    // For example, methods related to handling button clicks if they are not set up in onCreate
}