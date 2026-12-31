# 图标来源

- `CouiIcons.Filled.Add`：时钟（`com.coloros.alarmclock`）
- 相册底栏与悬浮图标：相册（`com.coloros.gallery3d`）
- `Share`、`Info`、`Favorite`、`Pen`、`Outlined.Delete`、`Translate`、`ScanDocument`：相册看图页（`com.coloros.gallery3d`）。`Filled.Share` 和 `Filled.Pen` 从原厂轮廓派生。
- `Filled.Delete`：参考通知侧滑菜单静态删除图标（`com.android.systemui:drawable/ic_delete_final`）的实心样式，轮廓与相册的 `Outlined.Delete` 对齐。
- 隐私与安全页面图标：安全与隐私（`com.oplus.securitypermission`）
- 云服务底栏与顶栏图标：云服务（`com.heytap.cloud`）
- `Filled.Headset` 由云服务的 `Outlined.Headset` 填实耳罩派生。
- `Scan`、`Outlined.Setting`：账号页顶栏（`com.oplus.account`）；`Filled.Setting` 由同一原厂轮廓派生。
- `CouiIcons.Bitmap`：账号页列表（`com.oplus.account`）。电子保修卡和游戏记录取自页面服务配置引用的原图，其余取自 APK。
- `Next`：设置（`com.android.settings`）的 `coui_btn_next_normal`。
- `Popup`：设置（`com.android.settings`）「音量键默认调节」菜单行使用的 `coui_pop_up_next_normal`。
- 菜单行尾勾选图标：录音（`com.coloros.soundrecorder` 17.8.8）的 `coui_menu_ic_checkbox_selected_new`。
- `Outlined.Camera`、`Outlined.Keyboard`、`Outlined.AddCircle`、`Filled.Send`：小布助手（`com.heytap.speechassist`）主页输入栏。`Outlined.Send` 和 `Filled.AddCircle` 由对应的原厂图标派生。
- 手机管家图标见[资源对照表](#手机管家)。
- 天气、生活与操作图标见[补充资源表](#天气生活与操作)。
- 其余当前 `CouiIcons` 图标：设置（`com.android.settings`）

## 手机管家

来源为 `com.coloros.phonemanager` 17.3.13 的 `res/drawable`。保留原始路径、填充规则与透明度，将单色填充映射到图标库已有的日夜色板。下表省略 `CouiIcons.` 前缀。

| 图标 | 原始资源 |
| --- | --- |
| `Filled.PackageDownload` | `ic_clear_apk_file` |
| `Filled.Layers` | `ic_clear_app_compress` |
| `Filled.MusicNote` | `ic_clear_audio` |
| `Filled.Document` | `ic_clear_doc_file` |
| `Filled.Files` | `ic_clear_file_dedup` |
| `Filled.Server` | `ic_clear_other_system_resource` |
| `Filled.SdCard` | `ic_clear_sdcard` |
| `Filled.VideoCamera` | `ic_clear_video` |
| `Filled.Widget` | `ic_clear_widget` |
| `Filled.Briefcase` | `main_tag_tool_kit` |
| `Filled.AppClock` | `ic_clear_unused_app` |
| `Filled.Rocket` | `ic_toolbox_opt_boost` |
| `Filled.Broom` | `main_embedding_tag_clear` |
| `Filled.Refresh` | `main_scan_result_app_management` |
| `Filled.SimCard` | `main_scan_result_auto_switch_primary_card` |
| `Filled.Smartphone` | `main_scan_result_device_admn` |
| `Filled.Compass` | `main_scan_result_findphone` |
| `Filled.BatteryLeaf` | `main_scan_result_high_performance_mode` |
| `Filled.LogSettings` | `main_scan_result_log` |
| `Filled.Cube` | `main_tag_app_control` |
| `Filled.Processor` | `main_tag_supercompution` |
| `Filled.Speedometer` | `tool_network_detect` |
| `Filled.NetworkBoost` | `main_scan_result_channel_network_acceleration` |
| `Filled.CloudUpload` | `main_scan_result_cloud_space_update` |
| `Filled.CloudCode` | `main_scan_result_dev` |
| `Filled.CloudSync` | `tool_backup` |
| `Filled.SignalBlocked` | `tool_intercept` |
| `Filled.Globe` | `tool_network_diagnosis` |
| `Filled.Fingerprint` | `main_scan_result_finger_scan` |
| `Filled.ShieldCode` | `main_scan_result_permissions` |
| `Filled.EyeLock` | `main_scan_result_privacy_protect` |
| `Filled.UserCheck` | `tool_authentication` |
| `Filled.MessageBlocked` | `tool_block_mms` |
| `Filled.Child` | `tool_children_space` |
| `Filled.Keyhole` | `tool_code_book` |
| `Filled.Safe` | `tool_data_protect` |
| `Filled.Warning` | `tool_emergence` |
| `Filled.PhoneSearch` | `tool_find_phone` |
| `Outlined.Sort` | `clear_filter_icon` |
| `Outlined.OverlappingSquares` | `main_entry_app_clone` |
| `Outlined.Toolkit` | `main_navigation_toolkit_normal` |
| `Filled.Toolkit` | `main_navigation_toolkit_selected` |

## 天气、生活与操作

天气来自 `com.coloros.weather2` 17.9.4，手机管家来自 `com.coloros.phonemanager` 17.3.13，账号来自 `com.oplus.account` EXP_10.01.002_94362b2。表中列出各包的 drawable 名称。

`Weather` 同时取对应的 `_dark` 资源，保留原始颜色、尺寸和路径，日夜相同时共用一份。其余图标保留路径、描边和透明度，将宿主色与固定单色适配为库内日夜中性色，芯片和用户组沿用绿色和蓝色。

| 图标 | 应用 | 原始资源 |
| --- | --- | --- |
| `Filled.EyeOff` | 天气 | `coui_btn_eye_off` |
| `Filled.Eye` | 天气 | `coui_btn_eye_on` |
| `Filled.Feedback` | 天气 | `feedback_fill` |
| `Filled.Pause` | 天气 | `ic_rain_pause` |
| `Filled.Play` | 天气 | `ic_rain_play` |
| `Filled.Building` | 天气 | `icon_building` |
| `Filled.Thermometer` | 天气 | `icon_notice_abnormal_sensible_temperature` |
| `Filled.Shirt` | 天气 | `icon_notice_life_index_dress` |
| `Filled.Fish` | 天气 | `icon_notice_life_index_fishing` |
| `Filled.Bus` | 天气 | `icon_notice_life_index_traffic` |
| `Filled.UmbrellaRain` | 天气 | `icon_notice_raining` |
| `Filled.Flame` | 天气 | `icon_notice_warning_firework` |
| `Filled.Snowflake` | 天气 | `icon_notice_warning_snow` |
| `Filled.Droplet` | 天气 | `icon_notification_rain_chart_2` |
| `Filled.Sunrise` | 天气 | `icon_realtime_notify_sunrise` |
| `Filled.Sunset` | 天气 | `icon_realtime_notify_sunset` |
| `Filled.Leaf` | 天气 | `operation_air_icon` |
| `Filled.Lightbulb` | 天气 | `operation_exp_outings` |
| `Filled.AiChip` | 手机管家 | `main_tag_ai_engine` |
| `Filled.UserGroup` | 手机管家 | `tool_multi_user` |
| `Outlined.ListAdd` | 天气 | `city_btn` |
| `Outlined.SquareEdit` | 天气 | `color_menu_ic_edit_normal` |
| `Outlined.Check` | 天气 | `color_menu_ic_save_normal` |
| `Outlined.Star` | 天气 | `coui_touchsearch_collect_popup` |
| `Outlined.ChevronDown` | 天气 | `ic_arrow_down_24dp` |
| `Outlined.MapPin` | 天气 | `ic_get_location` |
| `Outlined.Minus` | 天气 | `ic_minus_sign` |
| `Outlined.CloudCheck` | 天气 | `icon_refresh_success_cloud_svg` |
| `Outlined.RainMap` | 天气 | `rain_btn_new` |
| `Outlined.Flashlight` | 账号 | `coui_component_flashlight_on` |
| `Outlined.BoltCircle` | 手机管家 | `ai_instant_cube` |
| `Outlined.SlidersCircle` | 手机管家 | `ai_intelligent_control` |
| `Outlined.WaveformCircle` | 手机管家 | `ai_keep_alive` |
| `Outlined.GaugeCircle` | 手机管家 | `ai_quantum_detection` |
| `Outlined.PenLine` | 手机管家 | `edit` |
| `Outlined.Calendar` | 手机管家 | `ic_calender` |
| `Outlined.Download` | 手机管家 | `ic_clear_menu_move` |
| `Outlined.NetworkTree` | 手机管家 | `ic_storage_clean` |
| `Outlined.SlidersSquare` | 手机管家 | `ic_sys_maint_bg_control` |
| `Outlined.Book` | 手机管家 | `ic_wiki` |
| `Outlined.VoiceAi` | 手机管家 | `main_tag_ai_voice_detect` |
| `Outlined.ChartFile` | 手机管家 | `system_clear_data_icon` |
| `Outlined.FileClock` | 手机管家 | `system_clear_log_icon` |
| `Outlined.FileQuestion` | 手机管家 | `system_clear_other_icon` |
| `Weather.SunnyDay` | 天气 | `ic_hour_sunny_day` |
| `Weather.SunnyNight` | 天气 | `ic_hour_sunny_night` |
| `Weather.CloudyDay` | 天气 | `ic_hour_cloudy_day` |
| `Weather.CloudyNight` | 天气 | `ic_hour_cloudy_night` |
| `Weather.Overcast` | 天气 | `ic_hour_overcast` |
| `Weather.Fog` | 天气 | `ic_hour_fog` |
| `Weather.Haze` | 天气 | `ic_hour_haze` |
| `Weather.Wind` | 天气 | `ic_hour_wind` |
| `Weather.RainShowers` | 天气 | `ic_hour_rain_showers` |
| `Weather.RainModerate` | 天气 | `ic_hour_rain_moderate` |
| `Weather.RainHeavy` | 天气 | `ic_hour_rain_heavy` |
| `Weather.RainStorm` | 天气 | `ic_hour_rain_storm` |
| `Weather.FreezingRain` | 天气 | `ic_hour_freez_rain` |
| `Weather.Hail` | 天气 | `ic_hour_hail` |
| `Weather.Sleet` | 天气 | `ic_hour_sleet` |
| `Weather.SnowLight` | 天气 | `ic_hour_snow_light` |
| `Weather.SnowHeavy` | 天气 | `ic_hour_snow_heavy` |
| `Weather.SnowStorm` | 天气 | `ic_hour_snow_storm` |
| `Weather.Thundershower` | 天气 | `ic_hour_thundershower` |
| `Weather.ThundershowersWithHail` | 天气 | `ic_hour_thundershowers_with_hail` |
| `Weather.Thunderstorm` | 天气 | `ic_hour_thunderstorm` |
| `Weather.FloatingDust` | 天气 | `ic_hour_floating_dust` |
| `Weather.SandDust` | 天气 | `ic_hour_sand_dust` |
| `Weather.SandStorm` | 天气 | `ic_hour_sand_storm` |
| `Weather.Tornado` | 天气 | `ic_hour_tornado` |
| `Weather.Typhoon` | 天气 | `ic_hour_typhoon` |
