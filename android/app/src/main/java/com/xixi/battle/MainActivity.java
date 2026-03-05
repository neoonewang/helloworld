package com.xixi.battle;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    private LooiFaceView looiFace;
    private TextView expressionLabel;
    private TextView expressionCounter;
    private Button btnPrevious;
    private Button btnNext;
    private Button btnRandom;
    private Button btnAutoPlay;

    private Handler autoPlayHandler;
    private boolean isAutoPlaying = false;
    private int autoPlayIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Find views
        looiFace = findViewById(R.id.looiFace);
        expressionLabel = findViewById(R.id.expressionLabel);
        expressionCounter = findViewById(R.id.expressionCounter);
        btnPrevious = findViewById(R.id.btnPrevious);
        btnNext = findViewById(R.id.btnNext);
        btnRandom = findViewById(R.id.btnRandom);
        btnAutoPlay = findViewById(R.id.btnAutoPlay);

        autoPlayHandler = new Handler(Looper.getMainLooper());

        // Set initial expression
        updateExpressionDisplay(0);

        // Button click listeners
        btnPrevious.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stopAutoPlay();
                int current = looiFace.getCurrentExpression();
                int prev = (current - 1 + LooiFaceView.EXPRESSION_NAMES.length) % LooiFaceView.EXPRESSION_NAMES.length;
                looiFace.setExpression(prev);
                updateExpressionDisplay(prev);
            }
        });

        btnNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stopAutoPlay();
                looiFace.nextExpression();
                updateExpressionDisplay(looiFace.getCurrentExpression());
            }
        });

        btnRandom.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stopAutoPlay();
                looiFace.randomExpression();
                updateExpressionDisplay(looiFace.getCurrentExpression());
            }
        });

        btnAutoPlay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isAutoPlaying) {
                    stopAutoPlay();
                } else {
                    startAutoPlay();
                }
            }
        });
    }

    private void updateExpressionDisplay(int index) {
        expressionLabel.setText(LooiFaceView.EXPRESSION_NAMES[index]);
        expressionCounter.setText((index + 1) + " / " + LooiFaceView.EXPRESSION_NAMES.length);
    }

    private void startAutoPlay() {
        isAutoPlaying = true;
        btnAutoPlay.setText("Stop Auto Play");
        autoPlayIndex = looiFace.getCurrentExpression();

        autoPlayRunnable.run();
    }

    private void stopAutoPlay() {
        isAutoPlaying = false;
        btnAutoPlay.setText("Auto Play All Expressions");
        autoPlayHandler.removeCallbacks(autoPlayRunnable);
    }

    private Runnable autoPlayRunnable = new Runnable() {
        @Override
        public void run() {
            if (!isAutoPlaying) return;

            autoPlayIndex = (autoPlayIndex + 1) % LooiFaceView.EXPRESSION_NAMES.length;
            looiFace.setExpression(autoPlayIndex);
            updateExpressionDisplay(autoPlayIndex);

            // Different delay for different expressions to show animation
            long delay = 2000; // 2 seconds per expression

            switch (autoPlayIndex) {
                case LooiFaceView.EXPRESSION_SLEEPY:
                case LooiFaceView.EXPRESSION_BORED:
                    delay = 3500; // Longer for sleepy/bored
                    break;
                case LooiFaceView.EXPRESSION_EXCITED:
                case LooiFaceView.EXPRESSION_PLAYFUL:
                    delay = 1500; // Shorter for excited
                    break;
                case LooiFaceView.EXPRESSION_GLITCH:
                case LooiFaceView.EXPRESSION_DIZZY:
                    delay = 2500;
                    break;
            }

            autoPlayHandler.postDelayed(this, delay);
        }
    };

    @Override
    public void onDestroy() {
        super.onDestroy();
        stopAutoPlay();
    }
}
