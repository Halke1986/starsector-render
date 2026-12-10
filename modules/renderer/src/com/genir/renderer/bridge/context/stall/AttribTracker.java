package com.genir.renderer.bridge.context.stall;

import com.genir.renderer.BufferUtil;
import com.genir.renderer.bridge.context.Context;
import com.genir.renderer.bridge.context.Executor;
import com.genir.renderer.bridge.interfaces.GLCommand;
import com.genir.renderer.bridge.pool.BufferPool;
import com.genir.renderer.bridge.pool.BufferSnapshot;
import com.genir.renderer.debug.Assert;
import org.lwjgl.opengl.*;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.Stack;

/**
 * Tracks the state of OpenGL attributes as they would appear to the client
 * if operations were executed eagerly. Instead, operations are deferred
 * to a separate thread and performed lazily.
 * <p>
 * The rendering thread must ensure that when the client issues an OpenGL
 * call that depends on the current state, the thread’s state is synchronized
 * with what the client observes through AttribTracker.
 */
public class AttribTracker {
    private final Executor exec;

    private final AttribState state = new AttribState();
    private final Stack<AttribState.Snapshot> stateStack = new Stack<>();

    public AttribTracker(Executor exec) {
        this.exec = exec;
    }

    //
    // Getters.
    //

    public int glGetInteger(int pname) {
        record AttribTracker$glGetInteger(int pname, int expected) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                int actual = org.lwjgl.opengl.GL11.glGetInteger(pname);
                Assert.glValue(expected, actual, this);
            }
        }

        // For parameters overriden by AttribManager no assertion is possible
        // because client and server states are allowed to diverge.
        Integer resultNoAssert = switch (pname) {
            case GL11.GL_TEXTURE_BINDING_2D -> getBoundTexture(GL11.GL_TEXTURE_2D);
            case GL11.GL_MATRIX_MODE -> state.matrixMode;
            case GL13.GL_ACTIVE_TEXTURE -> getActiveTexture();

            // Following stencil values are not overriden by AttribManager.
            // They are not asserted because OpenGL does not store them verbatim,
            // and the actual value is system-dependant.
            case GL11.GL_STENCIL_REF -> state.stencilRef;
            case GL11.GL_STENCIL_VALUE_MASK -> state.stencilValueMask;
            case GL11.GL_STENCIL_WRITEMASK -> state.stencilWriteMask;

            // non-indexed blend queries return the state for draw buffer 0.
            case GL14.GL_BLEND_SRC_RGB -> state.blendFunctioni.getOrDefault(0, state.blendFunction).srcRGB;
            case GL14.GL_BLEND_DST_RGB -> state.blendFunctioni.getOrDefault(0, state.blendFunction).dstRGB;
            case GL14.GL_BLEND_SRC_ALPHA -> state.blendFunctioni.getOrDefault(0, state.blendFunction).srcAlpha;
            case GL14.GL_BLEND_DST_ALPHA -> state.blendFunctioni.getOrDefault(0, state.blendFunction).dstAlpha;
            case GL20.GL_BLEND_EQUATION_RGB -> state.blendEquationi.getOrDefault(0, state.blendEquation).modeRGB;
            case GL20.GL_BLEND_EQUATION_ALPHA -> state.blendEquationi.getOrDefault(0, state.blendEquation).modeAlpha;

            default -> null;
        };

        if (resultNoAssert != null) {
            return resultNoAssert;
        }

        int result = switch (pname) {
            case GL11.GL_STENCIL_FUNC -> state.stencilFunc;
            case GL11.GL_STENCIL_FAIL -> state.stencilFail;
            case GL11.GL_STENCIL_PASS_DEPTH_FAIL -> state.stencilZfail;
            case GL11.GL_STENCIL_PASS_DEPTH_PASS -> state.stencilZpass;

            default -> throw new UnsupportedOperationException("unsupported pname: " + pname);
        };

        exec.execute(new AttribTracker$glGetInteger(pname, result));
        return result;
    }

    public void glGetInteger(int pname, IntBuffer params) {
        record AttribTracker$glGetInteger(int pname, BufferSnapshot expectedSnapshot, int length) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                IntBuffer actual = BufferUtil.createIntBuffer(16);
                org.lwjgl.opengl.GL11.glGetInteger(pname, actual);

                IntBuffer expected = expectedSnapshot.asIntBuffer();

                int idxActual = actual.position();
                int idxExpected = expected.position();
                for (int i = 0; i < length; i++) {
                    Assert.glValue(expected.get(idxExpected + i), actual.get(idxActual + i), this);
                }

                expectedSnapshot.release();
            }
        }

        IntBuffer writer = params.duplicate();
        switch (pname) {
            case org.lwjgl.opengl.GL11.GL_VIEWPORT:
                AttribState.Box viewport = state.viewport;
                BufferUtil.putElements(writer, viewport.x(), viewport.y(), viewport.width(), viewport.height());
                break;

            case org.lwjgl.opengl.GL11.GL_SCISSOR_BOX:
                AttribState.Box box = state.scissorBox;
                BufferUtil.putElements(writer, box.x(), box.y(), box.width(), box.height());
                break;

            default:
                throw new UnsupportedOperationException("unsupported pname: " + pname);

        }

        final int length = writer.position() - params.position();
        final BufferSnapshot paramsSnapshot = BufferPool.bufferPool.snapshot(params);
        exec.execute(new AttribTracker$glGetInteger(pname, paramsSnapshot, length));
    }

    public int glGetInteger(int value, int index) {
        // For parameters overriden by AttribManager no assertion is possible
        // because client and server states are allowed to diverge.
        return switch (value) {
            case GL14.GL_BLEND_SRC_RGB -> state.blendFunctioni.getOrDefault(index, state.blendFunction).srcRGB;
            case GL14.GL_BLEND_DST_RGB -> state.blendFunctioni.getOrDefault(index, state.blendFunction).dstRGB;
            case GL14.GL_BLEND_SRC_ALPHA -> state.blendFunctioni.getOrDefault(index, state.blendFunction).srcAlpha;
            case GL14.GL_BLEND_DST_ALPHA -> state.blendFunctioni.getOrDefault(index, state.blendFunction).dstAlpha;
            case GL20.GL_BLEND_EQUATION_RGB -> state.blendEquationi.getOrDefault(index, state.blendEquation).modeRGB;
            case GL20.GL_BLEND_EQUATION_ALPHA -> state.blendEquationi.getOrDefault(index, state.blendEquation).modeAlpha;

            default -> throw new UnsupportedOperationException("unsupported value: " + value);
        };
    }

    public boolean glIsEnabled(int pname) {
        record AttribTracker$assertIsEnabled(int pname, boolean expected) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                boolean actual = org.lwjgl.opengl.GL11.glIsEnabled(pname);
                Assert.glValue(expected, actual, this);
            }
        }

        return switch (pname) {
            case GL11.GL_STENCIL_TEST -> state.enableStencilTest;
            case GL11.GL_ALPHA_TEST -> state.enableAlphaTest;
            case GL11.GL_TEXTURE_2D -> state.getEnableTexture2D();
            case GL11.GL_BLEND -> state.enableBlendi.containsKey(0) ? state.enableBlendi.get(0).enable : state.enableBlend;
            case GL11.GL_LIGHTING -> state.enableLighting;
            case GL11.GL_SCISSOR_TEST -> state.enableScissorTest;
            case GL11.GL_CULL_FACE -> {
                exec.execute(new AttribTracker$assertIsEnabled(pname, state.enableCullFace));
                yield state.enableCullFace;
            }
            default -> throw new UnsupportedOperationException("unsupported pname: " + pname);
        };
    }

    public int getMatrixMode() {
        return state.matrixMode;
    }

    public int getBoundTexture(int target) {
        record AttribTracker$assertTextureBinding(int target, int expected) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                int pname = switch (target) {
                    case GL11.GL_TEXTURE_2D -> GL11.GL_TEXTURE_BINDING_2D;
                    case GL11.GL_TEXTURE_1D -> GL11.GL_TEXTURE_BINDING_1D;
                    case GL12.GL_TEXTURE_3D -> GL12.GL_TEXTURE_BINDING_3D;
                    case GL13.GL_TEXTURE_CUBE_MAP -> GL13.GL_TEXTURE_BINDING_CUBE_MAP;
                    case GL30.GL_TEXTURE_1D_ARRAY -> GL30.GL_TEXTURE_BINDING_1D_ARRAY;
                    case GL30.GL_TEXTURE_2D_ARRAY -> GL30.GL_TEXTURE_BINDING_2D_ARRAY;
                    case GL31.GL_TEXTURE_RECTANGLE -> GL31.GL_TEXTURE_BINDING_RECTANGLE;
                    case GL31.GL_TEXTURE_BUFFER -> GL31.GL_TEXTURE_BINDING_BUFFER;
                    case GL32.GL_TEXTURE_2D_MULTISAMPLE -> GL32.GL_TEXTURE_BINDING_2D_MULTISAMPLE;
                    case GL32.GL_TEXTURE_2D_MULTISAMPLE_ARRAY -> GL32.GL_TEXTURE_BINDING_2D_MULTISAMPLE_ARRAY;
                    case GL40.GL_TEXTURE_CUBE_MAP_ARRAY -> GL40.GL_TEXTURE_BINDING_CUBE_MAP_ARRAY;
                    default -> 0;
                };

                int actual = org.lwjgl.opengl.GL11.glGetInteger(pname);
                Assert.glValue(expected, actual, this);
            }
        }

        int result = state.getBoundTexture(target);
        exec.execute(new AttribTracker$assertTextureBinding(target, result));
        return result;
    }

    public int getActiveTexture() {
        record AttribTracker$assertActiveTexture(int expected) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                int actual = org.lwjgl.opengl.GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
                Assert.glValue(expected, actual, this);
            }
        }

        int result = state.activeTexture;
        exec.execute(new AttribTracker$assertActiveTexture(result));
        return result;
    }

    public float getLineWidth() {
        record AttribTracker$assertLineWidth(float expected) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                float actual = org.lwjgl.opengl.GL11.glGetInteger(GL11.GL_LINE_WIDTH);
                Assert.glValue(expected, actual, this);
            }
        }

        float result = state.lineWidth;
        exec.execute(new AttribTracker$assertLineWidth(result));
        return result;
    }

    public Float glGetTexEnvf(int coord, int pname) {
        record AttribTracker$glGetTexEnvf(int coord, int pname, float expected) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                float actual = org.lwjgl.opengl.GL11.glGetTexEnvf(coord, pname);
                Assert.glValue(expected, actual, this);
            }
        }

        Float result = state.glGetTexEnvf(coord, pname);
        if (result == null) {
            return null;
        }

        exec.execute(new AttribTracker$glGetTexEnvf(coord, pname, result));
        return result;
    }

    public void glGetBoolean(int pname, ByteBuffer params) {
        record AttribTracker$glGetBoolean(int pname, BufferSnapshot expectedSnapshot, int length) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                ByteBuffer actual = BufferUtil.createByteBuffer(16);
                org.lwjgl.opengl.GL11.glGetBoolean(pname, actual);

                ByteBuffer expected = expectedSnapshot.buffer();

                int idxActual = actual.position();
                int idxExpected = expected.position();
                for (int i = 0; i < length; i++) {
                    Assert.glValue(expected.get(idxExpected + i), actual.get(idxActual + i), this);
                }

                expectedSnapshot.release();
            }
        }

        ByteBuffer writer = params.duplicate();
        switch (pname) {
            case org.lwjgl.opengl.GL11.GL_COLOR_WRITEMASK:
                BufferUtil.putElements(writer,
                        state.colorMaskR,
                        state.colorMaskG,
                        state.colorMaskB,
                        state.colorMaskA
                );
                break;

            default:
                throw new UnsupportedOperationException("unsupported pname: " + pname);

        }

        final int length = writer.position() - params.position();
        final BufferSnapshot paramsSnapshot = BufferPool.bufferPool.snapshot(params);
        exec.execute(new AttribTracker$glGetBoolean(pname, paramsSnapshot, length));
    }

    //
    // GL calls.
    //

    public void glPushAttrib(int mask) {
        // Save expected state.
        AttribState stateSnapshot = new AttribState();
        stateSnapshot.overwriteWith(state, mask);
        stateStack.push(new AttribState.Snapshot(stateSnapshot, mask));
    }

    public void glPopAttrib() {
        // GL_STACK_UNDERFLOW
        if (stateStack.isEmpty()) {
            return;
        }

        AttribState.Snapshot snapshot = stateStack.pop();
        state.overwriteWith(snapshot.state(), snapshot.attribMask());
    }

    public void glEnable(int cap) {
        state.glEnable(cap);
    }

    public void glDisable(int cap) {
        state.glDisable(cap);
    }

    public void glBindTexture(int target, int texture) {
        state.glBindTexture(target, texture);
    }

    public void glDeleteTextures(int texture) {
        state.glDeleteTextures(texture);
    }

    public void glActiveTexture(int mode) {
        state.glActiveTexture(mode);
    }

    public void glMatrixMode(int mode) {
        state.glMatrixMode(mode);
    }

    public void glLineWidth(float width) {
        state.glLineWidth(width);
    }

    public void glViewport(int x, int y, int width, int height) {
        state.glViewport(x, y, width, height);
    }

    public void glScissor(int x, int y, int width, int height) {
        state.glScissor(x, y, width, height);
    }

    public void glBindTexture(int textureUnit, int target, int texture) {
        state.glBindTexture(textureUnit, target, texture);
    }

    public void unbindAllTextures(int textureUnit) {
        state.unbindAllTextures(textureUnit);
    }

    public void glBlendFuncSeparate(int sfactorRGB, int dfactorRGB, int sfactorAlpha, int dfactorAlpha) {
        state.glBlendFuncSeparate(sfactorRGB, dfactorRGB, sfactorAlpha, dfactorAlpha);
    }

    public void glBlendFuncSeparatei(int buf, int srcRGB, int dstRGB, int srcAlpha, int dstAlpha) {
        state.glBlendFuncSeparatei(buf, srcRGB, dstRGB, srcAlpha, dstAlpha);
    }

    public void glBlendEquationSeparate(int modeRGB, int modeAlpha) {
        state.glBlendEquationSeparate(modeRGB, modeAlpha);
    }

    public void glBlendEquationSeparatei(int buf, int modeRGB, int modeAlpha) {
        state.glBlendEquationSeparatei(buf, modeRGB, modeAlpha);
    }

    public void glTexEnvf(int target, int pname, float param) {
        state.glTexEnvf(target, pname, param);
    }

    public void glStencilFunc(int func, int ref, int mask) {
        state.glStencilFunc(func, ref, mask);
    }

    public void glStencilMask(int mask) {
        state.glStencilMask(mask);
    }

    public void glStencilOp(int fail, int zfail, int zpass) {
        state.glStencilOp(fail, zfail, zpass);
    }

    public void glColorMask(boolean red, boolean green, boolean blue, boolean alpha) {
        state.glColorMask(red, green, blue, alpha);
    }
}
