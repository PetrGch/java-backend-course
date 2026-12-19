import sys, subprocess, time, os
from playwright.sync_api import sync_playwright
srv = subprocess.Popen(['python3','-m','http.server','8765'], cwd=str(__import__('pathlib').Path(__file__).resolve().parents[1]/'docs'), stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
time.sleep(1)
with sync_playwright() as p:
    b = p.chromium.launch(executable_path='/usr/bin/google-chrome')
    pg = b.new_page(viewport={'width':2100,'height':1300})
    for n in range(1,9):
        sid=f's1-{n}'; out=f'build/frames/1.{n}'; os.makedirs(out,exist_ok=True)
        pg.goto(f'http://localhost:8765/#{sid}'); pg.wait_for_timeout(1500)
        pg.evaluate("()=>{document.querySelectorAll('.tab').forEach(t=>t.hidden=false);document.querySelectorAll('.stage').forEach(s=>s.style.width='1920px');window.dispatchEvent(new Event('resize'))}")
        pg.wait_for_timeout(400)
        for kind in ['recap','theory']:
            cnt = pg.evaluate(f"document.querySelectorAll('.tab[data-tab={kind}] .stage .slide').length")
            for i in range(cnt):
                pg.evaluate(f"(i)=>{{const sl=[...document.querySelectorAll('.tab[data-tab={kind}] .stage .slide')];sl.forEach(x=>x.classList.remove('cur'));sl[i].classList.add('cur');sl[i].style.transform='none'}}", i)
                el=pg.query_selector_all(f'.tab[data-tab={kind}] .stage .slide')[i]
                el.screenshot(path=f'{out}/{kind}-{i+1:02d}.png')
            print(sid, kind, cnt)
    b.close()
srv.terminate()
