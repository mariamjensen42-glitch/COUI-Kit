"""采集 Demo 多选弹窗的四条交互路径及 Perfetto 帧数据。"""

import argparse
import csv
from contextlib import contextmanager
import json
from pathlib import Path
import re
from statistics import quantiles
import subprocess
import time
from uuid import uuid4
from xml.etree import ElementTree


PACKAGE = "com.itos.coui.demo"
SCENARIOS = ("first_open", "long_scroll", "toggle", "reopen")
SEARCH = ("Search components and effects", "搜索组件和效果")
DIALOGS = ("Dialogs", "弹窗")
MATERIAL = ("Dialog background material", "弹窗背景材质")
CENTER = ("Center dialogs", "居中显示")
SHORT = ("Multi-choice dialog", "多选弹窗")
LONG = ("Multi-choice dialog (long list)", "多选弹窗（长列表）")
TITLE = ("Filter file types", "筛选文件类型")
CONFIRM = ("Confirm", "确定")
OPTIONS = (("Images", "图片"), ("Audio", "音频"), ("Video", "视频"))

TRACE_CONFIG = f'''
duration_ms: 60000
buffers {{ size_kb: 32768 fill_policy: DISCARD }}
data_sources {{ config {{ name: "android.surfaceflinger.frametimeline" }} }}
data_sources {{ config {{
    name: "linux.process_stats"
    process_stats_config {{ scan_all_processes_on_start: true }}
}} }}
data_sources {{ config {{
    name: "linux.ftrace"
    ftrace_config {{
        atrace_apps: "{PACKAGE}"
        atrace_categories: "gfx"
        atrace_categories: "input"
        atrace_categories: "view"
        atrace_categories: "wm"
        ftrace_events: "sched/sched_switch"
        ftrace_events: "sched/sched_waking"
    }}
}} }}
'''

# 同一次显示合成可能有多个 Demo 图层。每个 display token 只取最坏的应用图层。
FRAME_QUERY = '''
WITH markers(scenario, start_ts, end_ts) AS (VALUES {markers})
SELECT m.scenario, a.display_frame_token AS frame, MIN(a.ts) AS ts,
    MAX((a.ts + a.dur - e.ts - e.dur) / 1e6) AS overrun_ms,
    MAX(instr(a.jank_type, 'App Deadline Missed') > 0) AS app_missed,
    group_concat(DISTINCT a.jank_type) AS jank_types
FROM markers m
JOIN actual_frame_timeline_slice a ON a.ts >= m.start_ts AND a.ts < m.end_ts
JOIN process p ON p.upid = a.upid AND p.pid = {pid}
JOIN expected_frame_timeline_slice e ON e.upid = a.upid AND e.surface_frame_token = a.surface_frame_token
WHERE a.dur > 0 AND e.dur > 0 AND a.display_frame_token > 0
GROUP BY m.scenario, a.display_frame_token
ORDER BY m.start_ts, ts
'''

# 对单击开窗取应用收到抬手到首个弹窗图层对应的显示帧结束，供诊断首开停顿。
FIRST_WINDOW_QUERY = '''
WITH markers(scenario, start_ts, end_ts) AS (VALUES {markers}),
first_window AS (
    SELECT a.* FROM actual_frame_timeline_slice a
    JOIN process p USING (upid)
    JOIN markers m ON m.scenario = 'first_open' AND a.ts BETWEEN m.start_ts AND m.end_ts
    WHERE p.pid = {pid} AND a.dur > 0 AND a.display_frame_token > 0 AND a.present_type NOT LIKE '%Drop%'
      AND (a.layer_name LIKE '%VRI-Filter file types#%' OR a.layer_name LIKE '%VRI-筛选文件类型#%')
    ORDER BY a.ts LIMIT 1
), input_delivery AS (
    SELECT MAX(s.ts) AS up_ts FROM markers m
    JOIN first_window a ON m.scenario = 'first_open'
    JOIN slice s ON s.ts BETWEEN m.start_ts AND a.ts
    JOIN thread_track tr ON tr.id = s.track_id
    JOIN thread t USING (utid)
    WHERE t.tid = {pid} AND s.name LIKE 'deliverInputEvent src=0x1002 eventTimeNano=%'
    HAVING COUNT(*) = 2
)
SELECT (d.ts + d.dur - i.up_ts) / 1e6 AS ms
FROM actual_frame_timeline_slice d
JOIN first_window a USING (display_frame_token)
JOIN input_delivery i
WHERE d.layer_name IS NULL AND d.dur > 0 AND d.ts + d.dur > a.ts
ORDER BY d.ts LIMIT 1
'''


def require(condition, message):
    if not condition:
        raise RuntimeError(message)


class Device:
    def __init__(self, serial):
        self.serial = serial

    def adb(self, *arguments, stdin=None, binary=False):
        result = subprocess.run(
            ["adb", "-s", self.serial, *arguments], input=stdin, capture_output=True,
            encoding=None if binary else "utf-8", timeout=50,
        )
        if result.returncode:
            raise RuntimeError(f"ADB {arguments[0]} 失败：{result.stderr or result.stdout}")
        return result.stdout

    def shell(self, command, stdin=None):
        return self.adb("shell", command, stdin=stdin)

    def tree(self):
        xml = self.adb("exec-out", "uiautomator", "dump", "/dev/tty")
        start = xml.find("<hierarchy")
        end = xml.find("</hierarchy>", start)
        require(start >= 0 and end > start, f"无法读取界面：{xml.strip()}")
        tree = ElementTree.fromstring(xml[start:end + len("</hierarchy>")])
        require(any(n.get("package") == PACKAGE for n in tree.iter("node")), "Demo 不在前台")
        return tree

    def act(self, *commands):
        return self.shell(" && ".join(commands))

    def screenshot(self, path):
        path.write_bytes(self.adb("exec-out", "screencap", "-p", binary=True))


def find(tree, labels):
    return next((node for node in tree.iter("node") if node.get("package") == PACKAGE
                 and (node.get("text") in labels or node.get("content-desc") in labels)), None)


def node(tree, labels):
    match = find(tree, labels)
    require(match is not None, f"界面找不到 {labels[0]}")
    return match


def wait_for_tree(device, labels):
    deadline = time.monotonic() + 20
    while True:
        try:
            tree = device.tree()
            node(tree, labels)
            return tree
        except RuntimeError:
            if time.monotonic() >= deadline:
                raise
            time.sleep(0.5)


def checkable(tree, labels):
    for row in tree.iter("node"):
        if row.get("checkable") == "true" and find(row, labels) is not None:
            return row
    raise RuntimeError(f"找不到可勾选的行：{labels[0]}")


def bounds(element):
    return tuple(map(int, re.findall(r"\d+", element.attrib["bounds"])))


def tap(element):
    x1, y1, x2, y2 = bounds(element)
    return f"cmd input tap {(x1 + x2) // 2} {(y1 + y2) // 2}"


def swipe(element, start, end, duration):
    x1, y1, x2, y2 = bounds(element)
    x = (x1 + x2) // 2
    return f"cmd input swipe {x} {round(y1 + (y2-y1)*start)} {x} {round(y1 + (y2-y1)*end)} {duration}"


def prepare(device, centered):
    # 每轮重启 Demo 进程。页面导航和动画稳定等待均在采样窗口外。
    launch = device.shell(f"am start -S -W -n {PACKAGE}/.MainActivity")
    require("Error" not in launch, launch)
    device.act(tap(node(wait_for_tree(device, SEARCH), SEARCH)), "sleep 0.5", "cmd input text dialogs")
    device.act(tap(node(wait_for_tree(device, DIALOGS), DIALOGS)))
    tree = wait_for_tree(device, CENTER)
    center = checkable(tree, CENTER)
    require(center.get("checked") == "false", "弹窗居中开关初始状态不符")
    material = checkable(tree, MATERIAL)
    require(material.get("checked") == "true", "弹窗材质开关初始状态不符")
    if centered:
        device.act(tap(center), tap(material))
        tree = device.tree()
        require(checkable(tree, CENTER).get("checked") == "true" and checkable(tree, MATERIAL).get("checked") == "false",
                "未成功切换到居中实色")
    for _ in range(5):
        if find(tree, SHORT) is not None and find(tree, LONG) is not None:
            return tap(node(tree, SHORT)), tap(node(tree, LONG))
        scrolling = next(n for n in tree.iter("node") if n.get("scrollable") == "true")
        device.act(swipe(scrolling, .8, .27, 340))
        tree = device.tree()
    raise RuntimeError("弹窗页没有同时显示普通和长列表示例")


@contextmanager
def trace(device, path):
    remote = f"/data/misc/perfetto-traces/coui-{uuid4().hex}.pftrace"
    output = device.shell(f"perfetto --background-wait --txt -c - -o {remote}", stdin=TRACE_CONFIG)
    pid = next((line.strip() for line in output.splitlines() if line.strip().isdigit()), "")
    require(pid, f"Perfetto 未返回有效 PID：{output}")
    try:
        yield
    finally:
        device.shell(f"kill -TERM {pid} 2>/dev/null || true")
        device.shell(f"for i in $(seq 1 30); do kill -0 {pid} 2>/dev/null || break; sleep 0.1; done")
        device.adb("pull", remote, str(path))
        device.shell(f"rm -f {remote}")


def measure(device, *commands):
    output = device.act("date +%s%N", *commands, "sleep 0.8", "date +%s%N")
    times = [int(line) for line in output.splitlines() if re.fullmatch(r"\d{19}", line.strip())]
    require(len(times) == 2 and times[0] < times[1], f"无法确定操作窗口：{output.strip()}")
    return times


def run_iteration(device, directory, centered, required_pipeline=None):
    open_short, open_long = prepare(device, centered)
    pid = int(device.shell(f"pidof -s {PACKAGE}").strip())
    gfxinfo = device.shell(f"dumpsys gfxinfo {PACKAGE}")
    pipeline = "\n".join(line for line in gfxinfo.splitlines() if "Pipeline" in line)
    (directory / "pipeline.txt").write_text(pipeline + "\n", encoding="utf-8")
    if required_pipeline:
        require(f"Pipeline={required_pipeline}" in pipeline, f"渲染管线不符：{gfxinfo}")
    windows = {}
    back = "cmd input keyevent KEYCODE_BACK"
    with trace(device, directory / "multi-choice.pftrace"):
        windows["first_open"] = measure(device, open_short)
        short = device.tree()
        node(short, TITLE)
        original_checks = [checkable(short, labels).get("checked") for labels in OPTIONS]
        taps = [tap(checkable(short, labels)) for labels in OPTIONS]
        windows["toggle"] = measure(device, " && sleep 0.075 && ".join(taps * 3))
        toggled = device.tree()
        require([checkable(toggled, labels).get("checked") for labels in OPTIONS]
                == ["false" if value == "true" else "true" for value in original_checks], "连续勾选结果不符")
        device.act(back, "sleep 0.6", open_long)
        long = device.tree()
        scrolling = next(n for n in long.iter("node") if n.get("scrollable") == "true")
        before = [n.get("text") for n in scrolling.iter("node") if n.get("checkable") == "true"]
        footer = bounds(node(long, CONFIRM))
        fast_swipe = swipe(scrolling, .83, .20, 120)
        windows["long_scroll"] = measure(device, *(f"{fast_swipe} && sleep 0.18" for _ in range(3)))
        scrolled = device.tree()
        require(bounds(node(scrolled, CONFIRM)) == footer, "滚动时操作区位置发生变化")
        scrolling = next(n for n in scrolled.iter("node") if n.get("scrollable") == "true")
        after = [n.get("text") for n in scrolling.iter("node") if n.get("checkable") == "true"]
        require(before and after and before != after, "未观察到列表滚动")
        device.screenshot(directory / "long-scroll.png")
        device.act(back, "sleep 0.6", open_short, "sleep 0.6")
        windows["reopen"] = measure(device, *(f"{back} && sleep 0.38 && {open_short} && sleep 0.38" for _ in range(4)))
        reopened = device.tree()
        node(reopened, TITLE)
        require([checkable(reopened, labels).get("checked") for labels in OPTIONS] == original_checks,
                "快速关开后应恢复原有勾选")
        device.screenshot(directory / "reopen.png")
    (directory / "windows.json").write_text(json.dumps({"pid": pid, "epoch_ns": windows}, indent=2) + "\n", encoding="utf-8")
    device.act(back, "sleep 0.7")


def trace_context(path, tp):
    # 将设备实时钟边界转成 Perfetto 的 BOOTTIME，检查采集中是否发生时钟跳变。
    clocks = list(tp.query("SELECT ts - clock_value AS offset FROM clock_snapshot WHERE clock_name = 'REALTIME'"))
    offsets = [clock.offset for clock in clocks]
    require(offsets and max(offsets) - min(offsets) < 5_000_000, f"设备与 trace 时钟无法对齐：{path}")
    offset = sorted(offsets)[len(offsets) // 2]
    context = json.loads(path.with_name("windows.json").read_text(encoding="utf-8"))
    trace_bounds = next(iter(tp.query("SELECT start_ts, end_ts FROM trace_bounds")))
    spans = []
    for scenario in SCENARIOS:
        start, end = map(int, context["epoch_ns"][scenario])
        require(trace_bounds.start_ts < start + offset < end + offset < trace_bounds.end_ts,
                f"{scenario} 超出 trace 覆盖范围：{path}")
        spans.append(f"('{scenario}', {start + offset}, {end + offset})")
    return {"markers": ", ".join(spans), "pid": int(context["pid"])}


def max_missed_streak(frames):
    longest = 0
    current = 0
    for frame in frames:
        current = current + 1 if frame.app_missed else 0
        longest = max(longest, current)
    return longest


def analyze(out, groups, processor):
    from perfetto.trace_processor import TraceProcessor, TraceProcessorConfig

    report = {}
    with (out / "frames.csv").open("w", encoding="utf-8", newline="") as file:
        writer = csv.writer(file)
        writer.writerow(["mode", "run", "scenario", "display_frame_token", "ts_ns", "overrun_ms", "app_missed", "jank_types"])
        for mode, paths in groups.items():
            by_scenario = {scenario: [] for scenario in SCENARIOS}
            first_window_ms = []
            for index, path in enumerate(paths, start=1):
                with TraceProcessor(trace=str(path), config=TraceProcessorConfig(bin_path=processor, load_timeout=40)) as tp:
                    context = trace_context(path, tp)
                    frames = list(tp.query(FRAME_QUERY.format(**context)))
                    sample = next(iter(tp.query(FIRST_WINDOW_QUERY.format(**context))), None)
                    first_window_ms.append(round(sample.ms, 2) if sample is not None else None)
                for scenario in SCENARIOS:
                    samples = [frame for frame in frames if frame.scenario == scenario]
                    require(len(samples) >= 2, f"{mode} 第 {index} 轮 {scenario} 有效帧不足：{len(samples)}")
                    by_scenario[scenario].append(samples)
                    for f in samples:
                        writer.writerow([mode, index, scenario, f.frame, f.ts, f.overrun_ms, f.app_missed, f.jank_types])
            report[mode] = {}
            for scenario, runs in by_scenario.items():
                frames = [frame for samples in runs for frame in samples]
                overrun = [frame.overrun_ms for frame in frames]
                percentiles = quantiles(overrun, n=100, method="inclusive")
                report[mode][scenario] = dict(
                    frames=len(frames), app_missed=sum(f.app_missed or 0 for f in frames),
                    missed_by_run=[sum(f.app_missed or 0 for f in samples) for samples in runs],
                    longest_missed_streak=max(map(max_missed_streak, runs)),
                    positive_overruns=sum(value > 0 for value in overrun),
                    overrun_p95_ms=round(percentiles[94], 2), overrun_p99_ms=round(percentiles[98], 2),
                    overrun_max_ms=round(max(overrun), 2),
                )
            report[mode]["first_open"]["app_up_to_first_display_frame_ms_by_run"] = first_window_ms
    rendered = json.dumps(report, ensure_ascii=False, indent=2)
    (out / "summary.json").write_text(rendered + "\n", encoding="utf-8")
    print(rendered)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--serial", help="明确选定的 ADB 设备序列号")
    parser.add_argument("--out", type=Path, required=True, help="仓库外的产物目录")
    parser.add_argument("--runs", type=int, default=5, help="每种窗口配置的采集轮数")
    parser.add_argument("--require-pipeline", help="采集前必须使用的 HWUI 渲染管线")
    parser.add_argument("--trace-processor", help="可选的本机 trace_processor_shell 路径")
    phases = parser.add_mutually_exclusive_group()
    phases.add_argument("--analyze-only", action="store_true", help="仅重新分析已采集的 trace")
    phases.add_argument("--capture-only", action="store_true", help="仅采集 trace，稍后离线分析")
    args = parser.parse_args()
    if not args.analyze_only and (not args.serial or args.runs < 1):
        parser.error("采集须指定 --serial，且采集轮数至少为 1")
    modes = ("bottom-blur", "center-solid")
    if not args.analyze_only:
        args.out.mkdir(parents=True, exist_ok=False)
        device = Device(args.serial)
        package = device.shell(f"dumpsys package {PACKAGE}")
        require("versionName=" in package and "DEBUGGABLE" not in package, "请先覆盖安装 Demo 的 Release APK")
        for name, command in {
            "package": f"dumpsys package {PACKAGE}", "display": "dumpsys display",
            "apk": f"sha256sum $(pm path {PACKAGE} | cut -d: -f2-)",
            "device": "getprop ro.product.model; getprop ro.kernel.qemu; getprop ro.build.fingerprint",
            "settings": "settings get global animator_duration_scale; settings get global transition_animation_scale; "
                        "settings get global window_animation_scale; getprop debug.hwui.renderer; cmd window user-rotation",
            "compilation": f"pm art dump {PACKAGE}",
        }.items():
            (args.out / f"{name}.txt").write_text(device.shell(command), encoding="utf-8")
        for mode in modes:
            for index in range(1, args.runs + 1):
                print(f"采集 {mode} {index}/{args.runs}", flush=True)
                directory = args.out / mode / f"run-{index:02}"
                directory.mkdir(parents=True)
                run_iteration(device, directory, centered=mode == "center-solid", required_pipeline=args.require_pipeline)
    if args.capture_only:
        return
    groups = {mode: sorted((args.out / mode).glob("run-*/multi-choice.pftrace")) for mode in modes}
    require(all(groups.values()), "两种窗口配置均须有采集产物")
    analyze(args.out, groups, args.trace_processor)


if __name__ == "__main__":
    main()
