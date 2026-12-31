package com.itos.coui.demo

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.itos.coui.banner.Banner
import com.itos.coui.card.Card
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Group
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text

private val skies = listOf(
    Color(0xFF345B91) to Color(0xFFFFD6B2),
    Color(0xFF105B60) to Color(0xFFB8DAB2),
    Color(0xFF943C52) to Color(0xFFFFB36B),
    Color(0xFF252455) to Color(0xFF9984D0),
)

@Composable
internal fun BannerSample() {
    val names = stringArrayResource(R.array.banner_scenes)
    val wide = LocalConfiguration.current.screenWidthDp >= 600
    var single by rememberSaveable { mutableStateOf(false) }
    var expand by rememberSaveable { mutableStateOf(false) }
    var auto by rememberSaveable { mutableStateOf(true) }
    var preview by rememberSaveable { mutableStateOf(false) }
    var rtl by rememberSaveable { mutableStateOf(false) }
    val count = if (single) 1 else names.size
    val peek = if (preview) 20.dp else 0.dp
    CompositionLocalProvider(LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
        Banner(count = count, modifier = Modifier.fillMaxWidth().height(200.dp),
            autoLoop = auto && !single, expanded = single || expand,
            pageMargin = if (single) 0.dp else 24.dp, leftItemWidth = peek, rightItemWidth = peek) { index ->
            Card(Modifier.fillMaxSize()) {
                BannerScene(index, names[index], count)
            }
        }
    }
    val hint = when {
        single -> R.string.banner_single_hint
        wide -> R.string.banner_wide
        expand -> R.string.banner_list_hint
        else -> R.string.intro_banner
    }
    Group(footer = stringResource(hint)) {
        DemoSwitchPreference(title = stringResource(R.string.banner_single),
            checked = single, onCheckedChange = { single = it })
        Divider()
        if (!wide && !single) {
            if (!expand) {
                DemoSwitchPreference(title = stringResource(R.string.banner_auto),
                    checked = auto, onCheckedChange = { auto = it })
                Divider()
                DemoSwitchPreference(title = stringResource(R.string.banner_preview),
                    checked = preview, onCheckedChange = { preview = it })
                Divider()
            }
            DemoSwitchPreference(title = stringResource(R.string.banner_expand),
                checked = expand, onCheckedChange = { expand = it })
            Divider()
        }
        DemoSwitchPreference(title = stringResource(R.string.pager_rtl),
            checked = rtl, onCheckedChange = { rtl = it })
    }
}

@Composable
private fun BannerScene(index: Int, name: String, count: Int) {
    val (sky, horizon) = skies[index]
    Box(Modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRect(Brush.verticalGradient(listOf(sky, horizon)))
            val sunX = if (layoutDirection == LayoutDirection.Rtl) 0.24f else 0.76f
            drawCircle(Color(0xFFFFECCB), h * 0.13f, Offset(w * sunX, h * (0.32f + index * 0.055f)))
            repeat(3) { layer ->
                val y = h * (0.54f + layer * 0.14f)
                val peak = w * (0.28f + ((index + layer) % 3) * 0.2f)
                val ridge = Path().apply {
                    moveTo(0f, y)
                    cubicTo(peak * 0.55f, y + h * 0.4f, peak, y - h * 0.45f, w, y)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(ridge, Color(0xFF101A32).copy(alpha = 0.28f + layer * 0.2f))
            }
        }
        Column(Modifier.padding(22.dp)) {
            Text(text = name, kind = CouiTextKind.TopBar, color = Color.White)
            Text(text = stringResource(R.string.pager_position, index + 1, count),
                kind = CouiTextKind.ItemSummary, color = Color.White)
        }
    }
}
