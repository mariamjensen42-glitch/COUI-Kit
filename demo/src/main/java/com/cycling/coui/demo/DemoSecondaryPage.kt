package com.cycling.coui.demo

import android.os.Build
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.cycling.coui.effect.LocalCouiContourGlowEnabled
import com.cycling.coui.floatingactionbutton.CouiFabColor
import com.cycling.coui.layout.CouiPageDefaults
import com.cycling.coui.layout.Divider
import com.cycling.coui.layout.Group
import com.cycling.coui.snackbar.SnackbarHost
import com.cycling.coui.snackbar.rememberCouiSnackbarState
import com.cycling.coui.toast.ToastHost
import com.cycling.coui.toast.rememberToastHostState

@Composable
internal fun DemoSecondaryPage(page: String, dark: Boolean, preferences: DemoPreferences,
    back: () -> Unit) {
    // 页面级复刻自带渐变底与页内大标题，不套用统一的折叠顶栏外壳。
    if (page == "manager") {
        ManagerHomeSample(dark = dark, onBack = back)
        return
    }
    if (page == "cleanup") {
        CleanupPageSample(dark = dark, onBack = back)
        return
    }
    // 侧栏要包住整页才有意义，所以单独成页，放在滚动内容之外。
    if (page == "sidepane") {
        CompositionLocalProvider(LocalCouiContourGlowEnabled provides preferences.contour) {
            SidePanePage(dark = dark, onBack = back)
        }
        return
    }
    val toggleTheme = { preferences.dark(!dark) }
    var fabPreset by rememberSaveable { mutableStateOf(CouiFabColor.Notes) }
    var roundedFab by rememberSaveable { mutableStateOf(false) }
    val toastState = rememberToastHostState()
    val snackbarState = rememberCouiSnackbarState()
    var queuedSnackbars by rememberSaveable { mutableIntStateOf(0) }
    val catalogPage = if (DemoWheelPickerEntries.any { it.page == page }) "wheel" else page
    val entry = (DemoComponentGroups + DemoEffectGroups).flatMap { it.entries }.firstOrNull { it.page == catalogPage }
    val title = entry?.title ?: R.string.settings_about
    val floatingAction: (@Composable BoxScope.() -> Unit)? = if (page == "fab") {
        {
            FabSampleButton(Modifier.align(Alignment.BottomEnd).padding(24.dp),
                dark = dark, preset = fabPreset, rounded = roundedFab)
        }
    } else null
    CompositionLocalProvider(LocalCouiContourGlowEnabled provides preferences.contour) {
        // 轻提示与 Snackbar 都覆盖在整页之上，自身不占位也不拦截输入。
        Box(Modifier.fillMaxSize()) {
            val snackbarMessage = stringResource(R.string.snackbar_message)
            DemoSettingsPage(title = stringResource(title), backDescription = stringResource(R.string.settings_back),
                onBack = back, dark = dark, colors = CouiPageDefaults.themeColors(dark),
                scrollable = page != "refresh", floatingAction = floatingAction) {
                when (page) {
                    "sliders", "switch", "checkbox", "dialogs", "menu" -> ComponentDetail(page, dark, toggleTheme)
                    "dialogfamily" -> DialogFamilySample(dark)
                    "button" -> ButtonSample(dark)
                    "buttonbar" -> ButtonBarSample(dark)
                    "floatmenu" -> FloatingButtonSample(dark)
                    "iconbutton" -> IconButtonSample(dark)
                    "container" -> CardSample(dark)
                    "adaptive" -> AdaptiveSample(dark)
                    "progress" -> ProgressSample(dark)
                    "toast" -> ToastSample(toastState)
                    "marquee" -> MarqueeTextSample(dark)
                    "verticalseek" -> VerticalSeekBarSample(dark)
                    "seekbarfamily" -> SeekBarFamilySample(dark)
                    "progressivedrag" -> ProgressiveDragSample(dark)
                    "toptips" -> TopTipsSample(dark)
                    "tablayout" -> TabLayoutSample(dark)
                    "searchhistory" -> SearchHistorySample(dark)
                    "snackbar" -> SnackbarSample(dark, snackbarState) { queuedSnackbars++ }
                    "badge" -> BadgeSample(dark)
                    "tag" -> TagSample(dark)
                    "richtext" -> RichTextSample(dark)
                    "scrollbar" -> ScrollBarSample(dark)
                    "pageindicator" -> PageIndicatorSample(dark)
        "banner" -> BannerSample(dark)
                    "emptystate" -> EmptyStateSample(dark)
                    "textfield" -> TextFieldSample(dark)
                    "textfields" -> TextFieldsSample(dark)
                    "bottomsheet" -> BottomSheetSample(dark)
                    "chips" -> ChipsSample(dark)
                    "chip" -> ChipTabSample(dark)
                    "segment" -> SegmentedControlSample(dark)
                    "effect_backdrop" -> BlurTutorial(dark)
                    "effect_shadow" -> Group(title = stringResource(R.string.shadow_title)) {
                        if (Build.VERSION.SDK_INT >= 33) ShadowSamples(dark)
                        else EffectText(stringResource(R.string.requires_api_34))
                    }
                    "effect_fusion" -> RecordSwipeSamples(dark)
                    "effect_material" -> Group(title = stringResource(R.string.material_title)) {
                        if (Build.VERSION.SDK_INT >= 33) MaterialSample(dark)
                        else EffectText(stringResource(R.string.requires_api_33))
                    }
                    "wheel", "timepicker", "countdownpicker", "datepicker", "calendar", "lunardatepicker", "timelimitpicker" ->
                        PickerSamples(page, dark)
                    "layout" -> LayoutSample()
                    "effect_gradient" -> Group(title = stringResource(R.string.effect_gradient_title)) {
                        if (Build.VERSION.SDK_INT >= 33) GradientBlurSample()
                        else EffectText(stringResource(R.string.requires_api_33))
                    }
                    "effect_lighting" -> Group(title = stringResource(R.string.effect_lighting_title)) {
                        if (Build.VERSION.SDK_INT >= 33) LightingSample(dark)
                        else EffectText(stringResource(R.string.requires_api_33))
                    }
                    "effect_motion" -> Group(title = stringResource(R.string.effect_motion_title)) {
                        MotionSample()
                    }
                    "effect_floating" -> Group(title = stringResource(R.string.effect_floating_title)) {
                        if (Build.VERSION.SDK_INT >= 33) FloatingSurfaceSample(dark)
                        else EffectText(stringResource(R.string.requires_api_34))
                    }
                    "appbar", "search", "navigation" -> ChromeDetail(page, dark)
                    "userfollow" -> UserFollowSample(dark)
                    "floatingtoolbar" -> FloatingToolbarSample(dark)
                    "cards" -> ActionCardSample(dark)
                    "choice" -> ChoiceCardSample(dark)
                    "thumbnail" -> ThumbnailChoiceSample(dark)
                    "notification" -> NotificationCardSample(dark)
                    "quicksetting" -> QuickSettingSample(dark)
                    "quicksettingedit" -> QuickSettingEditSample(dark)
                    "stateeffect" -> StateEffectSample(dark)
                    "chart" -> BarChartSample(dark)
                    "linechart" -> LineChartSample(dark)
                    "scanring" -> ScanRingSample(dark)
                    "privacy" -> PrivacyStatementSample(dark)
                    "dockbar" -> DockBarSample(dark)
            "navigationfamily" -> NavigationFamilySample(dark)
                    "refresh" -> PullToRefreshSample(dark)
                    "accordion" -> AccordionSample(dark)
                    "avatar" -> AvatarSample(dark)
                    "statelayout" -> StateLayoutSample(dark)
                    "stepbar" -> StepBarSample(dark)
                    "stepper" -> NumberStepperSample(dark)
                    "fab" -> FabSample(preset = fabPreset, onPresetChange = { fabPreset = it },
                        rounded = roundedFab, onRoundedChange = { roundedFab = it })
                    "about" -> {
                        DemoAboutHero()
                        Group {
                            DemoPreference(title = stringResource(R.string.app_name), value = "1.0")
                            Divider()
                            DemoPreference(title = stringResource(R.string.settings_baseline), value = "ColorOS 17")
                        }
                    }
                }
            }
            if (page == "toast") {
                ToastHost(modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 32.dp),
                    state = toastState)
            }
            if (page == "snackbar") {
                SnackbarHost(
                    modifier = Modifier.align(Alignment.BottomCenter),
                    state = snackbarState,
                    dark = dark,
                    onDismissed = {
                        if (queuedSnackbars > 0) {
                            queuedSnackbars--
                            snackbarState.show(snackbarMessage)
                        }
                    },
                )
            }
        }
    }
}
