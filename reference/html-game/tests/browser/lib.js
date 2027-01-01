const { chromium } = require('playwright');
const path = require('path'), fs = require('fs'), out = path.join(__dirname, '..', 'out'); fs.mkdirSync(out, { recursive: true });
const O = path.join(out, 'shot_'), URL = require('url').pathToFileURL(path.join(__dirname, '..', '..', 'game', 'index.html')).href, K = 'kitsune-demo-2';
module.exports = async jobs => {
  const b = await chromium.launch({ args: ['--autoplay-policy=no-user-gesture-required'] }), log = [];
  const mk = async (n, w, h, seed, sb) => { const c = await b.newContext({ viewport: { width: w, height: h } }), p = await c.newPage(); p.setDefaultTimeout(6000); p.on('pageerror', e => log.push(n + ' ' + e.stack.slice(0, 400)));
    await p.addInitScript(() => { const con = AudioNode.prototype.connect; AudioNode.prototype.connect = function (d, ...a) { if (d === this.context.destination) { if (!window.AN) { window.AN = this.context.createAnalyser(); AN.fftSize = 4096; } con.call(this, AN); } return con.call(this, d, ...a); }; window.rms = () => { if (!window.AN) return -1; const q = new Float32Array(4096); AN.getFloatTimeDomainData(q); return Math.sqrt(q.reduce((s, v) => s + v * v, 0) / 4096); }; });
    await p.goto(URL); await p.waitForTimeout(300); if (seed) { await p.evaluate(([K, s, sb]) => { const o = JSON.parse(localStorage.getItem(K)), t = sb ? o.sandbox : o.career; if (sb) o.mode = 'sandbox'; for (const k in s) if (k === 'parts' || k === 'tune') Object.assign(t.b[k], s[k]); else t[k] = s[k]; localStorage.setItem(K, JSON.stringify(o)); }, [K, seed, sb]); await p.reload(); await p.waitForTimeout(400); } return p; };
  const H = { b, mk, shot: (p, n) => p.screenshot({ path: O + n + '.png' }), nav: (p, v) => p.click('nav >> text=' + v), W: (p, t) => p.waitForTimeout(t), T: (p, s) => p.textContent(s), rms: p => p.evaluate(() => +rms().toFixed(4)), over: p => p.evaluate(() => document.documentElement.scrollWidth - innerWidth), K, URL, log };
  await Promise.all(Object.entries(jobs).map(async ([n, f]) => { const t = Date.now(); try { await f(H); console.log(n, 'ok', Date.now() - t); } catch (e) { log.push('STEP ' + n + ' ' + e.message.slice(0, 400)); } }));
  console.log(log.join('\n') || 'no errors'); await b.close(); if (log.length) process.exitCode = 1;
};
