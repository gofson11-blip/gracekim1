const { chromium } = require('playwright');
const fs = require('fs');
const SP = '/tmp/claude-0/s/197620217614/scratchpad';
const F = SP + '/fonts';
const APP = 'data:image/png;base64,' + fs.readFileSync('/home/user/gracekim1/gracekim/store/screenshot-01.png').toString('base64');
const head = `<link rel="stylesheet" href="file://${F}/fontsource-noto-sans-kr-5.1.1/package/500.css">
<link rel="stylesheet" href="file://${F}/fontsource-noto-sans-kr-5.1.1/package/700.css">
<link rel="stylesheet" href="file://${F}/fontsource-noto-sans-kr-5.1.1/package/900.css">
<style>
*{margin:0;padding:0;box-sizing:border-box}
body{width:1080px;height:1920px;overflow:hidden;font-family:'Noto Sans KR',sans-serif;color:#fff;text-align:center;position:relative;
 background:radial-gradient(circle at 50% 10%,#B8324A 0%,#7A1E3C 40%,#3A0E24 100%)}
.dot{position:absolute;border-radius:50%;background:#F6CF8A;opacity:.85}
.ep{position:absolute;top:150px;right:70px;background:rgba(0,0,0,.35);border:3px solid #F6CF8A;color:#F6CF8A;border-radius:40px;padding:10px 30px;font-size:46px;font-weight:900}
.foot{position:absolute;bottom:120px;left:0;right:0;font-size:34px;color:rgba(251,227,192,.75);font-weight:500}
em{font-style:normal;color:#F6CF8A}
.card{margin:0 auto;width:920px;background:rgba(255,255,255,.1);border:4px solid rgba(246,207,138,.7);border-radius:56px;padding:50px 60px 60px}
.emo{font-size:260px;line-height:1.1}
.name{font-size:120px;font-weight:900}
.yrs{font-size:54px;font-weight:700;color:#FBE3C0;margin-top:8px}
.hl{font-size:68px;font-weight:900;color:#F6CF8A;margin-top:40px;line-height:1.3}
.rows{margin-top:40px;text-align:left;display:flex;flex-direction:column;gap:26px}
.rows div{font-size:50px;font-weight:700;line-height:1.35}
.star{display:inline-block;background:#F6CF8A;color:#4A0F26;border-radius:40px;padding:10px 34px;font-size:52px;font-weight:900;margin-bottom:10px}
.pill{display:inline-block;background:#F6CF8A;color:#4A0F26;border-radius:80px;padding:26px 60px;font-size:62px;font-weight:900}
</style>`;
const dots = `<div class="dot" style="width:16px;height:16px;left:90px;top:140px"></div>
<div class="dot" style="width:12px;height:12px;left:980px;top:620px"></div>
<div class="dot" style="width:10px;height:10px;left:60px;top:1500px"></div>
<div class="dot" style="width:14px;height:14px;left:1000px;top:1780px"></div>`;
const foot = `<div class="foot">※ 재미로 보는 운세입니다 · 띠는 입춘(2월 4일경) 기준</div>`;
const zodiac = (e, name, yrs, hl, rows, star) => `${dots}<div class="ep">2 / 6</div>
<div style="padding-top:${star ? 230 : 290}px"><div class="card">
${star ? '<div class="star">⭐ 대박 띠!</div>' : ''}<div class="emo">${e}</div><div class="name">${name}</div><div class="yrs">${yrs}</div>
<div class="hl">${hl}</div>
<div class="rows">${rows.map(r => `<div>${r}</div>`).join('')}</div></div></div>${foot}`;
const scenes = {
  s1: `${dots}<div class="ep">2 / 6</div>
<div style="padding-top:470px">
<div style="font-size:84px;font-weight:700;color:#FBE3C0">우리 부모님</div>
<div style="font-size:150px;font-weight:900;line-height:1.15;margin-top:20px;text-shadow:0 8px 24px rgba(0,0,0,.5)"><em>2027년</em><br>운세는?</div>
<div style="font-size:300px;margin-top:60px">🐑</div>
<div style="font-size:66px;font-weight:700;color:#FBE3C0;margin-top:20px">붉은 양의 해 · 정미년</div>
</div>${foot}`,
  s2: zodiac('🐯', '호랑이띠', '50·62년생', '꾸준함이<br>빛나는 해', ['💰 해 오던 일에서 결실', '🍀 정기 검진 꼭 챙기기', '👨‍👩‍👧 묵묵한 배려가 인정받아요']),
  s3: zodiac('🐰', '토끼띠', '51·63년생', '귀인이<br>찾아오는 해!', ['💰 뜻밖의 도움으로 술술', '🍀 기운이 좋아 활동하기 딱', '👨‍👩‍👧 반가운 소식이 기대돼요'], true),
  s4: `${dots}<div style="padding-top:150px">
<div style="font-size:72px;font-weight:900;line-height:1.3">생년월일로 보는<br><em>진짜 내 운세</em>는?</div>
<img src="${APP}" style="width:700px;margin-top:50px;border-radius:40px;box-shadow:0 24px 60px rgba(0,0,0,.55)">
</div>`,
  s5: `${dots}<div style="padding-top:560px">
<div style="font-size:250px">🔮</div>
<div style="font-size:72px;font-weight:700;color:#FBE3C0;margin-top:30px">무료 사주 앱</div>
<div style="font-size:150px;font-weight:900;margin-top:10px">「<em>사주사랑</em>」</div>
<div class="pill" style="margin-top:60px">🔍 구글 플레이에서 검색</div>
<div style="font-size:56px;font-weight:700;color:#FBE3C0;margin-top:60px">다음 편: 🐲 용띠 · 🐍 뱀띠</div>
</div>${foot}`,
};
(async () => {
  const b = await chromium.launch();
  const p = await b.newPage({ viewport: { width: 1080, height: 1920 } });
  for (const [k, body] of Object.entries(scenes)) {
    await p.setContent(`<html><head>${head}</head><body>${body}</body></html>`, { waitUntil: 'networkidle' });
    await p.waitForTimeout(400);
    await p.screenshot({ path: `${SP}/ep2v/${k}.png` });
  }
  await b.close();
})();
