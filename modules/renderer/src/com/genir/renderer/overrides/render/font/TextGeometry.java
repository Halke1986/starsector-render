package com.genir.renderer.overrides.render.font;

import com.genir.renderer.bridge.interfaces.Releasable;
import com.genir.renderer.bridge.pool.ArrayPool;

public record TextGeometry(
        int glyphsNum,
        float[] vertices,

        float quadX,
        float quadY,
        float quadWidth,
        float quadHeight
) implements Releasable {
    @Override
    public void release() {
        ArrayPool.arrayPool.put(vertices);
    }
}
