// Physics model. No drawing or page code in here, so it can move to Godot later.
// Units are SI unless a name says otherwise. Every screen reads from these functions.
if (typeof module !== 'undefined') { globalThis.PARTS = require('./parts.js'); globalThis.RIVAL_LIST = require('./rivals.js'); }
const Sim = (() => {
  const DISP = 2.389e-3, PSI = 6.895, HUBS = 0.955, G = 9.81;

  const TUNE = {
    boost: 7, afr: 12.8, timing: 0, limit: 6500,
    g1: 3.32, g2: 1.90, g3: 1.31, g4: 1.0, g5: 0.76, fd: 4.08,
    sF: 22, sR: 24, bF: 12, bR: 6, hF: 0, hR: 0, dF: 30, dR: 30,
    cF: -0.5, cR: -0.7, tF: 0, tR: 0.1, caster: 5, pF: 32, pR: 32,
    tM: 0, tH: 0, cg: 0, launch: 3200
  };
  const stock = () => ({ parts: Object.fromEntries(Object.keys(PARTS).map(k => [k, 0])), tune: { ...TUNE } });
  const get = (b, k) => PARTS[k].opts[b.parts[k]] || PARTS[k].opts[0];
  const clamp = (x, a, b) => Math.max(a, Math.min(b, x));

  // Share of crank power that reaches the road. Each part keeps its own share; HUBS is wheel bearings and tires.
  function drive(b) {
    const parts = ['gearbox', 'shaft', 'diff', 'axles'].map(k => [k, get(b, k).eff]); parts.push(['hubs', HUBS]);
    return { eff: parts.reduce((a, p) => a * p[1], 1), parts };
  }

  // What the fitted parts allow for each setting. The sliders and the physics both use this.
  function limits(b) {
    const e = get(b, 'ecu'), w = get(b, 'wastegate'), g = get(b, 'gearbox'), d = get(b, 'dampers').lim, i = get(b, 'induction'), br = get(b, 'bars'), ar = get(b, 'arms'), fix = k => [TUNE[k], TUNE[k]], z = e.zones ? 6 : 0;
    const L = { boost: i.sup ? [4, 13] : w.max > 7 ? [4, w.max] : [7, 7], limit: e.ign ? [5500, Math.min(e.rpm, 9800)] : fix('limit'), timing: [-e.ign, e.ign], afr: e.afr, tM: [-z, z], tH: [-z, z], cg: get(b, 'camgears').adj ? [-10, 10] : [0, 0], launch: e.zones ? [2200, 6500] : [3200, 3200] };
    if (!g.fd) L.fd = [TUNE.fd, TUNE.fd]; if (!g.all) for (const k of ['g1', 'g2', 'g3', 'g4', 'g5']) L[k] = [TUNE[k], TUNE[k]];
    if (d) { for (const k of ['sF', 'sR', 'hF', 'hR']) L[k] = [d[k], d[k]]; L.dF = L.dR = d.d; }
    if (!br.f) L.bF = fix('bF'); if (!br.r) L.bR = fix('bR'); if (!ar.cas) L.caster = fix('caster'); if (ar.cam) L.cF = L.cR = ar.cam; else { L.cF = fix('cF'); L.cR = fix('cR'); }
    return L;
  }
  const effective = b => { const t = { ...b.tune }, L = limits(b); for (const k in L) t[k] = clamp(t[k], L[k][0], L[k][1]); return t; };
  // Fit a part. A setting it unlocks starts from where the old part held it, unless it was already tuned.
  function swap(b, k, i) {
    const A = limits(b), was = effective(b); b.parts[k] = i; const Z = limits(b);
    for (const q in A) if (A[q][0] === A[q][1] && !(Z[q] && Z[q][0] === Z[q][1]) && b.tune[q] === TUNE[q]) b.tune[q] = was[q];
    return b;
  }
  const zone = (t, rpm) => t.timing + (rpm < 4500 ? t.tM * clamp((rpm - 2800) / 1700, 0, 1) : t.tM + (t.tH - t.tM) * clamp((rpm - 4500) / 2000, 0, 1));

  // One operating point at full throttle. spool: 0..1 share of the boost available. temp: coolant in C.
  function point(b, rpm, spool = null, temp = 90, nos = 0, tuned) {
    const P = k => get(b, k), t = tuned || effective(b), crank = P('crank'), V = DISP * crank.d, ign = zone(t, rpm), tb = P('induction'), cam = P('cams'), fuel = P('fuel');
    const boosted = tb.turbo || tb.sup, x = (rpm - cam.pk - (P('manifold').pk || 0) - (P('head').pk || 0) + t.cg * 55) / cam.w;
    let ve = (0.87 + cam.vm + P('head').vm + (tb.vm || 0) + (P('manifold').vm || 0) + (P('exman').vm || 0) + (boosted ? cam.boostVm || 0 : 0) + (tb.turbo ? 0.03 : 0) - Math.abs(t.cg) * 0.0012) * (1 - (x < 0 ? 0.32 : 0.42) * x * x);
    ve = Math.max(0.2, ve - (P('exhaust').low && !tb.turbo && rpm < 4000 ? P('exhaust').low : 0));
    const floatAt = P('springs').flo - (boosted ? t.boost * 12 : 0);
    const flo = Math.max(0, rpm - floatAt) / 700;
    ve *= Math.max(0.25, 1 - flo * 0.9);

    let psi = 0;
    if (tb.turbo) {
      const at = tb.spool - (crank.d - 1) * 1500 + (P('exhaust').spool || 0) + (P('exman').spool || 0) + (P('wastegate').spool || 0) + (P('intercooler').lag || 0) * 700 + (P('pistons').cr < 9 ? 80 : 0);
      psi = t.boost / (1 + Math.exp(-(rpm - at) / 260));
      if (spool !== null) psi *= spool;
    }
    if (tb.sup) psi = t.boost * clamp(rpm / Math.max(6500, t.limit), 0, 1);
    const flow = (ve, dens) => V * ve * dens * 1.184 * rpm / 120 * 1000; // g/s
    const charge = p => {
      const pr = 1 + p * PSI / 101.3, hot = 298 * (1 + (Math.pow(pr, 0.283) - 1) / 0.72);
      const T = hot - (hot - 303) * (p > 0.1 ? Math.max(0.3, P('intercooler').eff) : 0);
      return { T: Math.max(298, T), dens: pr * 298 / Math.max(298, T) };
    };
    let c = charge(psi), air = flow(ve, c.dens), choke = false;
    if (boosted && air > tb.cap) { choke = true; psi *= Math.max(0.25, 1 - (air / tb.cap - 1) * 1.6); c = charge(psi); air = Math.min(flow(ve, c.dens), tb.cap * 1.06); }
    const ex = 1 / (1 + 0.25 * Math.pow(air / P('exhaust').cap, 2)) / (1 + 0.12 * Math.pow(air / P('throttle').cap, 2)) * 1.02; air *= ex;

    // Fuel: 90% duty is the ceiling. Past it the mixture leans out.
    const want = t.afr / 14.7, inj = P('injectors').cc * 4 / 60 * fuel.rho * 0.9, supply = Math.min(inj, P('pump').gs);
    const need = air / (want * fuel.st), duty = Math.min(100, need / inj * 90), pumpPct = need / P('pump').gs * 100;
    const lam = need > supply ? air / (supply * fuel.st) : want;

    const density = ve * c.dens * ex;
    let knock = Math.max(0, -(fuel.oct - 2.2 * (P('pistons').cr - 9.5) - 0.9 * psi - Math.max(0, c.T - 320) * 0.12
      + 28 * (0.87 - lam) - ign - nos / 30 - Math.max(0, temp - 102) * 0.3 + (rpm - 4000) / 1800));
    const heard = knock; if (P('ecu').kc) knock = Math.max(0, knock * 0.2 - 0.3);
    const spark = density * (1 + rpm / 9000 * 0.45) + nos / 500 + Math.max(0, lam - 0.98) * 5 + Math.max(0, 0.78 - lam) * 4;
    const miss = clamp((spark - P('ignition').kv) * 0.4 + Math.max(0, lam - 1.12) * 1.5, 0, 0.6);

    const mbt = 5 - 0.12 * psi, dt = mbt - ign + (heard - knock);
    const mix = 1 - 2.6 * Math.pow(lam - 0.87, 2) - Math.max(0, lam - 1.05) * 1.2;
    const eta = 0.455 * (1 + 0.03 * (P('pistons').cr - 9.5)) * (1 - 0.0011 * dt * dt) * Math.max(0.2, mix) * (1 + (fuel.pow || 0));
    const fmep = (0.95 + (P('springs').fr || 0) + 0.5 * Math.pow(rpm / 6000, 2)) * 1e5;
    const drag = fmep * V / (4 * Math.PI) + (tb.sup ? psi * 1.9 : 0);
    const pot = air / 1000 / (rpm / 120) * 2.9e6 * eta / (4 * Math.PI);
    const tq = pot * (1 - miss) * (1 - Math.min(0.25, knock * 0.02)) * (1 - Math.max(0, temp - 108) * 0.01) - drag + nos * 7120.9 / rpm * (1 - miss);

    const rodLoad = Math.max(tq / P('rods').tq, Math.pow(rpm / P('rods').rpm, 2) * 0.98, tq / P('pistons').tq, tq / crank.tq, Math.pow(rpm / crank.rpm, 2) * 0.98);
    const lift = boosted ? psi / P('gasket').psi : 0;
    // Damage per second at full load. 100 is a blown engine.
    const harm = Math.max(0, knock - 0.8) * 1.5 * (P('pistons').brittle || 1) + Math.max(0, rodLoad - 1) * 45
      + Math.max(0, lift - 1) * 40 + (psi > 3 ? Math.max(0, lam - 0.95) * 60 : 0) + Math.max(0, temp - 115) * 0.8 + flo * 6;
    return { pumpPct, heard, weak: tq / crank.tq >= rodLoad - 1e-6 || Math.pow(rpm / crank.rpm, 2) * 0.98 >= rodLoad - 1e-6 ? 'crank' : tq / P('pistons').tq >= rodLoad - 1e-6 ? 'pistons' : 'rods', rpm, tq, hp: tq * rpm / 7120.9, psi, lam, afr: lam * 14.7, knock, miss, duty, air, T: c.T, flo, rodLoad, lift, harm, choke, drag };
  }

  function curve(b, spool = null, temp = 90, nos = 0) {
    const out = [], t = effective(b);
    for (let r = 1000; r <= t.limit; r += 100) out.push(point(b, r, spool, temp, nos, t));
    return out;
  }
  // Wheel figures, with clutch slip, as a chassis dyno would read them.
  function pull(b, temp = 90) {
    const cap = get(b, 'clutch').cap, LOSS = drive(b).eff;
    const pts = curve(b, null, temp).filter(p => p.rpm >= 1800).map(p => {
      const tq = Math.min(p.tq, cap) * LOSS;
      return { ...p, wtq: tq, whp: tq * p.rpm / 7120.9, slip: p.tq > cap };
    });
    const hp = pts.reduce((a, p) => p.whp > a.whp ? p : a), tq = pts.reduce((a, p) => p.wtq > a.wtq ? p : a);
    return { pts, hp, tq };
  }

  // Turning the key. T: engine temperature in C. Gives cranking speed, seconds until it catches, extra idle speed and how rough it is at first.
  function startup(b, T) {
    const cold = clamp((75 - T) / 85, 0, 1), P = k => get(b, k), e85 = P('fuel').st < 12, kv = P('ignition').kv;
    const rpm = (250 - 130 * Math.pow(cold, 1.5)) * (1 - ((P('pistons').cr || 9.5) - 9.5) * 0.04);
    const secs = (0.6 + 0.4 * cold + 1.6 * Math.max(0, (5 - T) / 15) + (e85 ? 4 * Math.max(0, (15 - T) / 25) : 0)) * (kv < 1 ? 1.3 : 1) * (b.parts.cams === 3 ? 1.25 : 1);
    return { rpm, secs, idle: 650 * Math.pow(cold, 1.2), rough: 0.14 + (kv < 1 ? 0.1 : 0) + (e85 ? 0.12 : 0) };
  }
  // Spark seen at each plug while cranking. 1 or more is a strong blue spark.
  const spark = b => { const kv = get(b, 'ignition').kv; return kv < 1 ? [0.85, 0.5, 0.75, 0.6] : [kv, kv, kv, kv]; };

  const mass = b => 1245 + 75 + Object.keys(PARTS).reduce((a, k) => a + (get(b, k).kg || 0), 0) + (get(b, 'induction').turbo ? 18 : 0);
  // Steady cornering: load transfer, roll, camber on the road and what each axle can hold.
  function chassis(b, share = 1) {
    const t = effective(b), m = mass(b), tire = get(b, 'tires'), L = 2.475, W = 1.47, wf = 0.55;
    const kF = t.sF * 0.92, kR = t.sR * 0.64, mF = m * wf, mR = m - mF;
    const cg = 0.50 + (get(b, 'oiling').cg || 0) + (t.hF + t.hR) / 2000, rcF = 0.07 + t.hF * 0.0019, rcR = 0.11 + t.hR * 0.0013;
    const RF = 0.5 * (kF + t.bF) * 1000 * W * W, RR = 0.5 * (kR + t.bR) * 1000 * W * W, rc = rcF * wf + rcR * (1 - wf);
    const freq = (k, mm) => Math.sqrt(k * 1000 / (mm / 2)) / (2 * Math.PI), fF = freq(kF, mF), fR = freq(kR, mR);
    const press = p => 1 - 0.0016 * (p - 32) ** 2;
    const bonus = (get(b, 'dampers').rough || 1) * (get(b, 'weight').stiff || 1), rough = (f, z, h) => bonus * (1 - 0.05 * Math.pow((z / 100 - 0.68) / 0.4, 2)) * (1 - 0.03 * Math.max(0, f - 2.4) ** 2) * (h < -45 && f < 2 ? 0.95 : 1);
    const at = ay => {
      const roll = m * ay * G * (cg - rc) / (RF + RR) * 57.3, M = m * ay * G * (cg - rc);
      const axle = (Mx, share, mm, rcx, cam, gain, extra, toe, p, f, z, h) => {
        const dW = Math.min((M * share + mm * ay * G * rcx) / W, mm * G / 2), W0 = mm * G / 2;
        const out = W0 + dW, inn = W0 - dW, road = cam + roll * (1 - gain) - extra;
        const mu = w => tire.mu * 1.12 * (1 - 0.13 * (w / 3140 ));
        const base = (1 - 0.006 * (road - tire.opt) ** 2) * press(p) * rough(f, z, h) * (1 - 0.12 * Math.max(0, Math.abs(toe) - 0.1));
        return { out, inn, road, cap: (out * mu(out) + inn * mu(inn)) * Math.max(0.5, base) / (mm * G) };
      };
      return { roll, F: axle(0, RF / (RF + RR), mF, rcF, t.cF, 0.32, t.caster * 0.14, t.tF, t.pF, fF, t.dF, t.hF),
        R: axle(0, RR / (RF + RR), mR, rcR, t.cR, 0.55, 0, t.tR, t.pR, fR, t.dR, t.hR) };
    };
    let ay = 0.85, s;
    for (let i = 0; i < 25; i++) { s = at(ay); ay += (Math.min(s.F.cap, s.R.cap) - ay) * 0.5; }
    s = at(ay);
    const bal = s.F.cap / s.R.cap - 1 - (get(b, 'diff').bal || 0) - Math.max(0, t.tR) * 0.03 + Math.max(0, -t.tF) * 0.03;
    const lat = (ay * 0.65 + (s.F.cap * wf + s.R.cap * (1 - wf)) * 0.35) * (1 - Math.min(0.06, Math.abs(bal) * 0.35)), show = share === 1 ? s : at(ay * share);
    const long = tire.mu * (tire.lng || 1) * press(t.pR) * (1 - 0.012 * Math.max(0, -t.cR - 1) ** 1.5) * (1 + clamp((1.9 - fR) * 0.025, -0.05, 0.02));
    return { lat, bal, long, fF, fR, cg, rcF, rcR, m, roll: show.roll, F: show.F, R: show.R, ay: ay * share, lltd: RF / (RF + RR), t, wf, L, W, opt: tire.opt };
  }

  // Tracks are sampled every 2 m as x, y and curvature.
  function makeTrack(pts, closed, scale, bends) {
    const n = pts.length, raw = [];
    for (let i = 0; i < (closed ? n : n - 1); i++) {
      const p = j => closed ? pts[(j + n) % n] : pts[clamp(j, 0, n - 1)], [a, q, c, d] = [p(i - 1), p(i), p(i + 1), p(i + 2)];
      for (let u = 0; u < 1; u += 0.01) raw.push([0, 1].map(k => scale * 0.5 * (2 * q[k] + (c[k] - a[k]) * u + (2 * a[k] - 5 * q[k] + 4 * c[k] - d[k]) * u * u + (3 * q[k] - a[k] - 3 * c[k] + d[k]) * u ** 3)));
    }
    raw.push(closed ? raw[0] : pts[n - 1].map(v => v * scale));
    const xy = [raw[0]]; let left = 2;
    for (let i = 1; i < raw.length; i++) {
      let [x0, y0] = raw[i - 1]; const [x1, y1] = raw[i]; let d = Math.hypot(x1 - x0, y1 - y0);
      while (d >= left) { const f = left / d; x0 += (x1 - x0) * f; y0 += (y1 - y0) * f; xy.push([x0, y0]); d -= left; left = 2; }
      left -= d;
    }
    const N = xy.length, at = i => closed ? xy[(i + N) % N] : xy[clamp(i, 0, N - 1)];
    let k = xy.map((_, i) => { const a = at(i - 4), c = at(i), d = at(i + 4), u = Math.atan2(c[1] - a[1], c[0] - a[0]), v = Math.atan2(d[1] - c[1], d[0] - c[0]); let w = v - u; w = Math.atan2(Math.sin(w), Math.cos(w)); return w / 8; });
    if (!closed && !bends) k = k.map(() => 0);
    for (let r = 0; r < 3; r++) k = k.map((_, i) => { let s = 0; for (let j = -3; j <= 3; j++) s += closed ? k[(i + j + N) % N] : k[clamp(i + j, 0, N - 1)]; return s / 7; });
    return { xy, k, N, len: (N - 1) * 2, closed, map: closed || !!bends };
  }
  const TRACKS = {
    strip: { name: 'Quarter mile', sub: 'Old airport service road', ...makeTrack([[0, 0], [402.4, 0]], false, 1) },
    harbor: { name: 'Harbor loop', sub: 'One lap, standing start', ...makeTrack([[10, 62], [30, 63], [52, 62], [74, 62], [88, 57], [91, 45], [83, 36], [71, 38], [62, 45], [53, 40], [54, 28], [66, 20], [74, 10], [64, 2], [46, 4], [34, 12], [33, 26], [29, 37], [18, 38], [8, 32], [0, 38], [0, 53]], true, 6.2) },
    half: { name: 'Half mile', sub: 'Closed section of the bypass', ...makeTrack([[0, 0], [804.7, 0]], false, 1) },
    canyon: { name: 'Canyon run', sub: 'One way, and watch the drop', ...makeTrack([[0, 60], [14, 58], [24, 49], [21, 38], [30, 29], [43, 33], [48, 45], [59, 51], [70, 44], [68, 32], [76, 22], [89, 24], [95, 36], [108, 40], [118, 30], [113, 17], [122, 6], [138, 6], [156, 10]], false, 6.6, true) },
    ring: { name: 'Industrial ring', sub: 'Long straights between the warehouses', ...makeTrack([[10, 60], [35, 60], [62, 60], [90, 60], [104, 54], [106, 42], [98, 32], [84, 29], [74, 21], [82, 10], [76, 2], [60, 0], [38, 0], [16, 0], [3, 6], [0, 20], [1, 36], [0, 50]], true, 7.6) }
  };

  // Everything about a car that does not change while it is racing.
  function prepare(b, trackId, driver = 0.96, flags = {}) {
    const tr = TRACKS[trackId], ch = chassis(b), t = effective(b), br = get(b, 'brakes'), df = (get(b, 'aero').df || 0) * 0.6 / (ch.m * G), nos = get(b, 'nitrous').nos || 0;
    const lat = ch.lat * G, stop = Math.min(br.g, ch.long * 0.98) * G;
    const lim = tr.k.map(k => Math.min(95, Math.sqrt(lat / Math.max(Math.abs(k) - lat * df, 1e-4))));
    for (let pass = 0; pass < 2; pass++) for (let i = tr.N - 1; i >= 0; i--) {
      const j = i + 1; if (j >= tr.N && !tr.closed) continue;
      const vn = lim[j % tr.N], use = Math.min(1, vn * vn * Math.abs(tr.k[i]) / (lat * (1 + df * vn * vn)));
      lim[i] = Math.min(lim[i], Math.sqrt(vn * vn + 4 * stop * Math.sqrt(1 - use * use)));
    }
    const hot = curve(b, 1), cold = curve(b, 0), juice = nos ? curve(b, 1, 90, nos) : null, fly = get(b, 'flywheel'), gbx = get(b, 'gearbox'), gears = [t.g1, t.g2, t.g3, t.g4, t.g5].map(g => g * t.fd);
    return { juice, nosSecs: get(b, 'nitrous').secs || 0, df, cd: 0.66 + (get(b, 'aero').cd || 0) * 2 + (get(b, 'cooling').cd || 0) * 2, rot: 1 + (fly.j || 0) * 8 + (get(b, 'crank').j || 0) * 4 + ((get(b, 'rods').j || 0) + (get(b, 'shaft').j || 0) + (get(b, 'axles').j || 0)) * 4, eff: drive(b).eff, scap: get(b, 'shaft').cap, sfd: t.fd, acap: get(b, 'axles').cap, bog: fly.bog || 0, launch: t.launch, oil: get(b, 'oiling').g, gcap: gbx.cap, b, tr, ch, lim, hot, cold, gears, driver, flags, m: ch.m, limit: t.limit, tau: get(b, 'induction').tau || 0.01, turbo: !!get(b, 'induction').turbo,
      cap: get(b, 'clutch').cap, shift: get(b, 'clutch').sh * gbx.sh * (fly.sh || 1), lsd: get(b, 'diff').lsd, cool: get(b, 'cooling').cool, fade: br.fade, R: 0.305, lat };
  }
  const start = c => ({ nos: c ? c.nosSecs : 0, nosOn: false, starve: 0, crunch: 0, axle: 0, shaft: 0, s: 0, v: 0, g: 0, spool: c ? clamp(0.1 + (c.launch - 2200) / 5000, 0.1, 0.85) : 0.25, T: 90, wait: 0, t: 0, rpm: 3500, harm: 0, spin: 0, slip: 0, lim: 0, shifts: 0, brakeHeat: 0, thr: 1, brk: 0, done: false, minT: 90 });
  const read = (tab, rpm, key) => { const x = clamp((rpm - 1000) / 100, 0, tab.length - 1.001), i = Math.floor(x), f = x - i; return tab[i][key] * (1 - f) + tab[i + 1][key] * f; };

  // mode: 1 push, 0 steady, -1 save. Used live by the race screen and headless by the telemetry report.
  function step(c, s, dt, mode = 0) {
    if (s.done) return s;
    const i = clamp(Math.floor(s.s / 2), 0, c.tr.N - 1), use = c.driver + (mode > 0 ? 0.03 : mode < 0 ? -0.05 : 0);
    const fade = 1 - Math.min(0.12, s.brakeHeat * 0.0009 * c.fade);
    const target = c.lim[i] * Math.sqrt(use) * (c.tr.map ? fade : 1), W = c.R;
    const rpmAt = g => s.v / W * c.gears[g] * 9.549;
    const redline = c.limit - (mode < 0 ? 700 : 60);
    s.wait = Math.max(0, s.wait - dt);
    if (c.man) { if (rpmAt(s.g) >= c.limit && s.v > 1) { s.lim += dt; s.harm += dt * 1.5; } }
    else if (!s.wait && s.g < 4 && rpmAt(s.g) > redline) { s.g++; s.wait = c.shift; s.shifts++; }
    else if (!s.wait && s.g > 0 && rpmAt(s.g - 1) < redline * 0.8) s.g--;
    if (!c.man && s.g === 4 && rpmAt(4) >= c.limit) s.lim += dt;
    const rpm = Math.min(c.limit, Math.max(rpmAt(s.g), s.g === 0 ? Math.min(c.man ? s.hold : c.launch, c.limit - 200) : 1100)); s.rpm = rpm;
    const over = s.v - target; s.brk = over > 0.4 ? 1 : 0; s.thr = s.brk ? 0 : over > -0.3 ? 0.35 : 1;
    if (s.wait) s.thr = 0;
    const goal = s.thr > 0.5 ? 1 : 0.15; s.spool += (goal - s.spool) * Math.min(1, dt / c.tau);
    const sp = c.flags.noLag ? 1 : s.spool, hot = 1 - (c.flags.noHeat ? 0 : Math.max(0, s.T - 105) * 0.012);
    let tq = (read(c.cold, rpm, 'tq') * (1 - sp) + read(c.hot, rpm, 'tq') * sp) * hot;
    if (c.flags.noMiss) tq /= 1 - Math.min(0.6, read(c.hot, rpm, 'miss')) || 1;
    const nosNow = s.nosOn && s.nos > 0 && s.thr > 0.5 && c.juice; if (nosNow) { s.nos -= dt; tq = read(c.juice, rpm, 'tq') * hot; }
    if (s.g === 0 && s.v < 9) tq *= 1 - c.bog * clamp((4800 - c.launch) / 1600, 0, 1) * 4;
    if (tq > c.gcap && s.thr > 0.5) { s.crunch += dt; s.harm += (tq / c.gcap - 1) * 9 * dt; }
    const slipping = tq > c.cap && !c.flags.noSlip; if (slipping && s.thr > 0.5) { s.slip += dt; tq = c.cap * 0.97; }
    if ((c.man || s.g === 4) && rpmAt(s.g) >= c.limit) tq = 0;
    let F = tq * c.eff * c.gears[s.g] / W * s.thr;
    if (c.man && s.g === 0 && s.v < 11) F *= s.bog;
    const pull = s.v * s.v * Math.abs(c.tr.k[i]), latUse = Math.min(1, pull / (c.lat * (1 + c.df * s.v * s.v))), rearN = c.m * G * 0.45 + c.m * Math.max(0, s.a || 0) * c.ch.cg / c.ch.L;
    const grip = c.ch.long * rearN * c.lsd * Math.sqrt(1 - Math.min(0.95, latUse * latUse * 0.9)) * (c.man && s.g === 0 && s.v < 11 ? s.bite : 1);
    s.spinning = F > grip && !c.flags.noSpin; if (s.spinning) { s.spin += dt; F = grip * 0.93; }
    const ax = F * W / c.acap, sh = F * W / c.sfd / c.scap; if (ax > 1) { s.axle += dt; s.harm += (ax - 1) * 35 * dt; } if (sh > 1) { s.shaft += dt; s.harm += (sh - 1) * 35 * dt; }
    if (pull / G > c.oil) { s.starve += dt; s.harm += (pull / G / c.oil - 1) * 22 * dt + dt * 0.4; }
    const dragF = 0.5 * 1.2 * c.cd * s.v * s.v + 0.014 * c.m * G;
    let a = (F - dragF) / (c.m * (1.02 + 0.0016 * c.rot * c.gears[s.g] ** 2));
    if (s.brk) { a = -Math.min(over / dt, c.ch.long * G * 1.05); s.brakeHeat += -a * s.v * dt * 0.06; }
    else s.brakeHeat = Math.max(0, s.brakeHeat - dt * 1.5);
    s.a = a; s.v = Math.max(0, s.v + a * dt); s.s += s.v * dt; s.t += dt;
    const kw = Math.max(0, tq * rpm / 9549) * s.thr * (mode > 0 ? 1.12 : mode < 0 ? 0.85 : 1);
    s.T += (kw * 0.0062 - c.cool * (s.T - 78) * 0.012 * (0.55 + s.v / 60)) * dt; s.T = Math.max(82, s.T);
    if (s.thr > 0.5) s.harm += read(nosNow ? c.juice : c.hot, rpm, 'harm') * (nosNow ? 1 : sp) * dt * 0.55 + Math.max(0, s.T - 115) * 0.5 * dt;
    if (s.s >= c.tr.len) { s.done = true; s.t -= (s.s - c.tr.len) / Math.max(1, s.v); }
    return s;
  }
  function run(b, trackId, driver, flags, trace) {
    const c = prepare(b, trackId, driver, flags), s = start(c); let n = 0;
    while (!s.done && s.t < 240) { s.nosOn = s.v > 14 && s.g > 0; step(c, s, 0.02); if (trace && n++ % 5 === 0) trace.push([s.s, s.v, s.rpm]); }
    return s;
  }
  /* Drag racing by hand. The same physics as step(), but the driver launches, shifts and uses nitrous. */
  const force = (c, rpm, g) => read(c.hot, rpm, 'tq') * c.eff * c.gears[g] / c.R;
  function dragCar(b, trackId) {
    const c = prepare(b, trackId); c.man = true; const grip = c.ch.long * c.m * G * 0.52 * c.lsd;
    // Best launch: just enough to reach the limit of grip, or peak torque if the car never gets there.
    const spoolAt = r => c.turbo ? clamp(0.1 + (r - 2200) / 5000, 0.1, 0.85) : 1, pushAt = r => (read(c.cold, r, 'tq') * (1 - spoolAt(r)) + read(c.hot, r, 'tq') * spoolAt(r)) * c.eff * c.gears[0] / c.R;
    let best = 2800, top = 0; for (let r = 2800; r <= c.limit - 700; r += 50) { const f = Math.min(pushAt(r), c.cap * c.eff * c.gears[0] / c.R); if (f > top + 1) { top = f; best = r; } if (f >= grip * 1.02) break; }
    c.spoolAt = spoolAt; c.ideal = best; c.lc = !!get(b, 'ecu').zones; c.win = [];
    for (let g = 0; g < 4; g++) {
      let at = c.limit - 60; for (let r = 3200; r < c.limit - 60; r += 50) if (force(c, r, g) <= force(c, Math.max(1000, r * c.gears[g + 1] / c.gears[g]), g + 1)) { at = r; break; }
      const rate = Math.min(force(c, at, g), grip) / c.m / c.R * c.gears[g] * 9.549, w = Math.max(220, rate * 0.17); c.win[g] = { at, lo: at - w, hi: Math.min(c.limit, at + w * 0.7) };
    }
    return c;
  }
  // Leave the line at this rpm. Returns how it went.
  function leave(c, s, rpm) {
    const d = rpm - c.ideal, far = Math.max(0, Math.abs(d) - 300); s.hold = clamp(rpm, 1100, c.limit - 200); if (c.turbo) s.spool = c.spoolAt(rpm);
    s.bog = d < 0 ? 1 - Math.min(0.4, far / 3200) : 1; s.bite = d > 0 ? 1 - Math.min(0.32, far / 5000) : d > -300 ? 1.04 : 1; if (d > 0 && s.bite < 1) s.bog = 1 - (1 - s.bite) * 0.5;
    return far === 0 ? 'perfect' : far < 450 ? 'good' : d < 0 ? 'bog' : 'spin';
  }
  function shiftUp(c, s) {
    if (s.g >= 4 || s.wait || s.done) return null; const w = c.win[s.g], r = s.rpm, hit = s.lim > (s.limSeen || 0) + 0.02; s.limSeen = s.lim;
    const q = r >= w.lo && !hit ? 'perfect' : hit ? 'late' : r >= w.lo - (w.at - w.lo) * 1.6 ? 'good' : 'early';
    s.g++; s.shifts++; s.wait = c.shift * (q === 'perfect' ? 0.65 : q === 'late' ? 1.15 : 1); return q;
  }
  // A pass driven by rule: skill 1 is flawless, lower is sloppier. Used for the "best this car can do" figure.
  function pass(b, trackId, off = {}) {
    const c = dragCar(b, trackId), s = start(c); leave(c, s, c.ideal + (off.launch || 0));
    while (!s.done && s.t < 60) { s.nosOn = s.g > 0; if (s.g < 4 && s.rpm >= Math.min(c.win[s.g].at + (off.shift || 0), c.limit)) { if (!(off.late > 0) || (s.lag = (s.lag || 0) + 0.01) > off.late) { shiftUp(c, s); s.lag = 0; } } step(c, s, 0.01); }
    return s;
  }
  const DRAG = ['strip', 'half'], react = drv => 0.16 + (1 - drv) * 3.2;
  // How a race should go if you drive it cleanly. gap is in seconds, positive means you are ahead.
  function odds(b, r) {
    const drag = DRAG.includes(r.track), you = run(b, r.track, 0.96).t + (drag ? 0.25 : 0), them = run(r.b, r.track, r.drv).t + (drag ? react(r.drv) : 0), gap = them - you, pct = gap / them * 100;
    return { gap, pct, them, you, level: pct < -4 ? 0 : pct < -0.9 ? 1 : pct < 0.9 ? 2 : pct < 5 ? 3 : 4 };
  }
  // Rematches pay by how hard they are: half the purse for a close one, much less for a walkover.
  const rematch = pct => clamp(0.5 - Math.max(0, pct - 2) * 0.035, 0.15, 0.5);
  // Re-runs the same race with one problem removed at a time, so each figure is a real difference.
  function report(b, trackId, driver) {
    const base = run(b, trackId, driver).t;
    return [['noSpin', 'Wheelspin'], ['noLag', 'Turbo lag'], ['noSlip', 'Clutch slip'], ['noHeat', 'Heat soak'], ['noMiss', 'Misfires']]
      .map(([f, n]) => ({ id: f, n, dt: base - run(b, trackId, driver, { [f]: 1 }).t })).filter(x => x.dt > 0.03).sort((a, z) => z.dt - a.dt);
  }

  const build = (parts, tune) => { const b = stock(); Object.assign(b.parts, parts); Object.assign(b.tune, tune); return b; };
  const bestBuild = (parts, tune) => build(parts, tune);
  const PRESETS = [
    { id: 'stock', n: 'As found', d: 'Tired, honest and slow', b: stock() },
    { id: 'na', n: 'High-revving NA', d: 'Compression, cams and corners', b: build({ pistons: 2, rods: 1, crank: 1, cams: 2, camgears: 1, springs: 3, head: 1, induction: 5, manifold: 1, throttle: 1, exman: 2, exhaust: 1, injectors: 1, pump: 1, fuel: 1, ignition: 1, ecu: 2, cooling: 1, oiling: 1, clutch: 1, flywheel: 1, gearbox: 2, diff: 1, tires: 1, dampers: 1, bars: 2, arms: 2, brakes: 1, weight: 1 },
      { limit: 7800, timing: 3, fd: 4.6, sF: 60, sR: 65, bF: 20, bR: 22, hF: -25, hR: -25, dF: 68, dR: 68, cF: -3, cR: -1.8, caster: 6.5, launch: 4200 }) },
    { id: 'street', n: 'Street turbo', d: 'A sensible first boost build', b: build({ pistons: 1, rods: 1, cams: 1, springs: 1, gasket: 1, induction: 3, wastegate: 1, intercooler: 1, exhaust: 2, exman: 1, throttle: 1, injectors: 3, pump: 1, fuel: 1, ignition: 1, ecu: 1, cooling: 1, clutch: 1, gearbox: 1, diff: 1, tires: 1, dampers: 1, bars: 2, arms: 2, brakes: 2 },
      { boost: 12, afr: 11.8, timing: 0, limit: 7100, fd: 3.7, sF: 50, sR: 55, bF: 20, bR: 22, hF: -25, hR: -20, dF: 65, dR: 65, cF: -2.6, cR: -1.6, caster: 6 }) },
    { id: 'big', n: 'Big money', d: 'The best of everything on E85', b: build({ pistons: 4, rods: 2, crank: 3, cams: 4, camgears: 1, springs: 2, head: 2, gasket: 2, oiling: 2, induction: 8, wastegate: 2, manifold: 3, throttle: 2, intercooler: 3, exman: 2, exhaust: 3, injectors: 4, pump: 3, fuel: 2, ignition: 2, ecu: 3, cooling: 3, clutch: 3, flywheel: 1, gearbox: 3, shaft: 2, axles: 3, diff: 3, tires: 4, dampers: 3, bars: 3, arms: 3, brakes: 3, weight: 3, aero: 2 },
      { boost: 28, afr: 11.8, timing: 0, limit: 8400, fd: 3.2, sF: 85, sR: 95, bF: 22, bR: 26, hF: -30, hR: -28, dF: 68, dR: 68, cF: -3.4, cR: -2.3, caster: 7, launch: 5000 }) },
    { id: 'bomb', n: 'Ticking bomb', d: 'Every mistake at once. Try it.', b: build({ cams: 1, induction: 3, wastegate: 1, exhaust: 1, ecu: 1 }, { boost: 15, afr: 13.5, timing: 5, limit: 7000 }) }
  ];
  const mild = { ignition: 3, induction: 1, exhaust: 1 }, track = { sF: 50, sR: 55, bF: 20, bR: 22, hF: -25, hR: -20, dF: 65, dR: 65, cF: -2.6, cR: -1.6, caster: 6 };
  const RIVALS = RIVAL_LIST({ build, mild, track, PRESETS });
  return { startup, spark, PARTS, TUNE, TRACKS, PRESETS, RIVALS, drive, stock, build, get, point, curve, pull, chassis, effective, limits, swap, mass, prepare, start, step, dragCar, leave, shiftUp, pass, odds, rematch, react, DRAG, run, report, clamp };
})();
if (typeof module !== 'undefined') module.exports = Sim;
