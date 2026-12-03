package com.genir.renderer.bridge.context.stall;

import com.genir.renderer.bridge.context.Context;
import com.genir.renderer.bridge.context.ContextManager;
import com.genir.renderer.bridge.interfaces.GLCommand;
import com.genir.renderer.bridge.interfaces.GLGetter;
import com.genir.renderer.debug.Assert;
import org.lwjgl.opengl.GL20;

import java.util.HashMap;
import java.util.Map;

public class ShaderTracker { // Context-shared object.
    private final Map<Integer, Map<String, Integer>> uniformLocations = new HashMap<>();
    private final Map<Integer, Map<Integer, Integer>> programParameters = new HashMap<>();

    // Context-specific state.
    private final Map<Context, Integer> currentPrograms = new HashMap<>();

    synchronized public void invalidateCache(int program) {
        uniformLocations.remove(program);
        programParameters.remove(program);
    }

    synchronized public int getCurrentProgram(Context context) {
        record ShaderTracker$assertCurrentProgram(int expected) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                int actual = org.lwjgl.opengl.GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
                Assert.glValue(expected, actual, this);
            }
        }

        int result = currentPrograms.getOrDefault(context, 0);
        context.exec.execute(new ShaderTracker$assertCurrentProgram(result));
        return result;
    }

    synchronized public void contextDestroyed(Context context) {
        currentPrograms.remove(context);
    }

    //
    // GL CALLS
    //

    synchronized public void glUseProgram(Context context, int program) {
        currentPrograms.put(context, program);
    }

    synchronized public int glGetUniformLocation(int program, CharSequence name) {
        record ShaderTracker$glGetUniformLocation(int program, String name, int expected) implements GLGetter<Integer> {
            @Override
            public Integer call(Context context) {
                return org.lwjgl.opengl.GL20.glGetUniformLocation(program, name);
            }
        }

        record ShaderTracker$assertUniformLocation(int program, String name, int expected) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                // Assert the simulated value reflects the OpenGL state.
                int actual = org.lwjgl.opengl.GL20.glGetUniformLocation(program, name);
                Assert.glValue(expected, actual, this);
            }
        }

        // ShaderTracker object is shared between contexts, therefore
        // it cannot have a static reference to a context.
        final Context context = ContextManager.getThreadContext();

        Map<String, Integer> locations = uniformLocations.computeIfAbsent(program, k ->
                new HashMap<>()
        );

        String nameStr = name.toString();

        Integer expected = locations.get(nameStr);
        if (expected == null) {
            int result = context.exec.get(new ShaderTracker$glGetUniformLocation(program, nameStr, 0));
            locations.put(nameStr, result);
            return result;
        }

        context.exec.execute(new ShaderTracker$assertUniformLocation(program, nameStr, expected));
        return expected;
    }

    synchronized public int glGetProgrami(int program, int pname) {
        record ShaderTracker$glGetProgrami(int program, int pname, int expected) implements GLGetter<Integer> {
            @Override
            public Integer call(Context context) {
                return org.lwjgl.opengl.GL20.glGetProgrami(program, pname);
            }
        }

        record ShaderTracker$assertProgrami(int program, int pname, int expected) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                // Skip the return-value assertion when program == 0 because glGetProgrami
                // can return a stale value from LWJGL's scratch buffer. Still issue the
                // call so OpenGL generates GL_INVALID_VALUE.
                int actual = org.lwjgl.opengl.GL20.glGetProgrami(program, pname);
                if (program != 0) {
                    Assert.glValue(expected, actual, this);
                }
            }
        }

        final Context context = ContextManager.getThreadContext();

        Map<Integer, Integer> parameters = programParameters.computeIfAbsent(program, k ->
                new HashMap<>()
        );

        Integer expected = parameters.get(pname);
        if (expected == null) {
            int result = context.exec.get(new ShaderTracker$glGetProgrami(program, pname, 0));
            parameters.put(pname, result);
            return result;
        }

        context.exec.execute(new ShaderTracker$assertProgrami(program, pname, expected));
        return expected;
    }
}
