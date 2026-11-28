package com.genir.renderer.bridge.pool;

import com.genir.renderer.bridge.interfaces.Releasable;
import org.lwjgl.BufferUtils;

import java.nio.*;

public class BufferPool2 extends IndexedPool {
    public static BufferPool2 bufferPool2 = new BufferPool2();

    private BufferPool2() {
        super(BufferSnapshot.class);
    }

    public BufferSnapshot snapshot(Buffer pointer) {
        if (pointer == null) {
            return new BufferSnapshot(null);
        }

        int size;
        BufferSnapshot snapshot;

        if (pointer instanceof ByteBuffer bytes) {
            size = bytes.remaining() * Byte.BYTES;
            snapshot = get(size);
            ByteBuffer view = snapshot.buffer.clear();
            view.put(0, bytes, bytes.position(), bytes.remaining());

        } else if (pointer instanceof ShortBuffer shorts) {
            size = shorts.remaining() * Short.BYTES;
            snapshot = get(size);
            ShortBuffer view = snapshot.buffer.clear().asShortBuffer();
            view.put(0, shorts, shorts.position(), shorts.remaining());

        } else if (pointer instanceof IntBuffer ints) {
            size = ints.remaining() * Integer.BYTES;
            snapshot = get(size);
            IntBuffer view = snapshot.buffer.clear().asIntBuffer();
            view.put(0, ints, ints.position(), ints.remaining());

        } else if (pointer instanceof FloatBuffer floats) {
            size = floats.remaining() * Float.BYTES;
            snapshot = get(size);
            FloatBuffer view = snapshot.buffer.clear().asFloatBuffer();
            view.put(0, floats, floats.position(), floats.remaining());

        } else if (pointer instanceof DoubleBuffer doubles) {
            size = doubles.remaining() * Double.BYTES;
            snapshot = get(size);
            DoubleBuffer view = snapshot.buffer.clear().asDoubleBuffer();
            view.put(0, doubles, doubles.position(), doubles.remaining());

        } else {
            throw new UnsupportedOperationException("Unsupported buffer type: " + pointer);
        }

        snapshot.buffer.limit(size);
        return snapshot;
    }

    @Override
    protected BufferSnapshot get(int size) {
        return (BufferSnapshot) super.get(size);
    }

    @Override
    protected Object newElem(int n2size) {
        return new BufferSnapshot(BufferUtils.createByteBuffer(n2size));
    }

    public record BufferSnapshot(ByteBuffer buffer) implements Releasable {
        @Override
        public void release() {
            if (buffer != null) {
                bufferPool2.put(buffer.capacity(), this);
            }
        }
    }
}
