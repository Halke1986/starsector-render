package com.genir.renderer.bridge.context.array;

import com.genir.renderer.bridge.interfaces.Releasable;
import com.genir.renderer.bridge.pool.BufferSnapshot;
import org.lwjgl.opengl.GL11;

public record ArraySnapshot(int size, int type, int stride, BufferSnapshot pointer) implements Releasable {
    @Override
    public void release() {
        if (pointer != null) {
            pointer.release();
        }
    }

    /**
     * The maximum amount of elements the array can store.
     */
    public int getCapacity() {
        // Data stored in OpenGL buffer.
        if (pointer == null) {
            return -1;
        }

        if (size <= 0 || stride < 0) {
            throw new IllegalArgumentException("Invalid array layout: size=" + size + " stride=" + stride);
        }

        int elementBytes = size * getGlTypeBytes(type);
        int strideBytes = stride == 0 ? elementBytes : stride;
        int bytesRemaining = pointer.buffer().remaining();

        if (bytesRemaining < elementBytes) {
            return 0;
        }

        return 1 + (bytesRemaining - elementBytes) / strideBytes;
    }

    private int getGlTypeBytes(int type) {
        return switch (type) {
            case GL11.GL_BYTE, GL11.GL_UNSIGNED_BYTE -> Byte.BYTES;
            case GL11.GL_SHORT, GL11.GL_UNSIGNED_SHORT -> Short.BYTES;
            case GL11.GL_INT, GL11.GL_UNSIGNED_INT -> Integer.BYTES;
            case GL11.GL_FLOAT -> Float.BYTES;
            case GL11.GL_DOUBLE -> Double.BYTES;

            default -> throw new UnsupportedOperationException("unknown type :" + type);
        };
    }
}
