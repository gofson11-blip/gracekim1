"""오늘의 반격 롱폼 렌더러: 섹션별 내레이션 + 장면 그림 + 자막 → 1920x1080 MP4.

사용법: python3 src/render_long.py pilot
"""
import json
import subprocess
import sys
from pathlib import Path

from fontTools.ttLib import TTFont
from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "assets"
OUT = ROOT / "output"
FONT_DIR = ROOT.parent / "shorts" / "src" / "fonts"

W, H, FPS = 1920, 1080, 30
GAP = 1.6        # 섹션 사이 쉼
END_HOLD = 10.0  # 최종 화면(유튜브 최종 화면 요소용)
XFADE = 0.5
WHITE = (250, 248, 242)
YELLOW = (255, 214, 64)

# 섹션 번호, 시작 단어(None=섹션 시작), 이미지
SCENES = [
    (1, None, "s_box"), (1, "그런데", "s_mail"), (1, "오늘은", "s_box"),
    (2, None, "s_ledger"), (2, "그런데", "s_walk"), (2, "그리고", "s_meeting"), (2, "\"과장님,", "s_watch"),
    (2, "저는", "s_meeting"), (2, "그는", "s_watch"),
    (3, None, "s_handover"), (3, "그러던", "s_sheet"), (3, "주말의", "s_golf"), (3, "영수증에", "s_receipts"),
    (3, "엑셀에", "s_sheet"), (3, "제가", "s_golf"), (3, "옆에서", "s_shock"),
    (4, None, "s_kitchen"), (4, "그", "s_window"), (4, "제가", "s_kitchen"),
    (5, None, "s_typing"), (5, "그리고", "s_enter"), (5, "왜", "s_mail"), (5, "오후", "s_handshake"),
    (6, None, "s_phone"), (6, "정", "s_audit"), (6, "태성", "s_fired"), (6, "며칠", "s_call"),
    (7, None, "s_call"), (7, "그리고", "s_newoffice"), (7, "간판도,", "s_desk"), (7, "개업", "s_client"),
    (7, "저는", "s_calc"), (7, "10년", "s_desk"),
    (8, None, "s_sunset"),
]
TAG = "오늘의 반격"

_cmap = {}


def fonts(weight, size):
    k = ImageFont.truetype(str(FONT_DIR / f"korean-{weight}.ttf"), size)
    l = ImageFont.truetype(str(FONT_DIR / f"latin-{weight}.ttf"), size)
    if weight not in _cmap:
        _cmap[weight] = set(TTFont(str(FONT_DIR / f"korean-{weight}.ttf")).getBestCmap())
    return k, l, _cmap[weight]


def runs(text, weight, size):
    k, l, cm = fonts(weight, size)
    out = []
    for ch in text:
        f = k if ord(ch) in cm else l
        if out and out[-1][1] is f:
            out[-1][0] += ch
        else:
            out.append([ch, f])
    return out


def text_w(text, weight, size):
    return sum(f.getlength(t) for t, f in runs(text, weight, size))


def draw_text(d, x, y, text, weight, size, fill, stroke=0):
    for t, f in runs(text, weight, size):
        d.text((x, y), t, font=f, fill=fill, anchor="ls", stroke_width=stroke, stroke_fill=(10, 10, 10))
        x += f.getlength(t)
    return x


def cover(img, w, h):
    s = max(w / img.width, h / img.height)
    r = img.resize((round(img.width * s), round(img.height * s)), Image.LANCZOS)
    x, y = (r.width - w) // 2, (r.height - h) // 2
    return r.crop((x, y, x + w, y + h))


EP_ASSETS = None  # 에피소드 폴더(ep2 등)를 쓰면 그 assets를 먼저 찾음


def img_path(name):
    if EP_ASSETS and (EP_ASSETS / f"{name}.png").exists():
        return EP_ASSETS / f"{name}.png"
    return ASSETS / f"{name}.png"


class Scene:
    def __init__(self, name, idx):
        src = Image.open(img_path(name)).convert("RGB")
        self.big = cover(src, int(W * 1.1), int(H * 1.1))
        self.zin = idx % 2 == 0
        self.pan = [(-1, 0), (1, 0), (0, -1), (0, 1)][idx % 4]

    def frame(self, p):
        z = 1 + 0.08 * (p if self.zin else 1 - p)
        cw, ch = self.big.width / z / 1.1 * 1.0, self.big.height / z / 1.1
        cw, ch = W / z * 1.0, H / z
        mx, my = (self.big.width - cw) / 2, (self.big.height - ch) / 2
        x0 = mx + self.pan[0] * mx * 0.6 * (p - 0.5)
        y0 = my + self.pan[1] * my * 0.6 * (p - 0.5)
        return self.big.resize((W, H), Image.BILINEAR, box=(x0, y0, x0 + cw, y0 + ch))


def chunk_words(words, max_chars=22):
    phrases, cur = [], []
    for w in words:
        cur.append(w)
        if w[0][-1] in ",.?!\"…":
            phrases.append(cur)
            cur = []
    if cur:
        phrases.append(cur)
    n = lambda ws: sum(len(x[0]) for x in ws)
    out = []
    for ph in phrases:
        while n(ph) > max_chars and len(ph) > 1:
            k = min(range(1, len(ph)), key=lambda k: abs(n(ph[:k]) - min(n(ph), max_chars)))
            out.append(ph[:k])
            ph = ph[k:]
        out.append(ph)
    return out


_cap = {}


def caption(chunk, active):
    key = (id(chunk), active)
    if key in _cap:
        return _cap[key]
    size = 64
    texts = [w[0] for w in chunk]
    full = " ".join(texts)
    while text_w(full, 900, size) > W - 200:
        size -= 4
    tw = text_w(full, 900, size)
    ov = Image.new("RGBA", (W, 160), (0, 0, 0, 0))
    d = ImageDraw.Draw(ov)
    d.rounded_rectangle([(W - tw) / 2 - 36, 30, (W + tw) / 2 + 36, 30 + size + 46], 18, fill=(0, 0, 0, 150))
    x = (W - tw) / 2
    for i, t in enumerate(texts):
        x = draw_text(d, x, 30 + size + 14, t, 900, size, YELLOW if i == active else WHITE, stroke=4)
        x += text_w(" ", 900, size)
    _cap[key] = ov
    return ov


def tag_layer():
    ov = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    d = ImageDraw.Draw(ov)
    tw = text_w(TAG, 900, 34)
    d.rounded_rectangle([40, 36, 40 + tw + 40, 96], 14, fill=(200, 40, 40, 220))
    draw_text(d, 60, 78, TAG, 900, 34, WHITE)
    return ov


def main(name):
    global EP_ASSETS, GAP, END_HOLD, SCENES
    epdir = ROOT / name
    if epdir.is_dir():  # 에피소드 폴더: words.json, scenes.json, assets/
        EP_ASSETS = epdir / "assets"
        cfg = json.loads((epdir / "scenes.json").read_text())
        GAP, END_HOLD = cfg.get("gap", GAP), cfg.get("end_hold", END_HOLD)
        SCENES = [tuple(x) for x in cfg["scenes"]]
        words = json.loads((epdir / "words.json").read_text())
    else:
        words = json.loads((ROOT / "words.json").read_text())
    secs = sorted(int(k) for k in words)
    # 섹션 시작 오프셋
    offs, t = {}, 0.0
    parts = []
    for s in secs:
        a = (EP_ASSETS or ASSETS) / f"narr_{s}.mp3"
        d = float(subprocess.check_output(["ffprobe", "-v", "error", "-show_entries", "format=duration",
                                           "-of", "csv=p=0", str(a)]))
        offs[s] = t
        parts.append((a, d))
        t += d + GAP
    total = t - GAP + END_HOLD
    # 오디오 합치기
    OUT.mkdir(exist_ok=True)
    wav = OUT / f"{name}_audio.wav"
    inputs, filt = [], []
    for i, (a, d) in enumerate(parts):
        inputs += ["-i", str(a)]
        filt.append(f"[{i}:a]aresample=44100,aformat=channel_layouts=stereo,adelay={int(offs[secs[i]]*1000)}|{int(offs[secs[i]]*1000)}[a{i}]")
    filt.append("".join(f"[a{i}]" for i in range(len(parts))) + f"amix=inputs={len(parts)}:normalize=0,apad,atrim=0:{total:.2f},loudnorm=I=-14:TP=-1.5:LRA=11[out]")
    subprocess.run(["ffmpeg", "-y", "-loglevel", "error", *inputs, "-filter_complex", ";".join(filt),
                    "-map", "[out]", "-ar", "44100", str(wav)], check=True)
    # 장면 시간
    sched = []
    for s, kw, img in SCENES:
        if kw is None:
            st = 0.0
        else:
            prev = sched[-1][0] - offs[s] if sched and sched[-1][1] == s else 0
            st = next(w[1] for w in words[str(s)] if w[0] == kw and w[1] > prev + 0.5)
        sched.append((offs[s] + st, s, img))
    sched[0] = (0.0,) + sched[0][1:]
    starts = [x[0] for x in sched]
    ends = starts[1:] + [total]
    scenes = [Scene(img, i) for i, (_, _, img) in enumerate(sched)]
    # 자막
    chunks = []
    for s in secs:
        for c in chunk_words(words[str(s)]):
            cs = [[w[0], w[1] + offs[s], w[2] + offs[s]] for w in c]
            chunks.append(cs)
    tag = tag_layer()
    out = OUT / f"{name}.mp4"
    ff = subprocess.Popen(["ffmpeg", "-y", "-loglevel", "error",
                           "-f", "rawvideo", "-pix_fmt", "rgb24", "-s", f"{W}x{H}", "-r", str(FPS), "-i", "-",
                           "-i", str(wav), "-c:v", "libx264", "-preset", "medium", "-crf", "20",
                           "-pix_fmt", "yuv420p", "-c:a", "aac", "-b:a", "192k", "-t", f"{total:.2f}",
                           "-movflags", "+faststart", str(out)], stdin=subprocess.PIPE)
    nf = int(total * FPS)
    ci = 0
    for f in range(nf):
        t = f / FPS
        i = max(k for k in range(len(starts)) if starts[k] <= t)
        p = (t - starts[i]) / max(ends[i] - starts[i], 0.1)
        im = scenes[i].frame(min(p, 1))
        if i + 1 < len(starts) and t > ends[i] - XFADE:
            a = (t - (ends[i] - XFADE)) / XFADE
            nxt = scenes[i + 1].frame(0)
            im = Image.blend(im, nxt, a)
        im = im.convert("RGBA")
        im.alpha_composite(tag)
        while ci + 1 < len(chunks) and chunks[ci + 1][0][1] <= t:
            ci += 1
        c = chunks[ci]
        if c[0][1] - 0.05 <= t <= c[-1][2] + 0.6 and t < total - END_HOLD + 0.5:
            act = max((k for k, w in enumerate(c) if w[1] <= t), default=0)
            im.alpha_composite(caption(c, act), (0, H - 230))
        ff.stdin.write(im.convert("RGB").tobytes())
        if f % 900 == 0:
            print(f"{t:.0f}/{total:.0f}s", flush=True)
    ff.stdin.close()
    ff.wait()
    print(out, total)


if __name__ == "__main__":
    main(sys.argv[1])
