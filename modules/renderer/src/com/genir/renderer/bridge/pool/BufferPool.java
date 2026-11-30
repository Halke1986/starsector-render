package com.genir.renderer.bridge.pool;

import com.genir.renderer.BufferUtil;

import java.nio.*;

public class BufferPool extends IndexedPool {
    public static BufferPool bufferPool = new BufferPool();

    private BufferPool() {
        super(BufferSnapshot.class);
    }

    public BufferSnapshot snapshot(Buffer pointer) {
        if (pointer == null) {
            return new BufferSnapshot(null, this);
        }

        int size;
        BufferSnapshot snapshot;

        if (pointer instanceof ByteBuffer bytes) {
            size = bytes.remaining() * Byte.BYTES;
            snapshot = get(size);
            ByteBuffer view = snapshot.asByteBuffer().limit(bytes.remaining());
            view.put(0, bytes, bytes.position(), bytes.remaining());

        } else if (pointer instanceof ShortBuffer shorts) {
            size = shorts.remaining() * Short.BYTES;
            snapshot = get(size);
            ShortBuffer view = snapshot.asShortBuffer().limit(shorts.remaining());
            view.put(0, shorts, shorts.position(), shorts.remaining());

        } else if (pointer instanceof IntBuffer ints) {
            size = ints.remaining() * Integer.BYTES;
            snapshot = get(size);
            IntBuffer view = snapshot.asIntBuffer().limit(ints.remaining());
            view.put(0, ints, ints.position(), ints.remaining());

        } else if (pointer instanceof LongBuffer longs) {
            size = longs.remaining() * Long.BYTES;
            snapshot = get(size);
            LongBuffer view = snapshot.asLongBuffer().limit(longs.remaining());
            view.put(0, longs, longs.position(), longs.remaining());

        } else if (pointer instanceof FloatBuffer floats) {
            size = floats.remaining() * Float.BYTES;
            snapshot = get(size);
            FloatBuffer view = snapshot.asFloatBuffer().limit(floats.remaining());
            view.put(0, floats, floats.position(), floats.remaining());

        } else if (pointer instanceof DoubleBuffer doubles) {
            size = doubles.remaining() * Double.BYTES;
            snapshot = get(size);
            DoubleBuffer view = snapshot.asDoubleBuffer().limit(doubles.remaining());
            view.put(0, doubles, doubles.position(), doubles.remaining());

        } else {
            throw new UnsupportedOperationException("Unsupported buffer type: " + pointer);
        }

        snapshot.buffer().limit(size);
        return snapshot;
    }

    @Override
    protected BufferSnapshot get(int size) {
        return (BufferSnapshot) super.get(size);
    }

    @Override
    protected Object newElem(int n2size) {
        return new BufferSnapshot(BufferUtil.createByteBuffer(n2size), this);
    }
}
