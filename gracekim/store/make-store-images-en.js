// Saju Love — English Play Store screenshots & feature graphic
const { chromium } = require('playwright');
const fs = require('fs');
const path = require('path');

const SP = process.env.SP || '/tmp/claude-0/s/197620217614/scratchpad';
const OUT = '/home/user/gracekim1/gracekim/store/en';
const ICON_DIR = '/home/user/gracekim1/gracekim/store';
const F = SP + '/fonts';
const ICON = 'data:image/svg+xml;base64,' + fs.readFileSync(ICON_DIR + '/icon-C.svg').toString('base64');

const EL = { W: '#3E9B4F', F: '#D9433B', E: '#C59A2B', M: '#8A8F98', A: '#2B4C8C' };

const css = `
<link rel="stylesheet" href="file://${F}/fontsource-noto-sans-kr-5.1.1/package/400.css">
<link rel="stylesheet" href="file://${F}/fontsource-noto-sans-kr-5.1.1/package/500.css">
<link rel="stylesheet" href="file://${F}/fontsource-noto-sans-kr-5.1.1/package/700.css">
<link rel="stylesheet" href="file://${F}/fontsource-noto-sans-kr-5.1.1/package/900.css">
<link rel="stylesheet" href="file://${F}/fontsource-noto-serif-kr-5.1.1/package/700.css">
<style>
*{box-sizing:border-box;margin:0;padding:0}
body{font-family:'Noto Sans KR',sans-serif;width:1080px;height:1920px;overflow:hidden;
  background:radial-gradient(ellipse at 30% 0%,#8F5DB8 0%,#4A2668 45%,#1D0F2E 100%);color:#fff;position:relative}
.star{position:absolute;border-radius:50%;background:#FFF3D6}
.head{position:absolute;top:110px;left:0;right:0;text-align:center}
.head h1{font-size:70px;font-weight:900;letter-spacing:-1px;line-height:1.2}
.head h1 em{font-style:normal;color:#F6CF8A}
.head p{margin-top:22px;font-size:36px;color:#E5D6F2;font-weight:500}
.phone{position:absolute;left:120px;top:470px;width:840px;height:1640px;border-radius:72px;
  background:#0c0a0f;padding:22px;box-shadow:0 40px 90px rgba(0,0,0,.55), 0 0 0 3px #5a4570}
.screen{width:100%;height:100%;border-radius:52px;overflow:hidden;background:#16131A;position:relative}
.ui{width:398px;transform:scale(2);transform-origin:0 0;color:#ECE6F2}
.sb{height:28px;display:flex;justify-content:space-between;align-items:center;padding:0 22px;font-size:12px;font-weight:500;background:#CDB4F0;color:#2E1146}
.bar{background:#CDB4F0;color:#2E1146;height:56px;display:flex;align-items:center;padding:0 14px;font-size:20px;font-weight:700;gap:14px}
.bar small{font-size:15px;font-weight:500}
.wrap{padding:12px}
.card{background:#2A2530;border-radius:14px;padding:14px;margin-bottom:12px}
.card h3{font-size:15px;font-weight:700;margin-bottom:8px}
.t{font-size:12.5px;line-height:1.6}
.m{color:#A9A0B2}
.grid{display:flex;gap:6px}
.col{flex:1;text-align:center}
.lab{font-size:12px;font-weight:500}
.god{font-size:10.5px;color:#A9A0B2;margin:3px 0}
.box{aspect-ratio:1;border-radius:10px;display:flex;flex-direction:column;align-items:center;justify-content:center;margin-bottom:5px}
.box b{font-family:'Noto Serif KR',serif;font-size:30px;font-weight:700;line-height:1.1}
.box span{font-size:10px;margin-top:2px}
.btn{background:#CDB4F0;color:#2E1146;border-radius:26px;height:48px;display:flex;align-items:center;justify-content:center;font-size:16px;font-weight:700;margin-bottom:12px}
.row{display:flex;align-items:center;gap:8px;margin:6px 0}
.track{flex:1;height:16px;border-radius:8px;background:#1F1B25;overflow:hidden}
.fill{height:100%}
.chip{border:1px solid #6b6272;border-radius:8px;padding:3px 12px;font-size:12px}
.chip.on{background:#4a4057;border-color:#4a4057}
.score{width:66px;height:66px;border-radius:50%;background:#CDB4F0;color:#2E1146;display:flex;flex-direction:column;align-items:center;justify-content:center}
.dy{display:flex;gap:6px;overflow:hidden}
.dc{min-width:58px;background:#16131A;border-radius:12px;padding:8px 0;text-align:center}
.dc.now{background:#E8B04B;color:#2E1146}
.dc b{font-family:'Noto Serif KR',serif;font-size:19px;display:block;line-height:1.2}
.field{border:1px solid #6b6272;border-radius:6px;height:46px;display:flex;align-items:center;padding:0 12px;font-size:14px;position:relative}
.field label{position:absolute;top:-8px;left:9px;background:#2A2530;padding:0 4px;font-size:10.5px;color:#CDB4F0}
.radio{display:inline-flex;align-items:center;gap:6px;margin-right:18px;font-size:13.5px}
.radio i{width:18px;height:18px;border-radius:50%;border:2px solid #CDB4F0;display:inline-flex;align-items:center;justify-content:center}
.radio i.on::after{content:'';width:9px;height:9px;border-radius:50%;background:#CDB4F0}
.check{display:inline-flex;align-items:center;gap:6px;font-size:13.5px}
.check i{width:18px;height:18px;border-radius:3px;background:#CDB4F0;color:#2E1146;font-style:normal;font-size:13px;display:inline-flex;align-items:center;justify-content:center;font-weight:900}
</style>`;

const stars = () => [[90,60,5],[980,90,4],[160,380,3],[930,330,5],[60,250,3],[1010,250,3],[520,40,3],[300,300,2],[800,40,2]]
  .map(([x,y,r]) => `<div class="star" style="left:${x}px;top:${y}px;width:${r*2}px;height:${r*2}px;opacity:.75"></div>`).join('');

const page = (h1, sub, screenInner) => `<!doctype html><html><head><meta charset="utf-8">${css}</head><body>${stars()}
<div class="head"><h1>${h1}</h1><p>${sub}</p></div>
<div class="phone"><div class="screen"><div class="ui">
<div class="sb"><span>9:41</span><span>▴ ◆ ▮</span></div>${screenInner}</div></div></div></body></html>`;


const resultBar = `<div class="bar"><small>👥 People</small>Hannah's saju</div>`;
const tabs = `<div style="display:flex;gap:8px;margin-bottom:10px"><span class="chip on">🔮 Fortune</span><span class="chip">📜 My saju</span></div>`;
const birth = `<div class="t" style="margin-bottom:10px">Solar Mar 15, 1995 · Lunar 2/15/1995<br><span class="m">14:30 · Female · 🐷 Pig</span></div>`;

// Real engine output (Hannah, female, 1995-03-15 14:30 solar) in English mode
const pillars = [
  ['Hour','Intuition',['癸','Yin Water',EL.A],['未','Goat · Earth',EL.E],'Windfall'],
  ['Day','⭐ Me',['乙','Yin Wood',EL.W],['巳','Snake · Fire',EL.F],'Rebel'],
  ['Month','Windfall',['己','Yin Earth',EL.E],['卯','Rabbit · Wood',EL.W],'Friend'],
  ['Year','Friend',['乙','Yin Wood',EL.W],['亥','Pig · Water',EL.A],'Support'],
];
const pillarCard = `<div class="card"><h3>📜 Four Pillars (四柱八字)</h3><div class="grid">${pillars.map(([l,g,s,b,bg]) => `
  <div class="col"><div class="lab">${l}</div><div class="god">${g}</div>
  <div class="box" style="background:${s[2]}"><b>${s[0]}</b><span>${s[1]}</span></div>
  <div class="box" style="background:${b[2]}"><b>${b[0]}</b><span>${b[1]}</span></div>
  <div class="god">${bg}</div></div>`).join('')}</div>
  <p class="t m" style="font-size:11px;margin-top:6px">👆 Tap a character to see what it means</p></div>`;

const dmCard = `<div class="card"><h3>🧭 Yin Wood (乙) · The Flexible Vine</h3>
<p class="t">Like grass that bends in the wind but never breaks, you are flexible and highly adaptable. Gentle and sociable, you get along easily with people.</p>
<p class="t" style="font-weight:700;margin-top:6px">👍 Strengths: resilience, patience, sociability, practical sense</p>
<p class="t" style="margin-top:4px">💼 Work that suits you: design, counseling, service, education, marketing.</p></div>`;

const fortuneCard = `<div class="card" style="background:#2F2639">
<div style="display:flex;align-items:center;margin-bottom:10px"><h3 style="flex:1;margin:0">Today's fortune</h3><span class="chip on">Today</span>&nbsp;<span class="chip">📅 Pick a date</span></div>
<div style="display:flex;gap:12px;align-items:center;margin-bottom:10px"><div class="score"><b style="font-size:24px;line-height:1">77</b><span style="font-size:10px">pts</span></div>
<div><div class="t m" style="font-size:11.5px">Dec 18 · Yang Fire Tiger(丙寅) day · Rebel</div><div style="font-size:19px;font-weight:900">A day of sparkling ideas</div></div></div>
<p class="t">Your expression and ideas shine. But words may run ahead and clash with superiors, so think once more before you speak.</p>
<p class="t" style="margin-top:6px">💰 Money&nbsp; Ideas may turn into money, so jot them down.</p>
<p class="t">💗 Love&nbsp; Honesty is good, but avoid sharp words.</p>
<p class="t">🍀 Health&nbsp; Take care of your throat and drink plenty of water.</p>
<p class="t" style="margin-top:6px">✅ Good to do&nbsp; Jotting down ideas, presenting or writing</p>
<p class="t" style="margin-top:6px;font-weight:700"><span style="display:inline-block;width:11px;height:11px;border-radius:50%;background:${EL.M};vertical-align:-1px"></span> Lucky color White · numbers 4, 9 · direction West</p></div>`;

const counts = [['🌳 Wood',3,EL.W],['🔥 Fire',1,EL.F],['⛰️ Earth',2,EL.E],['💎 Metal',0,EL.M],['💧 Water',2,EL.A]];
const elemCard = `<div class="card"><h3>🌈 Five Elements</h3>${counts.map(([n,c,col]) => `
<div class="row"><span class="t" style="width:72px">${n}</span><div class="track"><div class="fill" style="width:${c/8*100}%;background:${col}"></div></div><span class="t" style="width:20px;text-align:right">${c}</span></div>`).join('')}
<p class="t" style="margin-top:8px">Your Day Master is Yin Wood (乙), a person of Yin (陰) Wood (木) energy. The most common element in your chart is Wood (木), while Metal (金) is missing.</p>
<p class="t" style="margin-top:4px">🌱 Your Metal (金) energy is low. Boost decisiveness and order: white and gold, the west, tidying up and setting principles help.</p></div>`;

const daeun = [[7,'庚','辰','Metal','Authority',EL.M,EL.E],[17,'辛','巳','Metal','Challenger',EL.M,EL.F],[27,'壬','午','Water','Support',EL.A,EL.F],[37,'癸','未','Water','Intuition',EL.A,EL.E],[47,'甲','申','Wood','Rival',EL.W,EL.M],[57,'乙','酉','Wood','Friend',EL.W,EL.M]];
const daeunCard = `<div class="card"><h3>🗓️ 10-Year Luck</h3><p class="t m" style="font-size:11px;margin-bottom:8px">Changes every 10 years from age 7 · forward · swipe sideways 👉</p>
<div class="dy">${daeun.map(([a,s,b,k,g,cs,cb],i) => `<div class="dc ${i==2?'now':''}"><div style="font-size:11px">${i==2?'Now':'Age '+a}</div>
<b style="color:${i==2?'#2E1146':cs}">${s}</b><b style="color:${i==2?'#2E1146':cb}">${b}</b><div style="font-size:10px">${k}</div><div style="font-size:9.5px">${g}</div></div>`).join('')}</div>
<p class="t" style="margin-top:8px">Now: Yang Water Horse (壬午) · ages 27–36. A decade of support. Good luck in learning, qualifications and documents, with helpful mentors.</p></div>`;

const compatScreen = `<div class="bar"><small>〈 Back</small>Compatibility result</div><div class="wrap">
<div style="display:flex;align-items:center;text-align:center;margin:6px 0 14px">
 <div style="flex:1"><div style="font-size:16px;font-weight:700">Hannah</div><div style="color:${EL.W};font-weight:700;font-size:13px">Yin Wood</div><div class="t m" style="font-size:11px">🐷 Pig · Yin Wood Snake day</div></div>
 <div style="font-size:28px">💞</div>
 <div style="flex:1"><div style="font-size:16px;font-weight:700">Jun</div><div style="color:#B9BEC7;font-weight:700;font-size:13px">Yang Metal</div><div class="t m" style="font-size:11px">🐵 Monkey · Yang Metal Monkey day</div></div></div>
<div class="card" style="background:#2F2639;text-align:center;padding:20px 14px">
 <div style="font-size:44px;font-weight:900;color:#CDB4F0;line-height:1.1">95</div>
 <div style="font-size:21px;font-weight:900;margin:4px 0 6px">Match made in heaven</div>
 <p class="t">A wonderful bond where you give each other strength. Keep caring and showing it, and you can be together for a long time.</p></div>
${[['Day Masters combine (乙庚合)','Your core natures pull toward each other. From the very first meeting, you feel at ease and grow close naturally.'],
   ['Spouse palaces combine (巳申合)','A great match for daily rhythms. You can live together happily at home and day to day.'],
   ['Elements fill each other in (Wood · Metal)','One of you supplies the energy the other lacks. Together you find balance.']]
  .map(([h,d]) => `<div class="card"><div style="color:#7BD389;font-weight:700;font-size:14px;margin-bottom:4px">😊 ${h}</div><p class="t">${d}</p></div>`).join('')}</div>`;

const inputScreen = `<div class="bar">Saju Love</div><div class="wrap">
<p class="t" style="font-size:14px;margin:4px 0 12px">Enter your birth date and time to read<br>your Four Pillars, five elements, 10-year luck and today's fortune.</p>
<div class="card"><div class="field"><label>Name (optional)</label>Hannah</div></div>
<div class="card"><h3>Gender</h3><span class="radio"><i class="on"></i>Female</span><span class="radio"><i></i>Male</span></div>
<div class="card"><h3>Date of birth</h3><div style="margin-bottom:12px"><span class="radio"><i class="on"></i>Solar</span><span class="radio"><i></i>Lunar</span></div>
<div style="display:flex;gap:8px"><div class="field" style="flex:1.4"><label>Year</label>1995</div><div class="field" style="flex:1"><label>Month</label>3</div><div class="field" style="flex:1"><label>Day</label>15</div></div></div>
<div class="card"><h3>Time of birth</h3><div style="display:flex;gap:8px;margin-bottom:10px"><div class="field" style="flex:1"><label>Hour (0–23)</label>14</div><div class="field" style="flex:1"><label>Min</label>30</div></div>
<span class="check"><i>✓</i>Seoul solar time correction (−32 min)</span></div>
<div class="btn" style="margin-top:4px">Read my saju</div></div>`;

const yearScreen = resultBar + `<div class="wrap">
<div class="card" style="background:#4F378B">
 <div style="display:flex;align-items:center;margin-bottom:10px"><h3 style="flex:1;margin:0">🎊 Yearly fortune</h3><span class="chip">2026</span>&nbsp;<span class="chip on">2027</span></div>
 <div style="display:flex;gap:12px;align-items:center;margin-bottom:10px">
  <div style="width:70px;height:70px;border-radius:50%;background:${EL.F};display:flex;flex-direction:column;align-items:center;justify-content:center;flex:none">
   <div style="font-size:22px;line-height:1.1">🐑</div><div style="font-size:13px;font-weight:900">90</div></div>
  <div><div style="font-size:14.5px;font-weight:900;line-height:1.35">2027 · Yin Fire Goat (丁未) ·<br>Year of the Red Goat</div><div class="t">Keyword of the year: Ease & talent</div></div></div>
 <p class="t">2027 is a Yin Fire Goat year, where 🕯️ Yin Fire meets 🐑 the Goat (Earth). For you, born with the energy of grass and flowers, this is a year of "Ease & talent."</p>
 <p class="t" style="margin-top:8px"><b>💰 Money</b> Money comes from your talents. A side job or hobby could become income.</p>
 <p class="t"><b>💼 Work & study</b> Your skills are recognized and work becomes enjoyable.</p>
 <p class="t"><b>💕 Love</b> Good luck in love. Sharing good food and trips brings you closer.</p>
 <div style="background:#16131A;border-radius:12px;padding:10px 12px;margin-top:10px">
  <div style="font-size:13.5px;font-weight:900;margin-bottom:4px">🌟 Top 3 months</div>
  <p class="t"><b>Jul</b> <span style="color:#CDB4F0">90</span> A relaxed, joyful month</p>
  <p class="t"><b>Aug</b> <span style="color:#CDB4F0">98</span> Diligence pays off · In sync</p>
  <p class="t"><b>Sep</b> <span style="color:#CDB4F0">90</span> A month full of chances</p>
  <div style="font-size:13.5px;font-weight:900;margin:6px 0 4px">⚠️ Months to be careful</div>
  <p class="t"><b>Apr</b> Watch competition and spending</p>
  <p class="t"><b>Nov</b> Heavy responsibility · Clash</p>
 </div></div></div>`;

const shots = [
  ['01', 'Your <em>2027</em><br>yearly fortune', 'Top 3 months and months to be careful', yearScreen],
  ['02', 'Your <em>Four Pillars</em><br>at a glance', 'Korean saju from your birth date and time', resultBar + `<div class="wrap">${tabs}${birth}${pillarCard}${dmCard}</div>`],
  ['03', 'Check <em>today\'s fortune</em><br>every morning', 'Money, love, health, lucky color & numbers', resultBar + `<div class="wrap">${tabs}${fortuneCard}<div class="btn">💞 Compatibility</div></div>`],
  ['04', 'How <em>compatible</em><br>are you two?', 'Day Masters, spouse palace, zodiac & elements', compatScreen],
  ['05', '<em>Five elements</em> &<br><em>10-year luck</em>', 'Plus tips to balance missing energy', resultBar + `<div class="wrap">${elemCard}${daeunCard}</div>`],
  ['06', 'Solar, lunar & leap months —<br><em>accurate</em> solar-term math', 'Your data never leaves your phone', inputScreen],
];

const feature = `<!doctype html><html><head><meta charset="utf-8">${css}
<style>body{width:1024px;height:500px;background:radial-gradient(ellipse at 25% 30%,#8F5DB8 0%,#4A2668 50%,#1D0F2E 100%)}</style></head><body>
${[[60,50,3],[960,60,4],[900,420,3],[420,40,2],[520,450,3],[980,250,2],[30,400,2]].map(([x,y,r])=>`<div class="star" style="left:${x}px;top:${y}px;width:${r*2}px;height:${r*2}px;opacity:.8"></div>`).join('')}
<img src="${ICON}" style="position:absolute;left:80px;top:100px;width:300px;height:300px;border-radius:68px;box-shadow:0 20px 60px rgba(0,0,0,.5)">
<div style="position:absolute;left:440px;top:115px">
 <div style="font-size:96px;font-weight:900;letter-spacing:-2px;line-height:1.1">Saju <span style="color:#F6CF8A">Love</span></div>
 <div style="font-size:34px;font-weight:500;color:#E5D6F2;margin-top:18px">Korean Fortune · Compatibility</div>
 <div style="font-size:25px;color:#F6CF8A;margin-top:26px;font-weight:700">🎊 2027 Yearly Fortune · Free · No sign-up</div>
</div></body></html>`;

(async () => {
  const b = await chromium.launch();
  const p = await b.newPage({ viewport: { width: 1080, height: 1920 }, deviceScaleFactor: 1 });
  for (const [n, h, s, inner] of shots) {
    const f = `${SP}/shot-${n}.html`;
    fs.writeFileSync(f, page(h, s, inner));
    await p.goto('file://' + f);
    await p.evaluate(() => document.fonts.ready);
    await p.waitForTimeout(400);
    await p.screenshot({ path: `${OUT}/screenshot-${n}.png` });
  }
  const fp = await b.newPage({ viewport: { width: 1024, height: 500 }, deviceScaleFactor: 1 });
  fs.writeFileSync(`${SP}/feature.html`, feature);
  await fp.goto(`file://${SP}/feature.html`);
  await fp.evaluate(() => document.fonts.ready);
  await fp.waitForTimeout(400);
  await fp.screenshot({ path: `${OUT}/feature-graphic.png` });
  // preview sheet
  const imgs = shots.map(([n]) => 'data:image/png;base64,' + fs.readFileSync(`${OUT}/screenshot-${n}.png`).toString('base64'));
  const pv = await b.newPage({ viewport: { width: 1500, height: 900 }, deviceScaleFactor: 1 });
  await pv.setContent(`<body style="margin:0;background:#111;padding:20px">
   <img src="data:image/png;base64,${fs.readFileSync(`${OUT}/feature-graphic.png`).toString('base64')}" style="width:600px;display:block;margin:0 auto 20px">
   <div style="display:flex;gap:14px;justify-content:center">${imgs.map(s=>`<img src="${s}" style="width:228px">`).join('')}</div></body>`);
  await pv.waitForTimeout(300);
  await pv.screenshot({ path: `${OUT}/store-preview.png`, fullPage: true });
  await b.close();
})();
