package com.example.a15_20game;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

// This class helps create and manage the SQLite database for storing game results
public class DatabaseHelper extends SQLiteOpenHelper {

    // Database name and version
    private static final String DATABASE_NAME = "GameDatabase.db";
    private static final int DATABASE_VERSION = 1;

    // Table name and create query for storing game logs
    private static final String TABLE_NAME = "GamesLog";
    private static final String CREATE_TABLE = "CREATE TABLE " + TABLE_NAME + " (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "gameDate TEXT, " +
            "gameTime TEXT, " +
            "opponentName TEXT, " +
            "winOrLost TEXT, " +
            "rounds INTEGER)";

    // Constructor
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Called only the first time the DB is created
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE); // Create the game log table
    }

    // Called if DB version is updated (drops old table and recreates)
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }
}
