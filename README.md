# GALACTIC VANGUARD

**Vertical Shoot 'Em Up (SHMUP) Game — Kelompok OOP 3**

## 1. Deskripsi Game

Galactic Vanguard merupakan game bergenre Vertical Shoot 'Em Up (SHMUP) atau game tembak-tembakan pesawat. Game ini mengusung konsep "tembak semua yang bergerak dan hindari semua yang mendekat".

Kamera menghadap ke bawah dengan pesawat pemain berada di bagian bawah layar, sementara musuh muncul dari atas dan bergerak ke bawah. Pemain berfokus mengendalikan pergerakan pesawat untuk menghindari serangan musuh dan bertahan selama permainan.

## 2. Fitur dan Sistem Permainan

### Frontend

- Animasi karakter dan pola tembakan (Bullet).
- Animasi karakter ketika terkena tembakan dan tabrakan (Collision).
- Sistem item setelah mengalahkan musuh. Setiap kategori item memberikan pola tembakan yang berbeda.
- Formasi musuh ketika memasuki layar.
- Enemy Logic, yaitu interaksi dan perilaku musuh terhadap pemain.
- Game Map.
- User Interface yang menampilkan jumlah nyawa, skor, dan jenis peluru.
- Tampilan hasil skor akhir permainan.
- Background Music dan Sound Effects (SFX).

### Backend

- Perhitungan total skor pemain.
- Pengelolaan hasil skor akhir permainan.

## 3. Special Weapons dan Upgrade

Galactic Vanguard tidak menggunakan sistem bomb konvensional, tetapi menyediakan beberapa jenis Special Weapons yang dapat diperoleh dan ditingkatkan oleh pemain.

Pada setiap akhir stage, pemain diberikan pilihan Special Weapons dengan jumlah pilihan terbatas. Sistem ini mendorong pemain untuk menentukan gaya bermain, baik berfokus pada satu jenis senjata maupun menggunakan kombinasi beberapa kemampuan.

Selain itu, pemain juga dapat memilih berbagai upgrade pada setiap akhir stage, seperti:

- Peningkatan statistik pemain.
- Peningkatan atribut tertentu.
- Perubahan kemampuan yang dapat memengaruhi gaya bermain.

## 4. Variasi Pesawat (Ship Variants)

Galactic Vanguard menyediakan beberapa varian pesawat yang dapat dipilih pemain pada awal permainan. Setiap pesawat memiliki atribut unik yang memberikan pengalaman dan gaya bermain berbeda.

## 5. Penerapan Design Pattern

Proyek Galactic Vanguard menerapkan beberapa Design Pattern dalam pengembangan sistem permainan.

| Design Pattern | Penerapan |
|---|---|
| Game Loop | Mengatur proses utama permainan, rendering, dan updating. |
| Singleton | Mengelola Asset Manager dan Audio Manager. |
| Strategy | Mengatur pola pergerakan dan serangan musuh, pemain, serta Boss Phases. |
| Factory Method | Membuat variasi Enemy, Item, dan Bullet. |
| Object Pool | Mengelola penggunaan ulang objek Enemy dan Bullet agar lebih efisien. |
| Command | Mengelola Special Weapons pemain, input pemain, dan sistem Upgrade. |
| Observer | Menyinkronkan UI, Game State, dan Boss Phases. |

## 6. Pembagian Tugas Kelompok

| Anggota | Tanggung Jawab |
|---|---|
| Benedict Jaysen Riofo Panjaitan | Item Logic dan Shooting Pattern |
| Dayson Marshal Sitorus | Backend, User Interface, dan Hasil Skor Akhir Game |
| Vikko Adibratha | Animasi dan Player Logic |
| Yohanes Christopher Hardjito | Enemy Logic, AI, Special Weapons, dan Upgrades |

## 7. Teknologi yang Digunakan

- Java
- LibGDX
- Gradle
- IntelliJ IDEA
- Git dan GitHub

## 8. Repository

**GitHub Repository:**

https://github.com/ZFrees/FINPRO-OOP3

## 9. Tim Pengembang

**Kelompok OOP 3**

1. Benedict Jaysen Riofo Panjaitan
2. Dayson Marshal Sitorus
3. Vikko Adibratha
4. Yohanes Christopher Hardjito

---

*Galactic Vanguard — Final Project Pemrograman Berorientasi Objek.*
