// Shared state, saving, story jobs and symptoms.
const $ = i => document.getElementById(i), { TRACKS, PRESETS, RIVALS, clamp } = Sim, C = Draw.C, KEY = 'kitsune-demo-2', OLD = 'kitsune-demo-1';
const calm = matchMedia('(prefers-reduced-motion: reduce)').matches, copy = o => JSON.parse(JSON.stringify(o));
const VIEWS = { engine: 'Engine', dyno: 'Dyno', gears: 'Gearbox', chassis: 'Suspension', race: 'Race' };

// Career and sandbox are separate cars. S.b, S.wear and friends always mean the one in use.
const SLOTS = Object.keys(PARTS), fresh = () => ({ b: Sim.stock(), wear: 0, job: 0, wins: {}, money: 300, owned: Object.fromEntries(SLOTS.map(k => [k, [0]])), want: null, paid: 0, races: 0, best: {}, run: null, prev: null, top: null });
const S = { view: 'engine', group: 'Block', eng: 'front', rival: 'dave', mode: 'career', follow: true, sheet: 0.58, ts: 100, air: 'mild', cmp: 'Crank and wheel', seen: -1, tab: {}, career: fresh(), sandbox: fresh() };
for (const k of ['b', 'wear', 'job', 'wins', 'run', 'prev']) Object.defineProperty(S, k, { get: () => S[S.mode][k], set: v => { S[S.mode][k] = v; } });
const me = () => S[S.mode], career = () => S.mode === 'career', eff = () => Sim.effective(S.b), cash = v => (v < 0 ? '-$' : '$') + Math.abs(Math.round(v)).toLocaleString('en-US');
const undo = [];
const live = { key: 0, run: false, auto: false, cranking: false, coast: false, nofire: true, nofuel: false, since: 0, got: 0, time: 0, flare: 0, note: '', last: null, sp: [0, 0, 0, 0], rpm: 0, thr: 0, want: 0, T: 88, spool: 0, angle: 0, flow: 0, turbine: 0, smoke: [], load: 0, egt: 0, knock: 0, flo: 0, harm: 0, blown: false, missNow: false, lamps: [0, 0, 0, 0], dead: [0, 0, 0, 0], shake: 0, p: null, loaded: true, cut: 0, clock: 0, jx: 0, jy: 0, fr: 0, lean: false, lifted: false, slipping: false, hot: false, lastDead: 0, deadT: 0 };
let axleRear = false, corner = 1, sweep = null, race = null, simSpeed = 2, sound = null, focus = null, anchors = {}, reveal = null, crate = null, gain = null, menu = null, pick = null, back = null, demo = null, swapT = 1, asked = {}, rev = null, hold = null, play = null, trace = null, old = null, rg = null;
const cam = { x: 0, y: 0, z: 1, eng: '' };

/* Saving. Only this browser keeps it. */
const goodBuild = o => { const b = Sim.stock(); for (const k in b.parts) if (PARTS[k].opts[o?.parts?.[k]]) b.parts[k] = o.parts[k]; for (const k in b.tune) if (Number.isFinite(o?.tune?.[k])) b.tune[k] = o.tune[k]; return b; };
const goodSlot = o => { if (o.b?.parts && o.b.parts.bars === undefined && [1, 3].includes(o.b.parts.dampers)) o.b.parts.bars = o.b.parts.arms = 2; /* saves from before these parts existed keep their setup */ const f = fresh(), n = (v, d) => Number.isFinite(v) ? v : d; f.b = goodBuild(o.b); f.wear = clamp(n(o.wear, 0), 0, 100); f.job = clamp(n(o.job, 0) | 0, 0, 99); f.money = n(o.money, 300); f.paid = n(o.paid, 0) | 0; f.races = n(o.races, 0) | 0; for (const x of RIVALS) if (o.wins?.[x.id]) f.wins[x.id] = true; for (const k of SLOTS) f.owned[k] = [...new Set([0, f.b.parts[k], ...(o.owned?.[k] || [])])].filter(i => PARTS[k].opts[i]); for (const k in TRACKS) if (o.best?.[k] > 0) f.best[k] = o.best[k]; if (PARTS[o.want?.[0]]?.opts[o.want[1]]) f.want = o.want; return f; };
const load = o => { if (!o || !o.career) return; S.career = goodSlot(o.career); S.sandbox = goodSlot(o.sandbox || {}); for (const k of ['view', 'eng', 'rival', 'mode', 'follow', 'seen']) if (o[k] !== undefined) S[k] = o[k]; if (o.ts >= 1 && o.ts <= 100) S.ts = o.ts; if (['hot', 'mild', 'cold'].includes(o.air)) S.air = o.air; if (o.cmp === 'Last run') S.cmp = o.cmp; if (o.sheet > 0.3 && o.sheet < 0.85) S.sheet = o.sheet; if (o.tab && typeof o.tab === 'object') S.tab = o.tab; if (!VIEWS[S.view]) S.view = 'engine'; if (S.mode !== 'sandbox') S.mode = 'career'; };
const pack = () => { const thin = ({ run, prev, top, ...o }) => o; return { view: S.view, sheet: S.sheet, ts: demo ? demo.ts : play ? play.ts : S.ts, air: S.air, cmp: S.cmp, seen: S.seen, tab: S.tab, eng: S.eng, rival: S.rival, mode: S.mode, follow: S.follow, career: thin(S.career), sandbox: thin(S.sandbox) }; };
const save = () => { try { localStorage.setItem(KEY, JSON.stringify(pack())); } catch { } };
const change = fn => { undo.push(copy(S.b)); if (undo.length > 40) undo.shift(); fn(S.b); after(); };
const after = () => { save(); $('undo').disabled = !undo.length; spec(); checkJob(); };
const fmt = (v, d = 0) => v.toFixed(d), mph = v => v * 2.237;

/* Story jobs */
const whp = () => Sim.pull(S.b).hp.whp, DOT = 'Dot, mechanic', beat = (id, who, t) => ({ who, t, goal: 'Beat ' + RIVALS.find(x => x.id === id).n.replace(/^Vinnie's/, "Vinnie's"), ok: () => S.wins[id] });
const JOBS = [
  { who: DOT, t: 'Your uncle is gone, Vinnie is circling, and this car runs on three and a half cylinders. Rev it and listen. Something is skipping.', goal: 'Cure the misfire', ok: () => Math.max(...Sim.pull(S.b).pts.map(p => p.miss)) < 0.01 },
  beat('dave', DOT, 'Four whole cylinders. Look at you. Dial-Up Dave takes bets down at the airport road, and he bets against everyone. An exhaust would help.'),
  { who: DOT, t: 'Real money! Do not spend it on snacks. Open the shop, find a part that scares you a little, and mark it as the one you are saving for.', goal: 'Pick a part to save for', ok: () => S.career.want },
  beat('carl', DOT, 'Carl runs the canyon on coupons. Corners matter there: tires, brake pads, and the rear seats you never use.'),
  { who: DOT, t: 'Now it needs lungs. Get me 150 at the wheels on the dyno with no pinging. Cams or boost, your choice, and both need friends.', goal: '150 whp, no damage', ok: () => S.run?.done && S.run.hp >= 150 && S.run.harm < 0.5 },
  beat('linda', DOT, 'Linda heard about your number. Linda does not like other people having numbers. Putting power down matters more than making it.'),
  beat('deb', DOT, 'Deb wants you at the industrial ring. Long straights, mean corners. Time to open the Suspension page and read the tread temperatures.'),
  { who: DOT, t: 'Vinnie will bring real boost. So bring some. 225 at the wheels, and I want to hear it pull clean to the top.', goal: '225 whp, no damage', ok: () => S.run?.done && S.run.hp >= 225 && S.run.harm < 0.5 },
  beat('vinnie', 'Vinnie Valet', 'Harbor loop. One lap. If I win, I take the garage and the good coffee machine.'),
  beat('nates', DOT, 'Vinnie left an envelope. A photo of a red car under a tarp, and on the back in your uncle\'s writing: "Ask his mother." She only races people who have beaten the Nates.'),
  beat('prof', DOT, 'The Professor keeps her schedule. He will not give up an appointment without a race and a lecture.'),
  beat('mother', "Vinnie's mother", 'You are too thin and your car is too slow. Harbor loop. Bring everything you have.'),
  { who: DOT, t: 'She tossed you a key. Under the tarp: a red twin-turbo legend, in about four hundred pieces. That is a story for the next version.', goal: 'End of the demo. Keep building.', ok: () => false }
];
function showJob() { if (!career()) { $('jobwho').textContent = 'Sandbox'; $('jobtxt').textContent = 'Every part is free and nothing counts. Your career car is safe in the other garage.'; $('jobgoal').textContent = 'Break things'; $('job').setAttribute('aria-expanded', false); return; } const j = JOBS[S.job] || JOBS[JOBS.length - 1]; $('jobwho').textContent = j.who; $('jobtxt').textContent = j.t; $('jobgoal').textContent = j.goal; $('job').setAttribute('aria-expanded', S.seen !== S.job); }
function checkJob() { if (S.job >= JOBS.length) S.job = JOBS.length - 1; if (career()) while (S.job < JOBS.length - 1 && JOBS[S.job].ok()) { S.job++; save(); } showJob(); }
function spec() {
  const m = me(); $('spec').textContent = `${Math.round(Sim.mass(S.b))} kg, engine wear ${Math.round(S.wear)}%`; $('money').textContent = career() ? cash(m.money) : 'Free parts'; $('mode').textContent = career() ? 'Sandbox' : 'Career';
  const w = career() && m.want, o = w && PARTS[w[0]].opts[w[1]]; $('goal').hidden = !w; if (w) { const k = clamp(m.money / o.$, 0, 1); $('goalt').textContent = k >= 1 ? `You can afford it: ${o.n}` : `Saving for ${o.n}`; $('goaln').textContent = k >= 1 ? 'Go get it' : `${cash(Math.max(0, m.money))} of ${cash(o.$)}`; $('goalb').style.width = k * 100 + '%'; $('goal').classList.toggle('ready', k >= 1); }
}
/* Dyno board: one-time bonuses for power, paid by the local speed shop. */
const BOARD = [[140, 150], [170, 250], [200, 400], [250, 600], [300, 900], [350, 1200], [400, 1600], [500, 2500], [600, 4000]];

/* What the car is telling you. Symptom first, cause only if asked. */
// Each entry: what you notice, why it happens, then { id, at: where it shows, fix: parts to look at, hurts, rpm }.
function symptoms(b = S.b) {
  const d = Sim.pull(b).pts, out = [], from = f => d.find(f), peak = k => Math.max(...d.map(p => p[k])), rd = p => p.rpm.toLocaleString('en-US'), g = k => Sim.get(b, k), add = (t, why, o) => out.push([t, why, o]), boosted = g('induction').turbo || g('induction').sup, pumpOut = peak('pumpPct') > 100 && peak('pumpPct') * 0.9 > peak('duty'); let p;
  if (p = from(p => p.miss > 0.01)) { const lean = p.lam > 1.1; add(`Stumbles and skips a cylinder from ${rd(p)} rpm`, lean ? 'The mixture is too lean to light. Fix the fuel supply before the spark.' : 'The spark cannot jump the gap at that cylinder pressure. Look at plugs and ignition.', { id: 'miss', at: 'cyl', fix: lean ? ['injectors', 'pump'] : ['ignition'], hurts: false, rpm: p.rpm }); }
  if (p = from(p => p.knock > 0.5)) add(`Pinging under load from ${rd(p)} rpm`, 'The charge is going off early. Pull timing, cool the air, run better fuel, or lower the boost or compression.', { id: 'knock', at: 'cyl', fix: [...(g('ecu').ign ? [] : ['ecu']), 'fuel', boosted ? 'intercooler' : 'pistons'], hurts: true, rpm: p.rpm, tune: true });
  if (p = from(p => p.lam > Sim.effective(b).afr / 14.7 + 0.02)) add(`Mixture drifts lean from ${rd(p)} rpm`, pumpOut ? `The fuel pump is flat out (${Math.round(peak('pumpPct'))}% of its flow). Injector size will not fix this one.` : 'The injectors are open as long as they can be. Larger ones, or less boost.', { id: 'lean', at: 'cyl', fix: [pumpOut ? 'pump' : 'injectors'], hurts: true, rpm: p.rpm });
  if (p = from(p => p.rodLoad > 1)) add(`Deep thud from the block near ${rd(p)} rpm`, `The ${p.weak} cannot take this. Stronger ones, or less torque and rpm.`, { id: 'rod', at: p.weak, fix: [p.weak], hurts: true, rpm: p.rpm });
  if (p = from(p => p.lift > 1)) add(`Sweet smell, white smoke and rising coolant from ${rd(p)} rpm`, 'Boost is lifting the cylinder head. It needs a stronger gasket and studs.', { id: 'lift', at: 'gasket', fix: ['gasket'], hurts: true, rpm: p.rpm });
  if (p = from(p => p.flo > 0)) add(`Clatter up top, and power falls away past ${rd(p)} rpm`, 'The valves are no longer following the cams. Stiffer springs, or stop revving there.', { id: 'float', at: 'springs', fix: ['springs'], hurts: true, rpm: p.rpm });
  if (p = from(p => p.slip)) add(`Revs flare without the car pulling harder at ${rd(p)} rpm`, `The ${g('clutch').n.toLowerCase()} clutch holds ${g('clutch').cap} Nm. You are past that.`, { id: 'slip', at: 'clutch', fix: ['clutch'], hurts: false, rpm: p.rpm });
  if (p = from(p => p.choke)) add(`Boost fades from ${rd(p)} rpm`, 'The turbo is out of airflow. A larger one would carry on, with more lag.', { id: 'choke', at: 'induction', fix: ['induction'] });
  if (peak('heard') > 0.8 && g('ecu').kc) add('The ECU keeps pulling timing', 'It hears knock and is saving the engine, which costs power. Fix the cause and get it back.', { id: 'pull', at: 'ecu', fix: ['fuel', 'intercooler'] });
  if (peak('air') > g('throttle').cap * 0.95) add('More throttle stops helping near full pedal', 'The throttle body is too small for this airflow.', { id: 'tb', at: 'throttle', fix: ['throttle'] });
  if (Math.max(...d.map(p => p.tq)) > g('gearbox').cap) add('Crunches on shifts under full power', `The gearbox is rated for ${g('gearbox').cap} Nm. Every race is wearing it out.`, { id: 'box', at: 'gearbox', fix: ['gearbox'] });
  { const q = Sim.run(b, 'strip', 0.96); if (q.axle > 0) add('Clunks and twists on a hard launch', `The axles are rated for ${g('axles').cap.toLocaleString('en-US')} Nm at the wheels. Grip and gearing now send more than that.`, { id: 'axle', at: 'axles', fix: ['axles'], hurts: true }); if (q.shaft > 0) add('Shudders under full power in low gears', `The driveshaft is rated for ${g('shaft').cap.toLocaleString('en-US')} Nm after the gearbox, and you are past it.`, { id: 'shaft', at: 'shaft', fix: ['shaft'], hurts: true }); }
  { const c = Sim.chassis(b); if (c.lat > g('oiling').g) add('Oil light flickers in long corners', `The car holds ${c.lat.toFixed(2)} g, and the pan only covers the pickup to ${g('oiling').g} g. More grip made this problem.`, { id: 'oil', at: 'oiling', fix: ['oiling'], hurts: true }); }
  if (peak('air') > g('exhaust').cap * 0.95) add('Pulls well, then feels corked at high rpm', 'The exhaust is the restriction now.', { id: 'exh', at: 'exhaust', fix: ['exhaust'] });
  const kw = Math.max(...d.map(p => p.hp)) * 0.7457; if (78 + kw * 0.0031 / (g('cooling').cool * 0.0114) > 110) add('Temperature keeps climbing on long pulls', 'More heat than this radiator can shed. It costs power, then it costs an engine.', { id: 'heat', at: 'cooling', fix: ['cooling'], hurts: true });
  return out;
}
const FAULT = { miss: 'Misfire', knock: 'Knock', lean: 'Running lean', rod: 'Overloaded bottom end', lift: 'Head gasket leaking', float: 'Valve float', slip: 'Clutch slipping', choke: 'Turbo out of air', pull: 'ECU pulling timing', tb: 'Throttle too small', box: 'Gearbox overloaded', axle: 'Axles overloaded', shaft: 'Driveshaft overloaded', oil: 'Oil starvation', exh: 'Exhaust restriction', heat: 'Overheating' };
let symKey = '', symList = []; const nowSym = () => { const k = JSON.stringify(S.b); if (k !== symKey) { symKey = k; symList = symptoms(); } return symList; };
function blow(p) {
  if (live.blown) return; live.blown = true; S.wear = 100; live.want = 0; live.run = live.auto = live.coast = false; live.key = 0; sweep = null; rev = hold = null; quiet(); pop(0.8);
  const why = p && p.lift > 1 && p.lift > p.rodLoad ? ['The head gasket let go', 'Boost pushed the head off its seat, coolant got in, and that was that.'] : p && p.rodLoad > 1 ? ['A rod left the building', 'Torque beat the connecting rod. It exited through the side of the block.'] : p && p.knock > 0.8 ? ['Melted a piston', 'Knock hammered the piston until it gave up.'] : p && p.lam > 0.95 ? ['Burned a piston', 'It ran lean under boost and torched the crown.'] : ['The bearings are glitter now', 'Heat and wear finished the bottom end.'];
  $('boomt').textContent = why[0]; $('boomd').textContent = why[1] + (career() ? ` Dot can rebuild it for ${cash(rebuildCost())}, and runs a tab if you are short.` : ' Rebuild it,') + ' Fix the cause or it will happen again.'; $('rebuild').textContent = career() ? `Rebuild for ${cash(rebuildCost())}` : 'Rebuild the engine'; $('boom').hidden = false; save(); spec();
}
const rebuildCost = () => 250 + Math.round(['pistons', 'rods', 'crank', 'gasket'].reduce((a, k) => a + Sim.get(S.b, k).$, 0) * 0.15 / 10) * 10, freshCost = () => Math.round(S.wear * 5 / 10) * 10;
$('rebuild').onclick = () => { if (career()) me().money -= rebuildCost(); live.blown = false; live.rpm = 0; live.T = 88; live.egt = 0; S.wear = 0; $('boom').hidden = true; after(); panel(); };

