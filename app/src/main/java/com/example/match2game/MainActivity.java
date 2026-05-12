package com.example.match2game;

import android.graphics.Color;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Chronometer;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;


public class MainActivity extends AppCompatActivity {
    private static final String TAG = "MainActivity";
    Chronometer chronometer;

    int buttonCount = 12;

    final int[] pairCount = {buttonCount / 2};

    ArrayList<Integer> buttonIDs = new ArrayList<>(List.of(R.id.button, R.id.button2, R.id.button3, R.id.button5, R.id.button6,
            R.id.button7, R.id.button8, R.id.button9, R.id.button11, R.id.button12,
            R.id.button13, R.id.button14));

    boolean gameOver = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // ArrayList<Button> buttonRefs = new ArrayList<>();

        for (Integer buttonID : buttonIDs) {
            Button button = findViewById(buttonID);
            button.setEnabled(false);
            // buttonRefs.add(button);
        }

        Collections.shuffle(buttonIDs);

        Random random = new Random();

        HashSet<Integer> randomNumberSet = new HashSet<>();

        while(randomNumberSet.size() != pairCount[0]){
            randomNumberSet.add(random.nextInt(100));
        }

        ArrayList<Integer> randomNumberArray = new ArrayList<>(randomNumberSet);

        for(int i = 0, j = 0; i < buttonCount; i+=2, j++){
            int randomNumber = randomNumberArray.get(j);
            String randomNumberString = String.valueOf(randomNumber);
            Button firstButton = findViewById(buttonIDs.get(i));  // 0 2 4 6 8 10 12
            Button secondButton = findViewById(buttonIDs.get(i+1)); // 1 3 5 7 9 11
            firstButton.setText(randomNumberString);
            secondButton.setText(randomNumberString);
        }

        Button startButton = findViewById(R.id.START);
        chronometer = findViewById(R.id.chronometer);
        chronometer.setTextColor(Color.TRANSPARENT);

        View.OnClickListener startListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!chronometer.getText().toString().equals("00:00") && !gameOver) {
                    chronometer.stop();
                    chronometer.setBase(SystemClock.elapsedRealtime());
                    startButton.setTextColor(Color.WHITE);
                    chronometer.setTextColor(Color.TRANSPARENT);
                    for (Integer buttonID : buttonIDs) {
                        Button button = findViewById(buttonID);
                        button.setEnabled(false);
                    }
                    pairCount[0] = buttonCount / 2;
                }else{
                    chronometer.setBase(SystemClock.elapsedRealtime());
                    chronometer.start();
                    startButton.setTextColor(Color.TRANSPARENT);
                    chronometer.setTextColor(Color.BLACK);
                    for (Integer buttonID : buttonIDs) {
                        Button button = findViewById(buttonID);
                        button.setEnabled(true);
                    }
                }
                for (Integer buttonID : buttonIDs) {
                    Button button = findViewById(buttonID);
                    button.setTextColor(Color.TRANSPARENT);
                    button.setBackgroundColor(Color.rgb(103, 80, 164));
                }
            }
        };

        startButton.setOnClickListener(startListener);

        View.OnClickListener match2Listener = new View.OnClickListener() {
            private boolean firstClickIsDone = false;

            private String firstVal;

            private Button firstButton;

            private int unmatchedPairCount = pairCount[0];

            @Override
            public void onClick(View v) {
                Button Clicked = (Button) v;
                if(!firstClickIsDone) {
                    Clicked.setTextColor(Color.WHITE);
                    firstVal = Clicked.getText().toString();
                    firstButton = Clicked;
                    firstClickIsDone = true;
                }else if(firstClickIsDone && Clicked != firstButton){
                    if(Clicked.getText().toString().equals(firstVal)){
                        firstButton.setBackgroundColor(Color.CYAN);
                        Clicked.setBackgroundColor(Color.CYAN);
                        Clicked.setTextColor(Color.WHITE);
                        firstButton.setEnabled(false);
                        Clicked.setEnabled(false);
                        unmatchedPairCount--;
                        Log.d(TAG, "unmatchedPairCount:" + unmatchedPairCount);
                        if(unmatchedPairCount == 0){
                            chronometer.stop();
                            gameOver = true;
                        }
                    }else{
                        ShowFailedMatch showFailedMatch = new ShowFailedMatch(firstButton,Clicked);
                        showFailedMatch.start();
                    }
                    firstClickIsDone = false;
                }
            }
        };

        for(Integer buttonID: buttonIDs){
            Button button = findViewById(buttonID);
            button.setOnClickListener(match2Listener);
        }

    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        outState.putLong("time", chronometer.getBase());
        for(Integer buttonID: buttonIDs){
            Button button = findViewById(buttonID);
            outState.putInt(buttonID + "TextColor", button.getCurrentTextColor());
            outState.putString(buttonID + "Text", button.getText().toString());
            outState.putBoolean("gameOver", gameOver);
            outState.putString("chronoText", chronometer.getText().toString());
        }
        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onRestoreInstanceState(@NonNull Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        Button startButton = findViewById(R.id.START);
        startButton.performClick();
        boolean gameIsOver = savedInstanceState.getBoolean("gameOver");
        chronometer.setBase(savedInstanceState.getLong("time"));
        if(gameIsOver) {
            chronometer.setText(savedInstanceState.getString("chronoText"));
            chronometer.stop();
        }
        for(Integer buttonID: buttonIDs){
            Button button = findViewById(buttonID);
            int savedTextColor = savedInstanceState.getInt(buttonID + "TextColor");
            button.setTextColor(savedTextColor);
            String savedText = savedInstanceState.getString(buttonID + "Text");
            button.setText(savedText);
            if(savedTextColor == Color.WHITE)
                button.setBackgroundColor(Color.CYAN);
        }
    }
}