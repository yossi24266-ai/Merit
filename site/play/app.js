(() => {
"use strict";

/* =========================================================================
   Icons
   ========================================================================= */
const PATHS = {
  home: "M10 20v-6h4v6h5v-8h3L12 3 2 12h3v8z",
  search: "M15.5 14h-.79l-.28-.27A6.47 6.47 0 0 0 16 9.5 6.5 6.5 0 1 0 9.5 16c1.61 0 3.09-.59 4.23-1.57l.27.28v.79l5 4.99L20.49 19l-4.99-5zm-6 0C7.01 14 5 11.99 5 9.5S7.01 5 9.5 5 14 7.01 14 9.5 11.99 14 9.5 14z",
  library: "M20 2H8c-1.1 0-2 .9-2 2v12c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2zm-2 5h-3v5.5a2.5 2.5 0 0 1-5 0 2.5 2.5 0 0 1 2.5-2.5c.57 0 1.08.19 1.5.51V5h4v2zM4 6H2v14c0 1.1.9 2 2 2h14v-2H4V6z",
  heart: "M16.5 3c-1.74 0-3.41.81-4.5 2.09C10.91 3.81 9.24 3 7.5 3 4.42 3 2 5.42 2 8.5c0 3.78 3.4 6.86 8.55 11.54L12 21.35l1.45-1.32C18.6 15.36 22 12.28 22 8.5 22 5.42 19.58 3 16.5 3zm-4.4 15.55-.1.1-.1-.1C7.14 14.24 4 11.39 4 8.5 4 6.5 5.5 5 7.5 5c1.54 0 3.04.99 3.57 2.36h1.87C13.46 5.99 14.96 5 16.5 5c2 0 3.5 1.5 3.5 3.5 0 2.89-3.14 5.74-7.9 10.05z",
  heartFill: "M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z",
  play: "M8 5.14v13.72a1 1 0 0 0 1.52.85l10.8-6.86a1 1 0 0 0 0-1.7L9.52 4.29A1 1 0 0 0 8 5.14z",
  pause: "M7 5h3.5v14H7zm6.5 0H17v14h-3.5z",
  next: "M6 18l8.5-6L6 6v12zM16 6v12h2V6h-2z",
  prev: "M6 6h2v12H6zm3.5 6l8.5 6V6z",
  shuffle: "M10.59 9.17L5.41 4 4 5.41l5.17 5.17 1.42-1.41zM14.5 4l2.04 2.04L4 18.59 5.41 20 17.96 7.46 20 9.5V4h-5.5zm.33 9.41l-1.41 1.41 3.13 3.13L14.5 20H20v-5.5l-2.04 2.04-3.13-3.13z",
  repeat: "M7 7h10v3l4-4-4-4v3H5v6h2V7zm10 10H7v-3l-4 4 4 4v-3h12v-6h-2v4z",
  repeatOne: "M7 7h10v3l4-4-4-4v3H5v6h2V7zm10 10H7v-3l-4 4 4 4v-3h12v-6h-2v4zm-4-2V9h-1l-2 1v1h1.5v4H13z",
  queue: "M15 6H3v2h12V6zm0 4H3v2h12v-2zM3 16h8v-2H3v2zM17 6v8.18c-.31-.11-.65-.18-1-.18-1.66 0-3 1.34-3 3s1.34 3 3 3 3-1.34 3-3V8h3V6h-5z",
  volume: "M3 9v6h4l5 5V4L7 9H3zm13.5 3c0-1.77-1.02-3.29-2.5-4.03v8.05c1.48-.73 2.5-2.25 2.5-4.02zM14 3.23v2.06c2.89.86 5 3.54 5 6.71s-2.11 5.85-5 6.71v2.06c4.01-.91 7-4.49 7-8.77s-2.99-7.86-7-8.77z",
  mute: "M16.5 12c0-1.77-1.02-3.29-2.5-4.03v2.21l2.45 2.45c.03-.2.05-.41.05-.63zm2.5 0c0 .94-.2 1.82-.54 2.64l1.51 1.51A8.796 8.796 0 0 0 21 12c0-4.28-2.99-7.86-7-8.77v2.06c2.89.86 5 3.54 5 6.71zM4.27 3 3 4.27 7.73 9H3v6h4l5 5v-6.73l4.25 4.25c-.67.52-1.42.93-2.25 1.18v2.06a8.99 8.99 0 0 0 3.69-1.81L19.73 21 21 19.73l-9-9L4.27 3zM12 4 9.91 6.09 12 8.18V4z",
  more: "M12 8a2 2 0 1 0 0-4 2 2 0 0 0 0 4zm0 2a2 2 0 1 0 0 4 2 2 0 0 0 0-4zm0 6a2 2 0 1 0 0 4 2 2 0 0 0 0-4z",
  add: "M19 13h-6v6h-2v-6H5v-2h6V5h2v6h6v2z",
  playNext: "M3 10h11v2H3zm0-4h11v2H3zm0 8h7v2H3zm13-1v8l6-4z",
  playlistAdd: "M14 10H3v2h11v-2zm0-4H3v2h11V6zm4 8v-4h-2v4h-4v2h4v4h2v-4h4v-2h-4zM3 16h7v-2H3v2z",
  trash: "M6 19c0 1.1.9 2 2 2h8c1.1 0 2-.9 2-2V7H6v12zM19 4h-3.5l-1-1h-5l-1 1H5v2h14V4z",
  link: "M3.9 12c0-1.71 1.39-3.1 3.1-3.1h4V7H7c-2.76 0-5 2.24-5 5s2.24 5 5 5h4v-1.9H7c-1.71 0-3.1-1.39-3.1-3.1zM8 13h8v-2H8v2zm9-6h-4v1.9h4c1.71 0 3.1 1.39 3.1 3.1s-1.39 3.1-3.1 3.1h-4V17h4c2.76 0 5-2.24 5-5s-2.24-5-5-5z",
  edit: "M3 17.25V21h3.75L17.81 9.94l-3.75-3.75L3 17.25zM20.71 7.04a1 1 0 0 0 0-1.41l-2.34-2.34a1 1 0 0 0-1.41 0l-1.83 1.83 3.75 3.75 1.83-1.83z",
  back: "M20 11H7.83l5.59-5.59L12 4l-8 8 8 8 1.41-1.41L7.83 13H20v-2z",
  info: "M11 7h2v2h-2zm0 4h2v6h-2zm1-9C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm0 18c-4.41 0-8-3.59-8-8s3.59-8 8-8 8 3.59 8 8-3.59 8-8 8z",
  bars: "M4 18h3V9H4v9zm6.5 0h3V5h-3v13zM17 18h3v-6h-3v6z",
  history: "M13 3a9 9 0 0 0-9 9H1l3.89 3.89.07.14L9 12H6c0-3.87 3.13-7 7-7s7 3.13 7 7-3.13 7-7 7c-1.93 0-3.68-.79-4.94-2.06l-1.42 1.42A8.954 8.954 0 0 0 13 21a9 9 0 0 0 0-18zm-1 5v5l4.28 2.54.72-1.21-3.5-2.08V8H12z",
  account: "M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm0 4c1.93 0 3.5 1.57 3.5 3.5S13.93 13 12 13s-3.5-1.57-3.5-3.5S10.07 6 12 6zm0 14c-2.03 0-4.43-.82-6.14-2.88a9.947 9.947 0 0 1 12.28 0C16.43 19.18 14.03 20 12 20z",
  chevronDown: "M16.59 8.59 12 13.17 7.41 8.59 6 10l6 6 6-6z",
  chevronRight: "M10 6 8.59 7.41 13.17 12l-4.58 4.59L10 18l6-6z",
  share: "M18 16.08c-.76 0-1.44.3-1.96.77L8.91 12.7c.05-.23.09-.46.09-.7s-.04-.47-.09-.7l7.05-4.11c.54.5 1.25.81 2.04.81 1.66 0 3-1.34 3-3s-1.34-3-3-3-3 1.34-3 3c0 .24.04.47.09.7L8.04 9.81C7.5 9.31 6.79 9 6 9c-1.66 0-3 1.34-3 3s1.34 3 3 3c.79 0 1.5-.31 2.04-.81l7.12 4.16c-.05.21-.08.43-.08.65 0 1.61 1.31 2.92 2.92 2.92s2.92-1.31 2.92-2.92-1.31-2.92-2.92-2.92z",
  moon: "M12.34 2.02C6.59 1.82 2 6.42 2 12c0 5.52 4.48 10 10 10 3.71 0 6.93-2.02 8.66-5.02-7.51-.25-12.09-8.43-8.32-14.96z",
  lyrics: "M20 2H4a2 2 0 0 0-2 2v18l4-4h14a2 2 0 0 0 2-2V4a2 2 0 0 0-2-2zm-4 5h-2v5a2 2 0 1 1-2-2c.37 0 .7.1 1 .28V5h3v2z",
  expand: "M21 11V3h-8l3.29 3.29-10 10L3 13v8h8l-3.29-3.29 10-10z",
  drag: "M20 9H4v2h16V9zM4 15h16v-2H4v2z",
  radio: "M7 18h2V6H7v12zm4 4h2V2h-2v20zm-8-8h2v-4H3v4zm12 4h2V6h-2v12zm4-8v4h2v-4h-2z",
  open: "M19 19H5V5h7V3H5a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14c1.1 0 2-.9 2-2v-7h-2v7zM14 3v2h3.59l-9.83 9.83 1.41 1.41L19 6.41V10h2V3h-7z",
  check: "M9 16.17 4.83 12l-1.42 1.41L9 19 21 7l-1.41-1.41z",
  palette: "M12 3a9 9 0 0 0 0 18c.83 0 1.5-.67 1.5-1.5 0-.39-.15-.74-.39-1.01-.23-.26-.38-.61-.38-.99 0-.83.67-1.5 1.5-1.5H16c2.76 0 5-2.24 5-5 0-4.42-4.03-8-9-8zm-5.5 9c-.83 0-1.5-.67-1.5-1.5S5.67 9 6.5 9 8 9.67 8 10.5 7.33 12 6.5 12zm3-4C8.67 8 8 7.33 8 6.5S8.67 5 9.5 5s1.5.67 1.5 1.5S10.33 8 9.5 8zm5 0c-.83 0-1.5-.67-1.5-1.5S13.67 5 14.5 5s1.5.67 1.5 1.5S15.33 8 14.5 8zm3 4c-.83 0-1.5-.67-1.5-1.5S16.67 9 17.5 9s1.5.67 1.5 1.5-.67 1.5-1.5 1.5z",
  image: "M21 19V5c0-1.1-.9-2-2-2H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2zM8.5 13.5l2.5 3.01L14.5 12l4.5 6H5l3.5-4.5z",
  download: "M5 20h14v-2H5v2zM19 9h-4V3H9v6H5l7 7 7-7z",
  upload: "M5 20h14v-2H5v2zm0-10h4v6h6v-6h4l-7-7-7 7z",
  sparkle: "M19 9l1.25-2.75L23 5l-2.75-1.25L19 1l-1.25 2.75L15 5l2.75 1.25L19 9zm-7.5.5L9 4 6.5 9.5 1 12l5.5 2.5L9 20l2.5-5.5L17 12l-5.5-2.5zM19 15l-1.25 2.75L15 19l2.75 1.25L19 23l1.25-2.75L23 19l-2.75-1.25L19 15z",
  person: "M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z",
  settings: "M19.14 12.94c.04-.3.06-.61.06-.94 0-.32-.02-.64-.07-.94l2.03-1.58a.49.49 0 0 0 .12-.61l-1.92-3.32a.488.488 0 0 0-.59-.22l-2.39.96c-.5-.38-1.03-.7-1.62-.94l-.36-2.54a.484.484 0 0 0-.48-.41h-3.84c-.24 0-.43.17-.47.41l-.36 2.54c-.59.24-1.13.57-1.62.94l-2.39-.96c-.22-.08-.47 0-.59.22L2.74 8.87c-.12.21-.08.47.12.61l2.03 1.58c-.05.3-.09.63-.09.94s.02.64.07.94l-2.03 1.58a.49.49 0 0 0-.12.61l1.92 3.32c.12.22.37.29.59.22l2.39-.96c.5.38 1.03.7 1.62.94l.36 2.54c.05.24.24.41.48.41h3.84c.24 0 .44-.17.47-.41l.36-2.54c.59-.24 1.13-.56 1.62-.94l2.39.96c.22.08.47 0 .59-.22l1.92-3.32c.12-.22.07-.47-.12-.61l-2.01-1.58zM12 15.6c-1.98 0-3.6-1.62-3.6-3.6s1.62-3.6 3.6-3.6 3.6 1.62 3.6 3.6-1.62 3.6-3.6 3.6z",
  trending: "M16 6l2.29 2.29-4.88 4.88-4-4L2 16.59 3.41 18l6-6 4 4 6.3-6.29L22 12V6z",
  close: "M19 6.41 17.59 5 12 10.59 6.41 5 5 6.41 10.59 12 5 17.59 6.41 19 12 13.41 17.59 19 19 17.59 13.41 12z",
  note: "M12 3v10.55c-.59-.34-1.27-.55-2-.55-2.21 0-4 1.79-4 4s1.79 4 4 4 4-1.79 4-4V7h4V3h-6z",
  key: "M12.65 10A5.99 5.99 0 0 0 7 6c-3.31 0-6 2.69-6 6s2.69 6 6 6a5.99 5.99 0 0 0 5.65-4H17v4h4v-4h2v-4H12.65zM7 14c-1.1 0-2-.9-2-2s.9-2 2-2 2 .9 2 2-.9 2-2 2z",
};
const SVGNS = "http://www.w3.org/2000/svg";
function icon(name) {
  const svg = document.createElementNS(SVGNS, "svg");
  svg.setAttribute("viewBox", "0 0 24 24");
  svg.setAttribute("aria-hidden", "true");
  const p = document.createElementNS(SVGNS, "path");
  p.setAttribute("d", PATHS[name] || PATHS.note);
  svg.append(p);
  return svg;
}
function setIcon(host, name) { host.replaceChildren(icon(name)); }
function svgEl(tag, attrs) { const el = document.createElementNS(SVGNS, tag); for (const [k, v] of Object.entries(attrs || {})) el.setAttribute(k, v); return el; }
document.querySelectorAll("[data-icon]").forEach(el => el.replaceWith(icon(el.dataset.icon)));
const M_MARK = () => { const s = svgEl("svg", { viewBox: "0 0 120 100", class: "mark" }); s.append(svgEl("path", { d: "M8 92V14c0-4 5-6 8-3l44 44 44-44c3-3 8-1 8 3v78H86V48L64 70a6 6 0 0 1-8 0L34 48v44z", fill: "#fff" })); return s; };

/* =========================================================================
   Helpers
   ========================================================================= */
const $ = id => document.getElementById(id);
const $$ = sel => Array.from(document.querySelectorAll(sel));
function h(tag, props, ...kids) {
  const el = document.createElement(tag);
  for (const [k, v] of Object.entries(props || {})) {
    if (v == null || v === false) continue;
    if (k === "class") el.className = v;
    else if (k === "style" && typeof v === "object") Object.assign(el.style, v);
    else if (k.startsWith("on")) el.addEventListener(k.slice(2), v);
    else el.setAttribute(k, v === true ? "" : v);
  }
  for (const kid of kids.flat(3)) if (kid != null && kid !== false) el.append(kid instanceof Node ? kid : String(kid));
  return el;
}
const parser = new DOMParser();
function decode(s) { return s ? parser.parseFromString(s, "text/html").documentElement.textContent : ""; }
function fmt(sec) {
  if (!isFinite(sec) || sec <= 0) return "0:00";
  sec = Math.floor(sec);
  const hr = Math.floor(sec / 3600), m = Math.floor(sec / 60) % 60, s = String(sec % 60).padStart(2, "0");
  return hr ? `${hr}:${String(m).padStart(2, "0")}:${s}` : `${m}:${s}`;
}
function isoSeconds(iso) {
  const m = /^P(?:(\d+)D)?T?(?:(\d+)H)?(?:(\d+)M)?(?:(\d+)S)?$/.exec(iso || "");
  return m ? (+m[1] || 0) * 86400 + (+m[2] || 0) * 3600 + (+m[3] || 0) * 60 + (+m[4] || 0) : null;
}
const uid = () => Math.random().toString(36).slice(2, 10);
const nf = new Intl.NumberFormat();
const plural = (n, one, many) => `${nf.format(n)} ${n === 1 ? one : many}`;
const songs = n => plural(n, "song", "songs");
function shuffled(list) { const a = list.slice(); for (let i = a.length - 1; i > 0; i--) { const j = Math.floor(Math.random() * (i + 1)); [a[i], a[j]] = [a[j], a[i]]; } return a; }
function uniqueById(list) { const seen = new Set(); return list.filter(t => t && !seen.has(t.id) && seen.add(t.id)); }
let toastTimer;
function toast(msg) { const t = $("toast"); t.textContent = msg; t.classList.add("show"); clearTimeout(toastTimer); toastTimer = setTimeout(() => t.classList.remove("show"), 2800); }
const isDesktop = () => matchMedia("(min-width: 1100px)").matches;
function greeting() { const hr = new Date().getHours(); return hr < 5 ? "Good night" : hr < 12 ? "Good morning" : hr < 18 ? "Good afternoon" : "Good evening"; }

/* =========================================================================
   Saved state (this browser only)
   ========================================================================= */
const STORE_KEY = "merit.web.v1", PHOTO_KEY = "merit.web.photo", DAY = 864e5;
const DEFAULT_SETTINGS = { theme: "merit", c1: "#8B5CF6", c2: "#22D3EE", bg: "aurora", dim: 0.25, look: "spotlight", playerBg: "gradient", seek: "wavy" };
const store = Object.assign(
  { queue: [], index: -1, shuffle: false, repeat: "off", volume: 80, muted: false, favorites: [], playlists: [], recent: [], searches: [], following: [], cache: {}, key: "", source: "", stats: { tracks: {}, hours: Array(24).fill(0), days: {}, since: Date.now() }, settings: {} },
  (() => { try { return JSON.parse(localStorage.getItem(STORE_KEY)) || {}; } catch { return {}; } })()
);
store.settings = Object.assign({}, DEFAULT_SETTINGS, store.settings);
if (!store.stats || !store.stats.tracks) store.stats = { tracks: {}, hours: Array(24).fill(0), days: {}, since: Date.now() };
if (!(store.index >= 0 && store.index < store.queue.length)) store.index = store.queue.length ? 0 : -1;
for (const [k, c] of Object.entries(store.cache)) if (!c || Date.now() - c.at > (c.ttl || 6 * 3600e3)) delete store.cache[k];
let saveTimer;
function save() {
  clearTimeout(saveTimer);
  saveTimer = setTimeout(() => {
    try { localStorage.setItem(STORE_KEY, JSON.stringify(store)); }
    catch { for (const k of Object.keys(store.cache)) delete store.cache[k]; try { localStorage.setItem(STORE_KEY, JSON.stringify(store)); } catch { /* storage full: keep going in memory */ } }
  }, 200);
}
const S = store.settings;
const current = () => store.queue[store.index] || null;
const isFav = t => !!t && store.favorites.some(f => f.id === t.id);
const isFollowing = ch => store.following.some(a => a.ch === ch);

/* =========================================================================
   Themes and backgrounds
   ========================================================================= */
const THEMES = {
  merit: ["Merit", "#8B5CF6", "#22D3EE"], sunset: ["Sunset", "#F97316", "#EC4899"], ocean: ["Ocean", "#3B82F6", "#06B6D4"],
  forest: ["Forest", "#16A34A", "#A3E635"], rose: ["Rose", "#E11D48", "#F9A8D4"], gold: ["Gold", "#D97706", "#FDE68A"], mono: ["Mono", "#71717A", "#E4E4E7"],
};
function hexRgb(hex) { const n = parseInt(hex.replace("#", "").padEnd(6, "0").slice(0, 6), 16); return [n >> 16 & 255, n >> 8 & 255, n & 255]; }
function mixHex(hex, to, t) { const a = hexRgb(hex), b = hexRgb(to); return "#" + a.map((v, i) => Math.round(v + (b[i] - v) * t).toString(16).padStart(2, "0")).join(""); }
function themeColors() { return S.theme === "custom" ? [S.c1, S.c2] : (THEMES[S.theme] || THEMES.merit).slice(1); }
let bgAnim = 0;
function applyTheme() {
  const [c1, c2] = themeColors(), r = document.documentElement.style;
  r.setProperty("--a1", c1); r.setProperty("--a2", c2);
  r.setProperty("--a1l", mixHex(c1, "#ffffff", .45)); r.setProperty("--a2l", mixHex(c2, "#ffffff", .3));
  r.setProperty("--a1rgb", hexRgb(c1).join(",")); r.setProperty("--a2rgb", hexRgb(c2).join(","));
  renderBackground();
}
function renderBackground() {
  cancelAnimationFrame(bgAnim);
  const bg = $("bg"); bg.replaceChildren();
  const mode = S.bg;
  if (mode === "photo") {
    let photo = null; try { photo = localStorage.getItem(PHOTO_KEY); } catch { /* none */ }
    if (photo) bg.append(h("div", { class: "photo", style: { backgroundImage: `url("${photo}")` } }));
    else bg.append(h("div", { class: "glow" }));
  } else if (mode === "glow") bg.append(h("div", { class: "glow" }));
  else if (mode === "aurora") bg.append(h("div", { class: "glow" }), h("div", { class: "blob b1" }), h("div", { class: "blob b2" }), h("div", { class: "blob b3" }));
  else if (mode === "waves") {
    const [c1, c2] = themeColors();
    const w = h("div", { class: "waves" });
    [[c1, .45, 40], [c2, .35, 60], [c1, .25, 80]].forEach(([c, o, y]) => {
      const s = svgEl("svg", { viewBox: "0 0 2400 400", preserveAspectRatio: "none" });
      let d = `M0 ${y}`;
      for (let x = 0; x <= 2400; x += 300) d += ` Q ${x + 150} ${y + (x / 300 % 2 ? -50 : 50)} ${x + 300} ${y}`;
      s.append(svgEl("path", { d: d + " V400 H0 Z", fill: c, "fill-opacity": o }));
      w.append(s);
    });
    bg.append(h("div", { class: "glow" }), w);
  } else if (mode === "stars") {
    const cv = h("canvas"); bg.append(h("div", { class: "glow" }), cv);
    const ctx = cv.getContext("2d"), dpr = Math.min(2, devicePixelRatio || 1);
    let stars = [];
    const size = () => { cv.width = innerWidth * dpr; cv.height = innerHeight * dpr; stars = Array.from({ length: Math.round(innerWidth * innerHeight / 5000) }, () => ({ x: Math.random() * cv.width, y: Math.random() * cv.height, r: (Math.random() * 1.3 + .3) * dpr, p: Math.random() * 6.28, v: (Math.random() * .15 + .03) * dpr })); };
    size(); addEventListener("resize", size);
    const still = matchMedia("(prefers-reduced-motion: reduce)").matches;
    const tick = t => {
      ctx.clearRect(0, 0, cv.width, cv.height);
      for (const s of stars) {
        if (!still) { s.y -= s.v; if (s.y < 0) s.y = cv.height; }
        ctx.globalAlpha = .45 + .55 * Math.abs(Math.sin(s.p + t / 1400));
        ctx.fillStyle = "#fff"; ctx.beginPath(); ctx.arc(s.x, s.y, s.r, 0, 6.283); ctx.fill();
      }
      if (!still && S.bg === "stars") bgAnim = requestAnimationFrame(tick);
    };
    bgAnim = requestAnimationFrame(tick);
  }
  bg.append(h("div", { class: "dim", style: { opacity: String(S.dim) } }));
}

/* =========================================================================
   YouTube Data API
   ========================================================================= */
const API = "https://www.googleapis.com/youtube/v3/";
class ApiError extends Error { constructor(reason) { super(reason); this.reason = reason; } }
const apiKey = () => (store.key || "").trim() || (window.MERIT_YT_KEY || "").trim();
async function api(path, params) {
  const key = apiKey();
  if (!key) throw new ApiError("nokey");
  const url = new URL(API + path);
  for (const [k, v] of Object.entries({ ...params, key })) if (v !== undefined && v !== "") url.searchParams.set(k, v);
  let res;
  try { res = await fetch(url, { referrerPolicy: "origin" }); } catch { throw new ApiError(navigator.onLine === false ? "offline" : "network"); }
  const body = await res.json().catch(() => ({}));
  if (!res.ok) {
    const err = body.error || {};
    const reason = (err.errors && err.errors[0] && err.errors[0].reason) || err.status || "http";
    throw new ApiError(/api key not valid/i.test(err.message || "") ? "keyInvalid" : reason);
  }
  return body;
}
function apiMessage(e) {
  switch (e && e.reason) {
    case "nokey": return "Search isn't switched on yet. You can add your own free key in Settings.";
    case "quotaExceeded": case "dailyLimitExceeded": case "rateLimitExceeded": case "userRateLimitExceeded": return "Merit Web has used today's free YouTube searches. Your library, Speed dial and saved songs still work. Try again tomorrow, or add your own free key in Settings.";
    case "keyInvalid": case "keyExpired": case "INVALID_ARGUMENT": return "The YouTube key isn't valid. Check it in Settings.";
    case "forbidden": case "accessNotConfigured": case "PERMISSION_DENIED": return "This YouTube key isn't allowed here. It needs the YouTube Data API and this website enabled.";
    case "badlink": return "That doesn't look like a YouTube or YouTube Music playlist link.";
    case "notfound": case "playlistNotFound": case "channelNotFound": return "Couldn't find that. Mixes made by YouTube and private playlists can't be opened.";
    case "offline": return "You're offline.";
    default: return "Couldn't reach YouTube. Try again in a moment.";
  }
}
async function cached(key, ttl, fn) {
  const hit = store.cache[key];
  if (hit && Date.now() - hit.at < ttl) return hit.v;
  const v = await fn();
  store.cache[key] = { at: Date.now(), ttl, v };
  const keys = Object.keys(store.cache);
  if (keys.length > 60) keys.sort((a, b) => store.cache[a].at - store.cache[b].at).slice(0, keys.length - 60).forEach(k => delete store.cache[k]);
  save();
  return v;
}
const NOISE = /\s*[\(\[][^\)\]]*(official|video|audio|lyric|visuali[sz]er|\bmv\b|\bhd\b|\b4k\b|remaster)[^\)\]]*[\)\]]/gi;
function track(id, sn, extra) {
  sn = sn || {};
  const rawTitle = decode(sn.title || ""), channel = decode(sn.videoOwnerChannelTitle || sn.channelTitle || "").trim();
  let title = rawTitle, artist = channel.replace(/\s*-\s*Topic$/i, "").replace(/VEVO$/, "").trim();
  if (!/-\s*Topic$/i.test(channel)) {
    const m = /^(.+?)\s[-–—]\s(.+)$/.exec(rawTitle);
    if (m) { artist = m[1].trim(); title = m[2]; }
  }
  title = title.replace(NOISE, "").replace(/\s{2,}/g, " ").trim() || rawTitle;
  const th = sn.thumbnails || {};
  const thumb = (th.high || th.medium || th.standard || th.default || {}).url || `https://i.ytimg.com/vi/${id}/hqdefault.jpg`;
  return { id, title, artist, thumb, dur: null, ch: sn.videoOwnerChannelId || sn.channelId || "", at: Date.now(), ...extra };
}
async function addDetails(list) {
  const ids = [...new Set(list.filter(t => !t.dur).map(t => t.id))];
  for (let i = 0; i < ids.length; i += 50) {
    const r = await api("videos", { part: "contentDetails", id: ids.slice(i, i + 50).join(","), maxResults: 50 });
    const byId = new Map((r.items || []).map(v => [v.id, isoSeconds(v.contentDetails && v.contentDetails.duration)]));
    for (const t of list) if (byId.has(t.id)) t.dur = byId.get(t.id);
  }
  return list;
}
const SEARCH_KINDS = { songs: "Songs", videos: "Videos", artists: "Artists", playlists: "Playlists" };
function search(kind, q) {
  return cached(`s:${kind}:${q.trim().toLowerCase()}`, 6 * 3600e3, async () => {
    if (kind === "artists") {
      const r = await api("search", { part: "snippet", type: "channel", maxResults: 20, q });
      return (r.items || []).map(i => ({ ch: i.id.channelId, name: decode(i.snippet.channelTitle || i.snippet.title).replace(/\s*-\s*Topic$/i, ""), thumb: (i.snippet.thumbnails.high || i.snippet.thumbnails.default || {}).url }));
    }
    if (kind === "playlists") {
      const r = await api("search", { part: "snippet", type: "playlist", maxResults: 20, q });
      return (r.items || []).map(i => ({ pid: i.id.playlistId, name: decode(i.snippet.title), by: decode(i.snippet.channelTitle), thumb: (i.snippet.thumbnails.high || i.snippet.thumbnails.default || {}).url }));
    }
    const r = await api("search", { part: "snippet", type: "video", videoEmbeddable: "true", videoSyndicated: "true", maxResults: 25, q, ...(kind === "songs" ? { videoCategoryId: "10" } : {}) });
    const items = (r.items || []).filter(i => i.id && i.id.videoId).map(i => track(i.id.videoId, i.snippet));
    await addDetails(items).catch(() => {});
    return items;
  });
}
const REGION = (() => { try { return new Intl.Locale(navigator.language).maximize().region || ""; } catch { return ""; } })();
const REGION_NAME = (() => { try { return REGION ? new Intl.DisplayNames([navigator.language], { type: "region" }).of(REGION) : ""; } catch { return ""; } })();
function trending() {
  return cached(`trending:${REGION}`, 3 * 3600e3, async () => {
    let r;
    try { r = await api("videos", { part: "snippet,contentDetails", chart: "mostPopular", videoCategoryId: "10", maxResults: 50, regionCode: REGION }); }
    catch (e) { if (e.reason === "nokey" || e.reason === "quotaExceeded") throw e; r = await api("videos", { part: "snippet,contentDetails", chart: "mostPopular", videoCategoryId: "10", maxResults: 50 }); }
    return (r.items || []).map(v => track(v.id, v.snippet, { dur: isoSeconds(v.contentDetails.duration) }));
  });
}
function playlistIdFrom(text) {
  text = (text || "").trim();
  try { return new URL(text).searchParams.get("list"); } catch { return /^[A-Za-z0-9_-]{13,}$/.test(text) ? text : null; }
}
function ytPlaylist(id) {
  return cached(`pl:${id}`, 6 * 3600e3, async () => {
    const meta = await api("playlists", { part: "snippet,contentDetails", id });
    const p = meta.items && meta.items[0];
    if (!p) throw new ApiError("notfound");
    const tracks = [];
    let page = "";
    for (let i = 0; i < 4; i++) {
      const r = await api("playlistItems", { part: "snippet,status", playlistId: id, maxResults: 50, pageToken: page });
      for (const it of r.items || []) {
        const sn = it.snippet || {}, vid = sn.resourceId && sn.resourceId.videoId;
        if (!vid || (it.status && it.status.privacyStatus === "private") || /^(Deleted|Private) video$/.test(sn.title)) continue;
        tracks.push(track(vid, sn));
      }
      page = r.nextPageToken;
      if (!page) break;
    }
    await addDetails(tracks).catch(() => {});
    const th = p.snippet.thumbnails || {};
    return { pid: id, name: decode(p.snippet.title), by: decode(p.snippet.channelTitle), thumb: (th.high || th.medium || th.default || {}).url, count: p.contentDetails && p.contentDetails.itemCount, tracks };
  });
}
function artistData(ch) {
  return cached(`ar:${ch}`, 12 * 3600e3, async () => {
    const r = await api("channels", { part: "snippet,statistics,brandingSettings,contentDetails", id: ch });
    const c = r.items && r.items[0];
    if (!c) throw new ApiError("channelNotFound");
    const name = decode(c.snippet.title).replace(/\s*-\s*Topic$/i, "");
    let tracks = [];
    const uploads = c.contentDetails && c.contentDetails.relatedPlaylists && c.contentDetails.relatedPlaylists.uploads;
    if (uploads) {
      try {
        const u = await api("playlistItems", { part: "snippet", playlistId: uploads, maxResults: 50 });
        tracks = (u.items || []).map(it => track(it.snippet.resourceId.videoId, it.snippet)).filter(t => t.id);
        await addDetails(tracks).catch(() => {});
        tracks = tracks.filter(t => !t.dur || t.dur > 61);
      } catch { tracks = []; }
    }
    if (tracks.length < 5) {
      const more = await search("songs", name).catch(() => []);
      tracks = uniqueById(tracks.concat(more));
    }
    let lists = [];
    try {
      const p = await api("playlists", { part: "snippet,contentDetails", channelId: ch, maxResults: 25 });
      lists = (p.items || []).filter(x => x.contentDetails.itemCount > 0).map(x => ({ pid: x.id, name: decode(x.snippet.title), by: name, thumb: (x.snippet.thumbnails.high || x.snippet.thumbnails.default || {}).url }));
    } catch { lists = []; }
    const th = c.snippet.thumbnails || {};
    return { ch, name, thumb: (th.high || th.medium || th.default || {}).url, subs: c.statistics && !c.statistics.hiddenSubscriberCount ? +c.statistics.subscriberCount : null, banner: c.brandingSettings && c.brandingSettings.image && c.brandingSettings.image.bannerExternalUrl, tracks, lists };
  });
}
async function videoById(id) {
  const r = await api("videos", { part: "snippet,contentDetails", id });
  const v = r.items && r.items[0];
  if (!v) throw new ApiError("notfound");
  return track(v.id, v.snippet, { dur: isoSeconds(v.contentDetails.duration) });
}
// YouTube's API rules ask apps to refresh stored song details every 30 days and drop songs that were removed.
async function refreshStored() {
  if (!apiKey()) return;
  const lists = [store.favorites, store.recent, store.queue, ...store.playlists.map(p => p.tracks)];
  const stale = [...new Set(lists.flat().filter(t => Date.now() - (t.at || 0) > 25 * DAY).map(t => t.id))];
  if (!stale.length) return;
  const fresh = new Map();
  try {
    for (let i = 0; i < stale.length; i += 50) {
      const r = await api("videos", { part: "snippet,contentDetails", id: stale.slice(i, i + 50).join(","), maxResults: 50 });
      for (const v of r.items || []) fresh.set(v.id, track(v.id, v.snippet, { dur: isoSeconds(v.contentDetails.duration) }));
    }
  } catch { return; }
  const playingId = current() && current().id;
  for (const list of lists) {
    for (let i = list.length - 1; i >= 0; i--) {
      const t = list[i];
      if (!stale.includes(t.id)) continue;
      if (fresh.has(t.id)) list[i] = { ...fresh.get(t.id) };
      else if (list !== store.queue || t.id !== playingId) list.splice(i, 1);
    }
  }
  store.index = Math.max(0, store.queue.findIndex(t => t.id === playingId));
  if (!store.queue.length) store.index = -1;
  save(); renderNow(); route(true);
}

/* =========================================================================
   Lyrics (LRCLIB)
   ========================================================================= */
const lyricsCache = new Map();
function parseLrc(text) {
  const lines = [];
  for (const raw of text.split(/\r?\n/)) {
    const tags = [...raw.matchAll(/\[(\d+):(\d+(?:\.\d+)?)\]/g)];
    if (!tags.length) continue;
    const words = raw.replace(/\[[^\]]*\]/g, "").trim();
    for (const m of tags) lines.push({ t: +m[1] * 60 + +m[2], text: words });
  }
  return lines.sort((a, b) => a.t - b.t);
}
async function getLyrics(t) {
  if (lyricsCache.has(t.id)) return lyricsCache.get(t.id);
  let result;
  try {
    const p = new URLSearchParams({ track_name: t.title, artist_name: t.artist });
    if (t.dur) p.set("duration", String(Math.round(t.dur)));
    let res = await fetch("https://lrclib.net/api/get?" + p);
    let j = res.ok ? await res.json() : null;
    if (!j || (!j.syncedLyrics && !j.plainLyrics && !j.instrumental)) {
      res = await fetch("https://lrclib.net/api/search?" + new URLSearchParams({ q: `${t.title} ${t.artist}` }));
      const arr = res.ok ? await res.json() : [];
      j = arr.find(x => x.syncedLyrics) || arr.find(x => x.plainLyrics) || null;
    }
    result = !j ? { none: true } : j.instrumental ? { instrumental: true } : j.syncedLyrics ? { synced: parseLrc(j.syncedLyrics) } : { plain: j.plainLyrics };
  } catch { result = { error: true }; }
  lyricsCache.set(t.id, result);
  return result;
}

/* =========================================================================
   Player: one YouTube embed that follows whichever slot is on screen
   ========================================================================= */
let yt = null, ytReady = false, ytLoading = false, pending = null, pstate = -1, errorsInRow = 0, fpOpen = false, sideTab = "", dragging = false;
let sleepAt = 0, sleepEnd = false, listenedThis = 0, countedThis = false;
const host = $("pvHost");
function ensurePlayer() {
  if (yt || ytLoading) return;
  ytLoading = true;
  window.onYouTubeIframeAPIReady = () => {
    yt = new YT.Player("yt", {
      host: "https://www.youtube-nocookie.com",
      width: "100%", height: "100%",
      playerVars: { playsinline: 1, rel: 0, autoplay: 1, origin: location.origin },
      events: {
        onReady: () => {
          ytReady = true;
          document.body.classList.add("yt-ready");
          yt.setVolume(store.volume);
          if (store.muted) yt.mute();
          if (pending) { const p = pending; pending = null; loadTrack(p); }
          renderNow();
        },
        onStateChange: e => {
          pstate = e.data;
          if (pstate === 1) errorsInRow = 0;
          if (pstate === 0) {
            if (sleepEnd) { sleepEnd = false; toast("Sleep timer: paused"); renderControls(); return; }
            next(true);
          }
          renderControls();
        },
        onError: e => {
          pstate = -1; renderControls();
          errorsInRow++;
          toast(e.data === 101 || e.data === 150 ? "This song's owner doesn't allow it outside YouTube. Skipping." : "This song can't be played. Skipping.");
          if (errorsInRow < store.queue.length) setTimeout(() => next(true), 900);
        },
      },
    });
  };
  const s = document.createElement("script");
  s.src = "https://www.youtube.com/iframe_api";
  s.onerror = () => { ytLoading = false; toast("Couldn't load YouTube's player. Check your connection."); };
  document.head.append(s);
}
function loadTrack(t) {
  if (!t) return;
  listenedThis = 0; countedThis = false;
  if (!ytReady) { pending = t; ensurePlayer(); return; }
  yt.loadVideoById(t.id);
}
const playing = () => pstate === 1 || pstate === 3;
function activeSlot() {
  if (!current()) return null;
  if (fpOpen) return $("slotFull");
  if (isDesktop()) return $("slotPanel");
  if (ytReady && playing()) return $("slotMini");
  return null;
}
let lastPlace = "";
function placeLoop() {
  const slot = activeSlot();
  document.body.classList.toggle("mini-video-on", slot === $("slotMini"));
  let key = "off";
  if (slot && ytReady) {
    const r = slot.getBoundingClientRect();
    if (r.width > 0 && r.height > 0) {
      key = `${Math.round(r.left)},${Math.round(r.top)},${Math.round(r.width)},${Math.round(r.height)}`;
      if (key !== lastPlace) {
        Object.assign(host.style, { left: r.left + "px", top: r.top + "px", width: r.width + "px", height: r.height + "px", borderRadius: getComputedStyle(slot).borderRadius });
        host.classList.add("on");
      }
    }
  }
  if (key === "off" && lastPlace !== "off") { host.classList.remove("on"); Object.assign(host.style, { left: "-10000px", top: "0", width: "356px", height: "200px" }); }
  lastPlace = key;
  requestAnimationFrame(placeLoop);
}
requestAnimationFrame(placeLoop);

function remember(t) { if (!t) return; store.recent = [{ ...t }, ...store.recent.filter(r => r.id !== t.id)].slice(0, 60); save(); }
function playIndex(i) {
  store.index = i; save();
  loadTrack(current());
  renderNow(); refreshLists();
}
function playList(list, start = 0, opts = {}) {
  list = list.filter(Boolean);
  if (!list.length) return;
  let q = list.map(t => ({ ...t }));
  if (opts.shuffle) { q = shuffled(q); start = 0; }
  store.queue = q; store.source = opts.source || ""; errorsInRow = 0;
  playIndex(start);
}
function togglePlay() {
  if (!current()) return;
  if (!ytReady) { loadTrack(current()); return; }
  if (pstate === 1 || pstate === 3) yt.pauseVideo();
  else if (pstate === 5 || pstate === -1) yt.loadVideoById(current().id);
  else yt.playVideo();
}
function next(auto = false) {
  const n = store.queue.length;
  if (!n) return;
  if (auto && store.repeat === "one" && ytReady) { yt.seekTo(0, true); yt.playVideo(); return; }
  let i = store.index + 1;
  if (store.shuffle && n > 1) { do { i = Math.floor(Math.random() * n); } while (i === store.index); }
  if (i >= n) {
    if (store.repeat === "all" || !auto) i = 0;
    else { pstate = 0; renderControls(); return; }
  }
  playIndex(i);
}
function prev() {
  if (ytReady && yt.getCurrentTime && yt.getCurrentTime() > 3) { yt.seekTo(0, true); return; }
  if (store.index > 0) playIndex(store.index - 1);
  else if (ytReady) yt.seekTo(0, true);
}
function seekTo(sec, play = false) { if (ytReady) { yt.seekTo(sec, true); if (play && pstate !== 1) yt.playVideo(); } }
function enqueue(list, label = "Added to queue") {
  list = [].concat(list);
  store.queue.push(...list.map(t => ({ ...t })));
  if (store.index < 0) store.index = 0;
  save(); renderNow(); refreshLists(); toast(label);
}
function playNext(t) {
  if (store.index < 0) { playList([t]); return; }
  store.queue.splice(store.index + 1, 0, { ...t });
  save(); renderNow(); refreshLists(); toast("Plays next");
}
function removeFromQueue(i) {
  const wasCurrent = i === store.index;
  store.queue.splice(i, 1);
  if (i < store.index) store.index--;
  if (!store.queue.length) { store.index = -1; if (ytReady) yt.stopVideo(); pstate = -1; closeFull(); }
  else if (wasCurrent) { store.index = Math.min(store.index, store.queue.length - 1); loadTrack(current()); }
  save(); renderNow(); refreshLists();
}
function moveInQueue(from, to) {
  if (from === to) return;
  const [t] = store.queue.splice(from, 1);
  store.queue.splice(to, 0, t);
  if (store.index === from) store.index = to;
  else if (from < store.index && to >= store.index) store.index--;
  else if (from > store.index && to <= store.index) store.index++;
  save(); renderNow(); refreshLists();
}
function clearQueue() { store.queue = []; store.index = -1; if (ytReady) yt.stopVideo(); pstate = -1; closeFull(); save(); renderNow(); refreshLists(); }
function toggleFav(t) {
  if (!t) return;
  if (isFav(t)) { store.favorites = store.favorites.filter(f => f.id !== t.id); toast("Removed from Liked songs"); }
  else { store.favorites.unshift({ ...t }); toast("Added to Liked songs"); }
  save(); renderNow(); refreshLists();
}
function toggleFollow(a) {
  if (isFollowing(a.ch)) { store.following = store.following.filter(x => x.ch !== a.ch); toast(`Unfollowed ${a.name}`); }
  else { store.following.unshift({ ch: a.ch, name: a.name, thumb: a.thumb }); toast(`Following ${a.name}`); }
  save(); route(true);
}
async function share(t) {
  if (!t) return;
  const url = `${location.origin}${location.pathname}#/song/${t.id}`;
  try {
    if (navigator.share) await navigator.share({ title: `${t.title} · ${t.artist}`, url });
    else { await navigator.clipboard.writeText(url); toast("Link copied"); }
  } catch (e) { if (e && e.name !== "AbortError") toast("Couldn't share this song"); }
}
async function startRadio(t) {
  toast(`Starting a mix from ${t.title}…`);
  try {
    const more = (await search("songs", t.artist)).filter(x => x.id !== t.id);
    const mix = [t, ...shuffled(more).slice(0, 24)];
    playList(mix, 0, { source: `${t.title} mix` });
  } catch (e) { toast(apiMessage(e)); }
}

/* Listening stats for Merit Recap, kept per song in this browser */
function tickStats(dt) {
  const t = current();
  if (!t || pstate !== 1) return;
  const st = store.stats, rec = st.tracks[t.id] || (st.tracks[t.id] = { t: t.title, a: t.artist, th: t.thumb, ch: t.ch || "", n: 0, sec: 0, last: 0 });
  rec.sec += dt; rec.last = Date.now(); rec.t = t.title; rec.a = t.artist; rec.th = t.thumb;
  st.hours[new Date().getHours()] += dt;
  const d = new Date().toISOString().slice(0, 10);
  st.days[d] = (st.days[d] || 0) + dt;
  listenedThis += dt;
  if (!countedThis && listenedThis >= 30) { countedThis = true; rec.n++; remember(t); }
}
let lastTick = performance.now(), saveCount = 0;
setInterval(() => {
  const now = performance.now(), dt = Math.min(2, (now - lastTick) / 1000);
  lastTick = now;
  if (!ytReady || !yt.getDuration) return;
  tickStats(dt);
  if (++saveCount % 20 === 0) save();
  if (sleepAt && Date.now() >= sleepAt) { sleepAt = 0; if (playing()) yt.pauseVideo(); toast("Sleep timer: paused"); renderControls(); }
  renderProgress();
}, 500);

/* =========================================================================
   Now playing UI (desktop panel, phone mini player, full player)
   ========================================================================= */
function makeSeek(where) {
  const el = h("div", { class: "seek" });
  const svg = svgEl("svg", { class: "wave", "aria-hidden": "true" });
  const played = svgEl("path", { class: "played" });
  const rest = svgEl("line", { class: "rest" });
  const dot = svgEl("circle", { class: "dot", r: "2.5" });
  const knob = svgEl("circle", { class: "knob", r: "8" });
  svg.append(rest, played, dot, knob);
  const input = h("input", { type: "range", min: "0", max: "1000", value: "0", step: "1", "aria-label": "Seek" });
  const cur = h("span", null, "0:00"), dur = h("span", null, "0:00");
  el.append(h("div", { class: "track" }, svg, input), h("div", { class: "times" }, cur, dur));
  const s = { el, where, frac: 0, phase: 0, amp: 0, w: 0 };
  input.addEventListener("input", () => { dragging = true; s.frac = input.value / 1000; cur.textContent = fmt(s.frac * duration()); draw(s); });
  input.addEventListener("change", () => { seekTo(input.value / 1000 * duration()); dragging = false; });
  s.input = input; s.cur = cur; s.dur = dur; s.played = played; s.rest = rest; s.dot = dot; s.knob = knob; s.svg = svg;
  return s;
}
function draw(s) {
  const w = s.svg.clientWidth || s.w;
  if (!w) return;
  s.w = w;
  const y = 13, x = Math.max(8, Math.min(w - 8, s.frac * w));
  const wavy = S.seek === "wavy";
  const target = wavy && playing() ? 4 : 0;
  s.amp += (target - s.amp) * .12;
  let d = `M 4 ${y}`;
  for (let px = 4; px <= x; px += 2) d += ` L ${px} ${(y + s.amp * Math.sin(px / 7 + s.phase)).toFixed(2)}`;
  s.played.setAttribute("d", d);
  s.rest.setAttribute("x1", Math.min(w - 4, x + 12)); s.rest.setAttribute("x2", w - 4); s.rest.setAttribute("y1", y); s.rest.setAttribute("y2", y);
  s.dot.setAttribute("cx", w - 4); s.dot.setAttribute("cy", y);
  s.knob.setAttribute("cx", x); s.knob.setAttribute("cy", (y + s.amp * Math.sin(x / 7 + s.phase)).toFixed(2));
}
const seeks = $$("[data-seek]").map(slot => { const s = makeSeek(slot.dataset.seek); slot.replaceWith(s.el); return s; });
function duration() { const d = ytReady && yt.getDuration ? yt.getDuration() : 0; return d || (current() && current().dur) || 0; }
function visibleSeeks() { return seeks.filter(s => (s.where === "full" && fpOpen) || (s.where === "panel" && isDesktop())); }
(function waveLoop() {
  for (const s of visibleSeeks()) { if (playing() && S.seek === "wavy") s.phase -= .09; draw(s); }
  if (fpOpen && sideTab === "lyrics" && ytReady && yt.getCurrentTime) syncLyrics(yt.getCurrentTime() || 0);
  requestAnimationFrame(waveLoop);
})();
function renderProgress() {
  const d = duration(), c = ytReady && yt.getCurrentTime ? yt.getCurrentTime() || 0 : 0;
  for (const s of seeks) {
    s.dur.textContent = fmt(d);
    if (!dragging) { s.frac = d ? Math.min(1, c / d) : 0; s.input.value = Math.round(s.frac * 1000); s.cur.textContent = fmt(c); }
  }
  $("miniRing").style.strokeDashoffset = String(131.95 * (1 - (d ? Math.min(1, c / d) : 0)));
  const badge = sleepAt ? Math.max(1, Math.ceil((sleepAt - Date.now()) / 60000)) + "m" : sleepEnd ? "end" : "";
  $$('[data-act="sleep"]').forEach(b => {
    let el = b.querySelector(".badge");
    if (!badge) { if (el) el.remove(); b.classList.remove("on"); return; }
    if (!el) { el = h("span", { class: "badge" }); b.append(el); }
    el.textContent = badge; b.classList.add("on");
  });
}
function renderControls() {
  const has = !!current(), isPlaying = playing();
  $$('[data-act="play"]').forEach(b => {
    const target = b.classList.contains("mini-art") ? b.querySelector(".mini-art-icon") : b;
    setIcon(target, isPlaying ? "pause" : "play");
    b.setAttribute("aria-label", isPlaying ? "Pause" : "Play"); b.disabled = !has;
  });
  $$('[data-act="prev"], [data-act="next"]').forEach(b => { b.disabled = !has; });
  $$('[data-act="shuffle"]').forEach(b => { b.classList.toggle("on", store.shuffle); b.setAttribute("aria-pressed", store.shuffle); });
  $$('[data-act="repeat"]').forEach(b => {
    setIcon(b, store.repeat === "one" ? "repeatOne" : "repeat");
    b.classList.toggle("on", store.repeat !== "off");
    b.setAttribute("aria-label", { off: "Repeat: off", all: "Repeat: all", one: "Repeat: one" }[store.repeat]);
  });
  $$('[data-act="lyrics"]').forEach(b => b.classList.toggle("on", fpOpen && sideTab === "lyrics"));
  $$('[data-act="queue"]').forEach(b => b.classList.toggle("on", fpOpen && sideTab === "queue"));
  $$('[data-act="mute"]').forEach(b => setIcon(b, store.muted || store.volume === 0 ? "mute" : "volume"));
  const vol = document.querySelector("[data-vol]");
  vol.value = store.muted ? 0 : store.volume; paintRange(vol);
  $("fp").classList.toggle("is-playing", isPlaying);
  $$(".row.current .thumb .eq").forEach(el => el.style.opacity = isPlaying ? "1" : ".6");
}
function paintRange(r) { r.style.setProperty("--p", ((r.value - r.min) / (r.max - r.min) * 100) + "%"); }
function slotContent(slot, t) {
  slot.style.backgroundImage = t ? `url("${t.thumb}")` : "";
  slot.replaceChildren();
  if (!t) { slot.append(h("div", { class: "hello" }, h("div", null, h("img", { src: "/assets/icon.png", alt: "" }), "Your music, glowing. Pick a song to start."))); return; }
  if (!ytReady) slot.append(h("button", { class: "start", "aria-label": "Play", onclick: togglePlay }, h("span", null, icon("play"))));
}
let artColorsFor = "";
function renderNow() {
  const t = current();
  document.body.classList.toggle("has-mini", !!t);
  $("mini").hidden = !t;
  for (const el of $$('[data-np="title"]')) el.textContent = t ? t.title : "Nothing playing";
  for (const el of $$('[data-np="artist"]')) { el.textContent = t ? t.artist : "Pick a song to start"; el.disabled = !t; }
  for (const el of $$('[data-np="artistText"]')) el.textContent = t ? t.artist : "";
  for (const el of $$('[data-np="thumb"]')) if (t) el.src = t.thumb;
  for (const el of $$('[data-np="vinyl"]')) el.style.backgroundImage = t ? `url("${t.thumb}")` : "";
  for (const b of $$('[data-act="like"]')) {
    const on = isFav(t);
    setIcon(b, on ? "heartFill" : "heart"); b.classList.toggle("on", on); b.disabled = !t;
    b.setAttribute("aria-label", on ? "Remove from Liked songs" : "Add to Liked songs");
  }
  for (const id of ["slotPanel", "slotFull", "slotMini"]) slotContent($(id), t);
  $("fpSrc").textContent = store.source || (t ? "Your queue" : "");
  $("fpBgArt").style.backgroundImage = t ? `url("${t.thumb}")` : "";
  document.title = t ? `${t.title} · ${t.artist} · Merit Web` : "Merit Web";
  if (t && t.id !== artColorsFor) { artColorsFor = t.id; artColors(t.thumb).then(([c1, c2]) => { if (current() && current().id === t.id) { $("fp").style.setProperty("--c1", c1); $("fp").style.setProperty("--c2", c2); } }); }
  renderUpNext();
  renderControls(); renderProgress();
  if (fpOpen && sideTab) renderSide();
}
function artColors(url) {
  return new Promise(resolve => {
    const fallback = [`rgba(var(--a1rgb),.75)`, `rgba(var(--a2rgb),.55)`];
    const img = new Image();
    img.crossOrigin = "anonymous";
    img.onload = () => {
      try {
        const c = document.createElement("canvas"); c.width = 24; c.height = 24;
        const x = c.getContext("2d"); x.drawImage(img, 0, 0, 24, 24);
        const d = x.getImageData(0, 0, 24, 24).data;
        const pick = (y0, y1) => { let r = 0, g = 0, b = 0, n = 0; for (let y = y0; y < y1; y++) for (let i = 0; i < 24; i++) { const k = (y * 24 + i) * 4; r += d[k]; g += d[k + 1]; b += d[k + 2]; n++; } return `rgba(${r / n | 0},${g / n | 0},${b / n | 0},.85)`; };
        resolve([pick(3, 10), pick(14, 21)]);
      } catch { resolve(fallback); }
    };
    img.onerror = () => resolve(fallback);
    img.src = url;
  });
}
function renderUpNext() {
  const box = $("upnext");
  box.replaceChildren();
  const upcoming = store.queue.slice(store.index + 1, store.index + 6);
  if (!upcoming.length) return;
  box.append(h("h3", null, "Up next", h("button", { onclick: () => openFull("queue") }, "See queue")));
  box.append(h("div", { class: "rows" }, upcoming.map((t, k) => row(t, { compact: true, qi: store.index + 1 + k, onplay: () => playIndex(store.index + 1 + k) }))));
}

/* Full player */
function applyPlayerLook() {
  $("fpStageWrap").className = "fp-stage-wrap look-" + S.look;
  $("fp").classList.remove("bg-gradient", "bg-blur", "bg-solid");
  $("fp").classList.add("bg-" + S.playerBg);
}
function openFull(tab) {
  if (!current()) return;
  fpOpen = true;
  $("fp").hidden = false;
  document.documentElement.style.overflow = "hidden";
  if (tab) openSide(tab);
  else if (isDesktop()) openSide(sideTab || "lyrics");
  renderNow();
  if (location.hash !== "#/player") history.pushState({ fp: 1 }, "", location.href.split("#")[0] + location.hash);
}
function closeFull() {
  if (!fpOpen) return;
  fpOpen = false;
  $("fp").hidden = true; $("fp").classList.remove("side-open");
  document.documentElement.style.overflow = "";
  sideTab = isDesktop() ? sideTab : "";
  renderControls();
}
function openSide(tab) {
  sideTab = tab;
  $("fp").classList.add("side-open");
  const stage = $("fpStageWrap").getBoundingClientRect();
  $("fp").style.setProperty("--side-h", Math.max(260, innerHeight - stage.bottom - 12) + "px");
  renderSide(); renderControls();
}
function closeSide() { sideTab = ""; $("fp").classList.remove("side-open"); renderControls(); }
function toggleSide(tab) {
  if (!fpOpen) { openFull(tab); return; }
  if (sideTab === tab && !isDesktop()) closeSide(); else openSide(tab);
}
$$("[data-side]").forEach(b => b.addEventListener("click", () => openSide(b.dataset.side)));
let lyricsUserScroll = 0;
$("fpSideBody").addEventListener("wheel", () => { lyricsUserScroll = Date.now(); }, { passive: true });
$("fpSideBody").addEventListener("touchmove", () => { lyricsUserScroll = Date.now(); }, { passive: true });
async function renderSide() {
  const body = $("fpSideBody");
  $$("[data-side]").forEach(b => b.setAttribute("aria-selected", b.dataset.side === sideTab));
  const t = current();
  if (sideTab === "queue") {
    body.replaceChildren(queueList());
    const cur = body.querySelector(".row.current");
    if (cur) cur.scrollIntoView({ block: "center" });
    return;
  }
  if (sideTab !== "lyrics" || !t) { body.replaceChildren(); return; }
  if (body.dataset.for === t.id && body.firstChild) return;
  body.dataset.for = t.id;
  body.replaceChildren(h("div", { class: "lyrics-note" }, "Finding lyrics…"));
  const ly = await getLyrics(t);
  if (!current() || current().id !== t.id || sideTab !== "lyrics") return;
  if (ly.synced && ly.synced.length) {
    const box = h("div", { class: "lyrics" }, ly.synced.map(l => h("p", { class: l.text ? "" : "gap", "data-t": l.t, onclick: () => seekTo(l.t, true) }, l.text || "♪")));
    body.replaceChildren(box, h("p", { class: "lyrics-credit" }, "Lyrics from LRCLIB"));
    lastLyric = -1;
  } else if (ly.plain) {
    body.replaceChildren(h("div", { class: "lyrics plain" }, ly.plain.split(/\n/).map(l => h("p", null, l || " "))), h("p", { class: "lyrics-credit" }, "Lyrics from LRCLIB"));
  } else {
    body.replaceChildren(h("div", { class: "lyrics-note" }, ly.instrumental ? "This one's instrumental. Enjoy the music." : ly.error ? "Couldn't load lyrics right now." : "No lyrics found for this song."));
  }
}
let lastLyric = -1;
function syncLyrics(c) {
  const lines = $("fpSideBody").querySelectorAll(".lyrics p[data-t]");
  if (!lines.length) return;
  let i = -1;
  for (let k = 0; k < lines.length; k++) { if (+lines[k].dataset.t <= c + 0.25) i = k; else break; }
  if (i === lastLyric) return;
  if (lastLyric >= 0 && lines[lastLyric]) lines[lastLyric].classList.remove("on");
  lastLyric = i;
  if (i >= 0) {
    lines[i].classList.add("on");
    if (Date.now() - lyricsUserScroll > 3000) {
      const body = $("fpSideBody"), el = lines[i];
      body.scrollTo({ top: el.offsetTop - body.clientHeight * 0.38, behavior: "smooth" });
    }
  }
}
function queueList() {
  if (!store.queue.length) return emptyBox("queue", "Your queue is empty", "Songs you play show up here.");
  const list = h("div", { class: "rows" }, store.queue.map((t, i) => row(t, { qi: i, drag: true, onplay: () => playIndex(i), onremove: () => removeFromQueue(i), removeLabel: "Remove from queue" })));
  return h("div", null,
    h("div", { class: "bar", style: { marginTop: "0" } },
      h("button", { class: "pill-btn small", onclick: () => saveQueueAs() }, icon("playlistAdd"), "Save as playlist"),
      h("button", { class: "pill-btn small", onclick: () => { if (confirm("Clear the whole queue?")) clearQueue(); } }, icon("trash"), "Clear")),
    list);
}
async function saveQueueAs() {
  const name = await ask("Save queue", "Name the new playlist.", store.source || "My queue");
  if (!name) return;
  const p = { id: uid(), name, tracks: store.queue.map(t => ({ ...t })), at: Date.now() };
  store.playlists.unshift(p); save(); toast(`Saved ${name}`);
}

/* Drag to reorder (queue) */
function enableDrag(rowEl, index) {
  const handle = rowEl.querySelector(".drag");
  if (!handle) return;
  handle.addEventListener("pointerdown", e => {
    e.preventDefault(); e.stopPropagation();
    const list = rowEl.parentElement, rows = Array.from(list.children);
    const startY = e.clientY, hgt = rowEl.offsetHeight + 2;
    let to = index;
    rowEl.classList.add("dragging");
    handle.setPointerCapture(e.pointerId);
    const move = ev => {
      const dy = ev.clientY - startY;
      rowEl.style.transform = `translateY(${dy}px)`;
      to = Math.max(0, Math.min(rows.length - 1, index + Math.round(dy / hgt)));
      rows.forEach((r, k) => { if (r === rowEl) return; let shift = 0; if (index < to && k > index && k <= to) shift = -hgt; if (index > to && k < index && k >= to) shift = hgt; r.style.transform = shift ? `translateY(${shift}px)` : ""; r.style.transition = "transform .15s"; });
    };
    const up = () => {
      handle.removeEventListener("pointermove", move); handle.removeEventListener("pointerup", up); handle.removeEventListener("pointercancel", up);
      rows.forEach(r => { r.style.transform = ""; r.style.transition = ""; });
      rowEl.classList.remove("dragging");
      moveInQueue(index, to);
    };
    handle.addEventListener("pointermove", move); handle.addEventListener("pointerup", up); handle.addEventListener("pointercancel", up);
  });
}

/* Sleep timer */
function openSleep() {
  const opts = [[5, "5 minutes"], [10, "10 minutes"], [15, "15 minutes"], [30, "30 minutes"], [45, "45 minutes"], [60, "1 hour"], ["end", "End of this song"]];
  sheet(h("div", null,
    h("div", { class: "sheet-grip" }),
    h("h3", { style: { margin: "0 8px 10px" } }, "Sleep timer"),
    h("div", { class: "sheet-list" },
      opts.map(([v, label]) => h("button", { class: (v === "end" ? sleepEnd : sleepAt && false) ? "on" : "", onclick: () => { sleepEnd = v === "end"; sleepAt = v === "end" ? 0 : Date.now() + v * 60000; closeSheet(); toast(v === "end" ? "Pausing at the end of this song" : `Pausing in ${label}`); renderProgress(); } }, icon("moon"), label)),
      (sleepAt || sleepEnd) ? h("button", { onclick: () => { sleepAt = 0; sleepEnd = false; closeSheet(); toast("Sleep timer off"); renderProgress(); } }, icon("close"), "Turn off timer") : null)));
}

/* Wire every now-playing button */
document.addEventListener("click", e => {
  const b = e.target.closest("[data-act]");
  if (!b || b.disabled) return;
  const t = current();
  switch (b.dataset.act) {
    case "play": togglePlay(); break;
    case "next": next(); break;
    case "prev": prev(); break;
    case "like": toggleFav(t); break;
    case "share": share(t); break;
    case "shuffle": store.shuffle = !store.shuffle; save(); renderControls(); toast(store.shuffle ? "Shuffle on" : "Shuffle off"); break;
    case "repeat": store.repeat = { off: "all", all: "one", one: "off" }[store.repeat]; save(); renderControls(); toast({ off: "Repeat off", all: "Repeating the queue", one: "Repeating this song" }[store.repeat]); break;
    case "lyrics": toggleSide("lyrics"); break;
    case "queue": toggleSide("queue"); break;
    case "sleep": openSleep(); break;
    case "expand": openFull(); break;
    case "collapse": history.length > 1 && history.state && history.state.fp ? history.back() : closeFull(); break;
    case "sideclose": closeSide(); break;
    case "more": if (t) openMenu(b, trackMenu(t, { inPlayer: true }), t); break;
    case "mute":
      store.muted = !store.muted;
      if (!store.muted && store.volume === 0) store.volume = 60;
      if (ytReady) { if (store.muted) yt.mute(); else { yt.unMute(); yt.setVolume(store.volume); } }
      save(); renderControls(); break;
  }
});
$$('[data-np="artist"]').forEach(el => el.addEventListener("click", () => { const t = current(); if (t) { closeFull(); goArtist(t); } }));
const volEl = document.querySelector("[data-vol]");
volEl.addEventListener("input", () => {
  store.volume = +volEl.value; store.muted = store.volume === 0; paintRange(volEl);
  if (ytReady) { yt.setVolume(store.volume); if (store.muted) yt.mute(); else yt.unMute(); }
  save(); renderControls();
});
addEventListener("popstate", () => { if (fpOpen) closeFull(); });
addEventListener("keydown", e => {
  if (e.target.closest("input, textarea, select, dialog") || e.metaKey || e.ctrlKey || e.altKey) return;
  if (e.key === " " && !e.target.closest("button, a, [role=button]")) { e.preventDefault(); togglePlay(); }
  else if (e.key === "/") { e.preventDefault(); location.hash = "#/search"; setTimeout(() => focusSearch(), 50); }
  else if (e.shiftKey && e.key === "ArrowRight") next();
  else if (e.shiftKey && e.key === "ArrowLeft") prev();
  else if (e.key === "l" || e.key === "L") toggleSide("lyrics");
  else if (e.key === "Escape") { if (openMenuEl) closeMenu(); else if (fpOpen) closeFull(); }
});
// The mini player opens the full player with an upward swipe, like the app.
(() => { let y0 = null; const m = $("mini"); m.addEventListener("touchstart", e => { y0 = e.touches[0].clientY; }, { passive: true }); m.addEventListener("touchend", e => { if (y0 != null && y0 - e.changedTouches[0].clientY > 40) openFull(); y0 = null; }); })();

/* =========================================================================
   Rows, cards, menus and sheets
   ========================================================================= */
function goArtist(t) {
  if (t.ch) location.hash = "#/artist/" + t.ch;
  else location.hash = "#/search/artists/" + encodeURIComponent(t.artist);
}
function row(t, opts = {}) {
  const isCur = current() && current().id === t.id && (opts.qi == null || opts.qi === store.index);
  const thumb = h("div", { class: "thumb" }, h("img", { src: t.thumb, alt: "", loading: "lazy" }));
  if (isCur) thumb.append(h("div", { class: "eq" }, icon("bars")));
  const lead = opts.rank ? h("div", { class: "num" }, String(opts.rank)) : thumb;
  const el = h("div", { class: "row" + (opts.compact ? " compact" : "") + (isCur ? " current" : ""), role: "button", tabindex: "0",
    onclick: e => { if (!e.target.closest("button")) opts.onplay(); },
    onkeydown: e => { if ((e.key === "Enter" || e.key === " ") && e.target === el) { e.preventDefault(); opts.onplay(); } } },
    lead, h("div", { class: "t" }, h("b", null, t.title), h("span", null, opts.sub || t.artist)));
  if (opts.compact) return el;
  if (opts.drag) {
    el.append(h("button", { class: "icon-btn", "aria-label": "More options", onclick: e => openMenu(e.currentTarget, trackMenu(t, opts), t) }, icon("more")), h("button", { class: "icon-btn drag", "aria-label": "Drag to reorder" }, icon("drag")));
    enableDrag(el, opts.qi);
    return el;
  }
  el.append(h("span", { class: "d" }, t.dur ? fmt(t.dur) : ""), h("button", { class: "icon-btn", "aria-label": "More options", onclick: e => openMenu(e.currentTarget, trackMenu(t, opts), t) }, icon("more")));
  return el;
}
function refreshLists() { if (["home", "search", "liked", "history", "playlist", "list", "artist", "library", "trending"].includes(currentView)) route(true); if (fpOpen && sideTab === "queue") renderSide(); }
function trackMenu(t, opts = {}) {
  const items = [];
  if (!opts.inPlayer) items.push({ icon: "playNext", label: "Play next", action: () => playNext(t) }, { icon: "queue", label: "Add to queue", action: () => enqueue(t) });
  items.push(
    { icon: isFav(t) ? "heartFill" : "heart", label: isFav(t) ? "Remove from Liked songs" : "Add to Liked songs", action: () => toggleFav(t) },
    { icon: "playlistAdd", label: "Add to playlist", keep: true, action: anchor => openMenu(anchor, playlistPicker(t)) },
    { icon: "radio", label: "Start a mix", action: () => startRadio(t) },
    { icon: "person", label: "Go to artist", action: () => { closeFull(); goArtist(t); } },
    { icon: "share", label: "Share", action: () => share(t) },
    { icon: "open", label: "Open in YouTube Music", href: `https://music.youtube.com/watch?v=${t.id}` });
  if (opts.inPlayer) items.push("-", { icon: "moon", label: "Sleep timer", action: openSleep }, { icon: "queue", label: "Save queue as playlist", action: saveQueueAs });
  if (opts.onremove) items.push("-", { icon: "trash", label: opts.removeLabel || "Remove", action: opts.onremove });
  return items;
}
function playlistPicker(t) {
  const items = [{ header: "Add to playlist" }];
  for (const p of store.playlists) items.push({ icon: "library", label: p.name, action: () => addToPlaylist(p, t) });
  items.push("-", { icon: "add", label: "New playlist…", action: async () => {
    const name = await ask("New playlist", "Give your playlist a name.", "My playlist");
    if (!name) return;
    const p = { id: uid(), name, tracks: [], at: Date.now() };
    store.playlists.unshift(p); addToPlaylist(p, t);
  } });
  return items;
}
function addToPlaylist(p, t) {
  if (p.tracks.some(x => x.id === t.id)) { toast(`Already in ${p.name}`); return; }
  p.tracks.push({ ...t }); save(); toast(`Added to ${p.name}`);
}
let openMenuEl = null, menuOpenedAt = 0;
function closeMenu() { if (openMenuEl) { openMenuEl.remove(); openMenuEl = null; } }
function openMenu(anchor, items, t) {
  closeMenu();
  const m = h("div", { class: "menu", role: "menu" });
  if (t) m.append(h("div", { class: "mh" }, h("img", { src: t.thumb, alt: "" }), h("div", null, h("b", null, t.title), h("span", null, t.artist))));
  for (const it of items) {
    if (it === "-") { m.append(h("hr")); continue; }
    if (it.header) { m.append(h("div", { class: "label" }, it.header)); continue; }
    if (it.href) { m.append(h("a", { role: "menuitem", href: it.href, target: "_blank", rel: "noopener", onclick: closeMenu }, icon(it.icon), it.label)); continue; }
    m.append(h("button", { role: "menuitem", onclick: e => { e.stopPropagation(); if (!it.keep) closeMenu(); it.action(anchor); } }, icon(it.icon), it.label));
  }
  document.body.append(m);
  openMenuEl = m; menuOpenedAt = performance.now();
  const r = anchor.getBoundingClientRect(), mw = m.offsetWidth, mh = m.offsetHeight;
  m.style.left = Math.max(8, Math.min(r.right - mw, innerWidth - mw - 8)) + "px";
  m.style.top = (r.bottom + mh + 8 > innerHeight ? Math.max(8, r.top - mh - 6) : r.bottom + 6) + "px";
  const first = m.querySelector("button, a"); if (first) first.focus({ preventScroll: true });
}
document.addEventListener("click", e => { if (openMenuEl && !openMenuEl.contains(e.target) && !e.target.closest('[aria-label="More options"], [data-act="more"]')) closeMenu(); });
addEventListener("resize", () => { closeMenu(); for (const s of seeks) s.w = 0; });
// A scroll that was already under way when the menu opened shouldn't close it.
document.addEventListener("scroll", () => { if (performance.now() - menuOpenedAt > 350) closeMenu(); }, { passive: true, capture: true });
function sheet(content) { $("sheetBody").replaceChildren(content); $("sheet").showModal(); }
function closeSheet() { $("sheet").close(); }
$("sheet").addEventListener("click", e => { if (e.target === $("sheet")) closeSheet(); });
function ask(title, text, initial = "") {
  return new Promise(resolve => {
    const d = $("ask");
    $("askTitle").textContent = title; $("askText").textContent = text;
    const input = $("askInput"); input.value = initial;
    let done = false;
    const finish = v => { if (done) return; done = true; d.close(); resolve(v); };
    $("askOk").onclick = () => finish(input.value.trim() || null);
    $("askCancel").onclick = () => finish(null);
    input.onkeydown = e => { if (e.key === "Enter") { e.preventDefault(); finish(input.value.trim() || null); } };
    d.onclose = () => finish(null);
    d.showModal(); input.select();
  });
}
function collage(list, cls = "collage") {
  const thumbs = [...new Set(list.map(t => t.thumb))].slice(0, 4);
  if (thumbs.length >= 4) return h("div", { class: cls }, thumbs.map(src => h("img", { src, alt: "", loading: "lazy" })));
  if (thumbs.length) return h("img", { class: "art", src: thumbs[0], alt: "", loading: "lazy" });
  return null;
}
function card(title, sub, art, onclick, opts = {}) {
  const box = h("div", { class: "art" });
  if (art instanceof Node) box.append(art);
  else if (art) box.append(h("img", { src: art, alt: "", loading: "lazy" }));
  else box.append(h("div", { class: "ph" }, icon(opts.icon || "library")));
  return h("button", { class: "card" + (opts.round ? " round" : ""), onclick }, box, h("b", null, title), sub ? h("span", null, sub) : null);
}
function tile(label, art, onclick, iconName) {
  const el = h("button", { class: "tile", onclick });
  if (art instanceof Node) el.append(art);
  else if (art) el.append(h("img", { class: "art", src: art, alt: "", loading: "lazy" }));
  else el.append(h("div", { class: "ph" }, icon(iconName || "library")));
  el.append(h("b", null, label));
  return el;
}
function sec(title, seeHref, kicker) {
  return h("h2", { class: "sec" }, h("span", null, kicker ? h("small", null, kicker) : null, title), seeHref ? h("a", { class: "see", href: seeHref }, "See all", icon("chevronRight")) : null);
}
function emptyBox(ic, title, text, ...extra) { return h("div", { class: "empty" }, icon(ic), h("b", null, title), h("div", null, text), ...extra); }
function playBar(list, source, ...extra) {
  return h("div", { class: "bar" },
    h("button", { class: "pill-btn primary", onclick: () => playList(list, 0, { source }) }, icon("play"), "Play"),
    h("button", { class: "pill-btn", onclick: () => playList(list, 0, { shuffle: true, source }) }, icon("shuffle"), "Shuffle"), ...extra);
}
function trackRows(list, source, opts = {}) {
  return h("div", { class: "rows" }, list.map((t, i) => row(t, { ...opts, rank: opts.ranked ? i + 1 : 0, onplay: () => playList(list, i, { source }), onremove: opts.onremove ? () => opts.onremove(t, i) : null })));
}

/* =========================================================================
   Views
   ========================================================================= */
const view = $("view");
const paint = (...nodes) => view.replaceChildren(...nodes.flat().filter(Boolean));
let currentView = "home", routeToken = 0;
const MOODS = [["Energize", "energizing songs"], ["Party", "party hits"], ["Feel good", "feel good songs"], ["Relax", "relaxing songs"], ["Workout", "workout music"], ["Focus", "focus music"], ["Commute", "commute songs"], ["Romance", "romantic songs"], ["Sad", "sad songs"], ["Sleep", "sleep music"]];
const GENRES = [["Pop", "pop hits"], ["Hip-hop", "hip hop hits"], ["R&B", "r&b hits"], ["Rock", "rock classics"], ["Latin", "latin hits"], ["Country", "country hits"], ["Dance & electronic", "dance electronic hits"], ["Indie", "indie hits"], ["K-pop", "kpop hits"], ["Afrobeats", "afrobeats hits"], ["Lo-fi", "lofi hip hop"], ["Jazz", "jazz classics"], ["Classical", "classical music"], ["Metal", "metal hits"], ["Reggae", "reggae hits"], ["Holiday", "holiday songs"]];
const GENRE_COLORS = [["#7C3AED", "#22D3EE"], ["#DB2777", "#F59E0B"], ["#2563EB", "#10B981"], ["#9333EA", "#F472B6"], ["#EA580C", "#FACC15"], ["#0891B2", "#A78BFA"], ["#16A34A", "#22D3EE"], ["#E11D48", "#8B5CF6"]];
const searchHref = (q, kind = "songs") => `#/search/${kind}/${encodeURIComponent(q)}`;
function moodChips() { return h("div", { class: "chips" }, MOODS.map(([label, q]) => h("button", { class: "chip", onclick: () => { location.hash = searchHref(q); } }, label))); }
function genreGrid(list) {
  return h("div", { class: "genres" }, list.map(([label, q], i) => {
    const [a, b] = GENRE_COLORS[i % GENRE_COLORS.length];
    return h("button", { class: "genre", style: { background: `linear-gradient(135deg, ${a}, ${b})` }, onclick: () => { location.hash = searchHref(q); } }, label);
  }));
}
function keyNotice() {
  return apiKey() ? null : h("div", { class: "notice" }, icon("info"), h("div", null, h("b", null, "Search is being switched on. "), "Your library works already. You can also ", h("button", { onclick: () => { location.hash = "#/settings"; } }, "add your own free key"), "."));
}
function topSongs(limit) {
  return Object.entries(store.stats.tracks).filter(([, r]) => r.n > 0 || r.sec > 60)
    .sort((a, b) => b[1].n - a[1].n || b[1].sec - a[1].sec).slice(0, limit)
    .map(([id, r]) => ({ id, title: r.t, artist: r.a, thumb: r.th, ch: r.ch, dur: null, at: r.last }));
}
function meritMix(trend) {
  const pool = uniqueById([...store.favorites, ...topSongs(40), ...store.recent, ...store.playlists.flatMap(p => p.tracks), ...(trend || [])]);
  return shuffled(pool).slice(0, 60);
}

async function viewHome(token) {
  setTitle(greeting(), true);
  const trendHit = store.cache[`trending:${REGION}`];
  let trend = trendHit ? trendHit.v : [];
  const out = [keyNotice(), moodChips()];
  const mixCard = h("button", { class: "mix-card", onclick: () => { const mix = meritMix(trend); if (mix.length) playList(mix, 0, { source: "Merit Mix" }); else toast("Search for a few songs first and Merit Mix will fill up."); } },
    M_MARK(), h("small", null, "Made for you"), h("b", null, "Merit Mix"), h("span", null, "A fresh shuffle of everything on your Home"), h("div", { class: "go" }, icon("play")));
  out.push(mixCard);

  const dial = [];
  if (store.favorites.length) dial.push(tile("Liked songs", collage(store.favorites) || null, () => { location.hash = "#/liked"; }, "heartFill"));
  for (const p of store.playlists.slice(0, 5)) dial.push(tile(p.name, collage(p.tracks), () => { location.hash = "#/playlist/" + p.id; }));
  for (const a of store.following.slice(0, 2)) dial.push(tile(a.name, a.thumb, () => { location.hash = "#/artist/" + a.ch; }, "person"));
  const dialSongs = uniqueById([...topSongs(9), ...store.recent]).slice(0, Math.max(0, 9 - dial.length));
  dialSongs.forEach((t, i) => dial.push(tile(t.title, t.thumb, () => playList(dialSongs, i, { source: "Speed dial" }))));
  if (dial.length) { out.push(sec("Speed dial", "#/library")); out.push(h("div", { class: "dial" }, dial.slice(0, 9))); }

  const quickHost = h("div");
  out.push(quickHost);
  const keep = store.recent.slice(0, 15);
  if (keep.length) { out.push(sec("Keep listening", "#/history")); out.push(h("div", { class: "carousel" }, keep.map((t, i) => card(t.title, t.artist, t.thumb, () => playList(keep, i, { source: "Keep listening" }))))); }
  const trendHost = h("div");
  out.push(trendHost);
  if (store.playlists.length) { out.push(sec("Your playlists", "#/library/playlists")); out.push(h("div", { class: "carousel" }, store.playlists.map(p => card(p.name, songs(p.tracks.length), collage(p.tracks), () => { location.hash = "#/playlist/" + p.id; })))); }
  if (store.following.length) { out.push(sec("Artists you follow", "#/library/artists")); out.push(h("div", { class: "carousel" }, store.following.map(a => card(a.name, "Artist", a.thumb, () => { location.hash = "#/artist/" + a.ch; }, { round: true, icon: "person" })))); }
  out.push(sec("Moods & genres", "#/search"));
  out.push(genreGrid(GENRES.slice(0, 8)));
  out.push(pageLegal());

  const fillQuick = () => {
    const picks = uniqueById([...topSongs(12), ...shuffled(store.favorites).slice(0, 8), ...store.recent.slice(0, 8), ...trend.slice(0, 20)]).slice(0, 20);
    quickHost.replaceChildren();
    if (picks.length) quickHost.append(sec("Quick picks", null, "Start radio from a song"), h("div", { class: "quick" }, picks.map((t, i) => row(t, { onplay: () => playList(picks, i, { source: "Quick picks" }) }))));
  };
  fillQuick();
  const showTrend = list => trendHost.replaceChildren(sec("Trending now", "#/trending", REGION_NAME || null), h("div", { class: "carousel" }, list.slice(0, 20).map((t, i) => card(t.title, t.artist, t.thumb, () => playList(list, i, { source: "Trending now" })))));
  if (trend.length) showTrend(trend);
  else if (apiKey()) {
    trendHost.append(sec("Trending now", "#/trending", REGION_NAME || null), h("div", { class: "carousel" }, Array.from({ length: 6 }, () => h("div", { class: "card" }, h("div", { class: "art skeleton" })))));
    trending().then(list => {
      if (token !== routeToken) return;
      trend = list;
      showTrend(list);
      fillQuick();
    }).catch(() => { if (token === routeToken) trendHost.replaceChildren(); });
  }
  return out;
}
async function viewTrending(token) {
  setTitle("Trending now");
  const head = [h("h1", { class: "page-title" }, "Trending now"), REGION_NAME ? h("p", { class: "lead" }, `Popular music in ${REGION_NAME}`) : null];
  paint(head, h("div", { style: { marginTop: "20px" } }, Array.from({ length: 8 }, () => h("div", { class: "skeleton" }))));
  try {
    const list = await trending();
    if (token !== routeToken) return null;
    return [...head, playBar(list, "Trending now"), trackRows(list, "Trending now", { ranked: true })];
  } catch (e) { return [...head, emptyBox("info", "Couldn't load the chart", apiMessage(e))]; }
}

let searchKind = "songs";
function focusSearch() { const el = document.querySelector(".phone-search input") || $("q"); if (el) el.focus(); }
function searchField(q) {
  const input = h("input", { type: "search", value: q || "", placeholder: "Search songs, artists, playlists", autocomplete: "off", enterkeyhint: "search", "aria-label": "Search" });
  const form = h("form", { class: "phone-search", role: "search", onsubmit: e => { e.preventDefault(); const v = input.value.trim(); if (v) { location.hash = searchHref(v, searchKind); input.blur(); } } }, icon("search"), input);
  return form;
}
async function viewSearch(kind, q, token) {
  setTitle("Search");
  searchKind = SEARCH_KINDS[kind] ? kind : "songs";
  if (q) $("q").value = q;
  const out = isDesktop() ? [] : [searchField(q)];
  if (!q) {
    out.push(keyNotice());
    if (store.searches.length) {
      out.push(sec("Recent searches"));
      out.push(h("div", null, store.searches.slice(0, 8).map(s => h("div", { class: "recent-q", role: "button", tabindex: "0", onclick: e => { if (!e.target.closest("button")) location.hash = searchHref(s); } },
        icon("history"), h("span", null, s), h("button", { class: "icon-btn", "aria-label": `Remove ${s}`, onclick: () => { store.searches = store.searches.filter(x => x !== s); save(); route(true); } }, icon("close"))))));
    }
    out.push(sec("Moods"), moodChips(), sec("Browse all"), genreGrid(GENRES));
    if (apiKey()) out.push(h("a", { class: "pill-btn", href: "#/trending", style: { marginTop: "18px" } }, icon("trending"), "Trending now"));
    return out;
  }
  store.searches = [q, ...store.searches.filter(s => s.toLowerCase() !== q.toLowerCase())].slice(0, 12); save();
  const chips = h("div", { class: "chips" }, Object.entries(SEARCH_KINDS).map(([k, label]) => h("a", { class: "chip" + (k === searchKind ? " on" : ""), href: searchHref(q, k), style: { display: "inline-flex", alignItems: "center", textDecoration: "none" } }, label)));
  const head = [...out, isDesktop() ? h("h1", { class: "page-title" }, `“${q}”`) : null, chips];
  if (!store.cache[`s:${searchKind}:${q.trim().toLowerCase()}`]) paint(head, h("div", { style: { marginTop: "16px" } }, Array.from({ length: 7 }, () => h("div", { class: "skeleton" }))));
  let items;
  try { items = await search(searchKind, q); } catch (e) { if (token !== routeToken) return null; return [...head, emptyBox("info", "Search didn't work", apiMessage(e))]; }
  if (token !== routeToken) return null;
  if (!items.length) return [...head, emptyBox("search", "Nothing found", "Try another spelling or a different search.")];
  if (searchKind === "artists") return [...head, h("div", { class: "cards", style: { marginTop: "16px" } }, items.map(a => card(a.name, "Artist", a.thumb, () => { location.hash = "#/artist/" + a.ch; }, { round: true, icon: "person" })))];
  if (searchKind === "playlists") return [...head, h("div", { class: "cards", style: { marginTop: "16px" } }, items.map(p => card(p.name, p.by, p.thumb, () => { location.hash = "#/list/" + p.pid; })))];
  return [...head, playBar(items, `Search: ${q}`), trackRows(items, `Search: ${q}`)];
}

function viewLibrary(tab) {
  setTitle("Library");
  tab = ["playlists", "songs", "artists", "history"].includes(tab) ? tab : "playlists";
  const chips = h("div", { class: "chips" }, [["playlists", "Playlists"], ["songs", "Songs"], ["artists", "Artists"], ["history", "History"]].map(([k, label]) => h("a", { class: "chip" + (k === tab ? " on" : ""), href: "#/library/" + k, style: { display: "inline-flex", alignItems: "center", textDecoration: "none" } }, label)));
  const out = [isDesktop() ? h("h1", { class: "page-title" }, "Library") : null, chips];
  if (tab === "playlists") {
    out.push(h("div", { class: "bar" },
      h("button", { class: "pill-btn primary", onclick: newPlaylist }, icon("add"), "New playlist"),
      h("button", { class: "pill-btn", onclick: importDialog }, icon("link"), "Import from YouTube")));
    const cards = [card("Liked songs", songs(store.favorites.length), collage(store.favorites), () => { location.hash = "#/liked"; }, { icon: "heartFill" }),
      card("Merit Recap", "Your listening, Merit style", null, () => { location.hash = "#/recap"; }, { icon: "sparkle" }),
      ...store.playlists.map(p => card(p.name, (p.source ? "From YouTube · " : "") + songs(p.tracks.length), collage(p.tracks), () => { location.hash = "#/playlist/" + p.id; }))];
    out.push(h("div", { class: "cards" }, cards));
  } else if (tab === "songs") {
    const all = uniqueById([...store.favorites, ...store.playlists.flatMap(p => p.tracks)]);
    if (!all.length) out.push(emptyBox("note", "No songs yet", "Songs you like or add to playlists show up here."));
    else out.push(playBar(all, "Your songs"), trackRows(all, "Your songs"));
  } else if (tab === "artists") {
    const counts = new Map();
    for (const t of [...store.favorites, ...store.recent, ...store.playlists.flatMap(p => p.tracks)]) {
      if (!t.artist) continue;
      const k = t.ch || t.artist;
      const e = counts.get(k) || { ch: t.ch, name: t.artist, thumb: t.thumb, n: 0 };
      e.n++; counts.set(k, e);
    }
    const followed = store.following.map(a => card(a.name, "Following", a.thumb, () => { location.hash = "#/artist/" + a.ch; }, { round: true, icon: "person" }));
    const derived = [...counts.values()].filter(a => !isFollowing(a.ch)).sort((a, b) => b.n - a.n).slice(0, 40)
      .map(a => card(a.name, songs(a.n), a.thumb, () => { location.hash = a.ch ? "#/artist/" + a.ch : searchHref(a.name, "artists"); }, { round: true, icon: "person" }));
    if (!followed.length && !derived.length) out.push(emptyBox("person", "No artists yet", "Artists you follow or listen to show up here."));
    else out.push(h("div", { class: "cards" }, followed, derived));
  } else {
    return viewHistory(true).then(v => [...out, ...v]);
  }
  out.push(pageLegal());
  return out;
}
async function newPlaylist() {
  const name = await ask("New playlist", "Give your playlist a name.", "My playlist");
  if (!name) return;
  const p = { id: uid(), name, tracks: [], at: Date.now() };
  store.playlists.unshift(p); save();
  location.hash = "#/playlist/" + p.id;
}
async function importDialog() {
  const link = await ask("Import from YouTube", "Paste a link to a public or unlisted YouTube or YouTube Music playlist.", "");
  if (!link) return;
  const id = playlistIdFrom(link);
  if (!id) { toast(apiMessage(new ApiError("badlink"))); return; }
  location.hash = "#/list/" + id;
}
function viewLiked() {
  setTitle("Liked songs");
  const list = store.favorites;
  const out = [h("a", { class: "icon-btn back", href: "#/library", "aria-label": "Back" }, icon("back")),
    h("div", { class: "hero" }, h("div", { class: "cover" }, collage(list) || h("div", { class: "ph" }, icon("heartFill"))), h("div", null, h("h1", null, "Liked songs"), h("div", { class: "sub" }, songs(list.length))))];
  if (!list.length) return out.concat(emptyBox("heart", "No liked songs yet", "Tap the heart on any song to keep it here."));
  return out.concat(playBar(list, "Liked songs"), trackRows(list, "Liked songs", { onremove: t => toggleFav(t), removeLabel: "Remove from Liked songs" }));
}
async function viewHistory(embedded) {
  if (!embedded) setTitle("Listening history");
  const list = store.recent;
  const out = embedded ? [] : [h("h1", { class: "page-title" }, "Listening history"), h("p", { class: "lead" }, "Songs you played for at least 30 seconds, newest first.")];
  if (!list.length) return out.concat(emptyBox("history", "Nothing here yet", "Songs you listen to show up here."));
  return out.concat(h("div", { class: "bar" },
    h("button", { class: "pill-btn primary", onclick: () => playList(list, 0, { source: "Listening history" }) }, icon("play"), "Play"),
    h("button", { class: "pill-btn", onclick: () => { if (confirm("Clear your listening history? Merit Recap keeps its totals.")) { store.recent = []; save(); route(); } } }, icon("trash"), "Clear history")),
    trackRows(list, "Listening history", { onremove: t => { store.recent = store.recent.filter(x => x.id !== t.id); save(); route(true); }, removeLabel: "Remove from history" }));
}
function viewPlaylist(id) {
  const p = store.playlists.find(x => x.id === id);
  if (!p) return [emptyBox("library", "Playlist not found", "It may have been deleted.", h("div", { class: "bar", style: { justifyContent: "center" } }, h("a", { class: "pill-btn", href: "#/library" }, "Library")))];
  setTitle(p.name);
  const out = [h("a", { class: "icon-btn back", href: "#/library", "aria-label": "Back" }, icon("back")),
    h("div", { class: "hero" }, h("div", { class: "cover" }, collage(p.tracks) || h("div", { class: "ph" }, icon("library"))), h("div", null, h("h1", null, p.name), h("div", { class: "sub" }, (p.source ? "From YouTube · " : "Your playlist · ") + songs(p.tracks.length))))];
  const bar = p.tracks.length ? playBar(p.tracks, p.name) : h("div", { class: "bar" });
  const more = h("button", { class: "icon-btn", "aria-label": "Playlist options", onclick: e => openMenu(e.currentTarget, [
    { icon: "queue", label: "Add all to queue", action: () => enqueue(p.tracks, `Added ${songs(p.tracks.length)} to the queue`) },
    { icon: "edit", label: "Rename", action: async () => { const n = await ask("Rename playlist", "Choose a new name.", p.name); if (n) { p.name = n; save(); route(true); } } },
    p.source ? { icon: "download", label: "Refresh from YouTube", action: async () => { delete store.cache[`pl:${p.source}`]; try { const d = await ytPlaylist(p.source); p.tracks = d.tracks; save(); route(true); toast("Updated"); } catch (e) { toast(apiMessage(e)); } } } : null,
    "-",
    { icon: "trash", label: "Delete playlist", action: () => { if (confirm(`Delete “${p.name}”? This can't be undone.`)) { store.playlists = store.playlists.filter(x => x !== p); save(); location.hash = "#/library"; } } },
  ].filter(Boolean)) }, icon("more"));
  bar.append(more);
  out.push(bar);
  if (!p.tracks.length) return out.concat(emptyBox("add", "This playlist is empty", "Use ⋮ on any song, then Add to playlist."));
  return out.concat(trackRows(p.tracks, p.name, { onremove: (t, i) => { p.tracks.splice(i, 1); save(); route(true); }, removeLabel: "Remove from playlist" }));
}
async function viewYtList(pid, token) {
  setTitle("Playlist");
  view.replaceChildren(h("div", { style: { marginTop: "20px" } }, Array.from({ length: 8 }, () => h("div", { class: "skeleton" }))));
  let d;
  try { d = await ytPlaylist(pid); } catch (e) { if (token !== routeToken) return null; return [emptyBox("info", "Couldn't open this playlist", apiMessage(e))]; }
  if (token !== routeToken) return null;
  setTitle(d.name);
  const saved = store.playlists.find(p => p.source === pid);
  const out = [h("button", { class: "icon-btn back", "aria-label": "Back", onclick: () => history.back() }, icon("back")),
    h("div", { class: "hero" }, h("div", { class: "cover" }, d.thumb ? h("img", { src: d.thumb, alt: "" }) : collage(d.tracks)), h("div", null, h("h1", null, d.name), h("div", { class: "sub" }, [d.by, songs(d.tracks.length)].filter(Boolean).join(" · "))))];
  const bar = d.tracks.length ? playBar(d.tracks, d.name) : h("div", { class: "bar" });
  bar.append(saved
    ? h("a", { class: "pill-btn", href: "#/playlist/" + saved.id }, icon("check"), "In your library")
    : h("button", { class: "pill-btn", onclick: () => { const p = { id: uid(), name: d.name, tracks: d.tracks.map(t => ({ ...t })), source: pid, at: Date.now() }; store.playlists.unshift(p); save(); toast(`Saved ${d.name}`); route(true); } }, icon("playlistAdd"), "Save to library"));
  out.push(bar);
  if (!d.tracks.length) return out.concat(emptyBox("note", "No playable songs", "This playlist is empty or its songs are private."));
  return out.concat(trackRows(d.tracks, d.name));
}
async function viewArtist(ch, token) {
  setTitle("Artist");
  view.replaceChildren(h("div", { style: { marginTop: "20px" } }, Array.from({ length: 8 }, () => h("div", { class: "skeleton" }))));
  let a;
  try { a = await artistData(ch); } catch (e) { if (token !== routeToken) return null; return [emptyBox("info", "Couldn't open this artist", apiMessage(e))]; }
  if (token !== routeToken) return null;
  setTitle(a.name);
  const follow = isFollowing(ch);
  const out = [];
  if (a.banner) out.push(h("div", { class: "banner", style: { backgroundImage: `url("${a.banner}=w1600")` } }));
  out.push(h("button", { class: "icon-btn back", "aria-label": "Back", onclick: () => history.back() }, icon("back")),
    h("div", { class: "hero" }, h("div", { class: "cover round" }, a.thumb ? h("img", { src: a.thumb, alt: "" }) : h("div", { class: "ph" }, icon("person"))),
      h("div", null, h("h1", null, a.name), h("div", { class: "sub" }, a.subs != null ? `${new Intl.NumberFormat(undefined, { notation: "compact" }).format(a.subs)} subscribers` : "Artist"))));
  const bar = a.tracks.length ? playBar(a.tracks, a.name) : h("div", { class: "bar" });
  bar.append(h("button", { class: "pill-btn", onclick: () => toggleFollow(a) }, icon(follow ? "check" : "add"), follow ? "Following" : "Follow"));
  out.push(bar);
  if (a.tracks.length) out.push(sec("Songs"), trackRows(a.tracks.slice(0, 30), a.name));
  if (a.lists.length) out.push(sec("Playlists"), h("div", { class: "carousel" }, a.lists.map(p => card(p.name, p.by, p.thumb, () => { location.hash = "#/list/" + p.pid; }))));
  if (!a.tracks.length && !a.lists.length) out.push(emptyBox("note", "Nothing to play here yet", "This channel has no songs that can play outside YouTube."));
  return out;
}
async function viewSong(id, token) {
  view.replaceChildren(h("div", { class: "skeleton", style: { marginTop: "20px" } }));
  try {
    const t = await videoById(id);
    if (token !== routeToken) return null;
    playList([t], 0, { source: "Shared song" });
    location.replace("#/home");
    return null;
  } catch (e) { return [emptyBox("info", "Couldn't open this song", apiMessage(e))]; }
}

/* Merit Recap */
function recapData() {
  const st = store.stats;
  const entries = Object.entries(st.tracks).map(([id, r]) => ({ id, ...r }));
  const totalSec = entries.reduce((s, r) => s + r.sec, 0);
  const top = entries.filter(r => r.n > 0).sort((a, b) => b.n - a.n || b.sec - a.sec);
  const artists = new Map();
  for (const r of entries) {
    if (!r.a) continue;
    const e = artists.get(r.a) || { name: r.a, sec: 0, n: 0, th: r.th, ch: r.ch };
    e.sec += r.sec; e.n += r.n; artists.set(r.a, e);
  }
  const topArtists = [...artists.values()].sort((a, b) => b.sec - a.sec);
  const hours = st.hours || [];
  const peak = hours.reduce((best, v, i) => v > hours[best] ? i : best, 0);
  const days = Object.keys(st.days || {}).length;
  return { totalMin: Math.round(totalSec / 60), top, topArtists, hours, peak, days, plays: top.reduce((s, r) => s + r.n, 0) };
}
function listenerType(peak) { return peak < 5 ? ["Night owl", "Your music comes alive after midnight."] : peak < 12 ? ["Early riser", "You start the day with a soundtrack."] : peak < 17 ? ["Daytime groover", "Afternoons are when you press play the most."] : peak < 21 ? ["Golden hour listener", "Evenings sound better with you."] : ["Late-night listener", "Your best listening happens after dark."]; }
let recapTimer = 0;
function viewRecap() {
  setTitle("Merit Recap");
  const d = recapData();
  const year = new Date().getFullYear();
  const [c1, c2] = themeColors();
  if (d.plays < 3) {
    return [h("h1", { class: "page-title" }, h("span", { class: "grad" }, `Your ${year} Merit Recap`)), h("p", { class: "lead" }, "Your year in music, Merit style."),
      emptyBox("sparkle", "Your Recap is warming up", "Play a few more songs for at least 30 seconds each. Merit Web counts your listening in this browser and builds your Recap from it.")];
  }
  const typ = listenerType(d.peak);
  const top = d.top[0], ta = d.topArtists[0];
  const art = t => t && t.th ? h("img", { class: "art", src: t.th, alt: "" }) : null;
  const slides = [
    { bg: [c1, c2], body: () => [h("div", { class: "k" }, `Your ${year} Merit Recap`), h("h2", null, "You pressed play."), h("p", null, `From ${new Date(store.stats.since).toLocaleDateString(undefined, { month: "long", day: "numeric" })} on, in this browser. Tap to see your year in music.`)] },
    { bg: ["#0EA5E9", c1], body: () => [h("div", { class: "k" }, "Time well spent"), h("div", { class: "big" }, nf.format(d.totalMin)), h("h2", null, "minutes listened"), h("p", null, `Across ${plural(d.days, "day", "days")} and ${plural(d.plays, "play", "plays")}.`)] },
    { bg: [c2, "#7C3AED"], body: () => [h("div", { class: "k" }, "Your top song"), art(top), h("h2", null, top.t), h("p", null, `${top.a} · played ${plural(top.n, "time", "times")}`)] },
    { bg: ["#DB2777", c1], body: () => [h("div", { class: "k" }, "Your top songs"), h("ol", null, d.top.slice(0, 5).map((r, i) => h("li", null, h("em", null, String(i + 1)), h("img", { src: r.th, alt: "" }), h("div", null, r.t, h("span", null, r.a)))))] },
    ta ? { bg: [c1, "#F59E0B"], body: () => [h("div", { class: "k" }, "Your top artist"), ta.th ? h("img", { class: "art", src: ta.th, alt: "", style: { borderRadius: "50%" } }) : null, h("h2", null, ta.name), h("p", null, `${nf.format(Math.round(ta.sec / 60))} minutes together this year.`)] } : null,
    d.topArtists.length > 1 ? { bg: ["#16A34A", c2], body: () => [h("div", { class: "k" }, "Your artist mix"), h("ol", null, d.topArtists.slice(0, 5).map((a, i) => h("li", null, h("em", null, String(i + 1)), h("div", null, a.name, h("span", null, `${nf.format(Math.round(a.sec / 60))} min`)))))] } : null,
    { bg: ["#4338CA", c2], body: () => [h("div", { class: "k" }, "When you listen"), h("h2", null, typ[0]), h("p", null, typ[1]), h("div", { class: "recap-hours" }, d.hours.map((v, i) => h("i", { class: i === d.peak ? "peak" : "", style: { height: `${Math.max(2, v / (Math.max(...d.hours) || 1) * 100)}%` } })))] },
    { bg: [c1, c2], body: () => [h("div", { class: "k" }, "Your year in music"), h("div", { class: "recap-card" },
      h("div", { class: "big", style: { fontSize: "56px" } }, nf.format(d.totalMin)), h("p", null, "minutes listened"),
      h("p", { style: { marginTop: "14px" } }, h("b", null, "Top song: "), `${top.t} · ${top.a}`),
      ta ? h("p", null, h("b", null, "Top artist: "), ta.name) : null,
      h("p", null, h("b", null, "Listener type: "), typ[0])),
      h("div", { class: "recap-actions" },
        h("button", { class: "pill-btn", onclick: () => playList(d.top.slice(0, 30).map(r => ({ id: r.id, title: r.t, artist: r.a, thumb: r.th, ch: r.ch, dur: null, at: r.last })), 0, { source: "Your Recap soundtrack" }) }, icon("play"), "Play your soundtrack"),
        h("button", { class: "pill-btn ghost", onclick: () => shareRecap(d, typ[0]) }, icon("share"), "Share"))] },
  ].filter(Boolean);
  let i = 0;
  const bars = h("div", { class: "recap-bars" }, slides.map(() => h("i", null, h("b"))));
  const slideEl = h("div", { class: "recap-slide" });
  const shell = h("div", { class: "recap" }, bars, h("div", { class: "recap-top" }, h("img", { src: "/assets/icon.png", alt: "" }), h("b", null, "Merit Recap"), h("a", { class: "icon-btn", href: "#/home", "aria-label": "Close Recap" }, icon("close"))), slideEl);
  const show = k => {
    clearTimeout(recapTimer);
    i = Math.max(0, Math.min(slides.length - 1, k));
    const s = slides[i];
    shell.style.background = `radial-gradient(90% 70% at 15% 10%, ${s.bg[0]}, transparent 70%), radial-gradient(90% 70% at 90% 95%, ${s.bg[1]}, transparent 70%), #12102A`;
    Array.from(bars.children).forEach((b, k2) => { b.className = k2 < i ? "done" : k2 === i ? "now" : ""; const fill = b.firstChild; fill.style.animation = "none"; void fill.offsetWidth; fill.style.animation = ""; });
    slideEl.replaceChildren(h("button", { class: "tap l", "aria-label": "Previous", onclick: () => show(i - 1) }), h("button", { class: "tap r", "aria-label": "Next", onclick: () => show(i + 1) }), ...s.body().filter(Boolean));
    if (i < slides.length - 1) recapTimer = setTimeout(() => { if (currentView === "recap") show(i + 1); }, 7000);
  };
  show(0);
  return [shell];
}
async function shareRecap(d, type) {
  const top = d.top[0], ta = d.topArtists[0];
  const text = `My Merit Recap: ${nf.format(d.totalMin)} minutes listened. Top song: ${top.t} by ${top.a}.${ta ? ` Top artist: ${ta.name}.` : ""} I'm a ${type}. 🎧 ${location.origin}`;
  try {
    if (navigator.share) await navigator.share({ title: "My Merit Recap", text });
    else { await navigator.clipboard.writeText(text); toast("Recap copied. Paste it anywhere."); }
  } catch (e) { if (e && e.name !== "AbortError") toast("Couldn't share your Recap"); }
}

/* Settings */
function viewSettings() {
  setTitle("Settings");
  const seg = (options, value, onpick) => h("div", { class: "seg" }, options.map(([k, label]) => h("button", { class: k === value ? "on" : "", onclick: () => onpick(k) }, label)));
  const setS = (k, v) => { S[k] = v; save(); applyTheme(); applyPlayerLook(); route(true); };
  const rowEl = (ic, title, desc, ...right) => h("div", { class: "set-row" }, h("div", { class: "ic" }, icon(ic)), h("div", { class: "tx" }, h("b", null, title), desc ? h("span", null, desc) : null), ...right);
  const colRow = (ic, title, desc, control) => h("div", { class: "set-row col" }, h("div", { style: { display: "flex", gap: "14px", alignItems: "center" } }, h("div", { class: "ic" }, icon(ic)), h("div", { class: "tx" }, h("b", null, title), desc ? h("span", null, desc) : null)), control);
  const swatches = h("div", { class: "swatches" }, [...Object.entries(THEMES).map(([k, [name, a, b]]) => h("button", { class: "swatch" + (S.theme === k ? " on" : ""), style: { background: `linear-gradient(135deg, ${a}, ${b})` }, "aria-label": name, onclick: () => setS("theme", k) }, h("small", null, name))),
    h("button", { class: "swatch" + (S.theme === "custom" ? " on" : ""), style: { background: `conic-gradient(from 0deg, #f43f5e, #f59e0b, #22c55e, #06b6d4, #8b5cf6, #f43f5e)` }, "aria-label": "Custom", onclick: () => setS("theme", "custom") }, h("small", null, "Custom"))]);
  const colorInputs = S.theme === "custom" ? h("div", { class: "color-in" },
    h("input", { type: "color", value: S.c1, "aria-label": "Main color", onchange: e => setS("c1", e.target.value) }), h("span", null, "Main"),
    h("input", { type: "color", value: S.c2, "aria-label": "Glow color", onchange: e => setS("c2", e.target.value) }), h("span", null, "Glow")) : null;
  const dim = h("input", { type: "range", class: "range", min: "0", max: "0.8", step: "0.05", value: String(S.dim), "aria-label": "Background dim", oninput: e => { S.dim = +e.target.value; paintRange(e.target); const d = document.querySelector(".bg .dim"); if (d) d.style.opacity = String(S.dim); save(); } });
  paintRange(dim);
  const fileIn = h("input", { type: "file", accept: "image/*", hidden: true, onchange: e => { const f = e.target.files[0]; if (f) setPhoto(f); } });
  const keyIn = h("input", { type: "text", value: store.key || "", placeholder: "Paste a YouTube Data API key (optional)", autocomplete: "off", spellcheck: "false" });
  const restoreIn = h("input", { type: "file", accept: "application/json,.json", hidden: true, onchange: e => { const f = e.target.files[0]; if (f) restoreBackup(f); } });
  return [
    h("h1", { class: "page-title" }, "Settings"),
    h("div", { class: "set-sec" }, h("h3", null, "Appearance"), h("div", { class: "set-card" },
      colRow("palette", "Theme", "Merit's colors, or pick your own.", h("div", null, swatches, colorInputs)),
      colRow("image", "Background", "Live backgrounds move behind everything.", h("div", null,
        seg([["aurora", "Aurora flow"], ["glow", "Glow"], ["stars", "Starfield"], ["waves", "Waves"], ["photo", "Photo"]], S.bg, k => { if (k === "photo") { let has = false; try { has = !!localStorage.getItem(PHOTO_KEY); } catch { has = false; } if (!has) { fileIn.click(); return; } } setS("bg", k); }),
        S.bg === "photo" ? h("div", { class: "bar" }, h("button", { class: "pill-btn small", onclick: () => fileIn.click() }, icon("upload"), "Choose another photo"), h("button", { class: "pill-btn small", onclick: () => { try { localStorage.removeItem(PHOTO_KEY); } catch { /* none */ } setS("bg", "aurora"); } }, icon("trash"), "Remove photo")) : null,
        fileIn)),
      colRow("info", "Background dim", "Darken the background so text stays easy to read.", dim),
      colRow("expand", "Player look", "How the video sits in the full player.", seg([["spotlight", "Spotlight"], ["card", "Card"], ["vinyl", "Vinyl"]], S.look, k => setS("look", k))),
      colRow("palette", "Player background", null, seg([["gradient", "Animated gradient"], ["blur", "Blurred artwork"], ["solid", "Solid"]], S.playerBg, k => setS("playerBg", k))),
      colRow("bars", "Seek bar", null, seg([["wavy", "Wavy"], ["plain", "Plain"]], S.seek, k => setS("seek", k))))),
    h("div", { class: "set-sec" }, h("h3", null, "Your data"), h("div", { class: "set-card" },
      rowEl("download", "Back up", "Save your likes, playlists, history and settings to a file.", h("button", { class: "pill-btn small", onclick: backup }, "Back up")),
      rowEl("upload", "Restore", "Load a backup file. It replaces what's saved here.", h("button", { class: "pill-btn small", onclick: () => restoreIn.click() }, "Restore"), restoreIn),
      rowEl("trash", "Clear Merit Web data", "Removes everything Merit Web saved in this browser.", h("button", { class: "pill-btn small danger", onclick: () => { if (confirm("Clear your likes, playlists, history, Recap and settings from this browser?")) { try { localStorage.removeItem(STORE_KEY); localStorage.removeItem(PHOTO_KEY); } catch { /* nothing saved */ } clearTimeout(saveTimer); location.hash = "#/home"; location.reload(); } } }, "Clear")))),
    h("div", { class: "set-sec" }, h("h3", null, "YouTube"), h("div", { class: "set-card" },
      colRow("key", "Your own YouTube key", "Searches share one free daily limit. A free key from Google Cloud gives you your own. It stays in this browser.", h("div", { style: { display: "flex", gap: "10px" } }, keyIn, h("button", { class: "pill-btn small primary", onclick: () => { store.key = keyIn.value.trim(); save(); toast("Saved"); } }, "Save"))),
      rowEl("trending", "Trending region", REGION_NAME ? `${REGION_NAME}, from your browser's language settings` : "Worldwide"))),
    h("div", { class: "set-sec" }, h("h3", null, "About"), h("div", { class: "set-card" },
      rowEl("sparkle", "Merit Web", "Made by Yossi. Built on Metrolist."),
      rowEl("download", "Get the Merit app", "Downloads, background play, Merit EQ and more.", h("a", { class: "pill-btn small", href: "/#download" }, "Get it")))),
    h("p", { class: "legal page-legal", style: { display: "block" } }, "Songs play in YouTube's official player. Merit Web uses YouTube API Services: by using it you agree to the ", h("a", { href: "https://www.youtube.com/t/terms", target: "_blank", rel: "noopener" }, "YouTube Terms of Service"), " (see the ", h("a", { href: "https://policies.google.com/privacy", target: "_blank", rel: "noopener" }, "Google Privacy Policy"), "). Lyrics from LRCLIB. Not affiliated with YouTube or Google."),
  ];
}
function setPhoto(file) {
  const img = new Image();
  img.onload = () => {
    const scale = Math.min(1, 1600 / Math.max(img.width, img.height));
    const c = document.createElement("canvas"); c.width = Math.round(img.width * scale); c.height = Math.round(img.height * scale);
    c.getContext("2d").drawImage(img, 0, 0, c.width, c.height);
    try { localStorage.setItem(PHOTO_KEY, c.toDataURL("image/jpeg", .82)); S.bg = "photo"; save(); applyTheme(); route(true); toast("Background set"); }
    catch { toast("That photo is too big to save here. Try a smaller one."); }
    URL.revokeObjectURL(img.src);
  };
  img.onerror = () => toast("Couldn't open that image");
  img.src = URL.createObjectURL(file);
}
function backup() {
  const data = { app: "merit-web", version: 1, at: new Date().toISOString(), favorites: store.favorites, playlists: store.playlists, recent: store.recent, following: store.following, searches: store.searches, stats: store.stats, settings: store.settings };
  const a = h("a", { href: URL.createObjectURL(new Blob([JSON.stringify(data)], { type: "application/json" })), download: `merit-web-backup-${new Date().toISOString().slice(0, 10)}.json` });
  document.body.append(a); a.click(); a.remove();
  toast("Backup saved");
}
function restoreBackup(file) {
  file.text().then(txt => {
    const d = JSON.parse(txt);
    if (d.app !== "merit-web") throw new Error("not a backup");
    for (const k of ["favorites", "playlists", "recent", "following", "searches"]) if (Array.isArray(d[k])) store[k] = d[k];
    if (d.stats && d.stats.tracks) store.stats = d.stats;
    if (d.settings) Object.assign(S, d.settings);
    save(); applyTheme(); applyPlayerLook(); route(); toast("Backup restored");
  }).catch(() => toast("That file isn't a Merit Web backup"));
}
function openAccount() {
  sheet(h("div", null,
    h("div", { class: "sheet-grip" }),
    h("div", { class: "acct-head" }, h("div", { class: "av" }, "M"), h("div", null, h("b", null, "Merit Web"), h("span", null, "Your library is saved in this browser"))),
    h("button", { class: "recap-promo", onclick: () => { closeSheet(); location.hash = "#/recap"; } }, h("small", null, "New"), h("b", null, "Merit Recap"), h("span", null, "Your year in music, Merit style")),
    h("div", { class: "sheet-list" },
      h("button", { onclick: () => { closeSheet(); location.hash = "#/liked"; } }, icon("heartFill"), "Liked songs"),
      h("button", { onclick: () => { closeSheet(); location.hash = "#/history"; } }, icon("history"), "Listening history"),
      h("button", { onclick: () => { closeSheet(); location.hash = "#/settings"; } }, icon("settings"), "Settings"),
      h("button", { onclick: () => { closeSheet(); backup(); } }, icon("download"), "Back up my library"),
      h("a", { href: "/#download" }, icon("open"), "Get the Merit app"))));
}
$("acctBtn").addEventListener("click", openAccount);
function pageLegal() { return h("p", { class: "legal page-legal" }, "Songs play in YouTube's official player. By using Merit Web you agree to the ", h("a", { href: "https://www.youtube.com/t/terms", target: "_blank", rel: "noopener" }, "YouTube Terms of Service"), "; see the ", h("a", { href: "https://policies.google.com/privacy", target: "_blank", rel: "noopener" }, "Google Privacy Policy"), ". Lyrics from LRCLIB. Your library stays in this browser. Not affiliated with YouTube or Google."); }

/* =========================================================================
   Routing
   ========================================================================= */
function setTitle(text, gradient) {
  const el = $("topTitle");
  el.replaceChildren(gradient ? h("span", { class: "grad" }, text) : text);
}
async function route(keep = false) {
  const token = ++routeToken;
  const parts = (location.hash.replace(/^#\/?/, "") || "home").split("/");
  const name = parts[0];
  const arg = s => { try { return decodeURIComponent(s || ""); } catch { return s || ""; } };
  const tab = { home: "home", search: "search", trending: "search", library: "library", liked: "library", history: "library", playlist: "library", list: "library", recap: "recap", settings: "settings" }[name] || (name === "artist" ? "search" : "home");
  const prevView = currentView;
  currentView = name;
  if (prevView === "recap" && name !== "recap") clearTimeout(recapTimer);
  document.body.classList.toggle("on-recap", name === "recap");
  $$("[data-tab]").forEach(a => { a.classList.toggle("active", a.dataset.tab === tab); a.toggleAttribute("aria-current", a.dataset.tab === tab); });
  const scroller = isDesktop() ? view : document.scrollingElement;
  const scroll = keep ? scroller.scrollTop : 0;
  if (keep && (name === "recap" || name === "song")) return;
  let content;
  if (name === "search") {
    const kind = parts.length >= 3 ? parts[1] : "songs";
    const q = parts.length >= 3 ? arg(parts.slice(2).join("/")) : "";
    if (keep && q && !store.cache[`s:${SEARCH_KINDS[kind] ? kind : "songs"}:${q.trim().toLowerCase()}`]) return;
    content = await viewSearch(kind, q, token);
  }
  else if (name === "trending") { if (keep && !store.cache[`trending:${REGION}`]) return; content = await viewTrending(token); }
  else if (name === "library") content = await viewLibrary(parts[1]);
  else if (name === "liked") content = viewLiked();
  else if (name === "history") content = await viewHistory(false);
  else if (name === "playlist") content = viewPlaylist(parts[1]);
  else if (name === "list") { if (keep && !store.cache[`pl:${parts[1]}`]) return; content = await viewYtList(parts[1], token); }
  else if (name === "artist") { if (keep && !store.cache[`ar:${parts[1]}`]) return; content = await viewArtist(parts[1], token); }
  else if (name === "recap") content = viewRecap();
  else if (name === "settings") content = viewSettings();
  else if (name === "song") content = await viewSong(parts[1], token);
  else content = await viewHome(token);
  if (content == null || token !== routeToken) return;
  paint(content);
  scroller.scrollTop = scroll;
  renderControls();
}
addEventListener("hashchange", () => { closeMenu(); if (fpOpen) closeFull(); route(); });
$("searchForm").addEventListener("submit", e => {
  e.preventDefault();
  const q = $("q").value.trim();
  if (q) { location.hash = searchHref(q, currentView === "search" ? searchKind : "songs"); $("q").blur(); }
});

/* =========================================================================
   Start
   ========================================================================= */
applyTheme();
applyPlayerLook();
renderNow();
route();
setTimeout(refreshStored, 3000);
})();
