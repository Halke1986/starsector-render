package com.genir.renderer.bridge.pool;

import com.genir.renderer.debug.Assert;

import java.util.Arrays;

public class Pool {
    private int size = 0;
    private Object[] pool = new Object[1];
    private final Class<?> type;

    public Pool(Class<?> type) {
        this.type = type;
    }

    public synchronized Object get() {
        if (size == 0) {
            return null;
        }

        size--;
        Object result = pool[size];
        pool[size] = null;

        return result;
    }

    public synchronized void put(Object obj) {
        Assert.invariant(obj.getClass() == type);

        if (size >= pool.length) {
            pool = Arrays.copyOf(pool, pool.length * 2);
        }

        pool[size] = obj;
        size++;
    }
}