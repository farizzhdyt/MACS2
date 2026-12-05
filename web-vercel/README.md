# Monitoring Commissioning Under SIS — Versi Web & Komputer

Aplikasi ini sekarang mendukung **Web Browser**, **Instalasi Aplikasi Komputer (Desktop PWA)**, dan **Hosting Online di Vercel**.

## 1. Menjalankan Langsung di Komputer (Tanpa Upload ke Mana Pun)
- **Cara Paling Cepat:** Unduh proyek (**Export ZIP**), ekstrak, lalu klik dua kali file `index.html` (atau `web-vercel/index.html`) di Windows Explorer / Finder. Aplikasi langsung terbuka di browser dan data tersimpan di komputer.
- **Cara Local Server / PWA:** Jalankan `npm start` di folder proyek (butuh Node.js), lalu buka alamat yang muncul di Chrome/Edge.
- **Memasang jadi Aplikasi Desktop:** Saat membuka lewat `npm start` atau dari URL `vercel.app` di Chrome/Edge, klik tombol **Install App** (atau ikon Install di address bar) agar aplikasi terpasang sebagai jendela aplikasi mandiri di komputer Anda dan tetap bisa dibuka offline.

## 2. Deploy Online ke Vercel (`vercel.app`)
1. **Push ke GitHub**, buka [vercel.com/new](https://vercel.com/new), pilih repository ini, lalu klik **Deploy**.
2. Atau jalankan `npx vercel --prod` dari folder proyek di terminal komputer Anda.

## 3. Backup Data & Sinkronisasi Google Sheets
- Gunakan tombol **Backup** dan **Restore** di header untuk menyimpan/memulihkan seluruh data unit ke file `.json`.
- Gunakan tombol **Endpoint Sheets** jika ingin menghubungkan ke Web App Google Apps Script (`doGet` / `doPost`).
