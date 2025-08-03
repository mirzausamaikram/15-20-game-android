// Student-friendly version of GameActivity.java with animation and clear structure
// For ITP4501 PTMS Assignment (15,20 Game)

package com.example.a15_20game;

import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONObject;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.*;
import android.database.sqlite.SQLiteDatabase;

public class GameActivity extends AppCompatActivity {

    // TextViews to display game result and opponent hand info
    TextView tvResult, tvServerHands;

    // ImageButtons representing the human player's hand gestures (palm or fist)
    ImageButton btnLeftPalm, btnRightPalm, btnLeftFist, btnRightFist;
    ImageButton btnServerLeftPalm, btnServerRightPalm, btnServerLeftFist, btnServerRightFist;

    // Control buttons and other UI components
    Button btnGuess, btnPlay, btnContinue, btnFinish, btnBackGame;
    ImageView ivSmiley;
    Spinner spinnerGuess;

    // Variables to store hand values, guesses, rounds, and win counts
    int leftHand = 5, rightHand = 5;
    int serverLeft = 0, serverRight = 0;
    int humanGuess = -1, serverGuess = -1;
    int prevLeft = 5, prevRight = 5, rounds = 0;
    int humanWin = 0, serverWin = 0;
    boolean isHumanTurn = true;

    // Opponent name and helper classes
    String opponentName;
    Random random = new Random();
    Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        // Get opponent name from intent
        opponentName = getIntent().getStringExtra("opponentName");
        if (opponentName == null) opponentName = "Opponent";

        // Link all XML views (TextViews, Buttons, ImageButtons, etc.) to their Java variables
        linkViews();

        // Set up guess spinner and button listeners
        setupGuessSpinner();
        setupHandButtons();
        setupPlayControls();

        tvResult.setText("Your Turn");
        btnBackGame.setVisibility(View.VISIBLE);
    }

    // This method links UI elements from the XML layout to Java variables using findViewById
    void linkViews() {
        tvResult = findViewById(R.id.tvResult);
        tvServerHands = findViewById(R.id.tvServerHands);

        btnLeftPalm = findViewById(R.id.btnLeftPalm);
        btnRightPalm = findViewById(R.id.btnRightPalm);
        btnLeftFist = findViewById(R.id.btnLeftFist);
        btnRightFist = findViewById(R.id.btnRightFist);

        btnServerLeftPalm = findViewById(R.id.btnServerLeftPalm);
        btnServerRightPalm = findViewById(R.id.btnServerRightPalm);
        btnServerLeftFist = findViewById(R.id.btnServerLeftFist);
        btnServerRightFist = findViewById(R.id.btnServerRightFist);

        btnGuess = findViewById(R.id.btnGuess);
        btnPlay = findViewById(R.id.btnPlay);
        btnContinue = findViewById(R.id.btnContinue);
        btnFinish = findViewById(R.id.btnFinish);
        btnBackGame = findViewById(R.id.btnBackGame);

        ivSmiley = findViewById(R.id.ivSmiley);
        spinnerGuess = findViewById(R.id.spinnerGuess);
    }

    // This method sets up the guess spinner with possible guess values (0 to 20)
    void setupGuessSpinner() {
        ArrayList<Integer> guesses = new ArrayList<>(Arrays.asList(0, 5, 10, 15, 20));
        ArrayAdapter<Integer> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, guesses);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGuess.setAdapter(adapter);

        spinnerGuess.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                humanGuess = (int) parent.getItemAtPosition(position);
                spinnerGuess.setVisibility(View.GONE);
                btnPlay.setVisibility(View.VISIBLE);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    // This method sets up the player's hand buttons with click listeners
    void setupHandButtons() {
        btnLeftPalm.setOnClickListener(v -> switchHand(btnLeftPalm, btnLeftFist, true, 0));
        btnLeftFist.setOnClickListener(v -> switchHand(btnLeftFist, btnLeftPalm, true, 5));
        btnRightPalm.setOnClickListener(v -> switchHand(btnRightPalm, btnRightFist, false, 0));
        btnRightFist.setOnClickListener(v -> switchHand(btnRightFist, btnRightPalm, false, 5));
    }

    // Handles changing hand gesture (palm/fist)
    void switchHand(ImageButton hide, ImageButton show, boolean isLeft, int value) {
        hide.setVisibility(View.GONE);
        show.setVisibility(View.VISIBLE);
        if (isLeft) leftHand = value;
        else rightHand = value;
    }

    // This method sets up play control buttons (Play, Guess, Continue, Finish)
    void setupPlayControls() {
        btnGuess.setOnClickListener(v -> spinnerGuess.setVisibility(View.VISIBLE));

        btnPlay.setOnClickListener(v -> {
            if (isHumanTurn) playHumanTurn();
            else playServerTurn();
        });

        btnContinue.setOnClickListener(v -> resetGame());
        btnFinish.setOnClickListener(v -> finish());
        btnBackGame.setOnClickListener(v -> finish());
    }

    // Handles the human player's turn
    void playHumanTurn() {
        if (leftHand == 5 && rightHand == 5) {
            tvResult.setText("Choose your hands!");
            return;
        }
        prevLeft = leftHand;
        prevRight = rightHand;
        isHumanTurn = false;
        rounds++;
        btnPlay.setVisibility(View.GONE);
        handler.postDelayed(() -> new DownloadTask().execute("https://assign-mobileasignment-ihudikcgpf.cn-hongkong.fcapp.run"), 1000);
    }

    // Handles the server's turn
    void playServerTurn() {
        checkGuess();
        if (checkWinCondition()) {
            endGame();
            return;
        }
        isHumanTurn = true;
        resetHandUI();
        btnPlay.setVisibility(View.VISIBLE);
        tvResult.setText("Your Turn");
    }

    // Compares the human player's guess to actual total
    void checkGuess() {
        int total = prevLeft + prevRight + serverLeft + serverRight;
        if (humanGuess == total && (humanGuess == 15 || humanGuess == 20)) {
            humanWin++;
            animateSmiley();
            tvResult.setText("Correct! Total: " + total);
        } else {
            tvResult.setText("Wrong! Your Guess: " + humanGuess + ", Total: " + total);
        }
    }

    // Compares server's guess to actual total
    void checkServerGuess() {
        int total = leftHand + rightHand + serverLeft + serverRight;
        if (serverGuess == total && (serverGuess == 15 || serverGuess == 20)) {
            serverWin++;
            animateSmiley();
            tvResult.setText(opponentName + " guessed correctly!");
        } else {
            tvResult.setText(opponentName + " guessed wrong. Guess: " + serverGuess);
        }
    }

    // Show animation when someone wins a round
    void animateSmiley() {
        ivSmiley.setVisibility(View.VISIBLE);
        Animation animation = AnimationUtils.loadAnimation(this, R.anim.bounce);
        ivSmiley.startAnimation(animation);
    }

    // Check if win condition met (3 wins or 6 rounds)
    boolean checkWinCondition() {
        return (humanWin >= 3 || serverWin >= 3 || rounds >= 6);
    }

    // Show result and log game
    void endGame() {
        String result;
        if (humanWin >= 3) result = "Win";
        else if (serverWin >= 3) result = "Lose";
        else result = "Draw";

        tvResult.setText("Game Over: " + result);
        logResult(result);
        btnContinue.setVisibility(View.VISIBLE);
        btnFinish.setVisibility(View.VISIBLE);
    }

    // Reset game UI for next round
    void resetGame() {
        resetHandUI();
        spinnerGuess.setVisibility(View.GONE);
        ivSmiley.setVisibility(View.GONE);
        btnContinue.setVisibility(View.GONE);
        btnPlay.setVisibility(View.VISIBLE);
    }

    // Reset all hand buttons to default state
    void resetHandUI() {
        btnLeftPalm.setVisibility(View.VISIBLE);
        btnRightPalm.setVisibility(View.VISIBLE);
        btnLeftFist.setVisibility(View.GONE);
        btnRightFist.setVisibility(View.GONE);
        btnServerLeftPalm.setVisibility(View.GONE);
        btnServerRightPalm.setVisibility(View.GONE);
        btnServerLeftFist.setVisibility(View.GONE);
        btnServerRightFist.setVisibility(View.GONE);
    }

    // Update opponent's hand gesture UI
    void updateServerHands() {
        if (serverLeft == 5) btnServerLeftPalm.setVisibility(View.VISIBLE);
        else btnServerLeftFist.setVisibility(View.VISIBLE);

        if (serverRight == 5) btnServerRightPalm.setVisibility(View.VISIBLE);
        else btnServerRightFist.setVisibility(View.VISIBLE);
    }

    // Save result to database
    void logResult(String outcome) {
        DatabaseHelper db = new DatabaseHelper(this);
        SQLiteDatabase writableDB = db.getWritableDatabase();
        String date = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        String time = new SimpleDateFormat("HH:mm:ss").format(new Date());

        writableDB.execSQL("INSERT INTO GamesLog (gameDate, gameTime, opponentName, winOrLost, rounds) VALUES (?, ?, ?, ?, ?)",
                new Object[]{date, time, opponentName, outcome, rounds});
        writableDB.close();
    }

    // Download JSON result from server for opponent hand and guess
    class DownloadTask extends AsyncTask<String, Void, String> {
        @Override
        protected String doInBackground(String... urls) {
            try {
                HttpURLConnection con = (HttpURLConnection) new URL(urls[0]).openConnection();
                con.setConnectTimeout(5000);
                con.setReadTimeout(5000);
                BufferedReader reader = new BufferedReader(new InputStreamReader(con.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) sb.append(line);
                con.disconnect();
                return sb.toString();
            } catch (Exception e) {
                int randLeft = random.nextBoolean() ? 5 : 0;
                int randRight = random.nextBoolean() ? 5 : 0;
                int randGuess = random.nextInt(5) * 5;
                return "{\"left\":" + randLeft + ",\"right\":" + randRight + ",\"guess\":" + randGuess + "}";
            }
        }

        @Override
        protected void onPostExecute(String result) {
            try {
                JSONObject json = new JSONObject(result);
                serverLeft = json.getInt("left");
                serverRight = json.getInt("right");
                serverGuess = json.getInt("guess");
                updateServerHands();
                checkServerGuess();
                if (checkWinCondition()) endGame();
            } catch (Exception e) {
                tvResult.setText("Error reading server!");
            }
        }
    }
} 