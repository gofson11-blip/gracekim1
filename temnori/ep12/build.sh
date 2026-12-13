#!/usr/bin/env bash
# 템노리 12회차 릴스 합성 (1080x1920, 일레븐랩스 내레이션) — SeeHope 세탁조 클리너
set -euo pipefail
cd "$(dirname "$0")"
FONT=/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc
W=1080; H=1920; FPS=30
mkdir -p build

printf '깨끗이 빨았는데
왜 쉰내가…?' > build/t1.txt
printf '빈 세탁조에
한 알 톡' > build/t2.txt
printf '통세척 코스
버튼만 누르면 끝' > build/t3.txt
printf '다 돌리면
문 열어서 말리기' > build/t4.txt
printf '드럼·통돌이
둘 다 OK' > build/t5.txt
printf 'SeeHope 세탁조 클리너
프로필 링크에서 확인 ↑' > build/t6.txt
printf '광고 · 쿠팡 파트너스' > build/ad.txt
printf '템노리 살림템 #12' > build/tag.txt

title() { # $1=textfile $2=fontsize — 줄마다 가운데 정렬
  local i=0 out="" line f fs=${2:-72} lh
  lh=$(( fs * 135 / 100 ))
  while IFS= read -r line || [ -n "$line" ]; do
    f="build/$(basename "$1" .txt)_l$i.txt"; printf '%s' "$line" > "$f"
    out+="${out:+,}drawtext=fontfile=$FONT:fontsize=$fs:fontcolor=white:borderw=7:bordercolor=black:textfile=$f:x=(w-text_w)/2:y=h*0.13+$i*$lh"
    i=$((i+1))
  done < "$1"
  echo "$out"
}
AD="drawtext=fontfile=$FONT:fontsize=34:fontcolor=white:box=1:boxcolor=black@0.45:boxborderw=12:textfile=build/ad.txt:x=40:y=60"
TAG="drawtext=fontfile=$FONT:fontsize=34:fontcolor=white:box=1:boxcolor=0xFF6A00@0.85:boxborderw=12:textfile=build/tag.txt:x=w-text_w-40:y=60"
frames() { awk "BEGIN{printf \"%d\", $1*$FPS}"; }

scene() { # $1=image $2=sec $3=textfile $4=out $5=zoom step $6=font size
  local n; n=$(frames "$2")
  ffmpeg -v error -y -loop 1 -i "$1" -frames:v "$n" -filter_complex \
    "[0:v]scale=2160:3840:force_original_aspect_ratio=increase,crop=2160:3840,zoompan=z='min(zoom+$5,1.25)':x='iw/2-(iw/zoom/2)':y='ih/2-(ih/zoom/2)':d=$n:s=${W}x${H}:fps=$FPS,$(title "$3" "$6"),$AD,$TAG,format=yuv420p" \
    -r $FPS -c:v libx264 -preset medium -crf 20 -an "$4"
}

# 내레이션 구간(초): A 0-3.24 / B 3.24-5.96 / C 5.96-8.84 / D 8.84-11.72 / E 11.72-14.52 / F 14.52-18.40
T=1.12
d() { awk "BEGIN{printf \"%.2f\", ($2-$1)/$T+0.08}"; }
DA=$(d 0 3.24); DB=$(d 3.24 5.96); DC=$(d 5.96 8.84); DD=$(d 8.84 11.72); DE=$(d 11.72 14.52); DF=$(d 14.52 18.40)
scene scene_smell_c.png $DA build/t1.txt build/s1.mp4 0.0015 80
scene scene_tablet.png $DB build/t2.txt build/s2.mp4 0.0015 84
scene scene_run_c.png $DC build/t3.txt build/s3.mp4 0.0012 84
scene scene_dry.png $DD build/t4.txt build/s4.mp4 0.0008 80
scene scene_tablet.png $DE build/t5.txt build/s5.mp4 0.0006 80
scene scene_dry.png $DF build/t6.txt build/s6.mp4 0.0005 66
printf "file 's1.mp4'\nfile 's2.mp4'\nfile 's3.mp4'\nfile 's4.mp4'\nfile 's5.mp4'\nfile 's6.mp4'\n" > build/list.txt
ffmpeg -v error -y -f concat -safe 0 -i build/list.txt -c copy build/video.mp4

seg() { # $1 start $2 end $3 total dur $4 label
  local L; L=$(awk "BEGIN{print ($2-$1)/$T}")
  echo "[0:a]atrim=$1:$2,asetpts=PTS-STARTPTS,atempo=$T,afade=t=in:d=0.03,afade=t=out:st=$(awk "BEGIN{print $L-0.04}"):d=0.04,apad=whole_dur=$3[$4]"
}
ffmpeg -v error -y -i narration.mp3 -filter_complex \
  "$(seg 0 3.24 $DA a);$(seg 3.24 5.96 $DB b);$(seg 5.96 8.84 $DC c);$(seg 8.84 11.72 $DD d);$(seg 11.72 14.52 $DE e);$(seg 14.52 18.40 $DF f);[a][b][c][d][e][f]concat=n=6:v=0:a=1,loudnorm=I=-14:TP=-1.5:LRA=11,aresample=44100[out]" \
  -map "[out]" -c:a pcm_s16le build/narr.wav
TOT=$(awk "BEGIN{print $DA+$DB+$DC+$DD+$DE+$DF}")
ffmpeg -v error -y -i build/video.mp4 -i build/narr.wav -map 0:v -map 1:a -c:v copy -c:a aac -b:a 160k -t $TOT -movflags +faststart temnori_ep12.mp4
ffprobe -v error -show_entries format=duration -of csv=p=0 temnori_ep12.mp4
