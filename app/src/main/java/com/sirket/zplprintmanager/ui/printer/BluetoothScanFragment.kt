package com.sirket.zplprintmanager.ui.printer

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.sirket.zplprintmanager.databinding.FragmentBluetoothScanBinding
import com.sirket.zplprintmanager.ui.ViewModelFactory

class BluetoothScanFragment : Fragment() {

    private var _binding: FragmentBluetoothScanBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: PrinterViewModel
    private lateinit var adapter: BluetoothDeviceAdapter
    private var bluetoothAdapter: BluetoothAdapter? = null

    private val PERMISSION_REQUEST_CODE = 100

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBluetoothScanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val factory = ViewModelFactory(requireContext())
        viewModel = ViewModelProvider(this, factory).get(PrinterViewModel::class.java)

        setupBluetoothAdapter()
        setupRecyclerView()
        setupListeners()
        checkPermissionsAndLoadDevices()
    }

    private fun setupBluetoothAdapter() {
        val bluetoothManager = requireContext().getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
        bluetoothAdapter = bluetoothManager.adapter
    }

    private fun setupRecyclerView() {
        adapter = BluetoothDeviceAdapter { device ->
            val name = device.name ?: "Bilinmeyen Cihaz"
            val macAddress = device.address
            
            viewModel.addPrinter(macAddress, name)
            Toast.makeText(requireContext(), "$name eklendi", Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
        }
        binding.bluetoothDeviceRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@BluetoothScanFragment.adapter
        }
    }

    private fun setupListeners() {
        binding.scanButton.setOnClickListener {
            checkPermissionsAndLoadDevices()
        }
    }

    private fun checkPermissionsAndLoadDevices() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            // Android 12+
            if (ContextCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.BLUETOOTH_SCAN
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(
                    arrayOf(
                        Manifest.permission.BLUETOOTH_SCAN,
                        Manifest.permission.BLUETOOTH_CONNECT
                    ),
                    PERMISSION_REQUEST_CODE
                )
            } else {
                loadBluetoothDevices()
            }
        } else {
            // Android 11 ve altı
            if (ContextCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(
                    arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                    PERMISSION_REQUEST_CODE
                )
            } else {
                loadBluetoothDevices()
            }
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                loadBluetoothDevices()
            } else {
                Toast.makeText(requireContext(), "İzin reddedildi", Toast.LENGTH_SHORT).show()
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun loadBluetoothDevices() {
        if (bluetoothAdapter == null) {
            Toast.makeText(requireContext(), "Bluetooth desteklenmiyor", Toast.LENGTH_SHORT).show()
            return
        }

        if (!bluetoothAdapter!!.isEnabled) {
            Toast.makeText(requireContext(), "Bluetooth'u açın", Toast.LENGTH_SHORT).show()
            return
        }

        binding.progressBar.visibility = View.VISIBLE
        binding.scanButton.isEnabled = false

        val bondedDevices = bluetoothAdapter!!.bondedDevices
        val devices = bondedDevices.toList()

        if (devices.isEmpty()) {
            binding.emptyStateText.visibility = View.VISIBLE
            binding.emptyStateText.text = "Eşleştirilmiş Bluetooth cihazı bulunamadı"
        } else {
            binding.emptyStateText.visibility = View.GONE
            adapter.submitList(devices)
        }

        binding.progressBar.visibility = View.GONE
        binding.scanButton.isEnabled = true
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}