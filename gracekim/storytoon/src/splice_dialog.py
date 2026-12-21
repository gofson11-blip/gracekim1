# usage: python3 splice_dialog.py STATUS_JSON EPDIR [SEC=narratorOnlyGenId ...]
# Replaces quoted dialogue in narr_N.mp3 with per-character voice clips.
import json, sys, subprocess, os, re
st, epdir = sys.argv[1], sys.argv[2]
nar_only = dict(a.split('=') for a in sys.argv[3:])  # e.g. 4=GENID
d = json.load(open(st))
gens = {g['id']: g for g in d['generations']}
media = {m['generation_id']: m for m in d.get('media', [])}
secs = json.load(open(f'{epdir}/narration_sections.json'))
words = json.load(open(f'{epdir}/words.json'))
A = f'{epdir}/assets'
os.makedirs(f'{epdir}/dialog', exist_ok=True)
GAP = 0.35

def dl(gid, out):
    if not os.path.exists(out):
        subprocess.run(['curl', '-sS', '-o', out, gens[gid]['content_url']], check=True)

def wlist(gid):
    return [[w['text'], w['start'], w['end']] for w in media[gid]['words'] if w.get('type') == 'word']

def find_gen(text):
    for gid, g in gens.items():
        if g['modality'] == 'audio' and g['status'] == 'completed' and g['prompt'].strip() == text.strip():
            return gid
    return None

_pcm = {}
def pcm(src):
    # 8 kHz mono samples, for finding quiet cut points
    if src not in _pcm:
        import numpy as np
        raw = subprocess.run(['ffmpeg', '-v', 'error', '-i', src, '-f', 's16le', '-ac', '1', '-ar', '8000', '-'],
                             capture_output=True, check=True).stdout
        _pcm[src] = np.frombuffer(raw, dtype=np.int16).astype('float32')
    return _pcm[src]

def quiet_point(src, lo, hi, prefer):
    # time in [lo, hi] with the lowest 20 ms energy; ties go to the one nearest `prefer`
    import numpy as np
    x = pcm(src); sr = 8000; w = 160
    lo, hi = max(0.0, lo), min(len(x) / sr, hi)
    if hi - lo < 0.03: return prefer
    best, bt = None, prefer
    for t in np.arange(lo, hi - 0.02, 0.005):
        i = int(t * sr); e = float((x[i:i + w] ** 2).mean()) + abs(t - prefer) * 50.0
        if best is None or e < best: best, bt = e, t + 0.01
    return bt

def level_at(src, t):
    # peak level (dBFS) of the 20 ms window centred on t
    import numpy as np
    x = pcm(src); i = max(0, int((t - 0.01) * 8000))
    return 20 * np.log10(np.abs(x[i:i + 160]).max() / 32768 + 1e-9)

def cut(src, a, b, out):
    # short fades so a cut never starts or stops on a click
    # trim inside the filter and reset timestamps to 0 first: afade times are stream
    # timestamps, so fading after an output-side -ss silenced every cut not starting at 0
    d = b - a
    subprocess.run(['ffmpeg', '-v', 'error', '-y', '-i', src,
                    '-af', f'atrim=start={a:.3f}:end={b:.3f},asetpts=PTS-STARTPTS,'
                           f'afade=t=in:d=0.015,afade=t=out:st={max(0, d - 0.03):.3f}:d=0.03',
                    '-ar', '44100', '-ac', '1', out], check=True)

def vol(f):
    o = subprocess.run(['ffmpeg', '-i', f, '-af', 'volumedetect', '-f', 'null', '-'], capture_output=True, text=True).stderr
    m = re.search(r'mean_volume: (-?[0-9.]+)', o); x = re.search(r'max_volume: (-?[0-9.]+)', o)
    return float(m.group(1)), float(x.group(1))

def match_level(f, target):
    # dialogue clips sometimes come back very quiet; bring them to the narrator's level
    mean, peak = vol(f)
    gain = min(target - mean, -1.0 - peak)
    if abs(gain) > 1.5:
        tmp = f + '.tmp.wav'
        subprocess.run(['ffmpeg', '-v', 'error', '-y', '-i', f, '-af', f'volume={gain:.1f}dB', tmp], check=True)
        os.replace(tmp, f)
        print(f'  level fix {os.path.basename(f)}: mean {mean:.1f}dB -> gain {gain:+.1f}dB')
    if mean < -35: print(f'  WARNING quiet dialogue clip {os.path.basename(f)} ({mean:.1f}dB)')

def dur(f):
    return float(subprocess.check_output(['ffprobe', '-v', 'error', '-show_entries', 'format=duration', '-of', 'csv=p=0', f]))

for si, text in enumerate(secs, 1):
    quotes = re.findall(r'"([^"]+)"', text)
    if not quotes:
        continue
    # tokens with quote flag
    toks, inq = [], False
    for t in text.split():
        opened = t.startswith('"')
        if opened: inq = True
        toks.append((t, inq))
        if inq and re.search(r'"[.,!?]*$', t) and not (opened and t.count('"') == 1):
            inq = False
    orig = f'{A}/narr_{si}_orig.mp3'
    if not os.path.exists(orig):
        os.rename(f'{A}/narr_{si}.mp3', orig) if os.path.exists(f'{A}/narr_{si}.mp3') else None
    if str(si) in nar_only:
        gid = nar_only[str(si)]
        dl(gid, orig)
        nw = wlist(gid)
        ntoks = [t for t in toks if not t[1]]
    else:
        nw = words[str(si)]
        ntoks = toks
    assert len(nw) == len(ntoks), (si, len(nw), len(ntoks))
    # group into segments
    segs, qi, wi = [], 0, 0
    i = 0
    while i < len(toks):
        if toks[i][1]:
            j = i
            while j < len(toks) and toks[j][1]: j += 1
            segs.append(('q', quotes[qi])); qi += 1
            if str(si) not in nar_only: wi += (j - i)
            i = j
        else:
            j = i
            while j < len(toks) and not toks[j][1]: j += 1
            n = j - i
            segs.append(('n', nw[wi:wi + n])); wi += n
            i = j
    parts, newwords, t = [], [], 0.0
    sil = f'{epdir}/dialog/sil.wav'
    subprocess.run(['ffmpeg', '-v', 'error', '-y', '-f', 'lavfi', '-i', 'anullsrc=r=44100:cl=mono', '-t', str(GAP), sil], check=True)
    total_orig = dur(orig)
    nar_level = vol(orig)[0]
    for k, (kind, v) in enumerate(segs):
        if k: parts.append(sil); t += GAP
        out = f'{epdir}/dialog/s{si}_{k}.wav'
        if kind == 'n':
            # cut at the quietest point between this span and its neighbours, so no
            # tail of the narrator's own reading of a quote leaks in ("first word pops")
            i0 = next(i for i, w in enumerate(nw) if w is v[0]); i1 = i0 + len(v) - 1
            prev_end = nw[i0 - 1][2] if i0 > 0 else 0.0
            next_start = nw[i1 + 1][1] if i1 + 1 < len(nw) else total_orig
            a = quiet_point(orig, max(prev_end, v[0][1] - 0.35), v[0][1] + 0.02, v[0][1] - 0.04)
            if k and level_at(orig, a) > -35:
                # word timings can run early after a quote: the narrator's own last syllable
                # of the quote is still sounding here, so look a little later for the real gap
                a = quiet_point(orig, a, v[0][1] + 0.25, v[0][1] + 0.1)
            b = quiet_point(orig, v[-1][2] - 0.02, min(next_start, v[-1][2] + 0.4), v[-1][2] + 0.1)
            b = min(total_orig, b)
            cut(orig, a, b, out)
            for w in v: newwords.append([w[0], round(t + w[1] - a, 3), round(t + w[2] - a, 3)])
            t += b - a
        else:
            gid = find_gen(v)
            assert gid, ('missing dialog', v)
            mp = f'{epdir}/dialog/{gid}.mp3'; dl(gid, mp)
            ww = wlist(gid)
            a = quiet_point(mp, 0.0, ww[0][1] + 0.02, ww[0][1] - 0.05)
            b = min(dur(mp), quiet_point(mp, ww[-1][2] - 0.02, ww[-1][2] + 0.4, ww[-1][2] + 0.12))
            cut(mp, a, b, out)
            match_level(out, nar_level)
            n = len(ww)
            for idx, w in enumerate(ww):
                txt = w[0]
                if idx == 0: txt = '"' + txt
                if idx == n - 1: txt = txt + '"'
                newwords.append([txt, round(t + w[1] - a, 3), round(t + w[2] - a, 3)])
            t += b - a
        parts.append(out)
    lst = f'{epdir}/dialog/list_{si}.txt'
    open(lst, 'w').write(''.join(f"file '{os.path.abspath(p)}'\n" for p in parts))
    subprocess.run(['ffmpeg', '-v', 'error', '-y', '-f', 'concat', '-safe', '0', '-i', lst,
                    '-c:a', 'libmp3lame', '-b:a', '192k', f'{A}/narr_{si}.mp3'], check=True)
    words[str(si)] = newwords
    print('section', si, 'quotes', len(quotes), 'len', round(t, 1))
json.dump(words, open(f'{epdir}/words.json', 'w'), ensure_ascii=False)
