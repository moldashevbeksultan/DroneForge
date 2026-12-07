package com.example.droneforge.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DbHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "droneforge.db";
    public static final int DATABASE_VERSION = 1;

    public static final String TABLE_PARTS = "parts";
    public static final String TABLE_BUILDS = "builds";
    public static final String TABLE_FLIGHT_LOG = "flight_log";

    private static DbHelper instance;

    public static synchronized DbHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DbHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase database) {
        createTables(database);
        insertInitialParts(database);
    }

    private void createTables(SQLiteDatabase database) {
        database.execSQL("CREATE TABLE " + TABLE_PARTS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "category TEXT NOT NULL, " +
                "price REAL NOT NULL, " +
                "weight_g REAL NOT NULL, " +
                "thrust_g REAL NOT NULL DEFAULT 0, " +
                "capacity_mah INTEGER NOT NULL DEFAULT 0, " +
                "image_res TEXT)");

        database.execSQL("CREATE TABLE " + TABLE_BUILDS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "frame_id INTEGER NOT NULL DEFAULT 0, " +
                "motor_id INTEGER NOT NULL DEFAULT 0, " +
                "prop_id INTEGER NOT NULL DEFAULT 0, " +
                "battery_id INTEGER NOT NULL DEFAULT 0, " +
                "fc_id INTEGER NOT NULL DEFAULT 0, " +
                "camera_id INTEGER NOT NULL DEFAULT 0, " +
                "total_weight REAL NOT NULL DEFAULT 0, " +
                "total_price REAL NOT NULL DEFAULT 0, " +
                "flight_time_min REAL NOT NULL DEFAULT 0, " +
                "created_at TEXT NOT NULL)");

        database.execSQL("CREATE TABLE " + TABLE_FLIGHT_LOG + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "build_id INTEGER NOT NULL DEFAULT 0, " +
                "pilot_name TEXT NOT NULL, " +
                "score INTEGER NOT NULL DEFAULT 0, " +
                "played_at TEXT NOT NULL)");
    }

    private void insertInitialParts(SQLiteDatabase database) {
        database.beginTransaction();
        try {
            addPart(database, "AeroX 5-inch Carbon Frame", "frame", 42.90, 112, 0, 0, "frame");
            addPart(database, "SkyHawk 7-inch Long Range Frame", "frame", 68.50, 185, 0, 0, "frame");
            addPart(database, "MicroBee 3-inch Frame", "frame", 29.90, 74, 0, 0, "frame");
            addPart(database, "CineGuard 3.5-inch Cinewhoop Frame", "frame", 54.00, 138, 0, 0, "frame");
            addPart(database, "Titanium X8 Heavy Lift Frame", "frame", 119.00, 420, 0, 0, "frame");

            addPart(database, "Racer 2207 1750KV Motor", "motor", 24.50, 32, 1250, 0, "motor");
            addPart(database, "Endurance 2806.5 1300KV Motor", "motor", 31.90, 43, 1450, 0, "motor");
            addPart(database, "Micro 1404 3800KV Motor", "motor", 17.80, 14, 520, 0, "motor");
            addPart(database, "Cine 2004 3000KV Motor", "motor", 22.00, 23, 760, 0, "motor");
            addPart(database, "Lift 4114 400KV Motor", "motor", 59.00, 155, 5200, 0, "motor");

            addPart(database, "TriBlade 5x4.3 Propeller Set", "prop", 4.50, 18, 0, 0, "prop");
            addPart(database, "LongRange 7x3.5 Propeller Set", "prop", 6.90, 31, 0, 0, "prop");
            addPart(database, "Micro 3x2.5 Propeller Set", "prop", 3.20, 7, 0, 0, "prop");
            addPart(database, "Cine 3.5x3 Propeller Set", "prop", 4.90, 12, 0, 0, "prop");
            addPart(database, "CarbonLift 15x5.5 Propeller Set", "prop", 18.00, 96, 0, 0, "prop");

            addPart(database, "LiPo 4S 1500mAh 100C", "battery", 28.00, 178, 0, 1500, "battery");
            addPart(database, "LiPo 6S 1300mAh 120C", "battery", 34.90, 235, 0, 1300, "battery");
            addPart(database, "LiPo 3S 850mAh 75C", "battery", 17.50, 83, 0, 850, "battery");
            addPart(database, "LiPo 4S 2200mAh 60C", "battery", 36.00, 248, 0, 2200, "battery");
            addPart(database, "Li-ion 6S 4000mAh Long Range", "battery", 89.00, 520, 0, 4000, "battery");

            addPart(database, "FlightCore F7 V3 Controller", "fc", 69.00, 12, 0, 0, "fc");
            addPart(database, "NanoF4 AIO Controller", "fc", 48.00, 8, 0, 0, "fc");
            addPart(database, "SkyLink H7 GPS Flight Controller", "fc", 92.00, 18, 0, 0, "fc");
            addPart(database, "CineStack F405 Controller", "fc", 57.50, 15, 0, 0, "fc");
            addPart(database, "HeavyLift Pixhawk Mini Controller", "fc", 149.00, 32, 0, 0, "fc");

            addPart(database, "FPV NanoCam 1200TVL", "camera", 32.00, 9, 0, 0, "camera");
            addPart(database, "ActionCam 4K Micro", "camera", 119.00, 42, 0, 0, "camera");
            addPart(database, "CineView Low-Light Camera", "camera", 64.50, 16, 0, 0, "camera");
            addPart(database, "Digital HD Air Unit Camera", "camera", 139.00, 28, 0, 0, "camera");
            addPart(database, "SurveyCam Global Shutter", "camera", 229.00, 54, 0, 0, "camera");

            database.setTransactionSuccessful();
        } finally {
            database.endTransaction();
        }
    }

    private void addPart(SQLiteDatabase database, String name, String category, double price,
                         double weightG, double thrustG, int capacityMah, String imageRes) {
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("category", category);
        values.put("price", price);
        values.put("weight_g", weightG);
        values.put("thrust_g", thrustG);
        values.put("capacity_mah", capacityMah);
        values.put("image_res", imageRes);
        database.insertOrThrow(TABLE_PARTS, null, values);
    }

    @Override
    public void onUpgrade(SQLiteDatabase database, int oldVersion, int newVersion) {
        database.execSQL("DROP TABLE IF EXISTS " + TABLE_FLIGHT_LOG);
        database.execSQL("DROP TABLE IF EXISTS " + TABLE_BUILDS);
        database.execSQL("DROP TABLE IF EXISTS " + TABLE_PARTS);
        createTables(database);
        insertInitialParts(database);
    }
}
