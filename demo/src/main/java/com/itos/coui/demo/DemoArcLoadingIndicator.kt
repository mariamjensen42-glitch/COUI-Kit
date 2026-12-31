package com.itos.coui.demo

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Group
import com.itos.coui.progressbar.ArcLoadingIndicator
import com.itos.coui.progressbar.CouiArcLoadingIndicatorSize

@Composable
internal fun ArcLoadingIndicatorSample() {
    var loading by rememberSaveable { mutableStateOf(true) }
    Group {
        DemoPreferenceRow(
            modifier = Modifier.semantics(mergeDescendants = true) {},
            title = stringResource(R.string.arc_loading_indicator_small),
            summary = null,
            enabled = true,
            icon = null,
        ) {
            if (loading) ArcLoadingIndicator()
        }
        Divider()
        DemoPreferenceRow(
            modifier = Modifier.semantics(mergeDescendants = true) {},
            title = stringResource(R.string.arc_loading_indicator_large),
            summary = null,
            enabled = true,
            icon = null,
        ) {
            if (loading) ArcLoadingIndicator(size = CouiArcLoadingIndicatorSize.Large)
        }
        Divider()
        DemoPreferenceRow(
            modifier = Modifier.semantics(mergeDescendants = true) {},
            title = stringResource(R.string.arc_loading_indicator_compact_thick),
            summary = null,
            enabled = true,
            icon = null,
        ) {
            if (loading) {
                ArcLoadingIndicator(
                    modifier = Modifier.size(18.dp),
                    size = CouiArcLoadingIndicatorSize.Large,
                )
            }
        }
        Divider()
        DemoSwitchPreference(
            title = stringResource(R.string.arc_loading_indicator_show),
            checked = loading,
            onCheckedChange = { loading = it },
        )
    }
}
