# Deploy ke Vercel (`vercel.app`)

Proyek utama di workspace ini adalah **Aplikasi Android (Kotlin + Jetpack Compose)** yang menghasilkan file `.apk` / `.aab` (bukan situs web), sehingga tidak dapat dijalankan langsung oleh Vercel.

Agar aplikasi tetap bisa di-online-kan di **vercel.app**, folder **`web-vercel/`** sudah disiapkan lengkap dengan konfigurasi Vercel (`vercel.json`, `package.json`, dan `index.html`).

## Cara Deploy ke Vercel

### Opsi 1: Lewat Vercel Dashboard (GitHub)
1. Push proyek ini ke repository GitHub Anda.
2. Buka [vercel.com/new](https://vercel.com/new) dan pilih repository tersebut.
3. Pada bagian **Root Directory**, klik **Edit** lalu pilih folder **`web-vercel`**.
4. Biarkan **Framework Preset** sebagai `Other`, lalu klik **Deploy**.

### Opsi 2: Lewat Vercel CLI
Jalankan perintah berikut dari root workspace:
```bash
npx vercel web-vercel --prod
```

## Sinkronisasi ke Google Sheets (Opsional)
Karena `google.script.run` hanya berjalan di domain `script.google.com`, versi web di Vercel menyimpan data secara otomatis di browser (`localStorage`), dan menyediakan tombol **Endpoint Sheets** di kanan atas jika Anda ingin menghubungkannya ke URL Web App Google Apps Script (`doGet` / `doPost`).
