// Draws the original game's part pictures in a browser, one sheet of all of them, for the Kotlin picture test.
// Run: node tools/reference/export-part-pictures.js
const { chromium } = require('playwright');
const fs = require('fs');
const path = require('path');
const { pathToFileURL } = require('url');

const root = path.join(__dirname, '..', '..');
const page = pathToFileURL(path.join(root, 'reference/html-game/game/index.html')).href;
const font = path.join(root, 'render/src/main/res/font/saira_bold.ttf');
const out = path.join(root, 'render/src/test/resources/parts');

// One row for each shelf and one square for each part. The Kotlin test uses the same sizes.
const draw = () => {
  const cell = 120;
  const slots = Object.keys(PARTS);
  const canvas = document.createElement('canvas');
  canvas.width = cell * Math.max(...slots.map(k => PARTS[k].opts.length));
  canvas.height = cell * slots.length;
  const g = canvas.getContext('2d');
  g.fillStyle = '#202425';
  g.fillRect(0, 0, canvas.width, canvas.height);
  slots.forEach((slot, row) => PARTS[slot].opts.forEach((_, i) => {
    Views.art(g, slot, i, i * cell + cell / 2, row * cell + cell / 2, 50);
  }));
  return { slots, picture: canvas.toDataURL('image/png').split(',')[1] };
};

(async () => {
  const browser = await chromium.launch();
  const tab = await browser.newPage();
  await tab.route(/^https?:/, route => route.abort());
  await tab.goto(page);
  await tab.evaluate(async source => {
    const face = new FontFace('Saira Semi Condensed', `url(data:font/ttf;base64,${source})`, { weight: '700' });
    document.fonts.add(await face.load());
  }, fs.readFileSync(font).toString('base64'));
  const { slots, picture } = await tab.evaluate(draw);
  fs.mkdirSync(out, { recursive: true });
  fs.writeFileSync(path.join(out, 'parts.png'), Buffer.from(picture, 'base64'));
  fs.writeFileSync(path.join(out, 'rows.txt'), slots.join('\n') + '\n');
  await browser.close();
})();
