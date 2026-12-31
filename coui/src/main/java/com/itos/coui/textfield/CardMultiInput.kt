package com.itos.coui.textfield

import android.animation.ArgbEvaluator
import android.animation.ValueAnimator
import android.content.Context
import android.text.InputType
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.TextView
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.widget.doAfterTextChanged
import com.itos.coui.card.Card
import kotlin.math.roundToInt

/**
 * 固定高度的多行输入卡。宿主持有 [value]，用户修改时调用 [onValueChange]。
 * 传入正整数 [maxLength] 时显示底部计数，并将显示和编辑内容限制到该 UTF-16 长度。
 * 超长文本从尾部截去多余部分，边界落在代理对中间时保留完整字符。
 */
@Composable
fun CardMultiInput(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean = true,
    maxLength: Int? = null,
    placeholder: String? = null,
) {
    require(maxLength == null || maxLength > 0) { "多行输入卡的计数上限必须大于 0" }
    val fieldColors = CouiTextFieldDefaults.colors()
    val counterColors = CouiTextFieldDefaults.underlinedColors()
    val displayedValue = value.fitCardLimit(maxLength)
    val userEdit = remember { mutableStateOf(displayedValue) }
    Card(modifier.fillMaxWidth().height(152.dp).padding(horizontal = 16.dp)) {
        AndroidView(
            factory = ::CardInputHost,
            modifier = Modifier.matchParentSize(),
            update = { host ->
                host.onEdit = { text ->
                    userEdit.value = text
                    onValueChange(text)
                }
                host.configure(maxLength, enabled, placeholder, fieldColors, counterColors)
                if (userEdit.value != displayedValue || host.inputText != displayedValue) {
                    host.showText(displayedValue)
                }
            },
        )
    }
}

private fun String.fitCardLimit(maxLength: Int?): String {
    if (maxLength == null || length <= maxLength) return this
    val end = if (Character.isSurrogatePair(this[maxLength - 1], this[maxLength])) {
        maxLength - 1
    } else {
        maxLength
    }
    return substring(0, end)
}

private class CardInputHost(context: Context) : FrameLayout(context) {
    private val inset = pixels(16)
    private val verticalInset = pixels(13)
    private val footerInset = pixels(12)
    private val editor = EditText(context).apply {
        setBackground(null)
        inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
        gravity = Gravity.TOP or Gravity.START
        textAlignment = TEXT_ALIGNMENT_VIEW_START
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
        setLineSpacing(0f, 1.1f)
        isVerticalScrollBarEnabled = false
        isSaveEnabled = false
    }
    private val counter = TextView(context).apply {
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
        visibility = GONE
    }
    private var syncing = false
    private var limit: Int? = null
    private var neutral = 0
    private var warning = 0
    private val restore = Runnable { animateCounter(neutral) }
    private var counterAnimation: ValueAnimator? = null
    private var warningActive = false

    var onEdit: (String) -> Unit = {}
    val inputText: String get() = editor.text.toString()

    init {
        isForceDarkAllowed = false
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
        addView(editor, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT).apply {
            marginStart = inset
            marginEnd = inset
            bottomMargin = footerInset
        })
        addView(counter, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT, Gravity.END or Gravity.BOTTOM).apply {
            marginEnd = inset
            bottomMargin = footerInset
        })
        counter.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> updateEditorPadding() }
        editor.doAfterTextChanged { editable ->
            if (!syncing && editable != null) {
                val candidate = editable.toString()
                val limited = candidate.fitCardLimit(limit)
                if (limited.length < candidate.length) {
                    syncing = true
                    editable.delete(limited.length, editable.length)
                    syncing = false
                }
                updateTextPresentation(limited, hitLimit = limit?.let { candidate.length >= it } == true)
                onEdit(limited)
            }
        }
        setOnClickListener {
            if (editor.isEnabled && editor.requestFocus()) {
                context.getSystemService(InputMethodManager::class.java)
                    ?.showSoftInput(editor, 0)
            }
        }
        isFocusable = false
        updateTextPresentation("")
    }

    fun configure(
        maxLength: Int?,
        enabled: Boolean,
        placeholder: String?,
        fieldColors: CouiTextFieldColors,
        counterColors: CouiUnderlinedTextFieldColors,
    ) {
        isClickable = enabled
        editor.isEnabled = enabled
        if (!TextUtils.equals(editor.hint, placeholder)) editor.hint = placeholder
        editor.setTextColor((if (enabled) fieldColors.text else fieldColors.disabled).toArgb())
        editor.setHintTextColor((if (enabled) counterColors.counter else fieldColors.disabled).toArgb())
        editor.textCursorDrawable?.mutate()?.setTint(fieldColors.cursor.toArgb())
        val baseColor = counterColors.counter.toArgb()
        val errorColor = counterColors.errorCounter.toArgb()
        if (limit != maxLength || neutral != baseColor || warning != errorColor) {
            limit = maxLength
            neutral = baseColor
            warning = errorColor
            removeCallbacks(restore)
            counterAnimation?.cancel()
            warningActive = false
            counter.setTextColor(neutral)
            counter.visibility = if (limit == null) GONE else VISIBLE
            updateTextPresentation(inputText)
        }
        updateEditorPadding()
    }

    fun showText(value: String) {
        if (value == inputText) return
        val start = editor.selectionStart
        val end = editor.selectionEnd
        syncing = true
        editor.setText(value)
        if (start >= 0 && end >= 0) {
            editor.setSelection(start.coerceAtMost(value.length), end.coerceAtMost(value.length))
        }
        syncing = false
        updateTextPresentation(value, hitLimit = limit?.let { value.length >= it } == true)
    }

    private fun updateTextPresentation(text: String, hitLimit: Boolean = false) {
        val lines = if (text.isEmpty()) 3 else 5
        if (editor.maxLines != lines) editor.maxLines = lines
        editor.ellipsize = if (text.isEmpty()) TextUtils.TruncateAt.END else null
        val max = limit ?: return
        counter.text = "${text.length}/$max"
        if (hitLimit) {
            removeCallbacks(restore)
            warningActive = true
            animateCounter(warning)
            postDelayed(restore, 1000)
        } else if (warningActive && text.length < max) {
            removeCallbacks(restore)
            animateCounter(neutral)
        }
    }

    private fun updateEditorPadding() {
        val bottom = if (counter.visibility == VISIBLE) counter.height else verticalInset
        if (editor.paddingTop != verticalInset || editor.paddingBottom != bottom) {
            editor.setPaddingRelative(0, verticalInset, 0, bottom)
        }
    }

    private fun animateCounter(target: Int) {
        warningActive = target == warning
        counterAnimation?.cancel()
        counterAnimation = ValueAnimator.ofObject(ArgbEvaluator(), counter.currentTextColor, target).apply {
            duration = 250
            addUpdateListener { counter.setTextColor(it.animatedValue as Int) }
            start()
        }
    }

    override fun onInterceptTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_DOWN && event.y < editor.bottom) {
            val height = editor.height - editor.paddingTop - editor.paddingBottom
            if (editor.lineHeight * editor.lineCount > height) {
                parent?.requestDisallowInterceptTouchEvent(true)
            }
        }
        return super.onInterceptTouchEvent(event)
    }

    override fun onDetachedFromWindow() {
        removeCallbacks(restore)
        counterAnimation?.cancel()
        warningActive = false
        counter.setTextColor(neutral)
        super.onDetachedFromWindow()
    }

    private fun pixels(dp: Int): Int = (dp * resources.displayMetrics.density).roundToInt()
}
