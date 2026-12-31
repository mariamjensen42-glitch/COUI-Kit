package com.itos.coui.demo

import android.content.ClipData
import android.content.ClipboardManager
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.itos.coui.icon.Icon
import com.itos.coui.icons.CouiIcons
import com.itos.coui.layout.CouiPageDefaults

private data class GalleryIcon(val name: String, val draw: @Composable () -> Unit)
private data class IconSection(val variant: String, val title: Int, val icons: List<GalleryIcon>)

private fun vector(name: String, source: @Composable () -> ImageVector) = GalleryIcon(name) {
    Icon(Modifier.size(28.dp), imageVector = source(), contentDescription = null, tint = Color.Unspecified)
}

private fun bitmap(name: String, source: @Composable () -> Painter) = GalleryIcon(name) {
    Icon(Modifier.size(28.dp), painter = source(), contentDescription = null, tint = Color.Unspecified)
}

@Composable
internal fun DemoIconGallery(
    query: String,
    state: LazyGridState,
    padding: PaddingValues,
    modifier: Modifier = Modifier,
    rendererError: Throwable? = null,
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val colors = CouiPageDefaults.themeColors()
    val copyLabel = stringResource(R.string.icon_copy_reference)
    val sections = remember(query) {
        val needle = query.trim().removePrefix("CouiIcons.")
        iconSections.mapNotNull { group ->
            val matches = group.icons.filter {
                "${group.variant}.${it.name}".contains(needle, ignoreCase = true)
            }
            if (matches.isEmpty()) null else group.copy(icons = matches)
        }
    }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(76.dp),
        state = state,
        modifier = modifier.padding(horizontal = CouiPageDefaults.horizontalMargin),
        contentPadding = padding,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (rendererError != null) item(span = { GridItemSpan(maxLineSpan) }) {
            Text(stringResource(R.string.renderer_error, rendererError.message ?: rendererError.javaClass.simpleName),
                color = MaterialTheme.colorScheme.error)
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            val count = sections.sumOf { it.icons.size }
            Text(if (count == 0) stringResource(R.string.no_matches)
                else pluralStringResource(R.plurals.icon_gallery_hint, count, count),
                modifier = Modifier.padding(start = 8.dp, top = 12.dp), color = colors.summary,
                style = MaterialTheme.typography.bodySmall)
        }
        sections.forEach { section ->
            item(key = section.variant, span = { GridItemSpan(maxLineSpan) }) {
                Text(stringResource(R.string.icon_group_count, stringResource(section.title), section.icons.size),
                    modifier = Modifier.padding(start = 8.dp, top = 12.dp).semantics { heading() },
                    color = colors.title, style = MaterialTheme.typography.titleSmall)
            }
            items(section.icons, key = { "${section.variant}.${it.name}" }) { entry ->
                val reference = "CouiIcons.${section.variant}.${entry.name}"
                Column(
                    Modifier.fillMaxWidth().clip(CouiPageDefaults.shape).background(colors.card)
                        .clickable(onClickLabel = copyLabel) {
                            val clipboard = context.getSystemService(ClipboardManager::class.java)
                            clipboard?.setPrimaryClip(ClipData.newPlainText(copyLabel, reference))
                            if (Build.VERSION.SDK_INT < 33 && clipboard != null) {
                                Toast.makeText(context, resources.getString(R.string.icon_copied, reference),
                                    Toast.LENGTH_SHORT).show()
                            }
                        }.padding(horizontal = 4.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    entry.draw()
                    Text(entry.name, style = MaterialTheme.typography.labelSmall, color = colors.title,
                        minLines = 2, maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                }
            }
        }
        item(span = { GridItemSpan(maxLineSpan) }) { Spacer(Modifier.height(8.dp)) }
    }
}

// 仅保存公开属性的读取方式，图标进入可见区域后才按当前主题加载。
private val iconSections = listOf(
    IconSection("Filled", R.string.icon_group_filled, listOf(
        vector("AI") { CouiIcons.Filled.AI },
        vector("Accessibility") { CouiIcons.Filled.Accessibility },
        vector("Add") { CouiIcons.Filled.Add },
        vector("AddCircle") { CouiIcons.Filled.AddCircle },
        vector("AiChip") { CouiIcons.Filled.AiChip },
        vector("Album") { CouiIcons.Filled.Album },
        vector("AppClock") { CouiIcons.Filled.AppClock },
        vector("AppUpdate") { CouiIcons.Filled.AppUpdate },
        vector("Back") { CouiIcons.Filled.Back },
        vector("Battery") { CouiIcons.Filled.Battery },
        vector("BatteryLeaf") { CouiIcons.Filled.BatteryLeaf },
        vector("Bell") { CouiIcons.Filled.Bell },
        vector("Bluetooth") { CouiIcons.Filled.Bluetooth },
        vector("BookOpen") { CouiIcons.Filled.BookOpen },
        vector("Briefcase") { CouiIcons.Filled.Briefcase },
        vector("Broom") { CouiIcons.Filled.Broom },
        vector("Building") { CouiIcons.Filled.Building },
        vector("Bus") { CouiIcons.Filled.Bus },
        vector("Call") { CouiIcons.Filled.Call },
        vector("Camera") { CouiIcons.Filled.Camera },
        vector("Certificate") { CouiIcons.Filled.Certificate },
        vector("Child") { CouiIcons.Filled.Child },
        vector("Close") { CouiIcons.Filled.Close },
        vector("CloudCode") { CouiIcons.Filled.CloudCode },
        vector("CloudData") { CouiIcons.Filled.CloudData },
        vector("CloudLink") { CouiIcons.Filled.CloudLink },
        vector("CloudSync") { CouiIcons.Filled.CloudSync },
        vector("CloudUpload") { CouiIcons.Filled.CloudUpload },
        vector("Compass") { CouiIcons.Filled.Compass },
        vector("Cube") { CouiIcons.Filled.Cube },
        vector("DarkLight") { CouiIcons.Filled.DarkLight },
        vector("Delete") { CouiIcons.Filled.Delete },
        vector("Document") { CouiIcons.Filled.Document },
        vector("Droplet") { CouiIcons.Filled.Droplet },
        vector("Eye") { CouiIcons.Filled.Eye },
        vector("EyeLock") { CouiIcons.Filled.EyeLock },
        vector("EyeOff") { CouiIcons.Filled.EyeOff },
        vector("Fan") { CouiIcons.Filled.Fan },
        vector("Favorite") { CouiIcons.Filled.Favorite },
        vector("Feedback") { CouiIcons.Filled.Feedback },
        vector("Files") { CouiIcons.Filled.Files },
        vector("Fingerprint") { CouiIcons.Filled.Fingerprint },
        vector("Fish") { CouiIcons.Filled.Fish },
        vector("Flame") { CouiIcons.Filled.Flame },
        vector("FlipPhone") { CouiIcons.Filled.FlipPhone },
        vector("Foldable") { CouiIcons.Filled.Foldable },
        vector("Gamepad") { CouiIcons.Filled.Gamepad },
        vector("Globe") { CouiIcons.Filled.Globe },
        vector("Google") { CouiIcons.Filled.Google },
        vector("Grid") { CouiIcons.Filled.Grid },
        vector("GridSliders") { CouiIcons.Filled.GridSliders },
        vector("Headset") { CouiIcons.Filled.Headset },
        vector("Health") { CouiIcons.Filled.Health },
        vector("Info") { CouiIcons.Filled.Info },
        vector("Keyhole") { CouiIcons.Filled.Keyhole },
        vector("Lab") { CouiIcons.Filled.Lab },
        vector("Layers") { CouiIcons.Filled.Layers },
        vector("Leaf") { CouiIcons.Filled.Leaf },
        vector("Lightbulb") { CouiIcons.Filled.Lightbulb },
        vector("ListFilter") { CouiIcons.Filled.ListFilter },
        vector("Location") { CouiIcons.Filled.Location },
        vector("Lock") { CouiIcons.Filled.Lock },
        vector("LogSettings") { CouiIcons.Filled.LogSettings },
        vector("MessageBlocked") { CouiIcons.Filled.MessageBlocked },
        vector("Microphone") { CouiIcons.Filled.Microphone },
        vector("More") { CouiIcons.Filled.More },
        vector("MultiPhone") { CouiIcons.Filled.MultiPhone },
        vector("MusicNote") { CouiIcons.Filled.MusicNote },
        vector("NetworkBoost") { CouiIcons.Filled.NetworkBoost },
        vector("Next") { CouiIcons.Filled.Next },
        vector("PackageDownload") { CouiIcons.Filled.PackageDownload },
        vector("PanelEnterLeft") { CouiIcons.Filled.PanelEnterLeft },
        vector("PanelEnterRight") { CouiIcons.Filled.PanelEnterRight },
        vector("Pause") { CouiIcons.Filled.Pause },
        vector("Pen") { CouiIcons.Filled.Pen },
        vector("Phone") { CouiIcons.Filled.Phone },
        vector("PhoneSearch") { CouiIcons.Filled.PhoneSearch },
        vector("PhoneStack") { CouiIcons.Filled.PhoneStack },
        vector("Photo") { CouiIcons.Filled.Photo },
        vector("Plane") { CouiIcons.Filled.Plane },
        vector("Play") { CouiIcons.Filled.Play },
        vector("Popup") { CouiIcons.Filled.Popup },
        vector("PrivacyLock") { CouiIcons.Filled.PrivacyLock },
        vector("Processor") { CouiIcons.Filled.Processor },
        vector("Radar") { CouiIcons.Filled.Radar },
        vector("Refresh") { CouiIcons.Filled.Refresh },
        vector("Rings") { CouiIcons.Filled.Rings },
        vector("Rocket") { CouiIcons.Filled.Rocket },
        vector("Safe") { CouiIcons.Filled.Safe },
        vector("SafeBox") { CouiIcons.Filled.SafeBox },
        vector("Satellite") { CouiIcons.Filled.Satellite },
        vector("SatelliteBD") { CouiIcons.Filled.SatelliteBD },
        vector("Scan") { CouiIcons.Filled.Scan },
        vector("ScanDocument") { CouiIcons.Filled.ScanDocument },
        vector("SdCard") { CouiIcons.Filled.SdCard },
        vector("Send") { CouiIcons.Filled.Send },
        vector("Server") { CouiIcons.Filled.Server },
        vector("Setting") { CouiIcons.Filled.Setting },
        vector("SettingDetail") { CouiIcons.Filled.SettingDetail },
        vector("Share") { CouiIcons.Filled.Share },
        vector("ShieldCheck") { CouiIcons.Filled.ShieldCheck },
        vector("ShieldCode") { CouiIcons.Filled.ShieldCode },
        vector("ShieldFlash") { CouiIcons.Filled.ShieldFlash },
        vector("ShieldKey") { CouiIcons.Filled.ShieldKey },
        vector("ShieldUser") { CouiIcons.Filled.ShieldUser },
        vector("Shirt") { CouiIcons.Filled.Shirt },
        vector("SignalBlocked") { CouiIcons.Filled.SignalBlocked },
        vector("SimCard") { CouiIcons.Filled.SimCard },
        vector("Smartphone") { CouiIcons.Filled.Smartphone },
        vector("Snowflake") { CouiIcons.Filled.Snowflake },
        vector("Sos") { CouiIcons.Filled.Sos },
        vector("Speedometer") { CouiIcons.Filled.Speedometer },
        vector("SquareEyeClosed") { CouiIcons.Filled.SquareEyeClosed },
        vector("SquareLock") { CouiIcons.Filled.SquareLock },
        vector("Sun") { CouiIcons.Filled.Sun },
        vector("Sunrise") { CouiIcons.Filled.Sunrise },
        vector("Sunset") { CouiIcons.Filled.Sunset },
        vector("Thermometer") { CouiIcons.Filled.Thermometer },
        vector("Toolkit") { CouiIcons.Filled.Toolkit },
        vector("Transfer") { CouiIcons.Filled.Transfer },
        vector("UmbrellaRain") { CouiIcons.Filled.UmbrellaRain },
        vector("UserCheck") { CouiIcons.Filled.UserCheck },
        vector("UserCircle") { CouiIcons.Filled.UserCircle },
        vector("UserGroup") { CouiIcons.Filled.UserGroup },
        vector("Users") { CouiIcons.Filled.Users },
        vector("VideoCamera") { CouiIcons.Filled.VideoCamera },
        vector("Volume") { CouiIcons.Filled.Volume },
        vector("Wallet") { CouiIcons.Filled.Wallet },
        vector("WalletShield") { CouiIcons.Filled.WalletShield },
        vector("WandSpark") { CouiIcons.Filled.WandSpark },
        vector("Warning") { CouiIcons.Filled.Warning },
        vector("Widget") { CouiIcons.Filled.Widget },
        vector("Wifi") { CouiIcons.Filled.Wifi },
    )),
    IconSection("Outlined", R.string.icon_group_outlined, listOf(
        vector("Add") { CouiIcons.Outlined.Add },
        vector("AddCircle") { CouiIcons.Outlined.AddCircle },
        vector("Album") { CouiIcons.Outlined.Album },
        vector("Back") { CouiIcons.Outlined.Back },
        vector("BoltCircle") { CouiIcons.Outlined.BoltCircle },
        vector("Book") { CouiIcons.Outlined.Book },
        vector("Calendar") { CouiIcons.Outlined.Calendar },
        vector("Camera") { CouiIcons.Outlined.Camera },
        vector("ChartFile") { CouiIcons.Outlined.ChartFile },
        vector("Check") { CouiIcons.Outlined.Check },
        vector("ChevronDown") { CouiIcons.Outlined.ChevronDown },
        vector("Close") { CouiIcons.Outlined.Close },
        vector("CloudCheck") { CouiIcons.Outlined.CloudCheck },
        vector("CloudData") { CouiIcons.Outlined.CloudData },
        vector("CloudLink") { CouiIcons.Outlined.CloudLink },
        vector("DarkLight") { CouiIcons.Outlined.DarkLight },
        vector("Delete") { CouiIcons.Outlined.Delete },
        vector("Download") { CouiIcons.Outlined.Download },
        vector("Favorite") { CouiIcons.Outlined.Favorite },
        vector("FileClock") { CouiIcons.Outlined.FileClock },
        vector("FileQuestion") { CouiIcons.Outlined.FileQuestion },
        vector("Flashlight") { CouiIcons.Outlined.Flashlight },
        vector("GaugeCircle") { CouiIcons.Outlined.GaugeCircle },
        vector("Gift") { CouiIcons.Outlined.Gift },
        vector("Headset") { CouiIcons.Outlined.Headset },
        vector("Info") { CouiIcons.Outlined.Info },
        vector("Keyboard") { CouiIcons.Outlined.Keyboard },
        vector("LayoutSpliced") { CouiIcons.Outlined.LayoutSpliced },
        vector("ListAdd") { CouiIcons.Outlined.ListAdd },
        vector("ListFilter") { CouiIcons.Outlined.ListFilter },
        vector("MapPin") { CouiIcons.Outlined.MapPin },
        vector("Minus") { CouiIcons.Outlined.Minus },
        vector("More") { CouiIcons.Outlined.More },
        vector("NetworkTree") { CouiIcons.Outlined.NetworkTree },
        vector("Next") { CouiIcons.Outlined.Next },
        vector("OverlappingSquares") { CouiIcons.Outlined.OverlappingSquares },
        vector("Pen") { CouiIcons.Outlined.Pen },
        vector("PenLine") { CouiIcons.Outlined.PenLine },
        vector("Photo") { CouiIcons.Outlined.Photo },
        vector("Popup") { CouiIcons.Outlined.Popup },
        vector("RainMap") { CouiIcons.Outlined.RainMap },
        vector("Scan") { CouiIcons.Outlined.Scan },
        vector("Search") { CouiIcons.Outlined.Search },
        vector("Send") { CouiIcons.Outlined.Send },
        vector("Setting") { CouiIcons.Outlined.Setting },
        vector("Share") { CouiIcons.Outlined.Share },
        vector("SliderCustom") { CouiIcons.Outlined.SliderCustom },
        vector("SlidersCircle") { CouiIcons.Outlined.SlidersCircle },
        vector("SlidersSquare") { CouiIcons.Outlined.SlidersSquare },
        vector("Sort") { CouiIcons.Outlined.Sort },
        vector("SquareEdit") { CouiIcons.Outlined.SquareEdit },
        vector("Star") { CouiIcons.Outlined.Star },
        vector("Toolkit") { CouiIcons.Outlined.Toolkit },
        vector("Translate") { CouiIcons.Outlined.Translate },
        vector("VoiceAi") { CouiIcons.Outlined.VoiceAi },
        vector("WandSpark") { CouiIcons.Outlined.WandSpark },
        vector("WaveformCircle") { CouiIcons.Outlined.WaveformCircle },
    )),
    IconSection("Weather", R.string.icon_group_weather, listOf(
        vector("CloudyDay") { CouiIcons.Weather.CloudyDay },
        vector("CloudyNight") { CouiIcons.Weather.CloudyNight },
        vector("FloatingDust") { CouiIcons.Weather.FloatingDust },
        vector("Fog") { CouiIcons.Weather.Fog },
        vector("FreezingRain") { CouiIcons.Weather.FreezingRain },
        vector("Hail") { CouiIcons.Weather.Hail },
        vector("Haze") { CouiIcons.Weather.Haze },
        vector("Overcast") { CouiIcons.Weather.Overcast },
        vector("RainHeavy") { CouiIcons.Weather.RainHeavy },
        vector("RainModerate") { CouiIcons.Weather.RainModerate },
        vector("RainShowers") { CouiIcons.Weather.RainShowers },
        vector("RainStorm") { CouiIcons.Weather.RainStorm },
        vector("SandDust") { CouiIcons.Weather.SandDust },
        vector("SandStorm") { CouiIcons.Weather.SandStorm },
        vector("Sleet") { CouiIcons.Weather.Sleet },
        vector("SnowHeavy") { CouiIcons.Weather.SnowHeavy },
        vector("SnowLight") { CouiIcons.Weather.SnowLight },
        vector("SnowStorm") { CouiIcons.Weather.SnowStorm },
        vector("SunnyDay") { CouiIcons.Weather.SunnyDay },
        vector("SunnyNight") { CouiIcons.Weather.SunnyNight },
        vector("Thundershower") { CouiIcons.Weather.Thundershower },
        vector("ThundershowersWithHail") { CouiIcons.Weather.ThundershowersWithHail },
        vector("Thunderstorm") { CouiIcons.Weather.Thunderstorm },
        vector("Tornado") { CouiIcons.Weather.Tornado },
        vector("Typhoon") { CouiIcons.Weather.Typhoon },
        vector("Wind") { CouiIcons.Weather.Wind },
    )),
    IconSection("Bitmap", R.string.icon_group_bitmap, listOf(
        bitmap("DevicePair") { CouiIcons.Bitmap.DevicePair },
        bitmap("Family") { CouiIcons.Bitmap.Family },
        bitmap("GamepadWired") { CouiIcons.Bitmap.GamepadWired },
        bitmap("IdCard") { CouiIcons.Bitmap.IdCard },
        bitmap("RadarSweep") { CouiIcons.Bitmap.RadarSweep },
        bitmap("Smile") { CouiIcons.Bitmap.Smile },
        bitmap("WarrantyCard") { CouiIcons.Bitmap.WarrantyCard },
    )),
)
