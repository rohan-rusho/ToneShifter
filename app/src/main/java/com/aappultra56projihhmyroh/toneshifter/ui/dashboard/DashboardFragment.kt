package com.aappultra56projihhmyroh.toneshifter.ui.dashboard

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.HapticFeedbackConstants
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.aappultra56projihhmyroh.toneshifter.R
import com.aappultra56projihhmyroh.toneshifter.databinding.FragmentDashboardBinding
import com.aappultra56projihhmyroh.toneshifter.viewmodel.MainViewModel
import com.google.android.material.chip.Chip
import com.google.android.material.tabs.TabLayout

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: MainViewModel

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(requireActivity())[MainViewModel::class.java]

        setupInput()
        setupToneSelection()
        setupObservers()
        setupActions()
    }

    private fun setupInput() {
        binding.inputEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val text = s?.toString() ?: ""
                viewModel.inputText.value = text
                binding.charCounter.text = "${text.length} / 2000"
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        viewModel.inputText.observe(viewLifecycleOwner) { text ->
            if (binding.inputEditText.text.toString() != text) {
                binding.inputEditText.setText(text)
            }
        }
    }

    private fun setupToneSelection() {
        val chipIds = listOf(
            binding.chipProfessional, binding.chipFormal,
            binding.chipFriendly, binding.chipGenZ, binding.chipConcise
        )

        chipIds.forEach { chip ->
            chip.setOnClickListener {
                val selected = viewModel.selectedTones.value?.toMutableList() ?: mutableListOf()
                val tone = chip.text.toString()
                
                if (chip.isChecked) {
                    if (selected.size >= 3) {
                        chip.isChecked = false
                        Toast.makeText(context, getString(R.string.max_tones_reached), Toast.LENGTH_SHORT).show()
                    } else {
                        selected.add(tone)
                    }
                } else {
                    selected.remove(tone)
                }
                viewModel.selectedTones.value = selected
            }
        }
    }

    private fun setupObservers() {
        viewModel.rewriteResult.observe(viewLifecycleOwner) { result ->
            if (result != null) {
                binding.resultText.text = result
                binding.resultText.typeface = android.graphics.Typeface.DEFAULT
                binding.resultCard.visibility = View.VISIBLE
                
                // Update dynamic chips in result
                binding.resultToneGroup.removeAllViews()
                viewModel.selectedTones.value?.forEach { tone ->
                    val chip = Chip(requireContext()).apply {
                        text = tone
                        isClickable = false
                        isCheckable = false
                        setChipBackgroundColorResource(R.color.gray_light)
                        setTextColor(resources.getColor(R.color.text_secondary, null))
                        setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_LabelSmall)
                    }
                    binding.resultToneGroup.addView(chip)
                }

                binding.resultCard.parent.requestLayout()
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.rewriteButton.isEnabled = !isLoading
            binding.rewriteButton.text = if (isLoading) "" else getString(R.string.rewrite_text)
        }

        viewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
        }
    }

    private fun setupActions() {
        binding.rewriteButton.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            viewModel.rewriteText()
        }

        binding.profileImage.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            val bottomNav = activity?.findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNav)
            bottomNav?.selectedItemId = R.id.navigation_settings
        }

        binding.copyButton.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            val text = binding.resultText.text.toString()
            val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText(getString(R.string.rewritten_text_label), text)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(context, getString(R.string.copied_to_clipboard), Toast.LENGTH_SHORT).show()
        }

        binding.shareButton.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            val text = binding.resultText.text.toString()
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
            startActivity(Intent.createChooser(intent, getString(R.string.share_via)))
        }

        binding.saveButton.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            val currentResult = viewModel.rewriteResult.value
            if (currentResult != null) {
                // Get the latest history item and save it
                viewModel.allHistory.value?.firstOrNull { it.rewrittenText == currentResult }?.let {
                    viewModel.saveShift(it)
                    Toast.makeText(context, getString(R.string.saved_to_collection), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}