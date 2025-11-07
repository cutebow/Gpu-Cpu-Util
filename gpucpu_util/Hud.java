package me.anchorhelper.gpucpu_util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;

public class Hud {
    private static final int GPU_LIGHT = 0x86EFAC;
    private static final int GPU_DARK = 0x16A34A;
    private static final int CPU_RED = 0xEF4444;
    private static final int CPU_ORANGE = 0xF59E0B;
    private static final int FPS_YELLOW = 0xFFCC00;
    private static final int FPS_GOLD = 0xFFD700;
    private static final long WAVE_PERIOD_MS = 4000;
    private static final double PHASE_STEP = Math.PI / 10.0;

    public static void draw(DrawContext context) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.options.hudHidden) return;

        TextRenderer tr = mc.textRenderer;
        double s = Config.INSTANCE.scale;

        String fpsText = Config.INSTANCE.showFps ? ("FPS: " + mc.getCurrentFps()) : null;

        String cpuName = Config.INSTANCE.showCpuName ? Metrics.cpuName() : null;
        String cpuUsageText = Config.INSTANCE.showCpu ? ("CPU: " + Math.round(Metrics.cpu()) + "%") : null;

        String gpuName = Config.INSTANCE.showGpu ? Metrics.gpuName() : null;
        int gpuUsageVal = Metrics.gpu();
        String gpuUsageStr = (gpuUsageVal >= 0) ? (gpuUsageVal + "%") : "--";
        int gpuUsageCol = Config.INSTANCE.colorizeGpuUsage ? usageColor(gpuUsageVal) : Config.INSTANCE.color;

        String gpuTempStr = "";
        int gpuTempCol = Config.INSTANCE.color;
        if (Config.INSTANCE.showGpu && Config.INSTANCE.showGpuTemp) {
            int gt = Metrics.gpuTemp();
            if (gt >= 0) {
                gpuTempStr = gt + "°C";
                gpuTempCol = Config.INSTANCE.colorizeGpuTemp ? tempColor(gt) : Config.INSTANCE.color;
            }
        }

        int maxW = 0;
        if (fpsText != null) maxW = Math.max(maxW, tr.getWidth(fpsText));
        if (cpuName != null && Config.INSTANCE.showCpuName) maxW = Math.max(maxW, tr.getWidth(cpuName));
        if (cpuUsageText != null) maxW = Math.max(maxW, tr.getWidth(cpuUsageText));
        if (gpuName != null && Config.INSTANCE.showGpuName) maxW = Math.max(maxW, tr.getWidth("GPU: " + gpuName));
        String gpuMetricsCombined = gpuUsageStr + (gpuTempStr.isEmpty() ? "" : (" " + gpuTempStr));
        if (Config.INSTANCE.showGpu && !gpuMetricsCombined.isEmpty()) maxW = Math.max(maxW, tr.getWidth(gpuMetricsCombined));

        int screenW = mc.getWindow().getScaledWidth();
        int originX = (int) Math.round(screenW - Config.INSTANCE.x - maxW * s);
        int originY = Config.INSTANCE.y;

        MatrixStack matrices = context.getMatrices();
        matrices.push();
        matrices.translate(originX, originY, 0);
        matrices.scale((float) s, (float) s, 1f);

        int y = 0;

        if (fpsText != null) {
            if (Config.INSTANCE.animateFps) drawWaveText(context, tr, fpsText, 0, y, FPS_YELLOW, FPS_GOLD);
            else drawPlain(context, tr, fpsText, 0, y, Config.INSTANCE.color);
            y += tr.fontHeight + 2;
        }

        if (cpuName != null && Config.INSTANCE.showCpuName) {
            if (Config.INSTANCE.animateCpuName) drawWaveText(context, tr, cpuName, 0, y, CPU_RED, CPU_ORANGE);
            else drawPlain(context, tr, cpuName, 0, y, Config.INSTANCE.color);
            y += tr.fontHeight + 2;
        }

        if (cpuUsageText != null) {
            if (Config.INSTANCE.animateCpuName) drawWaveText(context, tr, cpuUsageText, 0, y, CPU_RED, CPU_ORANGE);
            else {
                int col = Config.INSTANCE.colorizeCpuUsage ? usageColor((int) Math.round(Metrics.cpu())) : Config.INSTANCE.color;
                drawPlain(context, tr, cpuUsageText, 0, y, col);
            }
            y += tr.fontHeight + 2;
        }

        if (gpuName != null && Config.INSTANCE.showGpu && Config.INSTANCE.showGpuName) {
            if (Config.INSTANCE.animateGpuName) drawWaveText(context, tr, "GPU: " + gpuName, 0, y, GPU_LIGHT, GPU_DARK);
            else drawPlain(context, tr, "GPU: " + gpuName, 0, y, Config.INSTANCE.color);
            y += tr.fontHeight + 2;
        }

        if (Config.INSTANCE.showGpu) {
            int x = 0;
            if (!gpuUsageStr.isEmpty()) {
                drawPlain(context, tr, gpuUsageStr, x, y, gpuUsageCol);
                x += tr.getWidth(gpuUsageStr);
            }
            if (!gpuTempStr.isEmpty()) {
                if (x > 0) {
                    drawPlain(context, tr, " ", x, y, Config.INSTANCE.color);
                    x += tr.getWidth(" ");
                }
                drawPlain(context, tr, gpuTempStr, x, y, gpuTempCol);
            }
            y += tr.fontHeight + 2;
        }

        matrices.pop();
    }

    private static void drawPlain(DrawContext ctx, TextRenderer tr, String s, int x, int y, int color) {
        if (s == null || s.isEmpty()) return;
        ctx.drawText(tr, Text.literal(s), x, y, color, Config.INSTANCE.shadow);
    }

    private static void drawWaveText(DrawContext ctx, TextRenderer tr, String text, int x, int y, int c1, int c2) {
        long t = System.currentTimeMillis();
        double base = (double) (t % WAVE_PERIOD_MS) / (double) WAVE_PERIOD_MS * Math.PI * 2.0;
        int i = 0;
        for (int cp, off = 0; off < text.length(); off += Character.charCount(cp), i++) {
            cp = text.codePointAt(off);
            String ch = new String(Character.toChars(cp));
            double s = (Math.sin(base + PHASE_STEP * i) + 1.0) * 0.5;
            int col = lerpColor(c1, c2, s);
            ctx.drawText(tr, Text.literal(ch), x, y, col, Config.INSTANCE.shadow);
            x += tr.getWidth(ch);
        }
    }

    private static int lerpColor(int a, int b, double t) {
        int ar = (a >> 16) & 0xFF, ag = (a >> 8) & 0xFF, ab = a & 0xFF;
        int br = (b >> 16) & 0xFF, bg = (b >> 8) & 0xFF, bb = b & 0xFF;
        int r = (int) Math.round(ar + (br - ar) * t);
        int g = (int) Math.round(ag + (bg - ag) * t);
        int bl = (int) Math.round(ab + (bb - ab) * t);
        return (r << 16) | (g << 8) | bl;
    }

    private static int usageColor(int v) {
        if (v >= 80) return 0xFF3B30;
        if (v >= 70) return 0xFF9500;
        if (v >= 55) return 0xFFCC00;
        return 0x34C759;
    }

    private static int tempColor(int c) {
        if (c >= 85) return 0xFF3B30;
        if (c >= 75) return 0xFF9500;
        if (c >= 60) return 0xFFCC00;
        return 0x34C759;
    }
}
