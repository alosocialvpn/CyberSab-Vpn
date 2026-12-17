package com.cybersabvpn.sabdevz.view;

import android.graphics.Color;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.github.mikephil.charting.highlight.Highlight;
import com.github.mikephil.charting.interfaces.datasets.ILineDataSet;
import com.github.mikephil.charting.listener.OnChartValueSelectedListener;
import com.cybersabvpn.sabdevz.config.ConfigUtil;

import java.util.ArrayList;
import java.util.List;

public class NetworkStatus {
    private static LineChart lineChart;
    private static List<Entry> rxEntries;
    private static List<Entry> txEntries;
    private static int dataIndex = 0;
    private OnValueSelectedListener valueSelectedListener;
    private static ConfigUtil mConfig;
    public interface OnValueSelectedListener {
        void onValueSelected(float value, String unit);
        void onNothingSelected();
    }

    public NetworkStatus(LineChart lineChart, OnValueSelectedListener listener) {
        this.lineChart = lineChart;
        this.rxEntries = new ArrayList<>();
        this.txEntries = new ArrayList<>();
        this.valueSelectedListener = listener;
        this.mConfig = new ConfigUtil(lineChart.getContext());
        setupChart();
    }

    private String formatValueWithUnit(float bitsPerSec, boolean forAxis) {
        float value;
        String unit;
        if (bitsPerSec >= 1024 * 1024) { // mb/s
            value = bitsPerSec / (1024 * 1024);
            unit = "mb/s";
        } else if (bitsPerSec >= 1024) { // kb/s
            value = bitsPerSec / 1024;
            unit = "kb/s";
        } else { // bits/s
            value = bitsPerSec;
            unit = "bits/s";
        }
        return forAxis ? String.format("%.1f", value) : String.format("%.1f %s", value, unit);
    }

    private void setupChart() {
        lineChart.getDescription().setEnabled(false);
        lineChart.setTouchEnabled(true);
        lineChart.setPinchZoom(false);
        lineChart.setBackgroundColor(Color.parseColor("#00000000"));
        lineChart.setBorderColor(Color.parseColor("#4A4E69"));
        lineChart.setBorderWidth(0.5f);
        lineChart.animateY(1000);
        lineChart.setNoDataText("No data");
        lineChart.setNoDataTextColor(Color.WHITE);

        XAxis xAxis = lineChart.getXAxis();
        xAxis.setEnabled(false);

        lineChart.getAxisLeft().setEnabled(false);

        YAxis rightAxis = lineChart.getAxisRight();
        rightAxis.setTextColor(mConfig.gettextColor());
        rightAxis.setTextSize(10f);
        rightAxis.setGridColor(mConfig.getHintextColor());
        rightAxis.setGridLineWidth(0.5f);
        rightAxis.setAxisMinimum(0f);
        rightAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                // Value is stored as bits/s
                return formatValueWithUnit(value, false);
            }
        });

        lineChart.getLegend().setTextColor(mConfig.gettextColor());
        lineChart.getLegend().setTextSize(10f);
        lineChart.getLegend().setFormSize(10f);
        lineChart.getLegend().setFormToTextSpace(4f);

        lineChart.setOnChartValueSelectedListener(new OnChartValueSelectedListener() {
            @Override
            public void onValueSelected(Entry e, Highlight h) {
                if (valueSelectedListener != null) {
                    float bitsPerSec = e.getY();
                    String formatted = formatValueWithUnit(bitsPerSec, false);
                    String unit = formatted.substring(formatted.lastIndexOf(' ') + 1);
                    float value = Float.parseFloat(formatted.substring(0, formatted.lastIndexOf(' ')));
                    valueSelectedListener.onValueSelected(value, unit);
                }
            }

            @Override
            public void onNothingSelected() {
                if (valueSelectedListener != null) {
                    valueSelectedListener.onNothingSelected();
                }
            }
        });

        updateChart();
    }

    public void addData(long rxBytes, long txBytes) {
        // Convert bytes to bits/s (bytes * 8 / 2 seconds)
        float rxBitsPerSec = (rxBytes * 8) / 2f;
        float txBitsPerSec = (txBytes * 8) / 2f;

        rxEntries.add(new Entry(dataIndex, rxBitsPerSec));
        txEntries.add(new Entry(dataIndex, txBitsPerSec));
        dataIndex++;

        updateChart();
    }

    public static void resetChart() {
        rxEntries.clear();
        txEntries.clear();
        dataIndex = 0;
        updateChart();
    }

    private static void updateChart() {
        LineDataSet rxDataSet = new LineDataSet(rxEntries, "Received");
        rxDataSet.setColor(Color.parseColor("#40C4FF"));
        rxDataSet.setLineWidth(2f);
        rxDataSet.setDrawCircles(false);
        rxDataSet.setDrawValues(false);
        rxDataSet.setDrawFilled(true);
        rxDataSet.setFillAlpha(60);
        rxDataSet.setFillColor(Color.parseColor("#3340C4FF"));
        rxDataSet.setHighLightColor(mConfig.getHintextColor());
        rxDataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);
        rxDataSet.setCubicIntensity(0.2f);

        LineDataSet txDataSet = new LineDataSet(txEntries, "Sent");
        txDataSet.setColor(Color.parseColor("#FF5252"));
        txDataSet.setLineWidth(2f);
        txDataSet.setDrawCircles(false);
        txDataSet.setDrawValues(false);
        txDataSet.setDrawFilled(true);
        txDataSet.setFillAlpha(60);
        txDataSet.setFillColor(Color.parseColor("#33FF5252"));
        txDataSet.setHighLightColor(mConfig.getHintextColor());
        txDataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);
        txDataSet.setCubicIntensity(0.2f);

        List<ILineDataSet> dataSets = new ArrayList<>();
        dataSets.add(rxDataSet);
        dataSets.add(txDataSet);

        LineData lineData = new LineData(dataSets);
        lineChart.setData(lineData);
        lineChart.invalidate();
    }

    public void destroy() {
        // No resources to clean up
    }
}