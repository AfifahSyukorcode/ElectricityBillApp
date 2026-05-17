package com.example.electricitybillapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME    = "electricity_bills.db";
    private static final int    DB_VERSION = 1;

    public static final String TABLE_NAME = "bills";
    public static final String COL_ID     = "id";
    public static final String COL_MONTH  = "month";
    public static final String COL_UNIT   = "unit";
    public static final String COL_REBATE = "rebate";
    public static final String COL_TOTAL  = "total_charges";
    public static final String COL_FINAL  = "final_cost";

    private static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE_NAME + " (" +
                    COL_ID     + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_MONTH  + " TEXT, " +
                    COL_UNIT   + " INTEGER, " +
                    COL_REBATE + " INTEGER, " +
                    COL_TOTAL  + " REAL, " +
                    COL_FINAL  + " REAL)";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    // CREATE
    public boolean insertRecord(String month, int unit, int rebate,
                                double totalCharges, double finalCost) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_MONTH,  month);
        cv.put(COL_UNIT,   unit);
        cv.put(COL_REBATE, rebate);
        cv.put(COL_TOTAL,  totalCharges);
        cv.put(COL_FINAL,  finalCost);
        long result = db.insert(TABLE_NAME, null, cv);
        db.close();
        return result != -1;
    }

    // READ ALL
    public List<BillModel> getAllRecords() {
        List<BillModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_NAME + " ORDER BY id DESC", null);
        if (cursor.moveToFirst()) {
            do {
                BillModel b = new BillModel(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_MONTH)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_UNIT)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_REBATE)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(COL_TOTAL)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(COL_FINAL))
                );
                list.add(b);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    // READ ONE
    public BillModel getRecord(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_NAME + " WHERE " + COL_ID + "=?",
                new String[]{String.valueOf(id)});
        BillModel b = null;
        if (cursor.moveToFirst()) {
            b = new BillModel(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_MONTH)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_UNIT)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_REBATE)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(COL_TOTAL)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(COL_FINAL))
            );
        }
        cursor.close();
        db.close();
        return b;
    }

    // UPDATE
    public boolean updateRecord(int id, String month, int unit, int rebate,
                                double totalCharges, double finalCost) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_MONTH,  month);
        cv.put(COL_UNIT,   unit);
        cv.put(COL_REBATE, rebate);
        cv.put(COL_TOTAL,  totalCharges);
        cv.put(COL_FINAL,  finalCost);
        int rows = db.update(TABLE_NAME, cv,
                COL_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return rows > 0;
    }

    // DELETE
    public boolean deleteRecord(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_NAME,
                COL_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return rows > 0;
    }
}