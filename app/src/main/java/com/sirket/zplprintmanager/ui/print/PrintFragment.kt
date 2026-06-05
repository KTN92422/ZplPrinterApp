package com.sirket.zplprintmanager.ui.print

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
import com.sirket.zplprintmanager.databinding.FragmentPrintBinding
import com.sirket.zplprintmanager.ui.ViewModelFactory
import kotlinx.coroutines.launch

class PrintFragment : Fragment() {

    private var _binding: FragmentPrintBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: PrintViewModel
    private lateinit var labelAdapter: LabelAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPrintBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupViewModel()
        setupRecyclerView()
        setupListeners()
        observeStates()
    }

    private fun setupListeners() {
        // Printer card clicked - navigate to printer selection (PrinterListFragment)
        binding.printerCard.setOnClickListener {
            findNavController().navigate(R.id.printerListFragment)
        }
    }

    private fun setupViewModel() {
        val factory = ViewModelFactory(requireContext())
        viewModel = ViewModelProvider(this, factory).get(PrintViewModel::class.java)
    }

    private fun setupRecyclerView() {
        labelAdapter = LabelAdapter { label ->
            viewModel.printLabel(label)
        }
        binding.labelRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = labelAdapter
        }
    }

    private fun observeStates() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.labels.collect { labels ->
                labelAdapter.submitList(labels)
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.selectedPrinter.collect { printer ->
                // DisplayName varsa onu göster, yoksa orijinal name'i göster
                binding.printerName.text = printer?.displayName ?: printer?.name ?: "Yazıcı Seçilmedi"
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.printingState.collect { state ->
                when (state) {
                    PrintViewModel.PrintingState.Idle -> {
                        binding.progressBar.visibility = View.GONE
                    }
                    PrintViewModel.PrintingState.Printing -> {
                        binding.progressBar.visibility = View.VISIBLE
                    }
                    PrintViewModel.PrintingState.Success -> {
                        binding.progressBar.visibility = View.GONE
                        Toast.makeText(requireContext(), "Yazdırma başarılı", Toast.LENGTH_SHORT)
                            .show()
                        viewModel.clearError()
                    }
                    is PrintViewModel.PrintingState.Error -> {
                        binding.progressBar.visibility = View.GONE
                        Toast.makeText(
                            requireContext(),
                            "Hata: ${state.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.errorMessage.collect { error ->
                if (error != null) {
                    Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}