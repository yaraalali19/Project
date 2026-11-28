package com.example.project;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DB_NAME    = "studyhelper.db";
    private static final int    DB_VERSION = 1;

    public static final String TABLE_TASKS   = "tasks";
    public static final String COL_ID          = "_id";
    public static final String COL_TITLE       = "title";
    public static final String COL_COURSE_CODE = "course_code";
    public static final String COL_DUE_DATE    = "due_date";
    public static final String COL_PRIORITY    = "priority";
    public static final String COL_NOTES       = "notes";
    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable =
                "CREATE TABLE " + TABLE_TASKS + " (" +
                COL_ID          + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TITLE       + " TEXT NOT NULL, " +
                COL_COURSE_CODE + " TEXT, " +
                COL_DUE_DATE    + " TEXT, " +
                COL_PRIORITY    + " TEXT, " +
                COL_NOTES       + " TEXT" +
                ");";
        db.execSQL(createTable);

        insertSample(db, "Midterm Exam Revision",   "CS475",  "2026-12-05", "High",
                "Review chapters 1–6, focus on RecyclerView and Fragments.");
        insertSample(db, "Assignment 2 – SQLite App", "CS475", "2026-11-28", "High",
                "Complete the full CRUD implementation with UI feedback.");
        insertSample(db, "Data Structures Problem Set", "CS301", "2026-11-30", "Medium",
                "Solve graph-traversal exercises from lecture slides.");
        insertSample(db, "Calculus III Homework 7",   "MATH210","2026-11-27", "Low",
                "Complete problems 4.1 – 4.8 on multivariable integration.");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TASKS);
        onCreate(db);
    }

    public long insertTask(Task task) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv  = taskToContentValues(task);
        long rowId = db.insert(TABLE_TASKS, null, cv);
        db.close();
        return rowId;
    }

    public List<Task> getAllTasks() {
        List<Task> tasks = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_TASKS, null, null, null,
                null, null, COL_DUE_DATE + " ASC");
        if (cursor != null && cursor.moveToFirst()) {
            do {
                tasks.add(cursorToTask(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return tasks;
    }

    /**
     * SEARCH tasks by title or course_code (case-insensitive LIKE).
     */
    public List<Task> searchTasks(String query) {
        List<Task> tasks = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = COL_TITLE       + " LIKE ? OR " +
                           COL_COURSE_CODE + " LIKE ?";
        String[] args = { "%" + query + "%", "%" + query + "%" };
        Cursor cursor = db.query(TABLE_TASKS, null, selection, args,
                null, null, COL_DUE_DATE + " ASC");
        if (cursor != null && cursor.moveToFirst()) {
            do {
                tasks.add(cursorToTask(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return tasks;
    }

    /** SELECT a single task by id. */
    public Task getTaskById(long id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_TASKS, null,
                COL_ID + " = ?", new String[]{ String.valueOf(id) },
                null, null, null);
        Task task = null;
        if (cursor != null && cursor.moveToFirst()) {
            task = cursorToTask(cursor);
            cursor.close();
        }
        db.close();
        return task;
    }

    /** UPDATE an existing task; returns number of rows affected. */
    public int updateTask(Task task) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv  = taskToContentValues(task);
        int rows = db.update(TABLE_TASKS, cv, COL_ID + " = ?",
                new String[]{ String.valueOf(task.getId()) });
        db.close();
        return rows;
    }

    /** DELETE a task by id; returns number of rows affected. */
    public int deleteTask(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_TASKS, COL_ID + " = ?",
                new String[]{ String.valueOf(id) });
        db.close();
        return rows;
    }

    /** Count of all tasks. */
    public int getTaskCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_TASKS, null);
        int count = 0;
        if (cursor != null) {
            cursor.moveToFirst();
            count = cursor.getInt(0);
            cursor.close();
        }
        db.close();
        return count;
    }

    /** Count of High-priority tasks. */
    public int getHighPriorityCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_TASKS +
                " WHERE " + COL_PRIORITY + " = 'High'", null);
        int count = 0;
        if (cursor != null) {
            cursor.moveToFirst();
            count = cursor.getInt(0);
            cursor.close();
        }
        db.close();
        return count;
    }

    /**
     * Tasks due within the next 7 days (including today).
     * Relies on ISO-8601 date strings (YYYY-MM-DD) for lexicographic comparison.
     */
    public int getUpcomingCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_TASKS +
                " WHERE " + COL_DUE_DATE + " BETWEEN date('now') AND date('now','+7 days')", null);
        int count = 0;
        if (cursor != null) {
            cursor.moveToFirst();
            count = cursor.getInt(0);
            cursor.close();
        }
        db.close();
        return count;
    }

    // ------------------------------------------------------------------ //
    //  Private helpers
    // ------------------------------------------------------------------ //

    private void insertSample(SQLiteDatabase db,
                               String title, String course,
                               String dueDate, String priority, String notes) {
        ContentValues cv = new ContentValues();
        cv.put(COL_TITLE,       title);
        cv.put(COL_COURSE_CODE, course);
        cv.put(COL_DUE_DATE,    dueDate);
        cv.put(COL_PRIORITY,    priority);
        cv.put(COL_NOTES,       notes);
        db.insert(TABLE_TASKS, null, cv);
    }

    private ContentValues taskToContentValues(Task task) {
        ContentValues cv = new ContentValues();
        cv.put(COL_TITLE,       task.getTitle());
        cv.put(COL_COURSE_CODE, task.getCourseCode());
        cv.put(COL_DUE_DATE,    task.getDueDate());
        cv.put(COL_PRIORITY,    task.getPriority());
        cv.put(COL_NOTES,       task.getNotes());
        return cv;
    }

    private Task cursorToTask(Cursor cursor) {
        Task task = new Task();
        task.setId(cursor.getLong(  cursor.getColumnIndexOrThrow(COL_ID)));
        task.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)));
        task.setCourseCode(cursor.getString(cursor.getColumnIndexOrThrow(COL_COURSE_CODE)));
        task.setDueDate(cursor.getString(cursor.getColumnIndexOrThrow(COL_DUE_DATE)));
        task.setPriority(cursor.getString(cursor.getColumnIndexOrThrow(COL_PRIORITY)));
        task.setNotes(cursor.getString(cursor.getColumnIndexOrThrow(COL_NOTES)));
        return task;
    }
}
