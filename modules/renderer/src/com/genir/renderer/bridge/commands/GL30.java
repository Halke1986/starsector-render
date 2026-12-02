package com.genir.renderer.bridge.commands;

import com.genir.renderer.bridge.context.Context;
import com.genir.renderer.bridge.context.ContextManager;
import com.genir.renderer.bridge.interfaces.GLCommand;
import com.genir.renderer.bridge.interfaces.GLGetter;
import com.genir.renderer.bridge.version.GLVersion;
import com.genir.renderer.bridge.version.UnsupportedGLVersionException;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;

public class GL30 {
    public static void glGenerateMipmap(int target, GLVersion version) {
        record glGenerateMipmap(int target, GLVersion version) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                switch (version) {
                    case GL30 -> org.lwjgl.opengl.GL30.glGenerateMipmap(target);
                    case ARBFramebufferObject -> org.lwjgl.opengl.ARBFramebufferObject.glGenerateMipmap(target);
                    case EXTFramebufferObject -> org.lwjgl.opengl.EXTFramebufferObject.glGenerateMipmapEXT(target);
                    default -> throw new UnsupportedGLVersionException(version);
                }
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.exec.execute(new glGenerateMipmap(target, version));
    }

    public static void glGenRenderbuffers(IntBuffer renderbuffers, GLVersion version) {
        record glGenRenderbuffers(IntBuffer renderbuffers, GLVersion version) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                switch (version) {
                    case GL30 -> org.lwjgl.opengl.GL30.glGenRenderbuffers(renderbuffers);
                    case ARBFramebufferObject -> org.lwjgl.opengl.ARBFramebufferObject.glGenRenderbuffers(renderbuffers);
                    case EXTFramebufferObject -> org.lwjgl.opengl.EXTFramebufferObject.glGenRenderbuffersEXT(renderbuffers);
                    default -> throw new UnsupportedGLVersionException(version);
                }
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.exec.wait(new glGenRenderbuffers(renderbuffers, version));
    }

    public static int glGenRenderbuffers(GLVersion version) {
        record glGenRenderbuffers(GLVersion version) implements GLGetter<Integer> {
            @Override
            public Integer call(Context context) {
                return switch (version) {
                    case GL30 -> org.lwjgl.opengl.GL30.glGenRenderbuffers();
                    case ARBFramebufferObject -> org.lwjgl.opengl.ARBFramebufferObject.glGenRenderbuffers();
                    case EXTFramebufferObject -> org.lwjgl.opengl.EXTFramebufferObject.glGenRenderbuffersEXT();
                    default -> throw new UnsupportedGLVersionException(version);
                };
            }
        }

        final Context context = ContextManager.getThreadContext();
        return context.exec.get(new glGenRenderbuffers(version));
    }

    public static void glBindRenderbuffer(int target, int renderbuffer, GLVersion version) {
        record glBindRenderbuffer(int target, int renderbuffer, GLVersion version) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                switch (version) {
                    case GL30 -> org.lwjgl.opengl.GL30.glBindRenderbuffer(target, renderbuffer);
                    case ARBFramebufferObject -> org.lwjgl.opengl.ARBFramebufferObject.glBindRenderbuffer(target, renderbuffer);
                    case EXTFramebufferObject -> org.lwjgl.opengl.EXTFramebufferObject.glBindRenderbufferEXT(target, renderbuffer);
                    default -> throw new UnsupportedGLVersionException(version);
                }
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.bufferTracker.glBindRenderbuffer(target, renderbuffer);
        context.exec.execute(new glBindRenderbuffer(target, renderbuffer, version));
    }

    public static void glRenderbufferStorage(int target, int internalformat, int width, int height, GLVersion version) {
        record glRenderbufferStorage(int target, int internalformat, int width, int height, GLVersion version) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                switch (version) {
                    case GL30 -> org.lwjgl.opengl.GL30.glRenderbufferStorage(target, internalformat, width, height);
                    case ARBFramebufferObject -> org.lwjgl.opengl.ARBFramebufferObject.glRenderbufferStorage(target, internalformat, width, height);
                    case EXTFramebufferObject -> org.lwjgl.opengl.EXTFramebufferObject.glRenderbufferStorageEXT(target, internalformat, width, height);
                    default -> throw new UnsupportedGLVersionException(version);
                }
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.exec.execute(new glRenderbufferStorage(target, internalformat, width, height, version));
    }

    public static int glGenFramebuffers(GLVersion version) {
        record glGenFramebuffers(GLVersion version) implements GLGetter<Integer> {
            @Override
            public Integer call(Context context) {
                return switch (version) {
                    case GL30 -> org.lwjgl.opengl.GL30.glGenFramebuffers();
                    case ARBFramebufferObject -> org.lwjgl.opengl.ARBFramebufferObject.glGenFramebuffers();
                    case EXTFramebufferObject -> org.lwjgl.opengl.EXTFramebufferObject.glGenFramebuffersEXT();
                    default -> throw new UnsupportedGLVersionException(version);
                };
            }
        }

        final Context context = ContextManager.getThreadContext();
        return context.exec.get(new glGenFramebuffers(version));
    }

    public static void glBindFramebuffer(int target, int framebuffer, GLVersion version) {
        record glBindFramebuffer(int target, int framebuffer, GLVersion version) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                switch (version) {
                    case GL30 -> org.lwjgl.opengl.GL30.glBindFramebuffer(target, framebuffer);
                    case ARBFramebufferObject -> org.lwjgl.opengl.ARBFramebufferObject.glBindFramebuffer(target, framebuffer);
                    case EXTFramebufferObject -> org.lwjgl.opengl.EXTFramebufferObject.glBindFramebufferEXT(target, framebuffer);
                    default -> throw new UnsupportedGLVersionException(version);
                }
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.bufferTracker.glBindFramebuffer(target, framebuffer);
        context.exec.execute(new glBindFramebuffer(target, framebuffer, version));
    }

    public static void glDeleteFramebuffers(int framebuffer, GLVersion version) {
        record glDeleteFramebuffers(int framebuffer, GLVersion version) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                switch (version) {
                    case GL30 -> org.lwjgl.opengl.GL30.glDeleteFramebuffers(framebuffer);
                    case ARBFramebufferObject -> org.lwjgl.opengl.ARBFramebufferObject.glDeleteFramebuffers(framebuffer);
                    case EXTFramebufferObject -> org.lwjgl.opengl.EXTFramebufferObject.glDeleteFramebuffersEXT(framebuffer);
                    default -> throw new UnsupportedGLVersionException(version);
                }
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.bufferTracker.glDeleteFramebuffers(framebuffer);
        context.exec.execute(new glDeleteFramebuffers(framebuffer, version));
    }

    public static void glFramebufferTexture2D(int target, int attachment, int textarget, int texture, int level, GLVersion version) {
        record glFramebufferTexture2D(int target, int attachment, int textarget, int texture, int level, GLVersion version) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                switch (version) {
                    case GL30 -> org.lwjgl.opengl.GL30.glFramebufferTexture2D(target, attachment, textarget, texture, level);
                    case ARBFramebufferObject -> org.lwjgl.opengl.ARBFramebufferObject.glFramebufferTexture2D(target, attachment, textarget, texture, level);
                    case EXTFramebufferObject -> org.lwjgl.opengl.EXTFramebufferObject.glFramebufferTexture2DEXT(target, attachment, textarget, texture, level);
                    default -> throw new UnsupportedGLVersionException(version);
                }
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.exec.execute(new glFramebufferTexture2D(target, attachment, textarget, texture, level, version));
    }

    public static void glFramebufferRenderbuffer(int target, int attachment, int renderbuffertarget, int renderbuffer, GLVersion version) {
        record glFramebufferRenderbuffer(int target, int attachment, int renderbuffertarget, int renderbuffer, GLVersion version) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                switch (version) {
                    case GL30 -> org.lwjgl.opengl.GL30.glFramebufferRenderbuffer(target, attachment, renderbuffertarget, renderbuffer);
                    case ARBFramebufferObject -> org.lwjgl.opengl.ARBFramebufferObject.glFramebufferRenderbuffer(target, attachment, renderbuffertarget, renderbuffer);
                    case EXTFramebufferObject -> org.lwjgl.opengl.EXTFramebufferObject.glFramebufferRenderbufferEXT(target, attachment, renderbuffertarget, renderbuffer);
                    default -> throw new UnsupportedGLVersionException(version);
                }
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.exec.execute(new glFramebufferRenderbuffer(target, attachment, renderbuffertarget, renderbuffer, version));
    }

    public static int glCheckFramebufferStatus(int target, GLVersion version) {
        record glCheckFramebufferStatus(int target, GLVersion version) implements GLGetter<Integer> {
            @Override
            public Integer call(Context context) {
                return switch (version) {
                    case GL30 -> org.lwjgl.opengl.GL30.glCheckFramebufferStatus(target);
                    case ARBFramebufferObject -> org.lwjgl.opengl.ARBFramebufferObject.glCheckFramebufferStatus(target);
                    case EXTFramebufferObject -> org.lwjgl.opengl.EXTFramebufferObject.glCheckFramebufferStatusEXT(target);
                    default -> throw new UnsupportedGLVersionException(version);
                };
            }
        }

        final Context context = ContextManager.getThreadContext();
        return context.exec.get(new glCheckFramebufferStatus(target, version));
    }

    public static void glBindVertexArray(int array) {
        record glBindVertexArray(int array) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                context.vertexInterceptor.yieldClientState();
                org.lwjgl.opengl.GL30.glBindVertexArray(array);
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.bufferTracker.glBindVertexArray(array);
        context.exec.execute(new glBindVertexArray(array));
    }

    public static void glDeleteVertexArrays(int array) {
        record glDeleteVertexArrays(int array) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL30.glDeleteVertexArrays(array);
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.exec.execute(new glDeleteVertexArrays(array));
    }

    public static int glGenVertexArrays() {
        final Context context = ContextManager.getThreadContext();
        return context.arrayGenerator.get();
    }

    public static void glBindBufferBase(int target, int index, int buffer) {
        record glBindBufferBase(int target, int index, int buffer) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL30.glBindBufferBase(target, index, buffer);
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.bufferTracker.glBindBufferBase(target, index, buffer);
        context.exec.execute(new glBindBufferBase(target, index, buffer));
    }

    public static ByteBuffer glMapBufferRange(int target, long offset, long length, int access, ByteBuffer old_buffer) {
        final Context context = ContextManager.getThreadContext();
        ByteBuffer range = context.bufferManager.glMapBufferRange(target, offset, length, access, old_buffer);
        if (range != null) {
            return range;
        }

        // Fall back to OpenGL glMapBufferRange if BufferManager cannot map the buffer.
        // This is required e.g. by Particle Engine, which reads from the mapped range.
        record glMapBufferRange(int target, long offset, long length, int access, ByteBuffer old_buffer) implements GLGetter<ByteBuffer> {
            @Override
            public ByteBuffer call(Context context) {
                return org.lwjgl.opengl.GL30.glMapBufferRange(target, offset, length, access, old_buffer);
            }
        }

        return context.exec.get(new glMapBufferRange(target, offset, length, access, old_buffer));
    }

    public static int glGetInteger(int value, int index) {
        // Values simulated on the client thread.
        final Context context = ContextManager.getThreadContext();
        switch (value) {
            case org.lwjgl.opengl.GL14.GL_BLEND_SRC_RGB:
            case org.lwjgl.opengl.GL14.GL_BLEND_DST_RGB:
            case org.lwjgl.opengl.GL14.GL_BLEND_SRC_ALPHA:
            case org.lwjgl.opengl.GL14.GL_BLEND_DST_ALPHA:
            case org.lwjgl.opengl.GL20.GL_BLEND_EQUATION_RGB:
            case org.lwjgl.opengl.GL20.GL_BLEND_EQUATION_ALPHA:
                return context.attribTracker.glGetInteger(value, index);
            case org.lwjgl.opengl.GL31.GL_UNIFORM_BUFFER_BINDING:
                return context.bufferTracker.getBoundUniformBuffer(index);
            case org.lwjgl.opengl.GL43.GL_SHADER_STORAGE_BUFFER_BINDING:
                return context.bufferTracker.getBoundShaderStorageBuffer(index);
        }

        record glGetInteger(int value, int index) implements GLGetter<Integer> {
            @Override
            public Integer call(Context context) {
                return org.lwjgl.opengl.GL30.glGetInteger(value, index);
            }
        }

        // Fallback to blocking GL call.
        return context.exec.get(new glGetInteger(value, index));
    }

    public static void glBlitFramebuffer(int srcX0, int srcY0, int srcX1, int srcY1, int dstX0, int dstY0, int dstX1, int dstY1, int mask, int filter, GLVersion version) {
        record glBlitFramebuffer(int srcX0, int srcY0, int srcX1, int srcY1, int dstX0, int dstY0, int dstX1, int dstY1, int mask, int filter, GLVersion version) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                // Apply GL_SCISSOR_TEST required by the blit operation.
                context.attribManager.applyDrawAttribs();

                switch (version) {
                    case GL30 -> org.lwjgl.opengl.GL30.glBlitFramebuffer(srcX0, srcY0, srcX1, srcY1, dstX0, dstY0, dstX1, dstY1, mask, filter);
                    case ARBFramebufferObject -> org.lwjgl.opengl.ARBFramebufferObject.glBlitFramebuffer(srcX0, srcY0, srcX1, srcY1, dstX0, dstY0, dstX1, dstY1, mask, filter);
                    default -> throw new UnsupportedGLVersionException(version);
                }
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.exec.execute(new glBlitFramebuffer(srcX0, srcY0, srcX1, srcY1, dstX0, dstY0, dstX1, dstY1, mask, filter, version));
    }

    public static void glDeleteRenderbuffers(int renderbuffer, GLVersion version) {
        record glDeleteRenderbuffers(int renderbuffer, GLVersion version) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                switch (version) {
                    case GL30 -> org.lwjgl.opengl.GL30.glDeleteRenderbuffers(renderbuffer);
                    case ARBFramebufferObject -> org.lwjgl.opengl.ARBFramebufferObject.glDeleteRenderbuffers(renderbuffer);
                    case EXTFramebufferObject -> org.lwjgl.opengl.EXTFramebufferObject.glDeleteRenderbuffersEXT(renderbuffer);
                    default -> throw new UnsupportedGLVersionException(version);
                }
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.bufferTracker.glDeleteRenderbuffers(renderbuffer);
        context.exec.execute(new glDeleteRenderbuffers(renderbuffer, version));
    }

    public static void glVertexAttribIPointer(int index, int size, int type, int stride, long buffer_buffer_offset) {
        record glVertexAttribIPointer(int index, int size, int type, int stride, long buffer_buffer_offset) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL30.glVertexAttribIPointer(index, size, type, stride, buffer_buffer_offset);
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.exec.execute(new glVertexAttribIPointer(index, size, type, stride, buffer_buffer_offset));
    }

    public static void glUniform1ui(int location, int v0) {
        record glUniform1ui(int location, int v0) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL30.glUniform1ui(location, v0);
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.exec.execute(new glUniform1ui(location, v0));
    }

    public static void glUniform2ui(int location, int v0, int v1) {
        record glUniform2ui(int location, int v0, int v1) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL30.glUniform2ui(location, v0, v1);
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.exec.execute(new glUniform2ui(location, v0, v1));
    }

    public static void glUniform3ui(int location, int v0, int v1, int v2) {
        record glUniform3ui(int location, int v0, int v1, int v2) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL30.glUniform3ui(location, v0, v1, v2);
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.exec.execute(new glUniform3ui(location, v0, v1, v2));
    }

    public static boolean glIsFramebuffer(int framebuffer, GLVersion version) {
        final Context context = ContextManager.getThreadContext();
        return context.bufferTracker.glIsFramebuffer(framebuffer, version);
    }

    public static boolean glIsRenderbuffer(int renderbuffer, GLVersion version) {
        final Context context = ContextManager.getThreadContext();
        return context.bufferTracker.glIsRenderbuffer(renderbuffer, version);
    }

    public static void glBindFragDataLocation(int program, int colorNumber, CharSequence name) {
        record glBindFragDataLocation(int program, int colorNumber, CharSequence name) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL30.glBindFragDataLocation(program, colorNumber, name);
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.exec.execute(new glBindFragDataLocation(program, colorNumber, name));
    }
}
