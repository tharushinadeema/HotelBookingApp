package com.example.luxevistaresort;

import java.util.UUID;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;
import java.util.Locale;
import android.app.DatePickerDialog;


public class ServiceDetailsActivity extends AppCompatActivity {

    private static final String TAG = "ServiceDetailsActivity";
    private ImageView imageViewServiceDetails;
    private TextView textViewServiceNameDetails;
    private TextView textViewServicePriceDetails;
    private TextView textViewServiceAvailabilityDetails;
    private TextView textViewServiceDurationDetails;
    private TextView textViewServiceDescriptionDetails;
    private Button buttonBookService;
    private TextView textViewSelectedDate;
    private Button buttonPickDate;
    private TextView textViewSelectedTime;
    private Button buttonPickTime;
    private int year, month, day, hour, minute;
    private DatabaseHelper databaseHelper;
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service_details);

        databaseHelper = new DatabaseHelper(this);
        userEmail = getIntent().getStringExtra("USER_EMAIL");

        imageViewServiceDetails = findViewById(R.id.imageViewServiceDetails);
        textViewServiceNameDetails = findViewById(R.id.textViewServiceNameDetails);
        textViewServicePriceDetails = findViewById(R.id.textViewServicePriceDetails);
        textViewServiceAvailabilityDetails = findViewById(R.id.textViewServiceAvailabilityDetails);
        textViewServiceDurationDetails = findViewById(R.id.textViewServiceDurationDetails);
        textViewServiceDescriptionDetails = findViewById(R.id.textViewServiceDescriptionDetails);
        buttonBookService = findViewById(R.id.buttonBookService);
        textViewSelectedDate = findViewById(R.id.textViewSelectedDate);
        buttonPickDate = findViewById(R.id.buttonPickDate);
        textViewSelectedTime = findViewById(R.id.textViewSelectedTime);
        buttonPickTime = findViewById(R.id.buttonPickTime);

        if (userEmail == null || userEmail.isEmpty()) {
            Log.e(TAG, "onCreate: User email is null or empty!");
            Toast.makeText(this, "Error: User not logged in. Cannot book service.", Toast.LENGTH_SHORT).show();
            if (buttonBookService != null) {
                buttonBookService.setEnabled(false);
            }
        }


        int serviceIndex = getIntent().getIntExtra("SERVICE_INDEX", -1);

        if (serviceIndex >= 0 && serviceIndex < ServiceListActivity.serviceList.size()) {
            Service selectedService = ServiceListActivity.serviceList.get(serviceIndex);
            imageViewServiceDetails.setImageResource(selectedService.getImageResourceId());
            textViewServiceNameDetails.setText(selectedService.getName());
            textViewServicePriceDetails.setText("RS." + String.format("%.2f", selectedService.getPrice()));
            textViewServiceAvailabilityDetails.setText("Availability: " + selectedService.getAvailability());
            textViewServiceDurationDetails.setText("Duration: " + selectedService.getDuration());
            textViewServiceDescriptionDetails.setText(selectedService.getDescription());

            // Set up date and time pickers
            if (buttonPickDate != null) {
                buttonPickDate.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        final Calendar c = Calendar.getInstance();
                        year = c.get(Calendar.YEAR);
                        month = c.get(Calendar.MONTH);
                        day = c.get(Calendar.DAY_OF_MONTH);

                        DatePickerDialog datePickerDialog = new DatePickerDialog(ServiceDetailsActivity.this,
                                (view, year, monthOfYear, dayOfMonth) -> {
                                    ServiceDetailsActivity.this.year = year;
                                    ServiceDetailsActivity.this.month = monthOfYear;
                                    ServiceDetailsActivity.this.day = dayOfMonth;
                                    textViewSelectedDate.setText(String.format(Locale.getDefault(), "%d-%02d-%02d", year, monthOfYear + 1, dayOfMonth));
                                    Log.d(TAG, "Date selected: " + textViewSelectedDate.getText().toString());
                                }, year, month, day);
                        datePickerDialog.show();
                    }
                });
            } else {
                Log.e(TAG, "onCreate: buttonPickDate is null. Check your layout file (activity_service_details.xml) for @id/buttonPickDate");
            }

            if (buttonPickTime != null) {
                buttonPickTime.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        final Calendar c = Calendar.getInstance();
                        hour = c.get(Calendar.HOUR_OF_DAY);
                        minute = c.get(Calendar.MINUTE);

                        TimePickerDialog timePickerDialog = new TimePickerDialog(ServiceDetailsActivity.this,
                                (view, hourOfDay, minute) -> {
                                    ServiceDetailsActivity.this.hour = hourOfDay;
                                    ServiceDetailsActivity.this.minute = minute;
                                    textViewSelectedTime.setText(String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute));
                                    Log.d(TAG, "Time selected: " + textViewSelectedTime.getText().toString());
                                }, hour, minute, android.text.format.DateFormat.is24HourFormat(ServiceDetailsActivity.this));
                        timePickerDialog.show();
                    }
                });
            } else {
                Log.e(TAG, "onCreate: buttonPickTime is null. Check your layout file (activity_service_details.xml) for @id/buttonPickTime");
            }


            // Set the OnClickListener for the Book Service button
            if (buttonBookService != null) {
                buttonBookService.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Log.d(TAG, "Book Service button clicked");
                        if (userEmail != null && !userEmail.isEmpty()) {
                            String serviceName = selectedService.getName();
                            String selectedDate = textViewSelectedDate.getText().toString();
                            String selectedTime = textViewSelectedTime.getText().toString();

                            String bookingDateTime = "";
                            // Check if date and time have been selected (not the default "Not selected" text or empty)
                            if (!selectedDate.equals("Not selected") && !selectedTime.equals("Not selected")
                                    && !selectedDate.isEmpty() && !selectedTime.isEmpty()) {
                                bookingDateTime = selectedDate + " " + selectedTime;
                                Log.d(TAG, "Selected Date and Time: " + bookingDateTime);
                            } else {
                                Toast.makeText(ServiceDetailsActivity.this, "Please select a date and time", Toast.LENGTH_SHORT).show();
                                Log.w(TAG, "Booking attempted without selecting date or time.");
                                return;
                            }

                            String confirmationId = UUID.randomUUID().toString().substring(0, 8);
                            Booking booking = new Booking("Service", serviceName, bookingDateTime, confirmationId);
                            Log.d(TAG, "Attempting to add service booking: " + booking.toString() + " for user: " + userEmail);


                            if (databaseHelper.addBooking(booking, userEmail)) {
                                Toast.makeText(ServiceDetailsActivity.this,
                                        serviceName + " booked for " + bookingDateTime + "! Confirmation ID: " + confirmationId,
                                        Toast.LENGTH_SHORT).show();
                                Log.d(TAG, "onClick: Service booked successfully.");
                            } else {
                                Toast.makeText(ServiceDetailsActivity.this,
                                        "Booking failed",
                                        Toast.LENGTH_SHORT).show();
                                Log.e(TAG, "onClick: Service booking failed.");
                            }
                        } else {
                            Toast.makeText(ServiceDetailsActivity.this, "User not logged in. Cannot book.", Toast.LENGTH_SHORT).show();
                            Log.e(TAG, "onClick: Booking attempted without logged-in user.");
                        }
                    }
                });
            } else {
                Log.e(TAG, "onCreate: buttonBookService is null. Check your layout file (activity_service_details.xml) for @id/buttonBookService");
            }

        } else {
            Log.e(TAG, "onCreate: Invalid service index: " + serviceIndex);
            Toast.makeText(this, "Error loading service details.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}