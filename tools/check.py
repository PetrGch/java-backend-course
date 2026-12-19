import sys, subprocess, time, json
from playwright.sync_api import sync_playwright
ids = sys.argv[1].split(',')
shots = sys.argv[2].split(',') if len(sys.argv) > 2 else []
srv = subprocess.Popen(['python3','-m','http.server','8765'], cwd=str(__import__('pathlib').Path(__file__).resolve().parents[1]/'docs'), stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
time.sleep(1)
JS = """() => {
 const out=[];
 document.querySelectorAll('.tab').forEach(t=>t.hidden=false);
 document.querySelectorAll('.stage').forEach(st=>{st.style.width='1920px';});
 window.dispatchEvent(new Event('resize'));
 return out; }"""
CHECK = """(i) => {
 const sl=[...document.querySelectorAll('.stage .slide')]; const s=sl[i];
 sl.forEach(x=>x.classList.remove('cur')); s.classList.add('cur'); s.style.transform='none';
 const r=s.getBoundingClientRect(); const bad=[];
 s.querySelectorAll('*').forEach(e=>{ if(e.closest('aside')||e.classList.contains('foot')||e.closest('.foot')||e.closest('svg')&&e.tagName!=='svg') return;
   const b=e.getBoundingClientRect(); if(!b.width) return;
   if(b.bottom>r.top+1000||b.right>r.left+1920-100+4) bad.push(e.tagName+'.'+e.className+' b='+Math.round(b.bottom-r.top)+' r='+Math.round(b.right-r.left));
   if(e.tagName==='PRE'&&e.scrollWidth>e.clientWidth+2) bad.push('PRE overflow-x '+e.scrollWidth+'>'+e.clientWidth);
 });
 const h=s.querySelector('h1,h2'); return [h?h.textContent:'', bad.slice(0,4)]; }"""
with sync_playwright() as p:
    b = p.chromium.launch(executable_path='/usr/bin/google-chrome')
    pg = b.new_page(viewport={'width':2100,'height':1300})
    errs=[]; pg.on('pageerror', lambda e: errs.append(str(e)))
    for sid in ids:
        pg.goto(f'http://localhost:8765/#{sid}'); pg.wait_for_timeout(1500)
        pg.evaluate(JS); pg.wait_for_timeout(300)
        n = pg.evaluate("document.querySelectorAll('.stage .slide').length")
        for i in range(n):
            t, bad = pg.evaluate(CHECK, i)
            if bad: print(sid, i+1, t, bad)
            if f'{sid}:{i+1}' in shots:
                st = pg.query_selector_all('.stage .slide')[i]
                st.screenshot(path=f'/tmp/{sid}-{i+1}.png')
        print(sid, 'slides', n)
    print('errors', errs)
    b.close()
srv.terminate()
