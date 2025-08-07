package com.example.resource_mon;

import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;

import java.util.ArrayList;
import java.util.List;

public class OverlayService extends Service {
    private WindowManager windowManager;
    private View overlayView;
    private Handler handler;
    private TextView cpuText, memText,netText;
    private LineChart cpuchart;
    private List<Entry> cpuData = new ArrayList<>();
    private int timeCounter = 0;
    LineChart networkChart;
    LineDataSet rxDataSet, txDataSet,memDataSet,cpuDataSet;
    LineData networkLineData;
    LineData resource;
    LineDataSet mem,cpu;
    int timeIndex = 0;
    int timeIndex2 =0 ;


    @Override
    public void onCreate() {

        super.onCreate();

        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        LayoutInflater inflater = LayoutInflater.from(this);
        overlayView = inflater.inflate(R.layout.activity_main, null);

        cpuchart = overlayView.findViewById(R.id.cpu_chart);
//        initChart(cpuchart);

        networkChart = overlayView.findViewById(R.id.chart_network);
        rxDataSet = new LineDataSet(new ArrayList<>(), "Download (kbps)");
        txDataSet = new LineDataSet(new ArrayList<>(), "Upload (kbps)");
        memDataSet = new LineDataSet(new ArrayList<>(),"mem");
        cpuDataSet = new LineDataSet(new ArrayList<>(),"Cpu");

        setUpChart(cpuchart);
        setupNetworkChart(networkChart);


        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.O ?
                        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY :
                        WindowManager.LayoutParams.TYPE_PHONE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
                        |WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                |WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
        );

        params.gravity = Gravity.START | Gravity.CENTER;
        params.x = 10;
        params.y = 100;

        cpuText = overlayView.findViewById(R.id.cpu_usage);
        memText = overlayView.findViewById(R.id.mem_usage);
        netText = overlayView.findViewById(R.id.network);

        windowManager.addView(overlayView, params);

        // Update stats every 1 second
        handler = new Handler();
        handler.postDelayed(updateRunnable, 1000);
    }

    private void initChart(LineChart cpuchart) {
        cpuchart.getDescription().setEnabled(false);
        cpuchart.setTouchEnabled(false);
        cpuchart.setDrawGridBackground(false);
        cpuchart.getAxisLeft().setTextColor(Color.WHITE);
        cpuchart.getXAxis().setTextColor(Color.WHITE);
        cpuchart.getLegend().setEnabled(false);
        cpuchart.getAxisRight().setEnabled(false);
    }
    private void setupNetworkChart(LineChart networkChart) {
        rxDataSet.setColor(Color.CYAN);
        rxDataSet.setDrawCircles(false);
        rxDataSet.setLineWidth(2f);
        txDataSet.setColor(Color.MAGENTA);
        txDataSet.setDrawCircles(false);
        txDataSet.setDrawValues(false);
        txDataSet.setLineWidth(2f);

        networkLineData = new LineData(rxDataSet, txDataSet);
        networkChart.setData(networkLineData);
        networkChart.getAxisLeft().setTextColor(Color.WHITE);
        networkChart.getXAxis().setTextColor(Color.WHITE);
        networkChart.getDescription().setEnabled(false);
        networkChart.getLegend().setEnabled(true);
        networkChart.invalidate();YAxis yAxis = networkChart.getAxisLeft();
        yAxis.setEnabled(true);
        //yAxis.setAxisMinimum(-10);
        yAxis.setAxisMaximum(2000);
    }
    private void updateResource(float cpu,float mem){
        cpuDataSet.addEntry(new Entry(timeIndex2,cpu));
        memDataSet.addEntry(new Entry(timeIndex2,mem));
        timeIndex2++;
        resource.notifyDataChanged();
        cpuchart.notifyDataSetChanged();
        cpuchart.setVisibleXRangeMaximum(60); // last 60 seconds
        cpuchart.moveViewToX(timeIndex2);
    }
    public void setUpChart(LineChart cpuchart){
        cpuDataSet.setColor(Color.RED);
        cpuDataSet.setDrawCircles(false);
        cpuDataSet.setLineWidth(2f);
        memDataSet.setColor(Color.GREEN);
        memDataSet.setDrawCircles(false);
        memDataSet.setLineWidth(2f);
        resource = new LineData(cpuDataSet,memDataSet);
        cpuchart.setData(resource);
        cpuchart.getAxisLeft().setTextColor(Color.WHITE);
        cpuchart.getXAxis().setTextColor(Color.WHITE);
        cpuchart.getLegend().setEnabled(true);
        cpuchart.getAxisRight().setEnabled(false);


    }

    private void updateChart(float cpuPercent) {
        cpuData.add(new Entry(timeCounter++, cpuPercent));
        if (cpuData.size() > 30) cpuData.remove(0); // keep last 30 points

        LineDataSet set = new LineDataSet(cpuData, "CPU");
        set.setColor(Color.GREEN);
        set.setDrawCircles(false);
        set.setDrawValues(false);
        set.setLineWidth(2f);

        LineData data = new LineData(set);
        cpuchart.setData(data);
        cpuchart.invalidate();
    }
    private void addNetworkEntry(float rx, float tx) {
        rxDataSet.addEntry(new Entry(timeIndex, rx));
        txDataSet.addEntry(new Entry(timeIndex, tx));
        timeIndex++;

        networkLineData.notifyDataChanged();
        networkChart.notifyDataSetChanged();
        networkChart.setVisibleXRangeMaximum(60); // last 60 seconds
        networkChart.moveViewToX(timeIndex);
    }
    private final Runnable updateRunnable = new Runnable() {
        @Override
        public void run() {
            float cpuu = CpuUsageEstimator.getCpuUsagePercent();
            Log.d("OVERLAY", " cpu as per new :"+cpuu);
            float cpu = SystemStatsReader.getCpuUsagePercent1();

            Log.d("OVERLAY","cpu usage"+cpu);
            float mem = SystemStatsReader.getMemoryUsage(OverlayService.this);

            cpuText.setText("CPU: " + cpuu + " %");

            memText.setText("MEM: " + mem + " %");
//            updateChart(mem);
            updateResource(cpuu,mem);
            float []net = SystemStatsReader.getNetworkSpeedKbps();
            float netRx = net[0];
            float neTx = net[1];
            netText.setText("down: "+String.format("%.2f",netRx)+"Kb "+"up: "+String.format("%.2f",neTx)+"Kb");
            addNetworkEntry(netRx,neTx);
            handler.postDelayed(this, 1000);
        }
    };

    @Override
    public void onDestroy() {
        if (overlayView != null) windowManager.removeView(overlayView);
        handler.removeCallbacks(updateRunnable);
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }
}
