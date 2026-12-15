package com.genir.renderer;

public class Noop {
    public static void caller() {
        noop();
        noop(null);
    }

    // invokestatic Method com/genir/renderer/Noop noop ()V
    public static void noop() {
    }

    // aload_0
    // invokestatic Method com/genir/renderer/Noop noop (Ljava/lang/String;)V
    public static void noop(String var0) {
    }

    public static void breakpoint() {
        StackTraceElement[] stackTraceElements = Thread.currentThread().getStackTrace();

        int x = 0;
    }

    public static void breakpoint(Object obj) {
        StackTraceElement[] stackTraceElements = Thread.currentThread().getStackTrace();

        int x = 0;
    }

    public static void breakpoint(Object obj1, Object obj2) {
        StackTraceElement[] stackTraceElements = Thread.currentThread().getStackTrace();

        int x = 0;
    }

    public static void breakpoint(Object obj1, Object obj2, Object obj3) {
        StackTraceElement[] stackTraceElements = Thread.currentThread().getStackTrace();

        int x = 0;
    }
}
