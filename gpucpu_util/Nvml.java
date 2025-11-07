package me.anchorhelper.gpucpu_util;

import com.sun.jna.*;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.ptr.PointerByReference;
import java.util.Arrays;
import java.util.List;

interface Nvml extends Library {
    Nvml INSTANCE = Native.load("nvml", Nvml.class);
    int nvmlInit_v2();
    int nvmlShutdown();
    int nvmlDeviceGetCount_v2(IntByReference count);
    int nvmlDeviceGetHandleByIndex_v2(int index, PointerByReference device);
    int nvmlDeviceGetUtilizationRates(Pointer device, Utilization rates);
    int nvmlDeviceGetName(Pointer device, byte[] name, int length);
    int nvmlDeviceGetTemperature(Pointer device, int sensorType, IntByReference temp);
    class Utilization extends Structure {
        public int gpu;
        public int memory;
        @Override protected List<String> getFieldOrder() { return Arrays.asList("gpu","memory"); }
    }
}
