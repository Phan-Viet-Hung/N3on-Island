package com.n3on.island

enum class IslandMode {
    MEDIA,
    TIMER,
    ALERT
}

data class IslandState(
    val visible: Boolean = true,
    val expanded: Boolean = false,
    val mode: IslandMode = IslandMode.MEDIA,
    val badge: String = "LIVE",
    val title: String = "Synthwave Core — N3ON Mix",
    val subtitle: String = "Playing • 02:14 / 04:00",
    val progress: Float = 0.56f,
    val primaryActionLabel: String = "Pause",
    val isPaused: Boolean = false
)
