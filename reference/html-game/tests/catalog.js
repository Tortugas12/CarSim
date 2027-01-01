const S=require('../game/sim.js');const f=(x,n=2)=>x.toFixed(n);
let n=0;for(const k in S.PARTS)n+=S.PARTS[k].opts.length;console.log(Object.keys(S.PARTS).length,'slots',n,'options');for(const t in S.TRACKS)console.log(t,S.TRACKS[t].len,'minR',f(1/Math.max(...S.TRACKS[t].k.map(Math.abs)),0));
const cost=b=>Object.keys(b.parts).reduce((a,k)=>a+S.PARTS[k].opts[b.parts[k]].$,0);
for(const p of [...S.PRESETS,...S.RIVALS]){const d=S.pull(p.b),c=S.chassis(p.b),mx=k=>Math.max(...d.pts.map(q=>q[k]));
console.log(p.id.padEnd(7),'$'+cost(p.b),'whp',f(d.hp.whp,0),'@',d.hp.rpm,'tq',f(d.tq.wtq*.7376,0),'kn',f(mx('knock'),1),'ms',f(mx('miss')),'lam',f(mx('lam')),'rod',f(mx('rodLoad')),'lift',f(mx('lift')),'harm',f(mx('harm'),1),'duty',f(mx('duty'),0),'pump',f(mx('pumpPct'),0),'flo',f(mx('flo')),'lat',f(c.lat),f(c.bal,3),
 ...Object.keys(S.TRACKS).map(t=>{const r=S.run(p.b,t,p.drv||.96);return (p.track===t?'*':'')+t+f(r.t,1)+'/h'+f(r.harm,0)+(r.starve?'s':'')}))}
