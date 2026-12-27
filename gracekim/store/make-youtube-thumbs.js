const { chromium } = require('playwright');
const SP = '/tmp/claude-0/s/197620217614/scratchpad';
const F = SP + '/fonts';
const EPS = [
  { n: 1, cards: [{ e: '🐭', name: '쥐띠', years: '48·60·72년생' }, { e: '🐮', name: '소띠', years: '49·61·73년생' }] },
  { n: 2, cards: [{ e: '🐯', name: '호랑이띠', years: '50·62년생' }, { e: '🐰', name: '토끼띠', years: '51·63년생', star: true }] },
  { n: 3, cards: [{ e: '🐲', name: '용띠', years: '52·64년생' }, { e: '🐍', name: '뱀띠', years: '53·65년생' }] },
  { n: 4, cards: [{ e: '🐴', name: '말띠', years: '54·66년생', star: true }, { e: '🐑', name: '양띠', years: '55·67년생' }] },
  { n: 5, cards: [{ e: '🐵', name: '원숭이띠', years: '56·68년생' }, { e: '🐔', name: '닭띠', years: '57·69년생' }] },
  { n: 6, cards: [{ e: '🐶', name: '개띠', years: '58·70년생' }, { e: '🐷', name: '돼지띠', years: '59·71년생', star: true }] },
];
const page = (ep) => `<html><head>
<link rel="stylesheet" href="file://${F}/fontsource-noto-sans-kr-5.1.1/package/700.css">
<link rel="stylesheet" href="file://${F}/fontsource-noto-sans-kr-5.1.1/package/900.css">
<style>
*{margin:0;padding:0;box-sizing:border-box}
body{width:1080px;height:1920px;overflow:hidden;font-family:'Noto Sans KR',sans-serif;color:#fff;text-align:center;position:relative;
 background:radial-gradient(circle at 50% 10%,#B8324A 0%,#7A1E3C 40%,#3A0E24 100%)}
.dot{position:absolute;border-radius:50%;background:#F6CF8A;opacity:.85}
.ep{position:absolute;top:150px;right:70px;background:rgba(0,0,0,.35);border:3px solid #F6CF8A;color:#F6CF8A;border-radius:40px;padding:10px 30px;font-size:46px;font-weight:900}
.top{padding-top:300px}
.small{font-size:66px;font-weight:700;color:#FBE3C0}
.big{font-size:128px;font-weight:900;line-height:1.1;letter-spacing:-4px;margin-top:20px;text-shadow:0 8px 24px rgba(0,0,0,.5)}
.big em{font-style:normal;color:#F6CF8A}
.cards{display:flex;gap:40px;justify-content:center;margin-top:110px}
.c{position:relative;width:450px;background:rgba(255,255,255,.1);border:4px solid rgba(246,207,138,.7);border-radius:48px;padding:40px 10px 44px}
.c .e{font-size:200px;line-height:1.1}
.c .n{font-size:96px;font-weight:900;margin-top:10px}
.c .y{font-size:48px;font-weight:700;color:#FBE3C0;margin-top:14px}
.star{position:absolute;top:-38px;left:50%;transform:translateX(-50%);white-space:nowrap;background:#F6CF8A;color:#4A0F26;border-radius:40px;padding:8px 26px;font-size:44px;font-weight:900;box-shadow:0 6px 16px rgba(0,0,0,.4)}
.pill{margin:110px auto 0;display:inline-block;background:#F6CF8A;color:#4A0F26;border-radius:80px;padding:26px 60px;font-size:58px;font-weight:900}
.sub{margin-top:30px;font-size:46px;font-weight:700;color:#FBE3C0}
</style></head><body>
<div class="dot" style="width:16px;height:16px;left:90px;top:140px"></div>
<div class="dot" style="width:12px;height:12px;left:980px;top:620px"></div>
<div class="dot" style="width:10px;height:10px;left:60px;top:760px"></div>
<div class="dot" style="width:14px;height:14px;left:1000px;top:1780px"></div>
<div class="ep">${ep.n} / 6</div>
<div class="top">
 <div class="small">우리 부모님</div>
 <div class="big"><em>2027년</em> 운세는?</div>
 <div class="small" style="margin-top:24px">🐑 붉은 양의 해 · 정미년</div>
</div>
<div class="cards">
${ep.cards.map(c => `<div class="c">${c.star ? '<div class="star">⭐ 대박 띠!</div>' : ''}<div class="e">${c.e}</div><div class="n"${c.name.length >= 4 ? ' style="font-size:82px"' : ''}>${c.name}</div><div class="y">${c.years}</div></div>`).join('')}
</div>
<div class="pill">🔮 무료 사주 앱 「사주사랑」</div>
<div class="sub">구글 플레이에서 '사주사랑' 검색</div>
</body></html>`;
(async () => {
  const b = await chromium.launch();
  const p = await b.newPage({ viewport: { width: 1080, height: 1920 } });
  for (const ep of EPS) {
    await p.setContent(page(ep), { waitUntil: 'networkidle' });
    await p.waitForTimeout(400);
    await p.screenshot({ path: SP + `/ep${ep.n}.png` });
  }
  await b.close();
})();
