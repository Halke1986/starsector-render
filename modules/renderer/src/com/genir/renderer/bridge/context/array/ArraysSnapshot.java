package com.genir.renderer.bridge.context.array;

import com.genir.renderer.bridge.interfaces.Releasable;
import org.lwjgl.opengl.GL11;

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

    public void restore() {
        boolean restoreVertex = vertex != null && vertex.pointer() != null;
        boolean restoreTexCoord = texCoord != null && texCoord.pointer() != null;
        boolean restoreColor = color != null && color.pointer() != null;
        boolean restoreSnapshot = restoreVertex || restoreTexCoord || restoreColor;

        // Restore existing pointers, unless they are stored in GL buffer.
        if (restoreSnapshot) {
            org.lwjgl.opengl.GL11.glPushClientAttrib(GL11.GL_CLIENT_VERTEX_ARRAY_BIT);

            if (restoreVertex) {
                org.lwjgl.opengl.GL11.glVertexPointer(vertex.size(), vertex.type(), vertex.stride(), vertex.pointer().buffer());
            }

            if (restoreTexCoord) {
                org.lwjgl.opengl.GL11.glTexCoordPointer(texCoord.size(), texCoord.type(), texCoord.stride(), texCoord.pointer().buffer());
            }

            if (restoreColor) {
                org.lwjgl.opengl.GL11.glColorPointer(color.size(), color.type(), color.stride(), color.pointer().buffer());
            }
        }
    }

    public void cleanup() {
        boolean restoreSnapshot = (vertex != null && vertex.pointer() != null)
                || (texCoord != null && texCoord.pointer() != null)
                || (color != null && color.pointer() != null);

        if (restoreSnapshot) {
            org.lwjgl.opengl.GL11.glPopClientAttrib();
        }
    }
}
