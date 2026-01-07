package com.example.waterapplication.ui.log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class LogViewModel extends ViewModel {

    private final MutableLiveData<List<String>> logData = new MutableLiveData<>(new ArrayList<>());

    public LiveData<List<String>> getLogData() {
        return logData;
    }

    public void addLogData(String log) {
        List<String> currentLogs = logData.getValue();
        if (currentLogs != null) {
            String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
            currentLogs.add("Timestamp: " + timestamp + "\n" + log);
            logData.setValue(currentLogs);
        }
    }
}
