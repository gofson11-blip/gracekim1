"""오늘의 반격 쇼츠 티저: 롱폼 1섹션 앞부분 → 1080x1920 MP4 (크레딧 없이 기존 소스 재사용).

사용법: python3 src/render_short.py
"""
import json
import subprocess
from PIL import Image, ImageDraw, ImageFilter

import sys
import render_long as L

W, H, FPS = 1080, 1920, 30
CUT = 40.45          # "…뒤집어 놓았습니다." 까지
END = 3.5            # 엔드카드
TITLE = ["구조조정으로 잘린 날", "메일은 왜 한 달 뒤 예약?"]
SCENES = [(0.0, "s_box"), (11.6, "s_handover"), (18.75, "s_mail"), (26.5, "s_audit"), (34.6, "s_fired")]
HOOK = None          # 첫 2초 그림 위에 크게 띄우는 대사 (없으면 생략)
HOOK_T = 2.0
EP = sys.argv[1] if len(sys.argv) > 1 else "pilot"
END_Q = "그 메일에 뭐가 있었을까?"
if EP == "ep2":
    CUT = 37.3
    TITLE = ["병원비 다 냈다던 시누이", "그 돈은 왜 아버지 돈이었나?"]
    SCENES = [(0.0, "e_rain"), (14.9, "e_envelope"), (22.3, "e_living1"), (29.9, "e_pale")]
    END_Q = "그 통장에 뭐가 찍혀 있었을까?"
    L.EP_ASSETS = L.ROOT / "ep2" / "assets"
elif EP == "ep3":
    CUT = 35.4
    TITLE = ["우리 가게 적자라던 동업 친구", "원두는 왜 매달 70kg?"]
    SCENES = [(0.0, "c_enter"), (10.8, "c_beans"), (20.1, "c_offer"), (29.0, "c_shock")]
    END_Q = "원두 영수증에 뭐가 있었을까?"
    L.EP_ASSETS = L.ROOT / "ep3" / "assets"
elif EP == "ep4":
    CUT = 34.9
    TITLE = ["축의금 다 썼다던 큰형", "방명록엔 왜 4,300만 원?"]
    SCENES = [(0.0, "d_enter"), (11.4, "d_party"), (15.1, "d_chat"), (27.6, "d_shock")]
    END_Q = "방명록에 뭐가 적혀 있었을까?"
    L.EP_ASSETS = L.ROOT / "ep4" / "assets"
elif EP == "ep5":
    CUT = 29.8
    TITLE = ["매달 요양원비 360만 원", "왜 두 달째 미납?"]
    SCENES = [(0.0, "n_transfer"), (10.0, "n_enter"), (19.8, "n_call"), (24.2, "n_car")]
    END_Q = "360만 원은 어디로 갔을까?"
    L.EP_ASSETS = L.ROOT / "ep5" / "assets"
elif EP == "ep6":
    CUT = 29.6
    TITLE = ["손주 돌반지 열두 돈", "통장엔 왜 3만 2천 원?"]
    SCENES = [(0.0, "n_dol"), (5.0, "n_take"), (10.0, "n_enter"), (19.0, "n_receipt"), (24.0, "n_passbook")]
    END_Q = "돌반지 열두 돈은 어디로?"
    L.EP_ASSETS = L.ROOT / "ep6" / "assets"
elif EP == "ep7":
    CUT = 33.95
    TITLE = ["형제 모임통장 4년, 4,320만 원", "통장엔 왜 400만 원뿐?"]
    SCENES = [(0.0, "n_app"), (12.5, "n_enter"), (23.3, "n_deposit"), (28.3, "n_app")]
    END_Q = "사라진 1,440만 원은 어디로?"
    L.EP_ASSETS = L.ROOT / "ep7" / "assets"
elif EP == "ep8":
    CUT = 33.5
    TITLE = ["시어머니 빚 2,400만 원 몰래 갚았더니", "왜 며느리가 고소당했나?"]
    SCENES = [(0.0, "n_payapp"), (8.0, "n_receipt"), (27.0, "n_rage")]
    END_Q = "며느리는 정말 도둑이었을까?"
    L.EP_ASSETS = L.ROOT / "ep8" / "assets"
elif EP == "ep9":
    CUT = 32.0
    TITLE = ["시누이에게 통장 빌려줬더니", "왜 세금 1,180만 원이 나한테?"]
    SCENES = [(0.0, "n_borrow"), (8.3, "n_bill"), (19.4, "n_demand"), (25.7, "s_sheet"), (28.6, "s_ledger")]
    END_Q = "통장 맨 아래, 그 이름은 누구?"
    HOOK = ["\"언니, 통장", "하나만 빌려줘\""]
    L.EP_ASSETS = L.ROOT / "ep9" / "assets"
IW, IH = 1080, 608
IY = 640


def bg_of(name):
    src = Image.open(L.img_path(name)).convert("RGB")
    b = L.cover(src, W, H).filter(ImageFilter.GaussianBlur(40))
    return Image.blend(b, Image.new("RGB", (W, H), (0, 0, 0)), 0.55)


class S:
    def __init__(self, name, i):
        self.bg = bg_of(name)
        self.big = L.cover(Image.open(L.img_path(name)).convert("RGB"), int(IW * 1.1), int(IH * 1.1))
        self.zin = i % 2 == 0

    def frame(self, p):
        z = 1 + 0.08 * (p if self.zin else 1 - p)
        cw, ch = IW / z, IH / z
        x0, y0 = (self.big.width - cw) / 2, (self.big.height - ch) / 2
        im = self.bg.copy()
        im.paste(self.big.resize((IW, IH), Image.BILINEAR, box=(x0, y0, x0 + cw, y0 + ch)), (0, IY))
        return im


def overlay():
    ov = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    d = ImageDraw.Draw(ov)
    logo = Image.open(L.ASSETS / "branding" / "logo.webp").convert("RGBA").resize((120, 120), Image.LANCZOS)
    m = Image.new("L", (120, 120), 0); ImageDraw.Draw(m).ellipse([0, 0, 119, 119], fill=255)
    ov.paste(logo, (W // 2 - 60, 150), m)
    for i, (t, c, s) in enumerate([(TITLE[0], L.WHITE, 84), (TITLE[1], L.YELLOW, 112)]):
        while L.text_w(t, 900, s) > W - 80:
            s -= 4
        tw = L.text_w(t, 900, s)
        L.draw_text(d, (W - tw) / 2, 390 + i * 125, t, 900, s, c, stroke=8)
    return ov


def caption(chunk, active, cache={}):
    key = (id(chunk), active)
    if key in cache:
        return cache[key]
    texts = [w[0] for w in chunk]
    size = 64
    while L.text_w(" ".join(texts), 900, size) > W - 120:
        size -= 4
    ov = Image.new("RGBA", (W, 200), (0, 0, 0, 0))
    d = ImageDraw.Draw(ov)
    tw = L.text_w(" ".join(texts), 900, size)
    x = (W - tw) / 2
    for i, t in enumerate(texts):
        x = L.draw_text(d, x, 100, t, 900, size, L.YELLOW if i == active else L.WHITE, stroke=5)
        x += L.text_w(" ", 900, size)
    cache[key] = ov
    return ov


def hook_frame(im, lines, t):
    """첫 HOOK_T초: 그림을 빠르게 당기고 대사를 크게 얹는다."""
    z = 1.18 - 0.18 * min(1.0, t / 0.35)
    if z > 1.001:
        box = im.crop((0, IY, IW, IY + IH))
        cw, ch = IW / z, IH / z
        im.paste(box.resize((IW, IH), Image.BILINEAR, box=((IW - cw) / 2, (IH - ch) / 2, (IW + cw) / 2, (IH + ch) / 2)), (0, IY))
    d = ImageDraw.Draw(im)
    size = 150
    while max(L.text_w(x, 900, size) for x in lines) > W - 90:
        size -= 4
    for i, x in enumerate(lines):
        y = 1320 + i * int(size * 1.15)
        L.draw_text(d, (W - L.text_w(x, 900, size)) / 2, y + size * 0.5, x, 900, size, L.YELLOW, stroke=10)
    return im


def endcard():
    im = Image.new("RGB", (W, H), (8, 8, 8))
    logo = Image.open(L.ASSETS / "branding" / "logo.webp").convert("RGB").resize((560, 560), Image.LANCZOS)
    m = Image.new("L", (560, 560), 0); ImageDraw.Draw(m).ellipse([0, 0, 559, 559], fill=255)
    im.paste(logo, (W // 2 - 280, 520), m)
    d = ImageDraw.Draw(im)
    for t, y, s, c in [(END_Q, 1240, 64, L.WHITE), ("풀버전은 아래 영상 링크에서", 1360, 76, L.YELLOW)]:
        L.draw_text(d, (W - L.text_w(t, 900, s)) / 2, y, t, 900, s, c, stroke=4)
    return im


def main():
    wf = L.ROOT / EP / "words.json" if EP != "pilot" else L.ROOT / "words.json"
    words = [w for w in json.loads(wf.read_text())["1"] if w[2] <= CUT + 0.01]
    total = CUT + END
    tag = "short1" if EP == "pilot" else f"{EP}_short"
    wav = L.OUT / f"{tag}_audio.wav"
    subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", str((L.EP_ASSETS or L.ASSETS) / "narr_1.mp3"), "-af",
                    f"atrim=0:{CUT},afade=t=out:st={CUT-0.3}:d=0.3,apad,atrim=0:{total},loudnorm=I=-14:TP=-1.5:LRA=11",
                    "-ar", "44100", "-ac", "2", str(wav)], check=True)
    scenes = [S(n, i) for i, (_, n) in enumerate(SCENES)]
    starts = [s for s, _ in SCENES]
    ends = starts[1:] + [CUT]
    chunks = L.chunk_words(words, max_chars=16)
    ov, ec = overlay(), endcard()
    out = L.OUT / f"{tag}.mp4"
    ff = subprocess.Popen(["ffmpeg", "-y", "-loglevel", "error", "-f", "rawvideo", "-pix_fmt", "rgb24",
                           "-s", f"{W}x{H}", "-r", str(FPS), "-i", "-", "-i", str(wav), "-c:v", "libx264",
                           "-preset", "medium", "-crf", "20", "-pix_fmt", "yuv420p", "-c:a", "aac", "-b:a", "192k",
                           "-t", f"{total:.2f}", "-movflags", "+faststart", str(out)], stdin=subprocess.PIPE)
    ci = 0
    for f in range(int(total * FPS)):
        t = f / FPS
        if t >= CUT:
            ff.stdin.write(ec.tobytes()); continue
        i = max(k for k in range(len(starts)) if starts[k] <= t)
        p = (t - starts[i]) / (ends[i] - starts[i])
        im = scenes[i].frame(p)
        if i + 1 < len(starts) and t > ends[i] - 0.4:
            im = Image.blend(im, scenes[i + 1].frame(0), (t - ends[i] + 0.4) / 0.4)
        im = im.convert("RGBA"); im.alpha_composite(ov)
        while ci + 1 < len(chunks) and chunks[ci + 1][0][1] <= t:
            ci += 1
        c = chunks[ci]
        if HOOK and t < HOOK_T:
            im = hook_frame(im, HOOK, t)
        elif c[0][1] - 0.05 <= t <= c[-1][2] + 0.6:
            act = max((k for k, w in enumerate(c) if w[1] <= t), default=0)
            im.alpha_composite(caption(c, act), (0, 1320))
        ff.stdin.write(im.convert("RGB").tobytes())
    ff.stdin.close(); ff.wait()
    print(out, total)


if __name__ == "__main__":
    main()
