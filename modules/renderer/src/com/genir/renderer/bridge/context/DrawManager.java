package com.genir.renderer.bridge.context;

import com.genir.renderer.bridge.interfaces.Draw;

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
