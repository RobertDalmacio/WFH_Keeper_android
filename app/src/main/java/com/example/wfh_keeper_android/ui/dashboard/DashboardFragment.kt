package com.example.wfh_keeper_android.ui.dashboard

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.wfh_keeper_android.MainActivity
import com.example.wfh_keeper_android.R
import com.example.wfh_keeper_android.databinding.FragmentDashboardBinding
import com.example.wfh_keeper_android.repository.PomodoroRepository
import com.example.wfh_keeper_android.service.PomodoroTimerService

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    private lateinit var dashboardViewModel: DashboardViewModel
    private lateinit var pomodoroRepository: PomodoroRepository
    private lateinit var upcomingEventsAdapter: UpcomingEventsAdapter
    
    // Settings from repository
    private var totalRepetitions = 4
    private var workDurationSeconds = 25 * 60
    private var breakDurationSeconds = 5 * 60
    
    // Timer UI updates
    private var uiUpdateHandler = Handler(Looper.getMainLooper())
    private var uiUpdateRunnable: Runnable? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        
        dashboardViewModel = ViewModelProvider(this, ViewModelProvider.AndroidViewModelFactory.getInstance(requireActivity().application))[DashboardViewModel::class.java]
        pomodoroRepository = PomodoroRepository.getInstance(requireContext())

        setupUpcomingEventsRecyclerView()
        setupObservers()
        setupClickListeners()

        return binding.root
    }

    private fun setupObservers() {
        // Observe work duration changes
        dashboardViewModel.workDurationSeconds.observe(viewLifecycleOwner) { workSeconds ->
            workDurationSeconds = workSeconds
            updateWorkTimeDisplay(workSeconds)
        }

        // Observe break duration changes
        dashboardViewModel.breakDurationSeconds.observe(viewLifecycleOwner) { breakSeconds ->
            breakDurationSeconds = breakSeconds
            updateBreakTimeDisplay(breakSeconds)
        }

        // Observe repetitions changes
        dashboardViewModel.repetitions.observe(viewLifecycleOwner) { reps ->
            totalRepetitions = reps
            updateProgressDots(reps)
        }
        
        // Observe upcoming events
        dashboardViewModel.todayUpcomingEvents.observe(viewLifecycleOwner) { events ->
            updateUpcomingEvents(events)
        }
        
        // Observe current Pomodoro session
        pomodoroRepository.currentSession.observe(viewLifecycleOwner) { session ->
            if (session != null && session.isActive) {
                // Session is active - show active session UI
                binding.layoutNoSession.visibility = View.GONE
                binding.layoutActiveSession.visibility = View.VISIBLE
                
                // Update UI based on session state
                updateSessionUI(session)
                
                // Start periodic UI updates
                startPeriodicUIUpdates()
            } else {
                // No active session - show start button
                binding.layoutActiveSession.visibility = View.GONE
                binding.layoutNoSession.visibility = View.VISIBLE
                
                // Stop periodic updates
                stopPeriodicUIUpdates()
                
                // Reset progress dots and timer displays
                updateProgressDots(totalRepetitions)
                updateWorkTimeDisplay(workDurationSeconds)
                updateBreakTimeDisplay(breakDurationSeconds)
                
                // Initialize phase progress dots for no session state
                initializePhaseProgressDots()
            }
        }
    }
    
    private fun setupClickListeners() {
        binding.btnStartDefaultPomodoro.setOnClickListener {
            startPomodoroSession()
        }
        
        binding.btnPauseResume.setOnClickListener {
            val session = pomodoroRepository.currentSession.value
            if (session?.status == com.example.wfh_keeper_android.data.PomodoroSession.PomodoroStatus.PAUSED) {
                pomodoroRepository.resumeSession()
            } else {
                pomodoroRepository.pauseSession()
            }
        }
        
        binding.btnSkipPhase.setOnClickListener {
            pomodoroRepository.skipToNextPhase()
        }
        
        binding.btnStopSession.setOnClickListener {
            pomodoroRepository.endSession()
        }
        
        // Add Event button click listener
        binding.btnGoToEvents.setOnClickListener {
            navigateToEvents()
        }
    }

    private fun updateWorkTimeDisplay(workSeconds: Int) {
        val minutes = workSeconds / 60
        val seconds = workSeconds % 60
        binding.textWorkTime.text = String.format("%02d:%02d", minutes, seconds)
    }

    private fun updateBreakTimeDisplay(breakSeconds: Int) {
        val minutes = breakSeconds / 60
        val seconds = breakSeconds % 60
        binding.textBreakTime.text = String.format("%02d:%02d", minutes, seconds)
    }

    private fun updateProgressDots(repetitions: Int, currentCycle: Int = 1) {
        // Clear existing dots
        binding.layoutProgressDots.removeAllViews()
        
        // Create new dots based on repetitions
        for (i in 0 until repetitions) {
            val dot = View(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(24, 24).apply {
                    setMargins(8, 0, 8, 0)
                }
                background = if (i < currentCycle - 1) {
                    ContextCompat.getDrawable(requireContext(), R.drawable.progress_dot_active)
                } else {
                    ContextCompat.getDrawable(requireContext(), R.drawable.progress_dot)
                }
            }
            binding.layoutProgressDots.addView(dot)
        }
    }
    
    private fun updatePhaseProgressDots(session: com.example.wfh_keeper_android.data.PomodoroSession) {
        // Update work progress dots
        updateWorkProgressDots(session)
        
        // Update break progress dots  
        updateBreakProgressDots(session)
    }
    
    private fun updateWorkProgressDots(session: com.example.wfh_keeper_android.data.PomodoroSession) {
        binding.layoutWorkProgressDots.removeAllViews()
        
        // Work cycles completed depends on current phase:
        // - If in work phase: previous cycles completed (currentCycle - 1)  
        // - If in break phase: current work cycle is completed (currentCycle)
        val completedWorkCycles = if (session.isWorkTime) {
            session.currentCycle - 1
        } else {
            session.currentCycle
        }
        
        // Create dots for work cycles
        for (i in 0 until session.currentCycle) {
            val dot = View(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(16, 16).apply {
                    setMargins(4, 0, 4, 0)
                }
                background = if (i < completedWorkCycles) {
                    ContextCompat.getDrawable(requireContext(), R.drawable.progress_dot_active)
                } else {
                    ContextCompat.getDrawable(requireContext(), R.drawable.progress_dot)
                }
            }
            binding.layoutWorkProgressDots.addView(dot)
        }
    }
    
    private fun updateBreakProgressDots(session: com.example.wfh_keeper_android.data.PomodoroSession) {
        binding.layoutBreakProgressDots.removeAllViews()
        
        // Break cycles completed is always currentCycle - 1 because:
        // - Cycle 1: no breaks completed yet (work first)
        // - Cycle 2: 1 break completed (after first work phase)
        // - etc.
        val completedBreakCycles = session.currentCycle - 1
        
        // Create dots for break cycles based on current cycle (same as work dots)
        for (i in 0 until session.currentCycle) {
            val dot = View(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(16, 16).apply {
                    setMargins(4, 0, 4, 0)
                }
                background = if (i < completedBreakCycles) {
                    ContextCompat.getDrawable(requireContext(), R.drawable.progress_dot_active)
                } else {
                    ContextCompat.getDrawable(requireContext(), R.drawable.progress_dot)
                }
            }
            binding.layoutBreakProgressDots.addView(dot)
        }
    }
    
    private fun initializePhaseProgressDots() {
        // Clear work and break progress dots - show empty initially
        binding.layoutWorkProgressDots.removeAllViews()
        binding.layoutBreakProgressDots.removeAllViews()
        
        // When no session is active, show no phase progress dots
        // The dots will appear when a session starts
    }
    
    private fun startPomodoroSession() {
        // Start session using repository with current settings
        pomodoroRepository.startNewSession(workDurationSeconds, breakDurationSeconds, totalRepetitions)
        
        // Start the foreground service for notifications
        val serviceIntent = Intent(requireContext(), PomodoroTimerService::class.java).apply {
            action = PomodoroTimerService.ACTION_START_TIMER
        }
        requireContext().startForegroundService(serviceIntent)
    }
    
    private fun updateSessionUI(session: com.example.wfh_keeper_android.data.PomodoroSession) {
        // Update timer displays with remaining time
        val remainingMs = session.getRemainingTime()
        val remainingSeconds = (remainingMs / 1000).toInt()
        
        if (session.isWorkTime) {
            updateWorkTimeDisplay(remainingSeconds)
            updateBreakTimeDisplay(breakDurationSeconds)
        } else {
            updateWorkTimeDisplay(workDurationSeconds)
            updateBreakTimeDisplay(remainingSeconds)
        }
        
        // Update progress dots
        updateProgressDots(session.repetitions, session.currentCycle)
        
        // Update phase progress dots (work/break indicators)
        updatePhaseProgressDots(session)
        
        // Update pause/resume button
        updatePauseResumeButton(session)
    }
    
    private fun updatePauseResumeButton(session: com.example.wfh_keeper_android.data.PomodoroSession) {
        if (session.status == com.example.wfh_keeper_android.data.PomodoroSession.PomodoroStatus.PAUSED) {
            binding.btnPauseResume.text = "▶"
        } else {
            binding.btnPauseResume.text = "||"
        }
    }
    
    private fun startPeriodicUIUpdates() {
        // Stop any existing updates first
        stopPeriodicUIUpdates()
        
        uiUpdateRunnable = object : Runnable {
            override fun run() {
                val session = pomodoroRepository.currentSession.value
                if (session != null && session.isActive) {
                    // Update UI with current session state
                    updateSessionUI(session)
                    
                    // Schedule next update in 1 second
                    uiUpdateHandler.postDelayed(this, 1000)
                } else {
                    // Session ended, stop updates
                    stopPeriodicUIUpdates()
                }
            }
        }
        
        // Start the periodic updates
        uiUpdateHandler.post(uiUpdateRunnable!!)
    }
    
    private fun stopPeriodicUIUpdates() {
        uiUpdateRunnable?.let { runnable ->
            uiUpdateHandler.removeCallbacks(runnable)
            uiUpdateRunnable = null
        }
    }
    
    private fun setupUpcomingEventsRecyclerView() {
        upcomingEventsAdapter = UpcomingEventsAdapter(emptyList()) { event ->
            // Navigate to Schedule Events when an event is clicked
            navigateToEvents()
        }
        
        binding.recyclerUpcomingEvents.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = upcomingEventsAdapter
        }
    }
    
    private fun updateUpcomingEvents(events: List<com.example.wfh_keeper_android.data.Event>) {
        upcomingEventsAdapter.updateEvents(events)
        
        // Show/hide the appropriate views
        if (events.isEmpty()) {
            binding.recyclerUpcomingEvents.visibility = View.GONE
            binding.layoutNoEvents.visibility = View.VISIBLE
        } else {
            binding.layoutNoEvents.visibility = View.GONE
            binding.recyclerUpcomingEvents.visibility = View.VISIBLE
        }
    }
    
    private fun navigateToEvents() {
        // Use bottom navigation to switch to events tab
        // This ensures proper synchronization between navigation controller and bottom nav
        (activity as? MainActivity)?.let { mainActivity ->
            val bottomNavView = mainActivity.findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.nav_view)
            bottomNavView?.selectedItemId = R.id.navigation_events
        }
    }

    override fun onPause() {
        super.onPause()
        // Stop UI updates when fragment is not visible to save battery
        stopPeriodicUIUpdates()
    }
    
    override fun onResume() {
        super.onResume()
        // Resume UI updates when fragment becomes visible
        val session = pomodoroRepository.currentSession.value
        if (session != null && session.isActive) {
            startPeriodicUIUpdates()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        stopPeriodicUIUpdates()
        _binding = null
    }
}