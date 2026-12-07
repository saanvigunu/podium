package com.saanvigunu.podium.stage

import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.math.Vector3
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.cos
import kotlin.math.sin

/** Loads a semicircle of audience avatars in front of the speaker. */
object AudienceStage {
    private const val AVATAR = "asset://pico_robot_animated.glb"
    private val AVATAR_SCALE = Vector3(0.0045f)

    /** Rebuilds [root] with [count] avatars in a semicircle of radius 1.2m in front of the user. */
    fun rebuild(root: Entity, count: Int, scope: CoroutineScope) {
        scope.launch {
            withContext(Dispatchers.Main) {
                root.getChildren().forEach { it.destroy(true) }
            }
            for (i in 0 until count) {
                val avatar = withContext(Dispatchers.IO) { Entity.load(AVATAR) }
                // semicircle from -70deg to +70deg in front of the speaker
                val angle = Math.toRadians(-70.0 + 140.0 * i / (count - 1).coerceAtLeast(1))
                val radius = 1.2f
                val x = (sin(angle) * radius).toFloat()
                val z = (-cos(angle) * radius).toFloat()
                withContext(Dispatchers.Main) {
                    root.addChild(avatar)
                    avatar.components[TransformComponent::class.java]?.apply {
                        setPosition(Vector3(x, -0.2f, z))
                        setScaleVector(AVATAR_SCALE)
                    }
                }
            }
        }
    }
}
