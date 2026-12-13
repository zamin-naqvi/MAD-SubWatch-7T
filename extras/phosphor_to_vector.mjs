import fs from 'node:fs';
import path from 'node:path';

const out = process.argv[2];
const names = fs.readFileSync(new URL('./phosphor_icons.txt', import.meta.url), 'utf8').split(/\s+/).filter(Boolean);
fs.mkdirSync(out, { recursive: true });

const missing = [];
for (const name of names) {
  const r = await fetch(`https://cdn.jsdelivr.net/npm/@phosphor-icons/core@2/assets/regular/${name}.svg`);
  if (!r.ok) { missing.push(name); continue; }
  const svg = await r.text();
  const paths = [...svg.matchAll(/<path[^>]*\sd="([^"]+)"/g)].map(m => m[1]);
  if (!paths.length || /<(circle|rect|line|polyline|polygon)/.test(svg)) { missing.push(name + '(shape)'); continue; }
  const body = paths.map(d => `    <path\n        android:fillColor="#FF000000"\n        android:pathData="${d}" />`).join('\n');
  const xml = `<vector xmlns:android="http://schemas.android.com/apk/res/android"\n    android:width="24dp"\n    android:height="24dp"\n    android:viewportWidth="256"\n    android:viewportHeight="256">\n${body}\n</vector>\n`;
  fs.writeFileSync(path.join(out, 'ph_' + name.replace(/-/g, '_') + '.xml'), xml);
}
console.log('done', names.length - missing.length, 'missing:', missing.join(', '));
