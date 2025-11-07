package me.anchorhelper.gpucpu_util;

import com.sun.jna.NativeLibrary;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.ptr.PointerByReference;

public class GpuUtil {
    private static boolean available;
    private static Pointer device;
    private static String name = "N/A";

    public static void init() {
        try {
            NativeLibrary.getInstance("nvml");
            if (Nvml.INSTANCE.nvmlInit_v2() != 0) return;
            PointerByReference ref = new PointerByReference();
            if (Nvml.INSTANCE.nvmlDeviceGetHandleByIndex_v2(0, ref) != 0) return;
            device = ref.getValue();
            byte[] buf = new byte[96];
            if (Nvml.INSTANCE.nvmlDeviceGetName(device, buf, buf.length) == 0) {
                int len = 0; while (len < buf.length && buf[len] != 0) len++;
                name = new String(buf, 0, len);
            }
            available = true;
        } catch (Throwable ignored) { }
    }

    public static int percent() {
        if (!available || device == null) return -1;
        Nvml.Utilization u = new Nvml.Utilization();
        int rc = Nvml.INSTANCE.nvmlDeviceGetUtilizationRates(device, u);
        if (rc != 0) return -1;
        if (u.gpu < 0) return 0;
        if (u.gpu > 100) return 100;
        return u.gpu;
    }

    public static int tempC() {
        if (!available || device == null) return -1;
        IntByReference t = new IntByReference();
        int rc = Nvml.INSTANCE.nvmlDeviceGetTemperature(device, 0, t);
        if (rc != 0) return -1;
        return t.getValue();
    }

    public static String name() { return name; }

    public static void shutdown() {
        try { Nvml.INSTANCE.nvmlShutdown(); } catch (Throwable ignored) { }
    }
}
