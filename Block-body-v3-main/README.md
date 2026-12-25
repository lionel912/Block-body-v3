# BlockBody 0.4.0 (Minecraft 1.21.1, NeoForge 21.1.213, Java 21)

Pasang blok asli sebagai bagian tubuh pemain.

## Cara pakai
1. Mode Survival/Adventure, buka inventory (E).
2. Klik tombol bulat di pojok kiri atas model pemain.
3. Klik blok di inventory, lalu klik slot Head / Body / Arm / Leg. Shift-klik juga bisa.
4. Tombol bulat, x, Esc, atau E mengembalikan ke inventory biasa.

## Efek
- Netherrack, obsidian, basalt, blackstone, ancient debris, netherite, magma: Fire Resistance.
- Blok berat (obsidian, deepslate, anvil, blok logam, dll.): Slowness; 3 bagian atau lebih Slowness II.
- Tiap blok memberi bonus max health sesuai tier; blok rapuh hanya 35% dari bonusnya.

## Perintah
`/blockbody status`, `/blockbody reset [bagian]`, `/blockbody set <bagian> <blok>` (op).

## Catatan
- Blok terpasang tetap ada setelah mati.
- Data blok dari versi 0.3.x tidak dibawa, karena dulu bukan item sungguhan.
- Tombol belum ada di inventory Creative.

## Build
GitHub Actions (`.github/workflows/build.yml`) atau `gradle build` dengan Gradle 8.14.3 dan JDK 21.
