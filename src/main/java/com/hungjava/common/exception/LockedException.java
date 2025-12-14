package com.hungjava.common.exception;

import lombok.Getter;

@Getter
public class LockedException extends RuntimeException {
  private final long remainingSeconds;

  public LockedException(String message, long remainingSeconds) {
    super(message);
    this.remainingSeconds = remainingSeconds;
  }


}