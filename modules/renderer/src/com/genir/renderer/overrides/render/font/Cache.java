package com.genir.renderer.overrides.render.font;

import com.genir.renderer.bridge.interfaces.Releasable;
import com.genir.renderer.debug.Assert;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Caches text geometry, evicting entries not accessed between update calls.
 */
public class Cache {
    private final Map<TextParams, Entry> cache = new HashMap<>();
    private long frameID = 0;

    public Entry findEntry(TextParams params) {
        Entry entry = cache.get(params);
        if (entry == null) {
            return null;
        }

        entry.lastUsedFrameID = frameID;
        return entry;
    }

    public Entry addEntry(TextParams params, TextGeometry geometry) {
        Entry entry = new Entry(geometry);
        Entry prevEntry = cache.put(params.clone(), entry);
        Assert.invariant(prevEntry == null);

        entry.lastUsedFrameID = frameID;
        return entry;
    }

    // Drop entries not used in this frame.
    public void update() {
        var iterator = cache.entrySet().iterator();
        while (iterator.hasNext()) {
            var mapEntry = iterator.next();
            Entry entry = mapEntry.getValue();

            if (entry.lastUsedFrameID < frameID && entry.lock.get() == 0) {
                entry.release();
                iterator.remove();
            }
        }

        frameID++;
    }

    public static class Entry implements Releasable {
        final TextGeometry geometry;

        long lastUsedFrameID = 0;
        final AtomicInteger lock = new AtomicInteger();

        Entry(TextGeometry geometry) {
            this.geometry = geometry;
        }

        @Override
        public void release() {
            geometry.release();
        }
    }
}
