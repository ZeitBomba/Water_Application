package com.example.waterapplication.ui.dashboard;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.waterapplication.BluetoothService;
import com.example.waterapplication.R;
import com.example.waterapplication.ui.log.LogViewModel;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import java.util.ArrayList;
import java.util.List;

public class DashboardFragment extends Fragment {

    private static final String TAG = "DashboardFragment";

    private LineChart lineChart;
    private List<Entry> pressureEntries = new ArrayList<>();
    private List<Entry> distanceEntries = new ArrayList<>();
    private List<Entry> flowRateEntries = new ArrayList<>();
    private LineDataSet pressureDataSet;
    private LineDataSet distanceDataSet;
    private LineDataSet flowRateDataSet;
    private LineData lineData;
    private int entryIndex = 0;

    private BluetoothService bluetoothService;
    private boolean isServiceBound = false;
    private LogViewModel logViewModel;

    private ServiceConnection serviceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            BluetoothService.LocalBinder binder = (BluetoothService.LocalBinder) service;
            bluetoothService = binder.getService();
            isServiceBound = true;
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            bluetoothService = null;
            isServiceBound = false;
        }
    };

    private BroadcastReceiver bluetoothDataReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String data = intent.getStringExtra("data");
            Log.d(TAG, "Received data: " + data);
            processData(data);
        }
    };

    @Override
    public void onResume() {
        super.onResume();
        IntentFilter filter = new IntentFilter("BLUETOOTH_DATA_RECEIVED");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requireContext().registerReceiver(bluetoothDataReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            requireContext().registerReceiver(bluetoothDataReceiver, filter);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        requireContext().unregisterReceiver(bluetoothDataReceiver);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_dashboard, container, false);

        lineChart = root.findViewById(R.id.chart);

        Description description = new Description();
        description.setText("");
        description.setTextSize(25f);
        description.setPosition(600f, 10f);
        lineChart.setDescription(description);
        lineChart.getAxisRight().setDrawLabels(false);

        XAxis xAxis = lineChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(new ArrayList<>()));
        xAxis.setLabelCount(8);
        xAxis.setGranularity(1f);

        YAxis yAxis = lineChart.getAxisLeft();
        yAxis.setAxisMinimum(0f);
        yAxis.setAxisMaximum(1000f);
        yAxis.setAxisLineWidth(1f);
        yAxis.setAxisLineColor(Color.BLACK);
        yAxis.setLabelCount(10);

        pressureDataSet = new LineDataSet(pressureEntries, "Pressure");
        pressureDataSet.setColor(Color.BLUE);

        distanceDataSet = new LineDataSet(distanceEntries, "Liters");
        distanceDataSet.setColor(Color.RED);

        flowRateDataSet = new LineDataSet(flowRateEntries, "Flow Rate");
        flowRateDataSet.setColor(Color.GREEN);

        lineData = new LineData(pressureDataSet, distanceDataSet, flowRateDataSet);
        lineChart.setData(lineData);
        lineChart.invalidate();

        logViewModel = new ViewModelProvider(requireActivity()).get(LogViewModel.class);

        return root;
    }

    private void processData(String data) {
        Log.d(TAG, "Processing data: " + data);
        String[] values = data.split(",");
        if (values.length >= 3) {
            try {
                float distance = Float.parseFloat(values[0].trim());
                float pressure = Float.parseFloat(values[1].trim());
                float flowRate = Float.parseFloat(values[2].trim());

                Log.d(TAG, "Parsed liters: " + distance + ", pressure: " + pressure + ", flowRate: " + flowRate);

                pressureEntries.add(new Entry(entryIndex, pressure));
                distanceEntries.add(new Entry(entryIndex, distance));
                flowRateEntries.add(new Entry(entryIndex, flowRate));

                entryIndex++;

                pressureDataSet.notifyDataSetChanged();
                distanceDataSet.notifyDataSetChanged();
                flowRateDataSet.notifyDataSetChanged();
                lineData.notifyDataChanged();
                lineChart.notifyDataSetChanged();
                lineChart.invalidate();

                String logEntry = "Liters: " + distance + ", Pressure: " + pressure + ", Flow Rate: " + flowRate;
                logViewModel.addLogData(logEntry);

            } catch (NumberFormatException e) {
                Log.e(TAG, "Data format error", e);
                Toast.makeText(getContext(), "Data format error", Toast.LENGTH_SHORT).show();
            }
        } else {
            Log.e(TAG, "Incomplete data");
            Toast.makeText(getContext(), "Incomplete data", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        Intent intent = new Intent(requireContext(), BluetoothService.class);
        requireContext().bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE);
    }

    @Override
    public void onStop() {
        super.onStop();
        if (isServiceBound) {
            requireContext().unbindService(serviceConnection);
            isServiceBound = false;
        }
    }
}
