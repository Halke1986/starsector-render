package com.genir.renderer.bridge.commands;

import com.genir.renderer.bridge.context.Context;
import com.genir.renderer.bridge.context.ContextManager;
import com.genir.renderer.bridge.context.array.ArraysSnapshot;
import com.genir.renderer.bridge.interfaces.Draw;
import com.genir.renderer.bridge.interfaces.GLCommand;
import com.genir.renderer.bridge.pool.BufferPool;
import com.genir.renderer.bridge.pool.BufferSnapshot;

import java.nio.IntBuffer;

public class GL14 {
    public static void glBlendEquation(int mode) {
        record glBlendEquation(int mode) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                context.attribManager.glBlendEquation(mode);
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.attribTracker.glBlendEquationSeparate(mode, mode);
        context.exec.execute(new glBlendEquation(mode));
    }

    public static void glBlendFuncSeparate(int sfactorRGB, int dfactorRGB, int sfactorAlpha, int dfactorAlpha) {
        record glBlendFuncSeparate(int sfactorRGB, int dfactorRGB, int sfactorAlpha, int dfactorAlpha) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                context.attribManager.glBlendFuncSeparate(sfactorRGB, dfactorRGB, sfactorAlpha, dfactorAlpha);
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.attribTracker.glBlendFuncSeparate(sfactorRGB, dfactorRGB, sfactorAlpha, dfactorAlpha);
        context.exec.execute(new glBlendFuncSeparate(sfactorRGB, dfactorRGB, sfactorAlpha, dfactorAlpha));
    }

    public static void glMultiDrawArrays(int mode, IntBuffer piFirst, IntBuffer piCount) {
        record glMultiDrawArrays(int mode, BufferSnapshot piFirst, BufferSnapshot piCount, ArraysSnapshot snapshot) implements GLCommand, Draw {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                context.drawManager.restoreSnapshot(snapshot);

                context.drawManager.drawInExpectedGLState(this);

                context.drawManager.cleanupSnapshot(snapshot);
                piFirst.release();
                piCount().release();
                snapshot.release();
            }

            public void draw() {
                org.lwjgl.opengl.GL14.glMultiDrawArrays(mode, piFirst.asIntBuffer(), piCount.asIntBuffer());
            }
        }

        final Context context = ContextManager.getThreadContext();
        final ArraysSnapshot snapshot = context.clientAttribTracker.makeArrayPointersSnapshot();
        final BufferSnapshot piFirstSnapshot = BufferPool.bufferPool.snapshot(piFirst);
        final BufferSnapshot piCountSnapshot = BufferPool.bufferPool.snapshot(piCount);
        context.exec.execute(new glMultiDrawArrays(mode, piFirstSnapshot, piCountSnapshot, snapshot));
    }
}
