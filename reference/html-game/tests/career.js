const S = require('../game/sim.js');
const P = S.PARTS, f = (x, n = 1) => x.toFixed(n);
const path = 'ignition3 exhaust1 induction1 tires5 weight1 diff2 brakes2 arms1 bars1 pump1 injectors1 ecu1 cams1 springs1 gasket1 fuel1 gearbox1 axles1 shaft1 clutch1 cooling1 ignition1 exman1 induction2 wastegate1 intercooler1 tires1 dampers1 arms2 bars2 oiling1 rods1 pistons1 diff1 axles2 induction3 exhaust2 throttle1 injectors3 brakes1 head1 ecu2 pump2 injectors2 clutch2 wastegate2 ignition2 induction6 rods2 throttle2 weight2 tires2 gearbox2 aero1 fuel2 exman2 cams4 crank2 head2 intercooler3 oiling2 induction7 springs2 gearbox3 weight3'
  .split(' ').map(x => [x.match(/[a-z]+/)[0], Number(x.match(/[0-9]/)[0])]);
const b = S.stock();
let money = 300, races = 0, ri = 0, bi = 0, sp = 0;
const log = [], board = [140, 170, 200, 250, 300, 350, 400, 500, 600], pay = [150, 250, 400, 600, 900, 1200, 1600, 2500, 4000];
function tune() {
  const L = S.limits(b), t = b.tune;
  Object.assign(t, b.parts.dampers ? { sF: 60, sR: 66, bF: 20, bR: 24, hF: -25, hR: -22, dF: 66, dR: 66, cF: -2.8, cR: -1.7, caster: 7 } : { cF: -2.2, cR: -1.5, bR: 14, sF: 30, sR: 30 });
  let best = -1, bt = null;
  for (const bo of [6, 8, 10, 12, 14, 16, 18, 20, 22, 25, 28]) for (const ti of [-4, -2, 0, 2]) for (const li of [6400, 7000, 7600, 8200]) {
    if ((bo > L.boost[1] && bo > 6) || li > L.limit[1] + 200) continue;
    Object.assign(t, { boost: bo, timing: ti, limit: li, afr: b.parts.induction > 1 ? 11.8 : 12.8 });
    const d = S.pull(b); if (Math.max(...d.pts.map(p => p.harm)) > 0.6) continue;
    const top = d.pts.slice(-25).reduce((a, p) => a + p.whp, 0) / 25; if (top > best) { best = top; bt = { ...t }; }
  }
  if (bt) b.tune = bt;
  const r = S.RIVALS[Math.min(ri, 7)];
  if (b.parts.gearbox) { let m = 1e9, mf = 4.08; for (const fd of [3.1, 3.5, 3.9, 4.3, 4.7]) { b.tune.fd = fd; const x = S.run(b, r.track, 0.96).t; if (x < m) { m = x; mf = fd; } } b.tune.fd = mf; }
  return S.pull(b).hp.whp;
}
let hp = tune();
function pays() { while (bi < board.length && hp >= board[bi]) { money += pay[bi]; log.push('   board ' + board[bi] + ' +$' + pay[bi]); bi++; } }
function challenge() {
  while (ri < 8) {
    const r = S.RIVALS[ri], a = S.run(b, r.track, 0.96), o = S.run(r.b, r.track, r.drv);
    if (a.t >= o.t || a.harm > 60) return;
    races++; money += r.purse; ri++; log.push('== race ' + races + ': beat ' + r.id + ' ' + f(a.t, 2) + ' vs ' + f(o.t, 2) + ' +$' + r.purse + ' wear ' + f(a.harm) + ' spent ' + sp); hp = tune();
  }
}
challenge();
for (const [k, i] of path) {
  if (ri > 7) break;
  const c = P[k].opts[i].$; let g = 0;
  while (money < c) { races++; g++; money += ri ? Math.round(Math.max(...S.RIVALS.slice(0, ri).map(r => { const o = S.odds(b, r); return o.pct > 0 ? r.purse * S.rematch(o.pct) : 0; }))) || 50 : 100; if (races > 400) { console.log(log.join('\n'), 'STUCK', k, i, money); process.exit(); } }
  money -= c; sp += c; S.swap(b, k, i); const h0 = hp; hp = tune();
  log.push('r' + races + (g ? ' (' + g + ' grind)' : '') + ' ' + P[k].opts[i].n + ' $' + c + '  ' + f(h0, 0) + ' to ' + f(hp, 0) + ' whp, left ' + money);
  pays(); challenge();
}
console.log(log.join('\n')); console.log('rivals beaten', ri, 'races', races);
{ const r = S.RIVALS[7], a = S.run(b, r.track, 0.96), o = S.run(r.b, r.track, r.drv); console.log('final', sp, a.t, a.harm, a.starve, 'mother', o.t, 'big', S.run(S.PRESETS[3].b, r.track, 0.96).t, JSON.stringify(S.report(b, r.track, 0.96))); }
