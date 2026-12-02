
package com.example.voltiva;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class BillDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "voltiva.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_BILLS = "bills";

    public static final String COL_ID = "id";
    public static final String COL_MONTH = "month";
    public static final String COL_UNITS = "units";
    public static final String COL_TOTAL = "total_charges";
    public static final String COL_REBATE = "rebate";
    public static final String COL_FINAL = "final_cost";

    public BillDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String createTable = "CREATE TABLE " + TABLE_BILLS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_MONTH + " TEXT NOT NULL UNIQUE, "
                + COL_UNITS + " INTEGER NOT NULL, "
                + COL_TOTAL + " REAL NOT NULL, "
                + COL_REBATE + " INTEGER NOT NULL, "
                + COL_FINAL + " REAL NOT NULL"
                + ")";

        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(
            SQLiteDatabase db,
            int oldVersion,
            int newVersion) {

        // Keep existing saved bills.
        // Add database migration code here if the table structure changes.
    }

    // Insert a new bill
    public boolean insertBill(
            String month,
            int units,
            double totalCharges,
            int rebate,
            double finalCost) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_MONTH, month);
        values.put(COL_UNITS, units);
        values.put(COL_TOTAL, totalCharges);
        values.put(COL_REBATE, rebate);
        values.put(COL_FINAL, finalCost);

        long result = db.insert(
                TABLE_BILLS,
                null,
                values
        );

        return result != -1;
    }

    // Get all bills for ListView
    public Cursor getAllBills() {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT "
                        + COL_ID + " AS _id, "
                        + COL_MONTH + ", "
                        + COL_UNITS + ", "
                        + COL_TOTAL + ", "
                        + COL_REBATE + ", "
                        + COL_FINAL
                        + " FROM " + TABLE_BILLS
                        + " ORDER BY " + COL_ID + " DESC",
                null
        );
    }

    // Get one bill by ID
    public Cursor getBillById(int id) {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.query(
                TABLE_BILLS,
                null,
                COL_ID + "=?",
                new String[]{String.valueOf(id)},
                null,
                null,
                null
        );
    }

    // Update an existing bill
    public boolean updateBill(
            int id,
            String month,
            int units,
            double totalCharges,
            int rebate,
            double finalCost) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_MONTH, month);
        values.put(COL_UNITS, units);
        values.put(COL_TOTAL, totalCharges);
        values.put(COL_REBATE, rebate);
        values.put(COL_FINAL, finalCost);

        int result = db.update(
                TABLE_BILLS,
                values,
                COL_ID + "=?",
                new String[]{String.valueOf(id)}
        );

        return result > 0;
    }

    // Delete a bill
    public boolean deleteBill(int id) {

        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(
                TABLE_BILLS,
                COL_ID + "=?",
                new String[]{String.valueOf(id)}
        );

        return result > 0;
    }
}


