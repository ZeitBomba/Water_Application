package com.example.waterapplication.ui.log;

import android.os.Bundle;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.style.ForegroundColorSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.waterapplication.R;

public class LogFragment extends Fragment {

    private TextView logTextView;
    private TextView logTextViewEmpty;
    private LogViewModel logViewModel;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_log, container, false);
        logTextView = root.findViewById(R.id.logTextView);
        logTextViewEmpty = root.findViewById(R.id.logTextViewEmpty);

        logViewModel = new ViewModelProvider(requireActivity()).get(LogViewModel.class);

        logViewModel.getLogData().observe(getViewLifecycleOwner(), logs -> {
            if (logs != null && !logs.isEmpty()) {
                SpannableStringBuilder formattedLog = new SpannableStringBuilder();
                for (String log : logs) {
                    formattedLog.append(formatLogEntry(log));
                }
                logTextView.setText(formattedLog);
                logTextView.setVisibility(View.VISIBLE);
                logTextViewEmpty.setVisibility(View.GONE);
            } else {
                logTextView.setVisibility(View.GONE);
                logTextViewEmpty.setVisibility(View.VISIBLE);
            }
        });

        return root;
    }

    private SpannableString formatLogEntry(String log) {
        String[] parts = log.split("\n");
        if (parts.length >= 2) {
            String timestamp = parts[0];
            String data = parts[1];

            SpannableStringBuilder spannableLogEntry = new SpannableStringBuilder();

            // Format timestamp
            SpannableString spannableTimestamp = new SpannableString(timestamp + "\n");
            spannableTimestamp.setSpan(new ForegroundColorSpan(ContextCompat.getColor(requireContext(), R.color.yellow)), 0, spannableTimestamp.length(), 0);
            spannableLogEntry.append(spannableTimestamp);

            // Format data (assuming data contains "Distance: x, Pressure: y, Flow Rate: z")
            String[] dataParts = data.split(", ");
            if (dataParts.length >= 3) {
                SpannableString spannableDistance = new SpannableString(dataParts[0] + "\n");
                spannableDistance.setSpan(new ForegroundColorSpan(ContextCompat.getColor(requireContext(), R.color.cyan)), 0, spannableDistance.length(), 0);
                spannableLogEntry.append(spannableDistance);

                SpannableString spannablePressure = new SpannableString(dataParts[1] + "\n");
                spannablePressure.setSpan(new ForegroundColorSpan(ContextCompat.getColor(requireContext(), R.color.green)), 0, spannablePressure.length(), 0);
                spannableLogEntry.append(spannablePressure);

                SpannableString spannableFlowRate = new SpannableString(dataParts[2] + "\n\n");
                spannableFlowRate.setSpan(new ForegroundColorSpan(ContextCompat.getColor(requireContext(), R.color.magenta)), 0, spannableFlowRate.length(), 0);
                spannableLogEntry.append(spannableFlowRate);
            }

            return new SpannableString(spannableLogEntry);
        }
        return new SpannableString(log);
    }
}
