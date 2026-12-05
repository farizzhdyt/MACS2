# Monitoring Commissioning Under SIS — Panduan Online Tanpa Vercel

Aplikasi web ini (`dist/`) sudah siap dihosting online di luar `vercel.app` dengan 3 pilihan gratis:

## Opsi 1: GitHub Pages (Otomatis dari AI Studio)
1. Klik **Push to GitHub** di AI Studio.
2. Buka repository GitHub Anda > **Settings** > **Pages**.
3. Di bagian **Build and deployment > Source**, pilih **GitHub Actions**.
4. Workflow otomatis akan mempublikasikan aplikasi ke `https://<username>.github.io/<nama-repo>/`.

## Opsi 2: Netlify Drop (Paling Cepat, Tanpa Akun GitHub / CLI)
1. Unduh proyek (**Export ZIP**) dari AI Studio lalu ekstrak.
2. Buka [app.netlify.com/drop](https://app.netlify.com/drop) di browser.
3. Tarik (drag & drop) folder `dist` ke halaman tersebut — URL online `https://....netlify.app` langsung aktif dalam hitungan detik.

## Opsi 3: Firebase Hosting (Menggunakan Proyek Firebase Aplikasi Ini)
Jalankan perintah berikut di terminal komputer Anda pada folder proyek:
```bash
npx firebase-tools login
npx firebase-tools deploy --only hosting --project gen-lang-client-0899671487
```
Aplikasi akan langsung aktif di `https://gen-lang-client-0899671487.web.app`.
