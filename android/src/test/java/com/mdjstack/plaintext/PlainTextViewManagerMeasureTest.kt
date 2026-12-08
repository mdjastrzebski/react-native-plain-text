package com.mdjstack.plaintext

import android.content.Context
import com.facebook.react.bridge.JavaOnlyMap
import com.facebook.react.uimanager.DisplayMetricsHolder
import com.facebook.react.uimanager.PixelUtil
import com.facebook.yoga.YogaMeasureMode
import com.facebook.yoga.YogaMeasureOutput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
// Robolectric has no image for compileSdkVersion 36, so run on the newest it ships.
@Config(sdk = [Config.NEWEST_SDK])
// Line breaking needs real glyph advances.
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PlainTextViewManagerMeasureTest {
  private val context: Context
    get() = RuntimeEnvironment.getApplication()

  @Before
  fun setUp() {
    DisplayMetricsHolder.initDisplayMetricsIfNotInitialized(context)
  }

  private fun measure(
    width: Float,
    widthMode: YogaMeasureMode,
    text: String = "Hello world"
  ): Long =
    PlainTextViewManager().measure(
      context,
      null,
      JavaOnlyMap.of("text", text),
      null,
      width,
      widthMode,
      0f,
      YogaMeasureMode.UNDEFINED,
      null
    )

  // A parent that shrink-wraps the text passes its width back as the constraint, and
  // the px to DIP to px round trip can turn 122px into 121.99999px.
  @Test
  fun keepsOneLineAtItsOwnWidthMinusFloatError() {
    val intrinsic = measure(0f, YogaMeasureMode.UNDEFINED)
    val widthPx = Math.round(PixelUtil.toPixelFromDIP(YogaMeasureOutput.getWidth(intrinsic)))

    val constrained = measure(Math.nextDown(widthPx.toFloat()), YogaMeasureMode.AT_MOST)

    assertEquals(YogaMeasureOutput.getWidth(intrinsic), YogaMeasureOutput.getWidth(constrained), 0f)
    assertEquals(YogaMeasureOutput.getHeight(intrinsic), YogaMeasureOutput.getHeight(constrained), 0f)
  }

  // A fractional constraint is a real box, not float noise: the width must not
  // exceed it, as with RN's floor() in TextLayoutManager.createLayout.
  @Test
  fun neverReportsMoreThanAFractionalConstraint() {
    val intrinsic = measure(0f, YogaMeasureMode.UNDEFINED)
    val widthPx = PixelUtil.toPixelFromDIP(YogaMeasureOutput.getWidth(intrinsic))

    val constraint = widthPx - 0.4f
    val constrained = measure(constraint, YogaMeasureMode.AT_MOST)

    assertTrue(PixelUtil.toPixelFromDIP(YogaMeasureOutput.getWidth(constrained)) <= constraint + 0.01f)
  }

  private fun widthPx(output: Long): Float = PixelUtil.toPixelFromDIP(YogaMeasureOutput.getWidth(output))

  // Text that soft-wraps at the constraint skips Layout.getDesiredWidth and reports
  // the constraint itself, which is what minOf(desired, constraint) gives anyway.
  @Test
  fun reportsTheConstraintWhenTextSoftWraps() {
    val text = "The quick brown fox jumps over the lazy dog again and again"
    val intrinsic = widthPx(measure(0f, YogaMeasureMode.UNDEFINED, text))
    val constraint = Math.round(intrinsic / 3f).toFloat()

    val constrained = measure(constraint, YogaMeasureMode.AT_MOST, text)

    assertEquals(constraint, widthPx(constrained), 0.5f)
  }

  // Lines broken only by hard breaks must not take the shortcut: the text is
  // narrower than the constraint and keeps its own width.
  @Test
  fun keepsItsOwnWidthWhenOnlyHardBreaksSplitLines() {
    for (separator in listOf("\n", "\u2028")) {
      val text = "Hello${separator}world${separator}again"
      val intrinsic = measure(0f, YogaMeasureMode.UNDEFINED, text)

      val constrained = measure(widthPx(intrinsic) * 4f, YogaMeasureMode.AT_MOST, text)

      assertEquals(
        YogaMeasureOutput.getWidth(intrinsic),
        YogaMeasureOutput.getWidth(constrained),
        0f
      )
    }
  }
}
