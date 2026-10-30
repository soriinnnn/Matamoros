package com.moros.feature.milk.milking;

public interface Milkable {
    long matamoros$getMilkTimer();
    
    void matamoros$setMilkTimer(long timer);
    
    default long matamoros$getLastRefusalSoundTime() {
        return 0L;
    }
    
    default void matamoros$setLastRefusalSoundTime(long time) {}
}
