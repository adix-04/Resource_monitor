
package com.example.resource_mon;

import android.util.Log;
import android.util.Pair;

import java.io.File;
import java.io.RandomAccessFile;

public class CpuUsageEstimator {

    private static final String CPU_INFO_DIR = "/sys/devices/system/cpu/";
    private static final String TAG = "CPU_ESTIMATOR";

    // Get current frequency of a CPU core
    private static long getCurrentFreq(int core) {
        String path = CPU_INFO_DIR + "cpu" + core + "/cpufreq/scaling_cur_freq";
        try (RandomAccessFile reader = new RandomAccessFile(path, "r")) {
            return Long.parseLong(reader.readLine());
        } catch (Exception e) {
            Log.e("CPU_PROVIDER","error"+e);
            return -1;
        }
    }

    // Get max frequency of a CPU core
    private static long getMaxFreq(int core) {
        String path = CPU_INFO_DIR + "cpu" + core + "/cpufreq/cpuinfo_max_freq";
        try (RandomAccessFile reader = new RandomAccessFile(path, "r")) {
            return Long.parseLong(reader.readLine());
        } catch (Exception e) {
            Log.e("CPU_PROVIDER","error"+e);
            return -1;
        }
    }

    // Get number of CPU cores
    private static int getCoreCount() {
        int count = 0;
        while (true) {
            File coreDir = new File(CPU_INFO_DIR + "cpu" + count);
            if (!coreDir.exists()) break;
            count++;
        }
        return Math.max(count, 1);
    }

    // Estimate CPU usage percentage (0–100)
    public static float getCpuUsagePercent() {
        int cores = getCoreCount();
        float totalPercent = 0f;
        int validCores = 0;

        for (int i = 0; i < cores; i++) {
            long cur = getCurrentFreq(i);
            long max = getMaxFreq(i);

            if (cur > 0 && max > 0) {
                float usage = (cur * 100f) / max;
                totalPercent += usage;
                validCores++;
            }
        }

        if (validCores == 0) return 0f;
        float average = totalPercent / validCores;
        Log.d(TAG, "Estimated CPU usage: " + average + "%");
        return average;
    }
}
