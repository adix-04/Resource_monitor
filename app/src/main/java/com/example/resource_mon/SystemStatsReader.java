package com.example.resource_mon;

import android.app.ActivityManager;
import android.content.Context;
import android.net.TrafficStats;
import android.os.Debug;
import android.util.Log;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ConnectException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SystemStatsReader {
    public SystemStatsReader(Context context) {
        activityManager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
    }
    private static long lastRxBytes = 0;
    private static long lastTxBytes = 0;
    private static long lastUpdateTime = 0;
    private static long prevIdle = 0;
    private static long prevTotal = 0;

    private static ActivityManager activityManager;
    private static final Map<Integer, Long> lastCpuTimes = new HashMap<>();
    private static final Map<Integer, Long> lastTimestamps = new HashMap<>();

    public void CpuUsageEstimator(Context context) {
        activityManager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
    }

    public static float getCpuUsagePercent1() {
    Log.i("SYSTEM","here entering");
        if (activityManager == null) return 0f;
        Log.i("SYSTEM","here entering2");
        List<ActivityManager.RunningAppProcessInfo> runningApps = activityManager.getRunningAppProcesses();
        if (runningApps == null) return 0f;
        Log.i("SYSTEM","here entering3");
        float totalUsage = 0f;

        for (ActivityManager.RunningAppProcessInfo procInfo : runningApps) {
            int pid = procInfo.pid;
            Debug.MemoryInfo[] memInfoArray = activityManager.getProcessMemoryInfo(new int[]{pid});
            Log.i("SYSTEM","here entering");
            long cpuTime = Debug.threadCpuTimeNanos() / 1000000L;
            long now = System.currentTimeMillis();

            if (lastCpuTimes.containsKey(pid) && lastTimestamps.containsKey(pid)) {
                long prevCpuTime = lastCpuTimes.get(pid);
                long prevTime = lastTimestamps.get(pid);

                long cpuDelta = cpuTime - prevCpuTime;
                long timeDelta = now - prevTime;
                Log.i("SYSTEM","here entering");
                if (timeDelta > 0) {
                    float usage = (cpuDelta * 100f) / (timeDelta * Runtime.getRuntime().availableProcessors());
                    totalUsage += usage;
                }
            }

            lastCpuTimes.put(pid, cpuTime);
            lastTimestamps.put(pid, now);
        }
        Log.d("SYSTEM",""+totalUsage);
        // Cap usage to 100%
        return Math.min(totalUsage, 100f);
    }



public static float getCpuUsagePercent() {
        int rate = 0;

        try {
            String Result;
            Process p = Runtime.getRuntime().exec("top -n 1");
            BufferedReader br = new BufferedReader(new InputStreamReader(p.getInputStream()));
            while ((Result = br.readLine()) !=null){
                // replace "com.example.fs" by your application
                    Log.d("SYSTEM",""+Result);

            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return rate;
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
//    Log.d("SYS","SPEED"+rxBytes);
//    Log.d("SYS","SPEED"+txBytes);
    float rxKbps = (rxDiff * 1000f / timeDiff) / 1024f;
    float txKbps = (txDiff * 1000f / timeDiff) / 1024f;
//    Log.d("SYS","SPEED"+rxKbps);
//    Log.d("SYS","SPEED"+txKbps);
    return new float[]{rxKbps, txKbps}; // [download, upload]
}
}
