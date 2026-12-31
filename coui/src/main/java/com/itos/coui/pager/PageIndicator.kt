package com.itos.coui.pager

import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.viewinterop.AndroidView
import com.itos.coui.R
import com.itos.coui.banner.BannerDots
import com.itos.coui.theme.CouiTheme

/** 跟随横向分页器的粘连圆点。页数不足两页时隐藏，圆点本身只显示当前位置。 */
@Composable
fun PageIndicator(
    modifier: Modifier = Modifier,
    state: PagerState,
    activeColor: Color = CouiTheme.contentColor,
    inactiveColor: Color = activeColor.copy(alpha = activeColor.alpha * 0.3f),
) {
    val count = state.pageCount
    if (count < 2) return
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val page = state.currentPage.coerceIn(0, count - 1)
    val description = stringResource(R.string.coui_pager_position, page + 1, count)
    key(count, rtl) {
        AndroidView(
            factory = { BannerDots(it, count, rtl, looping = false).apply { snap(page) } },
            modifier = modifier.clipToBounds().semantics { stateDescription = description },
            update = {
                val position = (state.currentPage + state.currentPageOffsetFraction)
                    .coerceIn(0f, (count - 1).toFloat())
                it.updatePager(position, state.isScrollInProgress, inactiveColor.toArgb(), activeColor.toArgb())
            },
        )
    }
}
