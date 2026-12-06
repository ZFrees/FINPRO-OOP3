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

---

# Stage diperpanjang: 8 wave + boss, 4 musuh baru

Musuh baru (sprite Jaysen `Entity/Enemy/*`, peluru `Bullet/Enemy/EnemyBullet2-5`):
| Musuh | Sprite | HP | Perilaku |
|---|---|---|---|
| Interceptor (`U`) | AirForces/Air4 | 40 | cepat, turun berkelok (sinus), 1 peluru terarah / 1,4 dtk |
| Gunship (`G`) | AirForces/Air9 | 120 | melayang bolak-balik di atas, 3 peluru menyebar / 1,5 dtk |
| Tank (`T`) | Artillery/Art3 | 80 | darat: turun sama cepat dengan gulir peta (tampak diam), 1 peluru terarah / 1,2 dtk |
| Cruiser (`M`) | AirForces/Air5 | 300 | lambat dan lebar, 5 peluru menyebar / 1,8 dtk |

Wave (huruf = musuh; F Fighter, B Bouncer, E Betty, K Bunker, H Homer, I/G/T/C = musuh baru), skrip ada di `EnemyWaveState.WAVES`:
1 `FFFFF` | 2 `FBFBFKF` | 3 `EBHBKBHKF` | 4 `IIFIBIFIII` | 5 `TTITBTFTIKT` | 6 `GIIGFKIGBITG` | 7 `CIIFHITTCBGIH` | 8 `ECGHIITKGHBICT` -> boss Overlord.
Jeda spawn 1,2 dtk (wave 1-3), lalu makin rapat sampai 0,8 dtk. Peta latar: wave 1-3 GameMap, 4-6 GameMap2, 7-8 dan boss GameMap3.
Semua jenis baru ikut Save/Load. Save lama tetap bisa dimuat (wave 1-3 tidak berubah urutannya).

## Audio
- assets/audio/music/gameplay.mp3 (= lv5.mp3): diputar saat game mulai/load, dijeda di menu pause, dilanjutkan saat resume, berhenti saat game over/stage clear/kembali ke menu.
- assets/audio/sfx/: player_shoot.wav, player_special.wav, enemy_destroy.wav (dikonversi dari FLV/Nellymoser karena libGDX tak bisa membacanya), player_destroy.mp3, enemy_shoot.mp3.
- Hook: Player (tembak, special, hancur/kehilangan nyawa), Enemy.takeDamage (musuh hancur, mencakup peluru/bom/missile/wingman), LevelWaveManager (musuh menembak).
- AudioManager: SFX yang sama dibatasi minimal 0.04 s antar putaran; volume SFX 0.30.
- Belum dikompilasi/dijalankan.

# Merge: FINPRO-OOP3-Djito (lanjutan) + FINPRO-OOP3-Vikko

## Dari Vikko
- Item **Boost** (`ItemType.BOOST`, `Items/Boost/1.png`): memantul & berputar, diambil -> 3,5 dtk fire rate +38%, gerak +25%, rudal berformasi V, item lain tertarik magnet. Muncul acak bersama PowerUp/Fairy; tombol debug **5**. Sisa waktu Boost ikut disimpan di Save.
- **Plasma 10 level**: lebar, kecepatan, damage dan tingkat belok naik per level; level 5-7 = 2 sinar, 8-10 = 3 sinar.
- Peluru kini berputar mengikuti arah gerak (Bullet.angle).
- **HP player 5** (`Player.MAX_PLAYER_HP`).

## Dari Djito
- Wave 1-4 rancangan baru (spawn berskrip berformasi). Wave lama saya (musuh baru Interceptor/Gunship/Tank/Cruiser) menjadi **wave 5-9**, lalu boss Overlord. Peta latar: wave 1-3 GameMap, 4-6 GameMap2, 7-9 GameMap3.
- Balance: kecepatan peluru Betty 700 / Bouncer 800 / Bunker 500 / Fighter 700 / Homer 450; Fighter menukik lebih lambat; Betty HP 500, Homer HP 200; Overlord HP 7500 dengan peluru homing & lebih banyak peluru; arah awal Bouncer mengikuti sisi layar; `CompositeShootingPattern.reset()` juga mereset callCount.
- Damage player diturunkan: segmen Plasma /4, rudal /2.
- Jendela **480x720** (portrait). Menu/pause/overlay memakai ruang UI 640x480 yang diskalakan, jadi gambarnya akan terlihat melar.

## Keputusan dan penyesuaian
- Konflik HP: HP 5 dipilih; damage musuh dikonversi di `Player.bulletDamageToHp` (peluru 10 -> 1, Bunker 30 -> 3) dan `contactDamageToHp` (tabrakan 50 -> 2, Bunker 150 -> 6). Nilai damage di tiap musuh tidak diubah.
- Damage Plasma Vikko digabung dengan nerf /4 Djito (rumus Vikko dibagi 4, minimum 1).
- Tidak diambil: `stateTime` ganda di Bullet.update milik Djito (bug lama), `Homer.png` di root assets, penghapusan `clearEnemyBullets` di Player (versi Djito lama).
- Save lama (wave/enemy) tidak kompatibel penuh karena nomor wave bergeser.
- Belum dikompilasi/dijalankan (hanya pemeriksaan javac tanpa libGDX).

# Merge: FINPRO-OOP3-Jaysen (baru) + FINPRO-OOP3-Djito1 (baru)

Dasar pembanding: zip Vikko (nenek moyang bersama kedua zip baru).

## Dari Jaysen
- **Menu Settings audio** (`UI/SettingsMenu`): slider Musik & SFX terhubung ke `AudioManager`, nilai disimpan di Preferences. Dibuka lewat ikon gerigi di menu utama dan menu pause (`UiSpace.SETTINGS_BUTTON`). Aset: `UI/background_clean.png`, `slider_track/fill/knob.png`, `Menu_Utama.png` dan `Pause.png` baru (`Menu_Utama.jpg` dihapus).
- **Afterimage Slow Motion**: 3 bayangan pesawat saat Slow Motion aktif; sprite pesawat mengikuti senjata (`getCurrentWeaponSpriteKey`).

## Dari Djito1
- **Dua stage**: Stage 1 = 4 wave + Overlord; Stage 2 (`Stage2WaveState`) = 4 wave dengan musuh baru + boss **Dreadnought** (HP 10000, tidak membidik, cincin dan spiral). Setelah Overlord kalah ada jeda 3 dtk lalu Stage 2; setelah Dreadnought kalah -> Stage Clear. Wave 5-9 buatan saya dibuang atas keputusan pemilik proyek. Save/Load menyimpan `stage` dan mendukung Dreadnought.
- Musuh Interceptor / Gunship / Cruiser ditulis ulang (sprite `Enemy/*.png` baru; Interceptor HP 150, Gunship HP 600 dengan 5 peluru, Cruiser HP 1000). Tank tetap versi lama (tidak dipakai di wave Djito, hanya tombol debug T).
- Sprite peluru per musuh, penyesuaian kecepatan peluru (Betty 400, Bouncer 500, Bunker 500, Homer 450), Fighter menukik lebih lambat.
- Drop item lebih jarang (tiap 25 musuh kalah, bos tidak memakai aturan musuh kecil).
- Peluru dikembalikan ke pool (`recyclePlayerBullet/EnemyBullet`), peluru musuh digambar di atas player.
- Balance player: kecepatan 350, Plasma 1220, rudal /4, damage Plasma per segmen `10/4 + (level-1)/4` (dikombinasikan dengan lebar/jumlah sinar Vikko).
- Tombol debug: **P** = boss Dreadnought (O tetap Overlord).

## Tidak diambil
- `SettingsMenu`/`Slider` versi Djito (mencari aset yang tidak ada di zipnya); memakai versi Jaysen.
- `Homer.png` di root assets; `Bullet.update` Djito (tanpa sudut rotasi Vikko).
- Belum dikompilasi/dijalankan.

## Perbaikan bug: crash saat kena tabrakan
`ConcurrentModificationException` di `CollisionReferee.resolveCollisions`: saat player kena tabrakan musuh dan kehilangan nyawa, `clearEnemyBullets(entities)` menambah item ke daftar `entities` yang sedang diiterasi. Item kini ditampung di `newDrops` dan ditambahkan setelah loop.

## Stage 3 + background per stage

- Boss baru **Aethelgard** (`objects/bosses/Aethelgard.java`, sprite `assets/Enemy/Aethelgard.png`, 15000 HP, 3 fase). Debug: tombol **L**.
- **Stage3WaveState**: 4 wave dengan jenis musuh & pola yang sama seperti Stage 2, tetapi lebih banyak
  (30 / 40 / 48 / 30 musuh, dibanding 20 / 26 / 32 / 20), lalu boss Aethelgard, lalu Stage Clear.
  `BossWaveState.FINAL_STAGE` kini 3; `EnemyWaveState.forStage(n)` memilih state wave untuk stage n.
- **Background satu per stage**: stage 1 = GameMap.png, stage 2 = GameMap2.png, stage 3 = GameMap3.png.
  Saat boss kalah, gambar lama menggelap sampai hitam (2,5 dtk, selesai sebelum stage berikutnya mulai),
  lalu gambar stage berikutnya muncul dari hitam sampai terang penuh (2 dtk). Konstanta ada di `StageFacade`
  (`BACKGROUND_FADE_OUT_TIME`, `BACKGROUND_FADE_IN_TIME`). Load game langsung menampilkan latar stage yang dimuat tanpa fade.
- Save/load mengenali stage 3 dan boss Aethelgard.

# Merge: GalacticVanguard-Stage3 + FINPRO-OOP3-Jaysen (versi baru)

## Stage3 (diambil apa adanya)
Stage 3 + boss Aethelgard + latar satu per stage dengan fade ke hitam (lihat bagian "Stage 3 + background per stage" di atas). Tombol debug boss Aethelgard dipindah dari **L** ke **Y** karena L dipakai Jaysen.

## Dari Jaysen (baru)
- Sistem ability dipisah menjadi kelas `Shield` dan `SlowMotion` (di `objects/specials/`), `WingmanSupport` berlevel; tiap ability punya level 1-3 dan hanya satu ability aktif sekaligus (Shift kiri). Kuota PowerUp 3: bila penuh, item PowerUp tidak bisa diambil.
- Shield Lv.3 = parry (peluru musuh dipantulkan lewat `BulletManager.spawnParriedBullet`), SlowMotion Lv.3 = Stop Time (dunia berhenti, latar tidak bergulir, filter kebiruan).
- HUD gameplay baru `UI/GameplayHud` (bintang, hati, ikon ability; aset di `assets/UI/GamePlay/`).
- Tombol debug: **J** = naikkan level Slow Motion, **K** = Shield, **L** = Wingman.
- Save menyimpan level ability dan sisa waktu Shield/SlowMotion.

## Penyesuaian saat menggabungkan
- Pada `Player` tetap dipakai kecepatan 350 dan konversi damage HP 5 (`bulletDamageToHp`, `contactDamageToHp`); `StageFacade` memakai fade latar Stage3 tetapi gulir latar mengikuti `worldDelta` milik Jaysen (berhenti saat Stop Time).
- Perbaikan crash tabrakan (`newDrops`) dan hook suara tetap utuh.
- Belum dikompilasi/dijalankan.

## Merge Djito (gameplay lengkap: Stage 4-5)
- Ditambahkan: Stage4WaveState, Stage5WaveState, boss SkyFortress (stage 4) dan LostVanguard (stage 5), PlayerLikeMovement, EnemyBullet8-10, penyesuaian musuh (Interceptor HP 75, pola Gunship, Homer), LevelWaveManager/ObjectFactory/StageFacade (save-load boss baru). BossWaveState.FINAL_STAGE = 5.
- Dipertahankan dari versi sebelumnya: SettingsMenu/GameplayHud/ability Jaysen, audio, fade background. UI Settings Djito (Slider) tidak dipakai.
- Keputusan: peluru musuh tidak dihapus saat player kena (ikut Djito); Bomb 7x dan Missile 300 rudal/15 detik (ikut Djito).
- Skala damage: damage peluru musuh sekarang langsung skala HP 5 (1-3); nilai lama >= 10 tetap dikonversi; maksimum 3 HP per kena. Kontak dibatasi 1-3.
- Background stage 4 dan 5 belum punya gambar sendiri: memakai ulang GameMap2 dan GameMap3 (tetap dengan fade hitam).
- Tombol debug baru: 6 = SkyFortress, 7 = LostVanguard (Y tetap Aethelgard, N tetap Bunker).

## Level special weapon (Bomb dan Missile)
- Bomb: level 1 dih_small (sumbu 0.5 s, skala ledakan 2.0), level 2 dih_medium (1.0 s, 4.0), level 3 dih_big (1.5 s, 7.0). Aset: Player/dih_small|medium|big.png (dih_small dipotong dari kanvas 260x261 lalu diperkecil ke 20x36).
- Missile: level 1 = 100 misil / jendela 10 s, level 2 = 300 / 15 s, level 3 = 300 / 15 s + homing ke musuh terdekat di layar.
- Level bawaan sementara 3 (BombWeapon.DEFAULT_LEVEL, MissileWeapon.DEFAULT_LEVEL); ubah lewat setLevel(1..3).

## Merge Jaysen1 + Djito1 + sesi belanja
- Jaysen1 (diambil): lima ability (Shield, Slow Motion, Wingman, Rocket/Bomb, Missile) sebagai power-up Shift; HP player 7, kuota power-up 5, damage tembakan player naik (Vulcan x2, Straight x3, Plasma /2); konversi peluru jadi poin hanya saat Shield/Slow Motion baru aktif; magnet Item berhenti saat kuota penuh; HUD ikon Rocket/Missile.
- Djito1 (diambil): Gunship burst 4 (bukan 8). Tombol debug N/Y Djito diabaikan (tetap 6 = SkyFortress, 7 = LostVanguard). UI Settings/Slider Djito tidak dipakai.
- Zip Jaysen1 tidak lengkap: ShopState dan SpecialUpgrade dipanggil tetapi tidak ada. Ditulis ulang di sini: `states/ShopState`, `objects/specials/SpecialUpgrade`, `UI/ShopMenu` (aset UI/Shop dari Shop_Assets.zip).
- Alur: boss stage 1-4 kalah -> latar menggelap sampai hitam -> musuh dan peluru musuh dihapus -> toko (pilih 1 dari 5 special untuk naik satu level; yang sudah level 3 tidak bisa dipilih; bila semua level 3 toko dilewati) -> stage berikutnya muncul perlahan dari hitam. Stage 5 (final) langsung ke StageClear.
- Kontrol toko: mouse, tombol 1-5, atau panah atas/bawah + Enter/Spasi.
- Level bawaan kelima special sekarang 1 (BombWeapon/MissileWeapon.DEFAULT_LEVEL = 1).
- Save saat toko disimpan sebagai waveState "SHOP" (Jaysen1).

- Build: GameplayHud (Jaysen) memakai FreeType; ditambahkan gdx-freetype (core) dan gdx-freetype-platform natives-desktop (lwjgl3). Berkas font .ttf tidak ada di zip, jadi HUD memakai font bawaan libGDX.

- Semua tombol debug dihapus. Tersisa: gerak (WASD/panah), tembak (Z), special (X), ganti tembakan (C), ganti special (V), Shift kiri (power-up), Shift kanan (fokus), ESC (pause).
