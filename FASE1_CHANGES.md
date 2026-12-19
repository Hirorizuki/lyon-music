# Fase 1 — Spotify-style foundation (Lyon Music)

## Ringkasan
Perubahan fokusus pada fondasi visual + credit UI + akses translate bahasa dari menu lirik.
Nama app tetap Lyon / LYON MUSIC. Tidak ada logo Spotify. Tidak ada fitur Premium.

## File yang diubah

### 1. `app/src/main/kotlin/com/music/lyon/ui/theme/Theme.kt`
- `DefaultThemeColor` diubah dari `#ED5564` (pink) → `#1DB954` (Spotify green).
- Color scheme selalu di-seed dari `themeColor` (tidak lagi pakai system dynamic wallpaper) agar aksen hijau konsisten.
- `pureBlack()` diperluas: surface container hierarchy mengikuti dark Spotify (`#121212`, `#181818`, `#282828`).

### 2. `app/src/main/kotlin/com/music/lyon/MainActivity.kt`
- Default `PureBlackKey` = `true` (sebelumnya `false`) agar surface pure black aktif dari awal.

### 3. `app/src/main/kotlin/com/music/lyon/ui/screens/settings/AboutScreen.kt`
- Item UI **"Based on Vivi Music"** dihilangkan dari layar Tentang.
- Credit tetap ada di **kode** (komentar) untuk kepatuhan GPL / attribution:
  - Based on Vivi Music — Original project by Vividh P Ashokan (GPL-3.0)
  - https://github.com/vivizzz007/vivi-music

### 4. `app/src/main/kotlin/com/music/lyon/ui/menu/LyricsMenu.kt`
- Picker bahasa translate (gaya Spotify) dari menu lirik:
  - Opsi **Nonaktif** + daftar bahasa (Indonesia, Jerman, Portugis, Prancis, Rusia, Spanyol, Tagalog/Filipino, Turki, EN, JA, KO, ZH-CN, HI, AR).
  - Memilih bahasa → enable translate + trigger translation.
  - Memilih Nonaktif → disable + clear translation.
- Default bahasa target di menu: `id` (Bahasa Indonesia).
- Item "Target Language" muncul di menu lirik jika API key sudah diisi.
- Provider translate **tetap** yang sudah ada di Lyon (DeepL / OpenRouter / Mistral) — tidak copy architecture dari Music.zip.

## Yang belum (sengaja, Fase 2+)
- Redesign total Home / Search / Library cards
- Full player layout pixel-level Spotify
- Bottom navigation icon/label mirip Spotify
- Mini player bar styling lanjutan

## Cara verifikasi
1. Build & install.
2. Buka app → background pure black, aksen hijau.
3. Settings → Tentang → **tidak ada** baris "Based on Vivi Music".
4. Putar lagu → menu lirik → "Target Language" → pilih bahasa / Nonaktif.
5. Pastikan API key AI/DeepL sudah diisi di Settings → AI agar translate jalan.

## Catatan
- User yang sudah pernah install: preference `pureBlack` / `SelectedThemeColor` lama mungkin masih tersimpan. Reset preference app atau clear data untuk merasakan default baru.
- Credit Vivi **tidak dihapus dari source** — hanya disembunyikan dari UI.
