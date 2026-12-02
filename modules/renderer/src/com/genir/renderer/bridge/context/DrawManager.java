package com.genir.renderer.bridge.context;

import com.genir.renderer.bridge.context.array.ArraySnapshot;
import com.genir.renderer.bridge.context.array.ArraysSnapshot;
import com.genir.renderer.bridge.interfaces.Draw;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;

/**
 * DrawManager is used to run draw commands other than the glBegin/glEnd block
 * within OpenGL state configured by the client.
 */
public class DrawManager {
    // GL State.
    private final MatrixManager matrixManager;
    private final AttribManager attribManager;
    private final VertexInterceptor vertexInterceptor;

    // Color.
    private float red;
    private float green;
    private float blue;
    private float alpha;

    public DrawManager(
            MatrixManager matrixManager,
            AttribManager attribManager,
            VertexInterceptor vertexInterceptor
    ) {
        this.matrixManager = matrixManager;
        this.attribManager = attribManager;
        this.vertexInterceptor = vertexInterceptor;
    }

    public void glColor4f(float red, float green, float blue, float alpha) {
        this.red = red;
        this.green = green;
        this.blue = blue;
        this.alpha = alpha;
    }

    public void restoreSnapshot(ArraysSnapshot snapshot) {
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

            // Remove any existing array buffer before binding array pointers.
            org.lwjgl.opengl.GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, 0);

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

    public void cleanupSnapshot(ArraysSnapshot snapshot) {
        ArraySnapshot vertex = snapshot.vertex();
        ArraySnapshot texCoord = snapshot.texCoord();
        ArraySnapshot color = snapshot.color();

        boolean restoreSnapshot = (vertex != null && vertex.pointer() != null)
                || (texCoord != null && texCoord.pointer() != null)
                || (color != null && color.pointer() != null);

        if (restoreSnapshot) {
            org.lwjgl.opengl.GL11.glPopClientAttrib();
        }
    }

    public void drawInExpectedGLState(Draw command) {
        // Define color if case GL_COLOR_ARRAY is disabled.
        org.lwjgl.opengl.GL11.glColor4f(red, green, blue, alpha);

        // Synchronize state.
        vertexInterceptor.yieldClientState();
        attribManager.applyDrawAttribs();

        // Return model transformation to GPU.
        boolean prevMatrixCPUMode = matrixManager.setCPUMode(false);

        command.draw();

        matrixManager.setCPUMode(prevMatrixCPUMode);
    }
}
