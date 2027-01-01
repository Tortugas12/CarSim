// Side and top engine views, part artwork and the delivery crate. Uses helpers from draw.js.
// Each engine view returns anchors: where every part sits on screen, so the page can point at it.
const Views = (() => {
  const { C, text, circ, T, puffs, shock } = Draw, TAU = Math.PI * 2, D = Math.PI / 180, EDGE = '#0d0f10';
  const TIERS = [['Stock', '#8a7462'], ['Street', '#b9bfbd'], ['Sport', '#e3b04b'], ['Race', '#b9a5e0']];
  const tier = (slot, i) => { const $ = PARTS[slot].opts[i].$, r = [...PARTS[slot].opts].map(o => o.$).sort((a, b) => a - b), k = r.indexOf($); return $ === 0 ? 0 : k === r.length - 1 ? 3 : k <= (r.length - 1) / 2 ? 1 : 2; };
  const col = (b, slot) => TIERS[tier(slot, b.parts[slot])][1];
  const SEQ = [0, 540, 180, 360]; // firing order 1-3-4-2
  const lift = (a, o, c) => { const x = (a - o) / (c - o); return x > 0 && x < 1 ? Math.sin(x * Math.PI) ** 1.4 : 0; };
  const box = (g, x, y, w, h, r, fill, lw = 3) => { g.beginPath(); g.roundRect(x, y, w, h, r); g.fillStyle = fill; g.fill(); if (lw) { g.strokeStyle = EDGE; g.lineWidth = lw; g.stroke(); } };
  const grad = (g, x0, y0, x1, y1, c) => { const l = g.createLinearGradient(x0, y0, x1, y1); c.forEach((q, i) => l.addColorStop(i / (c.length - 1), q)); return l; };
  const pipe = (g, pts, d, c) => { const p = () => { g.beginPath(); g.moveTo(pts[0][0], pts[0][1]); for (let i = 1; i < pts.length; i += 3) g.bezierCurveTo(...pts[i], ...pts[i + 1], ...pts[i + 2]); }; g.lineCap = 'round'; p(); g.strokeStyle = EDGE; g.lineWidth = d * 2 + 6; g.stroke(); p(); g.strokeStyle = c; g.lineWidth = d * 2; g.stroke(); p(); g.strokeStyle = 'rgba(255,255,255,.17)'; g.lineWidth = d * 0.5; g.stroke(); };
  function enter(g, b, W, H) { const s = Math.min(b.w / W, b.h / H), x = b.x + (b.w - W * s) / 2, y = b.y + (b.h - H * s) / 2; g.save(); g.translate(x, y); g.scale(s, s); g.lineJoin = 'round'; return (px, py) => [x + px * s, y + py * s]; }
  const hotCol = L => { const q = Math.max(0, Math.min(1, L.egt)); return `rgb(${Math.round(125 + 120 * q)},${Math.round(105 - 10 * q)},${Math.round(95 - 55 * q)})`; };

  function side(g, bx, b, L) {
    const at = enter(g, bx, 780, 530), A = {}, P = k => Sim.get(b, k), cx = i => 196 + i * 112, deck = 176, cy = 396, R = 46 * (1 + (P('crank').d - 1) * 1.6), rod = 140, H = 44;
    const jig = L.jx * L.shake; g.translate(jig, jig);
    T('cooling'); // Radiator and fan
    const rw = [18, 26, 34, 44][b.parts.cooling], wt = Math.max(0, Math.min(1, (L.T - 80) / 45)); box(g, 44 - rw, 110, rw, 250, 4, col(b, 'cooling')); g.strokeStyle = EDGE; g.lineWidth = 1.5; for (let y = 120; y < 356; y += 8) { g.beginPath(); g.moveTo(46 - rw, y); g.lineTo(42, y); g.stroke(); }
    pipe(g, [[44, 130], [80, 120], [90, 132], [132, 132]], 8, `rgb(${Math.round(70 + 185 * wt)},${Math.round(150 - 80 * wt)},${Math.round(165 - 115 * wt)})`);
    g.save(); g.translate(62, 236); const fan = Math.abs(Math.sin(L.turbine * 1.7)) * 62 + 8; g.fillStyle = '#25292a'; g.fillRect(-3, -fan, 6, fan * 2); g.restore(); g.fillStyle = '#596061'; g.fillRect(65, 228, 46, 16);
    if (P('cooling').cool >= 3) box(g, 12, 376, 40, 54, 4, '#8d9492');
    T('gearbox'); // Gearbox, clutch, flywheel
    g.beginPath(); g.moveTo(612, 300); g.lineTo(690, 338); g.lineTo(778, 344); g.lineTo(778, 440); g.lineTo(690, 446); g.lineTo(612, 484); g.closePath(); g.fillStyle = grad(g, 0, 300, 0, 484, ['#5d6465', '#a5acaa', '#4a5253']); g.fill(); g.strokeStyle = EDGE; g.lineWidth = 4; g.stroke(); box(g, 700, 362, 70, 62, 6, '#1a1e1f'); for (let i = 0; i < 4; i++) { const h = [52, 44, 36, 30][i]; box(g, 707 + i * 15, 393 - h / 2, 11, h, 2, col(b, 'gearbox'), 2); }
    T('flywheel'); const fl = [20, 13, 9][b.parts.flywheel]; box(g, 592, cy - 86, fl, 172, 3, col(b, 'flywheel')); T('clutch'); const discs = [1, 1, 2, 3][b.parts.clutch]; for (let i = 0; i < discs; i++) box(g, 596 + fl + i * 11, cy - 66, 7, 132, 2, col(b, 'clutch'), 2);
    T(); // Block, sump
    box(g, 130, deck, 456, 264, 8, grad(g, 0, deck, 0, 440, ['#6a7273', '#4a5253', '#3a4142']), 4);
    const dry = b.parts.oiling === 2; T('oiling'); g.beginPath(); g.moveTo(136, 440); g.lineTo(580, 440); if (dry) { g.lineTo(580, 462); g.lineTo(136, 462); } else { g.lineTo(570, 466); g.lineTo(380, 470); g.lineTo(360, 516); g.lineTo(170, 516); g.lineTo(150, 468); } g.closePath(); g.fillStyle = '#2f3435'; g.fill(); g.strokeStyle = EDGE; g.lineWidth = 4; g.stroke();
    g.fillStyle = L.harm > 45 ? '#4a3420' : '#a9782f'; if (!dry) { const t = Math.sin(L.turbine * 0.5) * 3; g.beginPath(); g.moveTo(166, 488 + t); g.lineTo(366, 488 - t); g.lineTo(357, 511); g.lineTo(174, 511); g.closePath(); g.fill(); if (b.parts.oiling) { g.fillStyle = C.gold; for (const x of [215, 265, 315]) g.fillRect(x, 474, 5, 38); } } else { g.fillRect(144, 450, 428, 8); box(g, 62, 440, 56, 74, 10, C.gold); pipe(g, [[118, 474], [130, 474], [130, 462], [140, 458]], 5, '#8d9492'); }
    T('crank'); // Crank centerline
    box(g, 92, cy - 11, 506, 22, 4, '#8d9492'); const cc = col(b, 'crank');
    for (let i = 0; i < 4; i++) {
      const a = (L.angle + 720 - SEQ[i]) % 720, th = a * D, x = cx(i), pin = cy - (R * Math.cos(th) + Math.sqrt(rod * rod - (R * Math.sin(th)) ** 2)) + (46 - R) * -0.2, py = cy - R * Math.cos(th), crown = pin - 34, dead = L.dead[i] > 0.3;
      T(); g.fillStyle = '#101213'; g.fillRect(x - H - 5, deck + 3, H * 2 + 10, 182); g.fillStyle = '#c9cecb'; g.fillRect(x - H - 5, deck + 3, 5, 168); g.fillRect(x + H, deck + 3, 5, 168);
      if (a < 150 && !dead && !L.nofire) { g.fillStyle = `rgba(${L.lean ? '150,190,255' : `255,${Math.round(210 - a * 0.9)},${Math.round(130 - a * 0.7)}`},${(1 - a / 150) * (0.35 + 0.65 * L.load)})`; g.fillRect(x - H, deck + 3, H * 2, crown - deck); } else if (a > 345 && a < 720) { g.fillStyle = 'rgba(127,208,214,.22)'; g.fillRect(x - H, deck + 3, H * 2, crown - deck); } else if (a >= 150 && a <= 375) { g.fillStyle = 'rgba(190,96,52,.28)'; g.fillRect(x - H, deck + 3, H * 2, crown - deck); }
      T('crank'); // webs and counterweights, then journal, rod, piston
      for (const k of [-1, 1]) { const wx = x + k * 24 - 8; box(g, wx, Math.min(py - 14, cy - 14), 16, Math.abs(py - cy) + 28, 5, cc); box(g, wx - 1, cy + (py > cy ? -60 : 12), 18, 48, 5, cc); }
      box(g, x - 18, py - 12, 36, 24, 4, '#e3e6e2'); T('rods'); g.fillStyle = col(b, 'rods'); g.strokeStyle = EDGE; g.lineWidth = 3; g.beginPath(); g.moveTo(x - 11, pin); g.lineTo(x + 11, pin); g.lineTo(x + 15, py); g.lineTo(x - 15, py); g.closePath(); g.fill(); g.stroke(); box(g, x - 17, py - 15, 34, 30, 8, col(b, 'rods'));
      T('pistons'); const pc = b.parts.pistons ? ['#8e9796', '#f0f2ee', '#8e9796'] : ['#77706a', '#b9b1a8', '#77706a']; box(g, x - H + 1, crown, H * 2 - 2, 62, 5, grad(g, x - H, 0, x + H, 0, pc)); g.fillStyle = '#25292a'; for (const y of [8, 16, 24]) g.fillRect(x - H + 1, crown + y, H * 2 - 2, 3); circ(g, x, pin + 4, 8); g.fillStyle = '#596061'; g.fill();
      T(); const dd = L.dead[i]; if (dd > 0.05) { g.fillStyle = `rgba(150,190,200,${0.55 * dd})`; g.fillRect(x - H, deck + 3, H * 2, Math.max(0, crown - deck - 3)); g.fillStyle = `rgba(200,240,245,${dd})`; for (let j = 0; j < 8; j++) { circ(g, x - 34 + (j * 29) % 70, deck + 10 + (j * 41 + L.clock * 50) % Math.max(14, crown - deck - 12), 3.5); g.fill(); } g.strokeStyle = `rgba(255,81,48,${dd})`; g.lineWidth = 7; g.strokeRect(x - H - 5, deck, H * 2 + 10, 186); }
      if (L.knock > 0.5 && a < 200 && !dead) shock(g, x + (i % 2 ? 20 : -20), Math.max(deck + 18, crown - 10), 15 + a * 0.13, L.clock, Math.min(1, 1.2 - a / 200));
      if (L.blown && i === 2) { box(g, x - 30, cy - 76, 60, 44, 4, '#0a0b0b'); g.save(); g.translate(x, cy - 52); g.rotate(0.9); box(g, -8, -44, 16, 80, 4, col(b, 'rods')); g.restore(); }
    }
    T(); for (let i = 0; i < 5; i++) box(g, 140 + i * 112 - 14, cy - 20, 28, 40, 5, '#737b7b');
    T('gasket'); // Head, valves, cam
    g.fillStyle = b.parts.gasket ? col(b, 'gasket') : '#38302a'; g.fillRect(130, deck - 5, 456, 7); T('head'); box(g, 130, 84, 456, 88, 6, grad(g, 0, 84, 0, 172, ['#c3c9c6', '#8a9290']), 4);
    T('gasket'); if (b.parts.gasket === 1 || b.parts.gasket === 2) { g.fillStyle = C.gold; for (let i = 0; i < 5; i++) g.fillRect(137 + i * 112, 92, 6, 96); }
    T('cams'); const cam = P('cams'), lb = [8, 11, 14, 17, 12][b.parts.cams], camc = b.parts.cams ? col(b, 'cams') : '#9aa19f';
    box(g, 118, 60, 470, 12, 4, '#a5acaa', 2);
    for (let i = 0; i < 4; i++) for (const [k, o, c, pk] of [[-1, 345, 590, 467], [1, 130, 375, 252]]) {
      const a = (L.angle + 720 - SEQ[i]) % 720, v = lift(a, o, c) * cam.lift * 0.8 + (L.flo > 0.05 ? L.fr * L.flo * 7 : 0), x = cx(i) + k * 21, n = Math.cos((a - pk) / 2 * D) * lb;
      T('head'); g.strokeStyle = '#e9ece8'; g.lineWidth = 4; g.beginPath(); g.moveTo(x, 84 + v); g.lineTo(x, 166 + v); g.stroke(); box(g, x - 15, 164 + v, 30, 6, 3, k > 0 ? '#d2a58c' : '#e9ece8', 2);
      T('springs'); g.strokeStyle = b.parts.springs ? col(b, 'springs') : '#6d5d50'; g.lineWidth = 3.5; g.beginPath(); for (let j = 0; j <= 7; j++) g[j ? 'lineTo' : 'moveTo'](x + (j % 2 ? 10 : -10), 88 + v + (44 - v) * j / 7); g.stroke();
      T('cams'); box(g, x - 9, 66 - 12 + Math.min(0, n), 18, 24 + Math.abs(n), 7, camc, 2);
    }
    T(); g.beginPath(); g.moveTo(126, 84); g.lineTo(126, 44); g.quadraticCurveTo(126, 28, 142, 28); g.lineTo(574, 28); g.quadraticCurveTo(590, 28, 590, 44); g.lineTo(590, 84); g.strokeStyle = EDGE; g.lineWidth = 13; g.stroke(); g.strokeStyle = '#c23a20'; g.lineWidth = 7; g.stroke();
    T('ignition'); for (let i = 0; i < 4; i++) { const x = cx(i); if (b.parts.ignition === 1 || b.parts.ignition === 2) box(g, x - 10, 6, 20, 30, 4, col(b, 'ignition')); else { g.strokeStyle = '#4a4038'; g.lineWidth = 6; g.beginPath(); g.moveTo(x, 28); g.quadraticCurveTo(x - 10, 4, 580, 10); g.stroke(); } g.fillStyle = '#f3efe4'; g.fillRect(x - 4, 36, 8, 112); g.fillStyle = '#7f8886'; g.fillRect(x - 6, 142, 12, 26); }
    T(); // Timing drive
    g.strokeStyle = '#2a2e2f'; g.lineWidth = 9; g.strokeRect(104, 66, 14, cy - 66); g.setLineDash([5, 5]); g.lineDashOffset = -L.turbine * 30; g.strokeStyle = '#a5acaa'; g.lineWidth = 4; g.strokeRect(104, 66, 14, cy - 66); g.setLineDash([]); g.lineDashOffset = 0;
    T('camgears'); box(g, 102, 38, 18, 58, 4, b.parts.camgears ? C.gold : '#737b7b'); T(); box(g, 100, cy - 24, 22, 48, 4, '#737b7b'); box(g, 78, cy - 40, 18, 80, 5, '#3a4041');
    T('induction'); if (P('induction').sup) { box(g, 76, 150, 20, 64, 5, '#3a4041'); g.strokeStyle = '#1a1e1f'; g.lineWidth = 5; g.strokeRect(74, 152, 2, cy - 130); }
    T(); for (let i = 0; i < 4; i++) if (L.dead[i] > 0.05) { const x = cx(i); g.strokeStyle = `rgba(255,81,48,${L.dead[i]})`; g.lineWidth = 7; g.beginPath(); g.moveTo(x - 13, 146); g.lineTo(x + 13, 172); g.moveTo(x + 13, 146); g.lineTo(x - 13, 172); g.stroke(); }
    if (L.lifted) for (const x of [170, 300, 430, 560]) puffs(g, x, deck - 2, (x - 365) * 0.25, -120, 7, 24, '235,240,240', L.clock + x, 0.75);
    if (L.hot) puffs(g, 34, 112, 34, -110, 9, 24, '235,240,240', L.clock * 0.8, 0.7);
    if (L.slipping) { puffs(g, 622, cy - 66, 24, -120, 8, 20, '150,140,130', L.clock, 0.7); g.fillStyle = `rgba(255,140,40,${0.35 + 0.3 * L.fr})`; g.fillRect(608, cy - 68, 26, 136); }
    Object.assign(A, { cyl: [0, 1, 2, 3].map(i => at(cx(i), 210)), pistons: at(cx(0), 210), rods: at(cx(1), 300), crank: at(cx(2), cy), oiling: at(dry ? 90 : 260, 490), gasket: at(560, deck), cams: at(cx(3) + 20, 62), camgears: at(111, 66), springs: at(cx(0) - 21, 108), head: at(cx(2), 156), ignition: at(cx(1), 24), cooling: at(32, 220), flywheel: at(600, cy - 60), clutch: at(624, cy + 40), gearbox: at(735, 392) });
    g.restore(); return A;
  }

  function top(g, bx, b, L) {
    const at = enter(g, bx, 780, 530), A = {}, P = k => Sim.get(b, k), tb = P('induction'), cx = i => 232 + i * 100, hot = hotCol(L), jig = L.jx * L.shake; g.translate(jig, jig);
    const tx = 520, ty = 436, tr = (tb.sz || 0) * 0.72, ed = [11, 14, 18, 21][b.parts.exhaust], al = '#99a2a0';
    T('cooling'); // Radiator, intercooler
    box(g, 62, 60, [14, 20, 26, 32][b.parts.cooling], 400, 4, col(b, 'cooling')); g.strokeStyle = EDGE; g.lineWidth = 1.5; for (let y = 72; y < 456; y += 9) { g.beginPath(); g.moveTo(63, y); g.lineTo(62 + [14, 20, 26, 32][b.parts.cooling], y); g.stroke(); }
    T('intercooler'); const ic = b.parts.intercooler, boost = tb.turbo || tb.sup; if (ic && boost) { const iw = [0, 22, 32, 26][ic]; box(g, 50 - iw, 90, iw, 340, 4, col(b, 'intercooler')); for (let y = 104; y < 426; y += 12) { g.beginPath(); g.moveTo(51 - iw, y); g.lineTo(49, y); g.stroke(); } }
    // Cold side pipes
    if (boost) { if (ic) { pipe(g, [[tb.sup ? 150 : tx - tr, tb.sup ? 380 : ty + 20], [300, 510], [110, 520], [36, 424]], 11, al); pipe(g, [[36, 96], [40, 20], [90, 40], [150, 78]], 11, al); } else pipe(g, [[tb.sup ? 150 : tx - tr, tb.sup ? 360 : ty + 10], [330, 500], [110, 480], [122, 300], [122, 200], [110, 78], [150, 78]], 11, '#b5775f'); }
    T('exman'); // Exhaust manifold
    const em = b.parts.exman, ex = boost && tb.turbo ? [tx, ty] : [560, 430];
    if (em === 0) { for (let i = 0; i < 4; i++) { g.fillStyle = EDGE; g.fillRect(cx(i) - 17, 318, 34, 44); g.fillStyle = hot; g.fillRect(cx(i) - 14, 318, 28, 44); } box(g, 206, 350, 360, 30, 12, hot); pipe(g, [[545, 366], [565, 372], [565, 390], [ex[0], ex[1]]], 13, hot); }
    else for (let i = 0; i < 4; i++) pipe(g, [[cx(i), 322], [cx(i), 372 + (3 - i) * (em === 2 ? 20 : 8)], [cx(i) + (em === 2 ? 20 : 70), 430 + (em === 2 ? (1.5 - i) * 9 : 0)], [ex[0] - 10, ex[1] - 6 + i * 4]], em === 2 ? 10 : 9, hot);
    T('exhaust'); pipe(g, [[ex[0], ex[1]], [620, ex[1]], [680, 470], [778, 470]], ed, b.parts.exhaust ? col(b, 'exhaust') : '#7a4b33');
    T('gearbox'); // Block, gearbox
    g.beginPath(); g.moveTo(594, 186); g.lineTo(660, 222); g.lineTo(778, 228); g.lineTo(778, 300); g.lineTo(660, 306); g.lineTo(594, 336); g.closePath(); g.fillStyle = grad(g, 0, 186, 0, 336, ['#4a5253', '#a5acaa', '#4a5253']); g.fill(); g.strokeStyle = EDGE; g.lineWidth = 4; g.stroke();
    T(); box(g, 168, 190, 430, 144, 8, '#5d6465', 4); box(g, 178, 200, 410, 124, 14, '#c23a20', 4); box(g, 192, 212, 382, 100, 8, '#191d1e');
    // Cams through the open cover
    const cam = P('cams'), cc = b.parts.cams ? col(b, 'cams') : '#9aa19f', lb = [6, 8, 10, 12, 9][b.parts.cams]; for (const [y, pk] of [[232, 467], [292, 252]]) { T('cams'); box(g, 186, y - 6, 392, 12, 4, '#a5acaa', 2); for (let i = 0; i < 4; i++) for (const k of [-1, 1]) { const a = (L.angle + 720 - SEQ[i]) % 720, n = Math.sin((a - pk) / 2 * D) * lb; box(g, cx(i) + k * 20 - 8, y - 11 + Math.min(0, n), 16, 22 + Math.abs(n), 6, cc, 2); } T('camgears'); box(g, 184, y - 19, 12, 38, 3, b.parts.camgears ? C.gold : '#737b7b', 2); }
    T('ignition'); for (let i = 0; i < 4; i++) { const f = L.lamps[i], dead = L.dead[i] > 0.3; circ(g, cx(i), 262, 15); g.fillStyle = dead ? C.red : `rgb(${40 + 215 * f},${44 + 130 * f},${46 + 20 * f})`; g.fill(); g.strokeStyle = EDGE; g.lineWidth = 2; g.stroke(); if (b.parts.ignition === 1 || b.parts.ignition === 2) box(g, cx(i) - 9, 251, 18, 22, 4, col(b, 'ignition'), 2); else { circ(g, cx(i), 262, 7); g.fillStyle = '#f3efe4'; g.fill(); g.strokeStyle = '#4a4038'; g.lineWidth = 5; g.beginPath(); g.moveTo(cx(i), 262); g.quadraticCurveTo(cx(i) + 30, 240, 590, 258); g.stroke(); } }
    T('manifold'); // Intake manifold, rail, injectors
    const itb = tb.itb, sh = b.parts.manifold === 1 ? 26 : b.parts.manifold === 2 ? -22 : 8, mc = b.parts.manifold ? col(b, 'manifold') : '#7d8583';
    for (let i = 0; i < 4; i++) { const x = cx(i); if (itb) { T('induction'); box(g, x - 18, 110, 36, 90, 6, col(b, 'induction')); circ(g, x, 108, 24); g.fillStyle = '#dfe3df'; g.fill(); g.strokeStyle = EDGE; g.lineWidth = 3; g.stroke(); circ(g, x, 108, 15); g.fillStyle = '#111415'; g.fill(); g.save(); g.translate(x, 108); g.scale(1, 1 - 0.85 * L.thr); circ(g, 0, 0, 14); g.fillStyle = '#737b7b'; g.fill(); g.restore(); } else pipe(g, [[x, 96 + sh], [x, 130], [x, 160], [x, 196]], b.parts.manifold === 3 ? 15 : 12, mc); }
    if (!itb) { box(g, 176, 50 + sh, 410, 52, b.parts.manifold === 3 ? 6 : 24, grad(g, 0, 50 + sh, 0, 102 + sh, ['#5d6465', mc, '#5d6465']), 4); T('throttle'); const td = [17, 21, 26][b.parts.throttle]; pipe(g, [[150, 78], [160, 78], [166, 76 + sh], [180, 76 + sh]], td - 4, al); box(g, 140, 78 - td, 26, td * 2, 5, b.parts.throttle ? col(b, 'throttle') : '#737b7b'); g.save(); g.translate(153, 78); g.rotate((1 - L.thr) * 75 * D); g.fillStyle = C.ink; g.fillRect(-td + 5, -2, td * 2 - 10, 4); g.restore(); }
    T('pump'); box(g, 196, 158, 380, 12, 5, b.parts.pump ? col(b, 'pump') : '#596061'); T('injectors'); const ij = [7, 9, 11, 10, 13][b.parts.injectors]; for (let i = 0; i < 4; i++) box(g, cx(i) + 20 - ij / 2, 166, ij, 30, 3, ['#8a8f8d', '#3f8fd0', '#d13fa0', '#58b368', '#b9a5e0'][b.parts.injectors], 2); T('pump'); pipe(g, [[576, 164], [640, 160], [660, 150], [700, 150]], 4, b.parts.pump ? C.cool : '#596061');
    T('induction'); // Filter, turbo or supercharger
    if (tb.turbo) {
      circ(g, tx, ty, tr + 9); g.fillStyle = hot; g.fill(); g.strokeStyle = EDGE; g.lineWidth = 4; g.stroke(); circ(g, tx - tr * 0.55, ty + 8, tr); g.fillStyle = grad(g, tx - tr * 1.6, 0, tx + tr, 0, ['#d5d9d6', '#8d9492']); g.fill(); g.stroke(); circ(g, tx - tr * 0.55, ty + 8, tr * 0.6); g.fillStyle = '#111415'; g.fill(); g.save(); g.translate(tx - tr * 0.55, ty + 8); g.rotate(L.turbine); g.strokeStyle = '#e9ece8'; g.lineWidth = 3; for (let i = 0; i < 9; i++) { const q = i * TAU / 9; g.beginPath(); g.moveTo(0, 0); g.quadraticCurveTo(Math.cos(q + 0.2) * tr * 0.35, Math.sin(q + 0.2) * tr * 0.35, Math.cos(q + 0.6) * tr * 0.54, Math.sin(q + 0.6) * tr * 0.54); g.stroke(); } circ(g, 0, 0, 5); g.fillStyle = tb.bb ? '#b9a5e0' : C.gold; g.fill(); g.restore();
      T('wastegate'); const ext = b.parts.wastegate === 2; if (ext) { pipe(g, [[tx + 14, ty - 18], [tx + 40, ty - 50], [tx + 60, ty - 50], [tx + 74, ty - 50]], 7, hot); circ(g, tx + 84, ty - 50, 17); g.fillStyle = '#b9a5e0'; g.fill(); g.strokeStyle = EDGE; g.lineWidth = 3; g.stroke(); } else { circ(g, tx + tr + 22, ty - 26, 11); g.fillStyle = b.parts.wastegate ? '#b9bfbd' : '#8a7462'; g.fill(); g.strokeStyle = EDGE; g.lineWidth = 3; g.stroke(); }
      A.wastegate = ext ? at(tx + 84, ty - 50) : at(tx + tr + 22, ty - 26); A.induction = at(tx - tr * 0.55, ty + 8);
    } else if (tb.sup) { box(g, 106, 350, 90, 62, 12, grad(g, 0, 350, 0, 412, ['#d5d9d6', '#8d9492'])); circ(g, 130, 381, 19); g.fillStyle = '#111415'; g.fill(); g.save(); g.translate(130, 381); g.rotate(L.turbine); g.strokeStyle = C.ink; g.lineWidth = 3; for (let i = 0; i < 6; i++) { g.beginPath(); g.moveTo(0, 0); g.lineTo(Math.cos(i * TAU / 6) * 17, Math.sin(i * TAU / 6) * 17); g.stroke(); } g.restore(); A.induction = at(150, 381); A.wastegate = at(150, 381); }
    else if (!itb) { if (b.parts.induction) { g.beginPath(); g.moveTo(138, 62); g.lineTo(98, 44); g.lineTo(98, 112); g.lineTo(138, 94); g.closePath(); g.fillStyle = '#c23a20'; g.fill(); g.strokeStyle = EDGE; g.lineWidth = 3; g.stroke(); } else box(g, 96, 46, 42, 64, 6, '#25292a'); A.induction = at(117, 78); } else A.induction = at(cx(1), 108);
    if (!A.wastegate) A.wastegate = at(620, 400);
    T('ecu'); // ECU and nitrous on the firewall
    box(g, 690, 34, 76, 54, 5, b.parts.ecu ? col(b, 'ecu') : '#596061'); g.fillStyle = '#191d1e'; g.fillRect(700, 46, 56, 20); g.fillStyle = L.knock > 0.7 || L.miss > 0.02 ? C.red : '#58b368'; g.fillRect(704, 73, 8, 7); text(g, 'ECU', 728, 61, 15, C.ink, 'center'); g.strokeStyle = '#4a4038'; g.lineWidth = 4; g.beginPath(); g.moveTo(690, 70); g.quadraticCurveTo(640, 70, 592, 120); g.stroke();
    T('nitrous'); if (b.parts.nitrous) { box(g, 700, 334, 34, 92, 15, '#3f6fd0'); box(g, 710, 322, 14, 14, 3, '#b9bfbd'); g.save(); g.translate(717, 380); g.rotate(-Math.PI / 2); text(g, 'N2O', 0, 5, 17, '#fff', 'center', 700); g.restore(); g.strokeStyle = '#8fb3ff'; g.lineWidth = 4; g.beginPath(); g.moveTo(717, 322); g.bezierCurveTo(717, 140, 640, 20, 190, 34 + (itb ? 10 : sh)); g.stroke(); }
    T('fuel'); box(g, 700, 138, 66, 46, 8, b.parts.fuel ? col(b, 'fuel') : '#596061'); text(g, ['91', '100', 'E85', '93'][b.parts.fuel], 733, 167, 18, EDGE, 'center', 700);
    T(); if (L.load > 0.05) { g.fillStyle = 'rgba(127,208,214,.9)'; for (let i = 0; i < 4; i++) { const a = (L.angle + 720 - SEQ[i]) % 720; if (a > 345 && a < 590) for (let k = 0; k < 3; k++) { circ(g, cx(i), 118 + ((k / 3 + L.flow * 3) % 1) * 74, 3.5); g.fill(); } } }
    for (let i = 0; i < 4; i++) { const dd = L.dead[i], x = cx(i), a = (L.angle + 720 - SEQ[i]) % 720; if (dd > 0.05) { g.strokeStyle = `rgba(255,81,48,${dd})`; g.lineWidth = 8; circ(g, x, 262, 34); g.stroke(); g.beginPath(); g.moveTo(x - 13, 249); g.lineTo(x + 13, 275); g.moveTo(x + 13, 249); g.lineTo(x - 13, 275); g.stroke(); const fl = g.createRadialGradient(x, 352, 2, x, 352, 40); fl.addColorStop(0, `rgba(255,220,120,${dd})`); fl.addColorStop(1, 'rgba(255,90,30,0)'); g.fillStyle = fl; g.fillRect(x - 40, 312, 80, 80); } if (L.knock > 0.5 && a < 200) shock(g, x, 262, 24 + a * 0.12, L.clock, Math.min(1, 1.2 - a / 200)); }
    if (L.lifted) for (const x of [220, 380, 540]) { puffs(g, x, 196, 0, -80, 6, 22, '235,240,240', L.clock + x, 0.7); puffs(g, x, 330, 0, 80, 6, 22, '235,240,240', L.clock + x, 0.7); }
    if (L.hot) puffs(g, 76, 200, 50, -150, 9, 26, '235,240,240', L.clock * 0.8, 0.7);
    Object.assign(A, { cyl: [0, 1, 2, 3].map(i => at(cx(i), 262)), manifold: at(380, 76 + sh), throttle: at(153, 78), injectors: at(cx(0) + 20, 182), pump: at(620, 161), fuel: at(733, 160), ecu: at(728, 60), nitrous: at(717, 378), intercooler: at(34, 260), cooling: at(76, 300), exman: at(330, 380), exhaust: at(700, 468), ignition: at(cx(2), 262), camgears: at(190, 232), cams: at(cx(3), 232), head: at(583, 200), gearbox: at(720, 264) });
    g.restore(); return A;
  }

  // Driveline from above, engine on the left and rear wheels on the right. Returns anchors and scale.
  function driveline(g, bx, b, spin, flow) {
    const W = 780, H = 430, s = Math.min(bx.w / W, bx.h / H), at = enter(g, bx, W, H), y = 215, A = { s }, L = { turbine: spin };
    const dash = (x0, y0, x1, y1, w) => { g.save(); g.setLineDash([10, 16]); g.lineDashOffset = -spin * 22; g.lineWidth = w; g.strokeStyle = 'rgba(255,255,255,.28)'; g.beginPath(); g.moveTo(x0, y0); g.lineTo(x1, y1); g.stroke(); g.restore(); };
    T(); box(g, -40, y - 70, 90, 140, 8, '#4a5253', 4); box(g, 50, y - 62, 16, 124, 3, col(b, 'flywheel')); box(g, 69, y - 48, 9, 96, 2, col(b, 'clutch'));
    T('gearbox'); g.beginPath(); g.moveTo(82, y - 74); g.lineTo(150, y - 52); g.lineTo(276, y - 46); g.lineTo(276, y + 46); g.lineTo(150, y + 52); g.lineTo(82, y + 74); g.closePath(); g.fillStyle = grad(g, 0, y - 74, 0, y + 74, ['#4a5253', '#a5acaa', '#4a5253']); g.fill(); g.strokeStyle = EDGE; g.lineWidth = 4; g.stroke(); box(g, 130, y - 36, 136, 72, 6, '#1a1e1f'); box(g, 126, y - 18, 144, 6, 2, '#8d9492', 1); box(g, 126, y + 14, 144, 6, 2, '#8d9492', 1);
    for (let i = 0; i < 5; i++) { const a = [34, 30, 25, 20, 16][i], x = 136 + i * 26, gc = col(b, 'gearbox'); box(g, x, y - 15 - a / 2, 16, a, 2, gc, 2); box(g, x, y + 17 - (50 - a) / 2, 16, 50 - a, 2, gc, 2); g.strokeStyle = 'rgba(0,0,0,.45)'; g.lineWidth = 1.5; for (let j = 0; j < 4; j++) { const q = ((j / 4 + spin * 0.3) % 1) * a; g.beginPath(); g.moveTo(x, y - 15 - a / 2 + q); g.lineTo(x + 16, y - 15 - a / 2 + q); g.stroke(); } }
    T('shaft'); const two = !b.parts.shaft, sc = col(b, 'shaft'), sr = two ? 9 : b.parts.shaft > 1 ? 15 : 13; for (const [x0, x1] of two ? [[296, 400], [424, 528]] : [[296, 528]]) { box(g, x0, y - sr, x1 - x0, sr * 2, 5, grad(g, 0, y - sr, 0, y + sr, ['#2a2e2f', sc, '#2a2e2f'])); dash(x0 + 4, y - sr * 0.4, x1 - 4, y - sr * 0.4, 3); } if (two) box(g, 398, y - 24, 28, 48, 6, '#737b7b'); for (const x of [278, 524]) { box(g, x, y - 17, 20, 34, 4, '#8d9492'); circ(g, x + 10, y, 5); g.fillStyle = '#25292a'; g.fill(); }
    T('axles'); const ac = col(b, 'axles'), ar = [6, 7, 9, 10][b.parts.axles]; for (const k of [-1, 1]) { const y0 = k < 0 ? 62 : y + 46; box(g, 590 - ar, y0, ar * 2, 107, 3, grad(g, 590 - ar, 0, 590 + ar, 0, ['#2a2e2f', ac, '#2a2e2f'])); dash(590 - 2, y0 + 6, 590 - 2, y0 + 100, 3); for (const q of [y0 + 10, y0 + 80]) for (let j = 0; j < 3; j++) box(g, 576 - j, q + j * 6, 28 + j * 2, 7, 3, '#25292a', 1.5); }
    T('diff'); circ(g, 590, y, 50); g.fillStyle = grad(g, 540, 0, 640, 0, ['#5d6465', '#a5acaa', '#5d6465']); g.fill(); g.strokeStyle = EDGE; g.lineWidth = 4; g.stroke(); circ(g, 594, y, 35); g.fillStyle = '#1a1e1f'; g.fill(); g.stroke(); g.save(); g.translate(598, y); g.rotate(spin * 0.25); g.fillStyle = col(b, 'diff'); g.beginPath(); for (let j = 0; j < 56; j++) { const q = j / 56 * TAU, r = j % 4 < 2 ? 31 : 26; g[j ? 'lineTo' : 'moveTo'](Math.cos(q) * r, Math.sin(q) * r); } g.closePath(); g.fill(); g.lineWidth = 2; g.stroke(); circ(g, 0, 0, 9); g.fillStyle = '#25292a'; g.fill(); g.restore(); box(g, 542, y - 10, 24, 20, 3, col(b, 'diff'));
    T(); for (const k of [-1, 1]) { const wy = k < 0 ? 6 : 372; box(g, 526, wy, 128, 54, 14, '#0c0d0e'); g.save(); g.beginPath(); g.roundRect(526, wy, 128, 54, 14); g.clip(); g.strokeStyle = '#3a4041'; g.lineWidth = 3; for (let j = 0; j < 9; j++) { const x = 526 + ((j * 15 - spin * 9) % 135 + 135) % 135; g.beginPath(); g.moveTo(x, wy); g.lineTo(x - 8, wy + 27); g.lineTo(x, wy + 54); g.stroke(); } g.restore(); }
    if (flow) { g.fillStyle = 'rgba(227,176,75,.95)'; for (let j = 0; j < 16; j++) { const u = ((j / 16 + spin * 0.035) % 1) * 1.28; let p = u < 1 ? [20 + u * 570, y] : [590, y]; if (u >= 1) for (const k of [-1, 1]) { circ(g, 590, y + k * (u - 1) / 0.28 * 175, 5); g.fill(); } else { circ(g, p[0], p[1], 6); g.fill(); } } }
    for (const [k, x, q] of [['gearbox', 180, y], ['shaft', 410, y], ['diff', 590, y], ['axles', 590, y + 100], ['hubs', 654, 398], ['crank', 20, y]]) A[k] = at(x, q);
    g.restore(); return A;
  }

  // Simple part artwork for the shop and the crate.
  const KIND = { pistons: 'piston', rods: 'rod', crank: 'crank', oiling: 'pan', gasket: 'gasket', cams: 'cam', camgears: 'gear', springs: 'spring', head: 'head', induction: 'turbo', manifold: 'runners', throttle: 'butterfly', wastegate: 'valve', intercooler: 'core', exman: 'header', exhaust: 'muffler', nitrous: 'bottle', injectors: 'injector', pump: 'pump', fuel: 'can', ignition: 'plug', ecu: 'chip', cooling: 'core', clutch: 'disc', flywheel: 'gear', gearbox: 'gears', shaft: 'shaft', axles: 'axle', diff: 'gears', tires: 'tire', dampers: 'damper', bars: 'bar', arms: 'arm', brakes: 'brake', weight: 'seat', aero: 'wing' };
  function art(g, slot, i, x, y, r) {
    const o = PARTS[slot].opts[i], c = TIERS[tier(slot, i)][1]; let k = KIND[slot]; if (slot === 'induction' && !o.turbo) k = o.sup ? 'pump' : o.itb ? 'runners' : 'cone';
    g.save(); g.translate(x, y); g.scale(r / 50, r / 50); g.lineJoin = g.lineCap = 'round'; g.strokeStyle = EDGE; g.lineWidth = 3; const B = (x, y, w, h, q = 4, f = c) => box(g, x, y, w, h, q, f), O = (x, y, r, f = c) => { circ(g, x, y, r); g.fillStyle = f; g.fill(); g.strokeStyle = EDGE; g.lineWidth = 3; g.stroke(); }, hole = '#14181a';
    const teeth = (x, y, r, n, f = c) => { g.beginPath(); for (let j = 0; j < n * 4; j++) { const a = j / (n * 4) * TAU, q = j % 4 < 2 ? r : r * 0.84; g[j ? 'lineTo' : 'moveTo'](x + Math.cos(a) * q, y + Math.sin(a) * q); } g.closePath(); g.fillStyle = f; g.fill(); g.stroke(); O(x, y, r * 0.3, hole); };
    if (k === 'piston') { B(-30, -34, 60, 62, 6); g.fillStyle = hole; for (const y of [-24, -14, -4]) g.fillRect(-30, y, 60, 4); O(0, 12, 9, hole); }
    if (k === 'rod') { g.rotate(0.5); B(-7, -30, 14, 60); O(0, 30, 17); O(0, 30, 9, hole); O(0, -34, 11); O(0, -34, 5, hole); }
    if (k === 'crank') { B(-46, -5, 92, 10); for (const [x, s] of [[-30, 1], [-10, -1], [10, -1], [30, 1]]) { B(x - 8, s > 0 ? -30 : -6, 16, 36, 6); O(x, s * -22, 6, '#e9ece8'); } }
    if (k === 'pan') { g.beginPath(); g.moveTo(-44, -16); g.lineTo(44, -16); g.lineTo(30, 26); g.lineTo(-30, 26); g.closePath(); g.fillStyle = c; g.fill(); g.stroke(); B(-34, -8, 68, 9, 3, '#a9782f'); }
    if (k === 'gasket') { B(-46, -20, 92, 40, 6); for (const x of [-32, -11, 11, 32]) O(x, 0, 9, hole); }
    if (k === 'cam') { g.rotate(-0.3); B(-46, -5, 92, 10, 4, '#a5acaa'); for (const [x, n] of [[-32, 18], [-14, -18], [6, 16], [26, -17]]) B(x - 6, Math.min(-11, n - 8), 13, 22 + Math.abs(n) * 0.5, 7); }
    if (k === 'gear') teeth(0, 0, 40, 18);
    if (k === 'gears') { teeth(-16, 8, 28, 12); teeth(22, -16, 20, 9, '#8d9492'); }
    if (k === 'shaft') { g.rotate(-0.5); B(-40, -7, 80, 14, 5); for (const x of [-42, 42]) { B(x - 7, -12, 14, 24, 4, '#8d9492'); O(x, 0, 4, hole); } }
    if (k === 'axle') { B(-44, -4, 78, 8, 3); O(38, 0, 15, '#8d9492'); O(38, 0, 6, hole); for (const x of [-34, -24]) B(x, -13, 8, 26, 3, '#2a2e2f'); B(-48, -8, 10, 16, 3, '#8d9492'); }
    if (k === 'spring') { for (const x of [-20, 20]) { g.strokeStyle = c; g.lineWidth = 7; g.beginPath(); for (let j = 0; j <= 8; j++) g[j ? 'lineTo' : 'moveTo'](x + (j % 2 ? 13 : -13), -34 + j * 8.5); g.stroke(); } }
    if (k === 'head') { B(-46, -22, 92, 44, 6); for (const x of [-32, -11, 11, 32]) { O(x, -8, 7, hole); O(x, 10, 6, '#d2a58c'); } }
    if (k === 'turbo') { const z = 0.72 + (o.sz || 40) / 74 * 0.28; g.scale(z, z); B(8, -46, 30, 32, 5); O(0, 4, 40); O(0, 4, 25, hole); g.strokeStyle = '#e9ece8'; g.lineWidth = 4; for (let j = 0; j < 9; j++) { const q = j * TAU / 9; g.beginPath(); g.moveTo(0, 4); g.quadraticCurveTo(Math.cos(q) * 14, 4 + Math.sin(q) * 14, Math.cos(q + 0.5) * 22, 4 + Math.sin(q + 0.5) * 22); g.stroke(); } O(0, 4, 5, o.bb ? '#b9a5e0' : C.gold); }
    if (k === 'cone') { g.beginPath(); g.moveTo(-34, -34); g.lineTo(26, -18); g.lineTo(26, 18); g.lineTo(-34, 34); g.closePath(); g.fillStyle = i ? '#c23a20' : '#4a5051'; g.fill(); g.stroke(); B(26, -12, 16, 24, 3, '#a5acaa'); }
    if (k === 'runners') { B(-44, -36, 88, 24, 10); for (const x of [-32, -11, 11, 32]) B(x - 7, -14, 14, 46, 4); }
    if (k === 'header') { for (let j = 0; j < 4; j++) pipe(g, [[-36 + j * 20, -34], [-36 + j * 20, 0], [20, 4], [30, 34]], 5, c); B(-46, -40, 82, 10, 3, '#a5acaa'); }
    if (k === 'butterfly') { O(0, 0, 38); O(0, 0, 28, hole); g.rotate(0.6); B(-27, -4, 54, 8, 4, '#e9ece8'); }
    if (k === 'valve') { O(0, -14, 24); B(-12, 8, 24, 28, 4, '#8d9492'); O(0, -14, 9, hole); }
    if (k === 'core') { B(-42, -30, 84, 60, 5); g.lineWidth = 2; for (let y = -22; y < 28; y += 8) { g.beginPath(); g.moveTo(-34, y); g.lineTo(34, y); g.stroke(); } }
    if (k === 'muffler') { B(-48, -7, 96, 14, 5, '#8d9492'); B(-26, -20, 54, 40, 14); }
    if (k === 'bottle') { g.rotate(0.35); B(-15, -28, 30, 66, 13, '#3f6fd0'); B(-6, -42, 12, 14, 3, '#b9bfbd'); }
    if (k === 'injector') for (const x of [-26, 0, 26]) { B(x - 8, -30, 16, 34, 4); B(x - 5, 4, 10, 24, 3, '#a5acaa'); }
    if (k === 'pump') { B(-38, -22, 76, 44, 12); O(-14, 0, 13, hole); B(24, -36, 12, 18, 3, '#a5acaa'); }
    if (k === 'can') { B(-28, -26, 56, 62, 6); B(8, -40, 16, 16, 3, '#a5acaa'); text(g, ['91', '100', 'E85', '93'][i], 0, 14, 22, EDGE, 'center', 700); }
    if (k === 'plug') { g.rotate(0.5); B(-7, -40, 14, 30, 3, '#f3efe4'); B(-12, -12, 24, 16); B(-7, 4, 14, 24, 2, '#a5acaa'); g.fillRect(-2, 28, 4, 8); }
    if (k === 'chip') { B(-38, -28, 76, 56, 6); B(-26, -16, 52, 22, 3, hole); g.fillStyle = '#58b368'; g.fillRect(-24, 13, 9, 7); }
    if (k === 'disc') { O(0, 0, 42); for (let j = 0; j < 6; j++) { const q = j * TAU / 6; O(Math.cos(q) * 20, Math.sin(q) * 20, 5, hole); } O(0, 0, 9, hole); }
    if (k === 'tire') { O(0, 0, 44, '#17191a'); O(0, 0, 28); for (let j = 0; j < 5; j++) { const q = j * TAU / 5; g.beginPath(); g.moveTo(0, 0); g.lineTo(Math.cos(q) * 26, Math.sin(q) * 26); g.lineWidth = 5; g.stroke(); } O(0, 0, 6, '#e9ece8'); }
    if (k === 'bar') { for (const [w, q] of [[15, '#0d0f10'], [9, c]]) { g.strokeStyle = q; g.lineWidth = w; g.lineJoin = 'round'; g.beginPath(); g.moveTo(-44, 24); g.lineTo(-30, -14); g.lineTo(30, -14); g.lineTo(44, 24); g.stroke(); } for (const x of [-16, 16]) B(x - 6, -23, 12, 18, 3, '#2a2e2f'); for (const x of [-44, 44]) O(x, 24, 7, '#8d9492'); }
    if (k === 'arm') { g.beginPath(); g.moveTo(-40, -24); g.lineTo(38, -6); g.lineTo(38, 8); g.lineTo(-40, 28); g.lineTo(-40, 14); g.lineTo(4, 1); g.lineTo(-40, -10); g.closePath(); g.fillStyle = c; g.fill(); g.lineWidth = 3; g.strokeStyle = EDGE; g.stroke(); O(38, 1, 12, '#8d9492'); O(38, 1, 5, hole); O(-40, -17, 8, '#2a2e2f'); O(-40, 21, 8, '#2a2e2f'); }
    if (k === 'damper') { g.rotate(0.35); B(-5, -44, 10, 88, 3, '#a5acaa'); g.strokeStyle = c; g.lineWidth = 7; g.beginPath(); for (let j = 0; j <= 9; j++) g[j ? 'lineTo' : 'moveTo'](j % 2 ? 17 : -17, -34 + j * 6.5); g.stroke(); }
    if (k === 'brake') { O(0, 0, 42, '#a5acaa'); O(0, 0, 18, hole); B(14, -30, 26, 50, 8); }
    if (k === 'seat') { B(-22, -40, 36, 52, 10); B(-26, 8, 58, 20, 8); }
    if (k === 'wing') { B(-46, -18, 92, 13, 5); B(-26, -6, 8, 30, 2, '#8d9492'); B(18, -6, 8, 30, 2, '#8d9492'); B(-48, -26, 8, 30, 2); B(40, -26, 8, 30, 2); }
    g.restore();
  }
  // Delivery crate. t runs 0..1: shake, lid off, part rises.
  function crate(g, w, h, t, slot, i, calm) {
    const x = w / 2, y = h * 0.66, s = Math.min(w / 320, h / 260), c = TIERS[tier(slot, i)][1], open = Math.max(0, Math.min(1, (t - 0.42) / 0.3)), rise = 1 - (1 - Math.max(0, Math.min(1, (t - 0.5) / 0.42))) ** 3;
    g.save(); g.translate(x, y); g.scale(s, s); if (t < 0.42 && !calm) g.rotate(Math.sin(t * 95) * 0.03 * t * 2.4);
    if (open) { g.save(); g.translate(0, -50); g.rotate(calm ? 0 : t * 0.5); g.globalAlpha = open * 0.5; const ray = g.createRadialGradient(0, 0, 20, 0, 0, 200); ray.addColorStop(0, c); ray.addColorStop(1, 'rgba(20,22,23,0)'); g.fillStyle = ray; for (let k = 0; k < 12; k++) { const q = k * TAU / 12; g.beginPath(); g.moveTo(0, 0); g.lineTo(Math.cos(q) * 210, Math.sin(q) * 210); g.lineTo(Math.cos(q + 0.24) * 210, Math.sin(q + 0.24) * 210); g.fill(); } g.restore(); }
    box(g, -80, -22, 160, 24, 2, '#2a1c12'); if (open) art(g, slot, i, 0, 6 - rise * 76, 20 + rise * 46);
    box(g, -84, 0, 168, 84, 3, '#a5713f', 4); g.strokeStyle = '#6d4523'; g.lineWidth = 3; for (const q of [22, 46, 68]) { g.beginPath(); g.moveTo(-82, q); g.lineTo(82, q); g.stroke(); } box(g, -84, 0, 14, 84, 2, '#8a5a2e'); box(g, 70, 0, 14, 84, 2, '#8a5a2e'); text(g, 'THIS WAY UP', 0, 52, 17, '#4a2c12', 'center', 700);
    g.save(); g.translate(0, -12 - open * 120); g.rotate(open * 1.5); g.globalAlpha = 1 - open; box(g, -90, -12, 180, 22, 3, '#b98250', 4); g.restore(); g.restore();
  }
  return { driveline, side, top, art, crate, tier, TIERS };
})();
