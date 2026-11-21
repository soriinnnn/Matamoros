package com.moros.foundation.util;

public final class Timer {
    private final int target;
    private int timer;
    
    public Timer(int target) {
        this.target = Math.abs(target);
        this.timer = 0;
    }
    
    public int getTarget() {
        return this.target;
    }
    
    public int getTimer() {
        return this.timer;
    }
    
    public void setTimer(int timer) {
        this.timer = Math.max(0, timer);
    }
    
    public boolean updateTimer() {
        this.timer += 1;
        if (!checkTimer()) {
            return false;
        }
        resetTimer();
        return true;
    }

    public void resetTimer() {
        this.timer = 0;
    }

    private boolean checkTimer() {
        return this.timer >= this.target;
    }
}
