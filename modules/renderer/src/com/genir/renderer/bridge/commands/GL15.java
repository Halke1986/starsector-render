package com.genir.renderer.bridge.commands;

import com.genir.renderer.bridge.context.Context;
import com.genir.renderer.bridge.context.ContextManager;
import com.genir.renderer.bridge.interfaces.GLCommand;
import com.genir.renderer.bridge.interfaces.GLGetter;
import com.genir.renderer.bridge.pool.BufferPool;
import com.genir.renderer.bridge.pool.BufferPool.ByteBufferSnapshot;
import com.genir.renderer.bridge.pool.BufferPool.FloatBufferSnapshot;
import com.genir.renderer.bridge.pool.BufferPool.IntBufferSnapshot;

import java.nio.*;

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

    public static void glBufferData(int target, Buffer data, int usage) {
        record glBufferData(int target, BufferPool.BufferSnapshot data, int usage) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL15.glBufferData(target, data.buffer(), usage);
                data.release();
            }
        }

        final Context context = ContextManager.getThreadContext();
        final BufferPool.BufferSnapshot snapshot = BufferPool.bufferPool.snapshot(data);
        context.exec.execute(new glBufferData(target, snapshot, usage));
    }

    public static void glBufferSubData(int target, long offset, Buffer data) {
        record glBufferSubData(int target, long offset, BufferPool.BufferSnapshot data) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL15.glBufferSubData(target, offset, data.buffer());
                data.release();
            }
        }

        final Context context = ContextManager.getThreadContext();
        final BufferPool.BufferSnapshot snapshot = BufferPool.bufferPool.snapshot(data);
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
