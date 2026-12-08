package com.server.loop.common.constant;

public enum DeltaDirection {
    INCREMENT(1),
    DECREMENT(-1);

    private final int value;

    DeltaDirection(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public static DeltaDirection fromValue(int value) {
        return switch (value) {
            case 1 -> INCREMENT;
            case -1 -> DECREMENT;
            default -> throw new IllegalArgumentException("Invalid delta value: " + value);
        };
    }
}
