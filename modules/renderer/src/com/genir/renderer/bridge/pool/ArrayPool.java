package com.genir.renderer.bridge.pool;

public class ArrayPool extends IndexedPool {
    public static ArrayPool arrayPool = new ArrayPool();

    public ArrayPool() {
        super(float[].class);
    }

    @Override
    public float[] get(int size) {
        return (float[]) super.get(size);
    }

    public void put(float[] arr) {
        super.put(arr.length, arr);
    }

    @Override
    protected Object newElem(int n2size) {
        return new float[n2size];
    }
}
