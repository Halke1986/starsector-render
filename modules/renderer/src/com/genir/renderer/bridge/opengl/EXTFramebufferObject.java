package com.genir.renderer.bridge.opengl;

import com.genir.renderer.bridge.version.GLVersion;

import java.nio.IntBuffer;

public final class EXTFramebufferObject {
    public static boolean glIsRenderbufferEXT(int renderbuffer) {
        return com.genir.renderer.bridge.commands.GL30.glIsRenderbuffer(renderbuffer, GLVersion.EXTFramebufferObject);
    }

    public static void glBindRenderbufferEXT(int target, int renderbuffer) {
        com.genir.renderer.bridge.commands.GL30.glBindRenderbuffer(target, renderbuffer, GLVersion.EXTFramebufferObject);
    }

    public static void glDeleteRenderbuffersEXT(IntBuffer renderbuffers) {
        throw new UnsupportedOperationException("UnsupportedOperationException: EXTFramebufferObject.glDeleteRenderbuffersEXT(IntBuffer)");
    }

    public static void glDeleteRenderbuffersEXT(int renderbuffer) {
        com.genir.renderer.bridge.commands.GL30.glDeleteRenderbuffers(renderbuffer, GLVersion.EXTFramebufferObject);
    }

    public static void glGenRenderbuffersEXT(IntBuffer renderbuffers) {
        com.genir.renderer.bridge.commands.GL30.glGenRenderbuffers(renderbuffers, GLVersion.EXTFramebufferObject);
    }

    public static int glGenRenderbuffersEXT() {
        return com.genir.renderer.bridge.commands.GL30.glGenRenderbuffers(GLVersion.EXTFramebufferObject);
    }

    public static void glRenderbufferStorageEXT(int target, int internalformat, int width, int height) {
        com.genir.renderer.bridge.commands.GL30.glRenderbufferStorage(target, internalformat, width, height, GLVersion.EXTFramebufferObject);
    }

    public static void glGetRenderbufferParameterEXT(int target, int pname, IntBuffer params) {
        throw new UnsupportedOperationException("UnsupportedOperationException: EXTFramebufferObject.glGetRenderbufferParameterEXT(int, int, IntBuffer)");
    }

    @Deprecated
    public static int glGetRenderbufferParameterEXT(int target, int pname) {
        throw new UnsupportedOperationException("UnsupportedOperationException: EXTFramebufferObject.glGetRenderbufferParameterEXT(int, int)");
    }

    public static int glGetRenderbufferParameteriEXT(int target, int pname) {
        throw new UnsupportedOperationException("UnsupportedOperationException: EXTFramebufferObject.glGetRenderbufferParameteriEXT(int, int)");
    }

    public static boolean glIsFramebufferEXT(int framebuffer) {
        return com.genir.renderer.bridge.commands.GL30.glIsFramebuffer(framebuffer, GLVersion.EXTFramebufferObject);
    }

    public static void glBindFramebufferEXT(int target, int framebuffer) {
        com.genir.renderer.bridge.commands.GL30.glBindFramebuffer(target, framebuffer, GLVersion.EXTFramebufferObject);
    }

    public static void glDeleteFramebuffersEXT(IntBuffer framebuffers) {
        throw new UnsupportedOperationException("UnsupportedOperationException: EXTFramebufferObject.glDeleteFramebuffersEXT(IntBuffer)");
    }

    public static void glDeleteFramebuffersEXT(int framebuffer) {
        com.genir.renderer.bridge.commands.GL30.glDeleteFramebuffers(framebuffer, GLVersion.EXTFramebufferObject);
    }

    public static void glGenFramebuffersEXT(IntBuffer framebuffers) {
        throw new UnsupportedOperationException("UnsupportedOperationException: EXTFramebufferObject.glGenFramebuffersEXT(IntBuffer)");
    }

    public static int glGenFramebuffersEXT() {
        return com.genir.renderer.bridge.commands.GL30.glGenFramebuffers(GLVersion.EXTFramebufferObject);
    }

    public static int glCheckFramebufferStatusEXT(int target) {
        return com.genir.renderer.bridge.commands.GL30.glCheckFramebufferStatus(target, GLVersion.EXTFramebufferObject);
    }

    public static void glFramebufferTexture1DEXT(int target, int attachment, int textarget, int texture, int level) {
        throw new UnsupportedOperationException("UnsupportedOperationException: EXTFramebufferObject.glFramebufferTexture1DEXT(int, int, int, int, int)");
    }

    public static void glFramebufferTexture2DEXT(int target, int attachment, int textarget, int texture, int level) {
        com.genir.renderer.bridge.commands.GL30.glFramebufferTexture2D(target, attachment, textarget, texture, level, GLVersion.EXTFramebufferObject);
    }

    public static void glFramebufferTexture3DEXT(int target, int attachment, int textarget, int texture, int level, int zoffset) {
        throw new UnsupportedOperationException("UnsupportedOperationException: EXTFramebufferObject.glFramebufferTexture3DEXT(int, int, int, int, int, int)");
    }

    public static void glFramebufferRenderbufferEXT(int target, int attachment, int renderbuffertarget, int renderbuffer) {
        com.genir.renderer.bridge.commands.GL30.glFramebufferRenderbuffer(target, attachment, renderbuffertarget, renderbuffer, GLVersion.EXTFramebufferObject);
    }

    public static void glGetFramebufferAttachmentParameterEXT(int target, int attachment, int pname, IntBuffer params) {
        throw new UnsupportedOperationException("UnsupportedOperationException: EXTFramebufferObject.glGetFramebufferAttachmentParameterEXT(int, int, int, IntBuffer)");
    }

    @Deprecated
    public static int glGetFramebufferAttachmentParameterEXT(int target, int attachment, int pname) {
        throw new UnsupportedOperationException("UnsupportedOperationException: EXTFramebufferObject.glGetFramebufferAttachmentParameterEXT(int, int, int)");
    }

    public static int glGetFramebufferAttachmentParameteriEXT(int target, int attachment, int pname) {
        throw new UnsupportedOperationException("UnsupportedOperationException: EXTFramebufferObject.glGetFramebufferAttachmentParameteriEXT(int, int, int)");
    }

    public static void glGenerateMipmapEXT(int target) {
        com.genir.renderer.bridge.commands.GL30.glGenerateMipmap(target, GLVersion.EXTFramebufferObject);
    }
}
