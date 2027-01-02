package com.animite.baselineprofile

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import androidx.test.uiautomator.Direction
import com.animite.baselineprofile.ext.waitFor
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@LargeTest
class BaselineProfileGenerator {

    @get:Rule
    val rule = BaselineProfileRule()

    @Test
    fun startup() {
        rule.collect(
            packageName = "com.imashnake.animite",
            includeInStartupProfile = true,
            profileBlock = {
                pressHome()
                startActivityAndWait()
            }
        )
    }

    @Test
    fun scrollAndOpenMedia() = rule.collect(
        packageName = "com.imashnake.animite",
        includeInStartupProfile = false,
        profileBlock = {
            pressHome()
            startActivityAndWait()

            val homeScreen = waitFor("home")
            with(homeScreen) {
                setGestureMargin(device.displayWidth / 5)
                fling(Direction.DOWN)
                fling(Direction.UP)
            }

            waitFor("media_card").click()
            val mediaPage = waitFor("media_page")
            with(mediaPage) {
                setGestureMargin(device.displayWidth / 5)
                fling(Direction.DOWN)
                fling(Direction.UP)
            }
        }
    )
}
