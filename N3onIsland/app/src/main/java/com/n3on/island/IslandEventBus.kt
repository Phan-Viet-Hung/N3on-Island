package com.n3on.island

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

object IslandEventBus {
    private val _state = MutableStateFlow(IslandState())
    val state: StateFlow<IslandState> = _state.asStateFlow()

    fun toggleExpanded() {
        _state.update { it.copy(expanded = !it.expanded, visible = true) }
    }

    fun setExpanded(expanded: Boolean) {
        _state.update { it.copy(expanded = expanded, visible = true) }
    }

    fun setVisible(visible: Boolean) {
        _state.update { it.copy(visible = visible) }
    }

    fun pushMedia(track: String, artist: String, progress: Float) {
        _state.update {
            it.copy(
                visible = true,
                mode = IslandMode.MEDIA,
                badge = "AUDIO",
                title = track,
                subtitle = "$artist • ${(progress * 100).toInt()}%",
                progress = progress.coerceIn(0f, 1f),
                primaryActionLabel = if (it.isPaused) "Resume" else "Pause"
            )
        }
    }

    fun pushTimer(label: String, remainingSeconds: Int, totalSeconds: Int) {
        val safeTotal = totalSeconds.coerceAtLeast(1)
        val clampedRem = remainingSeconds.coerceAtLeast(0)
        val mins = clampedRem / 60
        val secs = clampedRem % 60
        val ratio = 1f - (clampedRem.toFloat() / safeTotal.toFloat())
        _state.update {
            it.copy(
                visible = true,
                mode = IslandMode.TIMER,
                badge = String.format("%02d:%02d", mins, secs),
                title = label,
                subtitle = "Timer active • ${clampedRem}s left",
                progress = ratio.coerceIn(0f, 1f),
                primaryActionLabel = "+30s"
            )
        }
    }

    fun pushAlert(title: String, detail: String) {
        _state.update {
            it.copy(
                visible = true,
                expanded = true,
                mode = IslandMode.ALERT,
                badge = "ALERT",
                title = title,
                subtitle = detail,
                progress = 1f,
                primaryActionLabel = "Ack"
            )
        }
    }

    fun triggerPrimaryAction() {
        _state.update { current ->
            when (current.mode) {
                IslandMode.MEDIA -> {
                    val nextPaused = !current.isPaused
                    current.copy(
                        isPaused = nextPaused,
                        primaryActionLabel = if (nextPaused) "Resume" else "Pause",
                        subtitle = if (nextPaused) "Paused" else "Playing"
                    )
                }
                IslandMode.TIMER -> {
                    val newSubtitle = "${current.subtitle} (+30s added)"
                    current.copy(subtitle = newSubtitle)
                }
                IslandMode.ALERT -> {
                    current.copy(expanded = false, badge = "OK", subtitle = "Acknowledged")
                }
            }
        }
    }
}
