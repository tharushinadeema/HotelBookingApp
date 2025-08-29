package com.example.luxevistaresort;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class RoomListActivity extends AppCompatActivity {

    private RecyclerView recyclerViewRooms;
    private RoomAdapter roomAdapter;
    public static List<Room> roomList; // Consider making this non-static if data is user-specific
    private Spinner spinnerRoomTypeFilter;
    private EditText editTextMaxPrice;
    private Button buttonApplyFilters;
    private List<Room> originalRoomList;
    private Spinner spinnerSortBy;
    private String userEmail; // Added to potentially hold user email

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_list);

        // Initialize views
        recyclerViewRooms = findViewById(R.id.recyclerViewRooms);
        recyclerViewRooms.setLayoutManager(new LinearLayoutManager(this));
        spinnerRoomTypeFilter = findViewById(R.id.spinnerRoomTypeFilter);
        editTextMaxPrice = findViewById(R.id.editTextMaxPrice);
        buttonApplyFilters = findViewById(R.id.buttonApplyFilters);
        spinnerSortBy = findViewById(R.id.spinnerSortBy);

        // Get user email from intent
        userEmail = getIntent().getStringExtra("USER_EMAIL"); // Retrieve user email


        // Create a list of sample rooms
        if (roomList == null) { // Initialize only once
            roomList = new ArrayList<>();
            roomList.add(new Room("Ocean View Suite", "Luxurious suite featuring a king-size bed and stunning ocean views.", 25000.00, true, R.drawable.ocean));
            roomList.add(new Room("Deluxe Room", "Spacious room with a king-size bed and modern amenities.", 15000.00, true, R.drawable.deluxe));
            roomList.add(new Room("Standard Double", "Cozy room with a comfortable double bed.", 12000.00, false, R.drawable.standered));
            roomList.add(new Room("Ocean View Suite", "Luxury suite offering a king-size bed and direct views of the sea.", 28000.00, true, R.drawable.ocean1));
            roomList.add(new Room("Deluxe Room", "Elegant room with a king-size bed and premium comforts.", 16000.00, true, R.drawable.delu));
        }


        originalRoomList = new ArrayList<>(roomList);
        // Populate the room type filter spinner
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
                new String[]{"All", "Ocean View Suite", "Deluxe Room", "Standard Double"});
        spinnerRoomTypeFilter.setAdapter(typeAdapter);

        // Populate the sort by spinner
        ArrayAdapter<String> sortAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Default", "Price: Low to High", "Price: High to Low", "Availability"});
        spinnerSortBy.setAdapter(sortAdapter);

        // Set up the initial adapter
        roomAdapter = new RoomAdapter(this, roomList); // Pass context
        recyclerViewRooms.setAdapter(roomAdapter);

        // Set click listener for the apply filters button
        buttonApplyFilters.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                applyFilters();
            }
        });

        // Set item selected listener for the sort by spinner
        spinnerSortBy.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                sortRooms(parent.getItemAtPosition(position).toString());
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Do nothing
            }
        });
    }

    private void applyFilters() {
        String selectedRoomType = spinnerRoomTypeFilter.getSelectedItem().toString();
        String maxPriceStr = editTextMaxPrice.getText().toString().trim();
        double maxPrice = Double.MAX_VALUE;

        if (!TextUtils.isEmpty(maxPriceStr)) {
            try {
                maxPrice = Double.parseDouble(maxPriceStr);
            } catch (NumberFormatException e) {
                editTextMaxPrice.setError("Invalid price");
                return;
            }
        }

        double finalMaxPrice = maxPrice;
        List<Room> filteredList = originalRoomList.stream()
                .filter(room -> (selectedRoomType.equals("All") || room.getRoomType().equals(selectedRoomType)))
                .filter(room -> room.getPricePerNight() <= finalMaxPrice)
                .collect(Collectors.toList());

        roomList.clear();
        roomList.addAll(filteredList);
        sortRooms(spinnerSortBy.getSelectedItem().toString()); // Apply current sort after filtering
    }

    private void sortRooms(String sortBy) {
        switch (sortBy) {
            case "Price: Low to High":
                roomList.sort(Comparator.comparingDouble(Room::getPricePerNight));
                break;
            case "Price: High to Low":
                roomList.sort(Comparator.comparingDouble(Room::getPricePerNight).reversed());
                break;
            case "Availability":
                roomList.sort(Comparator.comparing(Room::isAvailable).reversed()); // Available rooms first
                break;
            default: // "Default" or any other case, revert to the original order after filtering
                // We don't have a way to easily revert to the absolute original order
                // after filtering and multiple sorts. A better approach might be to
                // keep the filtered list and sort it. For this simple example, we'll
                // just rely on the order after filtering.
                break;
        }
        roomAdapter.notifyDataSetChanged();
    }

    // Optional: Add a method to get user email if needed by the adapter
    public String getUserEmail() {
        return userEmail;
    }
}