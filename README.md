# BlockBody 0.6.0 (Minecraft 1.21.1, NeoForge 21.1.213, Java 21)

Pasang blok asli sebagai bagian tubuh pemain.

## Cara pakai
1. Mode Survival/Adventure, buka inventory (E).
2. Klik tombol bulat di pojok kiri atas model pemain.
3. Klik blok di inventory, lalu klik slot Head / Body / Arm / Leg. Shift-klik juga bisa.
4. Tombol bulat, x, Esc, atau E mengembalikan ke inventory biasa.

## Efek (cek angkanya dengan `/blockbody status`)
- Serangan: berkurang sampai 40% sesuai kekerasan blok.
- Ledakan: berkurang sampai 60% sesuai blast resistance.
- Api: blok tahan api -15% per bagian; blok mudah terbakar +12% per bagian (hanya saat kena damage api).
- Jatuh: tag `fall_soft` (wool, hay, daun, dll.), paling kuat di kaki.
- Slime di kaki: memantul (jongkok untuk mematikan).
- Berat: -4% speed per bagian. Es, redstone block, powered rail di kaki: +8% per kaki.
- Menambang: tangan utama kosong + lengan utama lebih keras dari target.
- Bonus max health sesuai tier.

## Kemampuan (0.6.0)
- Stone di bagian mana pun: efek Fire Resistance.
- Torch di kepala: Night Vision.
- Crafting Table di badan: tombol inventory (E) membuka crafting 3x3 (Survival/Adventure).
- Setelah blok dilepas, efek langsung hilang.

## Perintah
`/blockbody status`, `/blockbody reset [bagian]`, `/blockbody set <bagian> <blok>` (op).

## Catatan
- Blok terpasang tetap ada setelah mati.
- Data blok dari versi 0.3.x tidak dibawa, karena dulu bukan item sungguhan.
- Tombol belum ada di inventory Creative.

## Build
GitHub Actions (`.github/workflows/build.yml`) atau `gradle build` dengan Gradle 8.14.3 dan JDK 21.
