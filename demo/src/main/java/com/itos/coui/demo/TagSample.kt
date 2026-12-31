package com.itos.coui.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.itos.coui.icon.Icon
import com.itos.coui.icons.CouiIcons
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Group
import com.itos.coui.tag.CouiTagColors
import com.itos.coui.tag.CouiTagDefaults
import com.itos.coui.tag.Tag
import com.itos.coui.theme.CouiTheme

@Composable
internal fun TagSample() {
    var rounded by rememberSaveable { mutableStateOf(true) }
    var outlined by rememberSaveable { mutableStateOf(false) }
    var showIcons by rememberSaveable { mutableStateOf(false) }
    val shape = if (rounded) CouiTagDefaults.Shape else RectangleShape
    val scheme = CouiTheme.colorScheme
    val colors = if (outlined) CouiTagColors(Color.Transparent, scheme.accent, scheme.accent)
    else CouiTagDefaults.colors()
    val leading: (@Composable () -> Unit)? = if (showIcons) {
        { Icon(Modifier.size(width = 5.dp, height = 10.dp), CouiIcons.Filled.Sun, contentDescription = null) }
    } else null
    val trailing: (@Composable () -> Unit)? = if (showIcons) {
        { Icon(Modifier.size(10.dp), CouiIcons.Filled.Close, contentDescription = null) }
    } else null
    Group {
        DemoSwitchPreference(title = stringResource(R.string.tag_rounded), checked = rounded,
            onCheckedChange = { rounded = it })
        Divider()
        DemoSwitchPreference(title = stringResource(R.string.tag_outlined), checked = outlined,
            onCheckedChange = { outlined = it })
        Divider()
        DemoSwitchPreference(title = stringResource(R.string.tag_icons), checked = showIcons,
            onCheckedChange = { showIcons = it })
    }
    Group(title = stringResource(R.string.tag_examples)) {
        FlowRow(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Tag(text = stringResource(R.string.tag_new), modifier = Modifier.width(56.dp), leadingIcon = leading, colors = colors,
                shape = shape, strokeWidth = if (outlined) 1.dp else 0.dp)
            Tag(text = stringResource(R.string.tag_beta), trailingIcon = trailing, colors = colors,
                shape = shape, strokeWidth = if (outlined) 1.dp else 0.dp)
            Tag(text = stringResource(R.string.tag_update), modifier = Modifier.width(64.dp),
                colors = colors, shape = shape, strokeWidth = if (outlined) 1.dp else 0.dp)
        }
    }
}
