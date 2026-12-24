# BlockBody (Minecraft 1.21.1 NeoForge)

This is the existing BlockBody source project, being updated toward the manual-equipment design.

## Current milestone
- Blocks no longer auto-equip when broken or picked up.
- Existing body attachment, body rendering, health bonus, sync, and `/blockbody status` code are retained.
- Existing admin commands can set/reset body parts for testing.

## Important
The requested inventory icon, interactive body-part slots, drag/drop equip, and per-block special effects are **not implemented yet** in this milestone. Do not treat this ZIP as the finished requested mod. Build with the included GitHub Actions workflow to check compilation.

Minecraft: 1.21.1  
NeoForge: 21.1.213  
Java: 21

### Efek blok (tahap awal)
- Blok seperti netherrack, obsidian, basalt, blackstone, ancient debris, netherite block, dan magma block memberi Fire Resistance selama dipasang.
- Blok berat seperti obsidian, deepslate, anvil, blok logam, ancient debris, dan netherite block memberi Slowness. Tiga atau lebih bagian berat memberi Slowness II.
- Efek diperbarui berdasarkan blok yang sedang terpasang. GUI equip manual masih belum selesai pada tahap ini.
