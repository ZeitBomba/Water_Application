package com.example.waterapplication

import android.app.Service
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import android.util.Log
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID

class BluetoothService : Service() {

    private val binder = LocalBinder()
    private val bluetoothAdapter: BluetoothAdapter by lazy { BluetoothAdapter.getDefaultAdapter() }
    private var bluetoothSocket: BluetoothSocket? = null
    private var outputStream: OutputStream? = null
    private var inputStream: InputStream? = null
    private val UUID_SERIAL_PORT: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    private var connectionThread: Thread? = null
    private var readThread: Thread? = null

    inner class LocalBinder : Binder() {
        fun getService(): BluetoothService = this@BluetoothService
    }

    override fun onBind(intent: Intent?): IBinder {
        return binder
    }

    fun connect(deviceAddress: String): Boolean {
        val device: BluetoothDevice = bluetoothAdapter.getRemoteDevice(deviceAddress)
        connectionThread = Thread {
            try {
                bluetoothSocket = device.createRfcommSocketToServiceRecord(UUID_SERIAL_PORT)
                bluetoothSocket?.connect()
                outputStream = bluetoothSocket?.outputStream
                inputStream = bluetoothSocket?.inputStream
                Log.d("BluetoothService", "Connected to device")
                startReading()
            } catch (e: IOException) {
                Log.e("BluetoothService", "Connection failed", e)
                closeConnection()
            }
        }
        connectionThread?.start()
        return true
    }

    private fun startReading() {
        readThread = Thread {
            val buffer = ByteArray(1024)
            var bytes: Int
            while (true) {
                try {
                    bytes = inputStream?.read(buffer) ?: break
                    val data = String(buffer, 0, bytes)
                    broadcastData(data)
                } catch (e: IOException) {
                    Log.e("BluetoothService", "Read failed", e)
                    closeConnection()
                    break
                }
            }
        }
        readThread?.start()
    }

    private fun broadcastData(data: String) {
        val intent = Intent("BLUETOOTH_DATA_RECEIVED").apply {
            putExtra("data", data)
            setPackage(packageName)
        }
        sendBroadcast(intent)
    }

    fun sendValue(value: Int) {
        Thread {
            try {
                outputStream?.write(value)
            } catch (e: IOException) {
                Log.e("BluetoothService", "Failed to send data", e)
            }
        }.start()
    }

    override fun onDestroy() {
        super.onDestroy()
        closeConnection()
    }

    private fun closeConnection() {
        try {
            bluetoothSocket?.close()
        } catch (e: IOException) {
            Log.e("BluetoothService", "Could not close socket", e)
        }
        bluetoothSocket = null
        outputStream = null
        inputStream = null
    }
}
