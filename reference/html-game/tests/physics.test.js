// Fast checks of the physics, without a browser. Run with: npm test
const test = require('node:test'), assert = require('node:assert'), S = require('../game/sim.js');
const bare = id => S.PRESETS.find(p => p.id === id).b;
test('stock car makes about 117 wheel horsepower', () => assert.ok(Math.abs(S.pull(S.stock()).hp.whp - 117) < 2));
test('every single part gives finite, positive power', () => { for (const k in S.PARTS) S.PARTS[k].opts.forEach((o, i) => { const b = S.stock(); b.parts[k] = i; const h = S.pull(b).hp.whp; assert.ok(Number.isFinite(h) && h > 20 && h < 2000, `${k} ${i}: ${h}`); }); });
test('every rival finishes their race', () => { for (const r of S.RIVALS) { const t = S.run(r.b, r.track, r.drv).t; assert.ok(Number.isFinite(t) && t > 5 && t < 200, `${r.id}: ${t}`); } });
test('the big build beats stock on every track', () => { for (const t in S.TRACKS) assert.ok(S.run(bare('big'), t, 0.96).t < S.run(S.stock(), t, 0.96).t, t); });
test('cold engines crank slower, take longer and idle higher', () => { const b = S.stock(), hot = S.startup(b, 88), cold = S.startup(b, -10); assert.ok(cold.rpm < hot.rpm && cold.secs > hot.secs && cold.idle > hot.idle); });
test('worn plugs give a weak spark and fresh ones do not', () => { const b = S.stock(); assert.ok(S.spark(b).some(v => v < 1)); b.parts.ignition = 3; assert.ok(S.spark(b).every(v => v >= 1)); });
