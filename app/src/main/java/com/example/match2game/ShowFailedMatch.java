package com.example.match2game;

import android.graphics.Color;
import android.widget.Button;

public class ShowFailedMatch extends Thread {
    private final Button firstButton;
    private final Button failedMatchButton;
    ShowFailedMatch(Button firstButton, Button failedMatchButton){
        this.firstButton = firstButton;
        this.failedMatchButton = failedMatchButton;
    }
    public void run(){
        failedMatchButton.setTextColor(Color.WHITE);
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        failedMatchButton.setTextColor(Color.TRANSPARENT);
        firstButton.setTextColor(Color.TRANSPARENT);
    }
}
