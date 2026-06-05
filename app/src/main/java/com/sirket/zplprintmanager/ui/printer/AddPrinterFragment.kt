package com.sirket.zplprintmanager.ui.printer

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.sirket.zplprintmanager.databinding.FragmentAddPrinterBinding
import com.sirket.zplprintmanager.ui.ViewModelFactory

class AddPrinterFragment : Fragment() {

    private var _binding: FragmentAddPrinterBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: PrinterViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddPrinterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val factory = ViewModelFactory(requireContext())
        viewModel = ViewModelProvider(this, factory).get(PrinterViewModel::class.java)

        binding.savePrinterButton.setOnClickListener {
            val macAddress = binding.macAddressInput.text.toString().trim()
            val name = binding.printerNameInput.text.toString().trim()

            if (macAddress.isEmpty() || name.isEmpty()) {
                Toast.makeText(requireContext(), "Tüm alanları doldurun", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // MAC adresi formatını kontrol et
            if (!isValidMacAddress(macAddress)) {
                Toast.makeText(requireContext(), "Geçersiz MAC adresi formatı", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.addPrinter(macAddress, name)
            Toast.makeText(requireContext(), "Yazıcı eklendi", Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
        }

        binding.cancelButton.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun isValidMacAddress(mac: String): Boolean {
        return mac.matches(Regex("^([0-9A-Fa-f]{2}[:-]){5}([0-9A-Fa-f]{2})$"))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}