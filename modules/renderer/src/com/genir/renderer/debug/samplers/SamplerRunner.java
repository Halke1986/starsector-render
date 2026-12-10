package com.genir.renderer.debug.samplers;

import com.genir.renderer.async.AsyncException;
import com.genir.renderer.async.ExecutorFactory;

import java.io.File;
import java.util.concurrent.ExecutorService;

public class SamplerRunner {
    private static final boolean ACTIVE = false;

    public static final SamplerRunner samplerRunner = new SamplerRunner();
    private final AsyncException asyncException = new AsyncException();

    public void start() {
        if (!ACTIVE) {
            return;
        }

        long unixTimestamp = System.currentTimeMillis() / 1000L;
        String profileDir = "profiles-" + unixTimestamp;
        String histogramDir = profileDir + "/histograms";
        String leakDir = profileDir + "/leaks";

        new File(histogramDir).mkdirs();
        new File(leakDir).mkdirs();

        ExecutorService exec = ExecutorFactory.newExecutorSingleThread("FR-Debug-Sampler", asyncException);

        exec.execute(() -> {
            while (true) {
                //profiler.startProfiler(profileDir + "/");

                try {
                    ClassHistogramSampler.takeHistogram(histogramDir + "/");
                    MemoryLeakSampler.startSampler(leakDir + "/");

                    Thread.sleep(60 * 1000);
                } catch (Throwable t) {
                    //profiler.stopProfiler();
                    asyncException.compareAndSet(null, t);

                    return;
                } finally {
                    MemoryLeakSampler.stopSampler(leakDir + "/");
                }

                //profiler.stopProfiler();
            }
        });
    }

    public void update() {
        if (!ACTIVE) {
            return;
        }

        Throwable t = asyncException.get();
        if (t != null) {
            if (t instanceof RuntimeException e) {
                throw e;
            } else {
                throw new RuntimeException(t);
            }
        }
    }
}
