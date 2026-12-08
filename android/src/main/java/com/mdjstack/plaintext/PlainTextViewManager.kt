package com.mdjstack.plaintext

import android.content.Context
import android.text.Layout
import android.view.View
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt
import com.facebook.react.bridge.ReadableArray
import com.facebook.react.bridge.ReadableMap
import com.facebook.react.module.annotations.ReactModule
import com.facebook.react.uimanager.PixelUtil
import com.facebook.react.uimanager.SimpleViewManager
import com.facebook.react.uimanager.ThemedReactContext
import com.facebook.react.uimanager.ViewManagerDelegate
import com.facebook.react.uimanager.annotations.ReactProp
import com.facebook.react.viewmanagers.RNPlainTextManagerInterface
import com.facebook.yoga.YogaMeasureMode
import com.facebook.yoga.YogaMeasureOutput
import java.lang.ref.WeakReference

@ReactModule(name = PlainTextViewManager.NAME)
class PlainTextViewManager : SimpleViewManager<PlainTextView>(),
  RNPlainTextManagerInterface<PlainTextView> {
  private val mDelegate: ViewManagerDelegate<PlainTextView>

  init {
    // A subclass of the generated delegate, handling border-style props Fabric sends
    // that our codegen spec doesn't declare. See PlainTextViewManagerDelegate.
    mDelegate = PlainTextViewManagerDelegate(this)
  }

  override fun getDelegate(): ViewManagerDelegate<PlainTextView>? {
    return mDelegate
  }

  override fun getName(): String {
    return NAME
  }

  // SYNC: does not reset a reused view, so recycling stays off. Android pools views per
  // view manager, only for one that calls ViewManager.setupViewRecycling(), which this one
  // never does, so every mount lands here. Calling it would hand this a previously-used
  // PlainTextView carrying stale text/font/color, which is what RN's own
  // ReactTextViewManager answers with recycleView(). See
  // docs/contributing/sync-points.md#set-10--recycled-view-state-ios, the same failure as the iOS fix in
  // RNPlainText.mm, not ported here.
  public override fun createViewInstance(context: ThemedReactContext): PlainTextView {
    return PlainTextView(context)
  }

  // The @ReactProp setters below only record state (see the batching block in
  // PlainTextView). This runs once per transaction rather than once per prop.
  // SYNC: must run before the off-screen measure below. See
  // docs/contributing/sync-points.md#set-5--deferred-prop-application-android-dirty-flags.
  override fun onAfterUpdateTransaction(view: PlainTextView) {
    super.onAfterUpdateTransaction(view)
    view.flushPendingUpdates()
  }

  // Padding (and border width) never arrives as a prop: Yoga resolves it into the
  // shadow view's contentInsets and Fabric delivers it as a separate UpdatePadding
  // mount item via ViewManager.setPadding, whose base implementation is a no-op. RN's
  // own ReactTextViewManager overrides it the same way. No counterpart is needed in
  // the measure pass, since Yoga hands the measure callback the content box already
  // minus padding/border.
  //
  // SYNC: iOS gets this for free: RCTViewComponentView lays the contentView out at
  // layoutMetrics.getContentFrame(), already inset by the same contentInsets. See
  // docs/contributing/sync-points.md#set-14--padding-and-border-width-not-props.
  override fun setPadding(view: PlainTextView, left: Int, top: Int, right: Int, bottom: Int) {
    view.setPadding(left, top, right, bottom)
  }

  @ReactProp(name = "text")
  override fun setText(view: PlainTextView?, text: String?) {
    view?.setPlainText(text)
  }

  @ReactProp(name = "color", customType = "Color")
  override fun setColor(view: PlainTextView?, color: Int?) {
    view?.setColor(color)
  }

  @ReactProp(name = "fontSize")
  override fun setFontSize(view: PlainTextView?, fontSize: Float) {
    view?.setFontSizeSp(fontSize)
  }

  @ReactProp(name = "fontFamily")
  override fun setFontFamily(view: PlainTextView?, fontFamily: String?) {
    view?.setFontFamily(fontFamily)
  }

  @ReactProp(name = "fontWeight")
  override fun setFontWeight(view: PlainTextView?, fontWeight: String?) {
    view?.setFontWeight(fontWeight)
  }

  @ReactProp(name = "fontStyle")
  override fun setFontStyle(view: PlainTextView?, fontStyle: String?) {
    view?.setFontStyle(fontStyle)
  }

  @ReactProp(name = "fontVariant")
  override fun setFontVariant(view: PlainTextView?, fontVariant: ReadableArray?) {
    view?.setFontVariant(fontVariant)
  }

  @ReactProp(name = "fontVariationSettings")
  override fun setFontVariationSettings(view: PlainTextView?, fontVariationSettings: String?) {
    view?.setVariationSettings(fontVariationSettings)
  }

  @ReactProp(name = "textAlign")
  override fun setTextAlign(view: PlainTextView?, textAlign: String?) {
    view?.setTextAlign(textAlign)
  }

  @ReactProp(name = "textAlignVertical")
  override fun setTextAlignVertical(view: PlainTextView?, textAlignVertical: String?) {
    view?.setTextAlignVertical(textAlignVertical)
  }

  @ReactProp(name = "verticalAlign")
  override fun setVerticalAlign(view: PlainTextView?, verticalAlign: String?) {
    view?.setVerticalAlign(verticalAlign)
  }

  // iOS-only; RN <Text> doesn't honor writingDirection on Android either.
  @ReactProp(name = "writingDirection")
  override fun setWritingDirection(view: PlainTextView?, writingDirection: String?) {
  }

  @ReactProp(name = "textDecorationLine")
  override fun setTextDecorationLine(view: PlainTextView?, textDecorationLine: String?) {
    view?.setTextDecorationLine(textDecorationLine)
  }

  @ReactProp(name = "textShadowColor", customType = "Color")
  override fun setTextShadowColor(view: PlainTextView?, textShadowColor: Int?) {
    view?.setTextShadowColor(textShadowColor)
  }

  // Two methods per optional Float prop (as in RN's ReactDrawerLayoutManager): the
  // @ReactProp view-config reflection rejects a boxed Float ("Unrecognized type:
  // java.lang.Float"), so the primitive overload registers the prop and the
  // unannotated nullable override is what the codegen delegate calls at runtime.
  @ReactProp(name = "textShadowOffsetWidth")
  fun setTextShadowOffsetWidth(view: PlainTextView?, textShadowOffsetWidth: Float) {
    view?.setTextShadowOffsetWidth(textShadowOffsetWidth)
  }

  override fun setTextShadowOffsetWidth(view: PlainTextView?, textShadowOffsetWidth: Float?) {
    view?.setTextShadowOffsetWidth(textShadowOffsetWidth ?: 0f)
  }

  @ReactProp(name = "textShadowOffsetHeight")
  fun setTextShadowOffsetHeight(view: PlainTextView?, textShadowOffsetHeight: Float) {
    view?.setTextShadowOffsetHeight(textShadowOffsetHeight)
  }

  override fun setTextShadowOffsetHeight(view: PlainTextView?, textShadowOffsetHeight: Float?) {
    view?.setTextShadowOffsetHeight(textShadowOffsetHeight ?: 0f)
  }

  @ReactProp(name = "textShadowRadius")
  override fun setTextShadowRadius(view: PlainTextView?, textShadowRadius: Float) {
    view?.setTextShadowRadius(textShadowRadius)
  }

  @ReactProp(name = "textTransform")
  override fun setTextTransform(view: PlainTextView?, textTransform: String?) {
    view?.setTextTransform(textTransform)
  }

  @ReactProp(name = "lineHeight")
  override fun setLineHeight(view: PlainTextView?, lineHeight: Float) {
    view?.setLineHeight(lineHeight)
  }

  // See the textShadowOffset* pair above for why this prop needs two methods.
  @ReactProp(name = "letterSpacing")
  fun setLetterSpacing(view: PlainTextView?, letterSpacing: Float) {
    view?.setLetterSpacingDip(letterSpacing)
  }

  override fun setLetterSpacing(view: PlainTextView?, letterSpacing: Float?) {
    view?.setLetterSpacingDip(letterSpacing ?: 0f)
  }

  @ReactProp(name = "numberOfLines")
  override fun setNumberOfLines(view: PlainTextView?, numberOfLines: Int) {
    view?.setNumberOfLines(numberOfLines)
  }

  @ReactProp(name = "ellipsizeMode")
  override fun setEllipsizeMode(view: PlainTextView?, ellipsizeMode: String?) {
    view?.setEllipsizeMode(ellipsizeMode)
  }

  // iOS-only; Android's line breaker has no equivalent knob.
  @ReactProp(name = "lineBreakStrategyIOS")
  override fun setLineBreakStrategyIOS(view: PlainTextView?, lineBreakStrategyIOS: String?) {
  }

  @ReactProp(name = "textBreakStrategy")
  override fun setTextBreakStrategy(view: PlainTextView?, textBreakStrategy: String?) {
    view?.setTextBreakStrategy(textBreakStrategy)
  }

  @ReactProp(name = "android_hyphenationFrequency")
  override fun setAndroid_hyphenationFrequency(view: PlainTextView?, android_hyphenationFrequency: String?) {
    view?.setAndroidHyphenationFrequency(android_hyphenationFrequency)
  }

  @ReactProp(name = "allowFontScaling", defaultBoolean = true)
  override fun setAllowFontScaling(view: PlainTextView?, allowFontScaling: Boolean) {
    view?.setAllowFontScaling(allowFontScaling)
  }

  @ReactProp(name = "maxFontSizeMultiplier")
  override fun setMaxFontSizeMultiplier(view: PlainTextView?, maxFontSizeMultiplier: Float) {
    view?.setMaxFontSizeMultiplier(maxFontSizeMultiplier)
  }

  // Android-only, matching RN <Text>.
  @ReactProp(name = "includeFontPadding", defaultBoolean = true)
  override fun setIncludeFontPadding(view: PlainTextView?, includeFontPadding: Boolean) {
    view?.includeFontPadding = includeFontPadding
  }

  @ReactProp(name = "hyphens")
  override fun setHyphens(view: PlainTextView?, value: String?) {
    view?.setHyphens(value)
  }

  @ReactProp(name = "lang")
  override fun setLang(view: PlainTextView?, lang: String?) {
    view?.setLang(lang)
  }

  // Unread: no experiment is currently using it. See docs/contributing/perf-experiments.md.
  @ReactProp(name = "experiment", defaultBoolean = false)
  override fun setExperiment(view: PlainTextView?, experiment: Boolean) {
  }

  // iOS-only concern (see PlainTextViewNativeComponent.ts). Android's TextView
  // never had the ascent-clipping bug this reverts to on iOS.
  @ReactProp(name = "lineHeightClippingCompat", defaultBoolean = false)
  override fun setLineHeightClippingCompat(view: PlainTextView?, lineHeightClippingCompat: Boolean) {
  }

  private fun ReadableMap?.getBooleanOr(name: String, default: Boolean): Boolean =
    if (this?.hasKey(name) == true) getBoolean(name) else default

  private fun ReadableMap?.getIntOr(name: String, default: Int): Int =
    if (this?.hasKey(name) == true) getInt(name) else default

  private fun ReadableMap?.getFloatOr(name: String, default: Float): Float =
    if (this?.hasKey(name) == true) getDouble(name).toFloat() else default

  // Called from C++ (PlainTextMeasurementsManager, via FabricUIManager.measure) on the
  // Fabric layout thread. This is where text is actually measured, since Fabric never
  // runs Android's normal onMeasure for our view. `props` carries the size-affecting
  // props serialized by the C++ side.
  //
  // SYNC: two invariants, neither checked by anything: every fallback above must match
  // the default in the generated Props.h (the C++ side omits props at default), and
  // every prop must be set on every call, not only when its key is present (the
  // off-screen view is reused across nodes). See
  // docs/contributing/sync-points.md#set-3--the-three-way-default-contract and
  // docs/contributing/sync-points.md#set-4--the-reused-measuring-view-android.
  override fun measure(
    context: Context,
    localData: ReadableMap?,
    props: ReadableMap?,
    state: ReadableMap?,
    width: Float,
    widthMode: YogaMeasureMode,
    height: Float,
    heightMode: YogaMeasureMode,
    attachmentsPositions: FloatArray?
  ): Long {
    val view = measureView(context)
    view.setAllowFontScaling(props.getBooleanOr("allowFontScaling", true))
    view.setMaxFontSizeMultiplier(props.getFloatOr("maxFontSizeMultiplier", 0f))
    view.setFontSizeSp(props.getFloatOr("fontSize", 14f))
    view.setFontFamily(props?.getString("fontFamily"))
    view.setFontWeight(props?.getString("fontWeight"))
    view.setFontStyle(props?.getString("fontStyle"))
    // fontVariant and fontVariationSettings both change glyph shapes/advances, so the
    // measured size depends on them.
    view.setFontVariant(props?.getArray("fontVariant"))
    view.setVariationSettings(props?.getString("fontVariationSettings"))
    // letterSpacing widens the text and lineHeight grows each line, so both must be
    // applied for the measured size to match.
    view.setLetterSpacingDip(props.getFloatOr("letterSpacing", 0f))
    view.setLineHeight(props.getFloatOr("lineHeight", 0f))
    // hyphens and lang both move soft line breaks, so the wrapped height depends
    // on them. hyphens feeds the same resolution as android_hyphenationFrequency
    // below (see PlainTextView.kt).
    view.setHyphens(props?.getString("hyphens"))
    view.setLang(props?.getString("lang"))
    // Transforms the measured string itself (case changes can change width), so it
    // must be applied before setPlainText below.
    view.setTextTransform(props?.getString("textTransform"))
    // numberOfLines caps the measured height. ellipsizeMode also affects it: a real
    // (non-"clip") mode caps the Layout's own line count, which getLineBottom() below
    // relies on to tell an ellipsized line apart from clip's leaked hidden lines.
    view.setNumberOfLines(props.getIntOr("numberOfLines", 0))
    view.setEllipsizeMode(props?.getString("ellipsizeMode"))
    // Adds extra ascent/descent padding per line, so it affects the measured height.
    view.includeFontPadding = props.getBooleanOr("includeFontPadding", true)
    // Changes where wrapped text breaks, so it affects the measured height too.
    view.setTextBreakStrategy(props?.getString("textBreakStrategy"))
    view.setAndroidHyphenationFrequency(props?.getString("android_hyphenationFrequency"))
    view.setPlainText(props?.getString("text") ?: "")
    // Applies the state the setters above marked dirty, in dependency order, so their
    // call order here doesn't matter.
    view.flushPendingUpdates()

    view.measure(
      toMeasureSpec(width, widthMode),
      toMeasureSpec(height, heightMode)
    )

    // SYNC: matches the "__baseline" marker PlainTextMeasurementsManager.cpp's
    // baseline() sets. Not a real prop: it tells this call, made with `width`/
    // `height` pinned to the node's final layout size, to report where the
    // first line's baseline falls instead of the measured size, so
    // `alignItems: "baseline"` can align on it (Yoga's baseline fn calls
    // through to here via PlainTextShadowNode::baseline). Packed into the
    // height slot since a baseline query never needs the width back. See
    // docs/contributing/sync-points.md#set-15--the-__baseline-marker-string-android.
    if (props?.hasKey(BASELINE_QUERY_PROP) == true) {
      return YogaMeasureOutput.make(0f, PixelUtil.toDIPFromPixel(view.baseline.toFloat()))
    }

    // Intrinsic width straight from Layout.getDesiredWidth, RN's own
    // TextLayoutManager.createLayout entry point, instead of TextView.onMeasure's
    // private getDesiredWidth() (compound drawables, mMaxWidth/mMinWidth, gravity,
    // autosize). The two agree for most strings but drift apart by typeface, only
    // visible when width isn't EXACTLY (an EXACTLY box takes its width from Yoga on
    // both sides, never from either engine's own measurement).
    //
    // EXPENSIVE for custom-styled text (docs/contributing/performance.md): the paint's
    // isSubpixelText/isLinearText push this onto Android's unhinted glyph path.
    // ~2.5% extra mount cost measured; see docs/contributing/performance.md.
    //
    // So it only runs when its result can change the width, as in RN's own
    // createLayout (facebook/react-native#59064). EXACTLY ignores it. AT_MOST skips it
    // when the text wrapped at the full constraint, since then it can only lose
    // to the constraint in the minOf below (see softWrapsAtFullWidth).
    val measuredWidth =
      when {
        widthMode == YogaMeasureMode.EXACTLY -> view.measuredWidth
        widthMode == YogaMeasureMode.AT_MOST && softWrapsAtFullWidth(view.layout, atMostPx(width)) ->
          atMostPx(width)
        else -> {
          val desiredWidth = ceil(Layout.getDesiredWidth(view.text, view.paint).toDouble()).toInt()
          if (widthMode == YogaMeasureMode.AT_MOST) minOf(desiredWidth, atMostPx(width))
          else desiredWidth
        }
      }

    // With ellipsizeMode "clip", Android leaves extra wrapped lines in the Layout
    // beyond numberOfLines (only clipping them at draw time) and leaks part of their
    // height into TextView.measuredHeight. RN's TextLayoutManager.calculateHeight
    // avoids this by reading getLineBottom() off the Layout instead; do the same here.
    val layout = view.layout
    val measuredHeight =
      if (layout != null && view.maxLines < layout.lineCount) {
        layout.getLineBottom(view.maxLines - 1)
      } else {
        view.measuredHeight
      }

    return YogaMeasureOutput.make(
      PixelUtil.toDIPFromPixel(measuredWidth.toFloat()),
      PixelUtil.toDIPFromPixel(measuredHeight.toFloat())
    )
  }

  // Reused rather than allocated per node: constructing an AppCompatTextView (theme
  // attribute resolution, AppCompat's tint/emoji helpers) dominated Fabric's layout
  // pass on text-heavy screens. ThreadLocal because measure() runs on whichever thread
  // commits the Fabric transaction, and Views aren't thread-safe.
  //
  // WeakReference because the view holds the surface's ThemedReactContext (whose base
  // is the Activity) and we have no hook to learn a surface stopped. Held strongly,
  // this ThreadLocal would keep the last measured surface's Activity reachable for the
  // rest of the session, whereas weakly a mid-pass collection costs one rebuild, not
  // one per node.
  private val measureViews = ThreadLocal<WeakReference<PlainTextView>>()

  private fun measureView(context: Context): PlainTextView {
    // The Context is the surface's ThemedReactContext, so it dies with the surface. A
    // cached view would resolve fonts against a torn-down theme. Two live surfaces can
    // alternate through this check, but per commit, not per node.
    measureViews.get()?.get()?.let { if (it.context === context) return it }

    // EXPENSIVE: constructing an AppCompatTextView (theme attribute resolution, tint/emoji
    // helpers), only reached on a cache miss (Context change or GC of the weak reference).
    val view = PlainTextView(context)
    view.isMeasureOnly = true
    measureViews.set(WeakReference(view))
    return view
  }

  // Size constraints already arrive in pixels: FabricUIManager's getYogaSize()
  // converts the C++ LayoutConstraints to px before this is called, so they map
  // straight onto a MeasureSpec (the output above is converted back to DIP).
  //
  // They are not truncated: the px to DIP to px round trip can hand a 122px box back
  // as 121.99999px, and truncating that wraps text that was measured to fit.
  // EXACTLY is Yoga's own box, so it rounds to the nearest px. AT_MOST floors like
  // RN's TextLayoutManager.createLayout, so text never exceeds the constraint, but
  // with the 0.01f epsilon RN's ParagraphShadowNode uses for the same float noise
  // (RN itself floors without it, so <Text> can wrap there too).
  private fun atMostPx(size: Float): Int = floor(size + 0.01f).toInt()

  // Whether `layout`, laid out `maxWidth` wide, broke a line anywhere other than at
  // a hard line break. Line breaking only wraps a paragraph whose content
  // (trailing whitespace aside, which it lets hang) is wider than the layout.
  // Layout.getDesiredWidth is the widest paragraph's full advance, trailing whitespace
  // included, so it is then larger than `maxWidth` and minOf(desired, maxWidth)
  // == maxWidth. This plays the role of RN's `boring != null` check: we have no
  // BoringLayout result, but TextView.onMeasure already built this Layout.
  //
  // The `maxWidth` check matters because TextView sizes an AT_MOST layout from its
  // own desired width, which can drift below Layout.getDesiredWidth (see above). A
  // wrap in a narrower layout says nothing about the constraint. Any line separator,
  // not just "\n", counts as a hard break, so if in doubt the full pass still runs.
  private fun softWrapsAtFullWidth(layout: Layout?, maxWidth: Int): Boolean {
    if (layout == null || layout.width < maxWidth) return false
    val text = layout.text
    for (line in 0 until layout.lineCount - 1) {
      val end = layout.getLineEnd(line)
      if (end <= 0 || end > text.length) return false
      if (!isHardLineBreak(text[end - 1])) return true
    }
    return false
  }

  private fun isHardLineBreak(c: Char): Boolean =
    c == '\n' || c == '\r' || c == '\u000B' || c == '\u000C' || c == '\u0085' ||
      c == ' ' || c == ' '

  private fun toMeasureSpec(size: Float, mode: YogaMeasureMode): Int {
    return when (mode) {
      YogaMeasureMode.EXACTLY -> View.MeasureSpec.makeMeasureSpec(size.roundToInt(), View.MeasureSpec.EXACTLY)
      YogaMeasureMode.AT_MOST -> View.MeasureSpec.makeMeasureSpec(atMostPx(size), View.MeasureSpec.AT_MOST)
      else -> View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
    }
  }

  companion object {
    const val NAME = "RNPlainText"

    // SYNC: matches the literal in PlainTextMeasurementsManager.cpp's baseline(). See
    // docs/contributing/sync-points.md#set-15--the-__baseline-marker-string-android.
    private const val BASELINE_QUERY_PROP = "__baseline"
  }
}
