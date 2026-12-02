package com.example.propertytaxcalculator;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "PropertyTax.db";
    private static final int DATABASE_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL(
                "CREATE TABLE tax_records (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "owner_name TEXT, " +
                        "property_type TEXT, " +
                        "area REAL, " +
                        "property_value REAL, " +
                        "tax_rate REAL, " +
                        "base_tax REAL, " +
                        "rebate REAL, " +
                        "additional_charges REAL, " +
                        "final_tax REAL, " +
                        "date TEXT)"
        );
    }

    @Override
    public void onUpgrade(
            SQLiteDatabase db,
            int oldVersion,
            int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS tax_records");

        onCreate(db);
    }

// Save Property Tax Record

    public boolean saveRecord(
            String owner,
            String type,
            double area,
            double propertyValue,
            double taxRate,
            double baseTax,
            double rebate,
            double additional,
            double finalTax,
            String date) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("owner_name", owner);
        values.put("property_type", type);
        values.put("area", area);
        values.put("property_value", propertyValue);
        values.put("tax_rate", taxRate);
        values.put("base_tax", baseTax);
        values.put("rebate", rebate);
        values.put("additional_charges", additional);
        values.put("final_tax", finalTax);
        values.put("date", date);

        long result = db.insert("tax_records", null, values);

        return result != -1;
    }

// Get Tax History

    public ArrayList<String> getTaxHistory() {

        ArrayList<String> history = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM tax_records ORDER BY id DESC",
                null
        );

        if (cursor.moveToFirst()) {

            do {

                String owner = cursor.getString(
                        cursor.getColumnIndexOrThrow("owner_name")
                );

                String type = cursor.getString(
                        cursor.getColumnIndexOrThrow("property_type")
                );

                double value = cursor.getDouble(
                        cursor.getColumnIndexOrThrow("property_value")
                );

                double tax = cursor.getDouble(
                        cursor.getColumnIndexOrThrow("final_tax")
                );

                String date = cursor.getString(
                        cursor.getColumnIndexOrThrow("date")
                );

                String record =
                        "Owner: " + owner +
                                "\nProperty Type: " + type +
                                "\nProperty Value: ₹" +
                                String.format("%.2f", value) +
                                "\nFinal Tax: ₹" +
                                String.format("%.2f", tax) +
                                "\nDate: " + date;

                history.add(record);

            } while (cursor.moveToNext());
        }

        cursor.close();

        return history;
    }
}
