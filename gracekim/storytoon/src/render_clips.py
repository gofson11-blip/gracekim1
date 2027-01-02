"""본편 하이라이트 쇼츠: 기존 내레이션 구간 + 그림 재사용 (크레딧 0).

사용법: python3 render_clips.py [클립이름 ...]  (없으면 전부)
"""
import json
import subprocess
import sys

sys.argv = sys.argv[:1] + ["pilot"] + sys.argv[1:]  # render_short 기본 설정 로드용
import render_long as L
import render_short as R
from PIL import Image

# 이름: (에피소드, 섹션, 시작 단어, 끝 단어, [(시작 단어, 그림)], 제목 2줄, 엔드카드 질문)
CLIPS = {
    "p_a": ("pilot", 2, "그리고", '"효율이요."', [(None, "s_meeting"), ('"과장님,', "s_watch"), ("그가", "s_meeting"), ("그는", "s_watch")],
            ["구조조정 기준을 묻자", "본부장은 왜 '효율'이라 했나?"], "10년 일한 대가가 '효율'?"),
    "p_b": ("pilot", 3, "이상한", "거예요?\"", [(None, "s_sheet"), ("주말의", "s_golf"), ("영수증에", "s_receipts"), ("엑셀에", "s_sheet"), ("제가", "s_golf"), ("옆에서", "s_shock")],
            ["법인카드 내역 속", "왜 1억 2천이 나왔나?"], "윤호는 어떻게 했을까?"),
    "p_c": ("pilot", 6, "그리고", "했고요.", [(None, "s_phone"), ("정", "s_audit"), ("태성", "s_fired")],
            ["감사팀장에게 간 예약 메일", "회사는 왜 뒤집혔나?"], "그 메일엔 뭐가 있었을까?"),
    "e2_a": ("ep2", 3, "미경", "기분이었다고요.", [(None, "e_living1"), ("수진", "e_grab")],
             ["병원비 대느라 허리 휜다던 시누이", "왜 영수증만 챙겼나?"], "며느리는 정말 받을 게 없을까?"),
    "e2_b": ("ep2", 5, "첫", "겁니다.", [(None, "e_card"), ("두", "e_transfer"), ("서른여섯", "s_sheet")],
             ["시누이가 냈다던 병원비", "왜 아버지 통장에서 나갔나?"], "가족회의에서 무슨 일이?"),
    "e2_c": ("ep2", 6, "수진", "아니었네.\"", [(None, "e_table"), ("표를", "e_pale"), ("그때", "e_diary"), ("그리고", "e_husband")],
             ["가족회의 종이 한 장에", "시누이는 왜 무너졌나?"], "이 가족의 결말은?"),
    "e3_a": ("ep3", 3, "한번은", '믿어?"', [(None, "c_counter"), ("그러던", "c_offer")],
             ["손님 많은데 적자라던 친구", "왜 지분을 넘기라 했나?"], "오천만 원 지분을 천오백에?"),
    "e3_b": ("ep3", 5, "그런데", "원이었죠.", [(None, "c_compare"), ("확인해", "c_app"), ("커피와", "s_sheet")],
             ["원두 70kg이 말해준 커피 900잔", "왜 장부엔 없었나?"], "이 돈은 어디로 갔을까?"),
    "e3_c": ("ep3", 6, "은정", '아니야."', [(None, "c_offer"), ("그리고", "c_app"), ("지연", "c_shock")],
             ["원두 영수증 한 장에", "동업 친구는 왜 무너졌나?"], "이 동업의 결말은?"),
    "e4_a": ("ep4", 3, "일주일", '마라."', [(None, "d_chat"), ("아버지가", "d_father"), ("진우", "d_chat")],
             ["축의금 다 썼다던 큰형", "왜 700만 원씩 더 내라 했나?"], "하객 200명에 축의금 2,800?"),
    "e4_b": ("ep4", 5, "저는", "충분했습니다.", [(None, "d_guestbook"), ("다음은", "d_compare")],
             ["방명록을 더해 보니 1,500만 원 더", "큰형은 왜 숨겼나?"], "사라진 돈은 어디로?"),
    "e4_c": ("ep4", 6, "진우", '몰아세웠겠어?"', [(None, "d_family"), ("큰형의", "d_shock"), ("그리고", "d_father"), ("막내", "d_family")],
             ["방명록 한 권에", "큰형은 왜 무너졌나?"], "이 형제의 결말은?"),
    "e5_a": ("ep5", 4, "그리고", "빼곡했습니다.", [(None, "n_call"), ("삼백육십만", "n_compare"), ("미경", "n_transfer")],
             ["매달 보낸 요양원비", "왜 두 달째 미납?"], "매달 보낸 돈은 어디로?"),
    "e5_b": ("ep5", 5, "다음은", "시작했습니다.", [(None, "n_compare"), ("들어온", "s_sheet"), ("그리고", "n_car")],
             ["이체 내역을 맞춰 보니", "왜 1,800만 원이 사라졌나?"], "막내는 그 돈을 어디에?"),
    "e5_c": ("ep5", 6, "동훈", '기다렸다."', [(None, "n_family"), ("하얗게", "n_shock"), ("휠체어에", "n_mother")],
             ["납부확인서 한 장에", "막내는 왜 무너졌나?"], "이 남매의 결말은?"),
    "e6_a": ("ep6", 4, "이체", "찾아왔습니다.", [(None, "n_app"), ("그리고", "n_receipt"), ("어머니가", "n_take"), ("민호", "n_sorry")],
             ["은행 앱 한 줄에서", "남편 손은 왜 멈췄나?"], "손주 돌반지는 어디로?"),
    "e6_b": ("ep6", 5, "다음은", "잔액.", [(None, "n_dol"), ("그렇다면", "s_sheet"), ("마지막으로,", "n_passbook")],
             ["5년 모았다던 손주 통장", "잔액은 왜 3만 2천 원?"], "시어머니의 변명은?"),
    "e6_c": ("ep6", 6, "그때", '있니."', [(None, "n_family"), ("\"엄마,", "n_passbook"), ("거실에", "n_family")],
             ["영수증 한 장에", "시어머니는 왜 무너졌나?"], "이 가족의 결말은?"),
    "e7_a": ("ep7", 4, "그리고", "나가고.", [(None, "n_deposit"), ("출금", "n_app"), ("지은", "n_night")],
             ["모임통장 앱을 처음 열자", "왜 매달 25일 30만 원이?"], "그 돈은 누구에게 갔을까?"),
    "e7_b": ("ep7", 5, "먼저", "겁니다.", [(None, "s_sheet"), ("그렇다면", "s_calc"), ("그리고", "n_app")],
             ["4년 치 내역을 맞춰 보니", "왜 1,440만 원이 비었나?"], "큰동서의 변명은?"),
    "e7_c": ("ep7", 6, "혜숙", '그랬니."', [(None, "n_meeting"), ("큰아주버님이", "n_tremble"), ("그때,", "n_mother")],
             ["적금 한 줄에", "큰동서는 왜 무너졌나?"], "이 형제의 결말은?"),
    "e8_a": ("ep8", 3, "그리고", '통장이잖아."', [(None, "n_payapp"), ("봉투를", "n_rage")],
             ["빚 2,400만 원 갚아 드렸더니", "시어머니는 왜 화를 냈나?"], "며느리는 정말 도둑일까?"),
    "e8_b": ("ep8", 5, "쉽게", "알았습니다.", [(None, "s_calc"), ("주말,", "n_apology")],
             ["도둑으로 몰린 며느리", "시어머니는 왜 울었나?"], "끝난 줄 알았던 그날 밤, 반전은?"),
    "e8_c": ("ep8", 6, "그리고", "이민지.", [(None, "n_contract"), ("그제야", "n_snatch"), ("어젯밤", "n_alert")],
             ["같은 날 2,400만 원이 통째로", "왜 아들 계좌로 갔나?"], "남편은 왜 아내 이름으로?"),
    "e9_a": ("ep9", 5, "주말,", "알았습니다.", [(None, "n_demand"), ("재희", "n_apology"), ("서연", "s_ledger")],
             ["세금 떠넘긴 시누이의 사과", "왜 끝난 게 아니었나?"], "그날 밤, 장부에서 나온 한 줄은?"),
    "e9_b": ("ep9", 6, "그런데", "확인했습니다.", [(None, "s_desk"), ("열여덟", "s_sheet"), ("체크카드가", "s_calc"), ("받는", "s_ledger")],
             ["며느리 통장에서 18개월째", "왜 매달 50만 원이 빠졌나?"], "받는 사람은 누구였을까?"),
}

# 첫 2초에 크게 띄우는 대사 (없으면 생략)
HOOKS = {
    "e9_a": ["증거 한 장 들고", "시댁 식탁에"],
    "e9_b": ["매달 25일", "50만 원 자동이체"],
}


def find(ws, word, after=-1.0):
    return next(i for i, w in enumerate(ws) if w[0] == word and w[1] > after)


def render(name):
    ep, sec, w0, w1, scenes, title, q = CLIPS[name]
    epdir = L.ROOT / ep if ep != "pilot" else None
    L.EP_ASSETS = (epdir / "assets") if epdir else None
    allw = json.loads(((epdir or L.ROOT) / "words.json").read_text())[str(sec)]
    i0 = find(allw, w0)
    i1 = find(allw, w1, allw[i0][1])
    t0, t1 = max(0.0, allw[i0][1] - 0.15), allw[i1][2] + 0.25
    words = [[w[0], w[1] - t0, w[2] - t0] for w in allw[i0:i1 + 1]]
    cut, total = t1 - t0, t1 - t0 + R.END
    sched, last = [], -1.0
    for kw, img in scenes:
        st = 0.0 if kw is None else words[find(words, kw, last + 0.5)][1] - 0.1
        sched.append((st, img)); last = st
    R.TITLE, R.END_Q = title, q
    R.caption.__defaults__[0].clear()  # 자막 캐시는 id 기준이라 클립마다 비움
    src = (L.EP_ASSETS or L.ASSETS) / f"narr_{sec}.mp3"
    wav = L.OUT / f"clip_{name}.wav"
    subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-ss", f"{t0:.2f}", "-t", f"{cut:.2f}", "-i", str(src), "-af",
                    f"afade=t=in:d=0.05,afade=t=out:st={cut-0.25:.2f}:d=0.25,apad,atrim=0:{total:.2f},loudnorm=I=-14:TP=-1.5:LRA=11",
                    "-ar", "44100", "-ac", "2", str(wav)], check=True)
    objs = [R.S(img, i) for i, (_, img) in enumerate(sched)]
    starts = [s for s, _ in sched]
    ends = starts[1:] + [cut]
    chunks = L.chunk_words(words, max_chars=16)
    ov, ec = R.overlay(), R.endcard()
    out = L.OUT / f"clip_{name}.mp4"
    ff = subprocess.Popen(["ffmpeg", "-y", "-loglevel", "error", "-f", "rawvideo", "-pix_fmt", "rgb24",
                           "-s", f"{R.W}x{R.H}", "-r", str(R.FPS), "-i", "-", "-i", str(wav), "-c:v", "libx264",
                           "-preset", "medium", "-crf", "20", "-pix_fmt", "yuv420p", "-c:a", "aac", "-b:a", "192k",
                           "-t", f"{total:.2f}", "-movflags", "+faststart", str(out)], stdin=subprocess.PIPE)
    ci = 0
    for f in range(int(total * R.FPS)):
        t = f / R.FPS
        if t >= cut:
            ff.stdin.write(ec.tobytes()); continue
        i = max(k for k in range(len(starts)) if starts[k] <= t)
        im = objs[i].frame((t - starts[i]) / max(ends[i] - starts[i], 0.1))
        if i + 1 < len(starts) and t > ends[i] - 0.4:
            im = Image.blend(im, objs[i + 1].frame(0), (t - ends[i] + 0.4) / 0.4)
        im = im.convert("RGBA"); im.alpha_composite(ov)
        while ci + 1 < len(chunks) and chunks[ci + 1][0][1] <= t:
            ci += 1
        c = chunks[ci]
        if name in HOOKS and t < R.HOOK_T:
            im = R.hook_frame(im, HOOKS[name], t)
        elif c[0][1] - 0.05 <= t <= c[-1][2] + 0.6:
            act = max((k for k, w in enumerate(c) if w[1] <= t), default=0)
            im.alpha_composite(R.caption(c, act), (0, 1320))
        ff.stdin.write(im.convert("RGB").tobytes())
    ff.stdin.close(); ff.wait()
    wav.unlink()
    print(out, round(total, 1))


if __name__ == "__main__":
    for n in (sys.argv[2:] or CLIPS):
        render(n)
