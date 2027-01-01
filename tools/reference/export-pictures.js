// Draws the original game's engine views in a browser and saves them for the Kotlin picture tests.
// Run: node tools/reference/export-pictures.js
const { chromium } = require('playwright');
const fs = require('fs');
const path = require('path');
const { pathToFileURL } = require('url');

const root = path.join(__dirname, '..', '..');
const page = pathToFileURL(path.join(root, 'reference/html-game/game/index.html')).href;
const fonts = path.join(root, 'render/src/main/res/font');
const out = path.join(root, 'render/src/test/resources/pictures');
const sizes = { front: [720, 640], side: [780, 530], top: [780, 530] };

// Each scene is a car and what its engine is doing. The Kotlin test reads the same list.
const still = { angle: 0, load: 0, thr: 0, flow: 0.2, turbine: 1, clock: 1.3, jx: 0.2, jy: -0.1, fr: 0.3, shake: 0,
  T: 88, egt: 0, harm: 0, nofire: false, lean: false, knock: 0, miss: 0, flo: 0, lifted: false, hot: false,
  slipping: false, blown: false, lamps: [0, 0, 0, 0], dead: [0, 0, 0, 0], smoke: [] };
const puff = (x, y, r, life, kind = {}) => ({ x, y, r, life, ...kind });
const scenes = [
  { name: 'stock', preset: 'stock', live: { angle: 30, load: 0.1, lamps: [0.8, 0, 0, 0.3] } },
  { name: 'street', preset: 'street', live: { angle: 400, load: 1, thr: 1, egt: 0.8, lamps: [0.1, 0, 0.6, 0.9],
    smoke: [puff(5, 8, 12, 0.8), puff(20, 16, 20, 0.4, { oil: true }), puff(2, 30, 9, 0.5, { fire: 1 })] } },
  { name: 'na', preset: 'na', live: { angle: 520, load: 0.8, thr: 0.8, egt: 0.5, flo: 0.5, harm: 60 } },
  { name: 'big', preset: 'big', live: { angle: 60, load: 1, thr: 1, egt: 1, knock: 3, lean: true, shake: 4 } },
  { name: 'trouble', preset: 'bomb', live: { angle: 200, load: 1, thr: 1, T: 120, egt: 0.9, miss: 0.5,
    lifted: true, hot: true, slipping: true, dead: [0.8, 0, 0.5, 0] } },
  { name: 'broken', parts: { induction: 6, ignition: 3, intercooler: 2, nitrous: 2, oiling: 1, gasket: 3, manifold: 2 },
    live: { angle: 680, blown: true, harm: 100, nofire: true } },
  { name: 'belt', parts: { induction: 9, intercooler: 1, cams: 3, fuel: 3, throttle: 1, oiling: 2 }, live: { angle: 300, load: 0.5, thr: 0.5 } },
  { name: 'cone', parts: { induction: 1, rods: 4, springs: 2, pistons: 5 }, live: { angle: 620, load: 0.5, thr: 0.4, lamps: [0, 1, 0, 0] } },
];

const draw = ([scene, view, [w, h]]) => {
  const canvas = document.createElement('canvas');
  canvas.width = w;
  canvas.height = h;
  const g = canvas.getContext('2d');
  g.fillStyle = '#202425';
  g.fillRect(0, 0, w, h);
  const box = { x: 0, y: 0, w, h };
  if (view === 'front') Draw.engine(g, w, h, box, scene.build, scene.live, false);
  else Views[view](g, box, scene.build, scene.live);
  return canvas.toDataURL('image/png').split(',')[1];
};

(async () => {
  const browser = await chromium.launch();
  const tab = await browser.newPage();
  await tab.route(/^https?:/, route => route.abort());
  await tab.goto(page);
  for (const [file, weight] of [['saira_semibold', 600], ['saira_bold', 700]]) {
    const data = fs.readFileSync(path.join(fonts, `${file}.ttf`)).toString('base64');
    await tab.evaluate(async ([source, w]) => {
      const face = new FontFace('Saira Semi Condensed', `url(data:font/ttf;base64,${source})`, { weight: String(w) });
      document.fonts.add(await face.load());
    }, [data, weight]);
  }
  fs.mkdirSync(out, { recursive: true });
  const ready = [];
  for (const scene of scenes) {
    const build = await tab.evaluate(s => {
      const b = s.preset ? structuredClone(Sim.PRESETS.find(p => p.id === s.preset).b) : Sim.stock();
      Object.assign(b.parts, s.parts);
      return b;
    }, scene);
    ready.push({ name: scene.name, build, live: { ...still, ...scene.live } });
  }
  for (const scene of ready) for (const view in sizes) {
    const picture = await tab.evaluate(draw, [scene, view, sizes[view]]);
    fs.writeFileSync(path.join(out, `${view}-${scene.name}.png`), Buffer.from(picture, 'base64'));
  }
  fs.writeFileSync(path.join(out, 'scenes.json'), JSON.stringify(ready, null, 1) + '\n');
  await browser.close();
})();
