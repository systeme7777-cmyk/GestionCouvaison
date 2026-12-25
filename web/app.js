'use strict';
/* ASTRO GEOMANCIE — version web (iPhone, Android, ordinateur). BY GIGABYTES ANSAR.
   Même moteur, mêmes textes et même serveur d'activation que l'application Android. */

// =====================================================================================
// Configuration
// =====================================================================================
const SUPA = 'https://brjygurugytgfbhioxkw.supabase.co/rest/v1/rpc/';
// Clé publique (« publishable ») : elle ne donne accès qu'aux fonctions d'activation.
const CLE = 'sb_publishable_oeLV_qL2oOWBk8ywLyMYzQ_8aqYXHmo';
const WHATSAPP = '221786870707';

// =====================================================================================
// Moteur géomantique (identique à Geomancie.kt)
// =====================================================================================
const CODES = {
  '1121': 1, '1222': 2, '2111': 3, '2212': 4, '1111': 5, '1212': 6, '2122': 7, '2221': 8,
  '1122': 9, '1221': 10, '2112': 11, '2211': 12, '1112': 13, '1211': 14, '2121': 15, '2222': 16,
};
const CODE_DE = {};
for (const [c, n] of Object.entries(CODES)) CODE_DE[n] = c;
const numero = l => CODES[l.join('')];
const lignesDe = n => CODE_DE[n].split('').map(Number);
const addition = (a, b) => a.map((v, i) => (v + b[i] === 3 ? 1 : 2));
const somme = l => l.reduce((a, b) => a + b, 0);

function bouclier(m) {
  const h = new Array(16);
  for (let i = 0; i < 4; i++) h[i] = m[i].slice();
  for (let i = 0; i < 4; i++) h[4 + i] = [0, 1, 2, 3].map(mere => m[mere][i]);
  h[8] = addition(h[0], h[1]);
  h[9] = addition(h[2], h[3]);
  h[10] = addition(h[4], h[5]);
  h[11] = addition(h[6], h[7]);
  h[12] = addition(h[8], h[9]);
  h[13] = addition(h[10], h[11]);
  h[14] = addition(h[12], h[13]);
  h[15] = addition(h[0], h[14]);
  return h;
}
function caseClient(ms) { const r = ms.reduce((a, f) => a + somme(f), 0) % 16; return r === 0 ? 16 : r; }
function probleme(ms) {
  const total = ms.slice(0, 12).reduce((a, f) => a + somme(f), 0);
  const reste = total % 12;
  return { total, reste, maison: reste === 0 ? 12 : reste };
}
function damir(ms) {
  const p13 = somme(ms[12]) % 2 === 0, p14 = somme(ms[13]) % 2 === 0;
  if (p13 !== p14) return null;
  const lignes = p13 ? [1, 2] : [0, 3];
  const diviseur = p13 ? 12 : 9;
  const total = ms.slice(0, 15).reduce((a, f) => a + lignes.filter(i => f[i] === 1).length, 0);
  const reste = total % diviseur;
  return { pair: p13, total, diviseur, reste, maison: reste === 0 ? diviseur : reste };
}
function numerotation(figures) {
  const d = figures[0];
  return Array.from({ length: 16 }, (_, i) => ((i + 1 - d + 16) % 16) + 1);
}
const hasard = () => Array.from({ length: 4 }, () => Array.from({ length: 4 }, () => 1 + Math.floor(Math.random() * 2)));

/** Lecture complète d'un thème (identique à Interpretation.kt). */
function lire(meres) {
  const maisons = bouclier(meres);
  const f = maisons.map(numero);
  const m = n => f[n - 1];
  const p = [];
  const regleJuge = {
    '1-12': ['p_rien', 'D'], '2-11': ['p_tout_bien', 'F'], '3-10': ['p_trahi', 'D'], '4-9': ['p_tristesse', 'D'],
    '7-6': ['p_accident', 'D'], '8-5': ['p_peur', 'D'], '14-15': ['p_tout_bien', 'F'], '13-16': ['p_rien', 'D'],
  };
  const rj = regleJuge[m(1) + '-' + m(15)];
  if (rj) p.push({ titre: 'p_titre_juge', texte: rj[0], ton: rj[1] });
  const same = (...h) => h.every(x => m(x) === m(h[0]));
  if (same(1, 8, 16)) p.push({ titre: 'p_titre_ni_bana', texte: 'p_rien', ton: 'D' });
  if (same(2, 10, 16)) p.push({ titre: 'p_titre_garcheque', texte: 'p_deplacement', ton: 'F' });
  else if (same(10, 16)) p.push({ titre: 'p_titre_massaya', texte: 'p_rapide', ton: 'F' });
  if (same(2, 6, 16)) p.push({ titre: 'p_titre_charchique', texte: 'p_une_fois', ton: 'N' });
  if (same(1, 6, 16)) p.push({ titre: 'p_titre_ni_dimi', texte: 'p_ne_realise_pas', ton: 'D' });
  else if (same(6, 16) && !same(2, 6, 16)) p.push({ titre: 'p_titre_dimi', texte: 'p_rien', ton: 'D' });
  if (same(8, 10)) p.push({ titre: 'p_titre_massaya_bana', texte: 'p_chef_village', ton: 'D' });
  if (same(9, 11)) p.push({ titre: 'p_titre_9_11', texte: 'p_chef_village', ton: 'D' });
  if (same(12, 16)) p.push({ titre: 'p_titre_demi_colaban', texte: 'p_renoncer', ton: 'D' });
  if (same(8, 11)) p.push({ titre: 'p_titre_8_11', texte: 'p_malade', ton: 'D' });
  if (m(16) === 15 || m(16) === 11) p.push({ titre: 'p_titre_sentence', texte: 'p_aine', ton: 'N' });
  if (m(9) === 1) p.push({ titre: 'p_titre_9', texte: 'p_rdv', ton: 'F' });
  if (m(1) === 2) p.push({ titre: 'p_titre_1', texte: 'p_francs', ton: 'N' });
  if (m(1) === 5) p.push({ titre: 'p_titre_1', texte: 'p_argent', ton: 'N' });
  const sante = [];
  for (let h = 2; h <= 12; h++) if (m(h) === m(1)) sante.push(h);
  const ou = [];
  for (let h = 2; h <= 16; h++) if (m(h) === m(1)) ou.push(h);
  const has = l => ou.some(x => l.includes(x));
  const quand = has([4, 8, 12, 16]) ? 'quand_annee' : has([3, 7, 11, 15]) ? 'quand_mois'
    : has([2, 6, 10, 14]) ? 'quand_semaine' : has([5, 9, 13]) ? 'quand_jours' : null;
  const pb = probleme(maisons);
  return {
    maisons, figures: f, caseClient: caseClient(maisons), quand, presages: p, sante,
    probleme: pb.maison, damir: damir(maisons), numerotation: numerotation(f),
  };
}
function sakla(maisons, choix) {
  if (choix.length < 2) return null;
  return choix.slice(1).reduce((acc, h) => addition(acc, maisons[h - 1]), maisons[choix[0] - 1]);
}

// =====================================================================================
// Astres et dignités (identique à Astres.kt)
// =====================================================================================
const ASTRES = [
  { id: 'saturne', sym: '♄', fig: [10, 8] },
  { id: 'jupiter', sym: '♃', fig: [3, 2] },
  { id: 'mars', sym: '♂\uFE0E', fig: [1, 7] },
  { id: 'soleil', sym: '☉', fig: [15, 9] },
  { id: 'venus', sym: '♀\uFE0E', fig: [12, 14] },
  { id: 'mercure', sym: '☿', fig: [16, 11] },
  { id: 'lune', sym: '☾', fig: [4, 5] },
  { id: 'tete', sym: '☊', fig: [6] },
  { id: 'queue', sym: '☋', fig: [13] },
];
const astreIndex = num => ASTRES.findIndex(a => a.fig.includes(num));
const TON_DIG = { bayt: 'F', sharaf: 'F', muthallatha: 'F', farah: 'F', awj: 'F', quwwa: 'F', wabal: 'D', hubut: 'D', hadid: 'D', nahs: 'D', lays: 'N' };
const SIGNES = [
  ['♈\uFE0E', 'belier', 'feu', 'mobile', 'FEU'], ['♉\uFE0E', 'taureau', 'terre', 'fixe', 'TERRE'],
  ['♊\uFE0E', 'gemeaux', 'air', 'double', 'AIR'], ['♋\uFE0E', 'cancer', 'eau', 'mobile', 'EAU'],
  ['♌\uFE0E', 'lion', 'feu', 'fixe', 'FEU'], ['♍\uFE0E', 'vierge', 'terre', 'double', 'TERRE'],
  ['♎\uFE0E', 'balance', 'air', 'mobile', 'AIR'], ['♏\uFE0E', 'scorpion', 'eau', 'fixe', 'EAU'],
  ['♐\uFE0E', 'sagittaire', 'feu', 'double', 'FEU'], ['♑\uFE0E', 'capricorne', 'terre', 'mobile', 'TERRE'],
  ['♒\uFE0E', 'verseau', 'air', 'fixe', 'AIR'], ['♓\uFE0E', 'poissons', 'eau', 'double', 'EAU'],
].map(([sym, nom, el, q, code], i) => ({ num: i + 1, sym, nom: 'signe_' + nom, el: 'el_' + el, q: 'q_' + q, code }));
const BRUT = [
  'hubut:21|hadid|bayt|sharaf:19|wabal|farah|lays|bayt||lays',
  'lays|lays|wabal|lays|bayt|hadid|sharaf:3|sharaf:3||sharaf',
  'hadid|wabal|lays|awj|awj|bayt|farah|||quwwa',
  'wabal|sharaf:15|hubut:27|lays|muthallatha|lays|bayt|||quwwa',
  'wabal|muthallatha|awj|bayt|farah|muthallatha|awj|||quwwa',
  'lays|wabal|farah|lays|hubut|sharaf:15|muthallatha|||nahs',
  'sharaf:21|awj|wabal|hubut:19|bayt+farah|muthallatha|lays|||quwwa',
  'lays|lays|bayt|lays|wabal|awj|hubut||bayt|muthallatha',
  'awj|bayt|lays|farah+hadid|hadid|wabal|lays||sharaf:3|muthallatha',
  'bayt|hubut:15|sharaf:27|lays|muthallatha|lays|wabal|||nahs',
  'bayt|farah|hadid|wabal|sharaf|muthallatha|lays|||nahs',
  'farah|bayt|muthallatha|lays|sharaf:27|hubut:15|muthallatha|||sharaf',
];
const TABLE = BRUT.map(l => l.split('|').map(c => (c.trim() === '' ? [] : c.split('+').map(p => {
  const [t, d] = p.split(':');
  return { type: t, degre: d ? parseInt(d, 10) : null };
}))));
const dignitesDe = (ai, signe) => TABLE[signe - 1][ai];
const NOMS_CELESTES = ['لوح', 'قلم', 'عرش', 'كرسي'];
const CELESTES_TRAD = ['celeste_lawh', 'celeste_qalam', 'celeste_arsh', 'celeste_kursi'];
const JOURS_NEG = [3, 5, 13, 16, 21, 26];
function jourLunaire(t) {
  for (const cal of ['islamic-umalqura', 'islamic']) {
    try {
      const parts = new Intl.DateTimeFormat('en-US-u-ca-' + cal, { day: 'numeric' }).formatToParts(new Date(t));
      const d = parseInt((parts.find(x => x.type === 'day') || {}).value, 10);
      if (d) return d;
    } catch (e) { /* calendrier non disponible */ }
  }
  return null;
}

// =====================================================================================
// Modes « par le moment » et « date de naissance » (identique à ModesCalcul.kt)
// =====================================================================================
const NOMS_MODES = ['Youssouf', 'Adama', 'Mahdi', 'Idriss', 'Ibrahim', 'Insa', 'Omar', 'Ayuba',
  "Allah Ta'ala", 'Sulaiman', 'Alioun', 'Nouh', 'Hassan', 'Yunus', 'Ousmane', 'Moussa'];
const reste16 = n => ((n % 16) + 16) % 16;
const figure16 = n => reste16(n) || 16;
function lignesMoment(m) {
  const a = m.annee + m.mois + m.jour;
  return [
    { cle: 'modes_n_amj', n: a }, { cle: 'modes_n_heure', n: m.heure },
    { cle: 'modes_n_minute', n: m.minute }, { cle: 'modes_n_somme3', n: a + m.heure + m.minute },
  ];
}
function lignesDate(j, mo, a) {
  return [
    { cle: 'modes_n_jour', n: j }, { cle: 'modes_n_mois', n: mo },
    { cle: 'modes_n_annee', n: a }, { cle: 'modes_n_somme_jma', n: j + mo + a },
  ];
}
function dateValide(j, m, a) {
  if (!(a >= 1 && a <= 9999) || !(m >= 1 && m <= 12) || j < 1) return false;
  const bis = (a % 4 === 0 && a % 100 !== 0) || a % 400 === 0;
  const max = m === 2 ? (bis ? 29 : 28) : [4, 6, 9, 11].includes(m) ? 30 : 31;
  return j <= max;
}
const heureValide = (h, mi) => h >= 0 && h <= 23 && mi >= 0 && mi <= 59;

// ---- Astronomie (Astro.kt, formules de J. Meeus)
const rad = d => d * Math.PI / 180, deg = r => r * 180 / Math.PI, norm = x => ((x % 360) + 360) % 360;
const jourJulien = ms => ms / 86400000 + 2440587.5;
const TERMES = [[0,0,1,0,6288774],[2,0,-1,0,1274027],[2,0,0,0,658314],[0,0,2,0,213618],[0,1,0,0,-185116],[0,0,0,2,-114332],
  [2,0,-2,0,58793],[2,-1,-1,0,57066],[2,0,1,0,53322],[2,-1,0,0,45758],[0,1,-1,0,-40923],[1,0,0,0,-34720],
  [0,1,1,0,-30383],[2,0,0,-2,15327],[0,0,1,2,-12528],[0,0,1,-2,10980],[4,0,-1,0,10675],[0,0,3,0,10034],
  [4,0,-2,0,8548],[2,1,-1,0,-7888],[2,1,0,0,-6766],[1,0,-1,0,-5163],[1,1,0,0,4987],[2,-1,1,0,4036],
  [2,0,2,0,3994],[4,0,0,0,3861],[2,0,-3,0,3665],[0,1,-2,0,-2689],[2,0,-1,2,-2602],[2,-1,-2,0,2390],
  [1,0,1,0,-2348],[2,-2,0,0,2236],[0,1,2,0,-2120],[0,2,0,0,-2069],[2,-2,-1,0,2048],[2,0,1,-2,-1773],
  [2,0,0,2,-1595],[4,-1,-1,0,1215],[0,0,2,2,-1110],[3,0,-1,0,-892],[2,1,1,0,-810],[4,-1,-2,0,759],
  [0,2,-1,0,-713],[2,2,-1,0,-700],[2,1,-2,0,691],[2,-1,0,-2,596],[4,0,1,0,549],[0,0,4,0,537],
  [4,-1,0,0,520],[1,0,-2,0,-487],[2,1,0,-2,-399],[0,0,2,-2,-381],[1,1,1,0,351],[3,0,-2,0,-340],
  [4,0,-3,0,330],[2,-1,2,0,327],[0,2,1,0,-323],[1,1,-1,0,299],[2,0,3,0,294]];
function longitudeLune(jj) {
  const t = (jj - 2451545) / 36525;
  const lp = norm(218.3164477 + 481267.88123421 * t - 0.0015786 * t * t);
  const d = norm(297.8501921 + 445267.1114034 * t - 0.0018819 * t * t);
  const m = norm(357.5291092 + 35999.0502909 * t);
  const mp = norm(134.9633964 + 477198.8675055 * t + 0.0087414 * t * t);
  const f = norm(93.2720950 + 483202.0175233 * t - 0.0036539 * t * t);
  const e = 1 - 0.002516 * t - 0.0000074 * t * t;
  let s = 0;
  for (const x of TERMES) s += x[4] * Math.pow(e, Math.abs(x[1])) * Math.sin(rad(x[0] * d + x[1] * m + x[2] * mp + x[3] * f));
  const a1 = norm(119.75 + 131.849 * t), a2 = norm(53.09 + 479264.290 * t);
  s += 3958 * Math.sin(rad(a1)) + 1962 * Math.sin(rad(lp - f)) + 318 * Math.sin(rad(a2));
  const om = norm(125.04452 - 1934.136261 * t), ls = norm(280.4665 + 36000.7698 * t), lm = norm(218.3165 + 481267.8813 * t);
  const nut = (-17.20 * Math.sin(rad(om)) - 1.32 * Math.sin(rad(2 * ls)) - 0.23 * Math.sin(rad(2 * lm)) + 0.21 * Math.sin(rad(2 * om))) / 3600;
  return norm(lp + s / 1e6 + nut);
}
function ascendant(jj, lat, lon) {
  const t = (jj - 2451545) / 36525;
  const gmst = norm(280.46061837 + 360.98564736629 * (jj - 2451545) + 0.000387933 * t * t - t * t * t / 38710000);
  const lst = norm(gmst + lon), eps = 23.439291 - 0.0130042 * t;
  return norm(deg(Math.atan2(Math.cos(rad(lst)), -(Math.sin(rad(lst)) * Math.cos(rad(eps)) + Math.tan(rad(lat)) * Math.sin(rad(eps))))));
}
function position(l) {
  l = norm(l);
  const signe = Math.min(11, Math.floor(l / 30));
  const dans = l - signe * 30;
  let d = Math.floor(dans), mi = Math.floor((dans - d) * 60);
  if (mi >= 60) { mi = 0; d++; }
  return { signe, d, mi };
}

// ---- Heure et fuseau du lieu (HeureLieu.kt)
function utcMs(y, mo, d, h, mi) { const x = new Date(0); x.setUTCFullYear(y, mo - 1, d); x.setUTCHours(h, mi, 0, 0); return x.getTime(); }
function decalageMin(fuseau, t) {
  if (typeof fuseau === 'number') return fuseau;
  const f = new Intl.DateTimeFormat('en-US', {
    timeZone: fuseau, hourCycle: 'h23', era: 'short', year: 'numeric', month: 'numeric', day: 'numeric',
    hour: 'numeric', minute: 'numeric', second: 'numeric',
  });
  const p = {};
  for (const x of f.formatToParts(new Date(t))) p[x.type] = x.value;
  let an = +p.year;
  if (p.era && /^B/i.test(p.era)) an = 1 - an;
  const u = utcMs(an, +p.month, +p.day, +p.hour % 24, +p.minute) + (+p.second) * 1000;
  return Math.round((u - t) / 60000);
}
function versUT(m, fuseau) {
  const g = utcMs(m.annee, m.mois, m.jour, m.heure, m.minute);
  const o = decalageMin(fuseau, g);
  let ut = g - o * 60000;
  const o2 = decalageMin(fuseau, ut);
  if (o2 !== o) ut = g - o2 * 60000;
  return ut;
}
function momentUTC(ms) {
  const x = new Date(ms);
  return { annee: x.getUTCFullYear(), mois: x.getUTCMonth() + 1, jour: x.getUTCDate(), heure: x.getUTCHours(), minute: x.getUTCMinutes() };
}
const heureLocaleExacte = (ut, lon) => momentUTC(ut + Math.round(lon * 4 * 60000));
function texteDecalage(min) {
  const s = min < 0 ? '−' : '+', a = Math.abs(min);
  return a % 60 === 0 ? `UTC${s}${a / 60}` : `UTC${s}${Math.floor(a / 60)}:${deux(a % 60)}`;
}

// ---- Villes hors ligne (Villes.kt)
let VILLES = null, villesPromesse = null;
function chargerVilles() {
  if (VILLES) return Promise.resolve(VILLES);
  if (!villesPromesse) {
    villesPromesse = fetch('data/villes.txt').then(r => { if (!r.ok) throw new Error(); return r.text(); }).then(txt => {
      const l = [];
      for (const ligne of txt.split('\n')) {
        const p = ligne.split('\t');
        if (p.length < 8) continue;
        l.push({ nom: p[0], autres: p[1], pays: p[2], lat: +p[3], lon: +p[4], fuseau: p[5], cles: ';' + p[7] + ';' });
      }
      VILLES = l;
      return l;
    }).catch(() => { villesPromesse = null; VILLES = []; return []; });
  }
  return villesPromesse;
}
const simplifier = s => s.normalize('NFD').replace(/\p{M}+/gu, '').toLowerCase()
  .replace(/-/g, ' ').replace(/;/g, ' ').replace(/\s+/g, ' ').trim();
const nomsVille = v => [v.nom].concat(v.autres ? v.autres.split(';') : []);
function chercherVilles(requete, max = 12) {
  const q = simplifier(requete);
  if (q.length < 2 || !VILLES) return [];
  const exact = ';' + q + ';', debut = ';' + q;
  const nomA = (v, pos) => { let k = 0; for (let i = 0; i < pos; i++) if (v.cles[i] === ';') k++; return nomsVille(v)[k - 1] || v.nom; };
  const ex = [], de = [];
  for (const v of VILLES) {
    const e = v.cles.indexOf(exact);
    if (e >= 0) { ex.push({ v, nom: nomA(v, e + 1) }); if (ex.length >= max) break; }
    else if (de.length < max) { const d = v.cles.indexOf(debut); if (d >= 0) de.push({ v, nom: nomA(v, d + 1) }); }
  }
  return ex.concat(de).slice(0, max);
}
let nomsPays = null;
function nomPays(cc) {
  try { if (!nomsPays) nomsPays = new Intl.DisplayNames(['fr'], { type: 'region' }); return nomsPays.of(cc) || cc; } catch (e) { return cc; }
}

// =====================================================================================
// Stockage local
// =====================================================================================
const stock = {
  lire(k, def) { try { const v = localStorage.getItem('astro_' + k); return v === null ? def : JSON.parse(v); } catch (e) { return def; } },
  ecrire(k, v) { try { localStorage.setItem('astro_' + k, JSON.stringify(v)); } catch (e) { /* stockage plein ou bloqué */ } },
};
// ---- Copies de secours de l'identifiant et de l'activation.
// Safari et Chrome peuvent effacer le stockage local : on garde aussi une copie dans
// IndexedDB, le cache et un cookie, et on recopie partout au démarrage.
const SECOURS = ['appareil', 'active'];
const cookie = {
  lire(k) { const m = document.cookie.match(new RegExp('(?:^|; )astro_' + k + '=([^;]*)')); return m ? decodeURIComponent(m[1]) : null; },
  ecrire(k, v) { try { document.cookie = `astro_${k}=${encodeURIComponent(v)}; max-age=34560000; path=/; samesite=lax; secure`; } catch (e) { /* */ } },
};
function idb() {
  return new Promise((ok, ko) => {
    try {
      const r = indexedDB.open('astro', 1);
      r.onupgradeneeded = () => r.result.createObjectStore('kv');
      r.onsuccess = () => ok(r.result);
      r.onerror = () => ko(r.error);
    } catch (e) { ko(e); }
  });
}
async function idbLire(k) {
  const db = await idb();
  return new Promise(ok => { const t = db.transaction('kv').objectStore('kv').get(k); t.onsuccess = () => ok(t.result == null ? null : t.result); t.onerror = () => ok(null); });
}
async function idbEcrire(k, v) {
  const db = await idb();
  return new Promise(ok => { const t = db.transaction('kv', 'readwrite'); t.objectStore('kv').put(v, k); t.oncomplete = () => ok(); t.onerror = () => ok(); });
}
const urlSecours = k => new URL('__astro/' + k, location.href).toString();
async function cacheLire(k) { const r = await (await caches.open('astro-secours')).match(urlSecours(k)); return r ? r.text() : null; }
async function cacheEcrire(k, v) { await (await caches.open('astro-secours')).put(urlSecours(k), new Response(v)); }
function sauverPartout(k, v) {
  const t = JSON.stringify(v);
  cookie.ecrire(k, t);
  idbEcrire(k, t).catch(() => {});
  if (window.caches) cacheEcrire(k, t).catch(() => {});
}
async function restaurerSecours() {
  try { if (navigator.storage && navigator.storage.persist) await navigator.storage.persist(); } catch (e) { /* */ }
  for (const k of SECOURS) {
    let v = stock.lire(k, null);
    if (v === null || v === false) {
      const copies = [cookie.lire(k)];
      try { copies.push(await idbLire(k)); } catch (e) { /* */ }
      try { if (window.caches) copies.push(await cacheLire(k)); } catch (e) { /* */ }
      for (const c of copies) {
        if (c == null) continue;
        try { const x = JSON.parse(c); if (x !== null && x !== false) { v = x; break; } } catch (e) { /* */ }
      }
    }
    if (v !== null && v !== false) { stock.ecrire(k, v); sauverPartout(k, v); }
  }
}
function marquerActive() { stock.ecrire('active', true); sauverPartout('active', true); }

function identifiantAppareil() {
  let id = stock.lire('appareil', null);
  if (!id) {
    id = (crypto.randomUUID ? crypto.randomUUID() : Date.now().toString(36) + Math.random().toString(36).slice(2)) + '-web';
    stock.ecrire('appareil', id);
    sauverPartout('appareil', id);
  }
  return id;
}
async function codeAppareil() {
  const alphabet = 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789';
  const data = new TextEncoder().encode('astro-geomancie:' + identifiantAppareil());
  const h = new Uint8Array(await crypto.subtle.digest('SHA-256', data));
  let s = '';
  for (let i = 0; i < 8; i++) s += alphabet[h[i] % alphabet.length];
  return s.slice(0, 4) + '-' + s.slice(4);
}
const historique = {
  tout() {
    return (stock.lire('historique', []) || []).map(o => ({
      id: o.id, date: o.date, client: o.client || '', question: o.question || '',
      meres: o.meres.split('-').map(s => s.split('').map(Number)),
    })).sort((a, b) => b.date - a.date);
  },
  ecrire(items) { stock.ecrire('historique', items.map(c => ({ id: c.id, date: c.date, client: c.client, question: c.question, meres: c.meres.map(m => m.join('')).join('-') }))); },
  ajouter(c) { this.ecrire(this.tout().filter(x => x.id !== c.id).concat([c])); },
  supprimer(id) { this.ecrire(this.tout().filter(x => x.id !== id)); },
};

// =====================================================================================
// Activation (même serveur que l'application Android)
// =====================================================================================
async function appel(fonction, corps) {
  try {
    const r = await fetch(SUPA + fonction, {
      method: 'POST', headers: { apikey: CLE, 'Content-Type': 'application/json' }, body: JSON.stringify(corps),
    });
    if (!r.ok) return null;
    return (await r.text()).trim().replace(/^"|"$/g, '');
  } catch (e) { return null; }
}
async function statutActivation() {
  const r = await appel('astro_statut', { p_code: ETAT.code, p_appareil: identifiantAppareil() });
  if (r === null) return null;
  const actif = r === 'true';
  if (actif) marquerActive();
  return actif;
}
async function activerCode(code) {
  const r = await appel('astro_activer', { p_code: code.trim(), p_appareil: identifiantAppareil() });
  if (r === null) return 'reseau';
  if (r === 'ok') { marquerActive(); return 'ok'; }
  return r === 'deja_utilise' ? 'deja' : 'invalide';
}
const adminActiver = (code, mdp) => appel('astro_admin_activer', { p_code: code.trim().toUpperCase(), p_secret: mdp });

// =====================================================================================
// Langues et données
// =====================================================================================
const LANGUES = [['fr', 'Français'], ['en', 'English'], ['ar', 'العربية']];
const EXTRA = {
  fr: { verrou_ios: "Sur iPhone : installez d'abord l'application sur l'écran d'accueil (Partager → Sur l'écran d'accueil), puis ouvrez-la par son icône avant d'envoyer votre code. Dans Safari et dans l'icône, le code n'est pas le même.", install_ios: 'Sur iPhone : touchez Partager ⎋ dans Safari, puis « Sur l\'écran d\'accueil » pour installer l\'application.', install_autre: 'Pour installer : menu ⋮ du navigateur → « Installer l\'application » ou « Ajouter à l\'écran d\'accueil ».', copier: 'Copier', copie: 'Copié' },
  en: { verrou_ios: 'On iPhone: first add the app to your Home Screen (Share → Add to Home Screen), then open it from its icon before sending your code. Safari and the icon show different codes.', install_ios: 'On iPhone: tap Share ⎋ in Safari, then “Add to Home Screen” to install the app.', install_autre: 'To install: browser menu ⋮ → “Install app” or “Add to Home screen”.', copier: 'Copy', copie: 'Copied' },
  ar: { verrou_ios: 'على الآيفون: ثبّت التطبيق أولاً على الشاشة الرئيسية (مشاركة ← إضافة إلى الشاشة الرئيسية)، ثم افتحه من أيقونته قبل إرسال رمزك. الرمز في سفاري يختلف عن الرمز في الأيقونة.', install_ios: 'على الآيفون: اضغط مشاركة ⎋ في سفاري، ثم « إضافة إلى الشاشة الرئيسية » لتثبيت التطبيق.', install_autre: 'للتثبيت: قائمة المتصفح ⋮ ← « تثبيت التطبيق » أو « إضافة إلى الشاشة الرئيسية ».', copier: 'نسخ', copie: 'تم النسخ' },
};
let TXT = {};
function T(cle, ...args) {
  let s = TXT[cle];
  if (s === undefined) s = (EXTRA[ETAT.langue] || EXTRA.fr)[cle];
  if (s === undefined) return cle;
  let i = 0;
  return s.replace(/%(?:(\d+)\$)?([sd])/g, (_, n, t) => {
    const v = n ? args[+n - 1] : args[i++];
    return v === undefined ? '' : String(v);
  });
}
const cache = {};
async function json(url) {
  if (!cache[url]) cache[url] = fetch(url).then(r => { if (!r.ok) throw new Error(url); return r.json(); });
  return cache[url];
}
async function chargerDonnees(langue) {
  TXT = await json('i18n/' + langue + '.json');
  const base = JSON.parse(JSON.stringify(await json('data/geomancie.json')));
  const trad = langue === 'fr' ? null : await json('data/geomancie_' + langue + '.json').catch(() => null);
  const fusion = (o, t) => {
    if (!t) return;
    for (const [k, v] of Object.entries(t)) {
      const vide = (typeof v === 'string' && v.trim() === '') || (Array.isArray(v) && v.length === 0);
      if (!vide) o[k] = v;
    }
  };
  const figures = base.figures.map(o => {
    const elementCode = o.element;
    fusion(o, trad && trad.figures && trad.figures[String(o.num)]);
    return Object.assign(o, {
      elementCode, lignes: o.code.split('').map(Number),
      sacrificesMaisons: o.sacrificesMaisons || Array(16).fill(''),
      sacrificesIntro: o.sacrificesIntro || '', resume: o.resume || '',
    });
  });
  const maisons = base.maisons.map(o => { fusion(o, trad && trad.maisons && trad.maisons[String(o.num)]); return o; });
  return { figures, maisons, figure: n => figures[n - 1], maison: n => maisons[n - 1] };
}

// =====================================================================================
// Outils d'affichage
// =====================================================================================
const esc = s => String(s == null ? '' : s).replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
const deux = n => String(n).padStart(2, '0');
const COUL = { FEU: 'var(--feu)', AIR: 'var(--air)', EAU: 'var(--eau)', TERRE: 'var(--terre)' };
const COULHEX = { FEU: '#C0441C', AIR: '#2E6C9A', EAU: '#17786E', TERRE: '#6E4A22' };
const coulEl = e => COUL[String(e || '').toUpperCase().trim()] || 'var(--accent)';
const hexEl = e => COULHEX[String(e || '').toUpperCase().trim()] || '#9C4F1E';
const coulTon = t => (t === 'F' ? 'var(--favorable)' : t === 'D' ? 'var(--defavorable)' : 'var(--accent)');
const chevron = () => (ETAT.langue === 'ar' ? '‹' : '›');
const alpha = (hex, a) => hex + Math.round(a * 255).toString(16).padStart(2, '0');

function pts(l, p = 8, col = '#9C4F1E') {
  const e = p * 0.9;
  let h = `<span class="fig" style="gap:${(e * 0.8).toFixed(1)}px">`;
  for (const n of l) {
    h += `<span class="rang" style="gap:${(e * 1.4).toFixed(1)}px">`;
    for (let i = 0; i < n; i++) h += `<i class="dot" style="width:${p}px;height:${p}px;background:radial-gradient(circle,#C98A45,${col})"></i>`;
    h += '</span>';
  }
  return h + '</span>';
}
const titreSection = t => `<div class="titre-section"><span class="point"></span><h3>${esc(t)}</h3><span class="ligne"></span></div>`;
const barre = (titre, action = 'retour') => `<div class="barre"><button class="retour" data-a="${action}" aria-label="${esc(T('retour'))}">←</button><h2>${esc(titre)}</h2></div>`;
const puce = (t, hex) => `<span class="puce" style="color:${hex};background:${alpha(hex, 0.14)};border-color:${alpha(hex, 0.45)}">${esc(t)}</span>`;
const info = (label, v) => (String(v || '').trim() === '' ? '' : `<div class="info"><div class="label">${esc(label)}</div><div class="v">${esc(v)}</div></div>`);
function dignite(d, { compacte = false, sansDetail = false } = {}) {
  if (!d || !d.length) return '';
  const ton = d.some(x => TON_DIG[x.type] === 'F') ? 'F' : TON_DIG[d[0].type];
  const hex = ton === 'F' ? '#2E7D4F' : ton === 'D' ? '#B3261E' : '#7A5C3A';
  const noms = d.map(x => T('dig_' + x.type));
  const t = sansDetail
    ? noms.map(n => n.split(' (')[0].split(' ☆')[0].trim()).join(' + ')
    : d.map((x, i) => noms[i] + (x.degre != null ? ` ${x.degre}°` : '')).join(' + ');
  return `<span class="dignite${compacte ? ' compacte' : ''}" style="color:${hex};background:${alpha(hex, 0.12)};border-color:${alpha(hex, 0.35)}">${esc(t)}</span>`;
}
function dateTexte(t) {
  const d = new Date(t);
  const loc = ETAT.langue === 'ar' ? 'ar' : ETAT.langue;
  try {
    return new Intl.DateTimeFormat(loc, { day: 'numeric', month: 'short', year: 'numeric' }).format(d) + ' · ' + deux(d.getHours()) + ':' + deux(d.getMinutes());
  } catch (e) { return d.toLocaleString(); }
}
const symAstre = (a, taille) => `<div class="sym-astre" style="width:${taille}px;height:${taille}px;font-size:${taille * 0.5}px">${a.sym}</div>`;

// =====================================================================================
// État et navigation
// =====================================================================================
const ETAT = { pile: [], langue: 'fr', D: null, premium: false, code: '', feuille: null };
const haut = () => ETAT.pile[ETAT.pile.length - 1];
function aller(ecran) {
  ETAT.pile.push(ecran);
  try { history.pushState({ n: ETAT.pile.length }, ''); } catch (e) { /* navigateur ancien */ }
  window.scrollTo(0, 0);
  rendre();
}
function remplacer(ecran) { ETAT.pile[ETAT.pile.length - 1] = ecran; window.scrollTo(0, 0); rendre(); }
function retour() {
  if (ETAT.feuille) { fermerFeuille(); return; }
  if (ETAT.pile.length > 1) history.back();
}
window.addEventListener('popstate', () => {
  if (ETAT.feuille) { ETAT.feuille = null; rendreFeuille(); try { history.pushState({ n: ETAT.pile.length }, ''); } catch (e) { /* */ } return; }
  if (ETAT.pile.length > 1) {
    ETAT.pile.pop();
    const y = haut().scroll || 0;
    rendre();
    window.scrollTo(0, y);
  }
});
const premiumOu = e => aller(ETAT.premium ? e : { e: 'verrou' });

function rendre() {
  document.documentElement.lang = ETAT.langue;
  document.documentElement.dir = ETAT.langue === 'ar' ? 'rtl' : 'ltr';
  const h = haut();
  const f = ECRANS[h.e];
  document.getElementById('app').innerHTML = `<div class="ecran">${f(h)}</div>`;
  h.vu = true;
  if (h.e === 'accueil') demarrerMedaillon(); else arreterMedaillon();
}
// mémorise la position de défilement de l'écran courant
window.addEventListener('scroll', () => { const h = haut(); if (h) h.scroll = window.scrollY; }, { passive: true });

// =====================================================================================
// Écran : Accueil
// =====================================================================================
let minuterie = null, figMedaillon = 1;
function demarrerMedaillon() {
  if (minuterie) return;
  minuterie = setInterval(() => {
    const el = document.getElementById('medaillon');
    if (!el) return;
    figMedaillon = figMedaillon % 16 + 1;
    el.style.opacity = 0;
    setTimeout(() => { el.innerHTML = pts(lignesDe(figMedaillon), 12); el.style.opacity = 1; }, 350);
  }, 1600);
}
function arreterMedaillon() { if (minuterie) { clearInterval(minuterie); minuterie = null; } }

function carteMenu(titre, sous, sym, action) {
  return `<div class="carte carte-menu cliquable" data-a="${action}"><div class="sym">${sym}</div><div class="txt"><div class="titreL">${esc(titre)}</div><div class="corpsM t2">${esc(sous)}</div></div><div class="chevron">${chevron()}</div></div>`;
}
const estInstallee = () => window.matchMedia('(display-mode: standalone)').matches || window.navigator.standalone === true;
const estIOS = () => /iphone|ipad|ipod/i.test(navigator.userAgent) || (navigator.platform === 'MacIntel' && navigator.maxTouchPoints > 1);

function ecranAccueil() {
  const nb = historique.tout().length;
  const verrou = '🔒  ' + T('verrou_titre');
  return `<div class="accueil">
    <div class="langues">${LANGUES.map(([c, n]) => `<button class="${c === ETAT.langue ? 'actif' : ''}" data-a="langue" data-v="${c}">${n}</button>`).join('')}</div>
    <div class="medaillon"><span id="medaillon" class="fig-wrap" style="transition:opacity .35s">${pts(lignesDe(figMedaillon), 12)}</span></div>
    <h1 class="nom-app" id="nom-app">${esc(T('app_name'))}</h1>
    <div class="signature">${esc(T('signature'))}</div>
    <div class="menu">
      ${carteMenu(T('menu_tirage'), T('menu_tirage_sous'), '✦', 'tirage')}
      ${carteMenu(T('menu_consultations'), !ETAT.premium ? verrou : nb === 0 ? T('consultations_aucune') : T('consultations_nb', nb), '☾', 'historique')}
      ${carteMenu(T('menu_figures'), ETAT.premium ? T('menu_figures_sous') : verrou, '◈', 'figures')}
      ${carteMenu(T('menu_astres'), ETAT.premium ? T('menu_astres_sous') : verrou, '☉', 'astres')}
    </div>
    ${estInstallee() ? '' : `<div class="installer">${esc(estIOS() ? T('install_ios') : T('install_autre'))}</div>`}
  </div>`;
}

// =====================================================================================
// Écran : Nouveau tirage (sélecteur de mode + tirage manuel + modes)
// =====================================================================================
function nouveauTirage() {
  return {
    e: 'tirage', mode: 0, client: '', question: '', meres: [[1, 1, 1, 1], [1, 1, 1, 1], [1, 1, 1, 1], [1, 1, 1, 1]],
    mo: Object.assign(maintenant(), { nom: '', question: '' }),
    na: { jour: '', mois: '', annee: '', heure: '', minute: '', nom: '', niveau: 1, recherche: '', choisie: null, manuel: false, lat: '', lon: '', dec: '', exacte: true },
  };
}
function maintenant() {
  const d = new Date();
  return { jour: String(d.getDate()), mois: String(d.getMonth() + 1), annee: String(d.getFullYear()), heure: String(d.getHours()), minute: String(d.getMinutes()) };
}
function ecranTirage(s) {
  const modes = [['modes_classique', 0], ['modes_moment', 1], ['modes_naissance', 2]];
  const sel = `<div class="selecteur">${modes.map(([k, i]) => `<button class="${s.mode === i ? 'actif' : ''}" data-a="mode" data-v="${i}">${esc(T(k))}</button>`).join('')}</div>`;
  if (s.mode === 1) return sel + ecranMoment(s);
  if (s.mode === 2) return sel + ecranNaissance(s);
  return sel + ecranManuel(s);
}
const champ = (id, label, valeur, extra = '') => `<label class="champ"><input id="${id}" data-i="${id}" value="${esc(valeur)}" placeholder=" " ${extra}><span>${esc(label)}</span></label>`;
const champNum = (id, label, valeur, max) => champ(id, label, valeur, `inputmode="numeric" maxlength="${max}" autocomplete="off"`);

function ecranManuel(s) {
  const D = ETAT.D;
  let meres = '';
  for (let i = 3; i >= 0; i--) {
    const l = s.meres[i];
    meres += `<div class="mere"><div class="tete"><b>${i + 1}</b><span class="label">${esc(T('mere'))}</span></div>`;
    l.forEach((n, k) => { meres += `<div class="ligne-m" data-a="ligne" data-v="${i},${k}">${'<i></i>'.repeat(n)}</div>`; });
    meres += `<div class="nomf">${esc(D.figure(numero(l)).latin)}</div></div>`;
  }
  return `${barre(T('menu_tirage'))}
  <div class="pad18">
    ${champ('client', T('champ_client'), s.client, 'autocomplete="off"')}
    ${champ('question', T('champ_question'), s.question, 'autocomplete="off"')}
    ${titreSection(T('meres_titre'))}
    <div class="corpsM t2">${esc(T('meres_aide'))}</div>
    <div class="meres" style="margin-top:14px">
      <div class="etiquettes">${['ligne_tete', 'ligne_cou', 'ligne_ventre', 'ligne_pieds'].map(k => `<div>${esc(T(k))}</div>`).join('')}</div>
      ${meres}
    </div>
    <div style="margin-top:22px"><button class="bouton vide" data-a="hasard">${esc(T('hasard'))}</button></div>
  </div>
  <div class="bas-fixe"><button class="bouton" data-a="reveler-manuel">${esc(T('reveler'))}</button></div>`;
}

function lireMoment(o, avecHeure = true) {
  const j = parseInt(o.jour, 10), m = parseInt(o.mois, 10), a = parseInt(o.annee, 10);
  if (!dateValide(j, m, a)) return null;
  if (!avecHeure) return { jour: j, mois: m, annee: a };
  const h = parseInt(o.heure, 10), mi = parseInt(o.minute, 10);
  if (isNaN(h) || isNaN(mi) || !heureValide(h, mi)) return null;
  return { jour: j, mois: m, annee: a, heure: h, minute: mi };
}
const texteMoment = m => `${deux(m.jour)}/${deux(m.mois)}/${m.annee} ${deux(m.heure)}:${deux(m.minute)}`;
const champsDate = (p, o) => `<div class="rangee">${champNum(p + 'jour', T('modes_jour'), o.jour, 2)}${champNum(p + 'mois', T('modes_mois'), o.mois, 2)}<div style="flex:1.4">${champNum(p + 'annee', T('modes_annee'), o.annee, 4)}</div></div>`;
const champsHeure = (p, o) => `<div class="rangee">${champNum(p + 'heure', T('modes_heure'), o.heure, 2)}${champNum(p + 'minute', T('modes_minute'), o.minute, 2)}</div>`;

function carteCalcul(lignes) {
  if (!lignes) return `<div class="corpsM rouge mt10">${esc(T('modes_date_invalide'))}</div>`;
  return `${titreSection(T('modes_calcul'))}<div class="carte"><div class="corpsM t2">${esc(T('modes_regle'))}</div>
    <div style="margin-top:8px">${lignes.map((l, i) => {
    const f = figure16(l.n);
    return `<div class="calc-ligne"><div class="txt"><div class="label accent">${esc(T('modes_mere', i + 1))}</div>
      <div class="corpsM">${esc(T(l.cle))} = ${l.n}</div>
      <div class="titreM">${esc(T('modes_reste', reste16(l.n)))}  →  ${f} · ${esc(NOMS_MODES[f - 1])}</div></div>
      <div style="width:48px;display:flex;justify-content:center">${pts(lignesDe(f), 7)}</div></div>`;
  }).join('')}</div></div>`;
}

function ecranMoment(s) {
  return `${barre(T('modes_titre_moment'))}
  <div class="pad18">
    ${champ('mo_nom', T('modes_nom'), s.mo.nom, 'autocomplete="off"')}
    ${champ('mo_question', T('modes_question'), s.mo.question, 'autocomplete="off"')}
    <div style="margin-top:6px">${champsDate('mo_', s.mo)}${champsHeure('mo_', s.mo)}</div>
    <div style="margin-top:10px"><button class="bouton vide" data-a="maintenant">${esc(T('modes_maintenant'))}</button></div>
    <div id="calcul">${calculMoment(s)}</div>
  </div>
  <div class="bas-fixe"><button class="bouton" data-a="reveler-moment">${esc(T('reveler'))}</button></div>`;
}
const calculMoment = s => { const m = lireMoment(s.mo); return carteCalcul(m ? lignesMoment(m) : null); };

function lieuNaissance(na) {
  if (na.niveau !== 3) return null;
  if (na.manuel) {
    const la = parseFloat(String(na.lat).replace(',', '.')), lo = parseFloat(String(na.lon).replace(',', '.')), de = parseFloat(String(na.dec).replace(',', '.'));
    if ([la, lo, de].some(isNaN) || Math.abs(la) > 90 || Math.abs(lo) > 180 || Math.abs(de) > 14) return null;
    return { lat: la, lon: lo, fuseau: Math.round(de * 60) };
  }
  return na.choisie ? { lat: na.choisie.lat, lon: na.choisie.lon, fuseau: na.choisie.fuseau } : null;
}
function calculNaissance(na) {
  if (na.niveau === 1) { const d = lireMoment(na, false); return { lignes: d ? lignesDate(d.jour, d.mois, d.annee) : null }; }
  const m = lireMoment(na);
  if (na.niveau === 2) return { lignes: m ? lignesMoment(m) : null };
  const lieu = lieuNaissance(na);
  if (!m || !lieu) return { lignes: null, lieu, m };
  let ut;
  try { ut = versUT(m, lieu.fuseau); } catch (e) { return { lignes: null, lieu, m }; }
  const exacte = heureLocaleExacte(ut, lieu.lon);
  const conversion = T('modes_conversion', `${deux(m.heure)}:${deux(m.minute)}`, texteDecalage(decalageMin(lieu.fuseau, ut)), texteMoment(exacte));
  return { lignes: lignesMoment(na.exacte ? exacte : m), lieu, m, ut, conversion };
}
function zoneNaissance(s) {
  const na = s.na, c = calculNaissance(na);
  let h = '';
  if (na.niveau === 3) {
    if (c.conversion) h += `<div class="corpsM t2 mt10">${esc(c.conversion)}</div>`;
    if (!c.lieu) h += `<div class="corpsM t2 mt10">${esc(T('modes_choisir_ville'))}</div>`;
  }
  if (!c.lignes) { if (na.niveau !== 3 || c.lieu) h += carteCalcul(null); }
  else h += carteCalcul(c.lignes);
  if (na.niveau === 3 && c.lieu && c.ut != null) {
    const jj = jourJulien(c.ut);
    const ligne = (label, p) => { const sg = SIGNES[p.signe]; return `<div class="astre-ligne"><span class="label">${esc(label)}</span><span style="font-size:21px;color:${hexEl(sg.code)}">${sg.sym}</span><span class="titreM">${esc(T(sg.nom))} ${p.d}°${deux(p.mi)}′</span></div>`; };
    h += `${titreSection(T('modes_astro_titre'))}<div class="carte">
      ${ligne(T('modes_ascendant'), position(ascendant(jj, c.lieu.lat, c.lieu.lon)))}
      ${ligne(T('modes_lune'), position(longitudeLune(jj)))}
      <div class="corpsM t2 mt6">${esc(T('modes_astro_note'))}</div></div>`;
  }
  return h;
}
function listeVilles(na) {
  if (na.choisie) {
    const v = na.choisie;
    return `<div class="carte mt10" style="border-color:var(--accent)"><div class="titreM">${esc(v.nomTrouve)} — ${esc(nomPays(v.pays))}</div>
      <div class="corpsM t2">${esc(T('modes_coord', v.lat.toFixed(4), v.lon.toFixed(4), v.fuseau))}</div></div>`;
  }
  if (na.recherche.trim().length < 2) return '';
  if (!VILLES) return `<div class="corpsM t2 mt10">…</div>`;
  const r = chercherVilles(na.recherche);
  ETAT.resultatsVilles = r;
  if (!r.length) return `<div class="corpsM t2 mt10">${esc(T('modes_aucune_ville'))}</div>`;
  return `<div class="resultats-villes">${r.map((x, i) => `<div data-a="ville" data-v="${i}">${esc(x.nom === x.v.nom ? x.v.nom : `${x.nom} (${x.v.nom})`)} — ${esc(nomPays(x.v.pays))}</div>`).join('')}</div>`;
}
function ecranNaissance(s) {
  const na = s.na;
  const niveaux = ['modes_niveau1', 'modes_niveau2', 'modes_niveau3'];
  let lieu = '';
  if (na.niveau === 3) {
    lieu = titreSection(T('modes_lieu'));
    if (!na.manuel) {
      lieu += champ('na_recherche', T('modes_chercher'), na.recherche, 'autocomplete="off" autocorrect="off" spellcheck="false"');
      lieu += `<div id="villes">${listeVilles(na)}</div>`;
    } else {
      lieu += `<div class="rangee">${champ('na_lat', T('modes_latitude'), na.lat, 'inputmode="decimal" autocomplete="off"')}${champ('na_lon', T('modes_longitude'), na.lon, 'inputmode="decimal" autocomplete="off"')}</div>`;
      lieu += champ('na_dec', T('modes_decalage'), na.dec, 'inputmode="decimal" autocomplete="off"');
    }
    lieu += `<button class="lien" data-a="manuel">${esc(T('modes_manuel'))}</button>`;
    lieu += titreSection(T('modes_heure_utilisee'));
    lieu += `<div class="niveaux"><button class="${na.exacte ? 'actif' : ''}" data-a="exacte" data-v="1">${esc(T('modes_heure_exacte'))}</button><button class="${!na.exacte ? 'actif' : ''}" data-a="exacte" data-v="0">${esc(T('modes_heure_legale'))}</button></div>`;
  }
  return `${barre(T('modes_titre_naissance'))}
  <div class="pad18">
    <div class="niveaux">${niveaux.map((k, i) => `<button class="${na.niveau === i + 1 ? 'actif' : ''}" data-a="niveau" data-v="${i + 1}">${i + 1} · ${esc(T(k))}</button>`).join('')}</div>
    <div style="margin-top:6px">${champ('na_nom', T('modes_nom'), na.nom, 'autocomplete="off"')}</div>
    <div style="margin-top:6px">${champsDate('na_', na)}${na.niveau >= 2 ? champsHeure('na_', na) : ''}</div>
    ${lieu}
    <div id="calcul">${zoneNaissance(s)}</div>
  </div>
  <div class="bas-fixe"><button class="bouton" data-a="reveler-naissance">${esc(T('reveler'))}</button></div>`;
}

function revelerConsultation(client, question, meres) {
  const c = { id: Date.now(), date: Date.now(), client, question, meres };
  historique.ajouter(c);
  ETAT.pile.pop();
  ETAT.pile.push({ e: 'lecture', c, numeroter: false, sakla: [] });
  window.scrollTo(0, 0);
  rendre();
}

// =====================================================================================
// Écran : Lecture du thème
// =====================================================================================
function caseBouclier(s, L, h, point, anim) {
  const D = ETAT.D, prem = ETAT.premium;
  const fnum = L.figures[h - 1];
  const f = D.figure(fnum);
  const numerote = s.numeroter;
  const accent = prem && (numerote ? L.numerotation[h - 1] === 1 : h === 15 || h === L.caseClient);
  const resS = s.saklaRes;
  const cls = ['case'];
  if (prem && h === L.damir?.maison) cls.push('damir');
  if (prem && h === L.probleme) cls.push('probleme');
  if (prem && resS != null && fnum === resS) cls.push('sakla');
  if (accent && cls.length === 1) cls.push('accent');
  const delai = anim ? `animation-delay:${(h - 1) * 0.11}s` : 'animation:none;opacity:1;transform:none';
  let haut;
  if (numerote) haut = `<span class="pastille">${L.numerotation[h - 1]}</span>`;
  else haut = `<span class="num">${h} ${ASTRES[astreIndex(fnum)].sym}</span>`;
  let bas = '';
  if (h >= 13) bas = `<span class="celeste">${NOMS_CELESTES[h - 13]}</span>`;
  else { const sg = SIGNES[h - 1]; bas = `<span class="signe" style="color:${hexEl(sg.code)}">${sg.sym}</span>`; }
  return `<div class="${cls.join(' ')}" style="${delai}" data-a="maison" data-v="${h}">${haut}${pts(L.maisons[h - 1], point, hexEl(f.elementCode))}${bas}</div>`;
}
function carteVerdict(label, titre, texte, hex, action, v) {
  return `<div class="carte cliquable" style="border-color:${alpha(hex, 0.55)}" data-a="${action}" data-v="${v}">
    <div class="label" style="color:${hex}">${esc(label)}</div><div class="titreL mt4">${esc(titre)}</div><div class="corpsL mt6" style="opacity:.9">${esc(texte)}</div></div>`;
}
function ecranLecture(s) {
  const D = ETAT.D, prem = ETAT.premium, c = s.c;
  const L = s.L || (s.L = lire(c.meres));
  const fig = h => D.figure(L.figures[h - 1]);
  const anim = !s.vu;
  const rs = sakla(L.maisons, s.sakla);
  s.saklaRes = rs ? numero(rs) : null;
  const cel = (h, p) => caseBouclier(s, L, h, p, anim);
  let html = barre(T('lecture_titre'));
  html += `<div class="pad"><div class="serif" style="font-size:24px;font-weight:600">${esc(c.client.trim() || T('anonyme'))}</div>
    ${c.question.trim() ? `<div class="corpsL acc-clair">« ${esc(c.question)} »</div>` : ''}
    <div class="label">${esc(dateTexte(c.date))}</div>
    <div style="margin:12px 0"><button class="bouton ${s.numeroter ? 'vide' : ''}" data-a="numeroter">${esc(!prem ? '🔒  ' + T('numerotation') : s.numeroter ? T('numerotation_masquer') : '№  ' + T('numerotation'))}</button></div></div>`;
  // Bouclier
  html += `<div class="carte bouclier">
    <div class="label groupe">${esc(T('groupe_meres_filles'))}</div>
    <div class="r8">${[8, 7, 6, 5, 4, 3, 2, 1].map(h => cel(h, 5)).join('')}</div>
    <div class="label groupe" style="margin-top:8px">${esc(T('groupe_nieces'))}</div>
    <div class="r4">${[12, 11, 10, 9].map(h => cel(h, 7)).join('')}</div>
    <div class="label groupe" style="margin-top:8px">${esc(T('groupe_temoins'))}</div>
    <div class="r2"><span></span>${cel(14, 8)}${cel(13, 8)}<span></span></div>
    <div class="rbas" style="margin-top:8px"><div><div class="label groupe">${esc(T('sentence'))}</div>${cel(16, 8)}</div>
      <div><div class="label groupe accent">${esc(T('le_juge'))}</div>${cel(15, 11)}</div></div>
    ${prem ? `<div class="legende" style="margin-top:12px"><i style="background:var(--defavorable)"></i><span class="label rouge">${esc(T('probleme_legende'))}</span></div>` : ''}
    ${prem && L.damir ? `<div class="legende"><i style="background:var(--vert-clair);border:1px solid var(--vert-bord)"></i><span class="label" style="color:var(--vert-bord)">${esc(T('damir_legende'))}</span></div>` : ''}
    <div class="label centre mt4">${esc(T('toucher_maison'))}</div>
  </div>`;
  if (!prem) {
    html += `<div class="pad"><div class="carte cliquable" style="margin-top:16px;border-color:var(--accent)" data-a="verrou">
      <div class="titreL acc">🔒  ${esc(T('verrou_titre'))}</div>
      <div class="corpsM t2 mt6">${esc(T('gratuit_info'))}</div>
      <div class="corpsM mt4">${esc([T('synthese'), T('le_juge'), 'Damir', 'Sakla', T('numerotation'), T('sacrifices')].join(' · '))}</div>
      <div style="margin-top:12px"><button class="bouton" data-a="verrou">${esc(T('debloquer'))}</button></div></div>
      ${titreSection(T('les_16_maisons'))}</div>`;
    html += '<div class="liste">';
    for (let h = 1; h <= 16; h++) {
      const f = fig(h), m = D.maison(h), libre = h <= 3;
      html += `<div class="carte p14 cliquable" data-a="${libre ? 'maison' : 'verrou'}" data-v="${h}"><div class="maison-ligne">
        <div class="figbox">${pts(f.lignes, 6, hexEl(f.elementCode))}</div><div class="txt">
        <div class="label accent">${h} · ${esc(m.nom)}</div><div class="titreM">${esc(f.latin)} — ${esc(f.nom)}</div>
        <div class="corpsM t2">${libre ? esc(f.textes[h - 1]) : '🔒  ' + esc(T('maison_verrouillee'))}</div></div></div></div>`;
    }
    return html + '</div>';
  }
  // Synthèse
  const hp = L.probleme, fp = fig(hp);
  html += `<div class="pad">${titreSection(T('synthese'))}
    ${carteVerdict(T('probleme_titre', hp), `${D.maison(hp).nom} · ${fp.latin}`, fp.textes[hp - 1], '#B3261E', 'maison', hp)}<div style="height:10px"></div>`;
  if (L.damir) {
    const dm = L.damir.maison, fd = fig(dm);
    html += carteVerdict(T('damir_titre', dm), `${D.maison(dm).nom} · ${fd.latin}`, fd.textes[dm - 1], '#3E9E45', 'maison', dm);
  } else html += `<div class="corpsM t2">${esc(T('damir_aucun'))}</div>`;
  const juge = fig(15);
  html += `<div style="height:10px"></div>${carteVerdict(T('juge_maison'), juge.latin + ' · ' + juge.nom, juge.textes[14], hexEl(juge.elementCode), 'figure', juge.num)}`;
  const cm = D.maison(L.caseClient), fc = fig(L.caseClient);
  html += `<div style="height:10px"></div>${carteVerdict(T('case_label', cm.num), `${cm.nom} · ${fc.latin}`, fc.textes[L.caseClient - 1], '#9C4F1E', 'maison', L.caseClient)}`;
  const f1 = fig(1), jl = jourLunaire(c.date), neg = JOURS_NEG.includes(jl);
  html += `<div class="carte" style="margin-top:10px"><div class="label">${esc(T('quand'))}</div>
    <div class="titreM mt4">${esc(L.quand ? T(L.quand) : T('quand_aucun'))}</div>
    ${jl ? `<div class="corpsM ${neg ? 'rouge gras' : 't2'}">${esc(T(neg ? 'jour_lunaire_negatif' : 'jour_lunaire', jl))}</div>` : ''}
    <div class="corpsM acc-clair">${esc(T('jour_favorable', f1.jour, f1.mois))}</div>
    ${f1.pensee.trim() ? `<div class="label mt10">${esc(T('pensees_consultant'))}</div><div class="corpsL">${esc(f1.pensee)}</div>` : ''}</div>`;
  if (L.presages.length) {
    html += titreSection(T('presages'));
    for (const p of L.presages) {
      const col = coulTon(p.ton);
      html += `<div class="carte p14 mb8" style="border-color:${col}"><div style="display:flex;gap:12px;align-items:flex-start">
        <i style="width:8px;height:8px;border-radius:50%;background:${col};margin-top:6px;flex:none"></i>
        <div><div class="label" style="color:${col}">${esc(T(p.titre))}</div><div class="corpsL">${esc(T(p.texte))}</div></div></div></div>`;
    }
  }
  if (L.sante.length) {
    html += titreSection(T('sante')) + `<div class="carte"><div class="corpsM t2">${esc(T('sante_intro', f1.latin))}</div><div style="margin-top:6px">
      ${L.sante.map(h => `<div class="corpsL">•  ${esc(D.maison(h).corps)}  (${esc(T('maison_n', h))})</div>`).join('')}</div></div>`;
  }
  html += `<div class="corpsM t2 mt14">${esc(T('note_puissantes'))}</div>`;
  // Sakla
  html += titreSection(T('sakla_titre')) + `<div class="carte" style="border-color:rgba(46,108,154,0.6)">
    <div class="corpsM t2">${esc(T('sakla_aide'))}</div>
    <div class="sakla-nums" style="margin-top:10px">${Array.from({ length: 16 }, (_, i) => `<button class="${s.sakla.includes(i + 1) ? 'pris' : ''}" data-a="sakla" data-v="${i + 1}">${i + 1}</button>`).join('')}</div>`;
  if (!rs) html += `<div class="corpsM t2 mt10">${esc(T('sakla_choisir'))}</div>`;
  else {
    const fs = D.figure(s.saklaRes);
    const ou = [];
    for (let h = 1; h <= 16; h++) if (L.figures[h - 1] === s.saklaRes) ou.push(h);
    html += `<div class="titreM mt10" style="color:var(--air)">${esc(T('sakla_combinaison', s.sakla.join(' + ')))}</div>
      <div class="sakla-res"><div class="boite">${pts(rs, 8, hexEl(fs.elementCode))}</div><div style="flex:1">
      <div class="titreM">${esc(fs.latin)} — ${esc(fs.nom)}</div>
      <div class="corpsL gras mt4 ${ou.length ? 'vert' : 'rouge'}">${esc(ou.length ? T('sakla_presente', ou.join(', ')) : T('sakla_absente'))}</div></div></div>
      ${ou.map(h => `<div class="corpsM cliquable clamp3" style="padding:3px 0" data-a="maison" data-v="${h}">› ${esc(T('maison_n', h))} · ${esc(D.maison(h).nom)} : ${esc(fs.textes[h - 1])}</div>`).join('')}
      <button class="lien" data-a="sakla-effacer">${esc(T('sakla_effacer'))}</button>`;
  }
  html += '</div></div>';
  // Numérotation
  if (s.numeroter) {
    html += `<div class="pad">${titreSection(T('numerotation'))}<div class="corpsM t2 mb8">${esc(T('numerotation_intro', f1.latin, f1.num))}</div></div><div class="liste">`;
    for (let k = 1; k <= 16; k++) {
      const h = L.numerotation.indexOf(k) + 1, f = fig(h);
      html += `<div class="carte p14 cliquable" style="${k === 1 ? 'border-color:var(--accent)' : ''}" data-a="maison" data-v="${h}"><div class="maison-ligne">
        <div class="rond-num">${k}</div><div style="width:34px;display:flex;justify-content:center">${pts(f.lignes, 5, hexEl(f.elementCode))}</div>
        <div class="txt"><div class="label accent">${esc(T('numerotation_ligne', k, h) + ' · ' + D.maison(k).nom)}</div>
        <div class="titreM">${esc(f.latin)} — ${esc(f.nom)}</div><div class="corpsM t2 clamp3">${esc(f.textes[k - 1])}</div></div></div></div>`;
    }
    html += '</div>';
  }
  html += `<div class="pad">${titreSection(T('les_16_maisons'))}</div><div class="liste">`;
  for (let h = 1; h <= 16; h++) {
    const m = D.maison(h), f = fig(h), a = ASTRES[astreIndex(f.num)];
    const bord = h === L.probleme ? 'var(--defavorable)' : h === L.damir?.maison ? 'var(--vert-bord)' : '';
    const dg = h <= 12 ? dignitesDe(astreIndex(f.num), h) : [];
    const sac = f.sacrificesMaisons[h - 1] || '';
    html += `<div class="carte p14 cliquable" style="${bord ? 'border:2px solid ' + bord : ''}" data-a="maison" data-v="${h}"><div class="maison-ligne">
      <div class="figbox">${pts(f.lignes, 6, hexEl(f.elementCode))}</div><div class="txt">
      <div class="label accent">${h} · ${esc(m.nom)} · ${a.sym} ${esc(T('astre_' + a.id))}</div>
      <div class="titreM">${esc(f.latin)} — ${esc(f.nom)}</div>
      ${dg.length ? `<div style="margin:4px 0">${dignite(dg, { sansDetail: true })}</div>` : ''}
      <div class="corpsM t2 clamp2">${esc(f.textes[h - 1])}</div>
      ${sac.trim() ? `<div class="corpsM acc clamp2 mt4">✦ ${esc(T('sacrifice'))} : ${esc(sac)}</div>` : ''}
      </div></div></div>`;
  }
  return html + '</div>';
}

// ---- Fiche d'une maison (feuille du bas)
function ouvrirFeuille(html) {
  ETAT.feuille = html;
  try { history.pushState({ feuille: 1 }, ''); } catch (e) { /* */ }
  rendreFeuille();
}
function fermerFeuille() { if (ETAT.feuille) history.back(); }
function rendreFeuille() {
  const c = document.getElementById('couche');
  if (!ETAT.feuille) { c.innerHTML = ''; document.body.style.overflow = ''; return; }
  c.innerHTML = `<div class="voile" data-a="fermer-feuille"><div class="feuille" data-stop="1"><div class="poignee"></div>${ETAT.feuille}</div></div>`;
  document.body.style.overflow = 'hidden';
}
function ficheMaison(h, numFig) {
  const D = ETAT.D, m = D.maison(h), f = D.figure(numFig), hex = hexEl(f.elementCode);
  const tete = `<div class="entete-fiche"><div><div class="label accent">${esc(T('maison_n', m.num))}</div>
    <div class="serif" style="font-size:24px;font-weight:600">${esc(m.nom)}</div>${ETAT.premium ? `<div class="corpsM t2">${esc(m.titre)}</div>` : ''}</div>
    <div class="rond-fig" style="background:${alpha(hex, 0.1)};border:1px solid ${alpha(hex, 0.5)}">${pts(f.lignes, 9, hex)}</div></div>`;
  if (!ETAT.premium) {
    return tete + `<div class="carte" style="margin-top:16px;border-color:${alpha(hex, 0.5)}"><div class="titreM">${esc(f.latin)} — ${esc(f.nom)}</div><div class="corpsL" style="margin-top:8px">${esc(f.textes[h - 1])}</div></div>`;
  }
  const dg = h <= 12 ? dignitesDe(astreIndex(f.num), h) : [];
  const sac = f.sacrificesMaisons[h - 1] || '';
  let html = tete + `<div class="carte cliquable" style="margin-top:16px;border-color:${alpha(hex, 0.5)}" data-a="figure-feuille" data-v="${f.num}">
    <div style="display:flex;align-items:center;gap:8px"><div class="titreM" style="flex:1">${esc(f.latin)} — ${esc(f.nom)}</div>${puce(f.element, hex)}</div>
    ${dg.length ? `<div class="mt6">${dignite(dg, { sansDetail: true })}</div>` : ''}
    <div class="corpsL" style="margin-top:8px">${esc(f.textes[h - 1])}</div>
    <div class="acc" style="margin-top:8px;font-weight:600">${esc(T('voir_fiche'))}</div></div>`;
  html += titreSection(T('sacrifice')) + `<div class="carte" style="border-color:rgba(156,79,30,0.5)"><div class="corpsL ${sac.trim() ? '' : 't2'}">${esc(sac.trim() ? sac : T('sacrifice_aucun'))}</div>
    ${f.sacrificesIntro.trim() ? `<div class="corpsM t2" style="margin-top:8px">${esc(f.sacrificesIntro)}</div>` : ''}</div>`;
  if (m.themes && m.themes.length) html += titreSection(T('domaines')) + m.themes.map(t => `<div class="corpsM mb8">•  ${esc(t)}</div>`).join('');
  html += '<div style="height:8px"></div>';
  if (h >= 13) html += info(T('nom_celeste'), NOMS_CELESTES[h - 13] + ' — ' + T(CELESTES_TRAD[h - 13]));
  else { const sg = SIGNES[h - 1]; html += info(T('colonne_signe'), sg.sym + ' ' + T(sg.nom)); }
  html += `<div class="deux">${info(T('direction'), m.direction)}${info(T('partie_corps'), m.corps)}</div>${info(T('description'), m.description)}`;
  return html;
}

// =====================================================================================
// Écrans : Figures, Fiche d'une figure, Astres
// =====================================================================================
function ecranFigures() {
  return barre(T('menu_figures')) + `<div class="grille">${ETAT.D.figures.map(f => {
    const hex = hexEl(f.elementCode);
    return `<div class="carte carte-fig cliquable" style="border-color:${alpha(hex, 0.35)}" data-a="figure" data-v="${f.num}">
      <div class="haut"><span class="t2" style="font-weight:600">${f.num}</span>${puce(f.element, hex)}</div>
      <div class="centre-fig">${pts(f.lignes, 11, hex)}</div>
      <div class="titreM" style="white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${esc(f.latin)}</div><div class="corpsM acc">${esc(f.nom)}</div></div>`;
  }).join('')}</div>`;
}
function listeDignites(ai) {
  return `<div class="carte">${SIGNES.map(sg => {
    const d = dignitesDe(ai, sg.num);
    return `<div style="display:flex;align-items:center;padding:4px 0"><span style="width:28px;font-size:18px;color:${hexEl(sg.code)}">${sg.sym}</span>
      <span class="corpsM" style="flex:1">${esc(T(sg.nom))}</span>${d.length ? dignite(d) : '<span class="t2">—</span>'}</div>`;
  }).join('')}</div>`;
}
function ecranFigure(s) {
  const f = ETAT.D.figure(s.num), hex = hexEl(f.elementCode), a = ASTRES[astreIndex(f.num)], ai = astreIndex(f.num);
  let html = barre(`${f.num}. ${f.latin}`) + `<div class="pad18" style="text-align:center">
    <div class="grand-rond" style="background:${alpha(hex, 0.08)};border:1px solid ${alpha(hex, 0.4)}">${pts(f.lignes, 16, hex)}</div>
    <div class="serif" style="font-size:24px;font-weight:600;margin-top:16px">${esc(f.latin)}</div>
    <div class="titreL acc">${esc(f.nom)}</div>
    <div style="margin-top:10px;display:flex;gap:8px;justify-content:center;flex-wrap:wrap">${puce(f.element, hex)}${f.signe.trim() ? puce(f.signe, '#7A5C3A') : ''}</div></div>
  <div class="pad18">${titreSection(T('section_signification'))}<div class="carte"><div class="corpsL">${esc(f.sens)}</div>
    ${f.temperament.trim() ? `<div class="corpsM t2" style="margin-top:10px;font-weight:500">${esc(f.temperament)}</div>` : ''}
    ${f.pensee.trim() ? `<div class="corpsM acc-clair" style="margin-top:10px">${esc(T('pensees', f.pensee))}</div>` : ''}</div>
  ${titreSection(T('section_correspondances'))}<div class="carte">
    <div class="deux">${info(T('jour'), f.jour)}${info(T('mois'), f.mois)}</div>
    <div class="deux">${info(T('nom_divin'), f.nomDivin)}${info(T('metal'), f.metaux)}</div>
    ${info(T('influence'), f.influence)}${info(T('plantes'), f.plantes)}
    ${info(T('code'), f.code.split('').map(c => (c === '1' ? '•' : '••')).join('  '))}</div>
  ${titreSection(T('astre_de_la_figure'))}<div class="carte"><div style="display:flex;align-items:center;gap:14px">${symAstre(a, 52)}
    <div><div class="titreL">${esc(T('astre_' + a.id))}</div><div class="corpsM t2">${esc(T('astre_' + a.id + '_ar'))}</div></div></div></div>
  ${titreSection(T('dignites_de', T('astre_' + a.id)))}${listeDignites(ai)}
  ${titreSection(T('section_pratique'))}<div class="carte">${info(T('sacrifices'), f.sacrifices)}${info(T('arbres'), f.arbres)}${info(T('sacrifices_maladies'), f.sacrificesMaladies)}</div>
  ${titreSection(T('sacrifices_selon_maison'))}<div class="carte">
    ${f.sacrificesIntro.trim() ? `<div class="corpsM t2 mb8">${esc(f.sacrificesIntro)}</div>` : ''}
    ${f.sacrificesMaisons.map((sac, i) => (sac.trim() ? `<div style="display:flex;gap:10px;padding:5px 0;align-items:flex-start">
      <span style="width:26px;height:26px;border-radius:50%;background:rgba(156,79,30,0.14);color:var(--accent);font-size:11px;font-weight:700;display:flex;align-items:center;justify-content:center;flex:none">${i + 1}</span>
      <span class="corpsM" style="flex:1">${esc(sac)}</span></div>` : '')).join('')}</div>
  ${titreSection(T('section_dans_maisons'))}</div><div class="liste" style="margin:0 2px">`;
  for (let i = 0; i < 16; i++) {
    const m = ETAT.D.maison(i + 1), ouverte = s.ouverte === i;
    html += `<div class="carte p14 cliquable" style="margin:5px 18px" data-a="ouvrir" data-v="${i}">
      <div style="display:flex;align-items:center"><span class="titreM acc" style="width:40px">${m.num}</span><span class="titreM" style="flex:1">${esc(m.nom)}</span><span class="titreL acc">${ouverte ? '−' : '+'}</span></div>
      ${ouverte ? `<div class="corpsM" style="margin-top:8px">${esc(f.textes[i])}</div>` : ''}</div>`;
  }
  return html + '</div>';
}
function ecranAstres() {
  const D = ETAT.D;
  let html = barre(T('menu_astres')) + `<div class="pad">${titreSection(T('astres_figures'))}</div><div class="liste">`;
  for (const a of ASTRES) {
    html += `<div class="carte p14"><div style="display:flex;align-items:center">${symAstre(a, 48)}
      <div style="flex:1;margin-inline-start:14px"><div class="titreL">${esc(T('astre_' + a.id))}</div><div class="corpsM t2">${esc(T('astre_' + a.id + '_ar'))}</div></div>
      ${a.fig.map(n => { const f = D.figure(n); return `<div class="mini-fig" data-a="figure" data-v="${n}">${pts(f.lignes, 6, hexEl(f.elementCode))}<span class="label" style="color:var(--texte);margin-top:4px;letter-spacing:.5px">${esc(f.latin)}</span></div>`; }).join('')}
      </div></div>`;
  }
  html += `</div><div class="pad">${titreSection(T('table_dignites'))}<div class="corpsM t2 mb10">${esc(T('legende_dignites'))}</div></div>
  <div class="table-wrap"><table class="table-dig"><tr><th class="label accent" style="font-size:15px;text-align:start;letter-spacing:.5px">${esc(T('colonne_signe'))}</th>${ASTRES.map(a => `<th>${a.sym}</th>`).join('')}<th>⊗</th></tr>
  ${SIGNES.map((sg, i) => `<tr class="ligne-signe"><td class="signe"><div style="display:flex;align-items:center;gap:4px;padding:4px"><span style="font-size:20px;color:${hexEl(sg.code)}">${sg.sym}</span>
    <div><div style="font-weight:600;font-size:15px;white-space:nowrap">${esc(T(sg.nom))}</div><div class="label" style="white-space:nowrap;letter-spacing:.6px">${esc(T(sg.el) + ' ' + T(sg.q))}</div></div></div></td>
    ${TABLE[i].map(cell => `<td>${dignite(cell, { compacte: true })}</td>`).join('')}</tr>`).join('')}
  </table></div>
  <div class="pad" style="padding-top:12px"><div class="corpsM t2">${esc(T('colonne_inconnue'))}</div>
  <div class="carte" style="margin-top:10px;border-color:rgba(179,38,30,0.5)"><div class="titreM rouge">${esc(T('jours_lunaires'))}</div></div></div>`;
  return html;
}

// =====================================================================================
// Écrans : Consultations, Verrou, Administration
// =====================================================================================
function ecranHistorique() {
  const items = historique.tout(), D = ETAT.D;
  let html = barre(T('menu_consultations'));
  if (!items.length) return html + `<div class="vide-txt">${esc(T('historique_vide'))}</div>`;
  html += '<div class="pad" style="display:flex;flex-direction:column;gap:10px">';
  for (const c of items) {
    const juge = bouclier(c.meres)[14];
    html += `<div class="carte p14 cliquable" data-a="ouvrir-consultation" data-v="${c.id}"><div style="display:flex;align-items:center;gap:16px">
      ${pts(juge, 7)}<div style="flex:1;min-width:0"><div class="titreM">${esc(c.client.trim() || T('anonyme'))}</div>
      ${c.question.trim() ? `<div class="corpsM t2 clamp2">${esc(c.question)}</div>` : ''}
      <div class="label accent">${esc(dateTexte(c.date) + ' · ' + T('juge_court', D.figure(numero(juge)).latin))}</div></div>
      <button class="poubelle" data-a="supprimer" data-v="${c.id}" aria-label="${esc(T('supprimer'))}">🗑</button></div></div>`;
  }
  return html + '</div>';
}
function ecranVerrou(s) {
  const code = ETAT.code;
  return barre(T('verrou_titre')) + `<div style="padding:0 22px;text-align:center">
    <div class="cadenas">🔒</div>
    <div class="corpsL">${esc(T('verrou_texte'))}</div>
    ${estIOS() && !estInstallee() ? `<div class="installer" style="margin-top:14px">${esc(T('verrou_ios'))}</div>` : ''}
    <div class="carte" style="margin-top:22px"><div class="label">${esc(T('verrou_code'))}</div><div class="code-tel" style="margin-top:6px">${esc(code)}</div>
      <button class="lien" data-a="copier-code">${esc(T('copier'))}</button></div>
    <div style="margin-top:18px"><button class="bouton whatsapp" data-a="whatsapp">💬  ${esc(T('verrou_whatsapp'))}</button></div>
    <div style="margin-top:12px"><button class="bouton vide" data-a="verifier">${esc(s.attente ? '…' : T('verrou_verifier'))}</button></div>
    ${s.message ? `<div class="corpsM rouge mt10">${esc(T(s.message))}</div>` : ''}
    <div style="margin-top:20px">${!s.saisie ? `<button class="lien t2" data-a="saisie-code">${esc(T('verrou_code_achat'))}</button>` :
      `${champ('code_achat', T('act_champ'), s.codeAchat || '', 'autocomplete="off" autocapitalize="characters"')}<div style="margin-top:10px"><button class="bouton" data-a="activer-code">${esc(T('act_bouton'))}</button></div>`}</div>
    <div style="height:30px"></div></div>`;
}
function ecranAdmin(s) {
  return barre(T('admin_titre')) + `<div style="padding:0 20px">
    <div class="corpsM t2">${esc(T('admin_mon_code', ETAT.code))}</div>
    <label class="champ"><input id="admin_mdp" data-i="admin_mdp" type="password" value="${esc(s.mdp || '')}" placeholder=" " autocomplete="current-password"><span>${esc(T('admin_mdp'))}</span></label>
    ${champ('admin_code', T('admin_code'), s.codeClient || '', 'autocomplete="off" autocapitalize="characters"')}
    <div style="margin-top:12px"><button class="bouton" data-a="admin-activer">${esc(s.attente ? '…' : T('admin_activer'))}</button></div>
    ${s.resultat ? `<div class="mt10" style="font-weight:600;color:${s.resultat.ok ? 'var(--favorable)' : 'var(--defavorable)'}">${esc(s.resultat.t)}</div>` : ''}</div>`;
}

const ECRANS = {
  accueil: ecranAccueil, tirage: ecranTirage, lecture: ecranLecture, figures: ecranFigures, figure: ecranFigure,
  astres: ecranAstres, historique: ecranHistorique, verrou: ecranVerrou, admin: ecranAdmin,
};

// =====================================================================================
// Actions (clics)
// =====================================================================================
function majCalcul() {
  const s = haut(), z = document.getElementById('calcul');
  if (!z || s.e !== 'tirage') return;
  z.innerHTML = s.mode === 1 ? calculMoment(s) : zoneNaissance(s);
}
let minuterieVille = null;
function majVilles() {
  const s = haut(), z = document.getElementById('villes');
  if (!z) return;
  z.innerHTML = listeVilles(s.na);
}

const ACTIONS = {
  retour,
  langue: async v => {
    ETAT.langue = v; stock.ecrire('langue', v);
    ETAT.D = await chargerDonnees(v);
    rendre();
  },
  tirage: () => aller(nouveauTirage()),
  historique: () => premiumOu({ e: 'historique' }),
  figures: () => premiumOu({ e: 'figures' }),
  astres: () => premiumOu({ e: 'astres' }),
  verrou: () => aller({ e: 'verrou' }),
  mode: v => { const s = haut(); s.mode = +v; window.scrollTo(0, 0); rendre(); },
  ligne: v => { const s = haut(); if (s.melange) return; const [i, k] = v.split(',').map(Number); s.meres[i][k] = s.meres[i][k] === 1 ? 2 : 1; rendre(); },
  hasard: () => {
    const s = haut();
    if (s.melange) return;
    s.melange = true;
    let k = 0;
    const tour = () => {
      if (haut() !== s) return;
      s.meres = hasard();
      rendre();
      if (++k < 14) setTimeout(tour, 55 + k * 9); else s.melange = false;
    };
    tour();
  },
  'reveler-manuel': () => { const s = haut(); if (s.melange) return; revelerConsultation(s.client.trim(), s.question.trim(), s.meres.map(m => m.slice())); },
  maintenant: () => { const s = haut(); Object.assign(s.mo, maintenant()); rendre(); },
  'reveler-moment': () => {
    const s = haut(), m = lireMoment(s.mo);
    if (!m) return;
    const q = s.mo.question.trim() || T('modes_question_moment', texteMoment(m));
    revelerConsultation(s.mo.nom.trim(), q, lignesMoment(m).map(l => lignesDe(figure16(l.n))));
  },
  niveau: v => {
    const s = haut(); s.na.niveau = +v; rendre();
    if (+v === 3 && !VILLES) chargerVilles().then(() => { if (haut() === s) { majVilles(); majCalcul(); } });
  },
  manuel: () => { const s = haut(); s.na.manuel = !s.na.manuel; rendre(); },
  exacte: v => { const s = haut(); s.na.exacte = v === '1'; rendre(); },
  ville: v => {
    const s = haut(), r = (ETAT.resultatsVilles || [])[+v];
    if (!r) return;
    s.na.choisie = { nomTrouve: r.nom, nom: r.v.nom, pays: r.v.pays, lat: r.v.lat, lon: r.v.lon, fuseau: r.v.fuseau };
    s.na.recherche = r.nom;
    rendre();
  },
  'reveler-naissance': () => {
    const s = haut(), na = s.na, c = calculNaissance(na);
    if (!c.lignes) return;
    let q;
    if (na.niveau === 1) { const d = lireMoment(na, false); q = `${deux(d.jour)}/${deux(d.mois)}/${d.annee}`; }
    else { const m = lireMoment(na); q = texteMoment(m) + (na.niveau === 3 && !na.manuel && na.choisie ? ', ' + na.choisie.nomTrouve : ''); }
    revelerConsultation(na.nom.trim(), T('modes_question_naissance', q), c.lignes.map(l => lignesDe(figure16(l.n))));
  },
  numeroter: () => { if (!ETAT.premium) { aller({ e: 'verrou' }); return; } const s = haut(); s.numeroter = !s.numeroter; rendre(); },
  maison: v => {
    const s = haut(), h = +v;
    if (s.e !== 'lecture') return;
    if (!ETAT.premium && h > 3) { aller({ e: 'verrou' }); return; }
    ouvrirFeuille(ficheMaison(h, s.L.figures[h - 1]));
  },
  sakla: v => { const s = haut(), h = +v, i = s.sakla.indexOf(h); if (i >= 0) s.sakla.splice(i, 1); else s.sakla.push(h); rendre(); },
  'sakla-effacer': () => { haut().sakla = []; rendre(); },
  figure: v => premiumOu({ e: 'figure', num: +v }),
  'figure-feuille': v => {
    ETAT.feuille = null; rendreFeuille();
    // la feuille a ajouté une entrée d'historique : on la remplace par la fiche de la figure
    ETAT.pile.push({ e: 'figure', num: +v }); window.scrollTo(0, 0); rendre();
  },
  'fermer-feuille': () => fermerFeuille(),
  ouvrir: v => { const s = haut(); s.ouverte = s.ouverte === +v ? -1 : +v; rendre(); },
  'ouvrir-consultation': v => { const c = historique.tout().find(x => String(x.id) === v); if (c) aller({ e: 'lecture', c, numeroter: false, sakla: [] }); },
  supprimer: v => {
    const c = historique.tout().find(x => String(x.id) === v);
    if (!c) return;
    document.getElementById('couche').innerHTML = `<div class="voile centre-v"><div class="dialogue">
      <div class="titreL">${esc(T('supprimer_titre'))}</div><div class="corpsM t2 mt6">${esc(T('supprimer_texte', c.client.trim() || T('ce_consultant')))}</div>
      <div class="actions"><button class="lien t2" data-a="annuler-dialogue">${esc(T('annuler'))}</button><button class="lien" data-a="confirmer-suppression" data-v="${c.id}">${esc(T('supprimer'))}</button></div></div></div>`;
  },
  'annuler-dialogue': () => { document.getElementById('couche').innerHTML = ''; },
  'confirmer-suppression': v => { historique.supprimer(+v); document.getElementById('couche').innerHTML = ''; rendre(); },
  'copier-code': async () => {
    try { await navigator.clipboard.writeText(ETAT.code); } catch (e) { /* copie impossible */ }
    const b = document.querySelector('[data-a="copier-code"]');
    if (b) b.textContent = T('copie');
  },
  whatsapp: () => {
    const url = `https://wa.me/${WHATSAPP}?text=${encodeURIComponent(T('verrou_message', ETAT.code))}`;
    window.location.href = url;
  },
  verifier: async () => {
    const s = haut();
    if (s.attente) return;
    s.attente = true; s.message = null; rendre();
    const r = await statutActivation();
    s.attente = false;
    if (r === true) { ETAT.premium = true; history.back(); return; }
    s.message = r === false ? 'verrou_pas_encore' : 'verrou_reseau';
    if (haut() === s) rendre();
  },
  'saisie-code': () => { const s = haut(); s.saisie = true; rendre(); },
  'activer-code': async () => {
    const s = haut();
    if (s.attente || !(s.codeAchat || '').trim()) return;
    s.attente = true; rendre();
    const r = await activerCode(s.codeAchat);
    s.attente = false;
    if (r === 'ok') { ETAT.premium = true; history.back(); return; }
    s.message = r === 'deja' ? 'act_deja' : r === 'invalide' ? 'act_invalide' : 'act_reseau';
    if (haut() === s) rendre();
  },
  'admin-activer': async () => {
    const s = haut();
    if (s.attente || !(s.mdp || '').trim() || !(s.codeClient || '').trim()) return;
    s.attente = true; s.resultat = null; rendre();
    const code = s.codeClient.trim().toUpperCase();
    const r = await adminActiver(code, s.mdp);
    s.attente = false;
    s.resultat = r === 'ok' ? { t: T('admin_ok', code), ok: true } : r === 'refuse' ? { t: T('admin_refuse'), ok: false }
      : r === 'code_invalide' ? { t: T('admin_code_invalide'), ok: false } : { t: T('verrou_reseau'), ok: false };
    if (r === 'ok') s.codeClient = '';
    if (haut() === s) rendre();
  },
};

document.addEventListener('click', e => {
  const cible = e.target.closest('[data-a]');
  if (!cible) return;
  // un clic à l'intérieur de la feuille ne doit pas la fermer
  if (cible.dataset.a === 'fermer-feuille' && e.target.closest('[data-stop]')) return;
  const f = ACTIONS[cible.dataset.a];
  if (f) { e.preventDefault(); f(cible.dataset.v); }
});

// Saisie dans les champs : met à jour l'état sans redessiner l'écran (garde le clavier ouvert)
document.addEventListener('input', e => {
  const id = e.target.dataset && e.target.dataset.i;
  if (!id) return;
  const s = haut();
  let v = e.target.value;
  const chiffres = { jour: 2, mois: 2, annee: 4, heure: 2, minute: 2 };
  const [p, k] = id.includes('_') ? [id.slice(0, id.indexOf('_')), id.slice(id.indexOf('_') + 1)] : ['', id];
  if (chiffres[k] && (p === 'mo' || p === 'na')) { v = v.replace(/\D/g, '').slice(0, chiffres[k]); if (v !== e.target.value) e.target.value = v; }
  if (s.e === 'tirage') {
    if (id === 'client' || id === 'question') s[id] = v;
    else if (p === 'mo') { s.mo[k] = v; majCalcul(); }
    else if (p === 'na') {
      if (k === 'recherche') {
        s.na.recherche = v; s.na.choisie = null;
        clearTimeout(minuterieVille);
        minuterieVille = setTimeout(() => { if (!VILLES) chargerVilles().then(majVilles); else majVilles(); majCalcul(); }, 250);
        return;
      }
      s.na[k] = v; majCalcul();
    }
  } else if (s.e === 'verrou' && id === 'code_achat') { s.codeAchat = v.toUpperCase(); }
  else if (s.e === 'admin') { if (id === 'admin_mdp') s.mdp = v; else if (id === 'admin_code') s.codeClient = v.toUpperCase(); s.resultat = null; }
});

// Appui long sur le titre de l'accueil : écran d'administration
let appuiLong = null;
document.addEventListener('pointerdown', e => {
  if (!e.target.closest('#nom-app')) return;
  appuiLong = setTimeout(() => { appuiLong = null; aller({ e: 'admin' }); }, 700);
});
['pointerup', 'pointerleave', 'pointercancel', 'pointermove'].forEach(t => document.addEventListener(t, ev => {
  if (appuiLong && (t !== 'pointermove' || Math.abs(ev.movementX) + Math.abs(ev.movementY) > 6)) { clearTimeout(appuiLong); appuiLong = null; }
}));
document.addEventListener('contextmenu', e => { if (e.target.closest('#nom-app')) e.preventDefault(); });

// =====================================================================================
// Démarrage
// =====================================================================================
(async function demarrer() {
  const choisie = stock.lire('langue', null);
  const nav = (navigator.language || 'fr').slice(0, 2);
  ETAT.langue = choisie || (LANGUES.some(l => l[0] === nav) ? nav : 'fr');
  await restaurerSecours();
  ETAT.premium = stock.lire('active', false) === true;
  try {
    [ETAT.D, ETAT.code] = await Promise.all([chargerDonnees(ETAT.langue), codeAppareil().catch(() => '—')]);
  } catch (e) {
    document.getElementById('app').innerHTML = '<div class="chargement">Connexion impossible. Réessayez.</div>';
    return;
  }
  ETAT.pile = [{ e: 'accueil' }];
  try { history.replaceState({ n: 1 }, ''); } catch (e) { /* */ }
  rendre();
  if (!ETAT.premium) {
    statutActivation().then(r => { if (r === true) { ETAT.premium = true; rendre(); } });
  }
  if ('serviceWorker' in navigator) navigator.serviceWorker.register('sw.js').catch(() => {});
})();

// Exposé pour les tests
window.__astro = { lire, bouclier, numero, lignesDe, lignesMoment, lignesDate, figure16, reste16, ascendant, longitudeLune, jourJulien, versUT, heureLocaleExacte, chercherVilles, chargerVilles, ETAT };
