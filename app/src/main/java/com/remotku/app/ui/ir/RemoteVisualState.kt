package com.remotku.app.ui.ir

import com.remotku.app.data.ir.ac.AcFan
import com.remotku.app.data.ir.ac.AcMode
import com.remotku.app.data.ir.ac.AcState
import com.remotku.app.domain.ir.IrKey

/**
 * IR is one-way, so per-key remotes have no real device state. These reducers derive what the
 * animations show from the keys pressed on the current screen.
 */
data class FanVisualState(val speed: Int = 0, val lastSpeed: Int = 1) {
    val isOn: Boolean get() = speed > 0

    companion object {
        const val MAX_SPEED = 3

        fun speedLabel(speed: Int): String = when (speed) {
            0 -> "Mati"
            1 -> "Pelan"
            2 -> "Sedang"
            else -> "Kencang"
        }
    }
}

fun FanVisualState.after(key: IrKey): FanVisualState {
    fun on(level: Int) = level.coerceIn(1, FanVisualState.MAX_SPEED).let { FanVisualState(speed = it, lastSpeed = it) }
    return when (key) {
        IrKey.POWER, IrKey.START -> if (isOn) copy(speed = 0) else on(lastSpeed)
        IrKey.POWER_ON -> if (isOn) this else on(lastSpeed)
        IrKey.POWER_OFF -> copy(speed = 0)
        IrKey.SPEED_UP -> on(speed + 1)
        IrKey.SPEED_DOWN -> if (isOn) on(speed - 1) else this
        IrKey.FAN_SPEED -> on(if (!isOn) lastSpeed else speed % FanVisualState.MAX_SPEED + 1)
        IrKey.TURBO -> on(FanVisualState.MAX_SPEED)
        IrKey.NUM_1 -> on(1)
        IrKey.NUM_2 -> on(2)
        IrKey.NUM_3, IrKey.NUM_4, IrKey.NUM_5 -> on(3)
        else -> this
    }
}

private val MODE_CYCLE = listOf(AcMode.COOL, AcMode.DRY, AcMode.FAN, AcMode.HEAT, AcMode.AUTO)
private val FAN_CYCLE = listOf(AcFan.AUTO, AcFan.LOW, AcFan.MEDIUM, AcFan.HIGH)

/** Estimated AC state for captured (per-key) AC remotes; stateful protocols use the real [AcState]. */
fun AcState.after(key: IrKey, minTemp: Int = 16, maxTemp: Int = 30): AcState = when (key) {
    IrKey.POWER -> copy(power = !power)
    IrKey.POWER_ON -> copy(power = true)
    IrKey.POWER_OFF -> copy(power = false)
    IrKey.TEMP_UP -> copy(power = true, temperature = (temperature + 1).coerceIn(minTemp, maxTemp))
    IrKey.TEMP_DOWN -> copy(power = true, temperature = (temperature - 1).coerceIn(minTemp, maxTemp))
    IrKey.COOL -> copy(power = true, mode = AcMode.COOL)
    IrKey.HEAT -> copy(power = true, mode = AcMode.HEAT)
    IrKey.DRY -> copy(power = true, mode = AcMode.DRY)
    IrKey.AUTO -> copy(power = true, mode = AcMode.AUTO)
    IrKey.MODE -> copy(power = true, mode = MODE_CYCLE[(MODE_CYCLE.indexOf(mode) + 1) % MODE_CYCLE.size])
    IrKey.FAN_SPEED -> copy(power = true, fan = FAN_CYCLE[(FAN_CYCLE.indexOf(fan) + 1) % FAN_CYCLE.size])
    IrKey.SPEED_UP -> copy(power = true, fan = FAN_CYCLE[(FAN_CYCLE.indexOf(fan) + 1).coerceAtMost(FAN_CYCLE.lastIndex)])
    IrKey.SPEED_DOWN -> copy(power = true, fan = FAN_CYCLE[(FAN_CYCLE.indexOf(fan) - 1).coerceAtLeast(0)])
    IrKey.TURBO -> copy(power = true, fan = AcFan.HIGH)
    IrKey.SWING -> copy(power = true, swing = !swing)
    else -> this
}
