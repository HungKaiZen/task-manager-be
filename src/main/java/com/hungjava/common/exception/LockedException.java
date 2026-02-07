package com.hungjava.common.exception;

import lombok.Getter;

@Getter
public class LockedException extends RuntimeException {
  private final long remainingMinutes;

  public LockedException(String message, long remainingMinutes) {
    super(message);
    this.remainingMinutes = remainingMinutes;
  }


}