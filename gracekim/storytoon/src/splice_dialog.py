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

def cut(src, a, b, out):
    subprocess.run(['ffmpeg', '-v', 'error', '-y', '-i', src, '-ss', f'{a:.3f}', '-to', f'{b:.3f}',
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
            a = max(0, v[0][1] - 0.05); b = min(total_orig, v[-1][2] + 0.12)
            cut(orig, a, b, out)
            for w in v: newwords.append([w[0], round(t + w[1] - a, 3), round(t + w[2] - a, 3)])
            t += b - a
        else:
            gid = find_gen(v)
            assert gid, ('missing dialog', v)
            mp = f'{epdir}/dialog/{gid}.mp3'; dl(gid, mp)
            ww = wlist(gid)
            a = max(0, ww[0][1] - 0.05); b = ww[-1][2] + 0.12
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
