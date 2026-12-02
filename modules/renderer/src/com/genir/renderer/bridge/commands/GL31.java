package com.genir.renderer.bridge.commands;

import com.genir.renderer.bridge.context.Context;
import com.genir.renderer.bridge.context.ContextManager;
import com.genir.renderer.bridge.interfaces.Draw;
import com.genir.renderer.bridge.interfaces.GLCommand;
import com.genir.renderer.bridge.interfaces.GLGetter;
import com.genir.renderer.bridge.pool.BufferPool;
import com.genir.renderer.bridge.pool.BufferSnapshot;

import java.nio.IntBuffer;

public class GL31 {
    public static void glDrawArraysInstanced(int mode, int first, int count, int primcount) {
        record glDrawArraysInstanced(int mode, int first, int count, int primcount) implements GLCommand, Draw {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                context.drawManager.drawInExpectedGLState(this);
            }

            @Override
            public void draw() {
                org.lwjgl.opengl.GL31.glDrawArraysInstanced(mode, first, count, primcount);
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.exec.execute(new glDrawArraysInstanced(mode, first, count, primcount));
    }

    public static void glDrawElementsInstanced(int mode, int indices_count, int type, long indices_buffer_offset, int primcount) {
        record glDrawElementsInstanced(int mode, int indices_count, int type, long indices_buffer_offset, int primcount) implements GLCommand, Draw {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                context.drawManager.drawInExpectedGLState(this);
            }

            @Override
            public void draw() {
                org.lwjgl.opengl.GL31.glDrawElementsInstanced(mode, indices_count, type, indices_buffer_offset, primcount);
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.exec.execute(new glDrawElementsInstanced(mode, indices_count, type, indices_buffer_offset, primcount));
    }

    public static void glDrawElementsInstanced(int mode, IntBuffer indices, int primcount) {
        record glDrawElementsInstanced(int mode, BufferSnapshot indices, int primcount) implements GLCommand, Draw {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                context.drawManager.drawInExpectedGLState(this);
                indices.release();
            }

            @Override
            public void draw() {
                org.lwjgl.opengl.GL31.glDrawElementsInstanced(mode, indices.asIntBuffer(), primcount);
            }
        }

        final Context context = ContextManager.getThreadContext();
        final BufferSnapshot snapshot = BufferPool.bufferPool.snapshot(indices);
        context.exec.execute(new glDrawElementsInstanced(mode, snapshot, primcount));
    }

    public static void glTexBuffer(int target, int internalformat, int buffer) {
        record glTexBuffer(int target, int internalformat, int buffer) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL31.glTexBuffer(target, internalformat, buffer);
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.exec.execute(new glTexBuffer(target, internalformat, buffer));
    }

    public static int glGetUniformBlockIndex(int program, CharSequence uniformBlockName) {
        record glGetUniformBlockIndex(int program, CharSequence uniformBlockName) implements GLGetter<Integer> {
            @Override
            public Integer call(Context context) {
                return org.lwjgl.opengl.GL31.glGetUniformBlockIndex(program, uniformBlockName);
            }
        }

        final Context context = ContextManager.getThreadContext();
        return context.exec.get(new glGetUniformBlockIndex(program, uniformBlockName));
    }

    public static void glUniformBlockBinding(int program, int uniformBlockIndex, int uniformBlockBinding) {
        record glUniformBlockBinding(int program, int uniformBlockIndex, int uniformBlockBinding) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL31.glUniformBlockBinding(program, uniformBlockIndex, uniformBlockBinding);
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.exec.execute(new glUniformBlockBinding(program, uniformBlockIndex, uniformBlockBinding));
    }

    public static int glGetActiveUniformBlocki(int program, int uniformBlockIndex, int pname) {
        record glGetActiveUniformBlocki(int program, int uniformBlockIndex, int pname) implements GLGetter<Integer> {
            @Override
            public Integer call(Context context) {
                return org.lwjgl.opengl.GL31.glGetActiveUniformBlocki(program, uniformBlockIndex, pname);
            }
        }

        final Context context = ContextManager.getThreadContext();
        return context.exec.get(new glGetActiveUniformBlocki(program, uniformBlockIndex, pname));
    }

    public static void glCopyBufferSubData(int readtarget, int writetarget, long readoffset, long writeoffset, long size) {
        record glCopyBufferSubData(int readtarget, int writetarget, long readoffset, long writeoffset, long size) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL31.glCopyBufferSubData(readtarget, writetarget, readoffset, writeoffset, size);
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.exec.execute(new glCopyBufferSubData(readtarget, writetarget, readoffset, writeoffset, size));
    }
}
