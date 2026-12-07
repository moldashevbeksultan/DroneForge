package com.example.droneforge.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.droneforge.model.FlightLog;

import java.util.ArrayList;
import java.util.List;

public class FlightLogDao {

    private static final String[] FLIGHT_LOG_COLUMNS = {
            "id", "build_id", "pilot_name", "score", "played_at"
    };

    private final DbHelper dbHelper;

    public FlightLogDao(Context context) {
        dbHelper = DbHelper.getInstance(context);
    }

    public long insert(FlightLog flightLog) {
        ContentValues values = new ContentValues();
        values.put("build_id", flightLog.getBuildId());
        values.put("pilot_name", flightLog.getPilotName());
        values.put("score", flightLog.getScore());
        values.put("played_at", flightLog.getPlayedAt());

        SQLiteDatabase database = dbHelper.getWritableDatabase();
        return database.insertOrThrow(DbHelper.TABLE_FLIGHT_LOG, null, values);
    }

    public List<FlightLog> getAll() {
        return getLogs("id DESC", null);
    }

    public List<FlightLog> getTopScores() {
        return getLogs("score DESC, id DESC", "10");
    }

    private List<FlightLog> getLogs(String orderBy, String limit) {
        SQLiteDatabase database = dbHelper.getReadableDatabase();
        Cursor cursor = database.query(DbHelper.TABLE_FLIGHT_LOG, FLIGHT_LOG_COLUMNS,
                null, null, null, null, orderBy, limit);
        try {
            List<FlightLog> logs = new ArrayList<>();
            while (cursor.moveToNext()) {
                logs.add(new FlightLog(
                        cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                        cursor.getLong(cursor.getColumnIndexOrThrow("build_id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("pilot_name")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("score")),
                        cursor.getString(cursor.getColumnIndexOrThrow("played_at"))));
            }
            return logs;
        } finally {
            cursor.close();
        }
    }
}
