package com.college.ecobinapp.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "EcoBin.db";
    private static final int DATABASE_VERSION = 1;

    // Users Table
    private static final String TABLE_USERS = "users";
    private static final String COL_USERNAME = "username";
    private static final String COL_PASSWORD = "password";
    private static final String COL_POINTS = "points";

    // Coupons Table
    private static final String TABLE_COUPONS = "coupons";
    private static final String COL_COUPON_CODE = "coupon_code";
    private static final String COL_USER_REF = "user_ref";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create users table
        String createUsersTable = "CREATE TABLE " + TABLE_USERS + " (" +
                COL_USERNAME + " TEXT PRIMARY KEY, " +
                COL_PASSWORD + " TEXT, " +
                COL_POINTS + " INTEGER DEFAULT 0)";
        db.execSQL(createUsersTable);

        // Create coupons table
        String createCouponsTable = "CREATE TABLE " + TABLE_COUPONS + " (ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USER_REF + " TEXT, " +
                COL_COUPON_CODE + " TEXT)";
        db.execSQL(createCouponsTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_COUPONS);
        onCreate(db);
    }

    // --- User & Points Logic ---

    public boolean registerUser(String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USERNAME, username);
        values.put(COL_PASSWORD, password);

        // insert() returns -1 if there is an error (e.g., username already exists)
        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    public boolean checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USERS + " WHERE " +
                COL_USERNAME + "=? AND " + COL_PASSWORD + "=?", new String[]{username, password});

        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public int getPoints(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_POINTS + " FROM " + TABLE_USERS + " WHERE " +
                COL_USERNAME + "=?", new String[]{username});

        int points = 0;
        if (cursor.moveToFirst()) {
            points = cursor.getInt(0);
        }
        cursor.close();
        return points;
    }

    public void updatePoints(String username, int newPoints) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_POINTS, newPoints);

        db.update(TABLE_USERS, values, COL_USERNAME + "=?", new String[]{username});
    }

    // --- Coupon Logic ---

    public void addCoupon(String username, String couponCode) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USER_REF, username);
        values.put(COL_COUPON_CODE, couponCode);

        db.insert(TABLE_COUPONS, null, values);
    }

    public List<String> getCoupons(String username) {
        List<String> coupons = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_COUPON_CODE + " FROM " + TABLE_COUPONS + " WHERE " +
                COL_USER_REF + "=?", new String[]{username});

        if (cursor.moveToFirst()) {
            do {
                coupons.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return coupons;
    }
}