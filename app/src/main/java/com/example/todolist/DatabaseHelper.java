package com.example.todolist;


import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "TodoDatabase.db";
    // Version 3 मधील सर्व बदल फ्रेश राहतील
    private static final int DATABASE_VERSION = 3;

    public static final String TABLE_NAME = "tasks_table";
    public static final String COL_ID = "id";
    public static final String COL_TITLE = "title";
    public static final String COL_PRIORITY = "priority";
    public static final String COL_CATEGORY = "category";
    public static final String COL_TIMESTAMP = "timestamp";
    public static final String COL_IS_RECURRING = "is_recurring";
    public static final String COL_IS_COMPLETED = "is_completed";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_NAME + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_TITLE + " TEXT, "
                + COL_PRIORITY + " INTEGER, "
                + COL_CATEGORY + " TEXT, "
                + COL_TIMESTAMP + " LONG, "
                + COL_IS_RECURRING + " INTEGER DEFAULT 0, "
                + COL_IS_COMPLETED + " INTEGER DEFAULT 0)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    public long addTask(String title, int priority, String category, long timestamp, int isRecurring) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_TITLE, title);
        contentValues.put(COL_PRIORITY, priority);
        contentValues.put(COL_CATEGORY, category);
        contentValues.put(COL_TIMESTAMP, timestamp);
        contentValues.put(COL_IS_RECURRING, isRecurring);
        contentValues.put(COL_IS_COMPLETED, 0); // Default pending (0)

        long result = db.insert(TABLE_NAME, null, contentValues);
        db.close();
        return result;
    }

    public Cursor getAllTasks() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_NAME + " ORDER BY " + COL_TIMESTAMP + " ASC", null);
    }

    public void updateTaskStatus(int id, int status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_IS_COMPLETED, status);

        db.update(TABLE_NAME, values, COL_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }

    public int deleteTask(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_NAME, COL_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return result;
    }
}