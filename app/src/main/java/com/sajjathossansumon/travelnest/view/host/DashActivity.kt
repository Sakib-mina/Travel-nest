package com.sajjathossansumon.travelnest.view.host

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.sajjathossansumon.travelnest.databinding.ActivityDashBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class DashActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDashBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashBinding.inflate(layoutInflater)
        setContentView(binding.root)

    }
}