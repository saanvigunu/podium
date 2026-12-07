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
    }
}
