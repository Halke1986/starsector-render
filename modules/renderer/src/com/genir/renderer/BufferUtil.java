package com.genir.renderer;

import java.nio.IntBuffer;

public class BufferUtil {
    public static void putIfPossible(IntBuffer buffer, int... elements) {
        if (buffer == null) {
            return;
        }

        IntBuffer writer = buffer.duplicate();
        for (int element : elements) {
            if (!writer.hasRemaining()) {
                return;
            }

            writer.put(element);
        }
    }
}
