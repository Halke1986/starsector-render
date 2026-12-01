package com.genir.renderer.bridge.pool;

import com.genir.renderer.bridge.interfaces.Releasable;

import java.nio.*;

public class BufferSnapshot implements Releasable {
    private final BufferPool parent;
    private final ByteBuffer buffer;

    private final ByteBuffer byteView;
    private final ShortBuffer shortView;
    private final IntBuffer intView;
    private final LongBuffer longView;
    private final FloatBuffer floatView;
    private final DoubleBuffer doubleView;

    BufferSnapshot(ByteBuffer buffer, BufferPool parent) {
        this.parent = parent;

        if (buffer != null) {
            this.buffer = buffer;
            this.byteView = buffer.duplicate();
            this.shortView = buffer.asShortBuffer();
            this.intView = buffer.asIntBuffer();
            this.longView = buffer.asLongBuffer();
            this.floatView = buffer.asFloatBuffer();
            this.doubleView = buffer.asDoubleBuffer();
        } else {
            this.buffer = null;
            this.byteView = null;
            this.shortView = null;
            this.intView = null;
            this.longView = null;
            this.floatView = null;
            this.doubleView = null;
        }
    }

    public ByteBuffer buffer() {
        return buffer;
    }

    public ByteBuffer asByteBuffer() {
        return byteView;
    }

    public ShortBuffer asShortBuffer() {
        return shortView;
    }

    public IntBuffer asIntBuffer() {
        return intView;
    }

    public LongBuffer asLongBuffer() {
        return longView;
    }

    public FloatBuffer asFloatBuffer() {
        return floatView;
    }

    public DoubleBuffer asDoubleBuffer() {
        return doubleView;
    }

    @Override
    public void release() {
        if (buffer != null) {
            parent.put(buffer.capacity(), this);
        }
    }

    @Override
    public String toString() {
        return buffer.toString();
    }
}