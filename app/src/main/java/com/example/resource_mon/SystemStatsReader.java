package com.example.resource_mon;

import android.app.ActivityManager;
import android.content.Context;
import android.net.TrafficStats;
import android.util.Log;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.RandomAccessFile;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SystemStatsReader { private static long lastRxBytes = 0;
    private static long lastTxBytes = 0;
    private static long lastUpdateTime = 0;
    private static long prevIdle = 0;
    private static long prevTotal = 0;
    public static float getCpuUsagePercent() {
        try {
            BufferedReader reader = new BufferedReader(new FileReader("/proc/stat"));
            String line = reader.readLine();
            reader.close();

            if (line == null || !line.startsWith("cpu")) return 0f;

            String[] tokens = line.trim().split("\\s+");

            long user = Long.parseLong(tokens[1]);
            long nice = Long.parseLong(tokens[2]);
            long system = Long.parseLong(tokens[3]);
            long idle = Long.parseLong(tokens[4]);
            long iowait = Long.parseLong(tokens[5]);
            long irq = Long.parseLong(tokens[6]);
            long softirq = Long.parseLong(tokens[7]);

            long totalCpu = user + nice + system + idle + iowait + irq + softirq;

            long diffIdle = idle - prevIdle;
            long diffTotal = totalCpu - prevTotal;

            prevIdle = idle;
            prevTotal = totalCpu;

            if (diffTotal == 0) return 0f;

            return (100.0f * (diffTotal - diffIdle)) / diffTotal;
        } catch (Exception e) {
            e.printStackTrace();
            return 0f;
        }
    }
    public static float getMemoryUsageMI(Context context) {
        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        ActivityManager activityManager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        activityManager.getMemoryInfo(mi);
        long totalMem = mi.totalMem;
        long availMem = mi.availMem;
        long usedMem = totalMem - availMem;

        return (usedMem * 100f) / totalMem;
    }

    public static float getMemoryUsage(Context context) {
        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        ActivityManager activityManager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        activityManager.getMemoryInfo(mi);
        long total = mi.totalMem;
        long avail = mi.availMem;
        return ((float)(total - avail) / total) * 100;
    }


public static float[] getNetworkSpeedKbps() {
    long now = System.currentTimeMillis();
    long rxBytes = TrafficStats.getTotalRxBytes();
    long txBytes = TrafficStats.getTotalTxBytes();
    Log.d("SYS","SPEED"+rxBytes);
    Log.d("SYS","SPEED"+txBytes);
    if (lastUpdateTime == 0) {
        lastRxBytes = rxBytes;
        lastTxBytes = txBytes;
        lastUpdateTime = now;
        return new float[]{0f, 0f};
    }

    long timeDiff = now - lastUpdateTime;
    long rxDiff = rxBytes - lastRxBytes;
    long txDiff = txBytes - lastTxBytes;

    lastRxBytes = rxBytes;
    lastTxBytes = txBytes;
    lastUpdateTime = now;

    Log.d("SYS","SPEED"+rxBytes);
    Log.d("SYS","SPEED"+txBytes);
    float rxKbps = (rxDiff * 1000f / timeDiff) / 1024f;
    float txKbps = (txDiff * 1000f / timeDiff) / 1024f;
    Log.d("SYS","SPEED"+rxKbps);
    Log.d("SYS","SPEED"+txKbps);
    return new float[]{rxKbps, txKbps}; // [download, upload]
}
}
