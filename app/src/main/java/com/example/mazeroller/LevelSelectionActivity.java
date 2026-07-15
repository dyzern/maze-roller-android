package com.example.mazeroller;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class LevelSelectionActivity extends AppCompatActivity {

    private String username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_level_selection);

        // Retrieve the username from the previous activity
        username = getIntent().getStringExtra("USERNAME");


        // Assign click listeners for level buttons
        for (int level = 1; level <= 10; level++) {
            final int currentLevel = level; // Create a local final variable for lambda
            int buttonId = getResources().getIdentifier("level" + currentLevel + "Button", "id", getPackageName());
            findViewById(buttonId).setOnClickListener(view -> startLevel(currentLevel));
        }

        // Assign click listeners for trophy icons (scoreboards)
        for (int level = 1; level <= 10; level++) {
            final int currentLevel = level; // Create a local final variable for lambda
            int trophyId = getResources().getIdentifier("trophy" + currentLevel, "id", getPackageName());
            findViewById(trophyId).setOnClickListener(view -> showScoreboard(currentLevel));
        }
    }

    // Start a specific level
    private void startLevel(int level) {
        Intent intent = new Intent(LevelSelectionActivity.this, MainActivity.class);
        intent.putExtra("USERNAME", username);
        intent.putExtra("LEVEL", level);
        startActivity(intent);

        // Optional Toast to confirm level selection
        Toast.makeText(this, "Starting Level " + level, Toast.LENGTH_SHORT).show();
    }

    private void showScoreboard(int level) {
        // Retrieve the best time from SharedPreferences
        SharedPreferences preferences = getSharedPreferences("GameRecords", MODE_PRIVATE);
        String bestTimeKey = "best_time_level_" + level;
        String bestTime = preferences.getString(bestTimeKey, "No record yet");
        String bestPlayerKey = "best_player_level_" + level;
        String bestPlayer = preferences.getString(bestPlayerKey, "N/A");

        // Create a dialog to display the scoreboard
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Scoreboard for Level " + level);
        builder.setMessage("Best Time: " + bestTime + "\nBy: " + bestPlayer);
        builder.setPositiveButton("OK", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

}