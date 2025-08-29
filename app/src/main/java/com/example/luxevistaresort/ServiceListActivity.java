package com.example.luxevistaresort;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class ServiceListActivity extends AppCompatActivity {

    private RecyclerView recyclerViewServices;
    private ServiceAdapter serviceAdapter;
    public static List<Service> serviceList; // Consider making this non-static if data is user-specific
    private String userEmail; // Added to potentially hold user email

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service_list);

        recyclerViewServices = findViewById(R.id.recyclerViewServices);
        recyclerViewServices.setLayoutManager(new LinearLayoutManager(this));

        // Get user email from intent
        userEmail = getIntent().getStringExtra("USER_EMAIL"); // Retrieve user email

        // Create a list of sample services (replace with your actual data later)
        if (serviceList == null) { // Initialize only once
            serviceList = new ArrayList<>();
            serviceList.add(new Service("Aromatherapy Massage", "Relaxing full-body massage with essential oils.", 15000.00, "Spa", "Daily 10 AM - 7 PM", "60 minutes", R.drawable.spapic));
            serviceList.add(new Service("Fine Dining Experience", "Exquisite multi-course meal at our signature restaurant.", 12000.00, "Dining", "Daily 7 PM - 10 PM", "2 hours", R.drawable.fine_dining));
            serviceList.add(new Service("Guided Beach Tour", "Explore the beautiful coastline with our expert guide.", 40000.00, "Activity", "Daily 9 AM & 2 PM", "3 hours", R.drawable.beach));
            serviceList.add(new Service("Poolside Cabana", "Stay calm and relax your day", 240000.00, "Activity", "Daily 9 AM & 11 PM", "Full day", R.drawable.pocaba));
            serviceList.add(new Service("Water Sport Experience", "Enjoy a private cabana by the pool.", 60000.00, "Cabana", "Daily 9 AM - 6 PM", "Full day", R.drawable.water));
            // Add more services here
        }


        serviceAdapter = new ServiceAdapter(this, serviceList); // Pass context
        recyclerViewServices.setAdapter(serviceAdapter);
    }

    // Optional: Add a method to get user email if needed by the adapter
    public String getUserEmail() {
        return userEmail;
    }
}