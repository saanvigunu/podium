package com.saanvigunu.podium.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.saanvigunu.podium.stage.AudienceStageView

@Composable
fun PodiumHome(vm: PodiumViewModel = viewModel()) {
    val audienceSize by vm.audienceSize.collectAsState()
    val practicing by vm.practicing.collectAsState()
    val elapsed by vm.elapsedSec.collectAsState()
    val feedback by vm.feedback.collectAsState()
    val coachConfig by vm.coachConfig.collectAsState()
    val coachState by vm.coachState.collectAsState()

    Column(modifier = Modifier.padding(24.dp).fillMaxWidth()) {
        com.pico.spatial.ui.design.Text(
            text = "Podium",
            fontSize = 36.sp,
            fontWeight = FontWeight.W700
        )
        com.pico.spatial.ui.design.Text(
            text = "Practice your pitch in front of a virtual audience",
            fontSize = 16.sp
        )
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            com.pico.spatial.ui.design.Text("Audience:", fontSize = 16.sp)
            listOf(3, 6, 9).forEach { n ->
                com.pico.spatial.ui.design.Button(
                    onClick = { vm.setAudienceSize(n) },
                    enabled = !practicing
                ) { com.pico.spatial.ui.design.Text(if (n == audienceSize) "[$n]" else "$n") }
            }
            com.pico.spatial.ui.design.Button(
                onClick = { if (practicing) vm.stopPractice() else vm.startPractice() }
            ) { com.pico.spatial.ui.design.Text(if (practicing) "Stop" else "Start Practice") }
            com.pico.spatial.ui.design.Text(
                text = "%d:%02d".format(elapsed / 60, elapsed % 60),
                fontSize = 20.sp,
                fontWeight = FontWeight.W600
            )
        }
        Spacer(Modifier.height(16.dp))
        AudienceStageView(vm)
        feedback?.let {
            Spacer(Modifier.height(12.dp))
            com.pico.spatial.ui.design.Text(
                text = "Session: ${it.durationSec}s - speaking %.0fs - ${it.pauseCount} pauses".format(it.speakingSec),
                fontSize = 16.sp
            )
            if (it.summary.isNotEmpty()) {
                com.pico.spatial.ui.design.Text(it.summary, fontSize = 14.sp)
            }
        }

        Spacer(Modifier.height(20.dp))
        com.pico.spatial.ui.design.Text(
            text = "AI Coach (optional)",
            fontSize = 22.sp,
            fontWeight = FontWeight.W700
        )
        com.pico.spatial.ui.design.Text(
            text = "Works offline with local analysis. Add an OpenAI-compatible API key for deeper feedback.",
            fontSize = 13.sp
        )
        Spacer(Modifier.height(8.dp))
        var baseUrl by remember(coachConfig.baseUrl) { mutableStateOf(coachConfig.baseUrl) }
        var apiKey by remember(coachConfig.apiKey) { mutableStateOf(coachConfig.apiKey) }
        var model by remember(coachConfig.model) { mutableStateOf(coachConfig.model) }
        com.pico.spatial.ui.design.Text("Base URL", fontSize = 13.sp)
        com.pico.spatial.ui.design.TextField(baseUrl, { baseUrl = it }, Modifier.fillMaxWidth())
        Spacer(Modifier.height(6.dp))
        com.pico.spatial.ui.design.Text("API Key", fontSize = 13.sp)
        com.pico.spatial.ui.design.TextField(apiKey, { apiKey = it }, Modifier.fillMaxWidth())
        Spacer(Modifier.height(6.dp))
        com.pico.spatial.ui.design.Text("Model", fontSize = 13.sp)
        com.pico.spatial.ui.design.TextField(model, { model = it }, Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        com.pico.spatial.ui.design.Text("Paste a transcript (optional, for content feedback)", fontSize = 13.sp)
        var transcript by remember { mutableStateOf("") }
        com.pico.spatial.ui.design.TextField(transcript, { transcript = it }, Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            com.pico.spatial.ui.design.Button(
                onClick = {
                    vm.saveCoachConfig(
                        com.saanvigunu.podium.coach.CoachConfig(baseUrl, apiKey, model)
                    )
                }
            ) { com.pico.spatial.ui.design.Text("Save Settings") }
            com.pico.spatial.ui.design.Button(
                onClick = { vm.requestCoachFeedback(transcript) },
                enabled = feedback != null && coachState != "loading"
            ) { com.pico.spatial.ui.design.Text(if (coachState == "loading") "Thinking..." else "Ask AI Coach") }
        }
        if (coachState.isNotEmpty() && coachState != "loading") {
            Spacer(Modifier.height(8.dp))
            com.pico.spatial.ui.design.Text(coachState, fontSize = 14.sp)
        }
    }
}
