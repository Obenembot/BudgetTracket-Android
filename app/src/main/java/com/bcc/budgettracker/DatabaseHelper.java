package com.bcc.budgettracker;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * SQLiteOpenHelper for the Budget Tracker app.
 * Provides full CRUD on the "expenses" table using parameterised
 * (prepared) statements via ContentValues / selectionArgs to prevent
 * SQL injection.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "budget.db";
    private static final int DB_VERSION = 1;

    public static final String TABLE = "expenses";
    public static final String COL_ID = "id";
    public static final String COL_AMOUNT = "amount";
    public static final String COL_CATEGORY = "category";
    public static final String COL_DATE = "date";
    public static final String COL_DESCRIPTION = "description";

    private static final String CREATE_SQL =
            "CREATE TABLE " + TABLE + " (" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_AMOUNT + " REAL NOT NULL, " +
                    COL_CATEGORY + " TEXT NOT NULL, " +
                    COL_DATE + " TEXT NOT NULL, " +
                    COL_DESCRIPTION + " TEXT" +
                    ");";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_SQL);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    /** CREATE */
    public long insertExpense(Expense e) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COL_AMOUNT, e.getAmount());
        v.put(COL_CATEGORY, e.getCategory());
        v.put(COL_DATE, e.getDate());
        v.put(COL_DESCRIPTION, e.getDescription());
        long id = db.insert(TABLE, null, v);
        db.close();
        return id;
    }

    /** READ all */
    public List<Expense> getAllExpenses() {
        List<Expense> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE, null, null, null, null, null, COL_DATE + " DESC");
        if (c != null) {
            while (c.moveToNext()) {
                Expense e = new Expense(
                        c.getInt(c.getColumnIndexOrThrow(COL_ID)),
                        c.getDouble(c.getColumnIndexOrThrow(COL_AMOUNT)),
                        c.getString(c.getColumnIndexOrThrow(COL_CATEGORY)),
                        c.getString(c.getColumnIndexOrThrow(COL_DATE)),
                        c.getString(c.getColumnIndexOrThrow(COL_DESCRIPTION))
                );
                list.add(e);
            }
            c.close();
        }
        db.close();
        return list;
    }

    /** READ one */
    public Expense getExpense(int id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE, null, COL_ID + "=?",
                new String[]{String.valueOf(id)}, null, null, null);
        Expense e = null;
        if (c != null && c.moveToFirst()) {
            e = new Expense(
                    c.getInt(c.getColumnIndexOrThrow(COL_ID)),
                    c.getDouble(c.getColumnIndexOrThrow(COL_AMOUNT)),
                    c.getString(c.getColumnIndexOrThrow(COL_CATEGORY)),
                    c.getString(c.getColumnIndexOrThrow(COL_DATE)),
                    c.getString(c.getColumnIndexOrThrow(COL_DESCRIPTION))
            );
        }
        if (c != null) c.close();
        db.close();
        return e;
    }

    /** UPDATE */
    public int updateExpense(int id, Expense e) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COL_AMOUNT, e.getAmount());
        v.put(COL_CATEGORY, e.getCategory());
        v.put(COL_DATE, e.getDate());
        v.put(COL_DESCRIPTION, e.getDescription());
        int rows = db.update(TABLE, v, COL_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }

    /** DELETE */
    public int deleteExpense(int id) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.delete(TABLE, COL_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }

    /** Sum of all expenses (helper) */
    public double getTotal() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT SUM(" + COL_AMOUNT + ") FROM " + TABLE, null);
        double total = 0;
        if (c != null) {
            if (c.moveToFirst()) total = c.getDouble(0);
            c.close();
        }
        db.close();
        return total;
    }
}
