package com.genir.renderer.bridge.context.array;

import com.genir.renderer.bridge.pool.BufferPool;

import java.nio.Buffer;

public record ArrayPointer(int size, int type, int stride, Buffer pointer) {
    public ArraySnapshot makeSnapshot() {
        return new ArraySnapshot(size, type, stride, pointer == null ? null : BufferPool.bufferPool.snapshot(pointer));
    }
}
