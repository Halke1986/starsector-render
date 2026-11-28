package com.genir.renderer.bridge.pool;

public class BufferPoolBase extends IndexedPool {
    private final Class<?> bufferClass;

    public BufferPoolBase(Class<?> bufferClass) {
        super(bufferClass);
        this.bufferClass = bufferClass;
    }

    @Override
    protected Object newElem(int n2size) {
        if (bufferClass == BufferPool.ByteBufferSnapshot.class) {
            return new BufferPool.ByteBufferSnapshot(n2size);
        } else if (bufferClass == BufferPool.ShortBufferSnapshot.class) {
            return new BufferPool.ShortBufferSnapshot(n2size);
        } else if (bufferClass == BufferPool.IntBufferSnapshot.class) {
            return new BufferPool.IntBufferSnapshot(n2size);
        } else if (bufferClass == BufferPool.FloatBufferSnapshot.class) {
            return new BufferPool.FloatBufferSnapshot(n2size);
        }

        return null;
    }
}
