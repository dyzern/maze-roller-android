package com.example.mazeroller;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor accelerometer;
    private MazeView mazeView;
    private TextView timerText;
    private Button startButton, restartButton;

    private long startTime;
    private Handler timerHandler = new Handler();
    private Runnable timerRunnable;
    private boolean gameWon = false;
    private boolean gameLost = false;
    private boolean gameStarted = false;

    private long elapsedMillis = 0; // Time in milliseconds
    private String finalTime;
    private int currentLevel; // Track the current level

    private boolean isSensorRegistered = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize UI Elements
        FrameLayout gameArea = findViewById(R.id.gameArea);
        timerText = findViewById(R.id.timerText);
        startButton = findViewById(R.id.startButton); // Add reference to the start button
        restartButton = findViewById(R.id.restartButton);

        // Initialize Maze View with the selected level
        currentLevel = getIntent().getIntExtra("LEVEL", 1);

        // Set the level in the game title TextView
        TextView gameTitle = findViewById(R.id.gameTitle);
        gameTitle.setText("" + currentLevel);

        mazeView = new MazeView(this, currentLevel);
        gameArea.addView(mazeView);

        // Setup Sensor
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);

        // Initially pause sensor events
        pauseGame();

        // Start Button
        startButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startGame();
            }
        });


        // Restart Button
        restartButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                restartGame();
            }
        });
    }

    private void startGame() {
        if (!gameStarted) {
            gameStarted  = true;
            startButton.setVisibility(View.GONE); // Hide the start button after starting
            resumeGame(); // Resume game sensors
            startTimer(); // Start the timer
        }
    }

    private void pauseGame() {
        if (isSensorRegistered) { // Only unregister if currently active
            sensorManager.unregisterListener(mazeView);
            isSensorRegistered = false;
        }
    }


    private void resumeGame() {
        if (!isSensorRegistered) { // Only register if not already active
            sensorManager.registerListener(mazeView, accelerometer, SensorManager.SENSOR_DELAY_GAME);
            isSensorRegistered = true;
        }
    }

    private void startTimer() {
        startTime = System.currentTimeMillis();
        timerRunnable = new Runnable() {
            @Override
            public void run() {
                if (!gameWon) { // Only update the timer if the game is not won
                    elapsedMillis = System.currentTimeMillis() - startTime;
                    int seconds = (int) (elapsedMillis / 1000);
                    int minutes = seconds / 60;
                    seconds = seconds % 60;
                    finalTime = String.format("Time: %02d:%02d", minutes, seconds);
                    timerText.setText(finalTime);
                    timerHandler.postDelayed(this, 500);
                }
            }
        };
        timerHandler.post(timerRunnable);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_GAME);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
        timerHandler.removeCallbacks(timerRunnable); // Stop the timer when the activity is paused
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        float x = -event.values[0];
        float y = event.values[1];
        mazeView.updateBallPosition(x, y);
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    private void restartGame() {
        mazeView.reset();
        gameStarted  = false;
        elapsedMillis = 0;
        timerHandler.removeCallbacks(timerRunnable);
        timerText.setText("00:00");
        pauseGame(); // Pause the game until start button is pressed again
        startButton.setVisibility(View.VISIBLE); // Show the start button again
    }

    private void loadNextLevel() {
        pauseGame(); // Ensure sensors are paused before anything else
        gameStarted = false; // Stop any game logic from running

        if (currentLevel == 10) {
            // Show a congratulatory dialog for completing all levels
            runOnUiThread(() -> {
                new AlertDialog.Builder(this)
                        .setTitle("Congratulations!")
                        .setMessage("You're a Maze Roller Champion!")
                        .setPositiveButton("OK", (dialog, which) -> {
                            Intent intent = new Intent(this, LevelSelectionActivity.class);
                            startActivity(intent);
                            finish(); // End current activity
                        })
                        .setCancelable(false)
                        .show();
            });
        } else {
            // Increment the level and load the next activity
            currentLevel++;
            Intent intent = new Intent(this, MainActivity.class);
            intent.putExtra("LEVEL", currentLevel);
            finish(); // Stop the current activity fully
            startActivity(intent);
        }
    }



    public class MazeView extends View implements SensorEventListener{

        private Paint paint;
        private int[][] maze;
        private float ballX, ballY;
        private float radius = 30;
        private float cellSize;
        private int level; // Store the current level

        public MazeView(Context context, int level) {
            super(context);
            paint = new Paint();
            this.level = level;

            // Load the maze for the given level
            maze = getMazeForLevel(level);
        }

        @Override
        public void onSensorChanged(SensorEvent event) {
            if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
                float deltaX = -event.values[0]; // Invert axis for correct direction
                float deltaY = event.values[1];

                updateBallPosition(deltaX, deltaY); // Update the ball position
            }
        }

        @Override
        public void onAccuracyChanged(Sensor sensor, int accuracy) {}

        public void setLevel(int level) {
            this.level = level;
            maze = getMazeForLevel(level);
        }

        public void updateBallPosition(float deltaX, float deltaY) {
            if (!gameStarted || gameWon || gameLost) return; // Stop if game is paused, won, or lost

            // Check if sensors are unregistered to avoid movement when game is paused
            if (!isSensorRegistered) return;

            float newX = ballX + deltaX * 5;
            float newY = ballY + deltaY * 5;

            int row = (int) (newY / cellSize);
            int col = (int) (newX / cellSize);


            if (maze[row][col] == 1) { // 1 = Wall
                gameLost = true;
                pauseGame();
                timerHandler.removeCallbacks(timerRunnable);
                MediaPlayer mediaPlayer = MediaPlayer.create(getContext(), R.raw.game_over_sound);
                mediaPlayer.start();
                showGameOverDialog(mediaPlayer);
            } else if (maze[row][col] == 2) { // 2 = Goal
                gameWon = true;
                pauseGame();
                timerHandler.removeCallbacks(timerRunnable);
                saveBestTime(currentLevel, finalTime);
                // Win-screen background music was removed from the public repository for
                // licensing reasons. Add a royalty-free track to res/raw and play it here.
                showWinDialog(null);
            } else { // Move the ball
                ballX = newX;
                ballY = newY;
            }

            invalidate(); // Redraw the game view
        }

        private void showGameOverDialog(MediaPlayer mediaPlayer) {
            AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
            builder.setTitle("Game Over")
                    .setMessage("You hit a wall!")
                    .setPositiveButton("Restart", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            mediaPlayer.release();
                            restartGame();
                        }
                    })
                    .show();
        }

        private void showWinDialog(MediaPlayer mediaPlayer) {
            AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
            builder.setTitle("Congratulations!")
                    .setMessage("You completed the level!")
                    .setPositiveButton("Next Level", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            // Stop and release the media player
                            if (mediaPlayer != null) {
                                if (mediaPlayer.isPlaying()) {
                                    mediaPlayer.stop();
                                }
                                mediaPlayer.release();
                            }

                            loadNextLevel();
                        }
                    })
                    .setNegativeButton("Close", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            // Stop and release the media player
                            if (mediaPlayer != null) {
                                if (mediaPlayer.isPlaying()) {
                                    mediaPlayer.stop();
                                }
                                mediaPlayer.release();
                            }

                            // Reset the game state
                            reset();
                            gameWon = false; // Allow the game to restart
                        }
                    })
                    .show();
        }

        public void reset() {
            ballX = cellSize + cellSize / 2;
            ballY = cellSize + cellSize / 2;
            gameLost = false;
            gameWon = false;
            invalidate();
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            cellSize = w / maze[0].length;
            reset();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);

            paint.setColor(Color.BLACK);
            for (int row = 0; row < maze.length; row++) {
                for (int col = 0; col < maze[row].length; col++) {
                    if (maze[row][col] == 1) {
                        canvas.drawRect(col * cellSize, row * cellSize,
                                (col + 1) * cellSize, (row + 1) * cellSize, paint);
                    } else if (maze[row][col] == 2) {
                        paint.setColor(Color.GREEN);
                        canvas.drawRect(col * cellSize, row * cellSize,
                                (col + 1) * cellSize, (row + 1) * cellSize, paint);
                        paint.setColor(Color.BLACK);
                    }
                }
            }

            paint.setColor(Color.BLUE);
            canvas.drawCircle(ballX, ballY, radius, paint);
        }
    }

    private int[][] getMazeForLevel(int level) {
        switch (level) {
            case 1:
                return new int[][]{
                        {1, 1, 1, 1, 1, 1, 1},
                        {1, 0, 1, 1, 1, 2, 1},
                        {1, 0, 1, 1, 1, 0, 1},
                        {1, 0, 1, 1, 1, 0, 1},
                        {1, 0, 1, 1, 1, 0, 1},
                        {1, 0, 1, 1, 1, 0, 1},
                        {1, 0, 1, 1, 1, 0, 1},
                        {1, 0, 1, 1, 1, 0, 1},
                        {1, 0, 0, 0, 0, 0, 1},
                        {1, 1, 1, 1, 1, 1, 1}
                };
            case 2:
                return new int[][]{
                        {1, 1, 1, 1, 1, 1, 1},
                        {1, 0, 0, 0, 1, 1, 1},
                        {1, 1, 1, 0, 1, 1, 1},
                        {1, 0, 0, 0, 1, 1, 1},
                        {1, 0, 1, 1, 1, 1, 1},
                        {1, 0, 0, 0, 0, 0, 1},
                        {1, 1, 1, 1, 1, 0, 1},
                        {1, 2, 1, 1, 1, 0, 1},
                        {1, 0, 0, 0, 0, 0, 1},
                        {1, 1, 1, 1, 1, 1, 1}
                };
            case 3:
                return new int[][]{
                        {1, 1, 1, 1, 1, 1, 1},
                        {1, 0, 1, 1, 1, 1, 1},
                        {1, 0, 1, 0, 0, 0, 1},
                        {1, 0, 1, 0, 1, 0, 1},
                        {1, 0, 1, 0, 1, 0, 1},
                        {1, 0, 1, 0, 1, 0, 1},
                        {1, 0, 1, 0, 1, 0, 1},
                        {1, 0, 1, 0, 1, 0, 1},
                        {1, 0, 0, 0, 1, 2, 1},
                        {1, 1, 1, 1, 1, 1, 1}
                };
            case 4:
                return new int[][]{
                        {1, 1, 1, 1, 1, 1, 1},
                        {1, 0, 0, 0, 1, 1, 1},
                        {1, 1, 1, 0, 1, 1, 1},
                        {1, 2, 1, 0, 1, 1, 1},
                        {1, 0, 1, 0, 0, 0, 1},
                        {1, 0, 1, 1, 1, 0, 1},
                        {1, 0, 1, 1, 1, 0, 1},
                        {1, 0, 1, 1, 1, 0, 1},
                        {1, 0, 0, 0, 0, 0, 1},
                        {1, 1, 1, 1, 1, 1, 1}
                };
            case 5:
                return new int[][]{
                        {1, 1, 1, 1, 1, 1, 1},
                        {1, 0, 0, 0, 0, 0, 1},
                        {1, 1, 1, 1, 1, 0, 1},
                        {1, 0, 0, 0, 1, 0, 1},
                        {1, 0, 1, 0, 1, 0, 1},
                        {1, 0, 1, 2, 1, 0, 1},
                        {1, 0, 1, 1, 1, 0, 1},
                        {1, 0, 1, 1, 1, 0, 1},
                        {1, 0, 0, 0, 0, 0, 1},
                        {1, 1, 1, 1, 1, 1, 1}

                };
            case 6:
                return new int[][]{
                        {1, 1, 1, 1, 1, 1, 1},
                        {1, 0, 1, 0, 0, 0, 1},
                        {1, 0, 1, 0, 1, 0, 1},
                        {1, 0, 0, 0, 1, 0, 1},
                        {1, 1, 1, 1, 1, 0, 1},
                        {1, 1, 1, 1, 1, 0, 1},
                        {1, 0, 0, 0, 0, 0, 1},
                        {1, 0, 1, 1, 1, 1, 1},
                        {1, 0, 0, 0, 0, 2, 1},
                        {1, 1, 1, 1, 1, 1, 1}
                };
            case 7:
                return new int[][]{
                        {1, 1, 1, 1, 1, 1, 1},
                        {1, 0, 0, 1, 1, 2, 1},
                        {1, 1, 0, 1, 1, 0, 1},
                        {1, 0, 0, 1, 0, 0, 1},
                        {1, 0, 1, 1, 0, 1, 1},
                        {1, 0, 0, 1, 0, 0, 1},
                        {1, 1, 0, 1, 1, 0, 1},
                        {1, 1, 0, 1, 0, 0, 1},
                        {1, 1, 0, 0, 0, 1, 1},
                        {1, 1, 1, 1, 1, 1, 1}

                };
            case 8:
                return new int[][]{
                        {1, 1, 1, 1, 1, 1, 1},
                        {1, 0, 1, 2, 1, 1, 1},
                        {1, 0, 1, 0, 0, 0, 1},
                        {1, 0, 1, 1, 1, 0, 1},
                        {1, 0, 1, 0, 0, 0, 1},
                        {1, 0, 1, 0, 1, 1, 1},
                        {1, 0, 1, 0, 0, 1, 1},
                        {1, 0, 1, 1, 0, 1, 1},
                        {1, 0, 0, 0, 0, 1, 1},
                        {1, 1, 1, 1, 1, 1, 1}
                };
            case 9:
                return new int[][]{
                        {1, 1, 1, 1, 1, 1, 1},
                        {1, 0, 0, 1, 1, 1, 1},
                        {1, 1, 0, 0, 1, 1, 1},
                        {1, 2, 1, 0, 0, 1, 1},
                        {1, 0, 1, 1, 0, 0, 1},
                        {1, 0, 0, 1, 1, 0, 1},
                        {1, 1, 0, 1, 1, 0, 1},
                        {1, 1, 0, 0, 1, 0, 1},
                        {1, 1, 1, 0, 0, 0, 1},
                        {1, 1, 1, 1, 1, 1, 1}
                };
            case 10:
                return new int[][]{
                        {1, 1, 1, 1, 1, 1, 1},
                        {1, 0, 1, 0, 0, 0, 1},
                        {1, 0, 0, 0, 1, 0, 1},
                        {1, 1, 1, 1, 1, 0, 1},
                        {1, 0, 0, 0, 1, 0, 1},
                        {1, 0, 1, 0, 0, 0, 1},
                        {1, 0, 1, 1, 1, 1, 1},
                        {1, 0, 1, 0, 0, 0, 1},
                        {1, 0, 0, 0, 1, 2, 1},
                        {1, 1, 1, 1, 1, 1, 1}
                };
            default:
                throw new IllegalArgumentException("Invalid level: " + level);
        }
    }

    // Save the best time for a level
    // Save the best time and username for a level

    private void saveBestTime(int level, String time) {
        try {
            SharedPreferences preferences = getSharedPreferences("GameRecords", MODE_PRIVATE);
            SharedPreferences.Editor editor = preferences.edit();

            String playerName = preferences.getString("current_username", null);
            if (playerName == null) {
                playerName = "Unknown Player"; // Fallback if username is not set
            }

            String bestTimeKey = "best_time_level_" + level;
            String bestPlayerKey = "best_player_level_" + level;

            // Check if the new time is better than the previous best time
            String currentBestTime = preferences.getString(bestTimeKey, null);
            if (currentBestTime == null || isNewTimeBetter(currentBestTime, time)) {
                editor.putString(bestTimeKey, time);
                editor.putString(bestPlayerKey, playerName);
                editor.apply();
            }
        } catch (Exception e) {
            e.printStackTrace(); // Log the exception to debug
        }
    }


    // Helper method to compare times (in "mm:ss" format)
    private boolean isNewTimeBetter(String currentBestTime, String newTime) {
        String[] currentParts = currentBestTime.split(":");
        String[] newParts = newTime.split(":");

        int currentMinutes = Integer.parseInt(currentParts[0]);
        int currentSeconds = Integer.parseInt(currentParts[1]);

        int newMinutes = Integer.parseInt(newParts[0]);
        int newSeconds = Integer.parseInt(newParts[1]);

        return (newMinutes < currentMinutes) || (newMinutes == currentMinutes && newSeconds < currentSeconds);
    }

}
