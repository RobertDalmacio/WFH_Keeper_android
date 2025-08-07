package com.example.wfh_keeper_android.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.wfh_keeper_android.databinding.FragmentSettingsBinding
import com.example.wfh_keeper_android.ui.dialogs.TimePickerDialog

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    private lateinit var settingsViewModel: SettingsViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        
        settingsViewModel = ViewModelProvider(this, ViewModelProvider.AndroidViewModelFactory.getInstance(requireActivity().application))[SettingsViewModel::class.java]

        setupObservers()
        setupClickListeners()

        return binding.root
    }

    private fun setupObservers() {
        settingsViewModel.workDurationSeconds.observe(viewLifecycleOwner) { seconds ->
            binding.editWorkDuration.setText(settingsViewModel.getWorkDurationFormatted())
        }

        settingsViewModel.breakDurationSeconds.observe(viewLifecycleOwner) { seconds ->
            binding.editBreakDuration.setText(settingsViewModel.getBreakDurationFormatted())
        }

        settingsViewModel.repetitions.observe(viewLifecycleOwner) { reps ->
            binding.editRepetitions.setText(reps.toString())
        }
    }

    private fun setupClickListeners() {
        // Work duration picker
        binding.editWorkDuration.setOnClickListener {
            showDurationPicker(
                title = "Work Duration",
                currentSeconds = settingsViewModel.workDurationSeconds.value ?: 1500
            ) { minutes, seconds ->
                val totalSeconds = minutes * 60 + seconds
                settingsViewModel.updateWorkDuration(totalSeconds)
            }
        }

        // Break duration picker
        binding.editBreakDuration.setOnClickListener {
            showDurationPicker(
                title = "Break Duration",
                currentSeconds = settingsViewModel.breakDurationSeconds.value ?: 300
            ) { minutes, seconds ->
                val totalSeconds = minutes * 60 + seconds
                settingsViewModel.updateBreakDuration(totalSeconds)
            }
        }

        // Repetitions input
        binding.editRepetitions.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                val text = binding.editRepetitions.text.toString()
                val reps = text.toIntOrNull() ?: 4
                if (reps in 1..20) {
                    settingsViewModel.updateRepetitions(reps)
                } else {
                    binding.editRepetitions.setText("4")
                    Toast.makeText(context, "Repetitions must be between 1 and 20", Toast.LENGTH_SHORT).show()
                }
            }
        }

        // Save settings
        binding.btnSaveSettings.setOnClickListener {
            settingsViewModel.saveSettings()
            Toast.makeText(context, "Settings saved successfully!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showDurationPicker(
        title: String,
        currentSeconds: Int,
        onTimeSelected: (minutes: Int, seconds: Int) -> Unit
    ) {
        val currentMinutes = currentSeconds / 60
        val currentSecondsRemainder = currentSeconds % 60

        val dialog = TimePickerDialog(
            title = title,
            initialMinutes = currentMinutes,
            initialSeconds = currentSecondsRemainder,
            onTimeSelected = onTimeSelected
        )
        dialog.show(parentFragmentManager, "TimePickerDialog")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}