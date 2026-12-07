package com.saanvigunu.podium.stage

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewModelScope
import com.pico.spatial.ui.foundation.content.SpatialView
import com.pico.spatial.ui.foundation.layout.requiredDepth
import com.saanvigunu.podium.ui.PodiumViewModel

@Composable
fun AudienceStageView(vm: PodiumViewModel = viewModel()) {
    val size by vm.audienceSize.collectAsState()
    val version by vm.stageVersion.collectAsState()

    LaunchedEffect(version) {
        AudienceStage.rebuild(vm.audienceRoot, size, vm.viewModelScope)
    }

    SpatialView(
        modifier = Modifier.height(500.dp).fillMaxWidth().requiredDepth(120.dp),
        initial = { content, _ ->
            content.addEntity(vm.audienceRoot)
        }
    )
}
