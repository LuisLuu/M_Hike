package com.example.m_hikev2.database;
import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.example.m_hikev2.Hike;
import com.example.m_hikev2.Observation;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Database Info
    private static final String DATABASE_NAME = "MHike.db";
    private static final int DATABASE_VERSION = 3; // Final Version

    // ======================================
    // TABLE 1: HIKES
    // ======================================
    public static final String TABLE_HIKES = "hikes";
    public static final String COLUMN_HIKE_ID = "hike_id";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_LOCATION = "location";
    public static final String COLUMN_DATE = "date";
    public static final String COLUMN_PARKING = "parking";
    public static final String COLUMN_LENGTH = "length";
    public static final String COLUMN_DIFFICULTY = "difficulty";
    public static final String COLUMN_DESCRIPTION = "description";
    public static final String COLUMN_RATING = "rating_stars";
    public static final String COLUMN_SIGNAL = "signal_coverage";
    public static final String COLUMN_FISHING = "fishing_spots";
    public static final String COLUMN_ANIMALS = "animals";
    public static final String COLUMN_STREAM = "stream";
    public static final String COLUMN_IMAGE = "image_uri";

    // SQL to Create Hikes Table
    private static final String CREATE_TABLE_HIKES =
            "CREATE TABLE " + TABLE_HIKES + " (" +
                    COLUMN_HIKE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_NAME + " TEXT NOT NULL, " +
                    COLUMN_LOCATION + " TEXT NOT NULL, " +
                    COLUMN_DATE + " TEXT NOT NULL, " +
                    COLUMN_PARKING + " TEXT NOT NULL, " +
                    COLUMN_LENGTH + " REAL NOT NULL, " +
                    COLUMN_DIFFICULTY + " TEXT NOT NULL, " +
                    COLUMN_DESCRIPTION + " TEXT, " +
                    COLUMN_RATING + " INTEGER, " +
                    COLUMN_SIGNAL + " TEXT, " +
                    COLUMN_FISHING + " TEXT, " +
                    COLUMN_ANIMALS + " TEXT, " +
                    COLUMN_STREAM + " TEXT, " +
                    COLUMN_IMAGE + " TEXT" +
                    ");";

    // ======================================
    // TABLE 2: OBSERVATIONS
    // ======================================
    public static final String TABLE_OBSERVATIONS = "observations";
    public static final String COLUMN_OBS_ID = "observation_id";
    public static final String COLUMN_OBS_HIKE_ID = "hike_id_fk";
    public static final String COLUMN_OBSERVATION = "observation";
    public static final String COLUMN_TIME = "time";
    public static final String COLUMN_COMMENTS = "comments";

    private static final String CREATE_TABLE_OBSERVATIONS =
            "CREATE TABLE " + TABLE_OBSERVATIONS + " (" +
                    COLUMN_OBS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_OBS_HIKE_ID + " INTEGER, " +
                    COLUMN_OBSERVATION + " TEXT NOT NULL, " +
                    COLUMN_TIME + " TEXT NOT NULL, " +
                    COLUMN_COMMENTS + " TEXT, " +
                    "FOREIGN KEY(" + COLUMN_OBS_HIKE_ID + ") REFERENCES " + TABLE_HIKES + "(" + COLUMN_HIKE_ID + ") ON DELETE CASCADE" +
                    ");";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_HIKES);
        db.execSQL(CREATE_TABLE_OBSERVATIONS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HIKES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_OBSERVATIONS);
        onCreate(db);
    }

    // --- INSERT HIKE ---
    public long insertHike(Hike hike) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, hike.getName());
        values.put(COLUMN_LOCATION, hike.getLocation());
        values.put(COLUMN_DATE, hike.getDate());
        values.put(COLUMN_PARKING, hike.getParking());
        values.put(COLUMN_LENGTH, hike.getLength());
        values.put(COLUMN_DIFFICULTY, hike.getDifficulty());
        values.put(COLUMN_DESCRIPTION, hike.getDescription());
        values.put(COLUMN_RATING, hike.getRating());
        values.put(COLUMN_SIGNAL, hike.getSignal());
        values.put(COLUMN_FISHING, hike.getFishing());
        values.put(COLUMN_ANIMALS, hike.getAnimals());
        values.put(COLUMN_STREAM, hike.getStream());
        values.put(COLUMN_IMAGE, hike.getImageUri());
        long id = db.insert(TABLE_HIKES, null, values);
        db.close();
        return id;
    }

    // --- UPDATE HIKE ---
    public int updateHike(Hike hike) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, hike.getName());
        values.put(COLUMN_LOCATION, hike.getLocation());
        values.put(COLUMN_DATE, hike.getDate());
        values.put(COLUMN_PARKING, hike.getParking());
        values.put(COLUMN_LENGTH, hike.getLength());
        values.put(COLUMN_DIFFICULTY, hike.getDifficulty());
        values.put(COLUMN_DESCRIPTION, hike.getDescription());
        values.put(COLUMN_RATING, hike.getRating());
        values.put(COLUMN_SIGNAL, hike.getSignal());
        values.put(COLUMN_FISHING, hike.getFishing());
        values.put(COLUMN_ANIMALS, hike.getAnimals());
        values.put(COLUMN_STREAM, hike.getStream());
        values.put(COLUMN_IMAGE, hike.getImageUri());
        return db.update(TABLE_HIKES, values, COLUMN_HIKE_ID + "=?", new String[]{String.valueOf(hike.getId())});
    }

    // --- DELETE HIKE ---
    public void deleteHike(long hikeId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_HIKES, COLUMN_HIKE_ID + "=?", new String[]{String.valueOf(hikeId)});
        db.close();
    }

    // --- READ ONE HIKE ---
    public Hike getHike(long hikeId) {
        SQLiteDatabase db = this.getReadableDatabase();
        android.database.Cursor cursor = db.query(TABLE_HIKES, null,
                COLUMN_HIKE_ID + "=?", new String[]{String.valueOf(hikeId)},
                null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            Hike hike = extractHikeFromCursor(cursor);
            cursor.close();
            return hike;
        }
        if (cursor != null) cursor.close();
        return null;
    }

    // --- READ ALL HIKES ---
    public List<Hike> getAllHikes() {
        List<Hike> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        android.database.Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_HIKES + " ORDER BY " + COLUMN_HIKE_ID + " DESC", null);
        if (cursor.moveToFirst()) {
            do { list.add(extractHikeFromCursor(cursor)); } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    // --- SEARCH HIKES ---
    public List<Hike> searchHikes(String query) {
        List<Hike> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        android.database.Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_HIKES + " WHERE " + COLUMN_NAME + " LIKE '%" + query + "%' ORDER BY " + COLUMN_HIKE_ID + " DESC", null);
        if (cursor.moveToFirst()) {
            do { list.add(extractHikeFromCursor(cursor)); } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    // --- HELPER: Extract Data ---
    private Hike extractHikeFromCursor(android.database.Cursor cursor) {
        Hike hike = new Hike(
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOCATION)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PARKING)),
                cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_LENGTH)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DIFFICULTY)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RATING)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SIGNAL)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FISHING)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ANIMALS)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STREAM)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMAGE))
        );
        hike.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_HIKE_ID)));
        return hike;
    }

    // --- OBSERVATION CRUD ---
    public long insertObservation(Observation obs) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_OBS_HIKE_ID, obs.getHikeId());
        values.put(COLUMN_OBSERVATION, obs.getObservation());
        values.put(COLUMN_TIME, obs.getTime());
        values.put(COLUMN_COMMENTS, obs.getComments());
        long id = db.insert(TABLE_OBSERVATIONS, null, values);
        db.close();
        return id;
    }

    public List<Observation> getObservations(long hikeId) {
        List<Observation> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        android.database.Cursor cursor = db.query(TABLE_OBSERVATIONS, null, COLUMN_OBS_HIKE_ID + "=?", new String[]{String.valueOf(hikeId)}, null, null, COLUMN_OBS_ID + " DESC");
        if (cursor.moveToFirst()) {
            do {
                Observation obs = new Observation(hikeId,
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OBSERVATION)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TIME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COMMENTS)));
                obs.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_OBS_ID)));
                list.add(obs);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public void deleteObservation(long obsId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_OBSERVATIONS, COLUMN_OBS_ID + "=?", new String[]{String.valueOf(obsId)});
        db.close();
    }

    // --- RESET DATABASE (Feature B) ---
    public void deleteAllHikes() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_HIKES, null, null); // Deletes all rows
        db.delete(TABLE_OBSERVATIONS, null, null); // Cascade should handle this, but safety first
        db.close();
    }

    // --- FILTER HIKES BY CATEGORY ---
    public java.util.List<Hike> filterHikesByCategory(String category) {
        java.util.List<Hike> hikeList = new java.util.ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String selectQuery = "";

        // Determine query based on category
        switch (category) {
            case "Animals":
                // Show hikes where animals are NOT "N/A"
                selectQuery = "SELECT * FROM " + TABLE_HIKES + " WHERE " + COLUMN_ANIMALS + " != 'N/A' ORDER BY " + COLUMN_HIKE_ID + " DESC";
                break;
            case "Fishing":
                selectQuery = "SELECT * FROM " + TABLE_HIKES + " WHERE " + COLUMN_FISHING + " = 'Yes' ORDER BY " + COLUMN_HIKE_ID + " DESC";
                break;
            case "Water": // Assuming 'Stream' counts as Water
                selectQuery = "SELECT * FROM " + TABLE_HIKES + " WHERE " + COLUMN_STREAM + " = 'Yes' ORDER BY " + COLUMN_HIKE_ID + " DESC";
                break;
            case "Camp fires":
                // We don't actually have a 'Camp fire' column in our current DB schema!
                // Realist option: Filter by "Parking" as a proxy, or just show all for now.
                // Let's just return all for now to prevent a crash, or you can add a column later.
                selectQuery = "SELECT * FROM " + TABLE_HIKES + " ORDER BY " + COLUMN_HIKE_ID + " DESC";
                break;
            default:
                selectQuery = "SELECT * FROM " + TABLE_HIKES + " ORDER BY " + COLUMN_HIKE_ID + " DESC";
                break;
        }

        android.database.Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                hikeList.add(extractHikeFromCursor(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return hikeList;
    }

    // --- GALLERY: Get all non-empty image URIs ---
    public List<String> getAllImageUris() {
        List<String> uriList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Query: Select image_uri FROM hikes WHERE image_uri IS NOT NULL AND image_uri != ''
        String query = "SELECT " + COLUMN_IMAGE + " FROM " + TABLE_HIKES +
                " WHERE " + COLUMN_IMAGE + " IS NOT NULL AND " + COLUMN_IMAGE + " != ''";

        android.database.Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                String uri = cursor.getString(0);
                uriList.add(uri);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return uriList;
    }
}