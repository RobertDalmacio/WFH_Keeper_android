package com.example.wfh_keeper_android.ui.dialogs

import android.app.Dialog
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import com.example.wfh_keeper_android.databinding.DialogTimePickerBinding

class TimePickerDialog(
    private val title: String,
    private val initialMinutes: Int = 25,
    private val initialSeconds: Int = 0,
    private val onTimeSelected: (minutes: Int, seconds: Int) -> Unit
) : DialogFragment() {

    private var _binding: DialogTimePickerBinding? = null
    private val binding get() = _binding!!

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        _binding = DialogTimePickerBinding.inflate(layoutInflater)

        setupPickers()
        setupClickListeners()

        return AlertDialog.Builder(requireContext())
            .setView(binding.root)
            .create()
    }

    private fun setupPickers() {
        binding.textPickerTitle.text = title

        // Setup minutes picker (0-60)
        binding.pickerMinutes.apply {
            minValue = 0
            maxValue = 60
            value = initialMinutes
            wrapSelectorWheel = false
        }

        // Setup seconds picker (0-59)
        binding.pickerSeconds.apply {
            minValue = 0
            maxValue = 59
            value = initialSeconds
            wrapSelectorWheel = true
        }
    }

    private fun setupClickListeners() {
        binding.btnOk.setOnClickListener {
            val minutes = binding.pickerMinutes.value
            val seconds = binding.pickerSeconds.value
            onTimeSelected(minutes, seconds)
            dismiss()
        }

        binding.btnCancel.setOnClickListener {
            dismiss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}