package com.animite.baselineprofile

import androidx.benchmark.macro.BaselineProfileMode
import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.ExperimentalMetricApi
import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.TraceSectionMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import androidx.test.uiautomator.Direction
import com.animite.baselineprofile.ext.waitFor
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@LargeTest
class ScrollBenchmarks {

    @get:Rule
    val rule = MacrobenchmarkRule()

    @Test
    fun scrollCompilationNone() =
        benchmark(CompilationMode.None())

    @Test
    fun scrollCompilationBaselineProfiles() =
        benchmark(CompilationMode.Partial(BaselineProfileMode.Require))

    @OptIn(ExperimentalMetricApi::class)
    private fun benchmark(compilationMode: CompilationMode) {
        rule.measureRepeated(
            packageName = "com.imashnake.animite",
            metrics = listOf(
                FrameTimingMetric(),
                TraceSectionMetric("Recomposer:recompose", TraceSectionMetric.Mode.Sum),
            ),
            compilationMode = compilationMode,
            iterations = 10,
            setupBlock = {
                killProcess()
                pressHome()
                startActivityAndWait()
                waitFor("media_card").click()
                waitFor("media_page")
                Thread.sleep(1_000)
            },
            measureBlock = {
                val mediaPage = waitFor("media_page")
                with(mediaPage) {
                    setGestureMargin(device.displayWidth / 5)
                    fling(Direction.DOWN)
                    fling(Direction.UP)
                }
            }
        )
    }
}
