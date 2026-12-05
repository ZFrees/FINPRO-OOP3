# Catatan merge: FINPRO-OOP3-Djito + FINPRO-OOP3-Jaysen

Dasar: arsitektur Jaysen (StageFacade, CollisionReferee, LevelWaveManager, state, observer, sistem power-up/lives).
Fitur Djito dipindahkan ke dalamnya.

## Keputusan
- Special (X): Bomb + Missile milik Djito, ganti dengan V, tiap pakai memakai 1 spell card (Jaysen) + cooldown masing-masing.
- Alur stage: wave 1-3 (Fighter / Bouncer / Betty) -> boss Overlord -> Stage Clear.
- Skala damage/HP = skala Djito (Jaysen x10): peluru player 10, HP player 100, ItemBox 180, Wingman bomb 180, special bomb power x 50.

## Perbaikan bug yang ditemukan
- states/WaveState.java kosong (0 byte) di repo Jaysen -> interface ditulis ulang.
- ItemBox ikut dihitung di "semua musuh kalah" sehingga wave tidak pernah maju -> ItemBox diabaikan.
- Enemy.render() Djito menggambar sprite 2-3x per frame -> kini sekali.
- Bullet.speed membayangi GameObject.speed -> dihapus agar pola gerak (mis. pantulan) memakai kecepatan yang benar.
- DiveAndBankMovement: memakai versi Djito (sudut derajat -> radian dikonversi dengan benar).
- Aset baru Jaysen (PlayerV.png, Vulcan.png, Items/*, Entity/* dst.) tidak ada di zip; AssetManager memakai aset lama sebagai fallback.

## Kontrol
Z tembak | X special | V ganti special | C ganti senjata | E/Q power +/- | Shift kiri: pakai power-up | Shift kanan: focus
F Fighter | B Bouncer | O boss Overlord | I item | 1-4 spawn item/box | R restart (saat game over / stage clear)

---

# Tambahan: merge FINPRO-OOP3-dayson (UI + skor)

Sumber: `FINPRO-OOP3-dayson` (cabang Djito lama). Hanya bagian UI/skor yang diambil; gameplay tetap milik versi merged (StageFacade dst.).

## Yang ditambahkan
- **Menu utama** (`UI/MainMenu`, aset `Menu_Utama.jpg`): Start / Load / Exit, papan Top 5 skor online, dan **kolom nama pemain** (diketik di menu, maks 20 karakter, diingat antar sesi).
- **Menu pause** (`UI/PauseMenu`, aset `Pause.png`): ESC membuka; Resume / Save Game / Exit (kembali ke menu tanpa menyimpan). Save Game menyimpan lalu kembali ke menu, sama seperti dayson.
- **Layar akhir** (`UI/EndOverlay`): GAME OVER / STAGE CLEAR + skor; skor dikirim sekali, lalu kembali ke menu (klik/Enter, atau otomatis 4 detik). Tombol R untuk restart dihapus.
- **Skor online**: `systems/ScoreApi` (klien HTTP) + modul `Backend/` (Spring Boot + PostgreSQL, `POST /api/scores`, `GET /api/leaderboard`). Modul ini didaftarkan sebagai `backend` di `settings.gradle`.
- **Save/Load lengkap** (`systems/SaveManager`, `systems/GameSaveData`, `StageFacade.createSaveData/restoreFromSaveData`): status player (HP, nyawa, spell card, skor, graze, senjata + level tiap senjata, missile, special, power-up, timer shield/slow-mo), progres wave / boss, semua musuh (Fighter, Betty, Bouncer, ItemBox, Overlord) dan item di layar, timer spawn.

## Keputusan (dijawab pemilik proyek)
- Save lengkap (bukan sederhana).
- Setelah game over / stage clear: skor dikirim lalu ke menu.
- Tombol debug (F/B/O/I/1-4/E/Q) dibiarkan aktif; artinya skor leaderboard bisa dimanipulasi saat testing.
- Nama pemain lewat input di menu.

## Batasan Save/Load
Tidak disimpan: peluru yang sedang terbang, efek ledakan, special/wingman yang sedang berjalan, dan state internal pola gerak musuh (musuh melanjutkan dari posisi tersimpan dengan pola gerak baru, tanpa animasi summon). Save dari versi dayson (format lama) otomatis diabaikan (`saveVersion`).

## Perubahan lain
- `GameScreen` (stub kosong) dihapus; `PauseMenu` ditulis ulang memakai gambar `Pause.png`.
- Jendela dikunci 640x480 (`setResizable(false)`), karena logika game memakai ukuran jendela sebagai ukuran dunia.
- Kelas dayson yang tidak dibawa: `Main` monolitik lama, `Manager/CollisionManager`, `Manager/WaveManager`, `systems/EnemyManager` (digantikan CollisionReferee / LevelWaveManager di versi merged).
- Server skor: set `DB_URL`, `DB_USER`, `DB_PASSWORD` (lihat `Backend/src/main/resources/application.properties`); alamat server game ada di `ScoreApi.BASE_URL` (default `http://localhost:8080`). Bila server tidak jalan, game tetap bisa dimainkan; menu menampilkan "Server tidak terhubung".
- **Belum dikompilasi**: lingkungan pembuatan tidak punya akses ke dependensi libGDX/Spring. Jalankan `./gradlew lwjgl3:run` untuk mencoba.

---

# Merge Jaysen1 + Djito1

## Dari Jaysen1
- Paket aset baru dipakai di game: kapal player per senjata (`Player/PlayerV|L|P.png`), peluru player (`Bullet/Player/*`), peluru musuh default (`Bullet/Enemy/EnemyBullet1.png`; EnemyBullet1-7 terdaftar sebagai `enemy_bullet_1..7`), item beranimasi (`Items/*`), ledakan, Missiles/Bomb, musuh Entity/Enemy/* (terdaftar, belum dipakai wave).
- Animasi sprite Shield player (`Ability/Shield.png`, grid 8x6; kode Jaysen memanggil `Ability/fx-shield.png` yang tidak ada, jadi path diperbaiki). Lingkaran biru sementara dihapus.
- Plasma: lebar 7 px dan tinggi segmen 46 px sesuai `Plasma.png` asli.
- Folder `Item/` milik Jaysen digabung ke `Items/` (isi `Items/PowerUp` diganti versi Jaysen: UPS 6 frame).
- GameMap, GameMap2, GameMap3 -> `Background/`; dipakai bergulir per wave (wave 1 = GameMap, wave 2 = GameMap2, wave 3 dan boss = GameMap3). `Background/Stage1.png` tidak dipakai lagi.

## Dari Djito1
- Musuh **Homer** (`Enemy/Homer.png`): HP 100, muncul di wave 3 menggantikan 2 Fighter (urutan ke-3 dan ke-7), tombol debug `H`. Ikut Save/Load.
- Overlord: pola serangan baru (peluru pantul tiap 3 serangan, damage 5/10).
- Bullet: peluru digambar dari pojok kiri-bawah (sama dengan hitbox); efek ledakan peluru disesuaikan ke titik tengah.
- HomingBulletMovement: delay + durasi homing berbasis waktu peluru. Rudal player tetap hanya mengejar Enemy; peluru Homer memakai `targetAnyObject()` agar mengejar player.
- Bouncer.png versi baru.

## Penyesuaian saat merge
- `CompositeShootingPattern` Djito1 menambah `every.add(1)` di `add(pattern)` yang membuat daftar tidak sinkron dengan versi merge -> tidak diambil.
- `Bullet.update` Djito1 menambah stateTime dua kali -> diperbaiki; `bulletType` di `init()` dikembalikan.
- Aset Djito lama (`Player/player.png`, `bullet_spray.png`, dst.) tetap menjadi cadangan bila aset Jaysen tidak ditemukan.
