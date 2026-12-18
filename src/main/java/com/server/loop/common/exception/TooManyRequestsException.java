package com.server.loop.common.exception;

/** Thrown when a caller exceeds a rate limit (e.g. OTP resend cooldown). Mapped to HTTP 429. */
public class TooManyRequestsException extends RuntimeException {

    private final long retryAfterSeconds;

    public TooManyRequestsException(String message, long retryAfterSeconds) {
        super(message);
        this.retryAfterSeconds = retryAfterSeconds;
    }

    public long getRetryAfterSeconds() {
        return retryAfterSeconds;
    }
}

