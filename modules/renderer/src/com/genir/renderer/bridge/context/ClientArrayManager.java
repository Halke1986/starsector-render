package com.genir.renderer.bridge.context;

import com.genir.renderer.bridge.context.array.ArrayPointer;
import com.genir.renderer.bridge.context.array.ArraySnapshot;
import com.genir.renderer.bridge.context.array.ArraysSnapshot;
import com.genir.renderer.debug.Assert;
import org.lwjgl.opengl.GL11;

import java.nio.Buffer;
import java.util.Stack;

public class ClientArrayManager {
    // GL State.
    private final MatrixManager matrixManager;
    private final AttribManager attribManager;
    private final VertexInterceptor vertexInterceptor;

    private final ClientArrayAttribState state = new ClientArrayAttribState();
    private final Stack<AttribSnapshot> stateStack = new Stack<>();

    // Color.
    private float red;
    private float green;
    private float blue;
    private float alpha;

    public ClientArrayManager(
            MatrixManager matrixManager,
            AttribManager attribManager,
            VertexInterceptor vertexInterceptor
    ) {
        this.matrixManager = matrixManager;
        this.attribManager = attribManager;
        this.vertexInterceptor = vertexInterceptor;
    }

    //
    // Getters.
    //

    public ArraysSnapshot makeArrayPointersSnapshot() {
        return new ArraysSnapshot(
                state.enableVertexArray ? state.vertexPointer.makeSnapshot() : null,
                state.enableTexCoordArray ? state.texCoordPointer.makeSnapshot() : null,
                state.enableColorArray ? state.colorPointer.makeSnapshot() : null);
    }

    //
    // GL calls.
    //

    public void glColor4f(float red, float green, float blue, float alpha) {
        this.red = red;
        this.green = green;
        this.blue = blue;
        this.alpha = alpha;
    }

    public void glPushClientAttrib(int mask) {
        // Save expected state.
        ClientArrayAttribState stateSnapshot = new ClientArrayAttribState();
        stateSnapshot.overwriteWith(state, mask);
        stateStack.push(new AttribSnapshot(stateSnapshot, mask));
    }

    public void glPopClientAttrib() {
        // GL_STACK_UNDERFLOW
        if (stateStack.isEmpty()) {
            return;
        }

        AttribSnapshot snapshot = stateStack.pop();
        state.overwriteWith(snapshot.state(), snapshot.attribMask());
    }

    public void glEnableClientState(int cap) {
        Assert.supported(cap, cap == GL11.GL_VERTEX_ARRAY ||
                cap == GL11.GL_TEXTURE_COORD_ARRAY ||
                cap == GL11.GL_COLOR_ARRAY, "glEnableClientState$cap");

        setState(cap, true);
    }

    public void glDisableClientState(int cap) {
        Assert.supported(cap, cap == GL11.GL_VERTEX_ARRAY ||
                cap == GL11.GL_TEXTURE_COORD_ARRAY ||
                cap == GL11.GL_COLOR_ARRAY, "glDisableClientState$cap");

        setState(cap, false);
    }

    public void glColorPointer(int size, int type, int stride, Buffer pointer) {
        Assert.supported(stride, 0, "glColorPointer$stride");
        Assert.supported(pointer.position(), 0, "glColorPointer$position");

        state.colorPointer = new ArrayPointer(size, type, stride, pointer);
    }

    public void glTexCoordPointer(int size, int type, int stride, Buffer pointer) {
        Assert.supported(stride, 0, "glTexCoordPointer$stride");
        Assert.supported(pointer.position(), 0, "glTexCoordPointer$position");

        state.texCoordPointer = new ArrayPointer(size, type, stride, pointer);
    }

    public void glVertexPointer(int size, int type, int stride, Buffer pointer) {
        Assert.supported(stride, 0, "glVertexPointer$stride");
        Assert.supported(pointer.position(), 0, "glVertexPointer$position");

        state.vertexPointer = new ArrayPointer(size, type, stride, pointer);
    }

    public void glColorPointer(int size, int type, int stride, Long pointer) {
        state.colorPointer = new ArrayPointer(size, type, stride, null);
    }

    public void glTexCoordPointer(int size, int type, int stride, Long pointer) {
        state.texCoordPointer = new ArrayPointer(size, type, stride, null);
    }

    public void glVertexPointer(int size, int type, int stride, Long pointer) {
        state.vertexPointer = new ArrayPointer(size, type, stride, null);
    }

    private void setState(int cap, boolean value) {
        switch (cap) {
            case GL11.GL_VERTEX_ARRAY:
                state.enableVertexArray = value;
                break;

            case GL11.GL_TEXTURE_COORD_ARRAY:
                state.enableTexCoordArray = value;
                break;

            case GL11.GL_COLOR_ARRAY:
                state.enableColorArray = value;
                break;
        }
    }

    //
    // Draw.
    //

    public void drawRecordedArrays(Runnable drawArraysCommand, ArraysSnapshot snapshot) {
        vertexInterceptor.yieldClientState();

        // Define color if case GL_COLOR_ARRAY is disabled.
        org.lwjgl.opengl.GL11.glColor4f(red, green, blue, alpha);

        ArraySnapshot vertex = snapshot.vertex();
        ArraySnapshot texCoord = snapshot.texCoord();
        ArraySnapshot color = snapshot.color();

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

        // Move model transformation from CPU to GPU.
        // The vertex array is stored in object/local space rather than pre-transformed
        // into model space, since the model matrix can change every time the array is drawn.
        // Applying the transformation on the GPU avoids repeatedly un-packing the array,
        // transforming vertices on the CPU, and re-packing the data for each draw call.
        boolean prevMatrixCPUMode = matrixManager.setCPUMode(false);

        // Draw.
        attribManager.applyDrawAttribs();
        drawArraysCommand.run();

        // Move model transformation back to CPU.
        matrixManager.setCPUMode(prevMatrixCPUMode);

        if (restoreSnapshot) {
            org.lwjgl.opengl.GL11.glPopClientAttrib();
        }
    }

    private record AttribSnapshot(ClientArrayAttribState state, int attribMask) {
    }

    private static class ClientArrayAttribState {
        // GL11.GL_CLIENT_VERTEX_ARRAY_BIT
        public boolean enableVertexArray = false;
        public boolean enableTexCoordArray = false;
        public boolean enableColorArray = false;

        public ArrayPointer vertexPointer = null;
        public ArrayPointer texCoordPointer = null;
        public ArrayPointer colorPointer = null;

        public void overwriteWith(ClientArrayAttribState source, int attribMask) {
            if ((attribMask & GL11.GL_CLIENT_VERTEX_ARRAY_BIT) != 0) {
                enableVertexArray = source.enableVertexArray;
                enableTexCoordArray = source.enableTexCoordArray;
                enableColorArray = source.enableColorArray;

                vertexPointer = source.vertexPointer;
                texCoordPointer = source.texCoordPointer;
                colorPointer = source.colorPointer;
            }
        }
    }
}

