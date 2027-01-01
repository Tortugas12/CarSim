/* Sound: one looped recording of eight synthesized engine cycles, pitched by rpm. */
function audio() {
  const A = window.AudioContext || window.webkitAudioContext; if (!A) return null; const x = new A(), sr = x.sampleRate, n = Math.round(sr * 0.32), buf = x.createBuffer(1, n, sr), d = buf.getChannelData(0);
  for (let c = 0; c < 32; c++) { const at = Math.round((c * 0.01 + (c % 2 ? 0.0004 : 0)) * sr), v = 0.85 + Math.random() * 0.3 + (c % 4 === 1 ? 0.12 : 0); for (let i = 0; i < sr * 0.03; i++) { const t = i / sr; d[(at + i) % n] += v * Math.exp(-t * 190) * (Math.sin(TAU * 95 * t) + 0.6 * Math.sin(TAU * 212 * t + 0.6) + 0.35 * Math.sin(TAU * 430 * t) + (Math.random() - 0.5) * 0.35); } }
  const src = x.createBufferSource(); src.buffer = buf; src.loop = true; const body = x.createBiquadFilter(); body.type = 'peaking'; body.frequency.value = 160; body.gain.value = 7; const lp = x.createBiquadFilter(); lp.type = 'lowpass'; const g = x.createGain(); g.gain.value = 0; const sh = x.createWaveShaper(); sh.curve = Float32Array.from({ length: 257 }, (_, i) => Math.tanh((i / 128 - 1) * 2.2)); src.connect(sh).connect(body).connect(lp).connect(g); g.connect(x.destination); src.start();
  const w = x.createOscillator(), wg = x.createGain(); wg.gain.value = 0; w.connect(wg).connect(x.destination); w.start();
  const nb = x.createBuffer(1, sr, sr), nd = nb.getChannelData(0); for (let i = 0; i < sr; i++) nd[i] = Math.random() * 2 - 1;
  return { x, src, lp, g, w, wg, nb, on: true };
}
const TAU = Math.PI * 2;
function burst(freq, len, vol, q = 1) { if (!sound?.on) return; const { x, nb } = sound, s = x.createBufferSource(), f = x.createBiquadFilter(), g = x.createGain(); s.buffer = nb; f.type = 'bandpass'; f.frequency.value = freq; f.Q.value = q; g.gain.setValueAtTime(vol, x.currentTime); g.gain.exponentialRampToValueAtTime(0.001, x.currentTime + len); s.connect(f).connect(g).connect(x.destination); s.start(0, Math.random() * 0.5, len + 0.05); }
const pop = v => burst(260, 0.12, v, 0.8), ping = () => burst(5200, 0.04, 0.22, 9), hiss = () => burst(2600, 0.35, 0.3, 0.6);
function hear(rpm, load, boost, on, k = 1) { if (!sound) return; const rate = rpm * k / 3000, t = sound.x.currentTime, loud = sound.on && on && rate > 0.2 ? 0.1 + load * 0.2 : 0; sound.src.playbackRate.setTargetAtTime(Math.max(0.15, rate), t, 0.02); sound.g.gain.setTargetAtTime(loud * (S.b.parts.exhaust * 0.15 + 0.85), t, 0.04); sound.lp.frequency.setTargetAtTime(500 + load * 2600 + S.b.parts.exhaust * 500, t, 0.04); sound.w.frequency.setTargetAtTime((1800 + boost * 230) * (0.25 + 0.75 * k), t, 0.08); sound.wg.gain.setTargetAtTime(sound.on && on ? Math.min(0.028, boost * 0.0016) * k : 0, t, 0.08); }
const quiet = () => hear(900, 0, 0, false); document.addEventListener('visibilitychange', () => { if (document.hidden) { quiet(); live.want = 0; } });
const setSound = on => { try { if (on && !sound) sound = audio(); if (sound) { sound.on = on; sound.x.resume(); } } catch { sound = null; } const v = !!(sound && sound.on); $('snd').textContent = v ? 'Sound on' : 'Sound off'; $('snd').setAttribute('aria-pressed', v); };
$('snd').onclick = () => setSound(!(sound && sound.on));

