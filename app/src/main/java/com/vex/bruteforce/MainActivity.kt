package com.vex.bruteforce

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.vex.bruteforce.databinding.ActivityMainBinding
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: BruteForceViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[BruteForceViewModel::class.java]

        setupObservers()
        setupListeners()

        val lastCode = viewModel.loadLastCode()
        binding.etStartCode.setText(lastCode.toString())
    }

    private fun setupObservers() {
        lifecycleScope.launch {
            viewModel.currentCode.collectLatest { code ->
                binding.tvCurrentCode.text = "Текущий код: $code"
            }
        }

        lifecycleScope.launch {
            viewModel.status.collectLatest { status ->
                binding.tvStatus.text = "Статус: $status"
            }
        }

        lifecycleScope.launch {
            viewModel.log.collectLatest { log ->
                binding.tvLog.text = log
            }
        }

        lifecycleScope.launch {
            viewModel.isRunning.collectLatest { isRunning ->
                binding.btnStart.isEnabled = !isRunning
                binding.btnStop.isEnabled = isRunning
            }
        }
    }

    private fun setupListeners() {
        binding.btnStart.setOnClickListener {
            val startCode = binding.etStartCode.text.toString().toIntOrNull() ?: 0
            val endCode = binding.etEndCode.text.toString().toIntOrNull() ?: 99999

            if (startCode > endCode) {
                Toast.makeText(this, "Начальный код не может быть больше конечного", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.startBruteForce(startCode, endCode)
        }

        binding.btnStop.setOnClickListener {
            viewModel.stopBruteForce()
        }
    }
}
