package com.example.a15_20game;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import androidx.appcompat.app.AppCompatActivity;

public class ChooseOpponentActivity extends AppCompatActivity {

    // Spinner to show list of opponent names
    private Spinner spinnerOpponent;
    // Button to start the game after selecting opponent
    private Button btnStartGame;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_choose_opponent);

        // Link XML views to Java variables
        spinnerOpponent = findViewById(R.id.spinnerOpponent);
        btnStartGame = findViewById(R.id.btnStartGame);

        // Create an array of opponent names
        String[] opponents = {"Usama", "Rubana", "Shahkar", "Moni", "Amna"};

        // Set up Spinner using adapter to show opponent list
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, opponents);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerOpponent.setAdapter(adapter);

        // Start Game button: Send selected opponent name to GameActivity
        btnStartGame.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String selectedOpponent = spinnerOpponent.getSelectedItem().toString();
                Intent intent = new Intent(ChooseOpponentActivity.this, GameActivity.class);
                intent.putExtra("opponentName", selectedOpponent);
                startActivity(intent);
                finish();
            }
        });
    }
}
