package com.sirket.zplprintmanager.ui.printer

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.sirket.zplprintmanager.R
import com.sirket.zplprintmanager.data.model.Printer
import com.sirket.zplprintmanager.databinding.FragmentPrinterListBinding
import com.sirket.zplprintmanager.ui.ViewModelFactory
import kotlinx.coroutines.launch

class PrinterListFragment : Fragment() {

    private var _binding: FragmentPrinterListBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: PrinterViewModel
    private lateinit var adapter: PrinterAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPrinterListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupViewModel()
        setupRecyclerView()
        setupListeners()
        observeStates()
    }

    private fun setupViewModel() {
        val factory = ViewModelFactory(requireContext())
        viewModel = ViewModelProvider(this, factory).get(PrinterViewModel::class.java)
    }

    private fun setupRecyclerView() {
        adapter = PrinterAdapter(
            onPrinterClick = { printer ->
                // Yazıcı seçildi
                Toast.makeText(requireContext(), "${printer.displayName ?: printer.name} seçildi", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            },
            onEditClick = { printer ->
                showEditPrinterDialog(printer)
            },
            onDeleteClick = { printer ->
                viewModel.deletePrinter(printer)
            }
        )
        binding.printerRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@PrinterListFragment.adapter
        }
    }

    private fun showEditPrinterDialog(printer: Printer) {
        val editText = android.widget.EditText(requireContext()).apply {
            setText(printer.displayName ?: printer.name)
            hint = "Yazıcı Adı"
        }

        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Yazıcı Adını Düzenle")
            .setView(editText)
            .setPositiveButton("Kaydet") { _, _ ->
                val newName = editText.text.toString().trim()
                if (newName.isNotEmpty()) {
                    viewModel.updatePrinter(printer, newName)
                    Toast.makeText(requireContext(), "Yazıcı adı güncellendi", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(requireContext(), "Yazıcı adı boş olamaz", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("İptal", null)
            .show()
    }

    private fun setupListeners() {
        binding.addPrinterFab.setOnClickListener {
            findNavController().navigate(R.id.action_printerListFragment_to_bluetoothScanFragment)
        }
    }

    private fun observeStates() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.printers.collect { printers ->
                adapter.submitList(printers)
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.errorMessage.collect { error ->
                if (error != null) {
                    Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show()
                    viewModel.clearError()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}