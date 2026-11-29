package com.genir.renderer.bridge.commands;

import com.genir.renderer.bridge.context.Context;
import com.genir.renderer.bridge.context.ContextManager;
import com.genir.renderer.bridge.interfaces.GLCommand;
import com.genir.renderer.bridge.interfaces.GLGetter;
import com.genir.renderer.bridge.pool.BufferPool;
import com.genir.renderer.bridge.pool.BufferPool.ByteBufferSnapshot;
import com.genir.renderer.bridge.pool.BufferPool.FloatBufferSnapshot;
import com.genir.renderer.bridge.pool.BufferPool.IntBufferSnapshot;
import com.genir.renderer.bridge.pool.BufferPool.ShortBufferSnapshot;

import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.nio.ShortBuffer;

public class GL15 {
    public static int glGenBuffers() {
        final Context context = ContextManager.getThreadContext();
        return context.bufferGenerator.get();
    }

    public static void glGenBuffers(IntBuffer buffers) {
        while (buffers.remaining() > 0) {
            final Context context = ContextManager.getThreadContext();
            buffers.put(context.bufferGenerator.get());
        }
    }

    public static void glDeleteBuffers(int buffer) {
        record glDeleteBuffers(int buffer) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL15.glDeleteBuffers(buffer);
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.bufferTracker.glDeleteBuffers(buffer);
        context.exec.execute(new glDeleteBuffers(buffer));
    }

    public static void glDeleteBuffers(IntBuffer buffers) {
        IntBuffer readBuffer = buffers.duplicate();
        while (readBuffer.hasRemaining()) {
            glDeleteBuffers(readBuffer.get());
        }
    }

    public static void glBindBuffer(int target, int buffer) {
        record glBindBuffer(int target, int buffer) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                context.vertexInterceptor.yieldClientState();
                org.lwjgl.opengl.GL15.glBindBuffer(target, buffer);
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.bufferManager.glBindBuffer(target, buffer);
        context.bufferTracker.glBindBuffer(target, buffer);
        context.clientAttribTracker.glBindBuffer(target, buffer);
        context.exec.execute(new glBindBuffer(target, buffer));
    }

    public static void glBufferData(int target, long data_size, int usage) {
        record glBufferData(int target, long data_size, int usage) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL15.glBufferData(target, data_size, usage);
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.exec.execute(new glBufferData(target, data_size, usage));
    }

    public static void glBufferData(int target, FloatBuffer data, int usage) {
        record glBufferData(int target, FloatBufferSnapshot data, int usage) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL15.glBufferData(target, data.buffer(), usage);
                data.release();
            }
        }

        final Context context = ContextManager.getThreadContext();
        final FloatBufferSnapshot snapshot = BufferPool.bufferPool.snapshot(data);
        context.exec.execute(new glBufferData(target, snapshot, usage));
    }

    public static void glBufferData(int target, ByteBuffer data, int usage) {
        record glBufferData(int target, ByteBufferSnapshot data, int usage) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL15.glBufferData(target, data.buffer(), usage);
                data.release();
            }
        }

        final Context context = ContextManager.getThreadContext();
        final ByteBufferSnapshot snapshot = BufferPool.bufferPool.snapshot(data);
        context.exec.execute(new glBufferData(target, snapshot, usage));
    }

    public static void glBufferData(int target, ShortBuffer data, int usage) {
        record glBufferData(int target, ShortBufferSnapshot data, int usage) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL15.glBufferData(target, data.buffer(), usage);
                data.release();
            }
        }

        final Context context = ContextManager.getThreadContext();
        final ShortBufferSnapshot snapshot = BufferPool.bufferPool.snapshot(data);
        context.exec.execute(new glBufferData(target, snapshot, usage));
    }

    public static void glBufferData(int target, IntBuffer data, int usage) {
        record glBufferData(int target, IntBufferSnapshot data, int usage) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL15.glBufferData(target, data.buffer(), usage);
                data.release();
            }
        }

        final Context context = ContextManager.getThreadContext();
        final IntBufferSnapshot snapshot = BufferPool.bufferPool.snapshot(data);
        context.exec.execute(new glBufferData(target, snapshot, usage));
    }

    public static void glBufferSubData(int target, long offset, FloatBuffer data) {
        record glBufferSubData(int target, long offset, FloatBufferSnapshot data) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL15.glBufferSubData(target, offset, data.buffer());
                data.release();
            }
        }

        final Context context = ContextManager.getThreadContext();
        final FloatBufferSnapshot snapshot = BufferPool.bufferPool.snapshot(data);
        context.exec.execute(new glBufferSubData(target, offset, snapshot));
    }

    public static void glBufferSubData(int target, long offset, ShortBuffer data) {
        record glBufferSubData(int target, long offset, ShortBufferSnapshot data) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL15.glBufferSubData(target, offset, data.buffer());
                data.release();
            }
        }

        final Context context = ContextManager.getThreadContext();
        final ShortBufferSnapshot snapshot = BufferPool.bufferPool.snapshot(data);
        context.exec.execute(new glBufferSubData(target, offset, snapshot));
    }

    public static void glBufferSubData(int target, long offset, IntBuffer data) {
        record glBufferSubData(int target, long offset, IntBufferSnapshot data) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL15.glBufferSubData(target, offset, data.buffer());
                data.release();
            }
        }

        final Context context = ContextManager.getThreadContext();
        final IntBufferSnapshot snapshot = BufferPool.bufferPool.snapshot(data);
        context.exec.execute(new glBufferSubData(target, offset, snapshot));
    }

    public static void glBufferSubData(int target, long offset, ByteBuffer data) {
        record glBufferSubData(int target, long offset, ByteBufferSnapshot data) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL15.glBufferSubData(target, offset, data.buffer());
                data.release();
            }
        }

        final Context context = ContextManager.getThreadContext();
        final ByteBufferSnapshot snapshot = BufferPool.bufferPool.snapshot(data);
        context.exec.execute(new glBufferSubData(target, offset, snapshot));
    }

    public static boolean glUnmapBuffer(int target) {
        final Context context = ContextManager.getThreadContext();

        boolean handled = context.bufferManager.glUnmapBuffer(target);
        if (handled) {
            return true;
        }

        // Fall back to OpenGL glUnmapBuffer if bufferManager cannot handle the buffer.
        record glUnmapBuffer(int target) implements GLGetter<Boolean> {
            @Override
            public Boolean call(Context context) {
                return org.lwjgl.opengl.GL15.glUnmapBuffer(target);
            }
        }

        return context.exec.get(new glUnmapBuffer(target));
    }

    public static boolean glIsBuffer(int buffer) {
        final Context context = ContextManager.getThreadContext();
        return context.bufferTracker.glIsBuffer(buffer);
    }

    public static int glGetBufferParameteri(int target, int pname) {
        record glGetBufferParameteri(int target, int pname) implements GLGetter<Integer> {
            @Override
            public Integer call(Context context) {
                return org.lwjgl.opengl.GL15.glGetBufferParameteri(target, pname);
            }
        }

        final Context context = ContextManager.getThreadContext();
        return context.exec.get(new glGetBufferParameteri(target, pname));
    }
}
