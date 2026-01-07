package com.example.waterapplication.ui.home

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.waterapplication.BluetoothService
import com.example.waterapplication.R

class HomeFragment : Fragment() {

    private lateinit var bluetoothStatusTv: TextView
    private lateinit var bluetoothIv: ImageView
    private lateinit var turnOnBtn: Button
    private lateinit var turnOffBtn: Button
    private lateinit var discoverableBtn: Button
    private lateinit var pairedBtn: Button
    private lateinit var pairedTv: TextView
    private lateinit var buttonSend0: Button
    private lateinit var buttonSend1: Button
    private lateinit var openBluetoothSettingsBtn: Button

    private val REQUEST_CODE_ENABLE_BT = 1
    private val HC05_MAC_ADDRESS = "98:DA:50:02:ED:CC" // Replace with the actual MAC address of your HC-05

    private var bluetoothService: BluetoothService? = null
    private var isServiceBound = false

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as BluetoothService.LocalBinder
            bluetoothService = binder.getService()
            bluetoothService?.connect(HC05_MAC_ADDRESS)
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            bluetoothService = null
        }
    }

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        permissions.entries.forEach {
            val isGranted = it.value
            if (!isGranted) {
                Toast.makeText(requireContext(), "${it.key} permission denied", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val root = inflater.inflate(R.layout.fragment_home, container, false)

        // Bind views
        bluetoothStatusTv = root.findViewById(R.id.bluetoothStatusTv)
        bluetoothIv = root.findViewById(R.id.bluetoothIv)
        turnOnBtn = root.findViewById(R.id.turnOnBtn)
        turnOffBtn = root.findViewById(R.id.turnOffBtn)
        discoverableBtn = root.findViewById(R.id.discoverableBtn)
        pairedBtn = root.findViewById(R.id.pairedBtn)
        pairedTv = root.findViewById(R.id.pairedTv)
        buttonSend0 = root.findViewById(R.id.button_send_0)
        buttonSend1 = root.findViewById(R.id.button_send_1)
        openBluetoothSettingsBtn = root.findViewById(R.id.openBluetoothSettingsBtn)

        // Request necessary permissions
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            requestPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.BLUETOOTH_SCAN,
                    Manifest.permission.BLUETOOTH_CONNECT,
                    Manifest.permission.ACCESS_FINE_LOCATION
                )
            )
        } else {
            requestPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION
                )
            )
        }

        // Initialize Bluetooth adapter
        val bAdapter = BluetoothAdapter.getDefaultAdapter()

        // Check if Bluetooth is available or not
        if (bAdapter == null) {
            bluetoothStatusTv.text = "Bluetooth not available"
        } else {
            bluetoothStatusTv.text = "Bluetooth available"
        }

        // Set image
        if (bAdapter.isEnabled) {
            bluetoothIv.setImageResource(R.drawable.ic_bluetooth_on)
        } else {
            bluetoothIv.setImageResource(R.drawable.ic_bluetooth_off)
        }

        turnOnBtn.setOnClickListener {
            if (bAdapter.isEnabled) {
                Toast.makeText(requireContext(), "Bluetooth already on", Toast.LENGTH_SHORT).show()
            } else {
                val intent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
                startActivityForResult(intent, REQUEST_CODE_ENABLE_BT)
                bluetoothIv.setImageResource(R.drawable.ic_bluetooth_on)
            }
        }

        turnOffBtn.setOnClickListener {
            if (!bAdapter.isEnabled) {
                Toast.makeText(requireContext(), "Bluetooth already off", Toast.LENGTH_SHORT).show()
            } else {
                bAdapter.disable()
                bluetoothIv.setImageResource(R.drawable.ic_bluetooth_off)
                Toast.makeText(requireContext(), "Bluetooth turned off", Toast.LENGTH_SHORT).show()
            }
        }

        discoverableBtn.setOnClickListener {
            if (!bAdapter.isDiscovering) {
                val intent = Intent(BluetoothAdapter.ACTION_REQUEST_DISCOVERABLE)
                startActivityForResult(intent, REQUEST_CODE_ENABLE_BT)
                bluetoothIv.setImageResource(R.drawable.ic_bluetooth_on)
                Toast.makeText(requireContext(), "Making your device discoverable", Toast.LENGTH_SHORT).show()
            }
        }

        pairedBtn.setOnClickListener {
            if (bAdapter.isEnabled) {
                pairedTv.text = "Paired Devices"
                val devices = bAdapter.bondedDevices
                for (device in devices) {
                    pairedTv.append("\nDevice: ${device.name}, ${device}")
                }
            } else {
                Toast.makeText(requireContext(), "Turn on Bluetooth first", Toast.LENGTH_SHORT).show()
            }
        }

        buttonSend0.setOnClickListener {
            bluetoothService?.sendValue(0)
        }

        buttonSend1.setOnClickListener {
            bluetoothService?.sendValue(1)
        }

        // Handle open Bluetooth settings button click
        openBluetoothSettingsBtn.setOnClickListener {
            val intent = Intent(Settings.ACTION_BLUETOOTH_SETTINGS)
            startActivity(intent)
        }

        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val systemBarsInsets = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBarsInsets.left, systemBarsInsets.top, systemBarsInsets.right, systemBarsInsets.bottom)
            insets
        }

        return root
    }

    override fun onStart() {
        super.onStart()
        Intent(requireContext(), BluetoothService::class.java).also { intent ->
            requireContext().bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
        }
    }

    override fun onStop() {
        super.onStop()
        if (isServiceBound) {
            requireContext().unbindService(serviceConnection)
            isServiceBound = false
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isServiceBound) {
            requireContext().unbindService(serviceConnection)
        }
    }
}
