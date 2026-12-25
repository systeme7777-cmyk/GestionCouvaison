/* ASTRO GEOMANCIE : fonctionne hors connexion après la première ouverture. */
const VERSION = 'astro-v2';
const BASE = ['./', 'index.html', 'style.css?v=2', 'app.js?v=2', 'manifest.webmanifest',
  'i18n/fr.json', 'i18n/en.json', 'i18n/ar.json',
  'data/geomancie.json', 'data/geomancie_en.json', 'data/geomancie_ar.json',
  'icons/icon-180.png', 'icons/icon-192.png', 'icons/icon-512.png', 'icons/favicon.png'];

self.addEventListener('install', e => {
  e.waitUntil(caches.open(VERSION).then(c => c.addAll(BASE)).then(() => self.skipWaiting()));
});
self.addEventListener('activate', e => {
  e.waitUntil(caches.keys().then(k => Promise.all(k.filter(x => x !== VERSION && x !== 'astro-secours').map(x => caches.delete(x)))).then(() => self.clients.claim()));
});
// Réseau d'abord (pour recevoir les mises à jour), cache si pas de connexion.
self.addEventListener('fetch', e => {
  const req = e.request;
  if (req.method !== 'GET' || new URL(req.url).origin !== self.location.origin) return;
  e.respondWith(
    fetch(req).then(rep => {
      if (rep.ok) { const copie = rep.clone(); caches.open(VERSION).then(c => c.put(req, copie)); }
      return rep;
    }).catch(() => caches.match(req, { ignoreSearch: false }).then(r => r || caches.match('index.html')))
  );
});
