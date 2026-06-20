# Enchanting Plus

A Fabric mod for Minecraft 1.21.1 that enhances the vanilla enchanting experience with new tools, reusable fuels, potion-based luck boosts, and quality-of-life features that give you more control and insight over enchanting.

**[Download on Modrinth](https://modrinth.com/mod/enchanting-plus)**

## Features

- **Enchantment Lens** — Hold in your offhand at an enchanting table to preview every hidden enchantment option in real time. Durability-based, repairable with Amethyst Shards.
- **Reroll Button** — Reseed and regenerate the three enchantment offers for a small XP cost, right from the enchanting table GUI.
- **Catalyst** — A reusable enchanting fuel that replaces Lapis Lazuli. Each Catalyst holds multiple charges (1 charge per enchant).
- **Focus Catalyst** — Forces all enchantment offers to maximum tier, spreads seeds for genuine variety across slots, and can augment already-enchanted items while respecting vanilla compatibility rules.
- **Ancient Catalyst** — Hold in your offhand at an anvil to lift the "Too Expensive!" cost limit. A rare, uncraftable treasure found in end-game loot chests.
- **Lucky Enchanter Potions** — Three brewable tiers (+15% / +30% / +50% enchanting power) that boost enchantment quality while active, with best-of-N candidate selection at higher tiers.
- **Advancements** — Four advancements track your progress: Arcane Vision, Better Odds, Lucky Day, and Master Enchanter.

The mod is **server-authoritative**: all enchanting logic runs server-side to ensure fairness, with clients only rendering what the server sends.

## Requirements

- Minecraft 1.21.1
- Fabric Loader 0.16.5+
- Fabric API
- Java 21+

## Installation

1. Install [Fabric Loader](https://fabricmc.net/) for Minecraft 1.21.1.
2. Download [Fabric API](https://modrinth.com/mod/fabric-api) and place it in your `mods/` folder.
3. Download Enchanting Plus from [Modrinth](https://modrinth.com/mod/enchanting-plus) and place it in your `mods/` folder.
4. Launch the game with the Fabric profile.

## Configuration

Settings are stored in `config/enchantingplus.json` and generated on first launch. You can adjust reroll costs, lens durability, potion durations, catalyst charges, luck boost multipliers, and Ancient Catalyst drop rates. See [MOD_DOCUMENTATION.md](MOD_DOCUMENTATION.md) for the full list of options.

## Building from Source

```bash
./gradlew build
```

The compiled jar will be in `build/libs/`.

## Documentation

Full feature documentation, mechanics, loot tables, and configuration details are available in [MOD_DOCUMENTATION.md](MOD_DOCUMENTATION.md).

## License

MIT
