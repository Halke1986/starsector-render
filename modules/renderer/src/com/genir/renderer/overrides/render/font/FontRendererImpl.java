package com.genir.renderer.overrides.render.font;

import com.fs.graphics.font.Font;
import com.genir.renderer.bridge.context.Context;
import com.genir.renderer.bridge.context.ContextManager;
import com.genir.renderer.bridge.context.Matrix;
import com.genir.renderer.bridge.context.VertexInterceptor;
import com.genir.renderer.bridge.interfaces.GLCommand;
import com.genir.renderer.overrides.render.Clip;
import org.lwjgl.opengl.GL11;

import java.awt.*;

public class FontRendererImpl {
    private final GeometryBuilder builder = new GeometryBuilder();
    private final Cache cache = new Cache();

    // Allocation avoidance.
    private final TextParams key = new TextParams();
    private final Matrix model = new Matrix();

    public void renderFont(
            Font font,
            String text,
            float textSize,
            int renderPassCount,
            boolean enableWordWrap,

            Color color,
            float colorAlpha,

            boolean applyHighlight,
            int highlightStart,
            int highlightEnd,
            Color highlightColor,
            float highlightColorAlpha,

            int outlineSize,
            float outlineExpansion
    ) {
        final Context context = ContextManager.getThreadContext();

        key.font = font;
        key.text = text;
        key.textSize = textSize;
        key.renderPasses = renderPassCount;
        key.enableWordWrap = enableWordWrap;
        key.outlineSize = outlineSize;
        key.outlineExpansion = outlineExpansion;

        if (applyHighlight) {
            key.red = color.getRed() / 255f;
            key.green = color.getGreen() / 255f;
            key.blue = color.getBlue() / 255f;
            key.alpha = colorAlpha;

            key.applyHighlight = true;
            key.highlightStart = highlightStart;
            key.highlightEnd = highlightEnd;

            key.highlightRed = highlightColor.getRed() / 255f;
            key.highlightGreen = highlightColor.getGreen() / 255f;
            key.highlightBlue = highlightColor.getBlue() / 255f;
            key.highlightAlpha = highlightColorAlpha;
        } else {
            key.red = context.colorTracker.r;
            key.green = context.colorTracker.g;
            key.blue = context.colorTracker.b;
            key.alpha = context.colorTracker.a;

            key.applyHighlight = false;
            key.highlightStart = 0;
            key.highlightRed = 0;

            key.highlightEnd = 0;
            key.highlightGreen = 0;
            key.highlightBlue = 0;
            key.highlightAlpha = 0;
        }

        renderGlyphs(key);
    }

    private void renderGlyphs(TextParams params) {
        final Context context = ContextManager.getThreadContext();
        Cache.Entry entry = cache.findEntry(params);
        if (entry == null) {
            entry = cache.addEntry(params, builder.buildText(params));
        }

        TextGeometry geometry = entry.geometry;

        model.set(context.matrixTracker.getModelView());
        model.glTranslatef(geometry.quadX(), geometry.quadY(), 0);
        model.glScalef(geometry.quadWidth(), geometry.quadHeight(), 0);

        if (!Clip.rectangleTest(model, context.matrixTracker.getProjection())) {
            return;
        }

        entry.lock.incrementAndGet();
        context.exec.execute(new FontRendererImpl$render(entry));
    }

    public void update() {
        cache.update();
    }

    private record FontRendererImpl$render(Cache.Entry entry) implements GLCommand {
        @Override
        public void run(Context context, float[] args, int argsOffset) {
            boolean prevMatrixCPUMode = context.matrixManager.setCPUMode(false);

            context.attribManager.applyDrawAttribs();

            TextGeometry geometry = entry.geometry;
            int flags = VertexInterceptor.VERTEX_FLAG | VertexInterceptor.COLOR_FLAG | VertexInterceptor.TEX0_FLAG;
            context.vertexInterceptor.drawExternalArray(GL11.GL_QUADS, geometry.vertices(), geometry.glyphsNum() * 4, flags);

            context.matrixManager.setCPUMode(prevMatrixCPUMode);

            entry.lock.decrementAndGet();
        }
    }
}
