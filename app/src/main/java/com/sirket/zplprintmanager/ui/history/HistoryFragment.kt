package com.sirket.zplprintmanager.ui.history

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.sirket.zplprintmanager.R
import com.sirket.zplprintmanager.databinding.FragmentHistoryBinding
import com.sirket.zplprintmanager.ui.ViewModelFactory
import kotlinx.coroutines.launch

class HistoryFragment : Fragment() {

    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: HistoryViewModel
    private lateinit var adapter: HistoryAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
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
        viewModel = ViewModelProvider(this, factory).get(HistoryViewModel::class.java)
    }

    private fun setupRecyclerView() {
        adapter = HistoryAdapter { log ->
            val bundle = Bundle().apply {
                putInt("logId", log.id)
            }
            findNavController().navigate(
                R.id.action_historyFragment_to_historyDetailFragment,
                bundle
            )
        }
        binding.historyRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@HistoryFragment.adapter
        }
    }

    private fun setupListeners() {
        // Chip-based filtering
        binding.chipAll.setOnClickListener {
            viewModel.showAllLogs()
        }

        binding.chipSuccess.setOnClickListener {
            viewModel.filterByStatus("SUCCESS")
        }

        binding.chipError.setOnClickListener {
            viewModel.filterByStatus("FAILED")
        }

        binding.clearAllButton.setOnClickListener {
            viewModel.clearAllLogs()
        }

        // Search functionality
        binding.searchField.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.searchLogs(s?.toString() ?: "")
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
    }

    private fun observeStates() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.filteredLogs.collect { logs ->
                adapter.submitList(logs)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}