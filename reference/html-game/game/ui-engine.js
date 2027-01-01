/* Live engine: key, starting, warm-up, runs and the replay of a run. */
let lastBoost = 0, popT = 0;
const SEQ = [0, 540, 180, 360]; // firing order 1-3-4-2
const AIR = { hot: ['Hot, 35°', 35], mild: ['Mild, 18°', 18], cold: ['Freezing, −10°', -10] }, outside = () => AIR[S.air][1];
const recOf = b => trace && trace.rec?.done && trace.rec.f.length > 5 && trace.key === JSON.stringify(b) ? trace.rec : null;
const chill = T => clamp((70 - T) / 80, 0, 1);

/* Key */
function setKey(n) { // 0 off, 1 on, 2 start
  const L = live; if (L.blown || demo) return; if (!sound) setSound(true); stopPlay(); L.note = '';
  if (n === 2) { if (L.run) { burst(900, 0.25, 0.5, 2); L.note = 'It is already running.'; L.key = 1; L.auto = false; return; } L.key = 2; L.auto = false; L.got = Math.min(L.got, 0.9); return; }
  if (L.key === 2 && n === 1 && !L.run && !L.nofuel) L.note = L.got > 0.55 ? 'So close. Hold Start a little longer.' : 'Let go too early. Hold Start until it catches.';
  L.key = n; L.auto = false; if (n === 0) { rev = hold = null; L.want = 0; L.run = false; L.nofuel = false; }
}
function overnight() { const L = live; if (L.blown) return; stopPlay(); rev = hold = null; L.want = 0; L.run = L.auto = false; L.key = 0; L.rpm = 0; L.T = outside(); L.egt = 0; L.got = 0; L.sp = [0, 0, 0, 0]; L.note = ''; L.last = null; }

/* Replay */
function startPlay(t, on) { const L = live, r = recOf(shown()); if (!r) return; if (!play) { play = { t: 0, on: false, ts: S.ts, was: Object.fromEntries(['rpm', 'thr', 'T', 'spool', 'load', 'egt', 'run', 'key', 'auto'].map(k => [k, L[k]])) }; rev = hold = null; L.want = 0; L.smoke = []; if (S.ts > 30) setTs(10); } play.t = clamp(t, 0, r.f.at(-1).t); play.on = on; play.still = false; stageOpts(); }
function stopPlay() { if (!play) return; const q = play; play = null; Object.assign(live, q.was, { lamps: [0, 0, 0, 0], dead: [0, 0, 0, 0], deadT: 0, smoke: [] }); setTs(q.ts); quiet(); stageOpts(); }
function runPlay(dt) {
  const L = live, r = recOf(shown()); if (!r || demo || menu || focus || !engineOn()) return stopPlay();
  const end = r.f.at(-1).t, k = S.ts / 100, t0 = play.t; if (play.on) { play.t += dt * k; if (play.t >= end) { play.t = end; play.on = false; stageOpts(); } }
  const at = t => { let a = 0, b = r.f.length - 1; while (b - a > 1) { const m = (a + b) >> 1; r.f[m].t <= t ? a = m : b = m; } const p = r.f[a], q = r.f[b], u = clamp((t - p.t) / (q.t - p.t || 1), 0, 1); return { p, mix: n => p[n] + (q[n] - p[n]) * u }; };
  const now = at(play.t), th = now.mix('th'), was = at(t0).mix('th'), p = now.p;
  Object.assign(L, { p: p.p, rpm: now.mix('rpm'), load: p.load, thr: p.thr, spool: p.spool, T: p.T, egt: p.egt, miss: p.miss, run: true, nofire: false }); L.clock += dt * k; L.jx = play.on ? Math.random() - 0.5 : 0; L.jy = play.on ? Math.random() - 0.5 : 0; flags(L, L.p);
  const step = th - was, loud = L.rpm * k / 3000 <= 0.2; if (play.on && step > 47) L.angle = (L.angle + 47) % 720; else L.angle = th % 720; L.flow = (L.flow + Math.abs(step) / 720 * (0.25 + L.load) * 0.7) % 1; L.turbine = (L.turbine + Math.min(47, Math.abs(step)) * 0.006 * (0.3 + L.spool)) % (TAU * 100);
  L.deadT = 0; SEQ.forEach((o, i) => { const n = Math.floor((th - o) / 720), m = r.m[i][n], age = th - o - 720 * n; L.lamps[i] = m || n < 0 ? 0 : Math.exp(-age / 110); L.dead[i] = m ? Math.exp(-age / 620) : 0; if (L.dead[i] > 0.3) { L.lastDead = i; L.deadT = 0.2; } if (play.on && loud && Math.floor((was - o) / 720) < n) thump(L, m); });
  play.on ? hear(L.rpm, L.load, L.p.psi, true, k) : quiet(); if (play.on) smoke(dt * k, L.load, L.p.lift > 1 && L.load > 0.6);
}
const thump = (L, m) => m ? burst(1700, 0.06, 0.1, 1) : (burst(150 + L.load * 60, 0.2, 2 + L.load * 1.6, 0.8), burst(620, 0.05, 0.25 + L.load * 0.3, 0.9), L.knock > 0.7 && ping());
function flags(L, p) {
  const hard = L.load > 0.6; L.knock = hard ? p.knock : 0; L.flo = p.flo; L.lean = hard && p.lam > 0.98; L.lifted = hard && p.lift > 1; L.slipping = hard && !!p.slip; L.hot = L.T > 108; L.rodNow = hard && p.rodLoad > 1;
  L.shake = L.miss * 9 + Math.min(3, L.knock * 0.7) + (L.rodNow ? 2 : 0);
}

function runEngine(dt) {
  if (play) return runPlay(dt);
  const L = live, b = shown(), on = engineOn(), safe = !!demo || trying() || hold != null, real = dt, busy = rev || hold != null, up = Sim.startup(b, L.T);
  if (busy && !L.run && !L.auto && L.key !== 2) { L.auto = true; L.got = Math.min(L.got, 0.9); }
  const cranking = !L.run && !L.blown && (L.key === 2 || L.auto && busy), ready = L.run && L.since > 0.6; L.coast = L.run && !busy && !L.want && (L.coast || L.auto);
  // Runs are always real time. The slider only slows idling, starting and holding an rpm.
  const k = rev || L.coast || L.blown ? 1 : cranking ? Math.max(0.2, S.ts / 100) : S.ts / 100; L.harm = S.wear; L.jx = Math.random() - 0.5; L.jy = Math.random() - 0.5; L.fr = Math.random();
  if (demo) { demo.t -= dt; if (demo.o.id === 'heat') L.T = 114; if (demo.t <= 0) return endDemo(); }
  L.clock += real * Math.max(0.12, k); if (busy) L.want = ready ? 1 : 0; dt = real * k; L.thr += ((L.run ? L.want : 0) - L.thr) * Math.min(1, real * 14); L.nofire = !L.run;
  const p = L.p = Sim.point(b, Math.max(800, L.rpm), L.spool, Math.max(70, L.T)), T = Sim.effective(b), cold = chill(L.T), idle = [880, 950, 1080, 1250, 980][b.parts.cams] + up.idle, tau = Sim.get(b, 'induction').tau || 0.05; L.cranking = cranking;
  const goal = L.thr * (L.loaded ? 1 : 0.2); L.spool += (goal - L.spool) * Math.min(1, dt / (goal > L.spool ? tau * 1.4 : 0.25)); let thr = 0;
  if (L.run) {
    L.since += dt; L.cut = Math.max(0, L.cut - dt); if (L.rpm >= T.limit) { if (!L.cut) pop(0.25); L.cut = 0.07; if (L.smoke.length < 40) L.smoke.push({ x: 0, y: 0, r: 9, life: 1, fire: 1 }); }
    thr = L.cut ? 0 : Math.pow(L.thr, 0.75); const pull = (p.tq + p.drag) * thr * (1 - 0.12 * cold) - p.drag - (L.loaded ? 6 : 0), J = (pull > 0 ? (L.loaded ? 1.35 : 0.2) : 0.3) * (1 + (Sim.get(b, 'flywheel').j || 0) * 7 + (Sim.get(b, 'crank').j || 0) * 4);
    L.rpm += pull / J * 9.549 * dt; if (hold != null && ready) { L.rpm += (hold - L.rpm) * Math.min(1, real * 9); L.spool += (1 - L.spool) * Math.min(1, real * 6); }
    const wob = [12, 25, 60, 120, 30][b.parts.cams] * (1 + cold); if (L.rpm < idle) L.rpm += (idle + (Math.random() - 0.5) * wob * 4 - L.rpm) * Math.min(1, dt * 9);
    L.coastT = L.coast ? (L.coastT || 0) + real : 0; if (L.coast && L.auto && (L.coastT > 0.7 || L.rpm < 1500 + up.idle)) { L.run = L.auto = L.coast = false; L.key = 0; } else if (L.coast && L.rpm < idle + 150) L.coast = false;
  } else if (cranking) {
    const sw = 1 + 0.22 * Math.sin(L.angle / 180 * TAU); L.rpm += (up.rpm * sw - L.rpm) * Math.min(1, dt * 12); if (!L.nofuel) { L.got += dt / up.secs; L.time = (L.time || 0) + dt; }
    if (L.got >= 1) { L.run = true; L.since = 0; L.rpm = 750; L.got = 0; L.last = { secs: L.time, rpm: up.rpm, T: L.T }; L.time = 0; L.flare = 1; L.key = L.auto ? 1 : L.key === 2 ? 1 : L.key; L.note = ''; burst(140, 0.3, 1.2, 0.8); }
  } else { L.rpm = Math.max(0, L.rpm - (L.rpm * 2.4 + 160) * Math.min(0.05, real)); L.got = Math.max(0, L.got - dt * 0.12); if (!L.got) L.time = 0; if (L.auto && !busy) { L.auto = false; L.key = 0; } }
  if (L.flare > 0 && L.run) { L.flare -= dt * 1.6; if (!busy) L.rpm += (idle + 650 * Math.max(0, L.flare) - L.rpm) * Math.min(1, dt * 7); }
  L.load = thr * (L.loaded ? 1 : 0.45); L.miss = !L.run ? 0 : demo?.o.id === 'miss' ? 0.55 : Math.min(0.7, p.miss * (0.3 + 0.7 * L.load) + (b.parts.cams === 3 && L.rpm < 1700 ? 0.1 : 0) + (demo ? 0 : cold * up.rough * Math.exp(-L.since / 9)));
  if (L.run) { const kw = Math.max(0, p.tq) * L.rpm / 9549 * L.load; if (L.T < 82) L.T += (1.1 + kw * 0.05) * dt; else L.T = Math.max(82, L.T + (kw * 0.014 - Sim.get(b, 'cooling').cool * (L.T - 82) * 0.02 - (L.load < 0.1 && L.T > 88 ? 0.5 : 0)) * dt); } else L.T += (outside() - L.T) * Math.min(1, real / 900);
  L.egt += ((L.load * L.rpm / 6500) - L.egt) * dt * 0.5; flags(L, p); const coldHit = L.run && cold > 0.2 && L.load > 0.6 ? cold * 0.5 : 0; L.coldHit = coldHit > 0;
  if (!safe && L.run) { S.wear += (p.harm * (L.load > 0.6 ? L.load : 0) * 0.3 + coldHit) * dt; if (S.wear >= 100) return blow(p); } L.harm = S.wear;

  // Record the run exactly, so it can be played back slowly.
  let fired = null; const rec = rev && ready && L.loaded && trace?.rec;
  if (rec) { rec.t += dt; rec.th += L.rpm * 6 * dt; fired = SEQ.map((o, i) => { let hit = null; while (o + 720 * rec.m[i].length <= rec.th) { const m = Math.random() < L.miss; rec.m[i].push(m); hit = hit || m; } return hit; }); rec.f.push({ t: rec.t, th: rec.th, rpm: L.rpm, load: L.load, thr: L.thr, spool: L.spool, T: L.T, egt: L.egt, miss: L.miss, p }); }
  if (rev && ready) { rev.t += dt; if (L.loaded && trace) trace.max = Math.max(trace.max, L.rpm); if (L.cut || rev.t > 16) endRun(true); }

  // Past about 47 degrees a frame the eye only sees a blur, so the drawing tops out there. Below that it is exact.
  const before = L.angle, turn = Math.min(calm ? 16 : 47, L.rpm * 6 * dt), slow = L.rpm * k / 3000 <= 0.2; L.angle = (L.angle + turn) % 720; L.flow = (L.flow + turn / 720 * (0.25 + L.load) * 0.7) % 1; L.turbine = (L.turbine + turn * 0.006 * (0.3 + L.spool)) % (TAU * 100);
  const mark = (i, m) => { L.lamps[i] = m ? 0 : 1; L.dead[i] = m ? 1 : 0; if (m) { if (L.deadT < 0.5) L.lastDead = i; L.deadT = 1.3; } }, spark = Sim.spark(b);
  SEQ.forEach((o, i) => {
    const x = (before + 720 - o) % 720, y = (L.angle + 720 - o) % 720, hit = y < x; if (fired) { if (fired[i] != null) mark(i, fired[i]); }
    else if (hit && L.run) { const m = Math.random() < L.miss; mark(i, m); if (on && slow) thump(L, m); }
    else if (hit && L.rpm > 20) { if (on) burst(95, 0.11, 1.5, 1.2), cranking && burst(430, 0.09, 0.5, 3); if (cranking) { L.lamps[i] = Math.min(1, spark[i]) * 0.8; L.sp[i] = spark[i]; } }
    L.lamps[i] *= Math.exp(-turn / 110); L.dead[i] *= Math.exp(-turn / 620);
  });
  L.deadT = L.dead[L.lastDead] > 0.2 ? Math.max(L.deadT, 0.1) : Math.max(0, L.deadT - real); popT -= real; if (on && L.run && !slow && popT < 0) { popT = 0.05; if (Math.random() < L.miss * 1.3) { pop(0.3); L.smoke.push({ x: 0, y: 0, r: 7, life: 1, fire: 1 }); } if (L.knock > 0.7 && Math.random() < 0.7) ping(); if (p.rodLoad > 1 && L.load > 0.6) burst(110, 0.08, 0.5, 3); }
  const psi = p.psi; if (on && lastBoost > 4 && L.want < 0.2 && L.thr < 0.5) { hiss(); lastBoost = 0; } lastBoost = L.want > 0.3 ? psi : Math.max(0, lastBoost - real * 9);
  if (on) { hear(L.rpm, L.load, psi, L.run && !L.blown, k); smoke(dt, L.load, L.p.lift > 1 && L.load > 0.6 || S.wear > 60 || cold > 0.3, !L.run); }
}
function endRun(whole) { rev = null; live.want = 0; live.coast = true; if (live.loaded && trace) { if (whole) trace.max = 1e5; if (trace.rec) trace.rec.done = true; } stageOpts(); }
let smk = 0;
function smoke(dt, load, oil, off) { const L = live; smk += off ? 0 : dt * (3 + load * 16 + (oil ? 10 : 0)); while (smk > 1) { smk--; L.smoke.push({ x: 0, y: 0, r: 5 + load * 5, life: 1, oil }); } L.smoke.forEach(s => { s.x += (10 + load * 26) * dt; s.y += (s.fire ? 60 : 20) * dt; s.r += 16 * dt; s.life -= dt * (s.fire ? 5 : 1.5); }); L.smoke = L.smoke.filter(s => s.life > 0).slice(-60); }

// One line under the engine that says what the key and engine are doing.
function keyLine() {
  const L = live, deg = `${String(Math.round(L.T)).replace('-', '−')}°C`; if (L.blown || demo) return '';
  if (play) { const r = recOf(shown()); return r ? `Replay, ${play.t.toFixed(2)} of ${r.f.at(-1).t.toFixed(2)} seconds` : ''; }
  if (L.cranking) return `Cranking at ${Math.round(L.rpm / 10) * 10} rpm${L.nofuel ? ', fuel off' : ''}`;
  if (L.coldHit) return 'Cold oil. Revving it hard now adds wear.'; if (rev) return 'Running at full speed'; if (L.note) return L.note;
  if (L.run && L.T < 70) return `Warming up, ${deg}. High idle until it is ready.`; if (!L.run && L.key === 1) return 'Ignition on. Hold Start.';
  if (hold != null) return 'Drag the graph to change the rpm'; if (recOf(shown()) && !menu) return 'Run recorded. Drag the graph to look back.';
  return L.run ? '' : L.T < 50 ? `Engine off and cold, ${deg}` : 'Engine off';
}
let keyWas = '';
function keyUi() {
  const L = live, t = keyLine(), n = L.cranking && !L.auto ? 2 : L.run || L.key || L.auto ? 1 : 0, s = [t, n, L.run, hold != null, L.loaded, !!play].join(); if (s === keyWas) return; keyWas = s;
  $('kst').textContent = t; $('kst').hidden = !t; for (let i = 0; i < 3; i++) $('k' + i).setAttribute('aria-pressed', i === n); $('k2').classList.toggle('lit', L.run); $('holdb').setAttribute('aria-pressed', hold != null); $('freeb').setAttribute('aria-pressed', !L.loaded);
}
