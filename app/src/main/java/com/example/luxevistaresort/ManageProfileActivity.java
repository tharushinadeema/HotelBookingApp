package com.example.luxevistaresort;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ManageProfileActivity extends AppCompatActivity {

    private EditText editTextUsername, editTextPassword;
    private Button buttonSaveChanges;
    private DatabaseHelper databaseHelper;
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_profile);

        databaseHelper = new DatabaseHelper(this);
        userEmail = getIntent().getStringExtra("USER_EMAIL");
        User user = databaseHelper.getUser(userEmail);

        editTextUsername = findViewById(R.id.editTextUsername);
        editTextPassword = findViewById(R.id.editTextPassword);
        buttonSaveChanges = findViewById(R.id.buttonSaveChanges);

        if (user != null) {
            editTextUsername.setText(user.getName());
            editTextPassword.setText(user.getPassword());
        }

        buttonSaveChanges.setOnClickListener(v -> {
            String newName = editTextUsername.getText().toString();
            String newPassword = editTextPassword.getText().toString();

            if (databaseHelper.updateUser(userEmail, newName, newPassword)) {
                Toast.makeText(this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Profile update failed", Toast.LENGTH_SHORT).show();
            }
        });
    }
}