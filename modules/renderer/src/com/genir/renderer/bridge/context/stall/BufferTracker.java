package com.genir.renderer.bridge.context.stall;

import com.genir.renderer.bridge.context.Context;
import com.genir.renderer.bridge.context.ContextManager;
import com.genir.renderer.bridge.context.Executor;
import com.genir.renderer.bridge.interfaces.GLCommand;
import com.genir.renderer.bridge.version.GLVersion;
import com.genir.renderer.bridge.version.UnsupportedGLVersionException;
import com.genir.renderer.debug.Assert;
import org.lwjgl.opengl.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class BufferTracker {
    private final Executor exec;

    private final Set<Integer> buffers = ConcurrentHashMap.newKeySet();
    private final Set<Integer> framebuffers = ConcurrentHashMap.newKeySet();
    private final Set<Integer> renderbuffers = ConcurrentHashMap.newKeySet();

    private int boundDrawFramebuffer = 0;
    private int boundReadFramebuffer = 0;
    private int boundVertexArray = 0;
    private int boundUniformBuffer = 0;
    private int boundShaderStorageBuffer = 0;
    private final Map<Integer, Integer> boundUniformBufferIndexed = new HashMap<>();
    private final Map<Integer, Integer> boundShaderStorageBufferIndexed = new HashMap<>();

    public BufferTracker(Executor exec) {
        this.exec = exec;
    }

    //
    // GL CALLS
    //

    public void glBindBuffer(int target, int buffer) {
        if (!glBindBufferCheck(target, buffer)) {
            return;
        }

        switch (target) {
            case GL31.GL_UNIFORM_BUFFER:
                boundUniformBuffer = buffer;
                break;

            case GL43.GL_SHADER_STORAGE_BUFFER:
                boundShaderStorageBuffer = buffer;
                break;
        }

        if (buffer != 0) {
            buffers.add(buffer);
        }
    }

    public void glBindBufferBase(int target, int index, int buffer) {
        if (!glBindBufferCheck(target, buffer)) {
            return;
        }

        switch (target) {
            case GL31.GL_UNIFORM_BUFFER:
                boundUniformBuffer = buffer;
                boundUniformBufferIndexed.put(index, buffer);
                break;

            case GL43.GL_SHADER_STORAGE_BUFFER:
                boundShaderStorageBuffer = buffer;
                boundShaderStorageBufferIndexed.put(index, buffer);
                break;
        }

        if (buffer != 0) {
            buffers.add(buffer);
        }
    }

    private boolean glBindBufferCheck(int target, int buffer) {
        // Out of bounds.
        if (buffer < 0) {
            return false;
        }

        switch (target) {
            case GL15.GL_ARRAY_BUFFER:
            case GL15.GL_ELEMENT_ARRAY_BUFFER:
            case GL21.GL_PIXEL_PACK_BUFFER:
            case GL21.GL_PIXEL_UNPACK_BUFFER:
            case GL30.GL_TRANSFORM_FEEDBACK_BUFFER:
            case GL31.GL_COPY_READ_BUFFER:
            case GL31.GL_COPY_WRITE_BUFFER:
            case GL31.GL_TEXTURE_BUFFER:
            case GL31.GL_UNIFORM_BUFFER:
            case GL40.GL_DRAW_INDIRECT_BUFFER:
            case GL42.GL_ATOMIC_COUNTER_BUFFER:
            case GL43.GL_DISPATCH_INDIRECT_BUFFER:
            case GL43.GL_SHADER_STORAGE_BUFFER:
            case GL44.GL_QUERY_BUFFER:
                break;

            // Unknown buffer type.
            default:
                return false;
        }

        return true;
    }

    public void glBindVertexArray(int array) {
        boundVertexArray = array;
    }

    public void glBindFramebuffer(int target, int framebuffer) {
        // NOTE: negative (unsigned) framebuffer ids are allowed.

        // TODO
        // A rejected ARB bind can corrupt the tracker. glBindFramebuffer and
        // glBindRenderbuffer record any nonzero name for a recognized target.
        // ARB rejects a name that was never generated or has since been deleted.
        // For example, generate F, delete it, then bind F again. The driver raises
        // GL_INVALID_OPERATION, but the tracker records F as bound and glIsFramebuffer(F)
        // returns true. If the tracker must remain accurate after invalid calls,
        // track generated names separately from objects created on first bind,
        // and apply that validation according to the API.
        // EXT permits first binding an unused name.

        switch (target) {
            case GL30.GL_DRAW_FRAMEBUFFER:
                boundDrawFramebuffer = framebuffer;
                break;

            case GL30.GL_READ_FRAMEBUFFER:
                boundReadFramebuffer = framebuffer;
                break;

            case GL30.GL_FRAMEBUFFER:
                boundDrawFramebuffer = framebuffer;
                boundReadFramebuffer = framebuffer;
                break;

            // Unknown framebuffer type.
            default:
                return;
        }

        // Unbinding a buffer.
        if (framebuffer == 0) {
            return;
        }

        framebuffers.add(framebuffer);
    }

    public void glBindRenderbuffer(int target, int renderbuffer) {
        // NOTE: negative (unsigned) renderbuffer ids are allowed.

        // Unknown framebuffer type.
        if (target != GL30.GL_RENDERBUFFER) {
            return;
        }

        // Unbinding a buffer.
        if (renderbuffer == 0) {
            return;
        }

        renderbuffers.add(renderbuffer);
    }

    public void glDeleteBuffers(int buffer) {
        buffers.remove(buffer);
    }

    public void glDeleteFramebuffers(int framebuffer) {
        framebuffers.remove(framebuffer);

        if (framebuffer == boundDrawFramebuffer) {
            boundDrawFramebuffer = 0;
        }

        if (framebuffer == boundReadFramebuffer) {
            boundReadFramebuffer = 0;
        }
    }

    public void glDeleteRenderbuffers(int renderbuffer) {
        renderbuffers.remove(renderbuffer);
    }

    public boolean glIsBuffer(int buffer) {
        record BufferTracker$assertIsBuffer(int buffer, boolean expected) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                // Assert the simulated value reflects the OpenGL state.
                boolean actual = org.lwjgl.opengl.GL15.glIsBuffer(buffer);
                Assert.glValue(expected, actual, this);
            }
        }

        boolean result = buffers.contains(buffer);
        final Context context = ContextManager.getThreadContext();
        context.exec.execute(new BufferTracker$assertIsBuffer(buffer, result));
        return result;
    }

    public boolean glIsFramebuffer(int framebuffer, GLVersion version) {
        record BufferTracker$assertIsFramebuffer(int framebuffer, boolean expected, GLVersion version) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                boolean actual = switch (version) {
                    case GL30 -> org.lwjgl.opengl.GL30.glIsFramebuffer(framebuffer);
                    case ARBFramebufferObject -> org.lwjgl.opengl.ARBFramebufferObject.glIsFramebuffer(framebuffer);
                    case EXTFramebufferObject -> org.lwjgl.opengl.EXTFramebufferObject.glIsFramebufferEXT(framebuffer);
                    default -> throw new UnsupportedGLVersionException(version);
                };

                // Assert the simulated value reflects the OpenGL state.
                Assert.glValue(expected, actual, this);
            }
        }

        boolean result = framebuffers.contains(framebuffer);
        final Context context = ContextManager.getThreadContext();
        context.exec.execute(new BufferTracker$assertIsFramebuffer(framebuffer, result, version));
        return result;
    }

    public boolean glIsRenderbuffer(int renderbuffer, GLVersion version) {
        record BufferTracker$assertIsRenderbuffer(int renderbuffer, boolean expected, GLVersion version) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                boolean actual = switch (version) {
                    case GL30 -> org.lwjgl.opengl.GL30.glIsRenderbuffer(renderbuffer);
                    case ARBFramebufferObject -> org.lwjgl.opengl.ARBFramebufferObject.glIsRenderbuffer(renderbuffer);
                    case EXTFramebufferObject -> org.lwjgl.opengl.EXTFramebufferObject.glIsRenderbufferEXT(renderbuffer);
                    default -> throw new UnsupportedGLVersionException(version);
                };

                // Assert the simulated value reflects the OpenGL state.
                Assert.glValue(expected, actual, this);
            }
        }

        boolean result = renderbuffers.contains(renderbuffer);
        final Context context = ContextManager.getThreadContext();
        context.exec.execute(new BufferTracker$assertIsRenderbuffer(renderbuffer, result, version));
        return result;
    }

    //
    // Getters.
    //

    public int glGetInteger(int pname) {
        record BufferTracker$assertGetInteger(int pname, int expected) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                int actual = org.lwjgl.opengl.GL11.glGetInteger(pname);
                Assert.glValue(expected, actual, this);
            }
        }

        int result = switch (pname) {
            case org.lwjgl.opengl.GL30.GL_DRAW_FRAMEBUFFER_BINDING -> boundDrawFramebuffer;
            case org.lwjgl.opengl.GL30.GL_READ_FRAMEBUFFER_BINDING -> boundReadFramebuffer;
            case org.lwjgl.opengl.GL30.GL_VERTEX_ARRAY_BINDING -> boundVertexArray;
            case org.lwjgl.opengl.GL31.GL_UNIFORM_BUFFER_BINDING -> boundUniformBuffer;
            case org.lwjgl.opengl.GL43.GL_SHADER_STORAGE_BUFFER_BINDING -> boundShaderStorageBuffer;

            default -> throw new UnsupportedOperationException("unsupported pname: " + pname);
        };

        exec.execute(new BufferTracker$assertGetInteger(pname, result));
        return result;
    }

    public int getBoundUniformBuffer(int index) {
        int result = boundUniformBufferIndexed.getOrDefault(index, 0);
        assertBoundBuffer(result, GL31.GL_UNIFORM_BUFFER_BINDING, index);
        return result;
    }

    public int getBoundShaderStorageBuffer(int index) {
        int result = boundShaderStorageBufferIndexed.getOrDefault(index, 0);
        assertBoundBuffer(result, GL43.GL_SHADER_STORAGE_BUFFER_BINDING, index);
        return result;
    }

    private void assertBoundBuffer(int expected, int index, int pname) {
        record BufferTracker$assertBoundBuffer(int expected, int index, int pname) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                int actual = org.lwjgl.opengl.GL30.glGetInteger(pname, index);
                Assert.glValue(expected, actual, this);
            }
        }

        exec.execute(new BufferTracker$assertBoundBuffer(expected, index, pname));
    }
}
