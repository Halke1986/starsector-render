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
    private final Map<Integer, ProgramData> programData = new HashMap<>();
    private final Set<Integer> programsToBeDeleted = new HashSet<>();

    // Context-specific state.
    private final Map<Context, Integer> currentPrograms = new HashMap<>();

    synchronized public void invalidateCache(int program) {
        programData.remove(program);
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

    synchronized public void glUseProgram(Context context, int program) {
        Integer previous = program == 0
                ? currentPrograms.remove(context)
                : currentPrograms.put(context, program);

        // Assume glUseProgram succeeds. A failed bind can leave the tracker with the
        // wrong current program and cause it to report a pending deletion too early.
        if (previous != null && previous != program && programsToBeDeleted.contains(previous) && !isCurrent(previous)) {
            invalidateCache(previous);
            programsToBeDeleted.remove(previous);
        }
    }

    synchronized public void glDeleteProgram(int program) {
        if (program == 0) {
            return;
        }

        // Program bound. Flag it for deletion.
        if (isCurrent(program)) {
            programsToBeDeleted.add(program);
            return;
        }

        // Delete the program.
        invalidateCache(program);
        programsToBeDeleted.remove(program);
    }

    synchronized public boolean glIsProgram(int program) {
        record ShaderTracker$glIsProgram(int program) implements GLGetter<Boolean> {
            @Override
            public Boolean call(Context context) {
                return org.lwjgl.opengl.GL20.glIsProgram(program);
            }
        }

        record ShaderTracker$assertIsProgram(int program, boolean expected) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                boolean actual = org.lwjgl.opengl.GL20.glIsProgram(program);
                Assert.glValue(expected, actual, this);
            }
        }

        final Context context = ContextManager.getThreadContext();

        ProgramData data = getProgramData(program);
        Boolean expected = data.isProgram;

        if (expected == null) {
            boolean result = context.exec.get(new ShaderTracker$glIsProgram(program));
            data.isProgram = result;
            return result;
        }

        context.exec.execute(new ShaderTracker$assertIsProgram(program, expected));
        return expected;
    }

    synchronized public int glGetUniformLocation(int program, CharSequence name) {
        record ShaderTracker$glGetUniformLocation(int program, String name) implements GLGetter<Integer> {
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

        String nameStr = name.toString();

        ProgramData data = getProgramData(program);
        Integer expected = data.uniformLocations.get(nameStr);

        if (expected == null) {
            int result = context.exec.get(new ShaderTracker$glGetUniformLocation(program, nameStr));
            data.uniformLocations.put(nameStr, result);
            return result;
        }

        context.exec.execute(new ShaderTracker$assertUniformLocation(program, nameStr, expected));
        return expected;
    }

    synchronized public int glGetProgrami(int program, int pname) {
        record ShaderTracker$glGetProgrami(int program, int pname) implements GLGetter<Integer> {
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

        ProgramData data = getProgramData(program);
        Integer expected = data.programParameters.get(pname);

        if (expected == null) {
            int result = context.exec.get(new ShaderTracker$glGetProgrami(program, pname));
            data.programParameters.put(pname, result);
            return result;
        }

        context.exec.execute(new ShaderTracker$assertProgrami(program, pname, expected));
        return expected;
    }

    private boolean isCurrent(int program) {
        for (Map.Entry<Context, Integer> entry : currentPrograms.entrySet()) {
            if (entry.getValue() == program) {
                return true;
            }
        }

        return false;
    }

    private ProgramData getProgramData(int program) {
        return programData.computeIfAbsent(program, k ->
                new ProgramData()
        );
    }

    private static class ProgramData {
        Boolean isProgram = null;
        Map<String, Integer> uniformLocations = new HashMap<>();
        Map<Integer, Integer> programParameters = new HashMap<>();
    }
}
