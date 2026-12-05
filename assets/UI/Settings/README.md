# Slider volume – paket aset

Semua koordinat memakai piksel pada gambar asli (1678 x 937, titik 0,0 di kiri atas).

## Isi
- background_clean.png – gambar asli dengan KEDUA slider (track, fill, knob) sudah dihapus. Ikon speaker, label MUSIC/SFX, dan panel tetap ada.
- slider_track.png – rel kosong (374x59), posisi kiri-atas (652, 401)
- slider_fill.png – isi biru (338x26), posisi kiri-atas (670, 418)
- slider_knob.png – knob (73x72), pivot = titik tengah gambar
- slider_layout.json – semua angka di atas dalam bentuk data
- demo.html – contoh kerja (drag, klik, keyboard, skala layar). Buka langsung di browser.

## Posisi slider
- MUSIC: pusat y = 430. SFX: pusat y = 656 (geser +226 dari MUSIC). Aset yang sama dipakai untuk keduanya.
- Pusat knob bergerak di x = 684 (0%) sampai x = 994 (100%).
  x = 684 + nilai * 310   (nilai 0..1)
- Lebar fill yang tampil = x_knob - 670. Fill DIPOTONG, jangan di-scale.

## Urutan layer (bawah ke atas)
1. background_clean.png
2. slider_track.png
3. slider_fill.png (dipotong dari kiri)
4. slider_knob.png
5. area input transparan (x 640..1035, tinggi 70 piksel, pusat di y slider)

## Padanan di engine
- Unity: UI Slider. Background = track, Fill = Image dengan Image Type "Filled" (Horizontal, Origin Left), Handle = knob. Beri Slider area input yang lebih besar dari track.
- Godot: TextureProgressBar (under = track, progress = fill, offset sesuai koordinat di atas) + TextureRect knob yang digerakkan, atau HSlider dengan grabber = knob.
- Phaser/web: lihat demo.html (fill = kotak dengan overflow hidden dan lebar berubah).
