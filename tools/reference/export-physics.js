// Runs the original game's physics and records the answers, so the Kotlin version can be compared with them.
// Usage: node tools/reference/export-physics.js
const fs = require('fs'), path = require('path');
const root = path.join(__dirname, '..', '..'), Sim = require(path.join(root, 'reference/html-game/game/sim.js'));
const out = path.join(root, 'sim/src/test/resources/physics-reference.json');
const { PARTS, TRACKS, PRESETS, RIVALS } = Sim, slots = Object.keys(PARTS);

// A fixed-seed generator, so the same builds come out every time.
let seed = 20270101;
const random = () => { seed = (seed * 1664525 + 1013904223) % 4294967296; return seed / 4294967296; };
const pick = list => list[Math.floor(random() * list.length)], between = (a, b) => a + random() * (b - a);
const RANGES = {
  boost: [2, 36], afr: [10, 15], timing: [-16, 16], limit: [5000, 10500], g1: [2.5, 4], g2: [1.5, 2.5], g3: [1.1, 1.7],
  g4: [0.8, 1.2], g5: [0.6, 0.9], fd: [2.8, 5.2], sF: [15, 120], sR: [15, 120], bF: [0, 40], bR: [0, 40], hF: [-60, 20],
  hR: [-60, 20], dF: [10, 100], dR: [10, 100], cF: [-6, 2], cR: [-6, 2], tF: [-0.5, 0.5], tR: [-0.5, 0.5], caster: [2, 9],
  pF: [22, 42], pR: [22, 42], tM: [-8, 8], tH: [-8, 8], cg: [-12, 12], launch: [2000, 7000],
};
const randomBuild = () => Sim.build(
  Object.fromEntries(slots.map(k => [k, random() < 0.35 ? 0 : Math.floor(random() * PARTS[k].opts.length)])),
  Object.fromEntries(Object.entries(RANGES).map(([k, r]) => [k, random() < 0.3 ? Sim.TUNE[k] : between(...r)])),
);

const POINT = ['pumpPct', 'heard', 'tq', 'hp', 'psi', 'lam', 'knock', 'miss', 'duty', 'air', 'T', 'flo', 'rodLoad', 'lift', 'harm', 'drag'];
const point = p => ({ n: POINT.map(k => p[k]), weak: p.weak, choke: p.choke });
const STATE = ['t', 'v', 's', 'g', 'shifts', 'spool', 'T', 'harm', 'spin', 'slip', 'lim', 'starve', 'crunch', 'axle', 'shaft', 'brakeHeat', 'nos'];
const state = s => STATE.map(k => s[k]);
const AXLE = ['out', 'inn', 'road', 'cap'], CHASSIS = ['lat', 'bal', 'long', 'fF', 'fR', 'cg', 'rcF', 'rcR', 'm', 'roll', 'ay', 'lltd', 'opt'];
const chassis = (b, share) => { const c = Sim.chassis(b, share); return { n: CHASSIS.map(k => c[k]), F: AXLE.map(k => c.F[k]), R: AXLE.map(k => c.R[k]) }; };
const started = (b, T) => { const s = Sim.startup(b, T); return [s.rpm, s.secs, s.idle, s.rough]; };

const points = b => [[1500, null, 90, 0], [3000, null, 90, 0], [4700, 0.5, 90, 0], [6200, 1, 104, 0], [7900, null, 118, 0], [5500, 1, 90, 100]]
  .map(a => ({ at: a, ...point(Sim.point(b, ...a)) }));
const full = (b, tracks, drv) => {
  const d = Sim.pull(b);
  return {
    parts: b.parts, tune: b.tune, limits: Sim.limits(b), effective: Sim.effective(b), points: points(b),
    pull: [d.pts.length, d.hp.whp, d.hp.rpm, d.tq.wtq, d.tq.rpm, d.pts.filter(p => p.slip).length],
    drive: Sim.drive(b).eff, mass: Sim.mass(b), chassis: [chassis(b, 1), chassis(b, 0.5)], startup: [-10, 20, 88].map(T => started(b, T)), spark: Sim.spark(b),
    runs: Object.fromEntries(tracks.map(t => [t, state(Sim.run(b, t, drv))])),
  };
};
const drag = (b, t, off) => {
  const c = Sim.dragCar(b, t);
  return { track: t, off: [off.launch || 0, off.shift || 0, off.late || 0], ideal: c.ideal, lc: c.lc, win: c.win.map(w => [w.at, w.lo, w.hi]), end: state(Sim.pass(b, t, off)) };
};
const swaps = () => { let b = randomBuild(); const from = JSON.parse(JSON.stringify(b)), moves = []; for (let i = 0; i < 8; i++) { const k = pick(slots), n = Math.floor(random() * PARTS[k].opts.length); Sim.swap(b, k, n); moves.push([k, n]); } return { from, moves, to: b.tune }; };

const all = Object.keys(TRACKS), named = [...PRESETS.map(p => ({ id: p.id, b: p.b })), ...RIVALS.map(r => ({ id: r.id, b: r.b, drv: r.drv }))];
const data = {
  catalog: Object.fromEntries(slots.map(k => [k, { name: PARTS[k].name, opts: PARTS[k].opts.map(o => [o.n, o.$, o.up, o.down]) }])),
  tracks: Object.fromEntries(all.map(t => { const r = TRACKS[t]; return [t, { name: r.name, sub: r.sub, N: r.N, len: r.len, closed: r.closed, map: r.map, xy: r.xy.filter((_, i) => i % 40 === 0), k: r.k.filter((_, i) => i % 40 === 0) }]; })),
  named: named.map(n => ({ id: n.id, drv: n.drv || 0.96, ...full(n.b, all, n.drv || 0.96) })),
  singles: slots.flatMap(k => PARTS[k].opts.map((_, i) => { const b = Sim.stock(); b.parts[k] = i; return { drv: 0.96, ...full(b, ['strip'], 0.96) }; })),
  random: Array.from({ length: 300 }, () => { const drv = between(0.9, 1); return { drv, ...full(randomBuild(), [pick(all)], drv) }; }),
  drag: [...named.map(n => n.b), ...Array.from({ length: 40 }, randomBuild)].flatMap((b, i) => [{}, { launch: -900 }, { launch: 1200, shift: -500 }, { shift: 400, late: 0.3 }]
    .map(off => ({ parts: b.parts, tune: b.tune, ...drag(b, i % 2 ? 'half' : 'strip', off) }))),
  odds: named.slice(0, 5).flatMap(n => RIVALS.map(r => { const o = Sim.odds(n.b, r); return { build: n.id, rival: r.id, n: [o.gap, o.pct, o.them, o.you, Sim.rematch(o.pct)], level: o.level }; })),
  reports: named.flatMap(n => ['strip', 'canyon'].map(t => ({ build: n.id, track: t, rows: Sim.report(n.b, t, 0.96).map(x => [x.id, x.dt]) }))),
  swaps: Array.from({ length: 60 }, swaps),
  rivals: RIVALS.map(r => ({ id: r.id, n: r.n, car: r.car, track: r.track, drv: r.drv, purse: r.purse, pre: r.pre, win: r.win, lose: r.lose })),
  presets: PRESETS.map(p => ({ id: p.id, n: p.n, d: p.d })),
};
fs.writeFileSync(out, JSON.stringify(data));
console.log(path.relative(root, out), Math.round(fs.statSync(out).size / 1024) + ' KB,', data.named.length + data.singles.length + data.random.length, 'builds');
