package com.genir.renderer;

import org.lwjgl.BufferUtils;

import java.nio.*;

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

    //
    // Wrappers around LWJGL buffer allocation for easier debugging.
    //

    public static ByteBuffer createByteBuffer(int size) {
        return BufferUtils.createByteBuffer(size);
    }

    public static IntBuffer createIntBuffer(int size) {
        return BufferUtils.createIntBuffer(size);
    }

    public static FloatBuffer createFloatBuffer(int size) {
        return BufferUtils.createFloatBuffer(size);
    }

    public static ShortBuffer createShortBuffer(int size) {
        return BufferUtils.createShortBuffer(size);
    }

    public static LongBuffer createLongBuffer(int size) {
        return BufferUtils.createLongBuffer(size);
    }

    public static DoubleBuffer createDoubleBuffer(int size) {
        return BufferUtils.createDoubleBuffer(size);
    }
}
