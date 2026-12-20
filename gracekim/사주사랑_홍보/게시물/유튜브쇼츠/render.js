const {chromium}=require('playwright');const {spawn}=require('child_process');
(async()=>{const FPS=30,DUR=30.5;const b=await chromium.launch();const p=await b.newPage({viewport:{width:1080,height:1920}});
await p.goto('file://'+process.cwd()+'/shorts.html',{waitUntil:'networkidle'});await p.evaluate(()=>document.fonts.ready);
console.log('font',await p.evaluate(()=>document.fonts.check('900 100px "Noto Sans KR"')));
const ff=spawn('ffmpeg',['-v','error','-y','-f','image2pipe','-framerate',''+FPS,'-i','-','-i','narration.mp3','-filter_complex','[1:a]adelay=0|0,apad[a]','-map','0:v','-map','[a]','-shortest','-c:v','libx264','-pix_fmt','yuv420p','-crf','18','-c:a','aac','-b:a','192k','-movflags','+faststart','shorts_reel.mp4'],{stdio:['pipe','ignore','inherit']});
for(let i=0;i<FPS*DUR;i++){await p.evaluate(t=>setTime(t),i/FPS);const buf=await p.screenshot({type:'jpeg',quality:92});if(!ff.stdin.write(buf))await new Promise(r=>ff.stdin.once('drain',r));}
ff.stdin.end();await new Promise(r=>ff.on('close',r));
for(const t of [0.5,2.5,7,11,13.5,16,18.5,23,27]){await p.evaluate(t=>setTime(t),t);await p.screenshot({path:`f_${t}.png`})}
await b.close()})();
