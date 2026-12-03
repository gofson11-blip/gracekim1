"""숨은컷 쇼츠 렌더러: 이미지 + 내레이션 + 단어 단위 자막 → 1080x1920 MP4.

사용법: python3 render.py ep1|ep2
"""
import json
import subprocess
import sys
from pathlib import Path

from fontTools.ttLib import TTFont
from PIL import Image, ImageDraw, ImageFilter, ImageFont

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "assets"
OUT = ROOT / "output"
FONT_DIR = Path(sys.argv[2]) if len(sys.argv) > 2 else ROOT / "src" / "fonts"

W, H, FPS = 1080, 1920, 30
BOX_Y, BOX_H = 560, 608  # 16:9 이미지 영역
XFADE = 0.35
WHITE = (245, 242, 235)
AMBER = (255, 176, 32)

EPISODES = {
    "ep1": {
        "audio": "ep1_narration.mp3",
        "title": ["기생충에서 계단이", "계속 나오는 진짜 이유"],
        "scenes": [  # (시작 초, 이미지, 라벨)
            (0.0, "ep1_5_split.png", None),
            (8.2, "ep1_1_up.png", None),
            (13.1, "ep1_2_mansion.png", None),
            (18.1, "ep1_3_down.png", None),
            (27.1, "ep1_4_flood.png", None),
            (30.7, "ep1_5_split.png", None),
            (38.8, "ep1_1_up.png", None),
        ],
    },
    "ep2": {
        "audio": "ep2_narration.mp3",
        "title": ["기생충 재밌게 봤다면", "꼭 봐야 할 영화 3편"],
        "scenes": [
            (0.0, "ep2_1_theater.png", None),
            (4.2, "ep2_2_train.png", "1  설국열차 (2013) · 봉준호"),
            (14.0, "ep2_3_housemaid.png", "2  하녀 (1960) · 김기영"),
            (26.3, "ep2_4_greenhouse.png", "3  버닝 (2018) · 이창동"),
            (35.8, "ep2_5_reels.png", None),
        ],
    },
    "ep3": {
        "audio": "ep3_narration.mp3",
        "title": ["올드보이 복도 싸움이", "한 컷으로 찍힌 이유"],
        "scenes": [
            (0.0, "ep3_3_hammer.png", None),
            (4.48, "ep3_1_corridor.png", None),
            (9.36, "ep3_4_side.png", None),
            (15.44, "ep3_5_blur.png", None),
            (20.08, "ep3_4_side.png", None),
            (31.44, "ep3_2_room.png", None),
            (38.48, "ep3_1_corridor.png", None),
        ],
    },
    "ep4": {
        "audio": "ep4_narration.mp3",
        "title": ["결말에서 뒤통수 맞는", "한국영화 3편"],
        "scenes": [
            (0.0, "ep2_1_theater.png", None),
            (6.16, "ep4_1_bus.png", "1  마더 (2009) · 봉준호"),
            (16.32, "ep4_2_village.png", "2  곡성 (2016) · 나홍진"),
            (26.32, "ep4_3_hallway.png", "3  기억의 밤 (2017) · 장항준"),
            (35.92, "ep2_5_reels.png", None),
        ],
    },
    "ep5": {
        "audio": "ep5_narration.mp3",
        "title": ["헤어질 결심이", "바다에서 끝나는 이유"],
        "scenes": [
            (0.0, "ep5_1_peak.png", None),
            (4.16, "ep5_2_coast.png", None),
            (7.44, "ep5_1_peak.png", None),
            (13.28, "ep5_2_coast.png", None),
            (17.28, "ep5_3_tide.png", None),
            (19.12, "ep5_5_hole.png", None),
            (27.28, "ep5_4_lake.png", None),
            (36.92, "ep5_3_tide.png", None),
        ],
    },
    "ep6": {
        "audio": "ep6_narration.mp3",
        "title": ["비 오는 날", "꼭 봐야 할 영화 3편"],
        "scenes": [
            (0.0, "ep6_1_window.png", None),
            (5.04, "ep6_2_jacket.png", "1  클래식 (2003) · 곽재용"),
            (15.28, "ep6_3_gazebo.png", "2  언어의 정원 (2013) · 신카이 마코토"),
            (26.4, "ep6_4_boat.png", "3  노트북 (2004) · 닉 카사베츠"),
            (34.64, "ep6_5_cozy.png", None),
        ],
    },
    "ep7": {
        "audio": "ep7_narration.mp3",
        "title": ["살인의 추억 마지막,", "송강호가 우리를 본 이유"],
        "scenes": [
            (0.0, "ep7_4_cinema.png", None),
            (9.4, "ep7_1_field.png", None),
            (14.32, "ep7_3_road.png", None),
            (18.08, "ep7_2_station.png", None),
            (24.28, "ep7_4_cinema.png", None),
            (34.16, "ep7_1_field.png", None),
            (38.8, "ep7_4_cinema.png", None),
        ],
    },
    "ep8": {
        "audio": "ep8_narration.mp3",
        "title": ["아가씨는 왜", "두 번 봐야 할까"],
        "scenes": [
            (0.0, "ep8_1_mansion.png", None),
            (7.52, "ep8_2_library.png", None),
            (15.52, "ep8_3_mirror.png", None),
            (21.04, "ep8_4_gloves.png", None),
            (28.64, "ep8_3_mirror.png", None),
            (35.8, "ep8_2_library.png", None),
            (42.32, "ep8_5_blossom.png", None),
        ],
    },
    "ep9": {
        "audio": "ep9_narration.mp3",
        "title": ["부산행 재밌게 봤다면", "꼭 봐야 할 K-좀비 3편"],
        "scenes": [
            (0.0, "ep9_1_train.png", None),
            (4.32, "ep9_2_station.png", "1  서울역 (2016) · 연상호"),
            (14.96, "ep9_3_palace.png", "2  킹덤 (2019) · 넷플릭스 시리즈"),
            (25.44, "ep9_4_class.png", "3  지금 우리 학교는 (2022) · 넷플릭스 시리즈"),
            (34.48, "ep9_1_train.png", None),
        ],
    },
}


# ---------- 글꼴 (한글 + 라틴 서브셋을 글자별로 나눠 그림) ----------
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
        d.text((x, y), t, font=f, fill=fill, anchor="ls",
               stroke_width=stroke, stroke_fill=(0, 0, 0))
        x += f.getlength(t)
    return x


# ---------- 이미지 준비 ----------
def content_crop(img):
    """좌우 검은 여백이 있는 이미지는 실제 내용 부분만 잘라냄."""
    g = img.convert("L")
    cols = [sum(g.crop((x, 0, x + 1, g.height)).getdata()) / g.height for x in range(g.width)]
    xs = [x for x, v in enumerate(cols) if v > 12]
    if xs and (xs[-1] - xs[0]) < img.width * 0.8:
        return img.crop((xs[0], 0, xs[-1] + 1, img.height))
    return img


def cover(img, w, h):
    s = max(w / img.width, h / img.height)
    r = img.resize((round(img.width * s), round(img.height * s)), Image.BICUBIC)
    x, y = (r.width - w) // 2, (r.height - h) // 2
    return r.crop((x, y, x + w, y + h))


class Scene:
    def __init__(self, path, label):
        src = content_crop(Image.open(ASSETS / path).convert("RGB"))
        self.tall = src.width / src.height < 1.2
        bg = cover(src, W, H).filter(ImageFilter.GaussianBlur(40))
        self.bg = Image.blend(bg, Image.new("RGB", (W, H), (8, 8, 12)), 0.55)
        if self.tall:  # 세로형 이미지는 상단 제목 아래를 크게 채움
            self.box = (0, BOX_Y - 40, W, 1180)
        else:
            self.box = (0, BOX_Y, W, BOX_Y + BOX_H)
        bw, bh = self.box[2] - self.box[0], self.box[3] - self.box[1]
        self.big = cover(src, int(bw * 1.12), int(bh * 1.12))
        self.label = label

    def frame(self, p):
        """p: 장면 내 진행률 0~1 (천천히 확대)."""
        bw, bh = self.box[2] - self.box[0], self.box[3] - self.box[1]
        cw, ch = self.big.width / (1 + 0.10 * p), self.big.height / (1 + 0.10 * p)
        x0 = (self.big.width - cw) / 2
        y0 = (self.big.height - ch) / 2
        crop = self.big.resize((bw, bh), Image.BILINEAR, box=(x0, y0, x0 + cw, y0 + ch))
        im = self.bg.copy()
        im.paste(crop, self.box[:2])
        if self.label:
            ov = Image.new("RGBA", (bw, 170), (0, 0, 0, 0))
            od = ImageDraw.Draw(ov)
            for i in range(170):
                od.line([(0, i), (bw, i)], fill=(0, 0, 0, int(200 * i / 170)))
            draw_text(od, 40, 140, self.label, 700, 50, WHITE)
            im.paste(ov, (self.box[0], self.box[3] - 170), ov)
        return im


# ---------- 고정 오버레이 (브랜드 + 제목) ----------
def static_overlay(title):
    ov = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    d = ImageDraw.Draw(ov)
    tag = "숨은컷"
    tw = text_w(tag, 900, 40)
    x0 = (W - tw) / 2
    d.rectangle([x0 - 34, 196, x0 - 26, 236], fill=AMBER)
    d.rectangle([x0 - 34, 196, x0 - 14, 204], fill=AMBER)
    d.rectangle([x0 + tw + 26, 196, x0 + tw + 34, 236], fill=AMBER)
    d.rectangle([x0 + tw + 14, 196, x0 + tw + 34, 204], fill=AMBER)
    draw_text(d, x0, 232, tag, 900, 40, WHITE)
    for i, (line, col) in enumerate(zip(title, [WHITE, AMBER])):
        size = 84
        while text_w(line, 900, size) > W - 100:
            size -= 4
        draw_text(d, (W - text_w(line, 900, size)) / 2, 360 + i * 108, line, 900, size, col, stroke=6)
    return ov


# ---------- 자막 ----------
def chunk_words(words, max_chars=13):
    """쉼표·마침표 단위로 끊고, 긴 구절은 글자 수가 비슷하게 둘로 나눔."""
    phrases, cur = [], []
    for w in words:
        cur.append(w)
        if w[0][-1] in ",.?!":
            phrases.append(cur)
            cur = []
    if cur:
        phrases.append(cur)
    chunks = []
    for ph in phrases:
        n = lambda ws: sum(len(x[0]) for x in ws)
        if n(ph) <= max_chars or len(ph) == 1:
            chunks.append(ph)
            continue
        best = min(range(1, len(ph)), key=lambda k: abs(n(ph[:k]) - n(ph[k:])) + (6 if len(ph[k - 1][0]) == 1 else 0))
        chunks += [ph[:best], ph[best:]]
    return chunks


def caption_layer(chunk, active, cache={}):
    key = (id(chunk), active)
    if key in cache:
        return cache[key]
    size = 80
    texts = [w[0] for w in chunk]
    full = " ".join(texts)
    while text_w(full, 900, size) > W - 80:
        size -= 4
    ov = Image.new("RGBA", (W, 200), (0, 0, 0, 0))
    d = ImageDraw.Draw(ov)
    x = (W - text_w(full, 900, size)) / 2
    for i, t in enumerate(texts):
        col = AMBER if i == active else WHITE
        x = draw_text(d, x, 130, t, 900, size, col, stroke=7)
        x += text_w(" ", 900, size)
    cache[key] = ov
    return ov


def render(ep):
    cfg = EPISODES[ep]
    words = json.loads((ROOT / "src" / "words.json").read_text())[ep]
    audio = ASSETS / cfg["audio"]
    dur = float(subprocess.check_output(
        ["ffprobe", "-v", "error", "-show_entries", "format=duration", "-of", "csv=p=0", str(audio)]))
    total = dur + 0.5
    scenes = [(t, Scene(p, lab)) for t, p, lab in cfg["scenes"]]
    ends = [s[0] for s in scenes[1:]] + [total]
    static = static_overlay(cfg["title"])
    chunks = chunk_words(words)
    starts = [c[0][1] for c in chunks]

    OUT.mkdir(exist_ok=True)
    out = OUT / f"{ep}.mp4"
    ff = subprocess.Popen([
        "ffmpeg", "-y", "-loglevel", "error",
        "-f", "rawvideo", "-pix_fmt", "rgb24", "-s", f"{W}x{H}", "-r", str(FPS), "-i", "-",
        "-i", str(audio),
        "-af", "loudnorm=I=-14:TP=-1.5:LRA=11,apad",
        "-c:v", "libx264", "-preset", "medium", "-crf", "19", "-pix_fmt", "yuv420p",
        "-c:a", "aac", "-b:a", "192k", "-t", f"{total:.2f}", "-movflags", "+faststart",
        str(out)], stdin=subprocess.PIPE)

    n = int(total * FPS)
    for f in range(n):
        t = f / FPS
        i = max(k for k, (st, _) in enumerate(scenes) if st <= t)
        st, sc = scenes[i]
        frame = sc.frame((t - st) / max(ends[i] - st, 0.1))
        if i > 0 and t - st < XFADE:  # 이전 장면과 크로스페이드
            pst, psc = scenes[i - 1]
            prev = psc.frame(min(1.0, (t - pst) / max(ends[i - 1] - pst, 0.1)))
            frame = Image.blend(prev, frame, (t - st) / XFADE)
        frame = frame.convert("RGBA")
        frame.alpha_composite(static)
        ci = max((k for k, s in enumerate(starts) if s <= t + 0.05), default=None)
        if ci is not None and t < chunks[ci][-1][2] + 0.6:
            chunk = chunks[ci]
            active = max((k for k, w in enumerate(chunk) if w[1] <= t + 0.05), default=0)
            frame.alpha_composite(caption_layer(chunk, active), (0, 1200))
        ff.stdin.write(frame.convert("RGB").tobytes())
        if f % 300 == 0:
            print(f"{ep}: {f}/{n}", flush=True)
    ff.stdin.close()
    ff.wait()
    print("done", out)


if __name__ == "__main__":
    render(sys.argv[1])
