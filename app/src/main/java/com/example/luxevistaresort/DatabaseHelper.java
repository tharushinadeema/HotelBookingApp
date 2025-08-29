package com.example.luxevistaresort;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String TAG = "DatabaseHelper";
    private static final String DATABASE_NAME = "LuxeVistaResort.db";
    private static final int DATABASE_VERSION = 1;

    // User table
    private static final String TABLE_USERS = "users";
    private static final String COLUMN_USER_ID = "id";
    private static final String COLUMN_USER_NAME = "name";
    private static final String COLUMN_USER_EMAIL = "email";
    private static final String COLUMN_USER_PASSWORD = "password";

    // Bookings table
    private static final String TABLE_BOOKINGS = "bookings";
    private static final String COLUMN_BOOKING_ID = "id";
    private static final String COLUMN_BOOKING_TYPE = "type";
    private static final String COLUMN_BOOKING_ITEM = "item";
    private static final String COLUMN_BOOKING_DATETIME = "datetime";
    private static final String COLUMN_BOOKING_CONFIRMATION = "confirmation";
    private static final String COLUMN_BOOKING_USER_EMAIL = "user_email";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "("
                + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_USER_NAME + " TEXT,"
                + COLUMN_USER_EMAIL + " TEXT UNIQUE,"
                + COLUMN_USER_PASSWORD + " TEXT" + ")";
        db.execSQL(CREATE_USERS_TABLE);

        String CREATE_BOOKINGS_TABLE = "CREATE TABLE " + TABLE_BOOKINGS + "("
                + COLUMN_BOOKING_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_BOOKING_TYPE + " TEXT,"
                + COLUMN_BOOKING_ITEM + " TEXT,"
                + COLUMN_BOOKING_DATETIME + " TEXT,"
                + COLUMN_BOOKING_CONFIRMATION + " TEXT,"
                + COLUMN_BOOKING_USER_EMAIL + " TEXT" + ")";
        db.execSQL(CREATE_BOOKINGS_TABLE);
        Log.d(TAG, "Database tables created");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BOOKINGS);
        onCreate(db);
        Log.d(TAG, "Database tables upgraded");
    }

    // User operations
    public boolean addUser(String name, String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_NAME, name);
        values.put(COLUMN_USER_EMAIL, email);
        values.put(COLUMN_USER_PASSWORD, password);

        long result = db.insert(TABLE_USERS, null, values);
        db.close();
        Log.d(TAG, "addUser: result = " + result);
        return result != -1;
    }

    public boolean checkUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS,
                new String[]{COLUMN_USER_ID},
                COLUMN_USER_EMAIL + "=? AND " + COLUMN_USER_PASSWORD + "=?",
                new String[]{email, password},
                null, null, null);
        int count = cursor.getCount();
        cursor.close();
        db.close();
        Log.d(TAG, "checkUser: count = " + count);
        return count > 0;
    }

    public User getUser(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS,
                new String[]{COLUMN_USER_NAME, COLUMN_USER_EMAIL, COLUMN_USER_PASSWORD},
                COLUMN_USER_EMAIL + "=?",
                new String[]{email},
                null, null, null);
        User user = null;
        if (cursor != null && cursor.moveToFirst()) {
            user = new User(
                    cursor.getString(0),
                    cursor.getString(1),
                    cursor.getString(2)
            );
            Log.d(TAG, "getUser: found user = " + user.getEmail());
        } else {
            Log.d(TAG, "getUser: user not found for email = " + email);
        }
        if (cursor != null) {
            cursor.close();
        }
        db.close();
        return user;
    }

    public boolean updateUser(String email, String newName, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_NAME, newName);
        values.put(COLUMN_USER_PASSWORD, newPassword);

        int rowsAffected = db.update(TABLE_USERS, values,
                COLUMN_USER_EMAIL + "=?", new String[]{email});
        db.close();
        Log.d(TAG, "updateUser: rows affected = " + rowsAffected);
        return rowsAffected > 0;
    }

    // Booking operations
    public boolean addBooking(Booking booking, String userEmail) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_BOOKING_TYPE, booking.getBookingType());
        values.put(COLUMN_BOOKING_ITEM, booking.getItemName());
        values.put(COLUMN_BOOKING_DATETIME, booking.getDateTime());
        values.put(COLUMN_BOOKING_CONFIRMATION, booking.getConfirmationId());
        values.put(COLUMN_BOOKING_USER_EMAIL, userEmail);
        long result = db.insert(TABLE_BOOKINGS, null, values);
        db.close();
        if (result != -1) {
            Log.d(TAG, "addBooking: Successfully added booking for user: " + userEmail + " type: " + booking.getBookingType() + " item: " + booking.getItemName());
        } else {
            Log.e(TAG, "addBooking: Failed to add booking for user: " + userEmail);
        }
        return result != -1;
    }

    public List<Booking> getBookingsByUser(String userEmail) {
        List<Booking> bookings = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        Log.d(TAG, "getBookingsByUser: Attempting to retrieve bookings for user: " + userEmail);
        try {
            cursor = db.query(TABLE_BOOKINGS,
                    new String[]{COLUMN_BOOKING_TYPE, COLUMN_BOOKING_ITEM, COLUMN_BOOKING_DATETIME, COLUMN_BOOKING_CONFIRMATION},
                    COLUMN_BOOKING_USER_EMAIL + "=?",
                    new String[]{userEmail},
                    null, null, null);

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    Booking booking = new Booking(
                            cursor.getString(0),
                            cursor.getString(1),
                            cursor.getString(2),
                            cursor.getString(3)
                    );
                    bookings.add(booking);
                    Log.d(TAG, "getBookingsByUser: Retrieved booking: " + booking.toString());
                } while (cursor.moveToNext());
                Log.d(TAG, "getBookingsByUser: Total bookings retrieved: " + bookings.size() + " for user: " + userEmail);
            } else {
                Log.d(TAG, "getBookingsByUser: No bookings found for user: " + userEmail);
            }
        } catch (Exception e) {
            Log.e(TAG, "getBookingsByUser: Error retrieving bookings", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }
        return bookings;
    }
}





class User {
    private String name;
    private String email;
    private String password;

    public User(String name, String email, String password) {
        this.name = name;
        this.email = email;
        this.password = password;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }
}