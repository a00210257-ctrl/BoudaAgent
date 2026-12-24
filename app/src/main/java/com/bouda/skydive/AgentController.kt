package com.bouda.skydive

object AgentController {
    @Volatile
    var isKillSwitchActive: Boolean = false

    fun triggerStop() {
        isKillSwitchActive = true
    }

    fun reset() {
        isKillSwitchActive = false
    }
}
