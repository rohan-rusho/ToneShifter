package com.aappultra56projihhmyroh.toneshifter.ui.history

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.aappultra56projihhmyroh.toneshifter.databinding.FragmentHistoryBinding
import androidx.fragment.app.commit
import com.aappultra56projihhmyroh.toneshifter.R
import com.aappultra56projihhmyroh.toneshifter.ui.ViewDiffFragment
import com.aappultra56projihhmyroh.toneshifter.ui.ViewFullFragment
import com.aappultra56projihhmyroh.toneshifter.ui.adapter.ToneShiftAdapter
import com.aappultra56projihhmyroh.toneshifter.viewmodel.MainViewModel
import androidx.core.widget.addTextChangedListener
import com.aappultra56projihhmyroh.toneshifter.data.local.ToneShiftEntity

class HistoryFragment : Fragment() {

    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: MainViewModel
    private lateinit var adapter: ToneShiftAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(requireActivity())[MainViewModel::class.java]

        setupRecyclerView()
        setupObservers()
        setupFilters()
        setupSearch()
    }

    private fun setupSearch() {
        binding.searchEditText.addTextChangedListener {
            viewModel.allHistory.value?.let { filterAndSubmitList(it) }
        }
    }

    private fun setupRecyclerView() {
        adapter = ToneShiftAdapter(
            onSaveClick = { item -> viewModel.saveShift(item) },
            onDeleteClick = { item -> viewModel.deleteShift(item) },
            onViewFull = { item -> 
                val fragment = ViewFullFragment().apply {
                    arguments = Bundle().apply {
                        putString("original", item.originalText)
                        putString("rewritten", item.rewrittenText)
                    }
                }
                parentFragmentManager.commit {
                    replace(R.id.fragment_container, fragment)
                    addToBackStack(null)
                }
            },
            onViewDiff = { item -> 
                val fragment = ViewDiffFragment().apply {
                    arguments = Bundle().apply {
                        putString("original", item.originalText)
                        putString("rewritten", item.rewrittenText)
                    }
                }
                parentFragmentManager.commit {
                    replace(R.id.fragment_container, fragment)
                    addToBackStack(null)
                }
            }
        )
        binding.historyRecyclerView.layoutManager = LinearLayoutManager(context)
        binding.historyRecyclerView.adapter = adapter
    }

    private fun setupObservers() {
        viewModel.allHistory.observe(viewLifecycleOwner) { history ->
            filterAndSubmitList(history)
        }
    }

    private fun setupFilters() {
        binding.historyFilterGroup.setOnCheckedStateChangeListener { _, _ ->
            viewModel.allHistory.value?.let { filterAndSubmitList(it) }
        }
    }

    private fun filterAndSubmitList(history: List<ToneShiftEntity>) {
        val query = binding.searchEditText.text.toString().trim()
        val selectedTone = when (binding.historyFilterGroup.checkedChipId) {
            R.id.filterProfessional -> "Professional"
            R.id.filterCasual -> "Casual"
            R.id.filterAcademic -> "Academic"
            else -> null
        }

        val filteredList = history.filter { item ->
            val matchesTone = selectedTone == null || item.selectedTones.contains(selectedTone, ignoreCase = true)
            val matchesQuery = query.isEmpty() || 
                    item.originalText.contains(query, ignoreCase = true) || 
                    item.rewrittenText.contains(query, ignoreCase = true) ||
                    item.selectedTones.contains(query, ignoreCase = true)
            
            matchesTone && matchesQuery
        }
        adapter.submitList(filteredList)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}