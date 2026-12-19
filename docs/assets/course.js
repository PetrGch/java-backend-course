/* Senior Java Backend Course — router, course map, slide player, code highlighting. */
{
const READY = ['1.1','1.2','1.3','1.4','1.5','1.6','1.7','1.8'];

const WEEK = [
  ['Sat, Dec 19', ['1.1','1.2','1.3']],
  ['Sun, Dec 20', ['1.4','1.5']],
  ['Mon, Dec 21', ['1.6','1.7']],
  ['Tue, Dec 22', ['1.8']]
];

const CH = [
 ['Modern Java Core (Java 8 → 25)',['Language model and OOP','Object contract, immutability, strings','Collections internals','Generics','Functional Java and Streams','Modern language features (9 → 25)','Exceptions and error handling','I/O, NIO.2 and serialization','Time, numbers and money','Reflection, annotations, modules']],
 ['Concurrency and Multithreading',['Thread fundamentals','Java Memory Model','Intrinsic locks and coordination','Locks and synchronizers','Atomics and lock-free programming','Concurrent collections','Executors and thread pools','Asynchronous composition','Virtual threads (Project Loom)','Structured concurrency and scoped values','Testing concurrent code; interview puzzles']],
 ['JVM Internals and Performance',['JVM architecture and execution','Memory areas and object layout','Garbage collection','Memory leaks and heap analysis','Profiling','Benchmarking with JMH','JVM in containers and startup time']],
 ['Build, Tooling and Engineering Workflow',['Maven in depth','Gradle','Git beyond the basics','IDE and debugging mastery','Code quality and static analysis','Linux and shell for backend engineers','Container images for Java']],
 ['Testing and Code Quality',['Test strategy','JUnit 6 and AssertJ','Mockito','Spring Boot testing','Testcontainers','Contract and API testing','Architecture and mutation testing','Performance and load testing','TDD and BDD in practice']],
 ['Spring Framework and Spring Boot',['IoC and dependency injection','Bean lifecycle and scopes','AOP and proxies','Spring Boot internals','Spring MVC and REST','HTTP clients','Transactions','Scheduling, async and core resilience','Actuator and production readiness','Spring Batch','Migrating Spring Boot 3 → 4']],
 ['Web APIs and Network Fundamentals',['HTTP and networking in depth','REST API design','OpenAPI and API-first','GraphQL','gRPC and Protocol Buffers','Real-time communication','API gateway and edge concerns']],
 ['Databases and Persistence',['Relational data modeling','SQL mastery','Indexes and query performance','Transactions and concurrency in the database','JDBC and connection pooling','JPA and Hibernate internals','Spring Data','Schema migrations','Scaling relational databases','NoSQL and search','Alternative access styles']],
 ['Caching and Redis',['Caching fundamentals','Spring Cache abstraction','Redis core','Redis with Spring','Caching across many instances','Redis high availability and scaling']],
 ['Security',['Security fundamentals and OWASP','Spring Security architecture','Authentication and tokens','OAuth2 and OpenID Connect','Authorization models','Transport security and secrets','Security in the delivery pipeline']],
 ['Reactive Programming and WebFlux',['Why reactive','Project Reactor core','Schedulers, threading and context','Spring WebFlux','Reactive data access','Reactive messaging and backpressure','Testing and debugging reactive code']],
 ['Messaging and Event-Driven Architecture',['Messaging fundamentals','RabbitMQ','Kafka architecture','Kafka producers','Kafka consumers','Delivery guarantees and transactions','Spring for Apache Kafka','Schemas and event contracts','Stream processing','Event-driven patterns','Operating Kafka']],
 ['Microservices and Distributed Systems',['Distributed systems fundamentals','Decomposition','Service communication','Resilience patterns','Data consistency across services','Configuration and runtime management','Distributed coordination','Evolving and deploying many services']],
 ['Software Design and Architecture',['Clean code and design principles','GoF design patterns','Enterprise application patterns','Hexagonal architecture','Clean, Onion and vertical-slice architecture','Domain-Driven Design: strategic','Domain-Driven Design: tactical','Documenting and deciding architecture','Low-level design interview problems']],
 ['Observability and Production Operations',['Logging','Metrics','Distributed tracing','SLIs, SLOs and alerting','Production troubleshooting and incidents']],
 ['Containers and Kubernetes',['Containers in depth','Kubernetes architecture','Workloads','Networking','Configuration and storage','Health, resources and scaling','Deployment strategies','Packaging with Helm and Kustomize','Debugging on Kubernetes','Beyond the basics']],
 ['CI/CD, DevOps and Infrastructure as Code',['Continuous integration','Continuous delivery and releases','GitOps','Infrastructure as Code with Terraform','DevSecOps and supply chain']],
 ['System Design',['The interview method','Building blocks','Scalability and reliability','Case studies','Full mock rounds']],
 ['Cloud Fundamentals',['Cloud service models and economics','Cloud-native principles','Cloud architecture patterns','Cost awareness (FinOps basics)','Mapping across providers']],
 ['AWS for Java Engineers',['Account setup and IAM','Networking','Compute','Storage and databases','Messaging and integration','Observability and security services','Java on AWS','Infrastructure as Code on AWS','EKS in practice','Certification path']],
 ['AI Integration in Java',['LLM fundamentals for backend engineers','Spring AI','LangChain4j and the landscape','Production concerns for AI features']],
 ['Capstone and Interview Readiness',['Capstone completion and demo','Java and Spring question bank','Coding round in Java','System design and LLD mocks','Senior and lead signals','CV and skills mapping']]
];

const $ = (s, r = document) => r.querySelector(s);
const $$ = (s, r = document) => [...r.querySelectorAll(s)];
const esc = s => String(s).replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
const hid = id => 's' + id.replace('.', '-');
const titleOf = id => { const [c, s] = id.split('.').map(Number); return CH[c - 1][1][s - 1]; };
const total = CH.reduce((n, c) => n + c[1].length, 0);

function toast(msg){ const t = $('#toast'); t.textContent = msg; t.classList.add('on'); clearTimeout(t._h); t._h = setTimeout(() => t.classList.remove('on'), 1800); }
async function copy(text, msg){ try { await navigator.clipboard.writeText(text); toast(msg || 'Copied'); } catch(e){ toast('Copy blocked — select the text instead'); } }

/* ---------- Java / XML / shell highlighting ---------- */
const KW = new Set(('abstract assert boolean break byte case catch char class continue default do double else enum extends final finally float for if implements import instanceof int interface long native new package private protected public return short static super switch synchronized this throw throws transient try void volatile while var record sealed permits yield true false null when non-sealed').split(' '));
const RX = /(\/\*[\s\S]*?\*\/|\/\/[^\n]*)|("""[\s\S]*?"""|"(?:\\.|[^"\\\n])*"|'(?:\\.|[^'\\\n])')|(@[A-Za-z_]\w*)|\b(\d[\d_]*(?:\.\d+)?[LlFfDd]?)\b|\b([A-Za-z_][\w-]*)\b/g;
function hlJava(src){
  let out = '', last = 0;
  src.replace(RX, (m, cm, st, an, nu, id, i) => {
    out += esc(src.slice(last, i)); last = i + m.length;
    if (cm) out += `<span class="hc">${esc(cm)}</span>`;
    else if (st) out += `<span class="hs">${esc(st)}</span>`;
    else if (an) out += `<span class="ha">${esc(an)}</span>`;
    else if (nu) out += `<span class="hn">${esc(nu)}</span>`;
    else if (KW.has(id)) out += `<span class="hk">${esc(id)}</span>`;
    else if (/^[A-Z]/.test(id)) out += `<span class="ht">${esc(id)}</span>`;
    else out += esc(id);
    return m;
  });
  return out + esc(src.slice(last));
}
function hlXml(src){
  return esc(src).replace(/(&lt;!--[\s\S]*?--&gt;)/g, '<span class="hc">$1</span>')
    .replace(/(&lt;\/?)([\w.:-]+)/g, '$1<span class="hk">$2</span>');
}
function hlSh(src){ return esc(src).split('\n').map(l => /^\s*#/.test(l) ? `<span class="hc">${l}</span>` : l.replace(/^(\$ )/, '<span class="ha">$1</span>')).join('\n'); }
function highlight(root){
  $$('pre.code', root).forEach(pre => {
    const lang = pre.dataset.lang || 'java', src = pre.textContent;
    pre.innerHTML = lang === 'java' ? hlJava(src) : lang === 'xml' ? hlXml(src) : lang === 'sh' ? hlSh(src) : esc(src);
    if (pre.closest('.slide')) return;
    const wrap = document.createElement('div'); wrap.className = 'cb';
    pre.replaceWith(wrap);
    if (pre.dataset.file) { const fn = document.createElement('div'); fn.className = 'fn'; fn.textContent = pre.dataset.file; wrap.append(fn); }
    else pre.classList.add('nofn');
    wrap.append(pre);
    const b = document.createElement('button'); b.className = 'cp'; b.type = 'button'; b.textContent = 'Copy';
    b.addEventListener('click', () => copy(src, 'Code copied'));
    wrap.append(b);
  });
}

/* ---------- slide player + full transcript ---------- */
const mmss = t => { t = Math.round(t || 0); return `${Math.floor(t / 60)}:${String(t % 60).padStart(2, '0')}`; };
function player(deck, sec, label){
  const slides = $$('.slide', deck);
  const ttl = sec.dataset.title, id = sec.dataset.id;
  slides.forEach((s, i) => {
    const f = document.createElement('div'); f.className = 'foot';
    f.innerHTML = `<span>${esc(label)} · ${esc(id)} ${esc(ttl)}</span><span>${i + 1} / ${slides.length}</span>`;
    s.append(f);
  });
  const kind = deck.closest('.tab')?.dataset.tab || 'theory';
  const vid = (window.VIDEOS || {})[`${id}/${kind}`];
  const wrap = document.createElement('div'); wrap.className = 'player'; wrap.tabIndex = 0;
  wrap.innerHTML = `<div class="stage"></div><div class="dots"></div>
    <div class="ctrl"><button type="button" data-a="prev">← Prev</button><span class="pos"></span><button type="button" data-a="next">Next →</button>
    <span class="sp"></span>${vid ? '<label class="follow"><input type="checkbox" checked> Follow the video</label>' : ''}<button type="button" data-a="full">Slides full screen</button></div>`;
  const tr = document.createElement('details'); tr.className = 'transcript';
  tr.innerHTML = `<summary>Full transcript <small>— everything the teacher says, slide by slide</small></summary>` + slides.map((s, i) => {
    const say = $('aside.say', s), h = $('h1,h2', s);
    return `<section class="tr" data-i="${i}"><button type="button" class="trh">${i + 1}. ${esc(h ? h.textContent.trim() : '')}${vid ? ` <span class="ts">${mmss(vid.starts[i])}</span>` : ''}</button>${say ? say.innerHTML : ''}</section>`;
  }).join('');
  let video = null;
  if (vid) {
    const vw = document.createElement('div'); vw.className = 'vid';
    vw.innerHTML = `<video controls preload="metadata" playsinline src="${vid.src}"></video>
      <p class="vmeta">${label} video · ${mmss(vid.duration)} · the slide below follows the voice; pick a slide or a transcript heading to jump there.</p>`;
    deck.replaceWith(vw); vw.after(wrap); wrap.after(tr);
    video = $('video', vw);
  } else { deck.replaceWith(wrap); wrap.after(tr); }
  const stage = $('.stage', wrap), dots = $('.dots', wrap);
  slides.forEach((s, i) => { stage.append(s); const d = document.createElement('i'); d.title = 'Slide ' + (i + 1); d.addEventListener('click', () => go(i)); dots.append(d); });
  let cur = 0;
  const fit = () => { const k = stage.clientWidth / 1920; slides.forEach(s => s.style.transform = `scale(${k})`); };
  new ResizeObserver(fit).observe(stage);
  const follow = $('.follow input', wrap);
  const following = () => !!(video && follow && follow.checked);
  function show(i){
    cur = Math.max(0, Math.min(slides.length - 1, i));
    slides.forEach((s, j) => s.classList.toggle('cur', j === cur));
    $$('i', dots).forEach((d, j) => d.classList.toggle('on', j === cur));
    $$('.tr', tr).forEach((t, j) => t.classList.toggle('on', j === cur));
    $('.pos', wrap).textContent = `${cur + 1} / ${slides.length}`;
  }
  /* user navigation: when the slides follow the video, jump the video to that slide too */
  function go(i){ show(i); if (following()) video.currentTime = vid.starts[cur] + 0.05; }
  if (video) {
    const at = t => { let k = 0; vid.starts.forEach((s, j) => { if (t >= s) k = j; }); return k; };
    const sync = () => { if (!following()) return; const k = at(video.currentTime); if (k !== cur) show(k); };
    video.addEventListener('timeupdate', sync);
    video.addEventListener('seeked', sync);
    follow.addEventListener('change', sync);
  }
  tr.addEventListener('click', e => { const t = e.target.closest('.trh'); if (t) { go(+t.parentElement.dataset.i); (video ? video.parentElement : wrap).scrollIntoView({behavior:'smooth', block:'start'}); } });
  wrap.addEventListener('click', e => {
    const a = e.target.closest('button')?.dataset.a; if (!a) return;
    if (a === 'prev') go(cur - 1);
    if (a === 'next') go(cur + 1);
    if (a === 'full') { (document.fullscreenElement ? document.exitFullscreen() : wrap.requestFullscreen()).catch(() => toast('Full screen not allowed here')); }
  });
  wrap.addEventListener('keydown', e => {
    if (e.key === 'ArrowRight' || e.key === 'PageDown') { go(cur + 1); e.preventDefault(); }
    if (e.key === 'ArrowLeft' || e.key === 'PageUp') { go(cur - 1); e.preventDefault(); }
    if (e.key === ' ' && video) { video.paused ? video.play() : video.pause(); e.preventDefault(); }
    else if (e.key === ' ') { go(cur + 1); e.preventDefault(); }
  });
  stage.addEventListener('click', () => go(cur + 1));
  show(0); fit();
}

/* ---------- tabs: Recap · Theory · Lab · Self-check ---------- */
function tabs(sec){
  const panes = $$('.tab', sec); if (!panes.length) return;
  const bar = document.createElement('div'); bar.className = 'tabs'; bar.setAttribute('role', 'tablist');
  bar.innerHTML = panes.map((p, i) => `<button type="button" role="tab" data-i="${i}">${esc(p.dataset.label)}</button>`).join('');
  panes[0].before(bar);
  const show = i => { panes.forEach((p, j) => p.hidden = j !== i); $$('button', bar).forEach((b, j) => b.setAttribute('aria-selected', j === i)); window.dispatchEvent(new Event('resize')); };
  bar.addEventListener('click', e => { const b = e.target.closest('button'); if (b) { show(+b.dataset.i); bar.scrollIntoView({behavior:'smooth', block:'start'}); } });
  panes.forEach(p => { const nx = p.dataset.next; if (!nx) return;
    const b = document.createElement('button'); b.type = 'button'; b.className = 'tabnext'; b.textContent = nx + ' →';
    b.addEventListener('click', () => { show(panes.indexOf(p) + 1); bar.scrollIntoView({behavior:'smooth', block:'start'}); }); p.append(b); });
  show(0);
}

/* ---------- views ---------- */
function home(){
  const ready = READY.length;
  $('#view').innerHTML = `
  <section class="hero">
    <div><h1>Senior Java Backend Engineer — preparation course</h1>
    <p>22 chapters from modern Java to Kubernetes and AWS. Every section has a recap of the previous lesson, a theory lecture, a hands-on lab you build on your laptop, and interview self-check questions.</p>
    <p>Work through the tabs in order: Recap, Theory, Lab, Self-check.</p></div>
    <div class="stats"><div class="stat"><b>${CH.length}</b><span>chapters</span></div><div class="stat"><b>${total}</b><span>sections</span></div><div class="stat"><b>${ready}</b><span>ready now</span></div></div>
  </section>
  <div class="how">
    <div><h3>1 · Recap and Theory</h3><p>Voiced video lectures. Under each video the matching slide stays readable and follows the voice; the full transcript is folded below it.</p></div>
    <div><h3>2 · Lab</h3><p>A written, step-by-step build in the <code>java-course-labs</code> Maven project, with the reason for every step and a clear “done when”.</p></div>
    <div><h3>3 · Self-check</h3><p>Interview-style questions. Answer out loud first, then open the model answer. Weak answers go on your gaps list.</p></div>
  </div>
  <h2 class="sh">This week</h2>
  <div class="week">${WEEK.map(([d, ids]) => `<div class="day"><h4>${esc(d)}</h4>${ids.map(i => `<a href="#${hid(i)}">${i} ${esc(titleOf(i))}</a>`).join('')}</div>`).join('')}</div>
  <h2 class="sh">Course map</h2>
  ${CH.map(([t, ss], c) => `<details class="chap" ${c === 0 ? 'open' : ''}><summary><span class="hn">${c + 1}</span><span class="ht">${esc(t)}</span><span class="hc">${ss.filter((_, j) => READY.includes(`${c + 1}.${j + 1}`)).length} / ${ss.length} ready</span></summary>
    <ol>${ss.map((s, j) => { const id = `${c + 1}.${j + 1}`, r = READY.includes(id);
      return `<li><span class="id">${id}</span>${r ? `<a href="#${hid(id)}">${esc(s)}</a><span class="tag">Ready</span>` : `<span class="soon">${esc(s)}</span>`}</li>`; }).join('')}</ol></details>`).join('')}`;
  document.title = 'Senior Java Backend course';
}

async function section(id){
  const v = $('#view');
  v.innerHTML = '<p>Loading section…</p>';
  try {
    const r = await fetch(`sections/${hid(id)}.html`);
    if (!r.ok) throw new Error(r.status);
    v.innerHTML = await r.text();
  } catch(e) { v.innerHTML = `<p>Section ${esc(id)} isn't ready yet. <a href="#home">Back to the course map</a></p>`; return; }
  const sec = $('article.sec', v);
  highlight(sec);
  $$('.deck', sec).forEach(d => player(d, sec, d.closest('.tab')?.dataset.label || 'Theory'));
  tabs(sec);
  const i = READY.indexOf(id);
  const nav = document.createElement('div'); nav.className = 'next';
  nav.innerHTML = (i > 0 ? `<a href="#${hid(READY[i - 1])}">← ${READY[i - 1]} ${esc(titleOf(READY[i - 1]))}</a>` : '<span></span>') +
    (i < READY.length - 1 ? `<a href="#${hid(READY[i + 1])}">${READY[i + 1]} ${esc(titleOf(READY[i + 1]))} →</a>` : '');
  sec.append(nav);
  document.title = `${id} ${titleOf(id)} — Java course`;
  window.scrollTo(0, 0);
}

function route(){
  const h = location.hash.slice(1);
  const m = h.match(/^s(\d+)-(\d+)$/);
  $$('.top nav a').forEach(a => a.classList.toggle('on', a.getAttribute('href') === '#' + (m ? 'x' : 'home')));
  if (m) section(`${m[1]}.${m[2]}`); else home();
}
addEventListener('hashchange', route);
route();
}
