"""Run against one emulator with the debug APK installed; no provider credentials."""
import json
from pathlib import Path
import re
import subprocess
import tempfile
import time
from xml.etree import ElementTree

FLOWS = Path(__file__).resolve().parent


def output(*args):
    return subprocess.check_output(args)


def set_minimum_contrast():
    subprocess.run(["adb", "shell", "uiautomator", "dump", "/sdcard/window.xml"], check=True)
    root = ElementTree.fromstring(output("adb", "shell", "cat", "/sdcard/window.xml"))
    slider = next(node for node in root.iter("node") if node.get("class") == "android.widget.SeekBar")
    x0, y0, x1, y1 = map(int, re.findall(r"\d+", slider.attrib["bounds"]))
    y = str((y0 + y1) // 2)
    subprocess.run(["adb", "shell", "input", "swipe", str((x0+x1)//2), y, str(x0), y, "650"], check=True)


def verify_capture(path, expected):
    info = json.loads(output("ffprobe", "-v", "error", "-show_streams", "-of", "json", str(path)))
    video = next(stream for stream in info["streams"] if stream["codec_type"] == "video")
    assert (video["width"], video["height"]) == expected, video
    assert video["codec_name"] == "h264"
    # At minimum contrast the shader outputs mid-gray across the entire image.
    pixels = output("ffmpeg", "-v", "error", "-i", str(path), "-vf",
                    "fps=2,scale=8:8,format=gray", "-f", "rawvideo", "-")
    frames = [pixels[i:i+64] for i in range(0, len(pixels), 64)]
    gray = [all(120 <= value <= 136 for value in frame) for frame in frames]
    assert any(gray), "Minimum contrast did not reach the RTMP receiver"
    last_gray = len(gray) - gray[::-1].index(True) - 1
    assert any(not g for g in gray[:gray.index(True)]), "No original video before adjustment"
    assert any(not g for g in gray[last_gray+1:]), "No restored video after adjustment"
    print(f"{expected}: H.264, {len(frames)} sampled frames, live contrast and restore passed", flush=True)


def main():
    subprocess.run(["adb", "reverse", "tcp:1935", "tcp:1935"], check=True)
    try:
        with tempfile.TemporaryDirectory() as folder:
            for fmt, expected in [("landscape", (1280, 720)), ("portrait", (720, 1280))]:
                path = Path(folder) / f"{fmt}.flv"
                receiver = subprocess.Popen(["ffmpeg", "-nostdin", "-v", "error", "-listen", "1",
                                             "-i", "rtmp://127.0.0.1:1935/live/test", "-c", "copy", str(path)])
                try:
                    subprocess.run(["maestro", "test", "-e", f"FORMAT={fmt}", str(FLOWS/"start.yaml")], check=True)
                    set_minimum_contrast()
                    time.sleep(3)
                    subprocess.run(["maestro", "test", str(FLOWS/"stop.yaml")], check=True)
                    receiver.wait(timeout=20)
                    verify_capture(path, expected)
                finally:
                    if receiver.poll() is None:
                        receiver.kill()
                        receiver.wait()
    finally:
        subprocess.run(["adb", "reverse", "--remove", "tcp:1935"], check=False)


if __name__ == "__main__":
    main()
