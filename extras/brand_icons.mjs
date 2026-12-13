import fs from 'node:fs';
import path from 'node:path';

const out = process.argv[2];
const wanted = {
  netflix: ['netflix'], spotify: ['spotify'], youtube: ['youtube'], prime: ['amazonprime', 'primevideo'],
  disney: ['disneyplus'], chatgpt: ['openai'], claude: ['claude', 'anthropic'], figma: ['figma'],
  notion: ['notion'], adobe: ['adobecreativecloud', 'adobe'], apple: ['applemusic', 'apple'],
  google: ['googleone', 'google'], icloud: ['icloud'], microsoft: ['microsoft365', 'microsoftoffice', 'microsoft'],
  dropbox: ['dropbox'], discord: ['discord'], xbox: ['xbox'], playstation: ['playstation'],
  linkedin: ['linkedin'], github: ['githubcopilot', 'github'], twitch: ['twitch'], duolingo: ['duolingo'],
  coursera: ['coursera'], gym: ['planetfitness']
};
fs.mkdirSync(out, { recursive: true });
const result = {};
for (const [key, slugs] of Object.entries(wanted)) {
  for (const slug of slugs) {
    const r = await fetch(`https://cdn.jsdelivr.net/npm/simple-icons@latest/icons/${slug}.svg`);
    if (!r.ok) continue;
    const svg = await r.text();
    const d = [...svg.matchAll(/<path[^>]*\sd="([^"]+)"/g)].map(m => m[1]);
    if (!d.length) continue;
    const body = d.map(p => `    <path\n        android:fillColor="#FF000000"\n        android:pathData="${p}" />`).join('\n');
    fs.writeFileSync(path.join(out, `si_${key}.xml`),
      `<vector xmlns:android="http://schemas.android.com/apk/res/android"\n    android:width="24dp"\n    android:height="24dp"\n    android:viewportWidth="24"\n    android:viewportHeight="24">\n${body}\n</vector>\n`);
    result[key] = slug;
    break;
  }
  if (!result[key]) result[key] = null;
}
console.log(JSON.stringify(result, null, 1));
