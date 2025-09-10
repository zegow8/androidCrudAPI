package com.example.lytacrud;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "lytacrud.db";
    private static final int DATABASE_VERSION = 1;

    // Table Users
    private static final String TABLE_USERS = "users";
    private static final String COLUMN_USER_ID = "user_id";
    private static final String COLUMN_USER_EMAIL = "email";
    private static final String COLUMN_USER_PASSWORD = "password";

    // Table Data
    private static final String TABLE_DATA = "data";
    private static final String COLUMN_DATA_ID = "data_id";
    private static final String COLUMN_USER_ID_FK = "user_id";
    private static final String COLUMN_NAMA = "nama";
    private static final String COLUMN_EMAIL = "email";
    private static final String COLUMN_ALAMAT = "alamat";
    private static final String COLUMN_JENIS_KELAMIN = "jenis_kelamin";
    private static final String COLUMN_TANGGAL_LAHIR = "tanggal_lahir";
    private static final String COLUMN_NOMOR_HP = "nomor_hp";
    private static final String COLUMN_NAMA_ORANG_TUA = "nama_orang_tua";
    private static final String COLUMN_AGAMA = "agama";
    private static final String COLUMN_CITA_CITA = "cita_cita";
    private static final String COLUMN_HOBI = "hobi";

    public DatabaseHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create users table
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "("
                + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_USER_EMAIL + " TEXT UNIQUE,"
                + COLUMN_USER_PASSWORD + " TEXT" + ")";
        db.execSQL(CREATE_USERS_TABLE);

        // Create data table
        String CREATE_DATA_TABLE = "CREATE TABLE " + TABLE_DATA + "("
                + COLUMN_DATA_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_USER_ID_FK + " INTEGER,"
                + COLUMN_NAMA + " TEXT,"
                + COLUMN_EMAIL + " TEXT,"
                + COLUMN_ALAMAT + " TEXT,"
                + COLUMN_JENIS_KELAMIN + " TEXT,"
                + COLUMN_TANGGAL_LAHIR + " TEXT,"
                + COLUMN_NOMOR_HP + " TEXT,"
                + COLUMN_NAMA_ORANG_TUA + " TEXT,"
                + COLUMN_AGAMA + " TEXT,"
                + COLUMN_CITA_CITA + " TEXT,"
                + COLUMN_HOBI + " TEXT,"
                + "FOREIGN KEY(" + COLUMN_USER_ID_FK + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + ")" + ")";
        db.execSQL(CREATE_DATA_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DATA);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // User methods
    public boolean addUser(String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_EMAIL, email);
        values.put(COLUMN_USER_PASSWORD, password);

        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    public boolean checkUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COLUMN_USER_ID};
        String selection = COLUMN_USER_EMAIL + " = ?" + " AND " + COLUMN_USER_PASSWORD + " = ?";
        String[] selectionArgs = {email, password};

        Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs, null, null, null);
        int count = cursor.getCount();
        cursor.close();
        return count > 0;
    }

    public boolean checkUserExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COLUMN_USER_ID};
        String selection = COLUMN_USER_EMAIL + " = ?";
        String[] selectionArgs = {email};

        Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs, null, null, null);
        int count = cursor.getCount();
        cursor.close();
        return count > 0;
    }

    public int getUserId(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COLUMN_USER_ID};
        String selection = COLUMN_USER_EMAIL + " = ?";
        String[] selectionArgs = {email};

        Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs, null, null, null);
        if (cursor.moveToFirst()) {
            int userId = cursor.getInt(cursor.getColumnIndex(COLUMN_USER_ID));
            cursor.close();
            return userId;
        }
        cursor.close();
        return -1;
    }

    // Data methods
    public boolean addData(int userId, String nama, String email, String alamat, String jenisKelamin,
                           String tanggalLahir, String nomorHp, String namaOrangTua,
                           String agama, String citaCita, String hobi) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_ID_FK, userId);
        values.put(COLUMN_NAMA, nama);
        values.put(COLUMN_EMAIL, email);
        values.put(COLUMN_ALAMAT, alamat);
        values.put(COLUMN_JENIS_KELAMIN, jenisKelamin);
        values.put(COLUMN_TANGGAL_LAHIR, tanggalLahir);
        values.put(COLUMN_NOMOR_HP, nomorHp);
        values.put(COLUMN_NAMA_ORANG_TUA, namaOrangTua);
        values.put(COLUMN_AGAMA, agama);
        values.put(COLUMN_CITA_CITA, citaCita);
        values.put(COLUMN_HOBI, hobi);

        long result = db.insert(TABLE_DATA, null, values);
        return result != -1;
    }

    public Cursor getAllData(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT " + COLUMN_DATA_ID + " AS _id, * FROM " + TABLE_DATA +
                " WHERE " + COLUMN_USER_ID_FK + " = ?";
        return db.rawQuery(query, new String[]{String.valueOf(userId)});
    }

    public Cursor getDataById(int dataId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_DATA, null, COLUMN_DATA_ID + " = ?",
                new String[]{String.valueOf(dataId)}, null, null, null);
    }

    public boolean updateData(int dataId, String nama, String email, String alamat, String jenisKelamin,
                              String tanggalLahir, String nomorHp, String namaOrangTua,
                              String agama, String citaCita, String hobi) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAMA, nama);
        values.put(COLUMN_EMAIL, email);
        values.put(COLUMN_ALAMAT, alamat);
        values.put(COLUMN_JENIS_KELAMIN, jenisKelamin);
        values.put(COLUMN_TANGGAL_LAHIR, tanggalLahir);
        values.put(COLUMN_NOMOR_HP, nomorHp);
        values.put(COLUMN_NAMA_ORANG_TUA, namaOrangTua);
        values.put(COLUMN_AGAMA, agama);
        values.put(COLUMN_CITA_CITA, citaCita);
        values.put(COLUMN_HOBI, hobi);

        int result = db.update(TABLE_DATA, values, COLUMN_DATA_ID + " = ?",
                new String[]{String.valueOf(dataId)});
        return result > 0;
    }

    public boolean deleteData(int dataId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_DATA, COLUMN_DATA_ID + " = ?",
                new String[]{String.valueOf(dataId)});
        return result > 0;
    }
}