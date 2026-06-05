package com.sirket.zplprintmanager.ui.history

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.sirket.zplprintmanager.data.model.LabelTemplate
import com.sirket.zplprintmanager.data.repository.LabelRepository
import com.sirket.zplprintmanager.databinding.FragmentHistoryDetailBinding
import com.sirket.zplprintmanager.ui.ViewModelFactory
import com.sirket.zplprintmanager.ui.print.PrintViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistoryDetailFragment : Fragment() {

    private var _binding: FragmentHistoryDetailBinding? = null
    private val binding get() = _binding!!
    private lateinit var historyViewModel: HistoryViewModel
    private lateinit var printViewModel: PrintViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoryDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val factory = ViewModelFactory(requireContext())
        historyViewModel = ViewModelProvider(this, factory).get(HistoryViewModel::class.java)
        printViewModel = ViewModelProvider(this, factory).get(PrintViewModel::class.java)

        val logId = arguments?.getInt("logId", -1) ?: -1
        if (logId != -1) {
            loadLogDetail(logId)
        }

        // Retry print button
        binding.retryPrintButton.setOnClickListener {
            if (logId != -1) {
                retryPrint(logId)
            }
        }
    }

    private fun loadLogDetail(logId: Int) {
        viewLifecycleOwner.lifecycleScope.launch {
            historyViewModel.getLogById(logId).collect { log ->
                if (log != null) {
                    binding.apply {
                        detailLabelName.text = log.labelName
                        detailStatus.text = if (log.status == "SUCCESS") "✓ Başarılı" else "✗ Başarısız"
                        detailStatus.setTextColor(
                            if (log.status == "SUCCESS")
                                android.graphics.Color.GREEN
                            else
                                android.graphics.Color.RED
                        )

                        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale("tr", "TR"))
                        val date = Date(log.timestamp)
                        detailTimestamp.text = dateFormat.format(date)

                        detailErrorMessage.text = log.errorMessage ?: "-"
                    }
                }
            }
        }
    }

    private fun retryPrint(logId: Int) {
        viewLifecycleOwner.lifecycleScope.launch {
            historyViewModel.getLogById(logId).collect { log ->
                if (log != null) {
                    // LabelRepository'den gerçek ZPL kodunu al
                    val labelTemplate = com.sirket.zplprintmanager.data.repository.LabelRepository.getLabelById(log.labelTemplateId)

                    if (labelTemplate != null) {
                        // PrintViewModel ile yazdır
                        printViewModel.printLabel(labelTemplate)
                        Toast.makeText(requireContext(), "Tekrar yazdırılıyor...", Toast.LENGTH_SHORT).show()

                        // Geri dön
                        findNavController().popBackStack()
                    } else {
                        Toast.makeText(requireContext(), "Etiket şablonu bulunamadı", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
