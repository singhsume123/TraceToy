package com.example.tracetoy

import android.os.Bundle
import android.os.Trace
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Trace startup initialization
        Trace.beginSection("StartupInit")
        simulateStartupWork()
        Trace.endSection()

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    TraceToyApp()
                }
            }
        }
    }

    private fun simulateStartupWork() {
        // Simulate some initialization work
        Thread.sleep(100)
        val result = (1..1000).map { it * 2 }.sum()
    }
}

@Composable
fun TraceToyApp() {
    var backgroundLoadEnabled by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    // Background churn when enabled
    LaunchedEffect(backgroundLoadEnabled) {
        if (backgroundLoadEnabled) {
            while (backgroundLoadEnabled) {
                Trace.beginSection("BG#churn")
                delay(50)
                val result = (1..10000).map { it * Random.nextInt() }.sum()
                Trace.endSection()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "TraceToy - Perfetto Test App",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // UI Stall Button
        Button(
            onClick = {
                Trace.beginSection("UI#stall_button_click")
                Thread.sleep(200) // Intentional UI thread stall
                Trace.endSection()
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        ) {
            Text("UI Stall (200ms)")
        }

        // Background Load Toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Background Load")
            Switch(
                checked = backgroundLoadEnabled,
                onCheckedChange = { backgroundLoadEnabled = it }
            )
        }

        Divider(modifier = Modifier.padding(vertical = 8.dp))

        Text(
            text = "Scrollable List (generates frames):",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Scrollable list to generate frame rendering
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items((1..100).toList()) { index ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        Text("List Item $index")
                    }
                }
            }
        }
    }
}
