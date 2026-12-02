package com.genir.renderer.bridge.opengl;

import com.genir.renderer.bridge.version.GLVersion;

import java.nio.IntBuffer;

public final class ARBFramebufferObject {
    private ARBFramebufferObject() {
    }

    public static boolean glIsRenderbuffer(int renderbuffer) {
        return com.genir.renderer.bridge.commands.GL30.glIsRenderbuffer(renderbuffer, GLVersion.ARBFramebufferObject);
    }

    public static void glBindRenderbuffer(int target, int renderbuffer) {
        com.genir.renderer.bridge.commands.GL30.glBindRenderbuffer(target, renderbuffer, GLVersion.ARBFramebufferObject);
    }

    public static void glDeleteRenderbuffers(IntBuffer renderbuffers) {
        throw new UnsupportedOperationException("UnsupportedOperationException: ARBFramebufferObject.glDeleteRenderbuffers(IntBuffer)");
    }

    public static void glDeleteRenderbuffers(int renderbuffer) {
        com.genir.renderer.bridge.commands.GL30.glDeleteRenderbuffers(renderbuffer, GLVersion.ARBFramebufferObject);
    }

    public static void glGenRenderbuffers(IntBuffer renderbuffers) {
        com.genir.renderer.bridge.commands.GL30.glGenRenderbuffers(renderbuffers, GLVersion.ARBFramebufferObject);
    }

    public static int glGenRenderbuffers() {
        return com.genir.renderer.bridge.commands.GL30.glGenRenderbuffers(GLVersion.ARBFramebufferObject);
    }

    public static void glRenderbufferStorage(int target, int internalformat, int width, int height) {
        com.genir.renderer.bridge.commands.GL30.glRenderbufferStorage(target, internalformat, width, height, GLVersion.ARBFramebufferObject);
    }

    public static void glRenderbufferStorageMultisample(int target, int samples, int internalformat, int width, int height) {
        throw new UnsupportedOperationException("UnsupportedOperationException: ARBFramebufferObject.glRenderbufferStorageMultisample(int, int, int, int, int)");
    }

    public static void glGetRenderbufferParameter(int target, int pname, IntBuffer params) {
        throw new UnsupportedOperationException("UnsupportedOperationException: ARBFramebufferObject.glGetRenderbufferParameter(int, int, IntBuffer)");
    }

    /**
     * @deprecated
     */
    @Deprecated
    public static int glGetRenderbufferParameter(int target, int pname) {
        throw new UnsupportedOperationException("UnsupportedOperationException: ARBFramebufferObject.glGetRenderbufferParameter(int, int)");
    }

    public static int glGetRenderbufferParameteri(int target, int pname) {
        throw new UnsupportedOperationException("UnsupportedOperationException: ARBFramebufferObject.glGetRenderbufferParameteri(int, int)");
    }

    public static boolean glIsFramebuffer(int framebuffer) {
        return com.genir.renderer.bridge.commands.GL30.glIsFramebuffer(framebuffer, GLVersion.ARBFramebufferObject);
    }

    public static void glBindFramebuffer(int target, int framebuffer) {
        com.genir.renderer.bridge.commands.GL30.glBindFramebuffer(target, framebuffer, GLVersion.ARBFramebufferObject);
    }

    public static void glDeleteFramebuffers(IntBuffer framebuffers) {
        throw new UnsupportedOperationException("UnsupportedOperationException: ARBFramebufferObject.glDeleteFramebuffers(IntBuffer)");
    }

    public static void glDeleteFramebuffers(int framebuffer) {
        com.genir.renderer.bridge.commands.GL30.glDeleteFramebuffers(framebuffer, GLVersion.ARBFramebufferObject);
    }

    public static void glGenFramebuffers(IntBuffer framebuffers) {
        throw new UnsupportedOperationException("UnsupportedOperationException: ARBFramebufferObject.glGenFramebuffers(IntBuffer)");
    }

    public static int glGenFramebuffers() {
        return com.genir.renderer.bridge.commands.GL30.glGenFramebuffers(GLVersion.ARBFramebufferObject);
    }

    public static int glCheckFramebufferStatus(int target) {
        return com.genir.renderer.bridge.commands.GL30.glCheckFramebufferStatus(target, GLVersion.ARBFramebufferObject);
    }

    public static void glFramebufferTexture1D(int target, int attachment, int textarget, int texture, int level) {
        throw new UnsupportedOperationException("UnsupportedOperationException: ARBFramebufferObject.glFramebufferTexture1D(int, int, int, int, int) ");
    }

    public static void glFramebufferTexture2D(int target, int attachment, int textarget, int texture, int level) {
        com.genir.renderer.bridge.commands.GL30.glFramebufferTexture2D(target, attachment, textarget, texture, level, GLVersion.ARBFramebufferObject);
    }

    public static void glFramebufferTexture3D(int target, int attachment, int textarget, int texture, int level, int layer) {
        throw new UnsupportedOperationException("UnsupportedOperationException: ARBFramebufferObject.glFramebufferTexture3D(int, int, int, int, int, int)");
    }

    public static void glFramebufferTextureLayer(int target, int attachment, int texture, int level, int layer) {
        throw new UnsupportedOperationException("UnsupportedOperationException: ARBFramebufferObject.glFramebufferTextureLayer(int, int, int, int, int)");
    }

    public static void glFramebufferRenderbuffer(int target, int attachment, int renderbuffertarget, int renderbuffer) {
        com.genir.renderer.bridge.commands.GL30.glFramebufferRenderbuffer(target, attachment, renderbuffertarget, renderbuffer, GLVersion.ARBFramebufferObject);
    }

    public static void glGetFramebufferAttachmentParameter(int target, int attachment, int pname, IntBuffer params) {
        throw new UnsupportedOperationException("UnsupportedOperationException: ARBFramebufferObject.glGetFramebufferAttachmentParameter(int, int, int, IntBuffer)");
    }

    /**
     * @deprecated
     */
    @Deprecated
    public static int glGetFramebufferAttachmentParameter(int target, int attachment, int pname) {
        throw new UnsupportedOperationException("UnsupportedOperationException: ARBFramebufferObject.glGetFramebufferAttachmentParameter(int, int, int)");
    }

    public static int glGetFramebufferAttachmentParameteri(int target, int attachment, int pname) {
        throw new UnsupportedOperationException("UnsupportedOperationException: ARBFramebufferObject.glGetFramebufferAttachmentParameteri(int, int, int)");
    }

    public static void glBlitFramebuffer(int srcX0, int srcY0, int srcX1, int srcY1, int dstX0, int dstY0, int dstX1, int dstY1, int mask, int filter) {
        com.genir.renderer.bridge.commands.GL30.glBlitFramebuffer(srcX0, srcY0, srcX1, srcY1, dstX0, dstY0, dstX1, dstY1, mask, filter, GLVersion.ARBFramebufferObject);
    }

    public static void glGenerateMipmap(int target) {
        com.genir.renderer.bridge.commands.GL30.glGenerateMipmap(target, GLVersion.ARBFramebufferObject);
    }
}
