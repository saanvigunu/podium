package com.saanvigunu.podium

import com.pico.spatial.ui.foundation.dsl.DefaultWindowContainer
import com.pico.spatial.ui.foundation.dsl.SpatialAppScope
import com.pico.spatial.ui.design.PicoTheme
import com.saanvigunu.podium.ui.PodiumHome

fun mainApp(scope: SpatialAppScope) =
    with(scope) {
        DefaultWindowContainer {
            PicoTheme {
                PodiumHome()
            }
        }
    }
