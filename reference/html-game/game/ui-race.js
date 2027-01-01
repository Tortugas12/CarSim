// Races, chances and hands-on drag racing.
/* Race */
// Chances are worked out once per build, by running both cars through the real race.
const oddsMemo = new Map(), oddsOf = r => { const k = r.id + JSON.stringify(S.b); if (!oddsMemo.has(k)) { if (oddsMemo.size > 60) oddsMemo.clear(); oddsMemo.set(k, Sim.odds(S.b, r)); } return oddsMemo.get(k); };
const nick = r => ({ vinnie: 'Vinnie', nates: 'The Nates', prof: 'Professor', mother: 'Mother' })[r.id] || r.n.split(' ').pop();
const LEVEL = [['Way behind', '#ff5130', 'You would need a lot more car for this one.'], ['Underdog', '#f08a4b', 'Beatable, but only if something goes your way.'], ['Toss-up', '#e3b04b', 'Dead even. Driving decides it.'], ['Favorite', '#8fe388', 'You have the faster car. Do not waste it.'], ['Overkill', '#7fd0d6', 'You will walk this one.']], isDrag = r => Sim.DRAG.includes(r.track);
const purse = r => S.wins[r.id] ? Math.round(r.purse * Sim.rematch(oddsOf(r).pct) / 10) * 10 : r.purse, open = x => !career() || RIVALS.slice(0, RIVALS.indexOf(x)).every(q => S.wins[q.id]);
const rival = () => { const r = RIVALS.find(r => r.id === S.rival) || RIVALS[0]; return open(r) ? r : RIVALS.filter(open).pop(); };
function startRace() {
  if (live.blown || race?.live) return; const r = rival(); race = { live: true, mode: 0, r, pays: purse(r), drag: null, a: { c: Sim.prepare(copy(S.b), r.track, 0.96), s: null, tr: [], slides: 0 }, o: { c: Sim.prepare(r.b, r.track, r.drv), s: null, tr: [] }, lights: 1.6, wear0: S.wear, n: 0, last: 0 }; race.a.s = Sim.start(race.a.c); race.o.s = Sim.start(race.o.c); S.tab.race = 'Race'; gain = null; $('gain').hidden = true; if (isDrag(r)) startDrag();
  setPanelRace();
}
function setPanelRace() { if (S.view === 'race') panel(); }
function runRace(dt) {
  if (!race?.live) return; if (race.drag) return runDrag(dt); if (race.lights > 0) { race.lights -= dt; hear(3400 + Math.sin(performance.now() / 60) * 250, 0.4, 0, S.view === 'race'); return; }
  let left = Math.min(0.1, dt) * simSpeed; const { a, o } = race, tr = a.c.tr;
  while (left > 0) {
    const h = 0.02; left -= h;
    if (!race.dnf) Sim.step(a.c, a.s, h, race.mode); else { a.s.v = Math.max(0, a.s.v - 7 * h); a.s.s = Math.min(tr.len - 1, a.s.s + a.s.v * h); }
    if (race.mode > 0 || a.s.nosOn) { } Sim.step(o.c, o.s, h, 0);
    if (race.mode > 0 && !a.s.done && tr.map && Math.abs(tr.k[clamp(Math.floor(a.s.s / 2), 0, tr.N - 1)]) > 0.012 && Math.random() < 0.0035) { a.s.v *= 0.86; a.slides++; race.msg = 'Pushed too hard and slid wide'; race.msgT = 1.6; }
    if (race.n++ % 5 === 0) { if (!a.s.done && !race.dnf) a.tr.push([a.s.s, a.s.v]); if (!o.s.done) o.tr.push([o.s.s, o.s.v]); }
    S.wear = Math.min(100, race.wear0 + a.s.harm);
    if (S.wear >= 100 && !race.dnf) { race.dnf = true; race.msg = 'Engine failure'; race.msgT = 9; const w = Sim.pull(S.b).pts.reduce((x, p) => p.harm > x.harm ? p : x); race.why = a.s.starve > 2 ? null : w; }
    if ((a.s.done || race.dnf) && o.s.done) { endRace(); break; }
  }
  if (race.msgT) race.msgT = Math.max(0, race.msgT - dt); hear(a.s.rpm, a.s.thr, a.s.spool * (a.c.turbo ? eff().boost : 0), S.view === 'race' && !a.s.done && !race.dnf);
}
function endRace() {
  const { a, o, r } = race, m = me(); race.live = false; race.won = !race.dnf && a.s.t < o.s.t; race.first = race.won && !S.wins[r.id]; race.pay = career() && race.won ? race.pays : 0; m.money += race.pay; m.races++; if (!race.dnf && (!m.best[r.track] || a.s.t - (race.drag?.re || 0) < m.best[r.track])) { race.pb = !!m.best[r.track]; m.best[r.track] = a.s.t - (race.drag?.re || 0); } race.rep = race.dnf ? [] : Sim.report(S.b, r.track, 0.96); if (race.won) S.wins[r.id] = true; if (race.dnf) blow(race.why); after(); setPanelRace(); hear(900, 0, 0, false);
}
/* Am I ready? Same cars, same physics, shown before the race. */
function ready(r) {
  const o = oddsOf(r), L = LEVEL[o.level], box = el('div', { className: 'ready' }), A = Sim.chassis(S.b), B = Sim.chassis(r.b), a = peakWhp(S.b), b = peakWhp(r.b), g = (q, k) => Sim.get(q, k), drag = isDrag(r), cut = [-4, -0.9, 0.9, 5], e = [-10, ...cut, 12], x = clamp(o.pct, -10, 11.9), i = e.findIndex((v, n) => x < e[n + 1]), pos = i * 20 + (x - e[i]) / (e[i + 1] - e[i]) * 20, gap = Math.abs(o.gap);
  const rows = [['Wheel horsepower', a, b, v => Math.round(v)], ['Weight, kg', A.m, B.m, v => Math.round(v), -1], ['Launch grip', A.long * g(S.b, 'diff').lsd, B.long * g(r.b, 'diff').lsd, v => v.toFixed(2)], ...(drag ? [['Shift time, s', Sim.prepare(S.b, 'strip').shift, Sim.prepare(r.b, 'strip').shift, v => v.toFixed(2), -1]] : [['Corner grip, g', A.lat, B.lat, v => v.toFixed(2)], ['Braking, g', Math.min(g(S.b, 'brakes').g, A.long), Math.min(g(r.b, 'brakes').g, B.long), v => v.toFixed(2)]])];
  const worst = rows.map(q => [q[0].split(',')[0].toLowerCase(), (q[4] ? q[1] / q[2] : q[2] / q[1]) - 1]).sort((p, q) => q[1] - p[1])[0], flat = gap < 0.05;
  box.append(el('b', { textContent: L[0], style: `color:${L[1]}` }), el('div', { className: 'm', role: 'img', 'aria-label': `Chances: ${L[0]}` }, el('i', { style: `left:${pos}%` })), el('p', { textContent: `${L[2]} Dot's estimate for a clean run: ${flat ? 'level at the line' : `you ${o.gap > 0 ? 'win' : 'lose'} by about ${gap.toFixed(gap < 3 ? 1 : 0)} s`}.` }));
  if (o.level < 3 && worst[1] > 0.02) box.append(el('p', { textContent: `Their biggest advantage: ${worst[0]}.` })); if (S.wins[r.id] && career() && o.pct > 2) box.append(el('p', { textContent: 'Easy rematches pay less. A closer race is worth more.' }));
  box.append(el('div', { className: 'vs' }, el('b', { textContent: 'You' }), el('span'), el('b', { textContent: nick(r) })), ...rows.map(([n, p, q, f, neg]) => { const same = f(p) === f(q), up = neg ? p < q : p > q; return el('div', { className: 'vs' }, el('b', { className: same ? '' : up ? 'ok' : 'bad', textContent: f(p) }), el('span', { textContent: n }), el('b', { textContent: f(q) })); }));
  if (drag) box.append(el('p', { textContent: 'You drive this one. Hold Gas to bring the needle into the green, tap Launch on the green light, then shift each time the needle reaches the green.' + (g(S.b, 'nitrous').nos ? ' Hold Nitrous once it hooks up.' : '') + (g(S.b, 'ecu').zones ? (() => { const c = Sim.dragCar(S.b, r.track), q = c.launch - c.ideal; return Math.abs(q) < 300 ? ' Your launch control is set right, so just hold Gas.' : ` Your launch control is set about ${Math.round(Math.abs(q) / 100) * 100} rpm too ${q < 0 ? 'low' : 'high'} for this car. Change it on the Gearbox page, under Ratios.`; })() : '') })); return box;
}
const peakWhp = b => Sim.pull(b).hp.whp;
// Nobody can be stuck before the first win: a small floor, not an income.
const brokeHelp = () => career() && !S.wins.dave && me().money < 100 ? [el('button', { className: 'opt', onclick: () => { me().money += 100; after(); panel(); } }, el('b', { textContent: 'Sweep the shop for Dot, $100' }), el('small', { textContent: 'Only while you are broke and have not beaten Dave.' }))] : [];
/* Drag racing by hand */
function startDrag() {
  const r = race.r, c = Sim.dragCar(copy(S.b), r.track), s = Sim.start(c); s.hold = 900; s.bog = s.bite = 1; race.lights = 0; race.a = { c, s, tr: [], slides: 0 }; race.drag = { clock: -3 - Math.random() * 0.9, rpm: 900, gas: false, gone: false, foul: false, react: Sim.react(r.drv) + (Math.random() - 0.5) * 0.06, shake: 0, smoke: 0, grades: [], word: '', wt: 0, end: 0, sixty: 0, eighth: 0, bump: 0, lit: 0 }; if (!sound) setSound(true); S.view = 'race'; const q = document.activeElement; q && q.blur();
}
const WORD = { perfect: ['Perfect', '#8fe388'], good: ['Good', '#e3b04b'], early: ['Too early', '#ff9a80'], late: ['Late, on the limiter', '#ff9a80'], bog: ['Bogged', '#ff9a80'], spin: ['Wheelspin', '#ff9a80'] };
const say = (t, c, secs = 1.1) => { const d = race.drag; d.word = t; d.wc = c; d.wt = secs; };
function dragGo() {
  const d = race.drag, { c, s } = race.a; d.gone = true; d.re = d.clock; s.t = d.clock; const q = Sim.leave(c, s, d.rpm); d.grades.push(q); d.launchRpm = d.rpm; say(q === 'perfect' ? 'Perfect launch' : WORD[q][0], WORD[q][1]); d.shake = 1; burst(q === 'spin' ? 2600 : 900, 0.35, 0.5, 2); d.gas = false;
}
function dragTap() { // right button: launch, then shift
  const d = race?.drag; if (!race?.live || !d || race.dnf || race.a.s.done) return; const { c, s } = race.a;
  if (!d.gone) { if (d.foul) return; if (d.clock < 0) { d.foul = true; say('Red light. Held for half a second', '#ff5130', 2); burst(300, 0.3, 0.5, 2); return; } return dragGo(); }
  const q = Sim.shiftUp(c, s); if (!q) return; d.grades.push(q); say(...WORD[q]); d.shake = Math.max(d.shake, 0.6); d.bump = 1; burst(q === 'perfect' ? 1300 : 700, 0.08, 0.5, 3); if (q === 'perfect') pop(0.3);
}
function dragLeft(on) { const d = race?.drag; if (!race?.live || !d) return; if (!d.gone) d.gas = on; else race.a.s.nosOn = on && !!race.a.c.juice; $('dl').classList.toggle('on', on && (!d.gone || race.a.s.nosOn)); }
function runDrag(dt) {
  const d = race.drag, { a, o } = race, { c, s } = a, len = c.tr.len; const before = d.clock; d.clock += dt; d.wt = Math.max(0, d.wt - dt); d.shake = Math.max(0, d.shake - dt * 2.2); d.bump = Math.max(0, d.bump - dt * 5);
  for (const t of [-1.5, -1, -0.5, 0]) if (before < t && d.clock >= t) burst(t ? 700 : 1400, 0.12, 0.35, 12);
  if (!d.gone) { const j = 1 + (Sim.get(c.b, 'flywheel').j || 0) * 6, cap = c.lc ? Math.min(c.launch, c.limit) : c.limit; d.rpm += (d.gas ? 3300 / j : -2300 / j) * dt; if (d.rpm > cap) { d.rpm = cap - 60 - Math.random() * 140; if (!c.lc) s.harm += dt * 2; if (Math.random() < 0.3) pop(0.15); } d.rpm = Math.max(900 + Math.random() * 20, d.rpm); s.rpm = d.rpm; if (d.foul && d.clock >= 0.5) dragGo(); }
  const n = Math.max(1, Math.ceil(dt / 0.01)), h = dt / n;
  for (let i = 0; i < n; i++) {
    if (d.gone && !s.done) { if (race.dnf) { s.v = Math.max(0, s.v - 7 * h); s.s = Math.min(len - 1, s.s + s.v * h); s.nosOn = false; } else { Sim.step(c, s, h, 0); if (!d.sixty && s.s >= 18.29) d.sixty = s.t - d.re; if (!d.eighth && s.s >= 201.2) d.eighth = s.t - d.re; } }
    if (d.clock >= d.react && !o.s.done) { if (!d.them) { d.them = true; o.s.t = d.clock; } Sim.step(o.c, o.s, h, 0); }
    if (race.n++ % 10 === 0) { if (d.gone && !s.done && !race.dnf) a.tr.push([s.s, s.v]); if (d.them && !o.s.done) o.tr.push([o.s.s, o.s.v]); }
  }
  d.smoke += ((s.spinning && !s.done && d.gone ? 1 : 0) - d.smoke) * Math.min(1, dt * 8); S.wear = Math.min(100, race.wear0 + s.harm);
  if (S.wear >= 100 && !race.dnf) { race.dnf = true; say('Engine failure', '#ff5130', 9); race.why = Sim.pull(S.b).pts.reduce((x, p) => p.harm > x.harm ? p : x); pop(0.8); }
  const w = d.gone && s.g < 4 && c.win[s.g], inWin = d.gone ? w && !s.wait && s.v > 1 && s.rpm >= w.lo : Math.abs(d.rpm - c.ideal) < 300; if (inWin && !d.lit && d.gone) burst(2400, 0.05, 0.25, 14); d.lit = inWin;
  $('dr').textContent = d.gone ? s.g < 4 ? 'Shift' : 'Top gear' : 'Launch'; $('dr').classList.toggle('hit', d.gone ? !!inWin : d.clock >= 0); $('dr').disabled = d.gone && s.g > 3; $('dl').textContent = !d.gone ? 'Gas' : c.juice ? s.nos > 0 ? `Nitrous ${s.nos.toFixed(1)}` : 'Empty' : 'No nitrous'; $('dl').classList.toggle('gas2', d.gone && !!c.juice); $('dl').disabled = d.gone && (!c.juice || s.nos <= 0);
  if (s.done || race.dnf) { if (!d.end) { d.end = 1e-6; s.nosOn = false; $('dl').classList.remove('on'); if (!race.dnf) { const won = !o.s.done || s.t < o.s.t; say(won ? 'You win' : 'You lose', won ? '#8fe388' : '#ff5130', 9); } } d.end += dt; if (d.end > 1.5) { while (!o.s.done && o.s.t < 90) Sim.step(o.c, o.s, 0.02, 0); race.perfect = Sim.pass(S.b, race.r.track).t; document.body.classList.remove('drag'); return endRace(); } }
  hear(s.rpm, d.gone ? s.done ? 0.1 : s.thr : d.gas ? 0.7 : 0.1, s.spool * (c.turbo ? eff().boost : 0), S.view === 'race' && !race.dnf);
}
function drawDrag(g, w, h) {
  const d = race.drag, { a, o, r } = race, { c, s } = a, low = $('low').offsetHeight + 14, wide = w > h * 1.15, H = Math.round(wide ? h * 0.46 : (h - low) * 0.5), len = c.tr.len;
  Draw.drag(g, { x: 0, y: 0, w, h: H }, { len, you: { ...s, smoke: d.smoke }, them: { ...o.s, smoke: o.s.spinning && d.them && !o.s.done ? 0.8 : 0 }, name: nick(r), shake: calm ? 0 : d.shake + (s.nosOn && s.nos > 0 ? 0.35 : 0) });
  const bar = H + 14, X = m => 14 + clamp(m / len, 0, 1) * (w - 28); g.fillStyle = '#2f3536'; g.fillRect(14, bar - 2, w - 28, 4); for (const [q, col] of [[o.s.s, '#e8e2d2'], [s.s, '#ff5130']]) { Draw.circ(g, X(q), bar, 7); g.fillStyle = col; g.fill(); }
  if (d.clock < 1.1) { const y = 30; for (let i = 0; i < 4; i++) { Draw.circ(g, w / 2 + (i - 1.5) * 44, y, 16); const on = i < 3 ? d.clock >= -1.5 + i * 0.5 && d.clock < 0 : d.clock >= 0 && !d.foul, red = i === 3 && d.foul; g.fillStyle = red ? '#ff5130' : on ? i < 3 ? '#e3b04b' : '#8fe388' : '#262b2c'; g.fill(); g.strokeStyle = '#0d0f10'; g.lineWidth = 3; g.stroke(); } }
  const R = wide ? Math.min((h - H - 34) * 0.5, (w - 480) / 2, 150) : Math.min((h - low - H - 62) / 2, w * 0.36), cy = wide ? h - R - 8 : H + 54 + R, mx = Math.ceil((c.limit + 300) / 1000) * 1000, q = d.gone ? c.win[s.g] : { lo: c.ideal - 300, hi: c.ideal + 300 }; Draw.tach(g, w / 2, cy, R, { rpm: s.rpm, max: mx, limit: c.limit, lo: q?.lo, hi: q?.hi, gear: d.gone ? s.g + 1 : 'N', mph: mph(s.v), flash: d.lit });
  const hint = d.wt > 0 ? [d.word, d.wc] : !d.gone ? d.clock >= 0 ? ['Launch!', '#8fe388'] : [d.lit ? 'Hold it there' : c.lc && d.gas && c.launch < c.ideal - 300 && d.rpm > c.launch - 260 ? 'Launch control is set too low' : d.rpm < c.ideal ? 'Hold Gas' : 'Ease off the gas', C.ink] : null; if (hint) Draw.text(g, hint[0], w / 2, H + (wide ? 2 : 44), wide ? 24 : 26, hint[1], 'center', 700);
}
function racePanel(P, F, tab) {
  const r = rival(), t = TRACKS[r.track], done = race && !race.live && race.r.id === r.id;
  if (tab === 'Rivals') P.append(...RIVALS.map(x => !open(x) ? el('button', { className: 'opt', disabled: true }, el('b', { textContent: 'Locked' }), el('small', { textContent: `Beat ${RIVALS[RIVALS.indexOf(x) - 1].n} first. ${TRACKS[x.track].name}, ${cash(x.purse)} purse.` })) : el('button', { className: 'opt', 'aria-pressed': x.id === r.id, onclick: () => { S.rival = x.id; S.tab.race = 'Race'; if (race && !race.live) race = null; save(); panel(); } }, el('b', { textContent: x.n + (S.wins[x.id] ? ' (beaten)' : '') }), el('small', { textContent: `${LEVEL[oddsOf(x).level][0]}. ${isDrag(x) ? 'Drag race' : 'Road race'}, ${TRACKS[x.track].name}. ${x.car}.` + (career() ? ` Pays ${cash(purse(x))}.` : '') }))));
  if (race?.live) { P.append(h2(`${race.r.n}, ${TRACKS[race.r.track].name}`), el('p', { className: 'quote', textContent: `"${race.r.pre}"` }), el('div', { id: 'tele' }), note('Push takes more from the tires and runs hotter, with a risk of sliding in corners. Save short-shifts and cools the engine.')); return; }
  if (done && tab === 'Race') {
    const { a, o } = race, d = Math.abs(a.s.t - o.s.t); P.append(...(career() ? [el('p', { className: 'bonus', textContent: (race.won ? `${race.first ? 'First win' : 'Rematch purse'}: ${cash(race.pay)}` : 'No purse for second place') + (race.pb ? '. New personal best.' : '') })] : []), el('p', { className: 'res', textContent: race.dnf ? 'Did not finish' : race.won ? `You won by ${d.toFixed(2)} s` : `You lost by ${d.toFixed(2)} s` }), el('p', { className: 'quote', textContent: `${r.n}: "${race.won ? r.win : r.lose}"` }));
    if (!race.dnf && race.drag) { const D = race.drag, ET = a.s.t - D.re, over = ET - race.perfect; P.append(nums([[ET.toFixed(2) + ' s', 'your run'], [D.re.toFixed(2) + ' s', 'reaction'], [D.sixty.toFixed(2) + ' s', 'first 60 ft'], [Math.round(mph(a.s.v)) + ' mph', 'at the line'], [(o.s.t - D.react).toFixed(2) + ' s', nick(r) + "'s run"], [race.perfect.toFixed(2) + ' s', 'best this car can do']]), h2('Your driving'), ...D.grades.map((q, i) => el('div', { className: 'vs' }, el('b', { textContent: i ? `Shift to ${i + 1}` : 'Launch' }), el('span'), el('b', { textContent: WORD[q][0], style: `color:${WORD[q][1]}` }))), el('p', { style: 'margin:8px 0', textContent: race.won ? over < 0.12 ? 'That was everything the car had.' : `There is another ${over.toFixed(2)} s in this car.` : race.perfect + 0.2 < o.s.t ? `The car can win this. You left ${over.toFixed(2)} s on the strip.` : 'Even a perfect run would be too close to call. This one needs more car.' })); }
    if (!race.dnf) { if (!race.drag) P.append(nums([[a.s.t.toFixed(2) + ' s', 'your time'], [o.s.t.toFixed(2) + ' s', r.n], [Math.round(mph(a.s.v)) + ' mph', 'at the line'], [Math.round(a.s.T) + ' °C', 'coolant at finish']]));
      if (race.rep.length) { const m = race.rep[0].dt; P.append(h2(race.drag ? 'What holds the car back' : 'What cost you time'), ...race.rep.map(x => el('div', { className: 'bar' }, el('span', { textContent: x.n }), el('span', {}, el('i', { style: `width:${Math.max(3, x.dt / m * 100)}%` })), el('span', { textContent: x.dt.toFixed(2) + ' s' }))), note('Each figure comes from re-running this race at a steady pace with that one problem removed.')); const tip = { noSpin: 'Wheelspin: try stickier tires, a limited slip, or taller first gear.', noLag: 'Lag: a smaller turbo or a freer exhaust would wake it up sooner.', noSlip: 'The clutch cannot hold this torque.', noHeat: 'It got hot and pulled power. Look at cooling.', noMiss: 'It is dropping cylinders. Look at the ignition.' }[race.rep[0].id]; P.append(el('p', { style: 'margin:8px 0', textContent: tip })); }
      if (a.s.starve > 0.5) P.append(el('p', { style: 'margin:8px 0', textContent: `The oil pickup ran dry for ${a.s.starve.toFixed(1)} s in corners and wore the engine. A better pan fixes it.` })); if (a.s.axle > 0.3) P.append(el('p', { style: 'margin:8px 0', textContent: 'The axles are past their rating. Every launch is twisting them.' })); if (a.s.shaft > 0.3) P.append(el('p', { style: 'margin:8px 0', textContent: 'The driveshaft is past its rating in the low gears.' })); if (a.s.crunch > 0.5) P.append(el('p', { style: 'margin:8px 0', textContent: 'The gearbox is past its torque rating and getting worse.' })); if (a.slides) P.append(note(`You also slid wide ${a.slides} ${a.slides > 1 ? 'times' : 'time'} while pushing.`)); }
  }
  F.append(el('button', { className: 'go', textContent: live.blown ? 'Rebuild the engine first' : done ? 'Race again' : `Race ${r.n}` + (career() ? ` for ${cash(purse(r))}` : ''), disabled: live.blown, onclick: startRace }));
  if (tab === 'Race' && !done) P.append(el('p', { className: 'res', textContent: r.n }), el('p', { className: 'quote', textContent: `"${r.pre}"` }), ...brokeHelp(), ready(r), nums([[t.name, t.sub + ', ' + Math.round(t.len) + ' m'], [r.car, 'their car'], ...(career() ? [[cash(purse(r)), S.wins[r.id] ? 'rematch purse' : 'first win purse']] : []), ...(me().best[r.track] ? [[me().best[r.track].toFixed(2) + ' s', 'your best here']] : [])]));
}

