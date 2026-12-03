package com.genir.renderer.bridge.context.stall;

import com.genir.renderer.bridge.context.Context;
import com.genir.renderer.bridge.context.ContextManager;
import com.genir.renderer.bridge.interfaces.GLCommand;
import com.genir.renderer.bridge.interfaces.GLGetter;
import com.genir.renderer.debug.Assert;
import org.lwjgl.opengl.GL20;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class ShaderTracker { // Context-shared object.
    private final Set<Integer> programs = new HashSet<>();
    private final Set<Integer> programsToBeDeleted = new HashSet<>();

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
        glUseProgram(context, 0);
    }

    //
    // GL CALLS
    //

    synchronized public void glCreateProgram(int createdProgram) {
        // GL20.glCreateProgram may return 0 if an error occurs
        // when creating the program object.
        if (createdProgram == 0) {
            return;
        }

        boolean created = programs.add(createdProgram);
        Assert.invariant(created);
    }


    synchronized public void glUseProgram(Context context, int program) {
        if (program != 0) {
            Assert.invariant(programs.contains(program));
        }

        Integer previous = program == 0
                ? currentPrograms.remove(context)
                : currentPrograms.put(context, program);

        // Assume glUseProgram succeeds. A failed bind can leave the tracker with the
        // wrong current program and cause it to report a pending deletion too early.
        if (previous != null && previous != program && programsToBeDeleted.contains(previous) && !isCurrent(previous)) {
            programs.remove(previous);
            programsToBeDeleted.remove(previous);
        }
    }

    synchronized public void glDeleteProgram(int program) {
        if (program == 0) {
            return;
        }

        // Program already deleted (or never created).
        if (!programs.contains(program)) {
            Assert.invariant(!programsToBeDeleted.contains(program));
            Assert.invariant(!isCurrent(program));
            return;
        }

        // Program bound. Flag it for deletion.
        if (isCurrent(program)) {
            programsToBeDeleted.add(program);
            return;
        }

        // Delete the program.
        programs.remove(program);
        programsToBeDeleted.remove(program);
    }

    synchronized public boolean glIsProgram(int program) {
        record ShaderTracker$assertIsProgram(int program, boolean expected) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                boolean actual = org.lwjgl.opengl.GL20.glIsProgram(program);
                Assert.glValue(expected, actual, this);
            }
        }

        final Context context = ContextManager.getThreadContext();
        boolean isProgram = programs.contains(program);
        context.exec.execute(new ShaderTracker$assertIsProgram(program, isProgram));
        return isProgram;
    }

    private boolean isCurrent(int program) {
        for (Map.Entry<Context, Integer> entry : currentPrograms.entrySet()) {
            if (entry.getValue() == program) {
                return true;
            }
        }

        return false;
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
                // can return a stale value from LWJGL's scratch buffer if the call to
                // OpenGL generates GL_INVALID_VALUE.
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
