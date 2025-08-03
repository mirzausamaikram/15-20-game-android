package com.example.a15_20game;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    // Buttons for navigating through the main menu
    private Button btnPlay, btnYourRecords, btnClose, btnBackMain;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Link UI buttons with their respective XML components
        btnPlay = findViewById(R.id.btnPlay);
        btnYourRecords = findViewById(R.id.btnYourRecords);
        btnClose = findViewById(R.id.btnClose);
        btnBackMain = findViewById(R.id.btnBackMain);

        // When 'Play' button is clicked, go to opponent selection screen
        btnPlay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, ChooseOpponentActivity.class);
                startActivity(intent);
            }
        });

        // When 'Your Records' button is clicked, show past game records
        btnYourRecords.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, YourRecordsActivity.class);
                startActivity(intent);
            }
        });

        // Close the app when 'Close' button is clicked
        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Also close the app when 'Back' button is clicked (optional duplicate functionality)
        btnBackMain.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
}