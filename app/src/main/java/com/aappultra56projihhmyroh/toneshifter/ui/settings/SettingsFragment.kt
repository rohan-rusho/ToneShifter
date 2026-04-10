package com.aappultra56projihhmyroh.toneshifter.ui.settings

import android.content.Context
import android.os.*
import android.view.HapticFeedbackConstants
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.aappultra56projihhmyroh.toneshifter.databinding.FragmentSettingsBinding
import com.aappultra56projihhmyroh.toneshifter.viewmodel.MainViewModel
import com.aappultra56projihhmyroh.toneshifter.R

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: MainViewModel

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(requireActivity())[MainViewModel::class.java]

        setupActions()
        setupHapticFeedback()
    }

    private fun setupHapticFeedback() {
        binding.hapticSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                binding.hapticSwitch.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            }
        }
    }

    private fun setupActions() {
        binding.privacyPolicy.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            openInfoDetail(getString(R.string.title_privacy_policy), getString(R.string.privacy_policy_content))
        }

        binding.termsOfService.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            openInfoDetail(getString(R.string.title_terms_of_service), getString(R.string.terms_of_service_content))
        }

        binding.contactSupport.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            openInfoDetail(getString(R.string.title_contact_support), getString(R.string.contact_support_content))
        }

        binding.clearHistoryButton.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            showConfirmationDialog(
                getString(R.string.confirm_clear_history_title),
                getString(R.string.confirm_clear_history_msg)
            ) {
                viewModel.clearHistory()
                Toast.makeText(context, getString(R.string.history_cleared), Toast.LENGTH_SHORT).show()
            }
        }

        binding.deleteAllButton.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            showConfirmationDialog(
                getString(R.string.confirm_delete_all_title),
                getString(R.string.confirm_delete_all_msg)
            ) {
                viewModel.deleteAllData()
                Toast.makeText(context, getString(R.string.all_data_deleted), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun openInfoDetail(title: String, content: String) {
        val fragment = InfoDetailFragment().apply {
            arguments = Bundle().apply {
                putString("title", title)
                putString("content", content)
            }
        }
        parentFragmentManager.beginTransaction()
            .setCustomAnimations(R.anim.slide_in_bottom, R.anim.fade_out, R.anim.fade_in, R.anim.slide_out_bottom)
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
        
        // Ensure fragment container is visible
        activity?.findViewById<View>(R.id.fragment_container)?.visibility = View.VISIBLE
    }

    private fun showConfirmationDialog(title: String, message: String, onConfirm: () -> Unit) {
        AlertDialog.Builder(requireContext())
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton(getString(R.string.label_delete)) { _, _ -> onConfirm() }
            .setNegativeButton(getString(R.string.label_cancel), null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}