# Deploy ke Vercel (`vercel.app`)

Konfigurasi Vercel sudah disiapkan di **root proyek** (`/vercel.json` dan `/.vercelignore`) maupun di dalam folder **`web-vercel/`**, sehingga bisa langsung di-deploy tanpa pengaturan rumit.

## Cara Deploy ke `vercel.app`

### Opsi 1: Lewat Vercel Dashboard (GitHub) — Paling Mudah
1. Push proyek ini ke repository GitHub Anda.
2. Buka [vercel.com/new](https://vercel.com/new) dan klik **Import** pada repository tersebut.
3. Langsung klik **Deploy** (konfigurasi di `/vercel.json` otomatis mengarahkan ke folder `web-vercel`).
   - *Opsional:* Jika ingin lebih spesifik, Anda juga bisa mengubah **Root Directory** menjadi `web-vercel`.

### Opsi 2: Lewat Vercel CLI (Dari Terminal Komputer Anda)
1. Masuk ke folder proyek di terminal komputer Anda.
2. Jalankan salah satu perintah berikut:
   ```bash
   npx vercel --prod
   ```
   atau langsung ke folder `web-vercel`:
   ```bash
   npx vercel web-vercel --prod
   ```
3. Login ke akun Vercel saat diminta, lalu tunggu hingga URL `https://<nama-proyek>.vercel.app` muncul.

## Sinkronisasi ke Google Sheets (Opsional)
Secara default, data tersimpan otomatis di browser (`localStorage`). Jika Anda sudah memiliki Web App Google Apps Script (`doGet` / `doPost`), klik tombol **Endpoint Sheets** di kanan atas aplikasi web untuk menghubungkannya.
