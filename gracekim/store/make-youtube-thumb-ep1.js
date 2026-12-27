const { chromium } = require('playwright');
const SP = '/tmp/claude-0/s/197620217614/scratchpad';
const F = SP + '/fonts';
const html = `<html><head>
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
.c{width:450px;background:rgba(255,255,255,.1);border:4px solid rgba(246,207,138,.7);border-radius:48px;padding:40px 10px 44px}
.c .e{font-size:200px;line-height:1.1}
.c .n{font-size:96px;font-weight:900;margin-top:10px}
.c .y{font-size:48px;font-weight:700;color:#FBE3C0;margin-top:14px}
.pill{margin:110px auto 0;display:inline-block;background:#F6CF8A;color:#4A0F26;border-radius:80px;padding:26px 60px;font-size:58px;font-weight:900}
.sub{margin-top:30px;font-size:46px;font-weight:700;color:#FBE3C0}
</style></head><body>
<div class="dot" style="width:16px;height:16px;left:90px;top:140px"></div>
<div class="dot" style="width:12px;height:12px;left:980px;top:620px"></div>
<div class="dot" style="width:10px;height:10px;left:60px;top:760px"></div>
<div class="dot" style="width:14px;height:14px;left:1000px;top:1780px"></div>
<div class="ep">1 / 6</div>
<div class="top">
 <div class="small">우리 부모님</div>
 <div class="big"><em>2027년</em> 운세는?</div>
 <div class="small" style="margin-top:24px">🐑 붉은 양의 해 · 정미년</div>
</div>
<div class="cards">
 <div class="c"><div class="e">🐭</div><div class="n">쥐띠</div><div class="y">48·60·72년생</div></div>
 <div class="c"><div class="e">🐮</div><div class="n">소띠</div><div class="y">49·61·73년생</div></div>
</div>
<div class="pill">🔮 무료 사주 앱 「사주사랑」</div>
<div class="sub">구글 플레이에서 '사주사랑' 검색</div>
</body></html>`;
(async () => {
  const b = await chromium.launch();
  const p = await b.newPage({ viewport: { width: 1080, height: 1920 } });
  await p.setContent(html, { waitUntil: 'networkidle' });
  await p.waitForTimeout(500);
  await p.screenshot({ path: SP + '/ep1.png' });
  await b.close();
})();
