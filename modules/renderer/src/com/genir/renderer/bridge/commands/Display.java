package com.genir.renderer.bridge.commands;

import com.genir.renderer.bridge.context.Context;
import com.genir.renderer.bridge.context.ContextManager;
import com.genir.renderer.bridge.context.debug.DebugMode;
import com.genir.renderer.bridge.interfaces.GLCommand;
import com.genir.renderer.bridge.interfaces.GLGetter;
import com.genir.renderer.overrides.loading.ResourceLoaderLock;
import org.apache.log4j.Logger;
import org.lwjgl.LWJGLException;
import org.lwjgl.opengl.DisplayMode;
import org.lwjgl.opengl.Drawable;
import org.lwjgl.opengl.PixelFormat;

import java.nio.ByteBuffer;

public class Display {
    public static void update(boolean processMessages) {
        record Display$update(boolean processMessages) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                context.update();

                long start = System.nanoTime();
                org.lwjgl.opengl.Display.update(processMessages);

                if (context.renderingProfilerFrame != null) {
                    context.renderingProfilerFrame.addNSwapTime(System.nanoTime() - start);
                }
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.updateClient();
        context.exec.execute(new Display$update(processMessages));
        context.exec.swapFramesAndSync();
    }

    public static void create(PixelFormat pixel_format) {
        record Display$create(PixelFormat pixel_format) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                try {
                    org.lwjgl.opengl.Display.create(pixel_format);
                    context.update();
                } catch (RuntimeException e) {
                    throw e;
                } catch (Throwable t) {
                    throw new RuntimeException(t);
                }
            }
        }

        final Context context = ContextManager.createMainContext();
        context.updateClient();
        context.exec.wait(new Display$create(pixel_format));
    }

    public static void destroy() {
        record Display$destroy() implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                context.destroy();
            }
        }

        final Context context = ContextManager.removeMainContext();
        try {
            context.exec.wait(new Display$destroy());
        } finally {
            context.destroyClient();
        }
    }

    public static void update() {
        update(true);
    }

    public static void setVSyncEnabled(boolean sync) {
        record Display$setVSyncEnabled(boolean sync) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                // Drain OpenGL error queue and log errors. NOTE: As of 0.98a vanilla
                // ignores OpenGL errors and lets setVSyncEnabled drain the error
                // queue and throw an exception.
                do {
                    int err = org.lwjgl.opengl.GL11.glGetError();
                    if (err != 0) {
                        Logger.getLogger(Display.class).info("OpenGL error: " + err);
                    } else {
                        break;
                    }
                } while (true);

                // setVSyncEnabled error does not prevent the application from
                // continuing to work correctly.
                try {
                    org.lwjgl.opengl.Display.setVSyncEnabled(sync);
                } catch (RuntimeException e) {
                    throw e;
                } catch (Throwable t) {
                    throw new RuntimeException(t);
                }
            }
        }

        if (!org.lwjgl.opengl.Display.isCreated()) {
            // Vanilla calls setVSyncEnabled before creating the display.
            // Run the method outside GL context for side effects.
            org.lwjgl.opengl.Display.setVSyncEnabled(sync);
            return;
        }

        // Starsector code calls setVSyncEnabled during
        // asset loading, which reqiures synchronization.
        if (!DebugMode.singleThread) {
            synchronized (ResourceLoaderLock.executorLock) {
                final Context context = ContextManager.getThreadContext();
                context.exec.wait(new Display$setVSyncEnabled(sync));
            }
        }
    }

    public static void setFullscreen(boolean fullscreen) throws LWJGLException {
        record Display$setFullscreen(boolean fullscreen) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                try {
                    org.lwjgl.opengl.Display.setFullscreen(fullscreen);
                    context.update();
                } catch (LWJGLException e) {
                    throw new RuntimeException(e);
                }
            }
        }

        if (!org.lwjgl.opengl.Display.isCreated()) {
            // Vanilla calls setFullscreen before creating the display.
            // Run the method outside GL context for side effects.
            org.lwjgl.opengl.Display.setFullscreen(fullscreen);
            return;
        }

        final Context context = ContextManager.getThreadContext();
        context.updateClient();
        context.exec.wait(new Display$setFullscreen(fullscreen));
    }

    public static void processMessages() {
        record Display$processMessages() implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                context.update();
                org.lwjgl.opengl.Display.processMessages();
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.updateClient();
        context.exec.execute(new Display$processMessages());
        context.exec.swapFramesAndSync();
    }

    public static void sync(int fps) {
        record Display$sync(int fps) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.Display.sync(fps);
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.exec.execute(new Display$sync(fps));
    }

    public static Drawable getDrawable() {
        record getDrawable() implements GLGetter<Drawable> {
            @Override
            public Drawable call(Context context) {
                return org.lwjgl.opengl.Display.getDrawable();
            }
        }

        final Context context = ContextManager.getThreadContext();
        return context.exec.get(new getDrawable());
    }

    //************************************************************************************************
    // Following methods do not need to be called from OpenGl context, even if the context is created.

    public static int getX() {
        return org.lwjgl.opengl.Display.getX();
    }

    public static int getY() {
        return org.lwjgl.opengl.Display.getY();
    }

    public static int getHeight() {
        return org.lwjgl.opengl.Display.getHeight();
    }

    public static int getWidth() {
        return org.lwjgl.opengl.Display.getWidth();
    }

    public static float getPixelScaleFactor() {
        return org.lwjgl.opengl.Display.getPixelScaleFactor();
    }

    public static boolean isCloseRequested() {
        return org.lwjgl.opengl.Display.isCloseRequested();
    }

    public static boolean isActive() {
        return org.lwjgl.opengl.Display.isActive();
    }

    public static boolean isFullscreen() {
        return org.lwjgl.opengl.Display.isFullscreen();
    }

    public static boolean isVisible() {
        return org.lwjgl.opengl.Display.isVisible();
    }

    public static DisplayMode[] getAvailableDisplayModes() throws LWJGLException {
        return org.lwjgl.opengl.Display.getAvailableDisplayModes();
    }

    public static int setIcon(ByteBuffer[] icons) {
        return org.lwjgl.opengl.Display.setIcon(icons);
    }

    public static DisplayMode getDesktopDisplayMode() {
        return org.lwjgl.opengl.Display.getDesktopDisplayMode();
    }

    public static DisplayMode getDisplayMode() {
        return org.lwjgl.opengl.Display.getDisplayMode();
    }

    public static void setTitle(String newTitle) {
        org.lwjgl.opengl.Display.setTitle(newTitle);
    }

    public static void setLocation(int new_x, int new_y) {
        org.lwjgl.opengl.Display.setLocation(new_x, new_y);
    }

    public static boolean isCreated() {
        return org.lwjgl.opengl.Display.isCreated();
    }
}
