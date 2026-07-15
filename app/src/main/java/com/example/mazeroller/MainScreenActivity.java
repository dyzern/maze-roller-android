package com.example.mazeroller;

import android.content.Intent;
import android.content.SharedPreferences;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.MediaController;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.appcompat.app.AppCompatActivity;

public class MainScreenActivity extends AppCompatActivity {

    private String username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_screen);

        // Find the VideoView
        VideoView videoView = findViewById(R.id.videoBackground);

        // Set the path to the video file in the res/raw folder
        String videoPath = "android.resource://" + getPackageName() + "/" + R.raw.background_video;
        videoView.setVideoPath(videoPath);

        // Remove o controlador de mídia
        videoView.setMediaController(null);

        videoView.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
            @Override
            public void onPrepared(MediaPlayer mp) {
                mp.setLooping(true); // Loop infinito no vídeo
            }
        });

        // Start the video
        videoView.start();

        // Initialize UI Elements
        EditText usernameInput = findViewById(R.id.usernameInput);
        Button startGameButton = findViewById(R.id.startGameButton);

        // Handle Start Game Button Click
        startGameButton.setOnClickListener(view -> {
            String username = usernameInput.getText().toString().trim();

            if (username.isEmpty()) {
                // Show a message if no username is entered
                Toast.makeText(MainScreenActivity.this, "Please enter a username", Toast.LENGTH_SHORT).show();
            } else {
                // Launch the Level Selection activity and pass the username
                Intent intent = new Intent(MainScreenActivity.this, LevelSelectionActivity.class);
                intent.putExtra("USERNAME", username);
                saveUsername(username);
                startActivity(intent);
            }
        });
    }

    // Save the username to SharedPreferences
    private void saveUsername(String username) {
        SharedPreferences preferences = getSharedPreferences("GameRecords", MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString("current_username", username); // Save the current username
        editor.apply();
    }

    // Call this method after the username is set
    private void onUsernameEntered(String username) {
        saveUsername(username);
        // Proceed to the next activity or game logic
    }

}