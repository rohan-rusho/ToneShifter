package com.aappultra56projihhmyroh.toneshifter.ui.saved

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.aappultra56projihhmyroh.toneshifter.databinding.FragmentSavedBinding
import com.aappultra56projihhmyroh.toneshifter.ui.adapter.ToneShiftAdapter
import androidx.fragment.app.commit
import com.aappultra56projihhmyroh.toneshifter.R
import com.aappultra56projihhmyroh.toneshifter.ui.ViewDiffFragment
import com.aappultra56projihhmyroh.toneshifter.ui.ViewFullFragment
import com.aappultra56projihhmyroh.toneshifter.viewmodel.MainViewModel

import androidx.core.widget.addTextChangedListener
import com.aappultra56projihhmyroh.toneshifter.data.local.ToneShiftEntity

class SavedFragment : Fragment() {

    private var _binding: FragmentSavedBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: MainViewModel
    private lateinit var adapter: ToneShiftAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSavedBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(requireActivity())[MainViewModel::class.java]

        setupRecyclerView()
        setupObservers()
        setupSearch()
    }

    private fun setupSearch() {
        binding.searchEditText.addTextChangedListener {
            viewModel.savedShifts.value?.let { filterAndSubmitList(it) }
        }
    }

    private fun setupRecyclerView() {
        adapter = ToneShiftAdapter(
            onSaveClick = { item -> viewModel.unsaveShift(item) },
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
        binding.savedRecyclerView.layoutManager = LinearLayoutManager(context)
        binding.savedRecyclerView.adapter = adapter
    }

    private fun setupObservers() {
        viewModel.savedShifts.observe(viewLifecycleOwner) { saved ->
            filterAndSubmitList(saved)
            binding.collectionSizeText.text = "${saved.size} Saved Items"
        }
    }

    private fun filterAndSubmitList(saved: List<ToneShiftEntity>) {
        val query = binding.searchEditText.text.toString().trim()
        val filteredList = if (query.isEmpty()) {
            saved
        } else {
            saved.filter { 
                it.originalText.contains(query, ignoreCase = true) || 
                it.rewrittenText.contains(query, ignoreCase = true) ||
                it.selectedTones.contains(query, ignoreCase = true)
            }
        }
        adapter.submitList(filteredList)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}