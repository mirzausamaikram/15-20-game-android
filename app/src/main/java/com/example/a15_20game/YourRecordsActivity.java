// This activity displays the game records stored in SQLite in a ListView
package com.example.a15_20game;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class YourRecordsActivity extends AppCompatActivity {

    // ListView to display game records
    private ListView lvRecords;
    // Back button to return to main menu
    private Button btnBackRecords;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_your_records);

        // Link ListView and Button from XML
        lvRecords = findViewById(R.id.lvRecords);
        btnBackRecords = findViewById(R.id.btnBackRecords);

        // Create a list to hold record strings
        ArrayList<String> records = new ArrayList<>();
        // Initialize database helper to read from SQLite
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;

        try {
            // SQL query to get all records, latest first
            cursor = db.rawQuery("SELECT * FROM GamesLog ORDER BY gameDate DESC, gameTime DESC", null);

            if (cursor.getCount() == 0) {
                records.add("No records yet.");
            } else {
                // Loop through results and build strings for ListView
                while (cursor.moveToNext()) {
                    String date = cursor.getString(cursor.getColumnIndexOrThrow("gameDate"));
                    String time = cursor.getString(cursor.getColumnIndexOrThrow("gameTime"));
                    String opponent = cursor.getString(cursor.getColumnIndexOrThrow("opponentName"));
                    String result = cursor.getString(cursor.getColumnIndexOrThrow("winOrLost"));
                    records.add("Date: " + date + " Time: " + time + " vs " + opponent + " - " + result);
                }
            }
        } catch (Exception e) {
            records.add("Error loading records!");
        } finally {
            // Clean up cursor and DB
            if (cursor != null) cursor.close();
            db.close();
        }

        // Set up adapter to display records in ListView
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, records);
        lvRecords.setAdapter(adapter);

        // When back button is clicked, close this screen
        btnBackRecords.setOnClickListener(v -> finish());
    }
}
