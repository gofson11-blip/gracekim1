import json,base64,subprocess,sys,os
# usage: python3 make.py 양띠 🐑 segments.json
name,emo,segf=sys.argv[1:4]
LOGO='data:image/png;base64,'+base64.b64encode(open('logo.png','rb').read()).decode(); segs=json.load(open(segf))
raw=f'raw_{name}.mp4'; dur=float(subprocess.check_output(['ffprobe','-v','error','-show_entries','format=duration','-of','csv=p=0',raw]))
FONT='<link href="https://fonts.googleapis.com/css2?family=Noto+Sans+KR:wght@700;900&family=Black+Han+Sans&display=block" rel="stylesheet">'
BASE='*{margin:0;padding:0;box-sizing:border-box}html,body{width:1080px;height:1920px;background:transparent;font-family:"Noto Sans KR","Noto Color Emoji",sans-serif}'
OUT='''-webkit-text-stroke:0;text-shadow:0 0 6px #000,0 0 6px #000,4px 4px 0 #000,-4px -4px 0 #000,4px -4px 0 #000,-4px 4px 0 #000,0 5px 0 #000,0 -5px 0 #000,5px 0 0 #000,-5px 0 0 #000'''
pages={}
pages['base']=f'''<div style="position:absolute;top:110px;left:0;right:0;text-align:center"><span style="display:inline-block;background:rgba(42,23,72,.82);border:4px solid #f3cf86;border-radius:26px;padding:14px 44px;font-family:'Black Han Sans';font-size:92px;color:#f3cf86">{emo} {name} 2027 운세</span></div>
<div style="position:absolute;top:40px;right:36px;font-weight:700;font-size:30px;color:#fff;background:rgba(0,0,0,.45);padding:6px 16px;border-radius:12px">AI 생성</div>
<div style="position:absolute;bottom:60px;left:0;right:0;text-align:center;font-weight:700;font-size:32px;color:#fff;{OUT.replace('4px','2px').replace('5px','2px')}">※ 재미로 보는 운세 · 1월생은 앞 해 띠일 수 있어요</div>'''
for i,s in enumerate(segs):
    gold=s.get('gold',False)
    pages[f's{i}']=f'<div style="position:absolute;top:1330px;left:60px;right:60px;text-align:center;font-weight:900;font-size:76px;line-height:1.3;color:{"#ffd873" if gold else "#fff"};{OUT}">{s["t"]}</div>'
pages['end']=f'''<div style="position:absolute;inset:0;background:radial-gradient(ellipse at 50% 35%,#55307f,#2a1748 70%)"></div>
<div style="position:absolute;top:470px;left:0;right:0;text-align:center"><img src="{LOGO}" style="width:300px;height:300px;border-radius:50%;box-shadow:0 0 60px rgba(243,207,134,.6)"></div>
<div style="position:absolute;top:840px;left:0;right:0;text-align:center;font-family:'Black Han Sans';font-size:120px;color:#f3cf86">사주사랑</div>
<div style="position:absolute;top:1010px;left:0;right:0;text-align:center;font-weight:900;font-size:60px;color:#fff;line-height:1.5">내 사주로 더 자세히<br>구글 플레이 <span style="color:#f3cf86">'사주사랑'</span> 검색</div>
<div style="position:absolute;bottom:60px;left:0;right:0;text-align:center;font-weight:700;font-size:30px;color:rgba(255,255,255,.7)">※ 재미로 보는 운세 · AI 생성 영상</div>'''
js="const {chromium}=require('playwright');(async()=>{const b=await chromium.launch();const p=await b.newPage({viewport:{width:1080,height:1920}});const P="+json.dumps(pages)+";for(const k in P){await p.setContent(`<html><head>"+FONT+"<style>"+BASE+"</style></head><body>${P[k]}</body></html>`,{waitUntil:'networkidle'});await p.evaluate(()=>document.fonts.ready);await p.screenshot({path:'ov_'+k+'.png',omitBackground:k!=='end'});}await b.close();})();"
open('ov.js','w').write(js); subprocess.run(['node','ov.js'],check=True)
# end card via file URL fix
inp=['-i',raw,'-loop','1','-i','ov_base.png']; fc='[0:v][1:v]overlay=0:0[v0]'; n=2
for i,s in enumerate(segs):
    inp+=['-loop','1','-i',f'ov_s{i}.png']; fc+=f';[v{i}][{n}:v]overlay=0:0:enable=\'between(t,{s["a"]},{s["b"]})\'[v{i+1}]'; n+=1
last=f'v{len(segs)}'
inp+=['-loop','1','-t','3','-i','ov_end.png','-f','lavfi','-t','3','-i','anullsrc=r=48000:cl=stereo']
fc+=f';[{last}]trim=0:{dur},setpts=PTS-STARTPTS,fps=30,format=yuv420p[m];[{n}:v]fps=30,format=yuv420p,fade=in:0:9[e];[0:a]aresample=48000[ma];[m][ma][e][{n+1}:a]concat=n=2:v=1:a=1[vo][ao]'
out=f'../avatar_{name}.mp4'
subprocess.run(['ffmpeg','-v','error','-y',*inp,'-filter_complex',fc,'-map','[vo]','-map','[ao]','-c:v','libx264','-crf','20','-preset','medium','-c:a','aac','-b:a','192k','-movflags','+faststart',out],check=True)
subprocess.run(['ffmpeg','-v','error','-y','-ss','3.5','-i',out,'-frames:v','1',f'../avatar_{name}_cover.png'],check=True)
print('ok',out)
