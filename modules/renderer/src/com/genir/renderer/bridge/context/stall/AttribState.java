package com.genir.renderer.bridge.context.stall;

import com.genir.renderer.bridge.context.TextureUnitEnum;
import org.lwjgl.opengl.*;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

// reference:
// https://registry.khronos.org/OpenGL-Refpages/gl2.1/xhtml/glPushAttrib.xml
public class AttribState {
    // Number of know texture types (targets).
    private static final int TEXTURE_TARGETS_NUM = 11;

    // GL_COLOR_BUFFER_BIT
    public boolean enableAlphaTest = false;   // GL11.GL_ALPHA_TEST, also GL_ENABLE_BIT
    public boolean colorMaskR = true;
    public boolean colorMaskG = true;
    public boolean colorMaskB = true;
    public boolean colorMaskA = true;
    // Non-indexed settings.
    public boolean enableBlend = false;
    public final BlendEquation blendEquation = new BlendEquation();
    public final BlendFunction blendFunction = new BlendFunction();
    // Indexed, per draw buffer settings.
    public final Map<Integer, BlendEnable> enableBlendi = new HashMap<>();
    public final Map<Integer, BlendEquation> blendEquationi = new HashMap<>();
    public final Map<Integer, BlendFunction> blendFunctioni = new HashMap<>();

    // GL_LIGHTING_BIT
    public boolean enableLighting = false;    // GL11.GL_LIGHTING, also GL_ENABLE_BIT

    // GL_LINE_BIT
    public float lineWidth = 1;

    // GL_SCISSOR_BIT
    public boolean enableScissorTest = false; // GL11.GL_SCISSOR_TEST, also GL_ENABLE_BIT
    public Box scissorBox = new Box(0, 0, 0, 0);

    // GL_STENCIL_BUFFER_BIT
    public boolean enableStencilTest = false; // GL11.GL_STENCIL_TEST, also GL_ENABLE_BIT
    public int stencilFunc = GL11.GL_ALWAYS;
    public int stencilRef = 0;
    public int stencilValueMask = -1;
    public int stencilWriteMask = -1;
    public int stencilFail = GL11.GL_KEEP;
    public int stencilZfail = GL11.GL_KEEP;
    public int stencilZpass = GL11.GL_KEEP;

    // GL_TEXTURE_BIT
    public int activeTexture = GL13.GL_TEXTURE0;
    public TextureUnit[] textureUnits = {new TextureUnit()}; // also GL_ENABLE_BIT

    // GL_TRANSFORM_BIT
    public int matrixMode = GL11.GL_MODELVIEW;

    // GL_VIEWPORT_BIT
    public Box viewport = new Box(0, 0, 0, 0);

    // GL_ENABLE_BIT
    public boolean enableCullFace = false;

    //
    // GL Setters
    //

    public void glEnable(int cap) {
        setEnable(cap, true);
    }

    public void glDisable(int cap) {
        setEnable(cap, false);
    }

    public void glEnablei(int target, int index) {
        switch (target) {
            case GL11.GL_BLEND:
                enableBlendi.computeIfAbsent(index, k -> new BlendEnable()).enable = true;
                break;
            case GL11.GL_SCISSOR_TEST:
                // TODO
                break;
        }
    }

    public void glDisablei(int target, int index) {
        switch (target) {
            case GL11.GL_BLEND:
                enableBlendi.computeIfAbsent(index, k -> new BlendEnable()).enable = false;
                break;
            case GL11.GL_SCISSOR_TEST:
                // TODO
                break;
        }
    }

    public void glBindTexture(int target, int texture) {
        glBindTexture(activeTexture, target, texture);
    }

    public void glBindTexture(int textureUnit, int target, int texture) {
        TextureUnit unit = getTextureUnit(textureUnit);
        if (unit == null) {
            return; // Incorrect textureUnit parameter.
        }

        int targetIdx = textureTargetIndex(target);
        if (targetIdx == -1) {
            return; // Incorrect target parameter.
        }

        if (unit.textures.length <= targetIdx) {
            unit.textures = Arrays.copyOf(unit.textures, targetIdx + 1);
        }

        unit.textures[targetIdx] = texture;
    }

    // Unbind all targets in the given unit.
    public void unbindAllTextures(int textureUnit) {
        TextureUnit unit = getTextureUnitIfExists(textureUnit);
        if (unit == null) {
            return;
        }

        for (int i = 0; i < unit.textures.length; i++) {
            unit.textures[i] = 0;
        }
    }

    public void glDeleteTextures(int texture) {
        for (int i = 0; i < textureUnits.length; i++) {
            int[] textures = textureUnits[i].textures;
            for (int j = 0; j < textures.length; j++) {
                if (textures[j] == texture) {
                    textures[j] = 0;
                }
            }
        }
    }

    public void glActiveTexture(int mode) {
        if (getTextureUnit(mode) == null) {
            return; // Incorrect textureUnit parameter.
        }

        activeTexture = mode;
    }

    public void glMatrixMode(int mode) {
        matrixMode = mode;
    }

    public void glLineWidth(float width) {
        lineWidth = width;
    }

    public void glBlendFuncSeparate(int sfactorRGB, int dfactorRGB, int sfactorAlpha, int dfactorAlpha) {
        blendFunction.glBlendFuncSeparate(sfactorRGB, dfactorRGB, sfactorAlpha, dfactorAlpha);

        // Overwrite indexed settings.
        blendFunctioni.clear();
    }

    public void glBlendFuncSeparatei(int buf, int srcRGB, int dstRGB, int srcAlpha, int dstAlpha) {
        blendFunctioni.computeIfAbsent(buf, k -> new BlendFunction())
                .glBlendFuncSeparate(srcRGB, dstRGB, srcAlpha, dstAlpha);
    }

    public void glBlendEquationSeparate(int modeRGB, int modeAlpha) {
        blendEquation.glBlendEquationSeparate(modeRGB, modeAlpha);

        // Overwrite indexed settings.
        blendEquationi.clear();
    }

    public void glBlendEquationSeparatei(int buf, int modeRGB, int modeAlpha) {
        blendEquationi.computeIfAbsent(buf, k -> new BlendEquation())
                .glBlendEquationSeparate(modeRGB, modeAlpha);
    }

    public void glViewport(int x, int y, int width, int height) {
        viewport = new Box(x, y, width, height);
    }

    public void glScissor(int x, int y, int width, int height) {
        scissorBox = new Box(x, y, width, height);
    }

    public void glTexEnvf(int target, int pname, float param) {
        if (target == GL14.GL_TEXTURE_FILTER_CONTROL && pname == GL14.GL_TEXTURE_LOD_BIAS) {
            TextureUnit unit = getTextureUnit(activeTexture);
            unit.filterLoDBias = param;
        }
    }

    public void glStencilFunc(int func, int ref, int mask) {
        switch (func) {
            case GL11.GL_NEVER, GL11.GL_LESS, GL11.GL_LEQUAL, GL11.GL_GREATER,
                    GL11.GL_GEQUAL, GL11.GL_EQUAL, GL11.GL_NOTEQUAL, GL11.GL_ALWAYS:
                break;

            default:
                // GL_INVALID_ENUM
                return;
        }

        stencilFunc = func;
        stencilRef = ref;
        stencilValueMask = mask;
    }

    public void glStencilMask(int mask) {
        stencilWriteMask = mask;
    }

    public void glStencilOp(int fail, int zfail, int zpass) {
        if (!validStencilOpValue(fail) || !validStencilOpValue(zfail) || !validStencilOpValue(zpass)) {
            // GL_INVALID_ENUM
            return;
        }

        stencilFail = fail;
        stencilZfail = zfail;
        stencilZpass = zpass;
    }

    public void glColorMask(boolean red, boolean green, boolean blue, boolean alpha) {
        colorMaskR = red;
        colorMaskG = green;
        colorMaskB = blue;
        colorMaskA = alpha;
    }

    private boolean validStencilOpValue(int value) {
        switch (value) {
            case GL11.GL_KEEP, GL11.GL_ZERO, GL11.GL_REPLACE, GL11.GL_INCR,
                    GL14.GL_INCR_WRAP, GL11.GL_DECR, GL14.GL_DECR_WRAP, GL11.GL_INVERT:
                return true;

            default:
                return false;
        }
    }

    //
    // Setters
    //

    private void setEnable(int cap, boolean value) {
        switch (cap) {
            case GL11.GL_STENCIL_TEST:
                enableStencilTest = value;
                break;
            case GL11.GL_ALPHA_TEST:
                enableAlphaTest = value;
                break;
            case GL11.GL_TEXTURE_2D:
                setEnableTexture2D(value);
                break;
            case GL11.GL_BLEND:
                enableBlend = value;
                enableBlendi.clear();
                break;
            case GL11.GL_LIGHTING:
                enableLighting = value;
                break;
            case GL11.GL_SCISSOR_TEST:
                enableScissorTest = value;
                break;
            case GL11.GL_CULL_FACE:
                enableCullFace = value;
                break;
        }
    }

    public void setEnableTexture2D(boolean value, int textureUnit) {
        TextureUnit unit = getTextureUnit(textureUnit);
        if (unit == null) {
            return; // Incorrect textureUnit parameter.
        }

        unit.enableTexture2D = value;
    }

    private void setEnableTexture2D(boolean value) {
        setEnableTexture2D(value, activeTexture);
    }

    //
    // Getters
    //

    public int getBoundTexture(int target) {
        TextureUnit unit = getTextureUnitIfExists(activeTexture);
        if (unit == null) {
            return 0;
        }

        int targetIdx = textureTargetIndex(target);
        if (targetIdx == -1) {
            return 0; // Incorrect target parameter.
        }

        if (unit.textures.length <= targetIdx) {
            return 0;
        }

        return unit.textures[targetIdx];
    }

    public boolean getEnableTexture2D(int textureUnit) {
        TextureUnit unit = getTextureUnitIfExists(textureUnit);
        if (unit == null) {
            return false;
        }

        return unit.enableTexture2D;
    }

    public boolean getEnableTexture2D() {
        return getEnableTexture2D(activeTexture);
    }

    public Float glGetTexEnvf(int coord, int pname) {
        if (coord == GL14.GL_TEXTURE_FILTER_CONTROL && pname == GL14.GL_TEXTURE_LOD_BIAS) {
            TextureUnit unit = getTextureUnit(activeTexture);
            return unit.filterLoDBias;
        }

        // Unhandled parameter.
        return null;
    }

    //
    // Overwrite
    //

    public void overwriteWith(AttribState source, int attribMask) {
        if ((attribMask & GL11.GL_ENABLE_BIT) != 0) {
            overwriteEnableBit(source);
        }

        if ((attribMask & GL11.GL_STENCIL_BUFFER_BIT) != 0) {
            overwriteStencilBit(source);
        }

        if ((attribMask & GL11.GL_TEXTURE_BIT) != 0) {
            overwriteTextureBit(source);
        }

        if ((attribMask & GL11.GL_TRANSFORM_BIT) != 0) {
            matrixMode = source.matrixMode;
        }

        if ((attribMask & GL11.GL_LINE_BIT) != 0) {
            lineWidth = source.lineWidth;
        }

        if ((attribMask & GL11.GL_COLOR_BUFFER_BIT) != 0) {
            overwriteColorBufferBit(source);
        }

        if ((attribMask & GL11.GL_VIEWPORT_BIT) != 0) {
            viewport = source.viewport;
        }

        if ((attribMask & GL11.GL_LIGHTING_BIT) != 0) {
            enableLighting = source.enableLighting;
        }

        if ((attribMask & GL11.GL_SCISSOR_BIT) != 0) {
            enableScissorTest = source.enableScissorTest;
            scissorBox = source.scissorBox;
        }
    }

    private void overwriteEnableBit(AttribState source) {
        enableStencilTest = source.enableStencilTest;
        enableAlphaTest = source.enableAlphaTest;
        enableLighting = source.enableLighting;
        enableScissorTest = source.enableScissorTest;
        enableCullFace = source.enableCullFace;

        enableBlend = source.enableBlend;
        enableBlendi.clear();
        for (Map.Entry<Integer, BlendEnable> entry : source.enableBlendi.entrySet()) {
            BlendEnable enable = new BlendEnable();
            enable.overwriteWith(entry.getValue());
            enableBlendi.put(entry.getKey(), enable);
        }

        overwriteTextureUnits(source, GL11.GL_ENABLE_BIT);
    }

    private void overwriteStencilBit(AttribState source) {
        enableStencilTest = source.enableStencilTest;

        stencilFunc = source.stencilFunc;
        stencilRef = source.stencilRef;
        stencilValueMask = source.stencilValueMask;
        stencilWriteMask = source.stencilWriteMask;
        stencilFail = source.stencilFail;
        stencilZfail = source.stencilZfail;
        stencilZpass = source.stencilZpass;
    }

    private void overwriteTextureBit(AttribState source) {
        activeTexture = source.activeTexture;

        overwriteTextureUnits(source, GL11.GL_TEXTURE_BIT);
    }

    private void overwriteColorBufferBit(AttribState source) {
        enableAlphaTest = source.enableAlphaTest;

        colorMaskR = source.colorMaskR;
        colorMaskG = source.colorMaskG;
        colorMaskB = source.colorMaskB;
        colorMaskA = source.colorMaskA;

        // Blend enable.
        enableBlend = source.enableBlend;
        enableBlendi.clear();
        for (Map.Entry<Integer, BlendEnable> entry : source.enableBlendi.entrySet()) {
            BlendEnable enable = new BlendEnable();
            enable.overwriteWith(entry.getValue());
            enableBlendi.put(entry.getKey(), enable);
        }

        // Blend equation.
        blendEquation.overwriteWith(source.blendEquation);
        blendEquationi.clear();
        for (Map.Entry<Integer, BlendEquation> entry : source.blendEquationi.entrySet()) {
            BlendEquation equation = new BlendEquation();
            equation.overwriteWith(entry.getValue());
            blendEquationi.put(entry.getKey(), equation);
        }

        // Blend function.
        blendFunction.overwriteWith(source.blendFunction);
        blendFunctioni.clear();
        for (Map.Entry<Integer, BlendFunction> entry : source.blendFunctioni.entrySet()) {
            BlendFunction function = new BlendFunction();
            function.overwriteWith(entry.getValue());
            blendFunctioni.put(entry.getKey(), function);
        }
    }

    private void overwriteTextureUnits(AttribState source, int attribMask) {
        resizeTextureUnits(source.textureUnits.length);

        for (int i = 0; i < textureUnits.length; i++) {
            TextureUnit sourceUnit = i < source.textureUnits.length ? source.textureUnits[i] : null;
            textureUnits[i].overwriteWith(sourceUnit, attribMask);
        }
    }

    private TextureUnit getTextureUnit(int textureUnitEnum) {
        int textureUnitIdx = TextureUnitEnum.getIndex(textureUnitEnum);
        if (textureUnitIdx == -1) {
            return null;
        }

        resizeTextureUnits(textureUnitIdx + 1);
        return textureUnits[textureUnitIdx];
    }

    private void resizeTextureUnits(int size) {
        if (textureUnits.length < size) {
            textureUnits = Arrays.copyOf(textureUnits, size);

            for (int i = 0; i < textureUnits.length; i++) {
                if (textureUnits[i] == null) {
                    textureUnits[i] = new TextureUnit();
                }
            }
        }
    }

    private TextureUnit getTextureUnitIfExists(int textureUnitEnum) {
        int textureUnitIdx = TextureUnitEnum.getIndex(textureUnitEnum);
        if (textureUnitIdx == -1) {
            return null;
        }

        if (textureUnits.length <= textureUnitIdx) {
            return null;
        }

        return textureUnits[textureUnitIdx];
    }

    private static int textureKey(int target, int activeTexture) {
        int x = textureTargetIndex(target);
        int y = TextureUnitEnum.getIndex(activeTexture);

        if (x == -1 || y == -1) {
            return -1;
        }

        return x + y * TEXTURE_TARGETS_NUM;
    }

    private static int textureTargetIndex(int target) {
        return switch (target) {
            case GL11.GL_TEXTURE_2D -> 0;
            case GL11.GL_TEXTURE_1D -> 1;
            case GL12.GL_TEXTURE_3D -> 2;
            case GL13.GL_TEXTURE_CUBE_MAP -> 3;
            case GL30.GL_TEXTURE_1D_ARRAY -> 4;
            case GL30.GL_TEXTURE_2D_ARRAY -> 5;
            case GL31.GL_TEXTURE_RECTANGLE -> 6;
            case GL31.GL_TEXTURE_BUFFER -> 7;
            case GL32.GL_TEXTURE_2D_MULTISAMPLE -> 8;
            case GL32.GL_TEXTURE_2D_MULTISAMPLE_ARRAY -> 9;
            case GL40.GL_TEXTURE_CUBE_MAP_ARRAY -> 10;

            default -> -1;
        };
    }

    public static class BlendEnable {
        public boolean enable = false;

        public void overwriteWith(BlendEnable source) {
            this.enable = source.enable;
        }
    }

    public static class BlendFunction {
        public int srcRGB = GL11.GL_ONE;
        public int dstRGB = GL11.GL_ZERO;
        public int srcAlpha = GL11.GL_ONE;
        public int dstAlpha = GL11.GL_ZERO;

        public void overwriteWith(BlendFunction source) {
            this.srcRGB = source.srcRGB;
            this.dstRGB = source.dstRGB;
            this.srcAlpha = source.srcAlpha;
            this.dstAlpha = source.dstAlpha;
        }

        void glBlendFuncSeparate(int sfactorRGB, int dfactorRGB, int sfactorAlpha, int dfactorAlpha) {
            this.srcRGB = sfactorRGB;
            this.dstRGB = dfactorRGB;
            this.srcAlpha = sfactorAlpha;
            this.dstAlpha = dfactorAlpha;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) return true;
            if (!(other instanceof BlendFunction o)) return false;

            return this.srcRGB == o.srcRGB
                    && this.dstRGB == o.dstRGB
                    && this.srcAlpha == o.srcAlpha
                    && this.dstAlpha == o.dstAlpha;
        }
    }

    public static class BlendEquation {
        public int modeRGB = GL14.GL_FUNC_ADD;
        public int modeAlpha = GL14.GL_FUNC_ADD;

        public void overwriteWith(BlendEquation source) {
            this.modeRGB = source.modeRGB;
            this.modeAlpha = source.modeAlpha;
        }

        public void glBlendEquationSeparate(int modeRGB, int modeAlpha) {
            this.modeRGB = modeRGB;
            this.modeAlpha = modeAlpha;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) return true;
            if (!(other instanceof BlendEquation o)) return false;

            return this.modeRGB == o.modeRGB && this.modeAlpha == o.modeAlpha;
        }
    }

    public record Box(int x, int y, int width, int height) {
    }

    public record Snapshot(AttribState state, int attribMask) {
    }

    public static class TextureUnit {
        public boolean enableTexture2D = false;   // GL11.GL_TEXTURE_2D, also GL_ENABLE_BIT
        public int[] textures = new int[0];
        public float filterLoDBias = 0;

        public void overwriteWith(TextureUnit source, int attribMask) {
            if ((attribMask & (GL11.GL_ENABLE_BIT | GL11.GL_TEXTURE_BIT)) != 0) {
                enableTexture2D = source != null ? source.enableTexture2D : false;
            }

            if ((attribMask & GL11.GL_TEXTURE_BIT) != 0) {
                textures = source != null ? Arrays.copyOf(source.textures, source.textures.length) : new int[0];
                filterLoDBias = source != null ? source.filterLoDBias : 0;
            }
        }
    }
}
