package com.genir.renderer;

import org.lwjgl.BufferUtils;

import java.nio.*;

public class BufferUtil {
    public static void putElements(IntBuffer buffer, int... elements) {
        if (buffer == null) {
            return;
        }

        for (int element : elements) {
            buffer.put(element);
        }
    }

    public static void putElements(ByteBuffer buffer, byte... elements) {
        if (buffer == null) {
            return;
        }

        for (byte element : elements) {
            buffer.put(element);
        }
    }

    public static void putElements(ByteBuffer buffer, boolean... elements) {
        if (buffer == null) {
            return;
        }

        for (boolean element : elements) {
            buffer.put((byte) (element ? 1 : 0));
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
