// 템노리 사이트 데이터 — 새 회차·카드뉴스는 여기에 한 줄씩 추가하면 됩니다.
// date: 게시 날짜·시각(한국 시간). 이 시각이 지나야 사이트에 나타납니다.

const CATS = ["욕실", "주방", "침구", "정리", "청소"];

const ITEMS = [
  { ep:1, date:"2026-11-09T20:00", cats:["욕실","주방"], name:"정사각 실리콘 배수구 거름망 2개입", desc:"욕실·세면대·싱크대 배수구 머리카락 걱정 끝", img:"img/ep01.jpg", url:"https://link.coupang.com/a/iv21KdyH7c" },
  { ep:2, date:"2026-11-10T12:00", cats:["욕실","청소"], name:"무선 전동 욕실 청소기", desc:"허리 안 숙이고 벽·바닥까지, 브러시 교체형", img:"img/ep02.jpg", url:"https://link.coupang.com/a/iwTJ45MD9M" },
  { ep:3, date:"2026-11-11T12:00", cats:["청소"], name:"에브리봇 엣지2 물걸레 로봇청소기", desc:"낮은 높이로 소파 밑까지 물걸레질", img:"img/ep03.jpg", url:"https://link.coupang.com/a/gLXEUZ5vy0" },
  { ep:4, date:"2026-11-13T12:00", cats:["침구","청소"], name:"벤트론스 침구 청소기 (UV·듀얼브러시)", desc:"이불·소파·쿠션 먼지를 쓱 밀어서", img:"img/ep04.jpg", url:"https://link.coupang.com/a/iy2S9jyhlk" },
  { ep:5, date:"2026-11-16T12:00", cats:["주방","정리"], name:"한누네 냉장고 정리함 4개 세트", desc:"국내생산, 손잡이로 쏙 꺼내 쓰는 정리함", img:"img/ep05.jpg", url:"https://link.coupang.com/a/iBM63LdPNs" },
  { ep:6, date:"2026-11-18T12:00", cats:["주방"], name:"조앤제이 국산 김장매트", desc:"테두리 있어서 양념 안 튀어요, 10~100포기 사이즈", img:"img/ep06.jpg", url:"https://link.coupang.com/a/iEpUmrKynk" },
  { ep:7, date:"2026-11-20T12:00", cats:["주방","정리"], name:"88그로스 진공 밀폐용기 5종 + 전동펌프", desc:"뚜껑에 펌프 대고 꾹, 공기 빼서 보관", img:"img/ep07.jpg", url:"https://link.coupang.com/a/iF0zM4ombc" },
  { ep:8, date:"2026-11-25T12:00", cats:["욕실","청소"], name:"대쉬 틈세척 틈새브러시", desc:"L자 솔로 타일 줄눈·벽 모서리까지 한 번에", img:"img/ep08.jpg", url:"https://link.coupang.com/a/iPu9jFoByK" },
  { ep:9, date:"2026-11-27T12:00", cats:["정리"], name:"끌리온 20m 대용량 문풍지", desc:"창틀 틈에 쏙 끼워 붙이는 웃풍 바람막이", img:"img/ep09.jpg", url:"https://link.coupang.com/a/iVLRIGxhxk" },
  { ep:10, date:"2026-12-04T12:00", cats:["주방"], name:"아이앤어스 1종 발포세정제 30p", desc:"텀블러·젖병에 한 알 퐁, 보글보글 세척", img:"img/ep10.jpg", url:"https://link.coupang.com/a/i9EnSOB7Wn" },
  { ep:11, date:"2026-12-14T12:00", cats:["주방","정리"], name:"팜이톡 냉장고 탈취스틱 2개입 x 6", desc:"살짝 꺾어서 선반에 툭, 신발장·옷장에도", img:"img/ep11.jpg", url:"https://link.coupang.com/a/i9EYaGXRZc" },
  { ep:12, date:"2026-12-18T12:00", cats:["청소"], name:"SeeHope 세탁조 클리너 발포정 30개", desc:"빈 세탁조에 한 알, 통세척 코스로 끝 (드럼·통돌이 겸용)", img:"img/ep12.jpg", url:"https://link.coupang.com/a/jrFfpQ9efI" },
  { ep:13, date:"2026-12-23T12:00", cats:["청소"], name:"디어커스 길이조절 피니셔 스퀴지", desc:"샤워 후 유리·바닥 물기 쓱, 헤드 각도·손잡이 길이 조절", img:"img/ep13.jpg", url:"https://link.coupang.com/a/jB5lJzPnk4" }
];

const TIPS = [
  { no:1, date:"2026-11-17T12:00", title:"냉장고 정리할 때 다들 은근 하는 실수 3가지", dir:"tips/c01", count:5 },
  { no:2, date:"2026-11-19T12:00", title:"김장 끝나고 고춧가루 얼룩 지우는 순서", dir:"tips/c02", count:5 },
  { no:3, date:"2026-11-24T12:00", title:"창틀 까만 곰팡이 미리 막는 법", dir:"tips/c03", count:5 },
  { no:4, date:"2026-11-26T12:00", title:"우리 집 난방비 새는 곳 체크리스트", dir:"tips/c04", count:5 },
  { no:5, date:"2026-12-08T12:00", title:"연말 대청소, 이 순서로 하면 두 번 안 해요", dir:"tips/c05", count:5 },
  { no:6, date:"2026-12-10T12:00", title:"결로·곰팡이, 환기만 잘해도 덜 생겨요", dir:"tips/c06", count:5 },
  { no:7, date:"2026-12-15T12:00", title:"빨래 쉰내, 세탁기부터 봐주세요", dir:"tips/c07", count:5 },
  { no:8, date:"2026-12-17T12:00", title:"홈파티 전날 주방 정리, 이것만 해요", dir:"tips/c08", count:5 },
  { no:9, date:"2026-12-22T12:00", title:"욕실 물때, 샤워 후 1분이면 덜 생겨요", dir:"tips/c09", count:5 },
  { no:10, date:"2026-12-24T12:00", title:"파티 끝나고 뒷정리, 이 순서로 해요", dir:"tips/c10", count:5 },
  { no:11, date:"2026-12-29T12:00", title:"연말에 다들 그냥 넘기는 것 3가지", dir:"tips/c11", count:5 },
  { no:12, date:"2026-12-31T12:00", title:"새해엔 집 덜 어지르는 하루 10분 습관", dir:"tips/c12", count:5 }
];

const kst = d => new Date(d + ":00+09:00").getTime();
const released = arr => arr.filter(i => kst(i.date) <= Date.now()).sort((a, b) => kst(b.date) - kst(a.date));
const esc = s => s.replace(/[&<>"]/g, c => ({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;"}[c]));

// 모든 페이지 공통 상단 (배너 + 프로필 + SNS + 메뉴)
function renderTop(active) {
  const tabs = [["index.html","상품"],["tips.html","살림 꿀팁"],["about.html","소개"]];
  document.getElementById("top").innerHTML = `
    <header>
      <img class="banner" src="img/banner.jpg" alt="템노리 TEMNORI - 생활 속 괜찮은 아이템을 쉽고 빠르게" width="1200" height="438">
      <div class="profile">
        <img class="logo" src="img/logo.png" alt="템노리 로고" width="56" height="56">
        <div class="pname"><b>템노리</b><span>@temnori.shop</span></div>
      </div>
      <nav class="sns">
        <a href="https://www.instagram.com/temnori.shop/" target="_blank" rel="noopener">인스타그램</a>
        <a href="https://www.tiktok.com/@temnori.shop" target="_blank" rel="noopener">틱톡</a>
        <a href="https://www.threads.com/@temnori.shop" target="_blank" rel="noopener">스레드</a>
      </nav>
    </header>
    <nav class="menu">${tabs.map(([h,t]) => `<a href="${h}"${h===active?' class="on"':''}>${t}</a>`).join("")}</nav>`;
}
