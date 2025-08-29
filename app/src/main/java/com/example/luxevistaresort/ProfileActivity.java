package com.example.luxevistaresort;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.DatePicker;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

public class ProfileActivity extends AppCompatActivity {

    private EditText editTextProfileName;
    private TextView textViewProfileEmail, textViewBookingHistory, textViewTravelDates;
    private Button buttonManageProfile, buttonManageTravel, buttonLogout;
    private DatabaseHelper databaseHelper;
    private String userEmail;

    private String travelFromDate = "2025-05-01";
    private String travelToDate = "2025-05-07";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        databaseHelper = new DatabaseHelper(this);
        userEmail = getIntent().getStringExtra("USER_EMAIL");
        User user = databaseHelper.getUser(userEmail);

        editTextProfileName = findViewById(R.id.editTextProfileName);
        textViewProfileEmail = findViewById(R.id.textViewProfileEmail);
        textViewBookingHistory = findViewById(R.id.textViewBookingHistory);
        textViewTravelDates = findViewById(R.id.textViewTravelDates);
        buttonManageProfile = findViewById(R.id.buttonManageProfile);
        buttonManageTravel = findViewById(R.id.buttonManageTravel);
        buttonLogout = findViewById(R.id.buttonLogout);

        if (user != null) {
            editTextProfileName.setText(user.getName());
            textViewProfileEmail.setText(user.getEmail());
        }

        textViewBookingHistory.setText("- 2024-12-15: Ocean View Suite\n- 2025-01-10: Deluxe Spa Room");
        updateTravelDatesText();

        buttonManageProfile.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, ManageProfileActivity.class);
            intent.putExtra("USER_EMAIL", userEmail);
            startActivity(intent);
        });

        buttonManageTravel.setOnClickListener(v -> showDateRangeDialog());

        buttonLogout.setOnClickListener(v -> {
            Toast.makeText(this, "Logged out!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void updateTravelDatesText() {
        textViewTravelDates.setText("From: " + travelFromDate + "\nTo: " + travelToDate);
    }

    private void showDateRangeDialog() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog fromDatePicker = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            travelFromDate = year + "-" + (month + 1) + "-" + dayOfMonth;

            DatePickerDialog toDatePicker = new DatePickerDialog(ProfileActivity.this, (view1, y, m, d) -> {
                travelToDate = y + "-" + (m + 1) + "-" + d;
                updateTravelDatesText();
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
            toDatePicker.show();

        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));

        fromDatePicker.show();
    }
}
