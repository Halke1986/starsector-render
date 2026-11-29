package com.genir.renderer.bridge.context.stall;

public class ExcessiveSynchronizationException extends RuntimeException {
    public ExcessiveSynchronizationException(String message) {
        super(message);
    }

    public ExcessiveSynchronizationException() {
        super("Too many blocking OpenGL calls.");
    }
}
