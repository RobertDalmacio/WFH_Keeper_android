package com.example.wfh_keeper_android.ui.dialogs

import android.app.DatePickerDialog
import android.app.Dialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import com.example.wfh_keeper_android.data.Event
import com.example.wfh_keeper_android.databinding.DialogAddEventBinding
import java.text.SimpleDateFormat
import java.util.*

class AddEventDialog(private val onEventCreated: (Event) -> Unit) : DialogFragment() {

    private var _binding: DialogAddEventBinding? = null
    private val binding get() = _binding!!

    private var selectedDate: Calendar = Calendar.getInstance()
    private var selectedStartTime: Calendar = Calendar.getInstance()
    private var selectedEndTime: Calendar = Calendar.getInstance()

    private val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    private val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        _binding = DialogAddEventBinding.inflate(layoutInflater)

        // Initialize with default times
        selectedStartTime.set(Calendar.HOUR_OF_DAY, 9)
        selectedStartTime.set(Calendar.MINUTE, 0)
        selectedEndTime.set(Calendar.HOUR_OF_DAY, 10)
        selectedEndTime.set(Calendar.MINUTE, 0)

        setupClickListeners()
        updateDateTimeDisplays()

        return AlertDialog.Builder(requireContext())
            .setView(binding.root)
            .create()
    }

    private fun setupClickListeners() {
        binding.btnSelectDate.setOnClickListener {
            showDatePicker()
        }

        binding.btnSelectStartTime.setOnClickListener {
            showStartTimePicker()
        }

        binding.btnSelectEndTime.setOnClickListener {
            showEndTimePicker()
        }

        binding.btnSaveEvent.setOnClickListener {
            saveEvent()
        }

        binding.btnCancel.setOnClickListener {
            dismiss()
        }
    }

    private fun showDatePicker() {
        DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                selectedDate.set(year, month, dayOfMonth)
                selectedStartTime.set(Calendar.YEAR, year)
                selectedStartTime.set(Calendar.MONTH, month)
                selectedStartTime.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                selectedEndTime.set(Calendar.YEAR, year)
                selectedEndTime.set(Calendar.MONTH, month)
                selectedEndTime.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                updateDateTimeDisplays()
            },
            selectedDate.get(Calendar.YEAR),
            selectedDate.get(Calendar.MONTH),
            selectedDate.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun showStartTimePicker() {
        TimePickerDialog(
            requireContext(),
            { _, hourOfDay, minute ->
                selectedStartTime.set(Calendar.HOUR_OF_DAY, hourOfDay)
                selectedStartTime.set(Calendar.MINUTE, minute)
                
                // Auto-adjust end time to be 1 hour later
                selectedEndTime.timeInMillis = selectedStartTime.timeInMillis + (60 * 60 * 1000)
                updateDateTimeDisplays()
            },
            selectedStartTime.get(Calendar.HOUR_OF_DAY),
            selectedStartTime.get(Calendar.MINUTE),
            false
        ).show()
    }

    private fun showEndTimePicker() {
        TimePickerDialog(
            requireContext(),
            { _, hourOfDay, minute ->
                selectedEndTime.set(Calendar.HOUR_OF_DAY, hourOfDay)
                selectedEndTime.set(Calendar.MINUTE, minute)
                updateDateTimeDisplays()
            },
            selectedEndTime.get(Calendar.HOUR_OF_DAY),
            selectedEndTime.get(Calendar.MINUTE),
            false
        ).show()
    }

    private fun updateDateTimeDisplays() {
        binding.btnSelectDate.text = dateFormat.format(selectedDate.time)
        binding.btnSelectStartTime.text = timeFormat.format(selectedStartTime.time)
        binding.btnSelectEndTime.text = timeFormat.format(selectedEndTime.time)
    }

    private fun saveEvent() {
        val title = binding.editEventTitle.text.toString().trim()
        val description = binding.editEventDescription.text.toString().trim()
        val location = binding.editEventLocation.text.toString().trim()

        // Validate input
        if (title.isEmpty()) {
            Toast.makeText(context, "Please enter an event title", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedEndTime.timeInMillis <= selectedStartTime.timeInMillis) {
            Toast.makeText(context, "End time must be after start time", Toast.LENGTH_SHORT).show()
            return
        }

        // Create event
        val event = Event(
            title = title,
            description = description,
            startTime = selectedStartTime.timeInMillis,
            endTime = selectedEndTime.timeInMillis,
            location = location
        )

        onEventCreated(event)
        dismiss()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}