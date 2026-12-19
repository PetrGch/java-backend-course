import json, subprocess, os, sys
import pathlib
REPO=pathlib.Path(__file__).resolve().parents[1]
A=str(REPO/'build/audio'); F=str(REPO/'build/frames'); O=str(REPO/'docs/video'); W='/tmp/vbuild'
# audio: one MP3 per slide, named like 'JC 1.1 Recap 01.mp3', exported from Speechify (voice Nate)
os.makedirs(W,exist_ok=True)
m=json.load(open(str(REPO/'course-src/narration/meta.json')))
GAP=0.7; TAIL=1.2
def dur(f): return float(subprocess.check_output(['ffprobe','-v','error','-show_entries','format=duration','-of','csv=p=0',f]))
timing={}
keys=sys.argv[1:] or list(m)
for key in keys:
    sec=key.split()[1]; kind=key.split()[2].lower()
    n=len(m[key]); starts=[]; t=0.0; alist=[]; vlist=[]
    for i in range(n):
        a=f'{A}/{key} {i+1:02d}.mp3'; d=dur(a)
        seg=d+(GAP if i<n-1 else TAIL)
        starts.append(round(t,3)); t+=seg
        wav=f'{W}/{key.replace(" ","_")}_{i:02d}.wav'
        pad=GAP if i<n-1 else TAIL
        subprocess.run(['ffmpeg','-v','error','-y','-i',a,'-af',f'apad=pad_dur={pad}','-ar','24000','-ac','1',wav],check=True)
        alist.append(wav)
        img=f'{F}/{sec}/{kind}-{i+1:02d}.png'
        vlist.append((img,seg))
    al=f'{W}/a.txt'; open(al,'w').write(''.join(f"file '{w}'\n" for w in alist))
    vl=f'{W}/v.txt'; open(vl,'w').write(''.join(f"file '{img}'\nduration {d:.3f}\n" for img,d in vlist)+f"file '{vlist[-1][0]}'\n")
    out=f"{O}/{sec.replace('.','-')}-{kind}.mp4"
    subprocess.run(['ffmpeg','-v','error','-y','-f','concat','-safe','0','-i',vl,'-f','concat','-safe','0','-i',al,
        '-vf','scale=1920:1080:flags=lanczos,fps=1,format=yuv420p','-c:v','libx264','-preset','veryfast','-tune','stillimage','-crf','28','-g','30',
        '-c:a','aac','-b:a','48k','-ac','1','-movflags','+faststart','-shortest',out],check=True)
    timing[key]=dict(file=os.path.basename(out),starts=starts,duration=round(t,2))
    print(key, n, round(t,1), os.path.getsize(out)//1024,'KB')
prev={}
if os.path.exists(str(REPO/'build/timing.json')): prev=json.load(open(str(REPO/'build/timing.json')))
prev.update(timing); json.dump(prev,open(str(REPO/'build/timing.json'),'w'),indent=1)
