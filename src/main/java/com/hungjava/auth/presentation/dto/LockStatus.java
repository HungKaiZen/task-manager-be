package com.hungjava.auth.presentation.dto;

public record LockStatus(
   boolean isLocked,
   long remainingMinutes
) {

    public static LockStatus  locked(long minutes) {
        return new LockStatus(true, minutes);
    }

    public static LockStatus notLocked() {
        return new LockStatus(false, 0);
    }

    public boolean isLocked() {
        return isLocked;
    }


}
