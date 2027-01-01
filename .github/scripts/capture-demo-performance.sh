#!/usr/bin/env bash
set -euo pipefail

output="$RUNNER_TEMP/coui-demo-performance"
serial="${ANDROID_SERIAL:?缺少 Android Emulator Runner 提供的序列号}"
package=com.itos.coui.demo
apk=demo/build/outputs/apk/release/demo-release.apk
mkdir -p "$output"

collect_diagnostics() {
  local status=$?
  if (( status != 0 )); then
    adb -s "$serial" exec-out screencap -p > "$output/failure.png" || true
    adb -s "$serial" shell dumpsys activity lastanr > "$output/last-anr.txt" 2>&1 || true
  fi
  adb -s "$serial" logcat -d > "$output/logcat.txt" 2>&1 || true
}
trap collect_diagnostics EXIT

printf '%s\n' "$GITHUB_SHA" > "$output/commit.txt"
sha256sum "$apk" > "$output/apk-sha256.txt"
[[ "$serial" == emulator-* ]]
[[ "$(adb -s "$serial" shell getprop ro.kernel.qemu)" == 1 ]]
adb -s "$serial" install -r "$apk"
adb -s "$serial" shell cmd package compile -m speed -f "$package"
adb -s "$serial" shell wm dismiss-keyguard
adb -s "$serial" shell cmd window user-rotation lock 0
# 等比调整分辨率和密度，保留 Pixel 6 的逻辑布局尺寸。
adb -s "$serial" shell wm size 720x1600
adb -s "$serial" shell wm density 280
adb -s "$serial" shell settings put global window_animation_scale 1
adb -s "$serial" shell settings put global transition_animation_scale 1
adb -s "$serial" shell settings put global animator_duration_scale 1
adb -s "$serial" shell setprop debug.hwui.renderer skiavk
# sys.boot_completed 后系统仍会初始化应用和界面。启动 Demo 前先留出稳定时间。
sleep 45
adb -s "$serial" shell am start -S -W -n "$package/.MainActivity"
adb -s "$serial" shell dumpsys gfxinfo "$package" > "$output/gfxinfo.txt"
grep -F 'Pipeline=Skia (Vulkan)' "$output/gfxinfo.txt"

"$RUNNER_TEMP/coui-perf-venv/bin/python" demo/tools/multi_choice_perf.py \
  --serial "$serial" --out "$output/measurements" --runs 1 --capture-only
