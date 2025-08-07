package com.example.wfh_keeper_android

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.example.wfh_keeper_android.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navView: BottomNavigationView = binding.navView
        val navController = findNavController(R.id.nav_host_fragment_activity_main)
        
        val appBarConfiguration = AppBarConfiguration(
            setOf(
                R.id.navigation_home, R.id.navigation_dashboard, R.id.navigation_events
            )
        )
        supportActionBar?.let {
            setupActionBarWithNavController(navController, appBarConfiguration)
        }
        
        navView.setupWithNavController(navController)
        
        handleWidgetNavigation(navView, navController)
    }
    
    override fun onNewIntent(intent: android.content.Intent?) {
        super.onNewIntent(intent)
        this.intent = intent
        
        val navView: BottomNavigationView = binding.navView
        val navController = findNavController(R.id.nav_host_fragment_activity_main)
        handleWidgetNavigation(navView, navController)
    }
    
    private fun handleWidgetNavigation(navView: BottomNavigationView, navController: androidx.navigation.NavController) {
        intent?.let { intent ->
            val navigateTo = intent.getStringExtra("navigate_to")
            if (navigateTo == "schedule_events") {
                navView.selectedItemId = R.id.navigation_events
                navController.navigate(R.id.navigation_events)
            }
        }
    }
}