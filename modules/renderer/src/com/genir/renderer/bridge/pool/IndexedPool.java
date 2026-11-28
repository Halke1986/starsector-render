package com.genir.renderer.bridge.pool;

public class IndexedPool {
    private final Pool[] pools = new Pool[32];

    public IndexedPool(Class<?> type) {
        for (int i = 0; i < pools.length; i++) {
            pools[i] = new Pool(type);
        }
    }

    protected Object get(int size) {
        Object obj = pools[poolIdx(size)].get();
        if (obj != null) {
            return obj;
        }

        return newElem(1 << poolIdx(size));
    }

    protected void put(int size, Object obj) {
        pools[poolIdx(size)].put(obj);
    }

    protected int poolIdx(int x) {
        if (x <= 0) {
            return 0;
        }

        return 32 - Integer.numberOfLeadingZeros(x - 1);
    }

    protected Object newElem(int n2size) {
        return null;
    }
}