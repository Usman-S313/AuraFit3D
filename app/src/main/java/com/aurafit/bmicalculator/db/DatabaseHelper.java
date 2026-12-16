package com.aurafit.bmicalculator.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.aurafit.bmicalculator.model.BmiRecord;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "aurafit_bmi.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_RECORDS = "bmi_records";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_DATE = "date";
    public static final String COLUMN_HEIGHT = "height";
    public static final String COLUMN_WEIGHT = "weight";
    public static final String COLUMN_BMI = "bmi";
    public static final String COLUMN_CATEGORY = "category";
    public static final String COLUMN_GENDER = "gender";
    public static final String COLUMN_AGE = "age";

    private static final String CREATE_TABLE_RECORDS = "CREATE TABLE " + TABLE_RECORDS + " (" +
            COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_NAME + " TEXT, " +
            COLUMN_DATE + " TEXT, " +
            COLUMN_HEIGHT + " REAL, " +
            COLUMN_WEIGHT + " REAL, " +
            COLUMN_BMI + " REAL, " +
            COLUMN_CATEGORY + " TEXT, " +
            COLUMN_GENDER + " TEXT, " +
            COLUMN_AGE + " INTEGER" +
            ");";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_RECORDS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RECORDS);
        onCreate(db);
    }

    // CREATE Operation
    public long insertRecord(BmiRecord record) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, record.getName());
        values.put(COLUMN_DATE, record.getDate());
        values.put(COLUMN_HEIGHT, record.getHeight());
        values.put(COLUMN_WEIGHT, record.getWeight());
        values.put(COLUMN_BMI, record.getBmi());
        values.put(COLUMN_CATEGORY, record.getCategory());
        values.put(COLUMN_GENDER, record.getGender());
        values.put(COLUMN_AGE, record.getAge());

        long id = db.insert(TABLE_RECORDS, null, values);
        db.close();
        return id;
    }

    // READ Operations
    public List<BmiRecord> getAllRecords() {
        List<BmiRecord> recordList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_RECORDS + " ORDER BY " + COLUMN_ID + " DESC";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                BmiRecord record = new BmiRecord();
                record.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                record.setName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)));
                record.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE)));
                record.setHeight(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_HEIGHT)));
                record.setWeight(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_WEIGHT)));
                record.setBmi(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_BMI)));
                record.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY)));
                record.setGender(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_GENDER)));
                record.setAge(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_AGE)));

                recordList.add(record);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return recordList;
    }

    public BmiRecord getRecordById(long id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_RECORDS, null, COLUMN_ID + "=?",
                new String[]{String.valueOf(id)}, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            BmiRecord record = new BmiRecord();
            record.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)));
            record.setName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)));
            record.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE)));
            record.setHeight(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_HEIGHT)));
            record.setWeight(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_WEIGHT)));
            record.setBmi(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_BMI)));
            record.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY)));
            record.setGender(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_GENDER)));
            record.setAge(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_AGE)));
            cursor.close();
            db.close();
            return record;
        }

        if (cursor != null) cursor.close();
        db.close();
        return null;
    }

    public int getRecordsCount() {
        String countQuery = "SELECT * FROM " + TABLE_RECORDS;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(countQuery, null);
        int count = cursor.getCount();
        cursor.close();
        db.close();
        return count;
    }

    public BmiRecord getLatestRecord() {
        String selectQuery = "SELECT * FROM " + TABLE_RECORDS + " ORDER BY " + COLUMN_ID + " DESC LIMIT 1";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            BmiRecord record = new BmiRecord();
            record.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)));
            record.setName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)));
            record.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE)));
            record.setHeight(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_HEIGHT)));
            record.setWeight(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_WEIGHT)));
            record.setBmi(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_BMI)));
            record.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY)));
            record.setGender(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_GENDER)));
            record.setAge(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_AGE)));
            cursor.close();
            db.close();
            return record;
        }

        cursor.close();
        db.close();
        return null;
    }

    // UPDATE Operation
    public int updateRecord(BmiRecord record) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, record.getName());
        values.put(COLUMN_DATE, record.getDate());
        values.put(COLUMN_HEIGHT, record.getHeight());
        values.put(COLUMN_WEIGHT, record.getWeight());
        values.put(COLUMN_BMI, record.getBmi());
        values.put(COLUMN_CATEGORY, record.getCategory());
        values.put(COLUMN_GENDER, record.getGender());
        values.put(COLUMN_AGE, record.getAge());

        int rowsAffected = db.update(TABLE_RECORDS, values, COLUMN_ID + " = ?",
                new String[]{String.valueOf(record.getId())});
        db.close();
        return rowsAffected;
    }

    // DELETE Operation
    public boolean deleteRecord(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsDeleted = db.delete(TABLE_RECORDS, COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)});
        db.close();
        return rowsDeleted > 0;
    }

    public void clearAllRecords() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_RECORDS, null, null);
        db.close();
    }
}
