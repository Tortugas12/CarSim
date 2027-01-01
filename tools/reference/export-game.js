// Runs the original game's rules without a browser and records what happens, so the Kotlin version can be compared.
// Usage: node tools/reference/export-game.js
const fs = require('fs'), path = require('path'), vm = require('vm');
const root = path.join(__dirname, '..', '..'), game = path.join(root, 'reference/html-game/game');
const out = path.join(root, 'game/src/test/resources/game-reference.json');

// A stand-in for the page: any element accepts any change and does nothing.
const blank = () => { const f = function () { }; return new Proxy(f, { get: (t, k) => k in t ? t[k] : k === Symbol.toPrimitive ? () => '' : k === Symbol.iterator ? [][Symbol.iterator].bind([]) : k === 'length' ? 0 : (t[k] = blank()), set: (t, k, v) => { t[k] = v; return true; }, apply: () => blank(), construct: () => blank() }); };
// Random numbers are replaced by one fixed value, so the order they are drawn in cannot matter.
let luck = 0.5;
const math = Object.create(Math, { random: { value: () => luck } });
for (const k of Object.getOwnPropertyNames(Math)) if (k !== 'random') Object.defineProperty(math, k, { value: Math[k] });
const byId = {}, page = blank();
page.getElementById = id => byId[id] ??= blank(); // the same element every time, so its click handler can be found again
const box = vm.createContext({
  Math: math, console, document: page, localStorage: { getItem: () => null, setItem() { } }, matchMedia: () => ({ matches: false }),
  addEventListener() { }, requestAnimationFrame() { }, setInterval() { }, setTimeout() { }, clearTimeout() { }, location: { hash: '' }, history: blank(),
  navigator: { getGamepads: () => [] }, performance: { now: () => 0 }, innerWidth: 1000, innerHeight: 800, devicePixelRatio: 1, getComputedStyle: () => blank(),
});
box.window = box;
const files = [...fs.readFileSync(path.join(game, 'index.html'), 'utf8').matchAll(/<script src="([^"]+)"/g)].map(m => m[1]);
for (const f of files) vm.runInContext(fs.readFileSync(path.join(game, f), 'utf8'), box, { filename: f });
const run = code => vm.runInContext(code, box);
box.setLuck = v => { luck = v; };

run(`
  var shot = () => ({ n: [live.rpm, live.T, live.spool, live.load, live.egt, live.miss, live.thr, live.angle, live.flow, live.clock, S.wear, live.got, live.shake, ...live.lamps, ...live.dead], run: live.run, key: live.key, line: keyLine() });
  var begin = (b, air, luck) => { setLuck(luck); S.mode = 'sandbox'; S.sandbox = fresh(); S.sandbox.b = copy(b); S.view = 'engine'; S.air = air; S.ts = 100; rev = hold = play = trace = old = demo = null; smk = 0; popT = 0; lastBoost = 0;
    Object.assign(live, { key: 0, run: false, auto: false, cranking: false, coast: false, coastT: 0, nofuel: false, since: 0, got: 0, time: 0, flare: 0, note: '', last: null, sp: [0, 0, 0, 0], rpm: 0, thr: 0, want: 0, T: 88, spool: 0, angle: 0, flow: 0, turbine: 0, smoke: [], load: 0, egt: 0, blown: false, lamps: [0, 0, 0, 0], dead: [0, 0, 0, 0], loaded: true, cut: 0, clock: 0, lastDead: 0, deadT: 0, coldHit: false, miss: 0, shake: 0 }); };
  // A script is a list of [what to do, how many frames to run after it].
  var act = { start: () => setKey(2), release: () => { if (live.key === 2 && !live.nofuel) setKey(1); }, off: () => setKey(0), on: () => setKey(1), run: toggleRun, night: overnight, free: () => $('freeb').onclick(), hold: () => $('holdb').onclick(), slow: () => setTs(10), full: () => setTs(100), wait: () => {}, replay: () => $('rep').onclick(), hold5000: () => { hold = 5000; }, spark: () => { setKey(0); live.sp = [0, 0, 0, 0]; live.nofuel = true; live.key = 2; }, sparkoff: () => { live.nofuel = false; live.key = 0; }, demo0: () => startDemo(symptoms()[0][2]), enddemo: endDemo };
  var play1 = (b, air, luck, steps) => { begin(b, air, luck); const r = []; for (const [what, n] of steps) { act[what](); for (let i = 0; i < n; i++) { runEngine(1 / 60); if (i % 12 === 11 || i === n - 1) r.push(shot()); } } return { air, luck, steps, shots: r, blown: live.blown, last: live.last, sp: live.sp, frames: trace?.rec?.f.length || 0, bands: trace?.bands?.map(q => [q.id, q.spans]) || [] }; };
  `);
const P = Object.fromEntries(run('PRESETS').map(p => [p.id, p.b]));
const scripts = [
  ['stock', 'mild', 0.5, [['start', 90], ['release', 200], ['run', 400], ['wait', 120]]],
  ['stock', 'cold', 0.5, [['night', 10], ['start', 40], ['release', 30], ['start', 400], ['release', 600], ['run', 500], ['off', 120]]],
  ['stock', 'hot', 0.01, [['night', 1], ['run', 700], ['replay', 150], ['replay', 20], ['run', 30]]],
  ['na', 'mild', 0.5, [['free', 1], ['run', 200], ['run', 200], ['free', 1], ['run', 500], ['slow', 60]]],
  ['street', 'mild', 0.5, [['run', 600], ['hold', 200], ['hold5000', 200], ['slow', 100], ['full', 60], ['hold', 200]]],
  ['big', 'cold', 0.03, [['night', 1], ['start', 900], ['release', 100], ['run', 600], ['replay', 400]]],
  ['bomb', 'mild', 0.02, [['demo0', 300], ['enddemo', 60], ['run', 500], ['run', 500], ['run', 500], ['run', 500], ['run', 500], ['run', 500], ['run', 500], ['run', 500]]],
  ['stock', 'mild', 0.01, [['spark', 200], ['sparkoff', 60], ['start', 200], ['start', 10], ['release', 60], ['demo0', 560]]],
];
const engine = scripts.map(([id, ...a]) => ({ build: id, ...run('play1')(P[id], ...a) }));

// Problems found and repair costs, for every part on its own and every ready-made car.
const { PARTS, PRESETS, RIVALS } = run('({ PARTS, PRESETS, RIVALS })');
const clone = o => JSON.parse(JSON.stringify(o));
const cars = [...PRESETS.map(p => p.b), ...RIVALS.map(r => r.b)];
for (const base of ['stock', 'street', 'big', 'bomb']) for (const k in PARTS) PARTS[k].opts.forEach((_, i) => { if (i === P[base].parts[k]) return; const b = clone(P[base]); b.parts[k] = i; cars.push(b); });
box.cars = cars;
const problems = run(`cars.map(b => { S.sandbox.b = b; S.mode = 'sandbox'; return { parts: b.parts, tune: b.tune, rebuild: rebuildCost(), list: symptoms(b).map(([t, why, o]) => [o.id, t, why, o.at, o.fix, !!o.hurts, o.rpm || 0, !!o.tune]) }; })`);

// Full races, with the driver's choices written down.
const races = run(`[['street', 'carl', 0.5, 1], ['big', 'deb', 0.001, 1], ['stock', 'carl', 0.5, -1], ['bomb', 'vinnie', 0.5, 0], ['na', 'mother', 0.5, 0]].map(([id, who, luck, mode]) => {
  setLuck(luck); S.mode = 'career'; S.career = fresh(); S.career.b = copy(PRESETS.find(p => p.id === id).b); S.career.money = 0; for (const r of RIVALS) S.career.wins[r.id] = r.id !== who; S.rival = who; race = null; live.blown = false; simSpeed = 2;
  startRace(); race.mode = mode; const shots = []; let n = 0; while (race.live && n++ < 20000) { runRace(1 / 60); if (n % 120 === 0) shots.push([race.a.s.s, race.a.s.v, race.o.s.s, race.o.s.v, S.wear]); }
  return { build: id, rival: who, luck, mode, shots, won: race.won, dnf: !!race.dnf, slides: race.a.slides, pay: race.pay, wear: S.wear, you: race.a.s.t, them: race.o.s.t, best: S.career.best, trail: race.a.tr.length, job: S.career.job };
})`);
const drags = run(`[['stock', 'dave', 0], ['street', 'dave', 0.2], ['big', 'nates', 0], ['bomb', 'linda', -0.2], ['na', 'prof', 1]].map(([id, who, slop]) => {
  setLuck(0.5); S.mode = 'career'; S.career = fresh(); S.career.b = copy(PRESETS.find(p => p.id === id).b); S.career.money = 0; for (const r of RIVALS) S.career.wins[r.id] = r.id !== who; S.rival = who; race = null; live.blown = false;
  if (!isDrag(RIVALS.find(r => r.id === who))) return { build: id, rival: who, skip: true };
  startRace(); const d = race.drag, { c, s } = race.a, shots = []; let n = 0;
  while (race.live && n++ < 9000) { if (!d.gone) { const g = d.rpm < c.ideal; if (g !== d.gas) dragLeft(g); if (d.clock >= (slop < 0 ? -0.5 : 0.1)) dragTap(); } else { if (c.juice && s.v > 12 && !s.nosOn && s.nos > 0) dragLeft(true); if (s.g < 4 && !s.wait && s.rpm >= Math.min(c.win[s.g].at + slop * 1500, c.limit)) dragTap(); } runRace(1 / 60); if (n % 30 === 0) shots.push([d.clock, d.rpm, s.s, s.v, s.rpm, s.g, race.o.s.s, S.wear]); }
  return { build: id, rival: who, slop, shots, won: race.won, dnf: !!race.dnf, pay: race.pay, react: d.react, re: d.re, sixty: d.sixty, eighth: d.eighth, grades: d.grades, you: s.t, them: race.o.s.t, perfect: race.perfect, best: S.career.best, foul: d.foul, wear: S.wear };
})`).filter(d => !d.skip);

// Dyno pulls with their rewards.
const pulls = run(`['stock', 'na', 'street', 'big', 'bomb'].map(id => { setLuck(0.5); S.mode = 'career'; S.career = fresh(); S.career.b = copy(PRESETS.find(p => p.id === id).b); S.career.job = 4; live.blown = false; sweep = null; startPull(); let n = 0; while (sweep && n++ < 1000) runPull(1 / 60); const r = S.run || {}; return { build: id, n: [r.hp, r.hpAt, r.tq, r.tqAt, r.duty, r.harm], done: !!r.done, bonus: r.bonus || 0, money: S.career.money, paid: S.career.paid, job: S.career.job, wear: S.wear, ticks: n, count: r.pts.length }; })`);
const story = run(`JOBS.map(j => [j.who, j.t, j.goal])`);
const saved = run(`S.mode = 'career'; S.career = fresh(); S.career.b = copy(PRESETS[2].b); S.career.money = 1234; S.career.wins = { dave: true, carl: true }; S.career.owned.cams = [0, 2, 3]; S.career.want = ['induction', 2]; S.career.best = { strip: 13.37 }; S.career.wear = 12.5; S.career.job = 5; S.career.paid = 2; S.career.races = 9; S.tab = { dyno: 'Tune' }; pack()`);
const round = (k, v) => typeof v === 'number' ? +v.toPrecision(13) : v;
fs.mkdirSync(path.dirname(out), { recursive: true });
fs.writeFileSync(out, JSON.stringify({ engine, problems, races, drags, pulls, story, saved }, round));
console.log(`${problems.length} cars, ${engine.reduce((n, e) => n + e.shots.length, 0)} engine moments, ${races.length} road races, ${drags.length} drag races`);
console.log(engine.map(e => [e.build, e.blown, e.frames, e.shots.at(-1).line].join(' ')).join('\n'));
console.log(races.map(r => [r.build, r.rival, r.won, r.dnf, r.slides, r.pay, r.wear].join(' ')).join('\n'));
console.log(drags.map(r => [r.build, r.rival, r.won, r.dnf, r.pay, r.grades, r.foul].join(' ')).join('\n'));
console.log(pulls.map(r => [r.build, r.done, r.bonus, r.job, r.n.slice(0, 2)].join(' ')).join('\n'));
