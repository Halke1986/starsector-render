package com.genir.renderer.bridge.context.stall;

import com.genir.renderer.bridge.context.array.ArrayPointer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

public class ClientAttribState {
    // GL11.GL_CLIENT_VERTEX_ARRAY_BIT
    public int activeTexture = GL13.GL_TEXTURE0;

    public boolean enableVertexArray = false;
    public boolean enableTexCoordArray = false;
    public boolean enableColorArray = false;

    public ArrayPointer vertexPointer = null;
    public ArrayPointer texCoordPointer = null;
    public ArrayPointer colorPointer = null;

    public int arrayBuffer = 0;
    public int elementArrayBuffer = 0;

    // GL11.GL_CLIENT_PIXEL_STORE_BIT
    public int pixelUnpackAlignment = 4;

    public void overwriteWith(ClientAttribState source, int attribMask) {
        if ((attribMask & GL11.GL_CLIENT_VERTEX_ARRAY_BIT) != 0) {
            activeTexture = source.activeTexture;

            enableVertexArray = source.enableVertexArray;
            enableTexCoordArray = source.enableTexCoordArray;
            enableColorArray = source.enableColorArray;

            vertexPointer = source.vertexPointer;
            texCoordPointer = source.texCoordPointer;
            colorPointer = source.colorPointer;

            arrayBuffer = source.arrayBuffer;
            elementArrayBuffer = source.elementArrayBuffer;
        }

        if ((attribMask & GL11.GL_CLIENT_PIXEL_STORE_BIT) != 0) {
            pixelUnpackAlignment = source.pixelUnpackAlignment;
        }
    }
}