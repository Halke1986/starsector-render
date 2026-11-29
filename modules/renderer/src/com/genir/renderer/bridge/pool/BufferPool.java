package com.genir.renderer.bridge.pool;

import com.genir.renderer.bridge.interfaces.Releasable;
import org.lwjgl.BufferUtils;

import java.nio.*;

public class BufferPool extends IndexedPool {
    public static BufferPool bufferPool = new BufferPool();

    private BufferPool() {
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
            ByteBuffer view = snapshot.byteView.limit(bytes.remaining());
            view.put(0, bytes, bytes.position(), bytes.remaining());

        } else if (pointer instanceof ShortBuffer shorts) {
            size = shorts.remaining() * Short.BYTES;
            snapshot = get(size);
            ShortBuffer view = snapshot.shortView.limit(shorts.remaining());
            view.put(0, shorts, shorts.position(), shorts.remaining());

        } else if (pointer instanceof IntBuffer ints) {
            size = ints.remaining() * Integer.BYTES;
            snapshot = get(size);
            IntBuffer view = snapshot.intView.limit(ints.remaining());
            view.put(0, ints, ints.position(), ints.remaining());

        } else if (pointer instanceof LongBuffer longs) {
            size = longs.remaining() * Long.BYTES;
            snapshot = get(size);
            LongBuffer view = snapshot.longView.limit(longs.remaining());
            view.put(0, longs, longs.position(), longs.remaining());

        } else if (pointer instanceof FloatBuffer floats) {
            size = floats.remaining() * Float.BYTES;
            snapshot = get(size);
            FloatBuffer view = snapshot.floatView.limit(floats.remaining());
            view.put(0, floats, floats.position(), floats.remaining());

        } else if (pointer instanceof DoubleBuffer doubles) {
            size = doubles.remaining() * Double.BYTES;
            snapshot = get(size);
            DoubleBuffer view = snapshot.doubleView.limit(doubles.remaining());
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

    public class BufferSnapshot implements Releasable {
        private final ByteBuffer buffer;

        private final ByteBuffer byteView;
        private final ShortBuffer shortView;
        private final IntBuffer intView;
        private final LongBuffer longView;
        private final FloatBuffer floatView;
        private final DoubleBuffer doubleView;

        BufferSnapshot(ByteBuffer buffer) {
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

        public IntBuffer asIntBuffer() {
            return intView;
        }

        public FloatBuffer asFloatBuffer() {
            return floatView;
        }

        @Override
        public void release() {
            if (buffer != null) {
                put(buffer.capacity(), this);
            }
        }
    }
}
