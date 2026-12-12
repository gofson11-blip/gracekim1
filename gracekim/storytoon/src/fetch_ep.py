# usage: python3 fetch_ep.py STATUS_JSON EPDIR [genid=name ...]
import json, sys, subprocess, os
st, epdir = sys.argv[1], sys.argv[2]
names = dict(a.split('=') for a in sys.argv[3:])
d = json.load(open(st))
secs = json.load(open(f'{epdir}/narration_sections.json'))
wpath = f'{epdir}/words.json'
words = json.load(open(wpath)) if os.path.exists(wpath) else {}
gens = {g['id']: g for g in d['generations']}
media = {m['generation_id']: m for m in d.get('media', [])}
for gid, g in gens.items():
    if g['status'] != 'completed': continue
    if g['modality'] == 'audio':
        idx = next(i for i, s in enumerate(secs) if s[:60] == g['prompt'][:60]) + 1
        out = f'{epdir}/assets/narr_{idx}.mp3'
        m = media.get(gid, {})
        if m.get('words'):
            words[str(idx)] = [[w['text'], w['start'], w['end']] for w in m['words'] if w.get('type') == 'word']
    elif gid in names:
        out = f'{epdir}/assets/{names[gid]}.png'
    else:
        continue
    if not os.path.exists(out):
        subprocess.run(['curl', '-sS', '-o', out, g['content_url']], check=True)
        print('saved', out)
json.dump(words, open(wpath, 'w'), ensure_ascii=False)
print('words', sorted(words, key=int))
