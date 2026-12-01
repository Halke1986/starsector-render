package com.genir.renderer.bridge.context.array;

import com.genir.renderer.bridge.interfaces.Releasable;

public record ArraysSnapshot(ArraySnapshot vertex, ArraySnapshot texCoord, ArraySnapshot color) implements Releasable {
    @Override
    public void release() {
        if (vertex != null) vertex.release();
        if (texCoord != null) texCoord.release();
        if (color != null) color.release();
    }

    public void assertPointersCapacity(int first, int count) {
        int required = first + count;

        if (first < 0) {
            throw new AssertionError("Invalid draw range: first=" + first);
        }

        if (vertex != null && vertex.pointer() != null) {
            int capacity = vertex.getCapacity();
            if (capacity < required) {
                throw new AssertionError("Insufficient vertex array size: " + capacity + "<" + required);
            }
        }

        if (texCoord != null && texCoord.pointer() != null) {
            int capacity = texCoord.getCapacity();
            if (capacity < required) {
                throw new AssertionError("Insufficient texture array size: " + capacity + "<" + required);
            }
        }

        if (color != null && color.pointer() != null) {
            int capacity = color.getCapacity();
            if (capacity < required) {
                throw new AssertionError("Insufficient color array size: " + capacity + "<" + required);
            }
        }
    }
}
