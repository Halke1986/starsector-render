package com.genir.renderer.bridge.context;

import com.genir.renderer.bridge.context.stall.*;
import com.genir.renderer.bridge.interfaces.GLGetter;
import com.genir.renderer.debug.Assert;
import com.genir.renderer.debug.Profiler;
import com.genir.renderer.overrides.render.Renderers;
import org.apache.log4j.Logger;
import org.lwjgl.LWJGLException;

public class Context {
    // Debug fields.
    private final String clientThread;
    private final String renderingThread;

    public final boolean isMain;
    boolean isDestroyed = false;
    private final org.lwjgl.opengl.SharedDrawable sharedDrawable;

    public Profiler.Frame nextProfilerFrame = null;
    public Profiler.Frame mainProfilerFrame = null;
    public Profiler.Frame renderingProfilerFrame = null;

    public Context() {
        Logger.getLogger(Context.class).info("Created new virtual main OpenGL context.");

        this.isMain = true;
        this.sharedDrawable = null;

        this.textureManager = new TextureManager();
        this.shaderTracker = new ShaderTracker();
        this.textureTracker = new TextureTracker();

        this.clientThread = Thread.currentThread().getName();
        this.renderingThread = exec.get(new getRenderingThread()).getName();
    }

    public Context(Context parent, org.lwjgl.opengl.SharedDrawable sharedDrawable) {
        Logger.getLogger(Context.class).info("Created new virtual aux OpenGL context.");

        this.isMain = false;
        this.sharedDrawable = sharedDrawable;

        this.textureManager = parent.textureManager;
        this.shaderTracker = parent.shaderTracker;
        this.textureTracker = parent.textureTracker;

        this.clientThread = Thread.currentThread().getName();
        this.renderingThread = exec.get(new getRenderingThread()).getName();
    }

    // Server state. Runs on rendering thread.
    public final AttribManager attribManager = new AttribManager();
    public final MatrixManager matrixManager = new MatrixManager();
    public final VertexInterceptor vertexInterceptor = new VertexInterceptor(attribManager, matrixManager);
    public final TextureReadManager textureReadManager = new TextureReadManager();
    public final DrawManager drawManager = new DrawManager(matrixManager, attribManager, vertexInterceptor);

    // Infrastructure. Spans main and rendering threads.
    public final StallDetector stallDetector = new StallDetector();
    public final Executor exec = new Executor(this);
    public final StateCache glStateCache = new StateCache();
    public final Renderers renderers = new Renderers();

    // Context-local client state. Runs on main thread.
    public final AttribTracker attribTracker = new AttribTracker(exec);
    public final MatrixTracker matrixTracker = new MatrixTracker();
    public final ClientAttribTracker clientAttribTracker = new ClientAttribTracker(exec);
    public final BufferManager bufferManager = new BufferManager();
    public final ColorTracker colorTracker = new ColorTracker();
    public final BufferTracker bufferTracker = new BufferTracker(exec);
    // Context-shared client state, that can however be safely run per-context.
    public final ResourceGenerator texGenerator = new ResourceGenerator(org.lwjgl.opengl.GL11::glGenTextures, exec);
    public final ResourceGenerator arrayGenerator = new ResourceGenerator(org.lwjgl.opengl.GL30::glGenVertexArrays, exec);
    public final ResourceGenerator bufferGenerator = new ResourceGenerator(org.lwjgl.opengl.GL15::glGenBuffers, exec);
    // Context-shared client state.
    public final ShaderTracker shaderTracker;
    public final TextureTracker textureTracker;
    public final TextureManager textureManager;

    public void updateClientAuxOnly() {
        if (!isMain) {
            updateClient();
        }
    }

    public void updateClient() {
        // Runs on client thread.

        renderers.update();
    }

    public void updateAuxOnly() {
        if (!isMain) {
            update();
        }
    }

    public void update() {
        // Runs on rendering thread.

        Assert.invariant(!isDestroyed);

        if (org.lwjgl.opengl.Display.isCreated()) {
            stallDetector.update();
            glStateCache.update();
            vertexInterceptor.update();
            texGenerator.update();
            arrayGenerator.update();
            bufferGenerator.update();

            // Update shared state only on main context.
            if (isMain) {
                textureManager.update();
            }
        }
    }

    public void restoreCurrent() {
        // Runs on rendering thread.

        Assert.invariant(!isDestroyed);

        try {
            if (isMain) {
                org.lwjgl.opengl.Display.makeCurrent();
            } else {
                sharedDrawable.makeCurrent();
            }
        } catch (LWJGLException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean isCurrent() {
        // Runs on rendering thread.

        Assert.invariant(!isDestroyed);

        try {
            if (isMain) {
                return org.lwjgl.opengl.Display.isCurrent();
            } else {
                return sharedDrawable.isCurrent();
            }
        } catch (LWJGLException e) {
            throw new RuntimeException(e);
        }
    }

    public void destroyClient() {
        // Runs on client thread.

        shaderTracker.contextDestroyed(this);
    }

    public void destroy() {
        // Runs on rendering thread.

        Assert.invariant(!isDestroyed);

        try {
            if (isMain) {
                textureManager.shutdown();
            }

            textureReadManager.shutdown(this);

            if (isMain) {
                org.lwjgl.opengl.Display.destroy();
            } else {
                sharedDrawable.destroy();
            }

            exec.shutdown();
        } finally {
            // Allow other methods to be called during context destruction.
            // NOTE: This allows incorrect re-entrant destroy() call.
            isDestroyed = true;
        }
    }

    private record getRenderingThread() implements GLGetter<Thread> {
        @Override
        public Thread call(Context context) {
            return Thread.currentThread();
        }
    }
}

