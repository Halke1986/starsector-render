package com.genir.renderer.bridge.pool;

import com.genir.renderer.bridge.interfaces.Releasable;
import org.lwjgl.BufferUtils;

import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.nio.ShortBuffer;
import java.util.concurrent.atomic.AtomicBoolean;

public class BufferPool {
    public static final BufferPool bufferPool = new BufferPool();

    private final BufferPoolBase shortPool = new BufferPoolBase(ShortBufferSnapshot.class);
    private final BufferPoolBase intPool = new BufferPoolBase(IntBufferSnapshot.class);
    private final BufferPoolBase bytePool = new BufferPoolBase(ByteBufferSnapshot.class);
    private final BufferPoolBase floatPool = new BufferPoolBase(FloatBufferSnapshot.class);

    public FloatBufferSnapshot snapshot(FloatBuffer params) {
        if (params == null) {
            return new FloatBufferSnapshot(0);
        }

        FloatBufferSnapshot snapshot = (FloatBufferSnapshot) floatPool.get(params.remaining());

        snapshot.buffer.clear();
        snapshot.buffer.put(0, params, params.position(), params.remaining());
        snapshot.buffer.limit(params.remaining());

        snapshot.alreadyCleaned.set(false);

        return snapshot;
    }

    public ByteBufferSnapshot snapshot(ByteBuffer params) {
        if (params == null) {
            return new ByteBufferSnapshot(0);
        }

        ByteBufferSnapshot snapshot = (ByteBufferSnapshot) bytePool.get(params.remaining());

        snapshot.buffer.clear();
        snapshot.buffer.put(0, params, params.position(), params.remaining());
        snapshot.buffer.limit(params.remaining());

        snapshot.alreadyCleaned.set(false);

        return snapshot;
    }

    public IntBufferSnapshot snapshot(IntBuffer params) {
        if (params == null) {
            return new IntBufferSnapshot(0);
        }

        IntBufferSnapshot snapshot = (IntBufferSnapshot) intPool.get(params.remaining());

        snapshot.buffer.clear();
        snapshot.buffer.put(0, params, params.position(), params.remaining());
        snapshot.buffer.limit(params.remaining());

        snapshot.alreadyCleaned.set(false);

        return snapshot;
    }

    public ShortBufferSnapshot snapshot(ShortBuffer params) {
        if (params == null) {
            return new ShortBufferSnapshot(0);
        }

        ShortBufferSnapshot snapshot = (ShortBufferSnapshot) shortPool.get(params.remaining());

        snapshot.buffer.clear();
        snapshot.buffer.put(0, params, params.position(), params.remaining());
        snapshot.buffer.limit(params.remaining());

        snapshot.alreadyCleaned.set(false);

        return snapshot;
    }

    public static class FloatBufferSnapshot implements Releasable {
        public final FloatBuffer buffer;
        final AtomicBoolean alreadyCleaned = new AtomicBoolean(false);

        FloatBufferSnapshot(int n2size) {
            buffer = n2size != 0 ? BufferUtils.createFloatBuffer(n2size) : null;
        }

        @Override
        public void release() {
            if (buffer != null && alreadyCleaned.compareAndSet(false, true)) {
                BufferPool.bufferPool.floatPool.put(buffer.capacity(), this);
            }
        }
    }

    public static class ByteBufferSnapshot implements Releasable {
        public final ByteBuffer buffer;
        final AtomicBoolean alreadyCleaned = new AtomicBoolean(false);

        ByteBufferSnapshot(int n2size) {
            buffer = n2size != 0 ? BufferUtils.createByteBuffer(n2size) : null;
        }

        @Override
        public void release() {
            if (buffer != null && alreadyCleaned.compareAndSet(false, true)) {
                BufferPool.bufferPool.bytePool.put(buffer.capacity(), this);
            }
        }
    }

    public static class IntBufferSnapshot implements Releasable {
        public final IntBuffer buffer;
        final AtomicBoolean alreadyCleaned = new AtomicBoolean(false);

        IntBufferSnapshot(int n2size) {
            buffer = n2size != 0 ? BufferUtils.createIntBuffer(n2size) : null;
        }

        @Override
        public void release() {
            if (buffer != null && alreadyCleaned.compareAndSet(false, true)) {
                BufferPool.bufferPool.intPool.put(buffer.capacity(), this);
            }
        }
    }

    public static class ShortBufferSnapshot implements Releasable {
        public final ShortBuffer buffer;
        final AtomicBoolean alreadyCleaned = new AtomicBoolean(false);

        ShortBufferSnapshot(int n2size) {
            buffer = n2size != 0 ? BufferUtils.createShortBuffer(n2size) : null;
        }

        @Override
        public void release() {
            if (buffer != null && alreadyCleaned.compareAndSet(false, true)) {
                BufferPool.bufferPool.shortPool.put(buffer.capacity(), this);
            }
        }
    }
}
