package com.genir.renderer.bridge.context.array;

import com.genir.renderer.bridge.interfaces.Releasable;
import com.genir.renderer.bridge.pool.BufferPool;
import com.genir.renderer.bridge.pool.BufferSnapshot;

import java.nio.Buffer;

public class ArraySnapshot implements Releasable {
    public final int size;
    public final int type;
    public final int stride;
    public final BufferSnapshot snapshot;

    public ArraySnapshot(ArrayPointer array, Buffer pointer) {
        this.size = array.size;
        this.type = array.type;
        this.stride = array.stride;
        this.snapshot = BufferPool.bufferPool.snapshot(pointer);
    }

    @Override
    public void release() {
        snapshot.release();
    }
}
