package com.genir.renderer.overrides.render.font;

import com.genir.renderer.bridge.interfaces.Releasable;

import java.util.HashMap;
import java.util.Map;

/**
 * Caches text geometry, evicting entries not accessed between update calls.
 */
public class Cache {
    private final Map<TextParams, Entry> cache = new HashMap<>();
    private long frameID = 0;

    public Entry findEntry(TextParams params) {
        Entry entry = findEntryInternal(params);
        entry.lastUsedFrameID = frameID;

        return entry;
    }

    private Entry findEntryInternal(TextParams params) {
        Entry mapEntry = cache.get(params);
        if (mapEntry != null) {
            return mapEntry;
        }

        // Create a new entry.
        Entry newEntry = new Entry();
        newEntry.params = params.clone();
        cache.put(newEntry.params, newEntry);

        return newEntry;
    }

    // Drop entries not used in this frame.
    public void update() {
        var iterator = cache.entrySet().iterator();
        while (iterator.hasNext()) {
            var entry = iterator.next().getValue();

            if (entry.lastUsedFrameID < frameID) {
                entry.release();
                iterator.remove();
            }
        }

        frameID++;
    }

    public static class Entry implements Releasable {
        TextParams params = null;
        TextGeometry geometry = null;

        long lastUsedFrameID = 0;

        @Override
        public void release() {
            if (geometry != null) {
                geometry.release();
            }
        }
    }
}
