"""숨은컷 롱폼 렌더러: 16:9 이미지 + 내레이션 + 자막 → 1920x1080 MP4.

사용법: python3 render_long.py <config.json>
config: {"audio": 경로, "words": [[단어, 시작, 끝], ...] 또는 "words_file": 경로,
         "scenes": [[시작초, 이미지경로, 챕터제목 또는 null], ...], "out": 경로}
경로는 config 파일 위치 기준 상대경로. 크레딧 사용 없음.
"""
import json
import subprocess
import sys
from pathlib import Path

from PIL import Image, ImageDraw

sys.argv = sys.argv[:2]  # render.py 의 인자 해석과 충돌 방지
import render as R  # noqa: E402  (글꼴·텍스트·자막 분할 함수 재사용)

W, H, FPS = 1920, 1080, 30
XFADE = 0.6
CH_SEC, CH_FADE = 3.2, 0.4
WHITE, AMBER = R.WHITE, R.AMBER


class Scene:
    def __init__(self, path, idx):
        src = R.content_crop(Image.open(path).convert("RGB"))
        self.big = R.cover(src, int(W * 1.12), int(H * 1.12))
        self.dir = idx % 4  # 장면마다 줌/이동 방향을 바꿈

    def frame(self, p):
        z = 1 + 0.10 * (p if self.dir % 2 == 0 else 1 - p)
        cw, ch = self.big.width / z, self.big.height / z
        slack_x = self.big.width - cw
        drift = p if self.dir < 2 else 1 - p
        x0 = slack_x * (0.3 + 0.4 * drift)
        y0 = (self.big.height - ch) / 2
        return self.big.resize((W, H), Image.BILINEAR, box=(x0, y0, x0 + cw, y0 + ch))


def vignette():
    ov = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    d = ImageDraw.Draw(ov)
    for i in range(260):  # 하단 자막 가독성용 그라데이션
        d.line([(0, H - 1 - i), (W, H - 1 - i)], fill=(0, 0, 0, int(170 * (1 - i / 260))))
    tag = "숨은컷"
    R.draw_text(d, W - 60 - R.text_w(tag, 900, 34), 70, tag, 900, 34, (255, 255, 255, 200), stroke=3)
    return ov


def chapter_layer(title):
    ov = Image.new("RGBA", (W, 200), (0, 0, 0, 0))
    d = ImageDraw.Draw(ov)
    num, _, name = title.partition("|")
    w = max(R.text_w(num, 700, 38), R.text_w(name, 900, 68)) + 90
    d.rectangle([0, 20, w, 190], fill=(8, 8, 12, 200))
    d.rectangle([0, 20, 12, 190], fill=AMBER)
    R.draw_text(d, 50, 80, num.strip(), 700, 38, AMBER)
    R.draw_text(d, 50, 160, name.strip(), 900, 68, WHITE)
    return ov


def caption_layer(chunk, active, cache={}):
    key = (id(chunk), active)
    if key not in cache:
        texts = [w[0] for w in chunk]
        full = " ".join(texts)
        size = 64
        while R.text_w(full, 900, size) > W - 240:
            size -= 4
        ov = Image.new("RGBA", (W, 160), (0, 0, 0, 0))
        d = ImageDraw.Draw(ov)
        x = (W - R.text_w(full, 900, size)) / 2
        for i, t in enumerate(texts):
            x = R.draw_text(d, x, 110, t, 900, size, AMBER if i == active else WHITE, stroke=6)
            x += R.text_w(" ", 900, size)
        cache[key] = ov
    return cache[key]


def main(cfg_path):
    cfg_path = Path(cfg_path).resolve()
    base = cfg_path.parent
    cfg = json.loads(cfg_path.read_text())
    words = cfg.get("words") or json.loads((base / cfg["words_file"]).read_text())
    audio = base / cfg["audio"]
    dur = float(subprocess.check_output(
        ["ffprobe", "-v", "error", "-show_entries", "format=duration", "-of", "csv=p=0", str(audio)]))
    total = dur + 1.0
    scenes = [(t, Scene(base / p, i), ch) for i, (t, p, ch) in enumerate(cfg["scenes"])]
    ends = [s[0] for s in scenes[1:]] + [total]
    chapters = [(t, chapter_layer(ch)) for t, _, ch in scenes if ch]
    vig = vignette()
    chunks = R.chunk_words(words, max_chars=cfg.get("max_chars", 24))
    starts = [c[0][1] for c in chunks]

    out = base / cfg["out"]
    out.parent.mkdir(parents=True, exist_ok=True)
    ff = subprocess.Popen([
        "ffmpeg", "-y", "-loglevel", "error",
        "-f", "rawvideo", "-pix_fmt", "rgb24", "-s", f"{W}x{H}", "-r", str(FPS), "-i", "-",
        "-i", str(audio),
        "-af", "loudnorm=I=-14:TP=-1.5:LRA=11,apad",
        "-c:v", "libx264", "-preset", "medium", "-crf", "20", "-pix_fmt", "yuv420p",
        "-c:a", "aac", "-b:a", "192k", "-t", f"{total:.2f}", "-movflags", "+faststart",
        str(out)], stdin=subprocess.PIPE)

    n = int(total * FPS)
    for f in range(n):
        t = f / FPS
        i = max(k for k, s in enumerate(scenes) if s[0] <= t)
        st, sc, _ = scenes[i]
        frame = sc.frame((t - st) / max(ends[i] - st, 0.1))
        if i > 0 and t - st < XFADE:
            pst, psc, _ = scenes[i - 1]
            prev = psc.frame(min(1.0, (t - pst) / max(ends[i - 1] - pst, 0.1)))
            frame = Image.blend(prev, frame, (t - st) / XFADE)
        frame = frame.convert("RGBA")
        frame.alpha_composite(vig)
        for ct, layer in chapters:  # 챕터 제목 (몇 초간 표시)
            if ct <= t < ct + CH_SEC:
                a = min(1.0, (t - ct) / CH_FADE, (ct + CH_SEC - t) / CH_FADE)
                lay = layer if a >= 1 else Image.blend(Image.new("RGBA", layer.size, (0, 0, 0, 0)), layer, a)
                frame.alpha_composite(lay, (0, 90))
        ci = max((k for k, s in enumerate(starts) if s <= t + 0.05), default=None)
        if ci is not None and t < chunks[ci][-1][2] + 0.6:
            chunk = chunks[ci]
            active = max((k for k, w in enumerate(chunk) if w[1] <= t + 0.05), default=0)
            frame.alpha_composite(caption_layer(chunk, active), (0, H - 190))
        ff.stdin.write(frame.convert("RGB").tobytes())
        if f % 1800 == 0:
            print(f"{f}/{n}", flush=True)
    ff.stdin.close()
    ff.wait()
    print("done", out)


if __name__ == "__main__":
    main(sys.argv[1])
