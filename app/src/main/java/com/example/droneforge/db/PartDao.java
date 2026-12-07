package com.example.droneforge.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.droneforge.model.Part;

import java.util.ArrayList;
import java.util.List;

public class PartDao {

    private static final String[] PART_COLUMNS = {
            "id", "name", "category", "price", "weight_g",
            "thrust_g", "capacity_mah", "image_res"
    };

    private final DbHelper dbHelper;

    public PartDao(Context context) {
        dbHelper = DbHelper.getInstance(context);
    }

    public long insert(Part part) {
        SQLiteDatabase database = dbHelper.getWritableDatabase();
        return database.insertOrThrow(DbHelper.TABLE_PARTS, null, toContentValues(part));
    }

    public List<Part> getAll() {
        SQLiteDatabase database = dbHelper.getReadableDatabase();
        Cursor cursor = database.query(DbHelper.TABLE_PARTS, PART_COLUMNS,
                null, null, null, null, "name ASC");
        try {
            return readParts(cursor);
        } finally {
            cursor.close();
        }
    }

    public List<Part> getByCategory(String category) {
        SQLiteDatabase database = dbHelper.getReadableDatabase();
        Cursor cursor = database.query(DbHelper.TABLE_PARTS, PART_COLUMNS,
                "category = ?", new String[]{category}, null, null, "name ASC");
        try {
            return readParts(cursor);
        } finally {
            cursor.close();
        }
    }

    public List<Part> getByCategoryOrderByPrice(String category) {
        return getPartsByCategoryOrder(category, "price ASC, name ASC");
    }

    public List<Part> getByCategoryOrderByWeight(String category) {
        return getPartsByCategoryOrder(category, "weight_g ASC, name ASC");
    }

    private List<Part> getPartsByCategoryOrder(String category, String orderBy) {
        SQLiteDatabase database = dbHelper.getReadableDatabase();
        Cursor cursor = database.query(DbHelper.TABLE_PARTS, PART_COLUMNS,
                "category = ?", new String[]{category}, null, null, orderBy);
        try {
            return readParts(cursor);
        } finally {
            cursor.close();
        }
    }

    public Part getById(long id) {
        SQLiteDatabase database = dbHelper.getReadableDatabase();
        Cursor cursor = database.query(DbHelper.TABLE_PARTS, PART_COLUMNS,
                "id = ?", new String[]{String.valueOf(id)}, null, null, null);
        try {
            if (cursor.moveToFirst()) {
                return readPart(cursor);
            }
            return null;
        } finally {
            cursor.close();
        }
    }

    public List<Part> getAllOrderByPrice() {
        return getPartsOrderBy("price ASC, name ASC");
    }

    public List<Part> getAllOrderByWeight() {
        return getPartsOrderBy("weight_g ASC, name ASC");
    }

    private List<Part> getPartsOrderBy(String orderBy) {
        SQLiteDatabase database = dbHelper.getReadableDatabase();
        Cursor cursor = database.query(DbHelper.TABLE_PARTS, PART_COLUMNS,
                null, null, null, null, orderBy);
        try {
            return readParts(cursor);
        } finally {
            cursor.close();
        }
    }

    public List<CategoryStats> getStatsByCategory() {
        SQLiteDatabase database = dbHelper.getReadableDatabase();
        Cursor cursor = database.query(
                DbHelper.TABLE_PARTS,
                new String[]{"category", "COUNT(*) AS part_count", "AVG(price) AS average_price"},
                null,
                null,
                "category",
                null,
                "category ASC");
        List<CategoryStats> stats = new ArrayList<>();
        try {
            while (cursor.moveToNext()) {
                stats.add(new CategoryStats(
                        cursor.getString(cursor.getColumnIndexOrThrow("category")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("part_count")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("average_price"))));
            }
            return stats;
        } finally {
            cursor.close();
        }
    }

    public int update(Part part) {
        SQLiteDatabase database = dbHelper.getWritableDatabase();
        return database.update(DbHelper.TABLE_PARTS, toContentValues(part),
                "id = ?", new String[]{String.valueOf(part.getId())});
    }

    public int delete(long id) {
        SQLiteDatabase database = dbHelper.getWritableDatabase();
        return database.delete(DbHelper.TABLE_PARTS, "id = ?", new String[]{String.valueOf(id)});
    }

    private List<Part> readParts(Cursor cursor) {
        List<Part> parts = new ArrayList<>();
        while (cursor.moveToNext()) {
            parts.add(readPart(cursor));
        }
        return parts;
    }

    private Part readPart(Cursor cursor) {
        return new Part(
                cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                cursor.getString(cursor.getColumnIndexOrThrow("name")),
                cursor.getString(cursor.getColumnIndexOrThrow("category")),
                cursor.getDouble(cursor.getColumnIndexOrThrow("price")),
                cursor.getDouble(cursor.getColumnIndexOrThrow("weight_g")),
                cursor.getDouble(cursor.getColumnIndexOrThrow("thrust_g")),
                cursor.getInt(cursor.getColumnIndexOrThrow("capacity_mah")),
                cursor.getString(cursor.getColumnIndexOrThrow("image_res")));
    }

    private ContentValues toContentValues(Part part) {
        ContentValues values = new ContentValues();
        values.put("name", part.getName());
        values.put("category", part.getCategory());
        values.put("price", part.getPrice());
        values.put("weight_g", part.getWeightG());
        values.put("thrust_g", part.getThrustG());
        values.put("capacity_mah", part.getCapacityMah());
        values.put("image_res", part.getImageRes());
        return values;
    }

    public static class CategoryStats {
        private final String category;
        private final int partCount;
        private final double averagePrice;

        public CategoryStats(String category, int partCount, double averagePrice) {
            this.category = category;
            this.partCount = partCount;
            this.averagePrice = averagePrice;
        }

        public String getCategory() {
            return category;
        }

        public int getPartCount() {
            return partCount;
        }

        public double getAveragePrice() {
            return averagePrice;
        }
    }
}
