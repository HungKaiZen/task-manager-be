package com.hungjava.common.util;

public record LockStatus(
   boolean isLocked,
   long remainingSeconds
) {}
