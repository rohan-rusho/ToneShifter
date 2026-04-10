package com.aappultra56projihhmyroh.toneshifter.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.style.BackgroundColorSpan
import android.text.style.ForegroundColorSpan
import android.text.style.StrikethroughSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.aappultra56projihhmyroh.toneshifter.databinding.FragmentViewDiffBinding
import com.github.difflib.DiffUtils
import com.github.difflib.patch.DeltaType

class ViewDiffFragment : Fragment() {

    private var _binding: FragmentViewDiffBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentViewDiffBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val original = arguments?.getString("original") ?: ""
        val rewritten = arguments?.getString("rewritten") ?: ""
        
        setupDiffView(original, rewritten)
        
        binding.backButton.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
        
        binding.copyButton.setOnClickListener {
            val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("Rewritten Text", rewritten)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupDiffView(original: String, rewritten: String) {
        val originalList = original.split(" ")
        val rewrittenList = rewritten.split(" ")
        
        val patch = DiffUtils.diff(originalList, rewrittenList)
        val builder = SpannableStringBuilder()
        
        var currentIdx = 0
        
        // This is a simplified approach to visualize diffs with colors
        // For a more complex layout, we'd iterate through deltas more carefully
        val deltas = patch.deltas
        
        // Construct the display text by showing what changed
        // We'll show the rewritten text but highlight changes
        
        var lastOriginalPos = 0
        
        for (delta in deltas) {
            // Append unchanged part before this delta
            val unchanged = originalList.subList(lastOriginalPos, delta.source.position)
            unchanged.forEach { 
                builder.append(it).append(" ") 
            }
            
            when (delta.type) {
                DeltaType.INSERT -> {
                    val start = builder.length
                    delta.target.lines.forEach { builder.append(it).append(" ") }
                    builder.setSpan(BackgroundColorSpan(Color.parseColor("#D1FAE5")), start, builder.length, 0) // Green bg
                    builder.setSpan(ForegroundColorSpan(Color.parseColor("#065F46")), start, builder.length, 0) // Dark green text
                }
                DeltaType.DELETE -> {
                    val start = builder.length
                    delta.source.lines.forEach { builder.append(it).append(" ") }
                    builder.setSpan(BackgroundColorSpan(Color.parseColor("#FEE2E2")), start, builder.length, 0) // Red bg
                    builder.setSpan(ForegroundColorSpan(Color.parseColor("#991B1B")), start, builder.length, 0) // Dark red text
                    builder.setSpan(StrikethroughSpan(), start, builder.length, 0)
                }
                DeltaType.CHANGE -> {
                    // Source (Deleted)
                    val startDel = builder.length
                    delta.source.lines.forEach { builder.append(it).append(" ") }
                    builder.setSpan(BackgroundColorSpan(Color.parseColor("#FEE2E2")), startDel, builder.length, 0)
                    builder.setSpan(ForegroundColorSpan(Color.parseColor("#991B1B")), startDel, builder.length, 0)
                    builder.setSpan(StrikethroughSpan(), startDel, builder.length, 0)
                    
                    // Target (Inserted)
                    val startIns = builder.length
                    delta.target.lines.forEach { builder.append(it).append(" ") }
                    builder.setSpan(BackgroundColorSpan(Color.parseColor("#D1FAE5")), startIns, builder.length, 0)
                    builder.setSpan(ForegroundColorSpan(Color.parseColor("#065F46")), startIns, builder.length, 0)
                }
                else -> {}
            }
            lastOriginalPos = delta.source.position + delta.source.size()
        }
        
        // Append remaining unchanged parts
        if (lastOriginalPos < originalList.size) {
            val remaining = originalList.subList(lastOriginalPos, originalList.size)
            remaining.forEach { builder.append(it).append(" ") }
        }
        
        binding.diffText.text = builder
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}