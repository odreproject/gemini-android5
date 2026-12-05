# Gemini (Android 5.0+ Lollipop Edition)

Aplikasi pendamping AI **Google Gemini** berbahasa Indonesia & Inggris dengan antarmuka identik aplikasi resmi Google Gemini (Material 3 Dark & Light, gradasi sparkle Gemini, streaming SSE real-time, input gambar multimodal, dan **Gemini Live** voice mode), dioptimalkan penuh agar kompatibel mulai dari **Android 5.0 Lollipop (API 21)** hingga Android 15.

## Fitur Utama
- **UI Identik Google Gemini**: Tema `#131314` / `#F0F4F9`, ikon sparkle 4-sudut animasi, layar sapaan `"Halo"`, kartu saran cepat, dan floating pill prompt bar.
- **Kompatibel Android 5.0+ (API 21)**:
  - `minSdk = 21` dengan TLS 1.2 (`MODERN_TLS` + `COMPATIBLE_TLS`) melalui OkHttp 4.12.0.
  - Database riwayat obrolan berbasis `SQLiteOpenHelper` ringan untuk perangkat RAM 1–2 GB.
  - Ikon peluncur kompatibel API 21+ (`mipmap-anydpi` layer-list + `mipmap-anydpi-v26` adaptive icon).
- **Streaming SSE Real-time & Multi-Model**: Mendukung `gemini-2.5-flash`, `gemini-2.5-pro`, dan `gemini-2.0-flash` via Google AI Studio API Key.
- **Multimodal Vision**: Lampirkan foto dari galeri HP dengan downsampling hemat memori.
- **Gemini Live (Voice Mode)**: Percakapan suara hands-free dengan Speech Recognition + Text-to-Speech (kompatibel API 21+) dan animasi orb Gemini Live.
- **Markdown Renderer**: Heading, bold, italic, daftar, dan blok kode dengan tombol Salin.
