package com.remotku.app

import com.remotku.app.data.ir.ac.AcFan
import com.remotku.app.data.ir.ac.AcMode
import com.remotku.app.data.ir.ac.AcState
import com.remotku.app.data.update.UpdateChecker
import com.remotku.app.data.update.UpdateInfo
import com.remotku.app.domain.ir.IrKey
import com.remotku.app.ui.ir.FanVisualState
import com.remotku.app.ui.ir.after
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.io.IOException

class FanVisualStateTest {
    private fun FanVisualState.press(vararg keys: IrKey) = keys.fold(this) { s, k -> s.after(k) }

    @Test
    fun startsStillAndPowerTogglesWithRememberedSpeed() {
        val off = FanVisualState()
        assertFalse(off.isOn)
        val fast = off.press(IrKey.POWER, IrKey.SPEED_UP, IrKey.SPEED_UP)
        assertEquals(3, fast.speed)
        val stopped = fast.press(IrKey.POWER)
        assertEquals(0, stopped.speed)
        assertEquals(3, stopped.press(IrKey.POWER).speed)
    }

    @Test
    fun speedKeysClampAndCycle() {
        val s = FanVisualState().press(IrKey.SPEED_UP, IrKey.SPEED_UP, IrKey.SPEED_UP, IrKey.SPEED_UP)
        assertEquals(FanVisualState.MAX_SPEED, s.speed)
        assertEquals(1, s.press(IrKey.SPEED_DOWN, IrKey.SPEED_DOWN, IrKey.SPEED_DOWN).speed)
        assertEquals(1, s.press(IrKey.FAN_SPEED).speed)
        assertEquals(0, FanVisualState().press(IrKey.SPEED_DOWN).speed)
        assertEquals(0, s.press(IrKey.POWER_OFF).speed)
        assertEquals(2, FanVisualState().press(IrKey.NUM_2).speed)
        assertEquals(3, FanVisualState().press(IrKey.TURBO).speed)
        assertEquals(s, s.press(IrKey.SWING, IrKey.TIMER))
    }
}

class CapturedAcStateTest {
    @Test
    fun followsPressedKeys() {
        val s = AcState().after(IrKey.POWER).after(IrKey.HEAT).after(IrKey.TEMP_UP).after(IrKey.FAN_SPEED)
        assertTrue(s.power)
        assertEquals(AcMode.HEAT, s.mode)
        assertEquals(25, s.temperature)
        assertEquals(AcFan.LOW, s.fan)
        assertFalse(s.after(IrKey.POWER_OFF).power)
        assertEquals(30, AcState(temperature = 30).after(IrKey.TEMP_UP).temperature)
        assertEquals(AcMode.DRY, AcState(mode = AcMode.COOL).after(IrKey.MODE).mode)
    }
}

class UpdateCheckerTest {
    private val manifest = """{"versionCode":2,"versionName":"1.1.0","url":"https://168.110.216.189.sslip.io/unduh/Remotku.apk","notes":"x","extra":1}"""

    @Test
    fun parsesManifestAndOnlyOffersNewerHttpsBuilds() {
        val info = UpdateChecker.parse(manifest)
        assertEquals(UpdateInfo(2, "1.1.0", "https://168.110.216.189.sslip.io/unduh/Remotku.apk", "x"), info)
        assertEquals(info, UpdateChecker.newerThan(info, 1))
        assertNull(UpdateChecker.newerThan(info, 2))
        assertNull(UpdateChecker.newerThan(info.copy(url = "http://example.com/a.apk"), 1))
    }

    @Test
    fun networkFailureIsAFailedResultNotACrash() = runTest {
        val result = UpdateChecker(fetch = { throw IOException("offline") }).check(1)
        assertTrue(result.isFailure)
        assertNull(UpdateChecker(fetch = { manifest }).check(2).getOrThrow())
    }

    @Test
    fun sampleServerManifestIsValid() {
        val sample = File("../server/remotku-version.json").takeIf { it.exists() } ?: File("server/remotku-version.json")
        val info = UpdateChecker.parse(sample.readText())
        assertEquals(BuildConfig.VERSION_CODE, info.versionCode)
        assertEquals(BuildConfig.VERSION_NAME, info.versionName)
        assertTrue(info.url.startsWith("https://"))
    }
}
