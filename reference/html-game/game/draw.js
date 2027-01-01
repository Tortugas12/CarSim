// Canvas drawing: the engine cutaway, gauges, charts, suspension view and track map.
const Draw = (() => {
  const C = { bg: '#141617', bay: '#1c1f20', line: '#3a4041', ink: '#f1ece0', dim: '#a9aaa2', red: '#ff5130', cool: '#7fd0d6', iron: '#5d6465', alloy: '#b9bfbd', dark: '#2a2e2f', gold: '#e3b04b' };
  const font = (px, w = 600) => `${w} ${px}px "Saira Semi Condensed", "Arial Narrow", sans-serif`;
  const { clamp } = Sim, TAU = Math.PI * 2, D = Math.PI / 180;

  function fit(cv) { // match the canvas to its box and return a context in CSS pixels
    const r = cv.getBoundingClientRect(), k = Math.min(2, window.devicePixelRatio || 1), w = Math.max(1, Math.round(r.width * k)), h = Math.max(1, Math.round(r.height * k));
    if (cv.width !== w || cv.height !== h) { cv.width = w; cv.height = h; }
    const g = cv.getContext('2d'); g.setTransform(k, 0, 0, k, 0, 0); g.clearRect(0, 0, r.width, r.height); return { g, w: r.width, h: r.height };
  }
  const text = (g, s, x, y, px = 13, col = C.ink, al = 'left', w = 600) => { g.font = font(px, w); g.fillStyle = col; g.textAlign = al; g.fillText(s, x, y); };
  const shade = (g, x0, x1, cols) => { const l = g.createLinearGradient(x0, 0, x1, 0); cols.forEach((c, i) => l.addColorStop(i / (cols.length - 1), c)); return l; };
  const poly = (g, p) => { g.beginPath(); p.forEach((q, i) => i ? g.lineTo(q[0], q[1]) : g.moveTo(q[0], q[1])); };
  const circ = (g, x, y, r) => { g.beginPath(); g.arc(x, y, Math.max(0, r), 0, TAU); };

  // Part layers. Drawing code calls T('pistons') before it draws the pistons, so one part can be
  // drawn again on its own, outlined and lit. That is how parts are highlighted in their real shape.
  let cur = null, want = null; const T = k => { cur = k || null; }, layers = [];
  function layer(n, w, h) { let q = layers[n]; if (!q) { const c = document.createElement('canvas'), g = c.getContext('2d'); q = layers[n] = { c, g }; if (!n) for (const f of ['fill', 'stroke', 'fillRect', 'strokeRect', 'fillText']) g[f] = function (...a) { if (want && want.has(cur)) CanvasRenderingContext2D.prototype[f].apply(this, a); }; } if (q.c.width !== w || q.c.height !== h) { q.c.width = w; q.c.height = h; } return q; }
  function glow(g, parts, paint, o) { // o: c color, a outline strength, r outline px, tint, solid, dy
    const k = Math.min(2, window.devicePixelRatio || 1), W = g.canvas.width, H = g.canvas.height, A = layer(0, W, H), B = layer(1, W, H);
    A.g.setTransform(1, 0, 0, 1, 0, 0); A.g.clearRect(0, 0, W, H); A.g.setTransform(k, 0, 0, k, 0, 0); want = new Set(parts); paint(A.g); want = null; cur = null;
    B.g.globalCompositeOperation = 'copy'; B.g.drawImage(A.c, 0, 0); B.g.globalCompositeOperation = 'source-in'; B.g.fillStyle = o.c; B.g.fillRect(0, 0, W, H);
    g.save(); g.setTransform(1, 0, 0, 1, 0, (o.dy || 0) * k); g.globalAlpha = o.a; for (let i = 0; i < 12; i++) g.drawImage(B.c, Math.cos(i * TAU / 12) * o.r * k, Math.sin(i * TAU / 12) * o.r * k); if (o.solid) { g.globalAlpha = o.solid; g.drawImage(A.c, 0, 0); } if (o.tint) { g.globalAlpha = o.tint; g.drawImage(B.c, 0, 0); } g.restore();
  }
  const puffs = (g, x, y, dx, dy, n, size, rgb, t, a = 0.5) => { for (let i = 0; i < n; i++) { const u = (t * 0.9 + i / n) % 1; circ(g, x + dx * u + Math.sin(i * 2.4 + t * 3) * 6 * u, y + dy * u, size * (0.3 + u)); g.fillStyle = `rgba(${rgb},${a * (1 - u)})`; g.fill(); } };
  function shock(g, x, y, r, t, a) { g.strokeStyle = `rgba(255,255,255,${a})`; g.lineWidth = 3.5; for (let j = 0; j < 2; j++) { g.beginPath(); for (let i = 0; i <= 16; i++) { const q = i / 16 * TAU, e = (r + j * 11) * (i % 2 ? 1 : 0.72); g[i ? 'lineTo' : 'moveTo'](x + Math.cos(q + t * 9) * e, y + Math.sin(q + t * 9) * e); } g.stroke(); } }

  function dial(g, x, y, r, o) { // o: v,min,max,red,label,text,ticks
    const a0 = 135 * D, a1 = 405 * D, at = v => a0 + (a1 - a0) * clamp((v - o.min) / (o.max - o.min), 0, 1);
    circ(g, x, y, r); g.fillStyle = '#0d0f10'; g.fill(); g.lineWidth = Math.max(2, r * 0.05); g.strokeStyle = '#4a5051'; g.stroke();
    if (o.red !== undefined) { g.beginPath(); g.arc(x, y, r * 0.86, at(o.red), a1); g.strokeStyle = C.red; g.lineWidth = r * 0.08; g.stroke(); }
    const n = o.ticks || 8;
    for (let i = 0; i <= n; i++) {
      const v = o.min + (o.max - o.min) * i / n, a = at(v), c = Math.cos(a), s = Math.sin(a);
      g.beginPath(); g.moveTo(x + c * r * 0.9, y + s * r * 0.9); g.lineTo(x + c * r * 0.76, y + s * r * 0.76); g.strokeStyle = C.ink; g.lineWidth = Math.max(1, r * 0.025); g.stroke();
      if (r > 52 && o.nums) { g.textBaseline = 'middle'; text(g, o.nums(v), x + c * r * 0.6, y + s * r * 0.6, r * 0.17, C.ink, 'center'); g.textBaseline = 'alphabetic'; }
    }
    const a = at(o.v); g.save(); g.translate(x, y); g.rotate(a);
    poly(g, [[-r * 0.16, -r * 0.035], [r * 0.8, 0], [-r * 0.16, r * 0.035]]); g.fillStyle = o.hot ? C.red : '#ff7a3c'; g.fill(); g.restore();
    circ(g, x, y, r * 0.09); g.fillStyle = C.dark; g.fill();
    const big = r > 60 || o.nums; text(g, o.text, x, y + r * (big ? 0.62 : 0.66), Math.max(14, r * (big ? 0.27 : 0.32)), o.hot ? C.red : C.ink, 'center', 700);
    if (big) text(g, o.label, x, y + r * 0.88, 13, C.dim, 'center', 500); else text(g, o.label, x, y + r + 15, 13, C.dim, 'center', 500);
  }

  // Crank angle a runs 0..720, with firing top dead center at 0.
  const lift = (a, open, close) => { const x = (a - open) / (close - open); return x > 0 && x < 1 ? Math.sin(x * Math.PI) ** 1.4 : 0; };
  function engine(g, w, h, box, b, L, reduce) {
    const P = k => Sim.get(b, k), opt = b.parts, a = L.angle, scale = Math.min(box.w / 720, box.h / 640), turbo = P('induction').turbo || 0, sup = P('induction').sup;
    g.save(); g.translate(box.x + box.w / 2 + (turbo ? -18 : 0) * scale, box.y + (box.h - 610 * scale) / 2 + 158 * scale);
    if (L.shake && !reduce) g.translate(L.jx * L.shake, L.jy * L.shake);
    g.scale(scale, scale); g.lineJoin = 'round'; g.lineCap = 'round';
    const bore = 63, throwR = 52, rod = 165, cy = 330, th = a * D, pinY = cy - (throwR * Math.cos(th) + Math.sqrt(rod * rod - (throwR * Math.sin(th)) ** 2)), px = throwR * Math.sin(th), py = cy - throwR * Math.cos(th);
    const cam = P('cams'), spread = [0, 8, 16, 24, 6][opt.cams], iv = lift(a, 345 - spread, 590 + spread), ev = lift(a, 130 - spread, 375 + spread), crown = pinY - 40;

    // Exhaust side piping sits behind the block
    const ed = [13, 18, 24, 27][opt.exhaust], ecol = opt.exhaust ? '#8d9492' : '#7a4b33';
    const pipe = (pts, d, col, edge = '#0d0f10') => { g.beginPath(); g.moveTo(...pts[0]); for (let i = 1; i < pts.length; i += 3) g.bezierCurveTo(...pts[i], ...pts[i + 1], ...pts[i + 2]); g.strokeStyle = edge; g.lineWidth = d * 2 + 7; g.stroke(); g.strokeStyle = col; g.lineWidth = d * 2; g.stroke(); g.strokeStyle = 'rgba(255,255,255,.16)'; g.lineWidth = d * 0.5; g.stroke(); };
    const inX = [[-66, 24], [-130, 4], [-150, -34], [-232, -34]], tx = 232, tyy = 96, tr = P('induction').sz || 0;
    const glow = clamp(L.egt, 0, 1), hotc = `rgb(${Math.round(125 + 120 * glow)},${Math.round(105 - 10 * glow)},${Math.round(95 - 55 * glow)})`;
    if (turbo) {
      T('exhaust'); pipe([[tx + 6, tyy + 20], [tx + 26, 190], [tx + 14, 260], [tx + 16, 452]], ed, ecol);
      T('exman'); pipe([[66, 24], [130, 2], [tx - 40, 20], [tx - 4, tyy - 10]], 18, hotc);
    } else T('exhaust'), pipe([[66, 24], [170, 0], [226, 120], [226, 452]], ed, opt.induction ? hotc : ecol);

    T(); // Block with water jacket
    const body = [[-108, 62], [108, 62], [108, 246], [150, 292], [150, 408], [-150, 408], [-150, 292], [-108, 246]];
    poly(g, body); g.closePath(); g.fillStyle = shade(g, -150, 150, ['#4a5253', '#6a7273', '#3c4243']); g.fill(); g.strokeStyle = '#0d0f10'; g.lineWidth = 4; g.stroke();
    const wt = clamp((L.T - 80) / 45, 0, 1), wc = `rgb(${Math.round(70 + 185 * wt)},${Math.round(150 - 80 * wt)},${Math.round(165 - 115 * wt)})`;
    T('cooling'); g.fillStyle = wc; for (const s of [-1, 1]) { g.beginPath(); g.roundRect(s < 0 ? -98 : 80, 76, 18, 132, 6); g.fill(); }
    T(); circ(g, 0, cy, 88); g.fillStyle = '#15181a'; g.fill();
    g.fillStyle = '#101213'; g.fillRect(-bore - 7, 56, bore * 2 + 14, 210);
    g.fillStyle = '#c9cecb'; g.fillRect(-bore - 7, 56, 7, 186); g.fillRect(bore, 56, 7, 186);
    T('oiling'); poly(g, [[-138, 408], [138, 408], [112, 452], [-112, 452]]); g.closePath(); g.fillStyle = '#2f3435'; g.fill(); g.stroke();
    g.fillStyle = L.harm > 45 ? '#4a3420' : '#a9782f'; poly(g, [[-124, 424], [124, 424], [109, 446], [-109, 446]]); g.closePath(); g.fill();

    T(); // Gas in the cylinder
    const miss = L.missNow, burn = a < 140 && !miss ? 1 - a / 140 : 0;
    g.save(); poly(g, [[-bore, crown], [-bore, 58], [-26, 34], [26, 34], [bore, 58], [bore, crown]]); g.closePath(); g.clip();
    g.fillStyle = '#1c2224'; g.fillRect(-bore, 20, bore * 2, 260);
    if (a > 345 && a < 720 || miss && a < 140) { const c = a > 540 ? (a - 540) / 180 : a < 140 ? 0.6 : 0; g.fillStyle = `rgba(${Math.round(110 + 80 * c)},208,214,${0.22 + 0.4 * c})`; g.fillRect(-bore, 20, bore * 2, 260); }
    if (a >= 140 && a <= 375) { g.fillStyle = miss ? 'rgba(160,165,150,.35)' : 'rgba(190,96,52,.45)'; g.fillRect(-bore, 20, bore * 2, 260); }
    if (burn > 0 && !L.nofire) {
      const R = 30 + a * 1.7, e = 0.35 + 0.65 * L.load, gr = g.createRadialGradient(0, 44, 2, 0, 44, R + 30);
      gr.addColorStop(0, `rgba(255,250,220,${burn * e})`); gr.addColorStop(0.45, L.lean ? `rgba(150,190,255,${burn * e})` : `rgba(255,168,60,${burn * e})`); gr.addColorStop(1, `rgba(214,58,24,${burn * e * 0.7})`);
      g.fillStyle = gr; g.fillRect(-bore, 20, bore * 2, 260);
      if (L.knock > 0.5 && a < 70) { g.strokeStyle = `rgba(255,255,255,${clamp(L.knock / 4, 0.4, 1)})`; g.lineWidth = 3; for (const s of [-1, 1]) for (let i = 0; i < 2; i++) { g.beginPath(); g.arc(s * bore, crown - 4 - i * 6, 14 + a * 0.4 + i * 9, 0, TAU); g.stroke(); } }
    }
    g.restore();

    T('crank'); // Crank, rod, piston
    g.save(); g.translate(0, cy); g.rotate(th);
    g.beginPath(); g.arc(0, 6, 82, 28 * D, 152 * D); g.lineTo(-24, -58); g.arc(0, -throwR, 25, 195 * D, -15 * D); g.closePath(); g.fillStyle = shade(g, -80, 80, ['#737b7b', '#a5acaa', '#6b7272']); g.fill(); g.strokeStyle = '#0d0f10'; g.lineWidth = 3; g.stroke();
    circ(g, 0, 0, 23); g.fillStyle = '#d3d7d4'; g.fill(); g.stroke(); circ(g, 0, 0, 7); g.fillStyle = '#2a2e2f'; g.fill(); g.restore();
    const ang = Math.atan2(pinY - py, 0 - px), rc = [['#6f5a4d', '#8d7767'], ['#99a2a3', '#dde2e0'], ['#c08a3a', '#f0c878'], ['#7b7f7d', '#a9aeab'], ['#8f7fb5', '#cdbdf0']][opt.rods], rw = [11, 13, 16, 12, 12][opt.rods];
    T('rods'); g.save(); g.translate(px, py); g.rotate(ang); g.beginPath(); g.moveTo(16, -rw - 4); g.lineTo(rod - 10, -rw * 0.7); g.lineTo(rod - 10, rw * 0.7); g.lineTo(16, rw + 4); g.closePath(); g.fillStyle = rc[0]; g.fill(); g.strokeStyle = '#0d0f10'; g.lineWidth = 3; g.stroke();
    g.strokeStyle = rc[1]; g.lineWidth = rw * 0.6; g.beginPath(); g.moveTo(34, 0); g.lineTo(rod - 24, 0); g.stroke();
    g.strokeStyle = '#0d0f10'; g.lineWidth = 3; circ(g, 0, 0, 27); g.fillStyle = rc[1]; g.fill(); g.stroke(); circ(g, 0, 0, 15); g.fillStyle = '#e8ebe7'; g.fill(); g.stroke(); g.restore();
    T('pistons'); const pc = opt.pistons ? ['#8e9796', '#f0f2ee', '#8e9796'] : ['#77706a', '#b9b1a8', '#77706a'], dome = [0, 9, -13, -3, 3, -19][opt.pistons];
    g.beginPath(); g.moveTo(-bore + 2, pinY + 34); g.lineTo(-bore + 2, crown); g.lineTo(-40, crown); g.quadraticCurveTo(0, crown + dome * 2, 40, crown); g.lineTo(bore - 2, crown); g.lineTo(bore - 2, pinY + 34); g.lineTo(34, pinY + 34); g.lineTo(26, pinY + 16); g.lineTo(-26, pinY + 16); g.lineTo(-34, pinY + 34); g.closePath();
    g.fillStyle = shade(g, -bore, bore, pc); g.fill(); g.strokeStyle = '#0d0f10'; g.lineWidth = 3; g.stroke();
    g.fillStyle = '#25292a'; for (const y of [9, 18, 27]) g.fillRect(-bore + 2, crown + y, bore * 2 - 4, 3.5);
    circ(g, 0, pinY, 12); g.fillStyle = '#dfe3df'; g.fill(); g.stroke(); circ(g, 0, pinY, 5); g.fillStyle = '#3a4041'; g.fill();

    T('head'); // Head
    g.beginPath(); g.moveTo(-108, 56); g.lineTo(-bore, 56); g.lineTo(-26, 32); g.lineTo(26, 32); g.lineTo(bore, 56); g.lineTo(108, 56); g.lineTo(108, -30); g.lineTo(124, -76); g.lineTo(-124, -76); g.lineTo(-108, -30); g.closePath();
    g.fillStyle = shade(g, -124, 124, ['#8a9290', '#c3c9c6', '#7d8583']); g.fill(); g.strokeStyle = '#0d0f10'; g.lineWidth = 4; g.stroke();
    T('gasket'); g.fillStyle = opt.gasket ? '#e3b04b' : '#38302a'; g.fillRect(-110, 56, 47, 6); g.fillRect(63, 56, 47, 6);
    const pw = [13, 17, 20][opt.head];
    T('head'); const port = (s, col) => { g.beginPath(); g.moveTo(s * 112, 22); g.quadraticCurveTo(s * 62, -4, s * 37, 36); g.strokeStyle = '#23282a'; g.lineWidth = pw * 2 + 5; g.lineCap = 'butt'; g.stroke(); g.strokeStyle = col; g.lineWidth = pw * 2; g.stroke(); g.lineCap = 'round'; };
    port(-1, `rgba(127,208,214,${0.18 + 0.5 * iv * L.load + 0.1 * iv})`); port(1, `rgba(${ev > 0.05 ? '255,120,50' : '120,80,60'},${0.25 + 0.6 * ev})`);
    const lobe = [27, 30, 33, 36, 32][opt.cams], sp = [['#6d5d50', 3.5], ['#ff5130', 4.5], ['#b9a5e0', 5], ['#e3b04b', 4]][opt.springs], floating = L.flo > 0.05 ? L.fr * L.flo * 9 : 0;
    for (const [s, v, peak] of [[-1, iv, 467.5], [1, ev, 252.5]]) {
      const ux = s * 0.36, uy = -0.933, lf = v * cam.lift + floating, X = d => s * 35 + ux * d, Y = d => 42 + uy * d, r = 26, nx = -uy, ny = ux;
      T('head'); g.strokeStyle = '#e9ece8'; g.lineWidth = 6; g.beginPath(); g.moveTo(X(-lf), Y(-lf)); g.lineTo(X(112 - lf), Y(112 - lf)); g.stroke();
      poly(g, [[X(-lf) - nx * r, Y(-lf) - ny * r], [X(-lf) + nx * r, Y(-lf) + ny * r], [X(11 - lf) + nx * 5, Y(11 - lf) + ny * 5], [X(11 - lf) - nx * 5, Y(11 - lf) - ny * 5]]); g.closePath(); g.fillStyle = s > 0 ? '#d2a58c' : '#e9ece8'; g.fill(); g.strokeStyle = '#0d0f10'; g.lineWidth = 2; g.stroke();
      T('springs'); g.strokeStyle = sp[0]; g.lineWidth = sp[1]; g.beginPath(); for (let i = 0; i <= 10; i++) { const d = 62 + (48 - lf) * i / 10, k = i % 2 ? 15 : -15; g[i ? 'lineTo' : 'moveTo'](X(d) + nx * k, Y(d) + ny * k); } g.stroke();
      T(); const bx = X(112 - lf), by = Y(112 - lf); g.strokeStyle = '#3a4041'; g.lineWidth = 12; g.beginPath(); g.moveTo(bx - nx * 17, by - ny * 17); g.lineTo(bx + nx * 17, by + ny * 17); g.stroke();
      T('cams'); g.save(); g.translate(X(140), Y(140)); const face = Math.atan2(-uy, -ux); g.rotate(face - Math.PI / 2 + (a - peak) / 2 * D);
      g.beginPath(); g.arc(0, 0, 21, 160 * D, 20 * D); g.quadraticCurveTo(12, lobe * 0.95, 0, lobe + 3); g.quadraticCurveTo(-12, lobe * 0.95, -19.7, 7); g.closePath(); g.fillStyle = opt.cams ? '#e3b04b' : '#9aa19f'; g.fill(); g.strokeStyle = '#0d0f10'; g.lineWidth = 3; g.stroke(); circ(g, 0, 0, 6); g.fillStyle = '#25292a'; g.fill(); g.restore();
    }
    T(); // Cam cover
    g.beginPath(); g.moveTo(-132, -76); g.quadraticCurveTo(-136, -140, -84, -140); g.lineTo(84, -140); g.quadraticCurveTo(136, -140, 132, -76); g.strokeStyle = '#0d0f10'; g.lineWidth = 17; g.stroke(); g.strokeStyle = '#c23a20'; g.lineWidth = 10; g.stroke();
    T('ignition'); // Spark plug and lead
    const lead = ['#4a4038', '#ff5130', '#7fd0d6', '#8f8578'][opt.ignition]; g.strokeStyle = lead; g.lineWidth = 9; g.beginPath(); g.moveTo(0, -134); g.lineTo(0, -52); g.stroke(); g.fillStyle = '#f3efe4'; g.fillRect(-7, -54, 14, 48); g.fillStyle = '#7f8886'; g.fillRect(-10, -10, 20, 32); g.fillRect(-3, 22, 6, 14);
    T(); if ((a > 706 || a < 14) && !miss) { g.strokeStyle = '#fff'; g.lineWidth = 3; g.beginPath(); for (let i = 0; i < 6; i++) { const q = i * 60 * D + a; g.moveTo(0, 42); g.lineTo(Math.cos(q) * 17, 42 + Math.sin(q) * 13); } g.stroke(); }

    T('manifold'); // Intake side
    pipe(inX, 17, '#939b99'); T('injectors'); g.save(); g.translate(-118, -26); g.rotate(-28 * D); const iw = [8, 11, 14, 12, 16][opt.injectors]; g.fillStyle = ['#8a8f8d', '#3f8fd0', '#d13fa0', '#58b368', '#b9a5e0'][opt.injectors]; g.fillRect(-iw, -46, iw * 2, 40); g.fillStyle = '#25292a'; g.fillRect(-iw * 0.6, -8, iw * 1.2, 16); g.restore();
    T(); if (iv > 0.1 && L.load > 0.1) { g.fillStyle = 'rgba(230,220,150,.35)'; poly(g, [[-108, -8], [-66, 6], [-70, 30]]); g.closePath(); g.fill(); }
    T('manifold'); g.beginPath(); g.roundRect(-300, -66, 74, 64, 14); g.fillStyle = shade(g, -300, -226, ['#6d7574', '#aab1ae']); g.fill(); g.strokeStyle = '#0d0f10'; g.lineWidth = 4; g.stroke();
    if (turbo) {
      const ic = opt.intercooler, ih = [0, 110, 148, 84][ic];
      T('intercooler'); if (ic) {
        pipe([[-264, -4], [-264, 20], [-264, 30], [-264, 60]], 13, '#939b99'); g.fillStyle = '#c2c8c5'; g.beginPath(); g.roundRect(-318, 56, 108, ih, 8); g.fill(); g.stroke();
        g.strokeStyle = '#6f7776'; g.lineWidth = 3; for (let y = 68; y < 50 + ih; y += 9) { g.beginPath(); g.moveTo(-308, y); g.lineTo(-220, y); g.stroke(); }
        g.setLineDash([10, 9]); g.strokeStyle = C.cool; g.lineWidth = 3; T(); g.beginPath(); g.moveTo(-264, 62 + ih); g.lineTo(-264, 480); g.lineTo(tx + 60, 480); g.lineTo(tx + 60, tyy + 30); g.stroke(); g.setLineDash([]);
      } else { g.setLineDash([10, 9]); g.strokeStyle = C.red; g.lineWidth = 3; g.beginPath(); g.moveTo(-264, 2); g.lineTo(-264, 480); g.lineTo(tx + 60, 480); g.lineTo(tx + 60, tyy + 30); g.stroke(); g.setLineDash([]); }
      T('induction'); circ(g, tx, tyy, tr); g.fillStyle = shade(g, tx - tr, tx + tr, [hotc, '#9aa19f', '#d5d9d6']); g.fill(); g.strokeStyle = '#0d0f10'; g.lineWidth = 4; g.stroke(); circ(g, tx, tyy, tr * 0.62); g.fillStyle = '#111415'; g.fill(); g.stroke();
      g.save(); g.translate(tx, tyy); g.rotate(L.turbine); g.strokeStyle = '#e9ece8'; g.lineWidth = 4; for (let i = 0; i < 9; i++) { const q = i * TAU / 9; g.beginPath(); g.moveTo(Math.cos(q) * 6, Math.sin(q) * 6); g.quadraticCurveTo(Math.cos(q + 0.2) * tr * 0.4, Math.sin(q + 0.2) * tr * 0.4, Math.cos(q + 0.6) * tr * 0.56, Math.sin(q + 0.6) * tr * 0.56); g.stroke(); } circ(g, 0, 0, 7); g.fillStyle = C.gold; g.fill(); g.restore();
    } else { T('induction'); const cone = opt.induction; g.fillStyle = cone ? '#c23a20' : '#25292a'; if (cone) poly(g, [[-300, -14], [-300, -54], [-352, -72], [-352, 4]]); else { g.beginPath(); g.roundRect(-354, -76, 54, 88, 6); } g.closePath(); g.fill(); g.strokeStyle = '#0d0f10'; g.stroke(); }
    T(); // Moving charge and exhaust
    const flowDots = (pts, n, off, col, r) => { g.fillStyle = col; for (let i = 0; i < n; i++) { const u = (i / n + off) % 1, v = 1 - u, q = k => v ** 3 * pts[0][k] + 3 * v * v * u * pts[1][k] + 3 * v * u * u * pts[2][k] + u ** 3 * pts[3][k]; circ(g, q(0), q(1), r); g.fill(); } };
    flowDots([inX[3], inX[2], inX[1], inX[0]], 5 + Math.round(L.load * 5), L.flow, 'rgba(20,60,66,.75)', 4);
    if (turbo) flowDots([[66, 24], [130, 2], [tx - 40, 20], [tx - 4, tyy - 10]], 6, L.flow, 'rgba(60,20,8,.6)', 4); else flowDots([[66, 24], [170, 0], [226, 120], [226, 452]], 9, L.flow, 'rgba(60,20,8,.55)', 4);
    for (const s of L.smoke) { circ(g, (turbo ? tx + 16 : 226) + s.x, 458 + s.y, s.r); g.fillStyle = s.fire ? `rgba(255,${120 + s.life * 80},50,${s.life})` : `rgba(${s.oil ? '150,160,175' : '120,122,118'},${s.life * 0.3})`; g.fill(); }
    const dd = L.dead[0]; if (dd > 0.05) { // a cylinder that did not light: raw fuel stays in, then leaves
      g.fillStyle = `rgba(150,190,200,${0.5 * dd})`; g.fillRect(-bore, 58, bore * 2, Math.max(0, crown - 58)); g.fillStyle = `rgba(190,235,240,${dd})`; for (let i = 0; i < 12; i++) { circ(g, -50 + (i * 37) % 101, 66 + (i * 53 + L.clock * 60) % Math.max(20, crown - 70), 4); g.fill(); }
      g.strokeStyle = `rgba(255,81,48,${dd})`; g.lineWidth = 8; g.strokeRect(-bore - 8, 50, bore * 2 + 16, 196); g.lineWidth = 7; g.beginPath(); g.moveTo(-15, 28); g.lineTo(15, 56); g.moveTo(15, 28); g.lineTo(-15, 56); g.stroke(); puffs(g, 84, 22, 120, 10, 6, 15, '150,190,200', L.clock, dd * 0.7);
    }
    if (L.knock > 0.5 && a < 200) shock(g, L.fr > 0.5 ? -34 : 34, crown - 12, 20 + a * 0.18, L.clock, clamp(1.2 - a / 200, 0, 1));
    if (L.lifted) for (const s of [-1, 1]) puffs(g, s * 104, 58, s * 130, -46, 9, 24, '235,240,240', L.clock, 0.75);
    if (L.hot) for (const s of [-1, 1]) puffs(g, s * 90, 74, s * 50, -130, 6, 18, '235,240,240', L.clock * 0.7, 0.5);
    if (L.blown) { g.save(); g.translate(118, 330); g.rotate(-0.35); poly(g, [[0, -46], [22, -30], [12, -8], [34, 8], [8, 18], [16, 44], [-18, 30], [-30, 4], [-14, -18]]); g.closePath(); g.fillStyle = '#0a0b0b'; g.fill(); g.strokeStyle = C.red; g.lineWidth = 4; g.stroke(); g.fillStyle = rc[1]; g.fillRect(-4, -7, 74, 14); g.restore(); }
    const at = (x, y) => { const m = g.getTransform(), k = Math.min(2, window.devicePixelRatio || 1); return [(m.a * x + m.e) / k, (m.d * y + m.f) / k]; };
    const A = { cyl: [at(0, 90)], pistons: at(0, 150), rods: at(0, 260), crank: at(0, cy + 50), oiling: at(0, 434), gasket: at(86, 59), cams: at(85, -90), springs: at(62, -28), head: at(-90, -50), injectors: at(-128, -48), ignition: at(0, -90), manifold: at(-262, -34), exman: at(130, 18), exhaust: at(turbo ? tx + 16 : 222, 330), induction: turbo ? at(tx, tyy) : at(-328, -34), intercooler: turbo && opt.intercooler ? at(-264, 110) : null, wastegate: turbo ? at(tx, tyy - 30) : null, cooling: at(89, 140) };
    T(); g.restore(); return A;
  }

  // Line chart. o: x:[min,max,step], y:[min,max,step], lines:[{p:[[x,y]],c,w,d}], xl, yl
  function chart(g, bx, o) {
    const l = bx.x + 40, r = bx.x + bx.w - 12, t = bx.y + 24, b = bx.y + bx.h - 26, X = v => l + (v - o.x[0]) / (o.x[1] - o.x[0]) * (r - l), Y = v => b - (v - o.y[0]) / (o.y[1] - o.y[0]) * (b - t);
    g.lineWidth = 1; g.strokeStyle = '#2f3536';
    const sx = (r - l) / ((o.x[1] - o.x[0]) / o.x[2]) < 34 ? o.x[2] * 2 : o.x[2];
    for (let v = o.x[0]; v <= o.x[1] + 1e-6; v += sx) { g.beginPath(); g.moveTo(X(v), t); g.lineTo(X(v), b); g.stroke(); text(g, o.xf ? o.xf(v) : v, X(v), b + 17, 13, C.dim, 'center', 500); }
    for (let v = o.y[0]; v <= o.y[1] + 1e-6; v += o.y[2]) { g.beginPath(); g.moveTo(l, Y(v)); g.lineTo(r, Y(v)); g.stroke(); text(g, o.yf ? o.yf(v) : v, l - 7, Y(v) + 4, 13, C.dim, 'right', 500); }
    text(g, o.title, bx.x + 4, bx.y + 15, 14, C.ink);
    g.save(); g.beginPath(); g.rect(l, t, r - l, b - t); g.clip(); g.lineJoin = 'round';
    for (const s of o.lines) if (s.p.length) { g.strokeStyle = s.c; g.lineWidth = s.w || 3; g.setLineDash(s.d || []); poly(g, s.p.map(q => [X(q[0]), Y(q[1])])); g.stroke(); g.setLineDash([]); }
    g.restore(); return { X, Y, l, r, t, b };
  }

  // Front or rear axle seen from behind, with the tire footprint below.
  function axle(g, bx, c, rear) {
    const s = Math.min(bx.w / 560, bx.h / 330), A = rear ? c.R : c.F, t = c.t, hgt = rear ? t.hR : t.hF, ex = 2.2;
    g.save(); g.translate(bx.x + bx.w / 2, bx.y + bx.h / 2 + 62 * s); g.scale(s, s); g.lineJoin = 'round';
    g.fillStyle = '#232728'; g.fillRect(-600, 92, 1200, 200); g.fillStyle = '#4a5051'; g.fillRect(-600, 90, 1200, 3);
    const roll = c.roll * 1.3 * D, drop = hgt * 0.5, body = -28 - drop;
    g.save(); g.translate(0, body); g.rotate(-roll);
    g.beginPath(); g.moveTo(-196, 30); g.quadraticCurveTo(-206, -40, -168, -52); g.lineTo(-128, -118); g.quadraticCurveTo(-118, -134, -90, -136); g.lineTo(90, -136); g.quadraticCurveTo(118, -134, 128, -118); g.lineTo(168, -52); g.quadraticCurveTo(206, -40, 196, 30); g.closePath(); g.fillStyle = '#7d2b1b'; g.fill(); g.strokeStyle = '#0d0f10'; g.lineWidth = 4; g.stroke();
    g.beginPath(); g.moveTo(-140, -56); g.lineTo(-112, -112); g.quadraticCurveTo(0, -126, 112, -112); g.lineTo(140, -56); g.closePath(); g.fillStyle = '#1c2325'; g.fill();
    g.fillStyle = 'rgba(20,22,23,.82)'; g.fillRect(-150, -34, 300, 62); g.restore();
    const mount = (x, y) => { const q = Math.cos(roll), z = Math.sin(roll); return [x * q + y * z, body - x * z + y * q]; };
    for (const k of [-1, 1]) {
      const outer = k < 0, static_ = rear ? t.cR : t.cF, road = outer ? A.road : static_ * 2 - A.road; // left tire is loaded in a right-hand corner
      if (k < 0) { T('weight'); g.save(); g.translate(0, body); g.rotate(-roll); const wr = c.b.parts.weight; g.fillStyle = '#3a4041'; if (wr < 1) for (const q of [-52, 52]) { g.beginPath(); g.roundRect(q - 34, -100, 68, 66, 12); g.fill(); } if (wr < 2) { g.fillStyle = '#4a5152'; g.beginPath(); g.roundRect(-112, -54, 224, 22, 6); g.fill(); } if (wr > 1) { g.strokeStyle = Views.TIERS[Views.tier('weight', wr)][1]; g.lineWidth = 7; g.beginPath(); g.moveTo(-116, -40); g.lineTo(-92, -108); g.lineTo(92, -108); g.lineTo(116, -40); g.moveTo(-92, -108); g.lineTo(100, -40); g.stroke(); } T('aero'); const ae = c.b.parts.aero; if (ae && rear) { g.strokeStyle = '#0d0f10'; g.lineWidth = 3; g.fillStyle = Views.TIERS[Views.tier('aero', ae)][1]; const y = ae > 1 ? -196 : -150; for (const q of [-90, 84]) { g.beginPath(); g.rect(q, y, 7, -56 - y); g.fill(); g.stroke(); } g.beginPath(); g.roundRect(ae > 1 ? -186 : -140, y - 10, ae > 1 ? 372 : 280, 15, 5); g.fill(); g.stroke(); } g.restore(); T('diff'); if (rear) { g.fillStyle = Views.TIERS[Views.tier('diff', c.b.parts.diff)][1]; g.strokeStyle = '#0d0f10'; g.lineWidth = 4; T('axles'); g.beginPath(); g.rect(-190, 46, 380, 11); g.fill(); g.stroke(); T('diff'); circ(g, 0, 52, 32); g.fill(); g.stroke(); circ(g, 0, 52, 18); g.fillStyle = '#25292a'; g.fill(); } T(); }
      const top = mount(k * 148, -40), inn = mount(k * 62, 24), hub = [k * 208, 42];
      const tc = q => c.b.parts[q] ? Views.TIERS[Views.tier(q, c.b.parts[q])][1] : C.alloy; if (k < 0) { T('bars'); const a = mount(-118, 34), z = mount(118, 34), e1 = [-150, 60], e2 = [150, 60]; for (const [w, q] of [[13, '#0d0f10'], [7, c.b.parts.bars ? tc('bars') : '#80604a']]) { g.strokeStyle = q; g.lineWidth = w; g.beginPath(); g.moveTo(...e1); g.lineTo(...a); g.lineTo(...z); g.lineTo(...e2); g.stroke(); } }
      T('arms'); g.strokeStyle = '#0d0f10'; g.lineWidth = 15; g.beginPath(); g.moveTo(...inn); g.lineTo(k * 196, 64); g.stroke(); g.strokeStyle = tc('arms'); g.lineWidth = 8; g.stroke();
      T('dampers'); const dx = hub[0] - k * 16 - top[0], dy = hub[1] - top[1], n = 12; g.strokeStyle = '#d5d9d6'; g.lineWidth = 7; g.beginPath(); g.moveTo(...top); g.lineTo(top[0] + dx, top[1] + dy); g.stroke();
      g.strokeStyle = c.t === undefined || Sim.get(c.b, 'dampers').worn ? '#80604a' : Views.TIERS[Views.tier('dampers', c.b.parts.dampers)][1]; g.lineWidth = 5; g.beginPath(); for (let i = 0; i <= n; i++) { const u = 0.05 + i / n * 0.58, q = i % 2 ? 15 : -15; g[i ? 'lineTo' : 'moveTo'](top[0] + dx * u + q, top[1] + dy * u); } g.stroke();
      T(); circ(g, ...inn, 8); g.fillStyle = C.ink; g.fill(); circ(g, ...top, 8); g.fill();
      g.save(); g.translate(k * 226, 90); g.rotate(road * ex * D * k); const ti = c.b.parts.tires, tw = [22, 25, 28, 30, 32, 34][ti], br = c.b.parts.brakes; T('brakes'); g.fillStyle = '#a5acaa'; g.strokeStyle = '#0d0f10'; g.lineWidth = 2.5; const bh = 28 + br * 6; g.beginPath(); g.rect(-k * (tw + 8) - 4, -52 - bh, 8, bh * 2); g.fill(); g.stroke(); g.fillStyle = Views.TIERS[Views.tier('brakes', br)][1]; g.beginPath(); g.roundRect(-k * (tw + 8) - 10, -52 - bh * 0.95, 20, bh * 0.95, 4); g.fill(); g.stroke(); T('tires');
      g.beginPath(); g.roundRect(-tw, -104, tw * 2, 104, 13); g.fillStyle = '#0c0d0e'; g.fill(); g.strokeStyle = '#555c5d'; g.lineWidth = 2.5; g.stroke(); g.beginPath(); g.roundRect(-tw + 7, -78, tw * 2 - 14, 52, 5); g.fillStyle = '#89918f'; g.fill(); g.fillStyle = C.dark; g.fillRect(-tw + 7, -56, tw * 2 - 14, 8); g.restore();
      T(); const lab = (road > 0 ? '+' : '') + road.toFixed(1) + '°'; text(g, lab, k * 226, -28, 21, outer && Math.abs(road - c.opt) > 1.6 ? C.red : C.ink, 'center', 700);
      const load = (outer ? A.out : A.inn) / 9.81; text(g, Math.round(load) + ' kg', k * 226, -52, 17, C.dim, 'center', 600);
    }
    const cgY = 90 - c.cg * 210, rcY = 90 - (rear ? c.rcR : c.rcF) * 210;
    circ(g, 0, cgY, 9); g.fillStyle = C.ink; g.fill(); g.beginPath(); g.moveTo(0, cgY); g.arc(0, cgY, 9, 0, Math.PI / 2); g.moveTo(0, cgY); g.arc(0, cgY, 9, Math.PI, Math.PI * 1.5); g.fillStyle = '#0d0f10'; g.fill();
    g.setLineDash([5, 5]); g.strokeStyle = C.cool; g.lineWidth = 2.5; g.beginPath(); g.moveTo(0, cgY + 9); g.lineTo(0, rcY); g.stroke(); g.setLineDash([]); circ(g, 0, rcY, 7); g.fillStyle = C.cool; g.fill();
    text(g, 'Center of gravity', 16, cgY - 1, 15, C.ink); text(g, 'Roll center', 16, rcY + 5, 15, C.cool); g.restore(); const pt = (x, y) => [bx.x + bx.w / 2 + x * s, bx.y + bx.h / 2 + 62 * s + y * s]; return { s, tires: pt(-226, 38), dampers: pt(-180, 0), bars: pt(-100, body + 34), arms: pt(-130, 50), brakes: pt(-196, 38), weight: pt(0, body - 70), aero: pt(0, body - 130), diff: pt(0, 52) };
  }
  const heat = v => { const u = clamp((v - 55) / 60, 0, 1), s = [[70, 130, 170], [120, 190, 130], [240, 190, 70], [255, 70, 40]], i = Math.min(2, Math.floor(u * 3)), f = u * 3 - i; return `rgb(${s[i].map((q, k) => Math.round(q + (s[i + 1][k] - q) * f))})`; };
  function plan(g, bx, c, share) { // top view: toe angles and tread temperatures
    const s = Math.min(bx.w / 330, bx.h / 250); g.save(); g.translate(bx.x + bx.w / 2, bx.y + bx.h / 2 + 4 * s); g.scale(s, s);
    g.beginPath(); g.roundRect(-42, -112, 84, 224, 28); g.fillStyle = '#7d2b1b'; g.fill(); g.beginPath(); g.roundRect(-34, -40, 68, 92, 14); g.fillStyle = '#1c2325'; g.fill();
    const temps = {};
    for (const [n, x, y] of [['FL', -1, -72], ['FR', 1, -72], ['RL', -1, 72], ['RR', 1, 72]]) {
      const A = n[0] === 'F' ? c.F : c.R, toe = n[0] === 'F' ? c.t.tF : c.t.tR, p = n[0] === 'F' ? c.t.pF : c.t.pR, st = n[0] === 'F' ? c.t.cF : c.t.cR, out = x < 0, load = (out ? A.out : A.inn) / 3140, road = out ? A.road : 2 * st - A.road;
      const base = 54 + 23 * share * load, lean = (road - c.opt) * 5 * (0.3 + share), mid = (p - 32) * 1.7, T = [base - lean, base + mid, base + lean].map(Math.round); // inner, middle, outer
      temps[n] = T; const order = out ? [T[2], T[1], T[0]] : T;
      g.save(); g.translate(x * 60, y); g.rotate(toe * 12 * D * -x); order.forEach((q, i) => { g.fillStyle = heat(q); g.fillRect(-15 + i * 10, -29, 10, 58); }); g.strokeStyle = '#0d0f10'; g.lineWidth = 3; g.strokeRect(-15, -29, 30, 58); g.restore();
      order.forEach((q, i) => text(g, q + '°', x * 112, y - 14 + i * 18, 15, C.ink, 'center', 600));
    }
    text(g, 'Front', 0, -92, 14, C.ink, 'center'); g.restore(); return temps;
  }

  // Side-on strip for drag racing, seen from above and close to the cars. d: { len, you, them, name, shake, flash }
  function drag(g, bx, d) {
    const s = clamp(bx.w / 34, 11, 22), lane = Math.min(bx.h * 0.24, 3.6 * s), mid = bx.y + bx.h * 0.56, v = d.you.v, lead = clamp(d.them.s - d.you.s, -6, 12) * 0.35, cx = bx.x + bx.w * 0.3 - lead * s * 0.4, X = m => cx + (m - d.you.s) * s;
    g.save(); g.beginPath(); g.rect(bx.x, bx.y, bx.w, bx.h); g.clip(); g.translate(d.shake * (Math.random() - 0.5) * 5, d.shake * (Math.random() - 0.5) * 5);
    g.fillStyle = '#15191a'; g.fillRect(bx.x - 9, bx.y - 9, bx.w + 18, bx.h + 18); const a0 = d.you.s + (bx.x - cx) / s, a1 = d.you.s + (bx.x + bx.w - cx) / s, top = mid - lane, bot = mid + lane;
    for (let m = Math.floor(a0 / 14) * 14; m < a1; m += 14) { const q = Math.abs(Math.sin(m * 12.9) * 43758) % 1; g.fillStyle = q > 0.5 ? '#242a2b' : '#1d2223'; g.fillRect(X(m), bx.y, 11 * s, top - bx.y - 1.1 * s); g.fillRect(X(m + 5), bot + 1.1 * s, 10 * s, bx.h); g.fillStyle = q > 0.6 ? '#c99a48' : '#39403f'; for (let i = 0; i < 3; i++) g.fillRect(X(m + 2 + i * 3), top - 2.4 * s, 1.2 * s, 0.7 * s); }
    g.fillStyle = '#34393a'; g.fillRect(bx.x - 9, top, bx.w + 18, lane * 2); g.fillStyle = '#2b3031'; for (const y of [mid - lane / 2, mid + lane / 2]) for (const k of [-0.62, 0.62]) g.fillRect(Math.max(bx.x - 9, X(-4)), y + k * s - s * 0.2, bx.w * 2, s * 0.4);
    g.fillStyle = '#d9d4c6'; g.fillRect(bx.x - 9, top, bx.w + 18, 3); g.fillRect(bx.x - 9, bot - 3, bx.w + 18, 3); g.fillStyle = '#8c8d84'; for (let m = Math.floor(a0 / 6) * 6; m < a1; m += 6) g.fillRect(X(m), mid - 1.5, 3 * s, 3);
    for (let m = Math.floor(a0 / 20) * 20; m < a1; m += 20) if (m >= 0 && m <= d.len + 40) { g.fillStyle = '#e3b04b'; circ(g, X(m), top - 0.5 * s, 3); g.fill(); circ(g, X(m), bot + 0.5 * s, 3); g.fill(); }
    for (const m of [2.3, d.len]) if (m > a0 - 3 && m < a1 + 3) { const u = lane / 6; for (let i = 0; i < 12; i++) for (let j = 0; j < 2; j++) { g.fillStyle = (i + j) % 2 ? '#0d0f10' : '#f1ece0'; g.fillRect(X(m) + j * u, top + i * u, u, u); } }
    for (let m = 100.6; m < d.len - 9; m += 100.6) if (m > a0 && m < a1) text(g, Math.round(m * 3.281 / 10) * 10 + ' ft', X(m), top - 1.1 * s - 4, 15, C.ink, 'center', 700);
    if (v > 22) { g.strokeStyle = `rgba(255,255,255,${Math.min(0.28, (v - 22) / 130)})`; g.lineWidth = 2; for (let i = 0; i < 16; i++) { const y = bx.y + Math.random() * bx.h, x = bx.x + Math.random() * bx.w; g.beginPath(); g.moveTo(x, y); g.lineTo(x - v * 1.6, y); g.stroke(); } }
    const car = (c, y, paint) => { const x = X(c.s), L = 4.5 * s, W = 1.85 * s; if (x < bx.x - L * 3 || x > bx.x + bx.w + L) return; g.save(); g.translate(x - L / 2, y); const lg = g.createLinearGradient(L * 0.5, 0, L * 3, 0); lg.addColorStop(0, 'rgba(255,240,190,.5)'); lg.addColorStop(1, 'rgba(255,240,190,0)'); g.fillStyle = lg; poly(g, [[L * 0.48, -W * 0.3], [L * 3, -W * 1.1], [L * 3, W * 1.1], [L * 0.48, W * 0.3]]); g.fill();
      if (c.smoke > 0.05) for (let k = 0; k < 9; k++) { g.fillStyle = `rgba(225,225,220,${0.3 * c.smoke * (1 - k / 10)})`; circ(g, -L * (0.32 + k * 0.17), (k % 2 ? 1 : -1) * W * 0.4 + (Math.random() - 0.5) * W * 0.6, W * (0.22 + k * 0.09)); g.fill(); }
      if (c.nosOn && c.nos > 0) for (const k of [-0.25, 0.25]) { g.fillStyle = '#7fd0d6'; poly(g, [[-L * 0.48, W * k - W * 0.09], [-L * (0.75 + Math.random() * 0.35), W * k], [-L * 0.48, W * k + W * 0.09]]); g.fill(); g.fillStyle = '#f1ece0'; poly(g, [[-L * 0.48, W * k - W * 0.045], [-L * 0.62, W * k], [-L * 0.48, W * k + W * 0.045]]); g.fill(); }
      const sq = clamp(c.a || 0, 0, 12) * 0.002 * L; g.fillStyle = '#0c0d0e'; for (const wx of [-0.3, 0.31]) for (const k of [-1, 1]) g.fillRect(L * wx - L * 0.075, k * W * 0.47 - W * 0.07, L * 0.15, W * 0.14);
      g.beginPath(); g.moveTo(-L * 0.49, -W * 0.4); g.quadraticCurveTo(-L * 0.47, -W * 0.5, -L * 0.36, -W * 0.5); g.lineTo(L * 0.34, -W * 0.48); g.quadraticCurveTo(L * 0.5, -W * 0.42, L * 0.5, 0); g.quadraticCurveTo(L * 0.5, W * 0.42, L * 0.34, W * 0.48); g.lineTo(-L * 0.36, W * 0.5); g.quadraticCurveTo(-L * 0.47, W * 0.5, -L * 0.49, W * 0.4); g.closePath(); g.fillStyle = paint; g.fill(); g.strokeStyle = '#0d0f10'; g.lineWidth = 1.5; g.stroke();
      g.fillStyle = '#1c2325'; poly(g, [[L * 0.17 - sq, -W * 0.4], [L * 0.05 - sq, -W * 0.34], [L * 0.05 - sq, W * 0.34], [L * 0.17 - sq, W * 0.4]]); g.fill(); poly(g, [[-L * 0.31 - sq, -W * 0.37], [-L * 0.2 - sq, -W * 0.33], [-L * 0.2 - sq, W * 0.33], [-L * 0.31 - sq, W * 0.37]]); g.fill(); g.fillStyle = 'rgba(255,255,255,.14)'; g.fillRect(-L * 0.19 - sq, -W * 0.33, L * 0.23, W * 0.66); g.fillStyle = '#fff2c4'; g.fillRect(L * 0.44, -W * 0.38, L * 0.04, W * 0.15); g.fillRect(L * 0.44, W * 0.23, L * 0.04, W * 0.15); g.fillStyle = '#ff2a12'; g.fillRect(-L * 0.49, -W * 0.38, L * 0.03, W * 0.2); g.fillRect(-L * 0.49, W * 0.18, L * 0.03, W * 0.2); g.restore(); };
    car(d.them, mid - lane / 2, '#e8e2d2'); car(d.you, mid + lane / 2, '#ff5130'); if (X(d.them.s) > bx.x + bx.w + 2 * s) text(g, `${d.name} +${Math.round(d.them.s - d.you.s)} m ▶`, bx.x + bx.w - 10, mid - lane / 2 + 6, 16, C.ink, 'right', 700); if (X(d.them.s) < bx.x) text(g, `◀ ${d.name} −${Math.round(d.you.s - d.them.s)} m`, bx.x + 10, mid - lane / 2 + 6, 16, C.ink, 'left', 700);
    g.restore();
  }
  // Big tachometer with a green target band. o: { rpm, max, limit, lo, hi, gear, mph, flash }
  function tach(g, x, y, r, o) {
    const a0 = Math.PI * 0.8, a1 = Math.PI * 2.2, A = v => a0 + clamp(v / o.max, 0, 1) * (a1 - a0), arc = (v0, v1, c, w, q) => { g.beginPath(); g.arc(x, y, q, A(v0), A(v1)); g.strokeStyle = c; g.lineWidth = w; g.stroke(); };
    circ(g, x, y, r); g.fillStyle = '#0e1011'; g.fill(); g.strokeStyle = o.flash ? '#8fe388' : '#4a5152'; g.lineWidth = o.flash ? 6 : 3; g.stroke(); arc(0, o.max, '#2f3536', r * 0.1, r * 0.86); arc(o.limit, o.max, '#ff5130', r * 0.1, r * 0.86); if (o.hi) { arc(o.lo, o.hi, '#8fe388', r * 0.16, r * 0.84); }
    for (let k = 0; k <= o.max; k += 1000) { const q = A(k); g.strokeStyle = C.ink; g.lineWidth = 2; g.beginPath(); g.moveTo(x + Math.cos(q) * r * 0.9, y + Math.sin(q) * r * 0.9); g.lineTo(x + Math.cos(q) * r * 0.78, y + Math.sin(q) * r * 0.78); g.stroke(); text(g, k / 1000, x + Math.cos(q) * r * 0.64, y + Math.sin(q) * r * 0.64 + 5, Math.max(13, r * 0.14), C.ink, 'center', 600); }
    const q = A(o.rpm); g.strokeStyle = '#ff5130'; g.lineWidth = Math.max(4, r * 0.045); g.lineCap = 'round'; g.beginPath(); g.moveTo(x - Math.cos(q) * r * 0.12, y - Math.sin(q) * r * 0.12); g.lineTo(x + Math.cos(q) * r * 0.88, y + Math.sin(q) * r * 0.88); g.stroke(); g.lineCap = 'butt'; circ(g, x, y, r * 0.09); g.fillStyle = '#4a5152'; g.fill();
    text(g, o.gear, x, y + r * 0.5, r * 0.42, o.flash ? '#8fe388' : C.ink, 'center', 700); text(g, Math.round(o.mph) + ' mph', x, y + r * 0.76, Math.max(14, r * 0.17), C.dim, 'center', 700);
  }
  function track(g, bx, tr, cars, follow) {
    const xs = tr.xy.map(p => p[0]), ys = tr.xy.map(p => p[1]), x0 = Math.min(...xs), x1 = Math.max(...xs), y0 = Math.min(...ys), y1 = Math.max(...ys), wide = tr.map; follow = follow && wide;
    g.save(); g.beginPath(); g.rect(bx.x, bx.y, bx.w, bx.h); g.clip();
    let s, ox, oy; const lead = cars.length ? Math.max(...cars.map(c => c.s)) : 0;
    const spot = d => { const f = clamp(d / 2, 0, tr.N - 1.001), i = Math.floor(f), u = f - i, p = tr.xy[i], q = tr.xy[i + 1]; return [p[0] + (q[0] - p[0]) * u, p[1] + (q[1] - p[1]) * u]; };
    if (follow) { s = Math.max(3, Math.min(bx.w, bx.h * 1.5) / 130); const p = spot(cars[0].s + Math.min(30, cars[0].v * 0.8)); ox = bx.x + bx.w / 2 - p[0] * s; oy = bx.y + bx.h / 2 - p[1] * s; }
    else if (wide) { s = Math.min((bx.w - 50) / (x1 - x0), (bx.h - 50) / (y1 - y0)); ox = bx.x + bx.w / 2 - (x0 + x1) / 2 * s; oy = bx.y + bx.h / 2 - (y0 + y1) / 2 * s; }
    else { s = Math.max(4.2, bx.w / 130); ox = bx.x + bx.w * 0.68 - Math.max(lead, 12) * s; oy = bx.y + bx.h / 2; }
    if (wide) { // city blocks, skipping anything close to the road
      tr.near = tr.near || new Map(); const f = v => Math.floor(v / 34) * 34;
      for (let gx = f((bx.x - ox) / s); gx < (bx.x + bx.w - ox) / s; gx += 34) for (let gy = f((bx.y - oy) / s); gy < (bx.y + bx.h - oy) / s; gy += 34) {
        const id = gx + ',' + gy; let near = tr.near.get(id); if (near === undefined) { near = tr.xy.some((p, i) => i % 8 === 0 && Math.hypot(p[0] - gx - 13, p[1] - gy - 13) < 31); tr.near.set(id, near); }
        if (near) continue; const q = Math.abs(Math.sin(gx * 12.98 + gy * 78.2) * 43758) % 1; if (gx + gy < x0 + y0 + 60) { g.fillStyle = '#17343a'; g.fillRect(ox + gx * s, oy + gy * s, 34 * s + 1, 34 * s + 1); continue; } g.fillStyle = q > 0.75 ? '#2f3434' : '#232828'; g.fillRect(ox + gx * s, oy + gy * s, 27 * s, 27 * s); if (follow) { g.fillStyle = q > 0.5 ? '#3a4040' : '#2b3030'; g.fillRect(ox + (gx + 3) * s, oy + (gy + 3) * s, 21 * s, 21 * s); g.fillStyle = '#1c2020'; g.fillRect(ox + (gx + 6 + q * 6) * s, oy + (gy + 8) * s, 7 * s, 5 * s); } if (q > 0.55 && s > 0.5) { g.fillStyle = '#c99a48'; g.fillRect(ox + (gx + 5) * s, oy + (gy + 6) * s, 3 * s, 3 * s); g.fillRect(ox + (gx + 14) * s, oy + (gy + 16) * s, 3 * s, 3 * s); }
      }
    } else {
      g.fillStyle = '#1d2121'; g.fillRect(bx.x, bx.y, bx.w, bx.h);
      for (let m = -20; m < tr.len + 120; m += 20) { g.fillStyle = m % 40 ? '#2a2f2f' : '#323838'; g.fillRect(ox + m * s, oy - 16 * s, 12 * s, 6 * s); g.fillRect(ox + (m + 8) * s, oy + 10 * s, 10 * s, 6 * s); }
    }
    const path = () => { g.beginPath(); tr.xy.forEach((p, i) => g[i ? 'lineTo' : 'moveTo'](ox + p[0] * s, oy + p[1] * s)); if (tr.closed) g.closePath(); };
    g.lineJoin = 'round'; const rw = wide ? Math.max(9, 12 * s) : 15 * s;
    if (!wide) { g.fillStyle = '#34393a'; g.fillRect(bx.x, oy - rw / 2, bx.w, rw); g.setLineDash([3 * s, 3 * s]); g.lineDashOffset = -ox; g.strokeStyle = '#8c8d84'; g.lineWidth = 1.5; g.beginPath(); g.moveTo(bx.x, oy); g.lineTo(bx.x + bx.w, oy); g.stroke(); g.setLineDash([]); g.lineDashOffset = 0; for (let m = 100.6; m < tr.len - 20; m += 100.6) text(g, Math.round(m * 3.281 / 10) * 10 + ' ft', ox + m * s, oy - rw / 2 - 6, 13, C.dim, 'center'); }
    else { path(); g.strokeStyle = '#e8e2d2'; g.lineWidth = rw + 3; g.stroke(); path(); g.strokeStyle = '#3b4142'; g.lineWidth = rw; g.stroke(); if (follow) { g.setLineDash([3 * s, 5 * s]); path(); g.strokeStyle = '#8c8d84'; g.lineWidth = 1.5; g.stroke(); g.setLineDash([]); } }
    const mark = i => { const p = tr.xy[i], q = tr.xy[Math.min(tr.N - 1, i + 1)], o = tr.xy[Math.max(0, i - 1)], a = Math.atan2(q[1] - o[1], q[0] - o[0]); g.save(); g.translate(ox + p[0] * s, oy + p[1] * s); g.rotate(a); const n = 8, u = rw / n; for (let k = 0; k < n; k++) for (let j = 0; j < 2; j++) { g.fillStyle = (k + j) % 2 ? '#0d0f10' : '#f1ece0'; g.fillRect(j * u, -rw / 2 + k * u, u, u); } g.restore(); };
    mark(1); if (!tr.closed) mark(tr.N - 2);
    cars.forEach((c, n) => {
      const f = clamp(c.s / 2, 0, tr.N - 1.001), i = Math.floor(f), u = f - i, p = tr.xy[i], q = tr.xy[i + 1], a = Math.atan2(q[1] - p[1], q[0] - p[0]), side = (n ? 1 : -1) * rw * 0.23, x = ox + (p[0] + (q[0] - p[0]) * u) * s, y = oy + (p[1] + (q[1] - p[1]) * u) * s, big = !wide || follow, L = big ? 4.6 * s : 17, W = big ? 2 * s : 8;
      g.save(); g.translate(x, y); g.rotate(a); g.translate(0, side); poly(g, [[L / 2, -W * 0.3], [L * 2.6, -W * 1.6], [L * 2.6, W * 1.6], [L / 2, W * 0.3]]); const lg = g.createLinearGradient(L / 2, 0, L * 2.6, 0); lg.addColorStop(0, 'rgba(255,240,190,.55)'); lg.addColorStop(1, 'rgba(255,240,190,0)'); g.fillStyle = lg; g.fill();
      if (c.spinning && !c.done) { g.fillStyle = 'rgba(220,220,215,.35)'; for (let k = 0; k < 4; k++) { circ(g, -L * (0.55 + k * 0.28), (Math.random() - 0.5) * W * 1.6, W * (0.35 + k * 0.13)); g.fill(); } }
      g.beginPath(); g.roundRect(-L / 2, -W / 2, L, W, W * 0.3); g.fillStyle = c.col; g.fill(); g.strokeStyle = '#0d0f10'; g.lineWidth = 1; g.stroke(); g.fillStyle = '#1c2325'; g.beginPath(); g.roundRect(-L * 0.24, -W * 0.38, L * 0.42, W * 0.76, W * 0.2); g.fill(); g.fillStyle = c.brk ? '#ff2a12' : '#7a1c10'; g.fillRect(-L / 2, -W * 0.42, L * 0.07, W * 0.25); g.fillRect(-L / 2, W * 0.17, L * 0.07, W * 0.25); g.restore();
    });
    if (follow) { const m = Math.min(130, bx.w * 0.3), k = Math.min(m / (x1 - x0), m / (y1 - y0)), mx = bx.x + bx.w - m - 12, my = bx.y + 12, q = p => [mx + (p[0] - x0) * k, my + (p[1] - y0) * k]; g.fillStyle = 'rgba(14,16,17,.72)'; g.fillRect(mx - 8, my - 8, m + 16, (y1 - y0) * k + 16); g.beginPath(); tr.xy.forEach((p, i) => i % 4 || g[i ? 'lineTo' : 'moveTo'](...q(p))); if (tr.closed) g.closePath(); g.strokeStyle = '#a9aaa2'; g.lineWidth = 2.5; g.stroke(); [...cars].reverse().forEach(c => { circ(g, ...q(spot(c.s)), 5); g.fillStyle = c.col; g.fill(); }); }
    g.restore();
  }
  return { glow, T, puffs, shock, C, fit, text, dial, engine, chart, axle, plan, track, drag, tach, circ };
})();
