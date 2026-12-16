package com.aurafit.bmicalculator.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.aurafit.bmicalculator.model.BmiRecord;
import com.aurafit.bmicalculator.model.WorkoutLog;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "aurafit_bmi.db";
    private static final int DATABASE_VERSION = 2;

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
    public static final String COLUMN_ACTIVITY = "activity";
    public static final String COLUMN_GOAL = "goal";
    public static final String COLUMN_WAIST = "waist";
    public static final String COLUMN_BMR = "bmr";
    public static final String COLUMN_TDEE = "tdee";
    public static final String COLUMN_CALORIES = "calorie_target";
    public static final String COLUMN_BODY_FAT = "body_fat";
    public static final String COLUMN_WATER = "water_ml";
    public static final String COLUMN_PROTEIN = "protein_g";
    public static final String COLUMN_IDEAL = "ideal_weight";

    public static final String TABLE_WORKOUTS = "workouts";
    public static final String W_ID = "id";
    public static final String W_TITLE = "title";
    public static final String W_DATE = "date";
    public static final String W_MINUTES = "minutes";
    public static final String W_INTENSITY = "intensity";
    public static final String W_CALORIES = "calories";
    public static final String W_NOTES = "notes";

    public static final String TABLE_WATER = "water_logs";
    public static final String H_DAY = "day";
    public static final String H_GLASSES = "glasses";

    private static final String CREATE_TABLE_RECORDS = "CREATE TABLE " + TABLE_RECORDS + " (" +
            COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_NAME + " TEXT, " +
            COLUMN_DATE + " TEXT, " +
            COLUMN_HEIGHT + " REAL, " +
            COLUMN_WEIGHT + " REAL, " +
            COLUMN_BMI + " REAL, " +
            COLUMN_CATEGORY + " TEXT, " +
            COLUMN_GENDER + " TEXT, " +
            COLUMN_AGE + " INTEGER, " +
            COLUMN_ACTIVITY + " TEXT, " +
            COLUMN_GOAL + " TEXT, " +
            COLUMN_WAIST + " REAL, " +
            COLUMN_BMR + " REAL, " +
            COLUMN_TDEE + " REAL, " +
            COLUMN_CALORIES + " INTEGER, " +
            COLUMN_BODY_FAT + " REAL, " +
            COLUMN_WATER + " INTEGER, " +
            COLUMN_PROTEIN + " INTEGER, " +
            COLUMN_IDEAL + " REAL" +
            ");";

    private static final String CREATE_TABLE_WORKOUTS = "CREATE TABLE " + TABLE_WORKOUTS + " (" +
            W_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            W_TITLE + " TEXT, " +
            W_DATE + " TEXT, " +
            W_MINUTES + " INTEGER, " +
            W_INTENSITY + " TEXT, " +
            W_CALORIES + " INTEGER, " +
            W_NOTES + " TEXT" +
            ");";

    private static final String CREATE_TABLE_WATER = "CREATE TABLE " + TABLE_WATER + " (" +
            H_DAY + " TEXT PRIMARY KEY, " +
            H_GLASSES + " INTEGER" +
            ");";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_RECORDS);
        db.execSQL(CREATE_TABLE_WORKOUTS);
        db.execSQL(CREATE_TABLE_WATER);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            addColumn(db, TABLE_RECORDS, COLUMN_ACTIVITY, "TEXT");
            addColumn(db, TABLE_RECORDS, COLUMN_GOAL, "TEXT");
            addColumn(db, TABLE_RECORDS, COLUMN_WAIST, "REAL");
            addColumn(db, TABLE_RECORDS, COLUMN_BMR, "REAL");
            addColumn(db, TABLE_RECORDS, COLUMN_TDEE, "REAL");
            addColumn(db, TABLE_RECORDS, COLUMN_CALORIES, "INTEGER");
            addColumn(db, TABLE_RECORDS, COLUMN_BODY_FAT, "REAL");
            addColumn(db, TABLE_RECORDS, COLUMN_WATER, "INTEGER");
            addColumn(db, TABLE_RECORDS, COLUMN_PROTEIN, "INTEGER");
            addColumn(db, TABLE_RECORDS, COLUMN_IDEAL, "REAL");
            db.execSQL(CREATE_TABLE_WORKOUTS);
            db.execSQL(CREATE_TABLE_WATER);
        }
    }

    private void addColumn(SQLiteDatabase db, String table, String column, String type) {
        Cursor cursor = db.rawQuery("PRAGMA table_info(" + table + ")", null);
        boolean exists = false;
        if (cursor != null) {
            while (cursor.moveToNext()) {
                if (column.equalsIgnoreCase(cursor.getString(1))) {
                    exists = true;
                    break;
                }
            }
            cursor.close();
        }
        if (!exists) {
            db.execSQL("ALTER TABLE " + table + " ADD COLUMN " + column + " " + type);
        }
    }

    public long insertRecord(BmiRecord record) {
        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();
            return db.insert(TABLE_RECORDS, null, recordValues(record));
        } catch (Exception e) {
            return -1;
        } finally {
            if (db != null) db.close();
        }
    }

    public List<BmiRecord> getAllRecords() {
        List<BmiRecord> recordList = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = this.getReadableDatabase();
            cursor = db.rawQuery("SELECT * FROM " + TABLE_RECORDS + " ORDER BY " + COLUMN_ID + " DESC", null);
            if (cursor.moveToFirst()) {
                do {
                    recordList.add(readRecord(cursor));
                } while (cursor.moveToNext());
            }
        } catch (Exception ignored) {
            recordList.clear();
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        return recordList;
    }

    public BmiRecord getRecordById(long id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_RECORDS, null, COLUMN_ID + "=?",
                new String[]{String.valueOf(id)}, null, null, null);
        BmiRecord record = null;
        if (cursor != null && cursor.moveToFirst()) {
            record = readRecord(cursor);
        }
        if (cursor != null) cursor.close();
        db.close();
        return record;
    }

    public int getRecordsCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_RECORDS, null);
        int count = 0;
        if (cursor.moveToFirst()) count = cursor.getInt(0);
        cursor.close();
        db.close();
        return count;
    }

    public BmiRecord getLatestRecord() {
        return recordAtOffset(0);
    }

    public BmiRecord getPreviousRecord() {
        return recordAtOffset(1);
    }

    private BmiRecord recordAtOffset(int offset) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_RECORDS + " ORDER BY " + COLUMN_ID + " DESC LIMIT 1 OFFSET " + offset, null);
        BmiRecord record = null;
        if (cursor.moveToFirst()) record = readRecord(cursor);
        cursor.close();
        db.close();
        return record;
    }

    public int updateRecord(BmiRecord record) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsAffected = db.update(TABLE_RECORDS, recordValues(record), COLUMN_ID + " = ?",
                new String[]{String.valueOf(record.getId())});
        db.close();
        return rowsAffected;
    }

    public boolean deleteRecord(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsDeleted = db.delete(TABLE_RECORDS, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
        return rowsDeleted > 0;
    }

    public void clearAllRecords() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_RECORDS, null, null);
        db.close();
    }

    public long insertWorkout(WorkoutLog log) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(W_TITLE, log.getTitle());
        values.put(W_DATE, log.getDate());
        values.put(W_MINUTES, log.getMinutes());
        values.put(W_INTENSITY, log.getIntensity());
        values.put(W_CALORIES, log.getCalories());
        values.put(W_NOTES, log.getNotes());
        long id = db.insert(TABLE_WORKOUTS, null, values);
        db.close();
        return id;
    }

    public List<WorkoutLog> getAllWorkouts() {
        List<WorkoutLog> logs = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_WORKOUTS + " ORDER BY " + W_ID + " DESC", null);
        if (cursor.moveToFirst()) {
            do {
                WorkoutLog log = new WorkoutLog();
                log.setId(cursor.getLong(cursor.getColumnIndexOrThrow(W_ID)));
                log.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(W_TITLE)));
                log.setDate(cursor.getString(cursor.getColumnIndexOrThrow(W_DATE)));
                log.setMinutes(cursor.getInt(cursor.getColumnIndexOrThrow(W_MINUTES)));
                log.setIntensity(cursor.getString(cursor.getColumnIndexOrThrow(W_INTENSITY)));
                log.setCalories(cursor.getInt(cursor.getColumnIndexOrThrow(W_CALORIES)));
                log.setNotes(cursor.getString(cursor.getColumnIndexOrThrow(W_NOTES)));
                logs.add(log);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return logs;
    }

    public boolean deleteWorkout(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_WORKOUTS, W_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return rows > 0;
    }

    public void clearWorkouts() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_WORKOUTS, null, null);
        db.close();
    }

    public int getGlasses(String day) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_WATER, new String[]{H_GLASSES}, H_DAY + "=?",
                new String[]{day}, null, null, null);
        int glasses = 0;
        if (cursor.moveToFirst()) glasses = cursor.getInt(0);
        cursor.close();
        db.close();
        return glasses;
    }

    public void setGlasses(String day, int glasses) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(H_DAY, day);
        values.put(H_GLASSES, Math.max(0, glasses));
        db.insertWithOnConflict(TABLE_WATER, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
    }

    private ContentValues recordValues(BmiRecord record) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, record.getName());
        values.put(COLUMN_DATE, record.getDate());
        values.put(COLUMN_HEIGHT, record.getHeight());
        values.put(COLUMN_WEIGHT, record.getWeight());
        values.put(COLUMN_BMI, record.getBmi());
        values.put(COLUMN_CATEGORY, record.getCategory());
        values.put(COLUMN_GENDER, record.getGender());
        values.put(COLUMN_AGE, record.getAge());
        values.put(COLUMN_ACTIVITY, record.getActivity());
        values.put(COLUMN_GOAL, record.getGoal());
        values.put(COLUMN_WAIST, record.getWaist());
        values.put(COLUMN_BMR, record.getBmr());
        values.put(COLUMN_TDEE, record.getTdee());
        values.put(COLUMN_CALORIES, record.getCalorieTarget());
        values.put(COLUMN_BODY_FAT, record.getBodyFat());
        values.put(COLUMN_WATER, record.getWaterMl());
        values.put(COLUMN_PROTEIN, record.getProteinG());
        values.put(COLUMN_IDEAL, record.getIdealWeight());
        return values;
    }

    private BmiRecord readRecord(Cursor cursor) {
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
        record.setActivity(textOr(cursor, COLUMN_ACTIVITY, "Moderate"));
        record.setGoal(textOr(cursor, COLUMN_GOAL, "Maintain"));
        record.setWaist(numberOr(cursor, COLUMN_WAIST));
        record.setBmr(numberOr(cursor, COLUMN_BMR));
        record.setTdee(numberOr(cursor, COLUMN_TDEE));
        record.setCalorieTarget((int) numberOr(cursor, COLUMN_CALORIES));
        record.setBodyFat(numberOr(cursor, COLUMN_BODY_FAT));
        record.setWaterMl((int) numberOr(cursor, COLUMN_WATER));
        record.setProteinG((int) numberOr(cursor, COLUMN_PROTEIN));
        record.setIdealWeight(numberOr(cursor, COLUMN_IDEAL));
        return record;
    }

    private String textOr(Cursor cursor, String column, String fallback) {
        int index = cursor.getColumnIndex(column);
        if (index < 0 || cursor.isNull(index)) return fallback;
        String value = cursor.getString(index);
        return value == null || value.isEmpty() ? fallback : value;
    }

    private double numberOr(Cursor cursor, String column) {
        int index = cursor.getColumnIndex(column);
        if (index < 0 || cursor.isNull(index)) return 0;
        return cursor.getDouble(index);
    }
}
