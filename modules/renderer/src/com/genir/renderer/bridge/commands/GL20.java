package com.genir.renderer.bridge.commands;

import com.genir.renderer.bridge.context.Context;
import com.genir.renderer.bridge.context.ContextManager;
import com.genir.renderer.bridge.interfaces.GLCommand;
import com.genir.renderer.bridge.interfaces.GLGetter;
import com.genir.renderer.bridge.pool.BufferPool;
import com.genir.renderer.bridge.pool.BufferSnapshot;

import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;

public class GL20 {
    public static void glAttachShader(int program, int shader) {
        record glAttachShader(int program, int shader) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL20.glAttachShader(program, shader);
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.shaderTracker.invalidateCache(program);
        context.exec.execute(new glAttachShader(program, shader));
    }

    public static void glCompileShader(int shader) {
        record glCompileShader(int shader) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL20.glCompileShader(shader);
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.exec.execute(new glCompileShader(shader));
    }

    public static int glCreateProgram() {
        record glCreateProgram() implements GLGetter<Integer> {
            @Override
            public Integer call(Context context) {
                return org.lwjgl.opengl.GL20.glCreateProgram();
            }
        }

        final Context context = ContextManager.getThreadContext();
        int createdProgram = context.exec.get(new glCreateProgram());
        context.shaderTracker.invalidateCache(createdProgram);
        return createdProgram;
    }

    public static int glCreateShader(int type) {
        record glCreateShader(int type) implements GLGetter<Integer> {
            @Override
            public Integer call(Context context) {
                return org.lwjgl.opengl.GL20.glCreateShader(type);
            }
        }

        final Context context = ContextManager.getThreadContext();
        return context.exec.get(new glCreateShader(type));
    }

    public static void glDeleteProgram(int program) {
        record glDeleteProgram(int program) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL20.glDeleteProgram(program);
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.shaderTracker.glDeleteProgram(program);
        context.exec.execute(new glDeleteProgram(program));
    }

    public static void glDeleteShader(int shader) {
        record glDeleteShader(int shader) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL20.glDeleteShader(shader);
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.exec.execute(new glDeleteShader(shader));
    }

    public static void glGetAttachedShaders(int program, IntBuffer count, IntBuffer shaders) {
        record glGetAttachedShaders(int program, IntBuffer count, IntBuffer shaders) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL20.glGetAttachedShaders(program, count, shaders);
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.exec.wait(new glGetAttachedShaders(program, count, shaders));
    }

    public static void glGetProgramInfoLog(int program, IntBuffer length, ByteBuffer infoLog) {
        record glGetProgramInfoLog(int program, IntBuffer length, ByteBuffer infoLog) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL20.glGetProgramInfoLog(program, length, infoLog);
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.exec.wait(new glGetProgramInfoLog(program, length, infoLog));
    }

    public static String glGetProgramInfoLog(int program, int maxLength) {
        record glGetProgramInfoLog(int program, int maxLength) implements GLGetter<String> {
            @Override
            public String call(Context context) {
                return org.lwjgl.opengl.GL20.glGetProgramInfoLog(program, maxLength);
            }
        }

        final Context context = ContextManager.getThreadContext();
        return context.exec.get(new glGetProgramInfoLog(program, maxLength));
    }

    public static void glGetShaderInfoLog(int shader, IntBuffer length, ByteBuffer infoLog) {
        record glGetShaderInfoLog(int shader, IntBuffer length, ByteBuffer infoLog) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL20.glGetShaderInfoLog(shader, length, infoLog);
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.exec.wait(new glGetShaderInfoLog(shader, length, infoLog));
    }

    public static String glGetShaderInfoLog(int shader, int maxLength) {
        record glGetShaderInfoLog(int shader, int maxLength) implements GLGetter<String> {
            @Override
            public String call(Context context) {
                return org.lwjgl.opengl.GL20.glGetShaderInfoLog(shader, maxLength);
            }
        }

        final Context context = ContextManager.getThreadContext();
        return context.exec.get(new glGetShaderInfoLog(shader, maxLength));
    }

    public static int glGetShaderi(int shader, int pname) {
        record glGetShaderi(int shader, int pname) implements GLGetter<Integer> {
            @Override
            public Integer call(Context context) {
                return org.lwjgl.opengl.GL20.glGetShaderi(shader, pname);
            }
        }

        final Context context = ContextManager.getThreadContext();
        return context.exec.get(new glGetShaderi(shader, pname));
    }

    public static int glGetUniformLocation(int program, CharSequence name) {
        final Context context = ContextManager.getThreadContext();
        return context.shaderTracker.glGetUniformLocation(program, name);
    }

    public static int glGetProgrami(int program, int pname) {
        final Context context = ContextManager.getThreadContext();
        return context.shaderTracker.glGetProgrami(program, pname);
    }

    public static void glLinkProgram(int program) {
        record glLinkProgram(int program) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL20.glLinkProgram(program);
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.shaderTracker.invalidateCache(program);
        context.exec.execute(new glLinkProgram(program));
    }

    public static void glShaderSource(int shader, CharSequence string) {
        record glShaderSource(int shader, CharSequence string) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL20.glShaderSource(shader, string);
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.exec.execute(new glShaderSource(shader, string.toString()));
    }

    public static void glUniform1f(int location, float v0) {
        record glUniform1f(int location, float v0) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL20.glUniform1f(location, v0);
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.exec.execute(new glUniform1f(location, v0));
    }

    public static void glUniform1i(int location, int v0) {
        record glUniform1i(int location, int v0) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL20.glUniform1i(location, v0);
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.exec.execute(new glUniform1i(location, v0));
    }

    public static void glUniform1(int location, FloatBuffer values) {
        record glUniform1(int location, BufferSnapshot values) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL20.glUniform1(location, values.asFloatBuffer());
                values.release();
            }
        }

        final Context context = ContextManager.getThreadContext();
        final BufferSnapshot snapshot = BufferPool.bufferPool.snapshot(values);
        context.exec.execute(new glUniform1(location, snapshot));
    }

    public static void glUniform2f(int location, float v0, float v1) {
        record glUniform2f(int location, float v0, float v1) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL20.glUniform2f(location, v0, v1);
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.exec.execute(new glUniform2f(location, v0, v1));
    }

    public static void glUniform2i(int location, int v0, int v1) {
        record glUniform2i(int location, int v0, int v1) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL20.glUniform2i(location, v0, v1);
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.exec.execute(new glUniform2i(location, v0, v1));
    }

    public static void glUniform2(int location, FloatBuffer values) {
        record glUniform2(int location, BufferSnapshot values) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL20.glUniform2(location, values.asFloatBuffer());
                values.release();
            }
        }

        final Context context = ContextManager.getThreadContext();
        final BufferSnapshot snapshot = BufferPool.bufferPool.snapshot(values);
        context.exec.execute(new glUniform2(location, snapshot));
    }

    public static void glUniform3f(int location, float v0, float v1, float v2) {
        record glUniform3f(int location, float v0, float v1, float v2) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL20.glUniform3f(location, v0, v1, v2);
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.exec.execute(new glUniform3f(location, v0, v1, v2));
    }

    public static void glUniform3i(int location, int v0, int v1, int v2) {
        record glUniform3i(int location, int v0, int v1, int v2) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL20.glUniform3i(location, v0, v1, v2);
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.exec.execute(new glUniform3i(location, v0, v1, v2));
    }

    public static void glUniform3(int location, FloatBuffer values) {
        record glUniform3(int location, BufferSnapshot values) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL20.glUniform3(location, values.asFloatBuffer());
                values.release();
            }
        }

        final Context context = ContextManager.getThreadContext();
        final BufferSnapshot snapshot = BufferPool.bufferPool.snapshot(values);
        context.exec.execute(new glUniform3(location, snapshot));
    }

    public static void glUniform4f(int location, float v0, float v1, float v2, float v3) {
        record glUniform4f(int location, float v0, float v1, float v2, float v3) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL20.glUniform4f(location, v0, v1, v2, v3);
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.exec.execute(new glUniform4f(location, v0, v1, v2, v3));
    }

    public static void glUniform4i(int location, int v0, int v1, int v2, int v3) {
        record glUniform4i(int location, int v0, int v1, int v2, int v3) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL20.glUniform4i(location, v0, v1, v2, v3);
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.exec.execute(new glUniform4i(location, v0, v1, v2, v3));
    }

    public static void glUniform4(int location, FloatBuffer values) {
        record glUniform4(int location, BufferSnapshot values) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL20.glUniform4(location, values.asFloatBuffer());
                values.release();
            }
        }

        final Context context = ContextManager.getThreadContext();
        final BufferSnapshot snapshot = BufferPool.bufferPool.snapshot(values);
        context.exec.execute(new glUniform4(location, snapshot));
    }

    public static void glUseProgram(int program) {
        record glUseProgram(int program) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                // On NVIDIA GPUs, keeping the interceptor's client arrays across glUseProgram
                // can cause textured entities to render as solid colors.
                context.vertexInterceptor.yieldClientState();

                if (program != 0) {
                    // Performing model view transformation on
                    // CPU may interfere with the shader program.
                    context.matrixManager.setCPUMode(false);
                }

                org.lwjgl.opengl.GL20.glUseProgram(program);

                if (program == 0) {
                    context.matrixManager.setCPUMode(true);
                }
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.shaderTracker.glUseProgram(context, program);
        context.exec.execute(new glUseProgram(program));
    }

    public static void glValidateProgram(int program) {
        record glValidateProgram(int program) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL20.glValidateProgram(program);
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.exec.execute(new glValidateProgram(program));
    }

    public static void glDetachShader(int program, int shader) {
        record glDetachShader(int program, int shader) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL20.glDetachShader(program, shader);
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.shaderTracker.invalidateCache(program);
        context.exec.execute(new glDetachShader(program, shader));
    }

    public static void glDisableVertexAttribArray(int index) {
        record glDisableVertexAttribArray(int index) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL20.glDisableVertexAttribArray(index);
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.exec.execute(new glDisableVertexAttribArray(index));
    }

    public static void glEnableVertexAttribArray(int index) {
        record glEnableVertexAttribArray(int index) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL20.glEnableVertexAttribArray(index);
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.exec.execute(new glEnableVertexAttribArray(index));
    }

    public static void glUniformMatrix4(int location, boolean transpose, FloatBuffer matrices) {
        record glUniformMatrix4(int location, boolean transpose, BufferSnapshot matrices) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL20.glUniformMatrix4(location, transpose, matrices.asFloatBuffer());
                matrices.release();
            }
        }

        final Context context = ContextManager.getThreadContext();
        final BufferSnapshot snapshot = BufferPool.bufferPool.snapshot(matrices);
        context.exec.execute(new glUniformMatrix4(location, transpose, snapshot));
    }

    public static void glUniformMatrix3(int location, boolean transpose, FloatBuffer matrices) {
        record glUniformMatrix3(int location, boolean transpose, BufferSnapshot matrices) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL20.glUniformMatrix3(location, transpose, matrices.asFloatBuffer());
                matrices.release();
            }
        }

        final Context context = ContextManager.getThreadContext();
        final BufferSnapshot snapshot = BufferPool.bufferPool.snapshot(matrices);
        context.exec.execute(new glUniformMatrix3(location, transpose, snapshot));
    }

    public static void glVertexAttribPointer(int index, int size, int type, boolean normalized, int stride, long buffer_buffer_offset) {
        record glVertexAttribPointer(int index, int size, int type, boolean normalized, int stride, long buffer_buffer_offset) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL20.glVertexAttribPointer(index, size, type, normalized, stride, buffer_buffer_offset);
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.exec.execute(new glVertexAttribPointer(index, size, type, normalized, stride, buffer_buffer_offset));
    }

    public static void glDrawBuffers(IntBuffer buffers) {
        record glDrawBuffers(BufferSnapshot buffers) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL20.glDrawBuffers(buffers.asIntBuffer());
                buffers.release();
            }
        }

        final Context context = ContextManager.getThreadContext();
        final BufferSnapshot snapshot = BufferPool.bufferPool.snapshot(buffers);
        context.exec.execute(new glDrawBuffers(snapshot));
    }

    public static void glDrawBuffers(int buffer) {
        record glDrawBuffers(int buffer) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL20.glDrawBuffers(buffer);
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.exec.execute(new glDrawBuffers(buffer));
    }

    public static int glGetAttribLocation(int program, CharSequence name) {
        record glGetAttribLocation(int program, CharSequence name) implements GLGetter<Integer> {
            @Override
            public Integer call(Context context) {
                return org.lwjgl.opengl.GL20.glGetAttribLocation(program, name);
            }
        }

        final Context context = ContextManager.getThreadContext();
        return context.exec.get(new glGetAttribLocation(program, name));
    }

    public static boolean glIsProgram(int program) {
        final Context context = ContextManager.getThreadContext();
        return context.shaderTracker.glIsProgram(program);
    }

    public static String glGetActiveUniform(int program, int index, int maxLength, IntBuffer sizeType) {
        record glGetActiveUniform(int program, int index, int maxLength, IntBuffer sizeType) implements GLGetter<String> {
            @Override
            public String call(Context context) {
                return org.lwjgl.opengl.GL20.glGetActiveUniform(program, index, maxLength, sizeType);
            }
        }

        final Context context = ContextManager.getThreadContext();
        return context.exec.get(new glGetActiveUniform(program, index, maxLength, sizeType));
    }

    public static String glGetActiveAttrib(int program, int index, int maxLength, IntBuffer sizeType) {
        record glGetActiveAttrib(int program, int index, int maxLength, IntBuffer sizeType) implements GLGetter<String> {
            @Override
            public String call(Context context) {
                return org.lwjgl.opengl.GL20.glGetActiveAttrib(program, index, maxLength, sizeType);
            }
        }

        final Context context = ContextManager.getThreadContext();
        return context.exec.get(new glGetActiveAttrib(program, index, maxLength, sizeType));
    }

    public static void glBindAttribLocation(int program, int index, CharSequence name) {
        record glBindAttribLocation(int program, int index, CharSequence name) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                org.lwjgl.opengl.GL20.glBindAttribLocation(program, index, name);
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.exec.execute(new glBindAttribLocation(program, index, name.toString()));
    }

    public static void glGetVertexAttribPointer(int index, int pname, ByteBuffer pointer) {
        record glGetVertexAttribPointer(int index, int pname, ByteBuffer pointer) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                context.vertexInterceptor.yieldClientState();
                org.lwjgl.opengl.GL20.glGetVertexAttribPointer(index, pname, pointer);
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.exec.wait(new glGetVertexAttribPointer(index, pname, pointer));
    }

    public static void glGetVertexAttrib(int index, int pname, IntBuffer params) {
        record glGetVertexAttrib(int index, int pname, IntBuffer params) implements GLCommand {
            @Override
            public void run(Context context, float[] args, int argsOffset) {
                context.vertexInterceptor.yieldClientState();
                org.lwjgl.opengl.GL20.glGetVertexAttrib(index, pname, params);
            }
        }

        final Context context = ContextManager.getThreadContext();
        context.exec.wait(new glGetVertexAttrib(index, pname, params));
    }
}
