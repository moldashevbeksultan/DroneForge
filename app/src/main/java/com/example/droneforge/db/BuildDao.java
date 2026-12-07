package com.example.droneforge.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.droneforge.model.Build;

import java.util.ArrayList;
import java.util.List;

public class BuildDao {

    private static final String[] BUILD_COLUMNS = {
            "id", "name", "frame_id", "motor_id", "prop_id", "battery_id",
            "fc_id", "camera_id", "total_weight", "total_price",
            "flight_time_min", "created_at"
    };

    private final DbHelper dbHelper;

    public BuildDao(Context context) {
        dbHelper = DbHelper.getInstance(context);
    }

    public long insert(Build build) {
        SQLiteDatabase database = dbHelper.getWritableDatabase();
        return database.insertOrThrow(DbHelper.TABLE_BUILDS, null, toContentValues(build));
    }

    public List<Build> getAll() {
        SQLiteDatabase database = dbHelper.getReadableDatabase();
        Cursor cursor = database.query(DbHelper.TABLE_BUILDS, BUILD_COLUMNS,
                null, null, null, null, "id DESC");
        try {
            List<Build> builds = new ArrayList<>();
            while (cursor.moveToNext()) {
                builds.add(readBuild(cursor));
            }
            return builds;
        } finally {
            cursor.close();
        }
    }

    public Build getById(long id) {
        SQLiteDatabase database = dbHelper.getReadableDatabase();
        Cursor cursor = database.query(DbHelper.TABLE_BUILDS, BUILD_COLUMNS,
                "id = ?", new String[]{String.valueOf(id)}, null, null, null);
        try {
            if (cursor.moveToFirst()) {
                return readBuild(cursor);
            }
            return null;
        } finally {
            cursor.close();
        }
    }

    public int updateName(long id, String newName) {
        ContentValues values = new ContentValues();
        values.put("name", newName);
        SQLiteDatabase database = dbHelper.getWritableDatabase();
        return database.update(DbHelper.TABLE_BUILDS, values,
                "id = ?", new String[]{String.valueOf(id)});
    }

    public int delete(long id) {
        SQLiteDatabase database = dbHelper.getWritableDatabase();
        return database.delete(DbHelper.TABLE_BUILDS, "id = ?", new String[]{String.valueOf(id)});
    }

    private Build readBuild(Cursor cursor) {
        return new Build(
                cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                cursor.getString(cursor.getColumnIndexOrThrow("name")),
                cursor.getLong(cursor.getColumnIndexOrThrow("frame_id")),
                cursor.getLong(cursor.getColumnIndexOrThrow("motor_id")),
                cursor.getLong(cursor.getColumnIndexOrThrow("prop_id")),
                cursor.getLong(cursor.getColumnIndexOrThrow("battery_id")),
                cursor.getLong(cursor.getColumnIndexOrThrow("fc_id")),
                cursor.getLong(cursor.getColumnIndexOrThrow("camera_id")),
                cursor.getDouble(cursor.getColumnIndexOrThrow("total_weight")),
                cursor.getDouble(cursor.getColumnIndexOrThrow("total_price")),
                cursor.getDouble(cursor.getColumnIndexOrThrow("flight_time_min")),
                cursor.getString(cursor.getColumnIndexOrThrow("created_at")));
    }

    private ContentValues toContentValues(Build build) {
        ContentValues values = new ContentValues();
        values.put("name", build.getName());
        values.put("frame_id", build.getFrameId());
        values.put("motor_id", build.getMotorId());
        values.put("prop_id", build.getPropId());
        values.put("battery_id", build.getBatteryId());
        values.put("fc_id", build.getFcId());
        values.put("camera_id", build.getCameraId());
        values.put("total_weight", build.getTotalWeight());
        values.put("total_price", build.getTotalPrice());
        values.put("flight_time_min", build.getFlightTimeMin());
        values.put("created_at", build.getCreatedAt());
        return values;
    }
}
