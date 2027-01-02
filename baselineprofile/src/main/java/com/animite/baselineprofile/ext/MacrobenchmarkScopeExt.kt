package com.animite.baselineprofile.ext

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Until

internal fun MacrobenchmarkScope.waitFor(tag: String) = checkNotNull(
    device.wait(
        Until.findObject(By.res(tag)),
        10_000
    )
) { "Couldn't find element with tag: $tag" }
