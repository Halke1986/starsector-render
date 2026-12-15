package com.genir.renderer.bridge.commands;

import com.genir.renderer.bridge.context.Context;
import com.genir.renderer.bridge.context.ContextManager;
import com.genir.renderer.bridge.interfaces.GLCommand;
import com.genir.renderer.bridge.interfaces.GLGetter;
import com.genir.renderer.debug.Assert;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

public class GL32 {
    public static long glGetInteger64(int pname) {
        record glGetInteger64(int pname) implements GLGetter<Long> {
            @Override
            public Long call(Context context) {
                return org.lwjgl.opengl.GL32.glGetInteger64(pname);
            }
        }

        final Context context = ContextManager.getThreadContext();
        return context.exec.get(new glGetInteger64(pname));
    }

    public static long glGetInteger64(int value, int index) {
        record glGetInteger64(int value, int index) implements GLGetter<Long> {
            @Override
            public Long call(Context context) {
                return org.lwjgl.opengl.GL32.glGetInteger64(value, index);
            }
        }

        final Context context = ContextManager.getThreadContext();
        return context.exec.get(new glGetInteger64(value, index));
    }

    public static GLSync glFenceSync(int condition, int flags) {
        record glFenceSync(CompletableFuture<org.lwjgl.opengl.GLSync> future, int condition, int flags) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                Assert.invariant(context.isCurrent());

                future.complete(org.lwjgl.opengl.GL32.glFenceSync(condition, flags));
                context.updateAuxOnly();
            }
        }

        Assert.invariant(condition == org.lwjgl.opengl.GL32.GL_SYNC_GPU_COMMANDS_COMPLETE);
        Assert.invariant(flags == 0);

        final CompletableFuture<org.lwjgl.opengl.GLSync> future = new CompletableFuture<>();
        final Context context = ContextManager.getThreadContext();
        context.exec.execute(new glFenceSync(future, condition, flags));

        // Execute commands, so other rendering threads waiting for this
        // glSync can proceed and do not deadlock on a get or wait call.
        context.updateClientAuxOnly();
        context.exec.swapFrames();

        return new GLSync(future, context);
    }

    public static void glWaitSync(GLSync sync, int flags, long timeout) {
        record glWaitSync(GLSync sync, int flags, long timeout) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                try {
                    // Wait until sync point is created in a detached rendering thread.
                    org.lwjgl.opengl.GLSync impl = sync.future().get();

                    // Wait until sync point is executed in a detached rendering thread.
                    org.lwjgl.opengl.GL32.glWaitSync(impl, flags, timeout);
                } catch (InterruptedException | ExecutionException e) {
                    throw new RuntimeException(e);
                }
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.exec.executeFence(new glWaitSync(sync, flags, timeout), sync);
    }

    public static void glDeleteSync(GLSync sync) {
        record glDeleteSync(GLSync sync) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                try {
                    // Wait until sync point is created in a detached rendering thread.
                    org.lwjgl.opengl.GLSync impl = sync.future().get();

                    org.lwjgl.opengl.GL32.glDeleteSync(impl);
                } catch (InterruptedException | ExecutionException e) {
                    throw new RuntimeException(e);
                }
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.exec.executeFence(new glDeleteSync(sync), sync);
    }
}
