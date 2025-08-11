package com.example.tasties.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.tasties.models.Customer;

import java.security.MessageDigest;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Database Info
    private static final String DATABASE_NAME = "TastiesDB";
    private static final int DATABASE_VERSION = 1;

    // Table Names
    private static final String TABLE_CUSTOMERS = "customers";

    // Customer Table Columns
    private static final String KEY_ID = "id";
    private static final String KEY_NAME = "name";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_PASSWORD = "password";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_CUSTOMERS_TABLE = "CREATE TABLE " + TABLE_CUSTOMERS +
                "(" +
                KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                KEY_NAME + " TEXT NOT NULL," +
                KEY_EMAIL + " TEXT UNIQUE NOT NULL," +
                KEY_PASSWORD + " TEXT NOT NULL" +
                ")";
        db.execSQL(CREATE_CUSTOMERS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CUSTOMERS);
        onCreate(db);
    }

    public long addCustomer(Customer customer) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(KEY_NAME, customer.getName());
        values.put(KEY_EMAIL, customer.getEmail());
        values.put(KEY_PASSWORD, hashPassword(customer.getPassword()));

        // Insert row
        long id = db.insert(TABLE_CUSTOMERS, null, values);
        db.close();
        return id;
    }

    public Customer getCustomer(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String hashedPassword = hashPassword(password);

        Cursor cursor = db.query(TABLE_CUSTOMERS,
                new String[]{KEY_ID, KEY_NAME, KEY_EMAIL, KEY_PASSWORD},
                KEY_EMAIL + "=? AND " + KEY_PASSWORD + "=?",
                new String[]{email, hashedPassword},
                null, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            Customer customer = new Customer(
                    cursor.getInt(0),    // id
                    cursor.getString(1), // name
                    cursor.getString(2), // email
                    cursor.getString(3)  // password
            );
            cursor.close();
            db.close();
            return customer;
        }

        if (cursor != null) {
            cursor.close();
        }
        db.close();
        return null;
    }

    public boolean checkEmailExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_CUSTOMERS,
                new String[]{KEY_ID},
                KEY_EMAIL + "=?",
                new String[]{email},
                null, null, null);

        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }

    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes("UTF-8"));
            StringBuilder hexString = new StringBuilder();

            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }

            return hexString.toString();
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    public int updateCustomer(Customer customer) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(KEY_NAME, customer.getName());
        values.put(KEY_EMAIL, customer.getEmail());
        if (customer.getPassword() != null) {
            values.put(KEY_PASSWORD, hashPassword(customer.getPassword()));
        }

        return db.update(TABLE_CUSTOMERS, values, KEY_ID + " = ?",
                new String[]{String.valueOf(customer.getId())});
    }

    public void deleteCustomer(Customer customer) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_CUSTOMERS, KEY_ID + " = ?",
                new String[]{String.valueOf(customer.getId())});
        db.close();
    }
}
