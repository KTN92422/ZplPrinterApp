package com.sirket.zplprintmanager

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.findNavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.sirket.zplprintmanager.data.repository.LabelRepository
import com.sirket.zplprintmanager.databinding.ActivityMainBinding
import com.sirket.zplprintmanager.worker.LogCleanupWorker
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var appBarConfiguration: AppBarConfiguration

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Assets'ten etiketleri yükle
        LabelRepository.loadLabelsFromAssets(this)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

//        val navController = findNavController(R.id.nav_host_fragment)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        appBarConfiguration = AppBarConfiguration(
            setOf(
                R.id.printFragment,
                R.id.printerListFragment,
                R.id.historyFragment
            )
        )
        setupActionBarWithNavController(navController, appBarConfiguration)

        binding.bottomNavigationView.setupWithNavController(navController)

        // WorkManager setup - Her gün log temizleme işi
        setupLogCleanupWork()
    }

    private fun setupLogCleanupWork() {
        val logCleanupWorkRequest = PeriodicWorkRequestBuilder<LogCleanupWorker>(
            1, // Interval
            TimeUnit.DAYS // Unit
        ).build()

        WorkManager.getInstance(applicationContext).enqueueUniquePeriodicWork(
            "log_cleanup_work",
            androidx.work.ExistingPeriodicWorkPolicy.KEEP,
            logCleanupWorkRequest
        )
    }

    override fun onSupportNavigateUp(): Boolean {
        val navController = findNavController(R.id.nav_host_fragment)
        return navController.navigateUp(appBarConfiguration) ||
                super.onSupportNavigateUp()
    }
}