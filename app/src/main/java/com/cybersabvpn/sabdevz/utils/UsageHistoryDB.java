package com.cybersabvpn.sabdevz.utils;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class UsageHistoryDB extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "UsageHistory.db";
    private static final int DATABASE_VERSION = 2;
    private static final String TABLE_SESSIONS = "vpn_sessions";

    private static final String COL_ID = "id";
    private static final String COL_START_TIME = "start_time";
    private static final String COL_DURATION = "duration";
    private static final String COL_SERVER = "server_name";
    private static final String COL_PROTOCOL = "protocol";
    private static final String COL_BYTES_IN = "bytes_in";
    private static final String COL_BYTES_OUT = "bytes_out";
    private static final String COL_PEAK_DL = "peak_dl";
    private static final String COL_PEAK_UL = "peak_ul";
    private static final String COL_PEAK_SPEED = "peak_speed";

    public UsageHistoryDB(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_SESSIONS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_START_TIME + " INTEGER, " +
                COL_DURATION + " INTEGER, " +
                COL_SERVER + " TEXT, " +
                COL_PROTOCOL + " TEXT, " +
                COL_BYTES_IN + " INTEGER, " +
                COL_BYTES_OUT + " INTEGER, " +
                COL_PEAK_DL + " REAL, " +
                COL_PEAK_UL + " REAL, " +
                COL_PEAK_SPEED + " REAL)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SESSIONS);
        onCreate(db);
    }

    public void insertSession(long startTime, long duration, String server, String proto, long in, long out, double peakDl, double peakUl) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_START_TIME, startTime);
        values.put(COL_DURATION, duration);
        values.put(COL_SERVER, server);
        values.put(COL_PROTOCOL, proto);
        values.put(COL_BYTES_IN, in);
        values.put(COL_BYTES_OUT, out);
        values.put(COL_PEAK_DL, peakDl);
        values.put(COL_PEAK_UL, peakUl);
        values.put(COL_PEAK_SPEED, Math.max(peakDl, peakUl));
        db.insert(TABLE_SESSIONS, null, values);
        db.close();
    }

    public Cursor getSessionsInRange(long startTime, long endTime) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_SESSIONS, null, COL_START_TIME + " BETWEEN ? AND ?",
                new String[]{String.valueOf(startTime), String.valueOf(endTime)},
                null, null, COL_START_TIME + " ASC");
    }

    public Cursor getAllSessions() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_SESSIONS, null, null, null, null, null, COL_START_TIME + " DESC");
    }
}
