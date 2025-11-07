package me.anchorhelper.gpucpu_util;

import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class Metrics {
    private static final SystemInfo SI = new SystemInfo();
    private static final CentralProcessor PROC = SI.getHardware().getProcessor();
    private static long[] prev = PROC.getSystemCpuLoadTicks();

    private static volatile double cpu = 0.0;
    private static volatile String cpuName = PROC.getProcessorIdentifier().getName();

    private static volatile int gpu = -1;
    private static volatile String gpuName = "N/A";
    private static volatile int gpuTemp = -1;

    private static final ScheduledExecutorService EXEC = Executors.newSingleThreadScheduledExecutor();

    public static void start() {
        GpuUtil.init();
        gpuName = GpuUtil.name();
        EXEC.scheduleAtFixedRate(() -> {
            long[] now = PROC.getSystemCpuLoadTicks();
            cpu = PROC.getSystemCpuLoadBetweenTicks(prev) * 100.0;
            prev = now;
            gpu = GpuUtil.percent();
            gpuTemp = GpuUtil.tempC();
        }, 0, 500, TimeUnit.MILLISECONDS);
    }

    public static double cpu() { return Math.max(0.0, Math.min(100.0, cpu)); }
    public static String cpuName() { return cpuName; }
    public static int gpu() { return gpu; }
    public static String gpuName() { return gpuName; }
    public static int gpuTemp() { return gpuTemp; }
}
