package com.example.luxevistaresort;

import java.util.UUID;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class RoomDetailsActivity extends AppCompatActivity {

    private static final String TAG = "RoomDetailsActivity";
    private ImageView imageViewRoomDetails;
    private TextView textViewRoomTypeDetails;
    private TextView textViewPriceDetails;
    private TextView textViewDescriptionDetails;
    private Button buttonBookNow;
    private DatabaseHelper databaseHelper;
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_details);

        databaseHelper = new DatabaseHelper(this);
        userEmail = getIntent().getStringExtra("USER_EMAIL");

        imageViewRoomDetails = findViewById(R.id.imageViewRoomDetails);
        textViewRoomTypeDetails = findViewById(R.id.textViewRoomTypeDetails);
        textViewPriceDetails = findViewById(R.id.textViewPriceDetails);
        textViewDescriptionDetails = findViewById(R.id.textViewDescriptionDetails);
        buttonBookNow = findViewById(R.id.buttonBookNow);

        if (userEmail == null || userEmail.isEmpty()) {
            Log.e(TAG, "onCreate: User email is null or empty!");
            Toast.makeText(this, "Error: User not logged in. Cannot book room.", Toast.LENGTH_SHORT).show();
            if (buttonBookNow != null) {
                buttonBookNow.setEnabled(false);
            }
        }


        int roomIndex = getIntent().getIntExtra("ROOM_INDEX", -1);

        if (roomIndex >= 0 && roomIndex < RoomListActivity.roomList.size()) {
            Room selectedRoom = RoomListActivity.roomList.get(roomIndex);
            imageViewRoomDetails.setImageResource(selectedRoom.getImageResourceId());
            textViewRoomTypeDetails.setText(selectedRoom.getRoomType());
            textViewPriceDetails.setText("RS." + String.format("%.2f", selectedRoom.getPricePerNight()));
            textViewDescriptionDetails.setText(selectedRoom.getDescription());

            // Set the OnClickListener for the Book Now button
            if (buttonBookNow != null) {
                buttonBookNow.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Log.d(TAG, "Book Now button clicked");
                        if (userEmail != null && !userEmail.isEmpty()) {
                            String roomType = selectedRoom.getRoomType();
                            String confirmationId = UUID.randomUUID().toString().substring(0, 8);

                            Booking booking = new Booking("Room", roomType, null, confirmationId);
                            Log.d(TAG, "Attempting to add room booking: " + booking.toString() + " for user: " + userEmail);

                            if (databaseHelper.addBooking(booking, userEmail)) {
                                Toast.makeText(RoomDetailsActivity.this,
                                        roomType + " booked! Confirmation ID: " + confirmationId,
                                        Toast.LENGTH_SHORT).show();
                                Log.d(TAG, "onClick: Room booked successfully.");
                            } else {
                                Toast.makeText(RoomDetailsActivity.this,
                                        "Booking failed",
                                        Toast.LENGTH_SHORT).show();
                                Log.e(TAG, "onClick: Room booking failed.");
                            }
                        } else {
                            Toast.makeText(RoomDetailsActivity.this, "User not logged in. Cannot book.", Toast.LENGTH_SHORT).show();
                            Log.e(TAG, "onClick: Booking attempted without logged-in user.");
                        }
                    }
                });
            } else {
                Log.e(TAG, "onCreate: buttonBookNow is null. Check your layout file (activity_room_details.xml) for @id/buttonBookNow");
            }

        } else {
            Log.e(TAG, "onCreate: Invalid room index: " + roomIndex);
            Toast.makeText(this, "Error loading room details.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}