package com.example.luxevistaresort;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MyBookingsActivity extends AppCompatActivity {

    private static final String TAG = "MyBookingsActivity";
    private RecyclerView recyclerViewMyBookings;
    private BookingAdapter bookingAdapter;
    private List<Booking> myBookingList;
    private DatabaseHelper databaseHelper;
    private String userEmail;
    private TextView textViewNoBookings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_bookings);

        databaseHelper = new DatabaseHelper(this);
        userEmail = getIntent().getStringExtra("USER_EMAIL");

        // Initialize views
        recyclerViewMyBookings = findViewById(R.id.recyclerViewMyBookings);
        textViewNoBookings = findViewById(R.id.textViewNoBookings);

        // Set layout manager
        recyclerViewMyBookings.setLayoutManager(new LinearLayoutManager(this));

        if (userEmail != null && !userEmail.isEmpty()) {
            Log.d(TAG, "onCreate: User email received: " + userEmail);
            // Get bookings from database
            myBookingList = databaseHelper.getBookingsByUser(userEmail);

            // Check if bookings are empty
            if (myBookingList.isEmpty()) {
                Log.d(TAG, "onCreate: No bookings found for user: " + userEmail);
                // Show empty state
                textViewNoBookings.setVisibility(View.VISIBLE);
                recyclerViewMyBookings.setVisibility(View.GONE);
            } else {
                Log.d(TAG, "onCreate: Bookings found: " + myBookingList.size() + " for user: " + userEmail);
                // Show bookings list
                textViewNoBookings.setVisibility(View.GONE);
                recyclerViewMyBookings.setVisibility(View.VISIBLE);

                // Setup adapter
                bookingAdapter = new BookingAdapter(myBookingList);
                recyclerViewMyBookings.setAdapter(bookingAdapter);
            }
        } else {
            Log.e(TAG, "onCreate: User email is null or empty!");
            Toast.makeText(this, "User not logged in.", Toast.LENGTH_SHORT).show();
            textViewNoBookings.setText("Error loading bookings. Please log in again.");
            textViewNoBookings.setVisibility(View.VISIBLE);
            recyclerViewMyBookings.setVisibility(View.GONE);
        }
    }
}