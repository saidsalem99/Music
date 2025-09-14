package com.example.music;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

public class MainActivity extends AppCompatActivity {

    private Button btnPlay, btnStop;
    private TextView txtStatus, txtTime;
    private ProgressBar progressBar;

    private Handler handler = new Handler();
    private boolean isPlaying = false;
    private int duration = 0;
    private int currentTime = 0;

    private MediaPlayer mediaPlayer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnPlay = findViewById(R.id.btnPlay);
        btnStop = findViewById(R.id.btnStop);
        txtStatus = findViewById(R.id.txtStatus);
        txtTime = findViewById(R.id.txtTime);
        progressBar = findViewById(R.id.progressBar);


        mediaPlayer = MediaPlayer.create(this, R.raw.song);
        duration = mediaPlayer.getDuration() / 1000;
        progressBar.setMax(duration);

        btnPlay.setOnClickListener(v -> {
            startService(new Intent(this, MusicService.class));
            txtStatus.setText("قيد التشغيل");
            isPlaying = true;
            startProgressUpdater();
        });

        btnStop.setOnClickListener(v -> {
            stopService(new Intent(this, MusicService.class));
            txtStatus.setText("متوقف");
            isPlaying = false;
            handler.removeCallbacksAndMessages(null);
        });
    }

    private void startProgressUpdater() {
        new Thread(() -> {
            currentTime = 0;
            while (isPlaying && currentTime < duration) {
                runOnUiThread(() -> {
                    txtTime.setText(formatTime(currentTime) + " / " + formatTime(duration));
                    progressBar.setProgress(currentTime);
                });
                try {
                    Thread.sleep(1000);
                    currentTime++;
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }

    private String formatTime(int seconds) {
        int min = seconds / 60;
        int sec = seconds % 60;
        return String.format("%02d:%02d", min, sec);
    }
}