# Enchanting Plus — Complete Mod Documentation

**Version:** 1.0.0  
**Minecraft Version:** 1.21.1  
**Mod Loader:** Fabric  
**Author:** Enchanting Plus Team

---

## Overview

Enchanting Plus is a comprehensive Fabric mod that enhances the vanilla Minecraft enchanting experience. It introduces new tools, consumable fuels, potion-based bonuses, and quality-of-life features to give players greater control and insight into the enchantment process.

The mod is **server-authoritative**: all enchanting logic (generation, boosts, filtering) runs server-side, with clients merely rendering what the server sends. This ensures fairness and prevents client-side manipulation.

---

## Core Features

### 1. Enchantment Lens

**Item:** Enchantment Lens (Enchanting Plus creative tab)

**Purpose:** Reveals all hidden enchantment options available at the enchanting table in real-time.

**Mechanics:**
- Hold in the **offhand** while at an enchanting table
- The mod displays a preview panel to the right of the GUI showing all three enchantment options with their full enchantment lists
- Each reveal costs **1 durability**
- Durability is consumed only when the revealed enchantments actually change (idle re-syncs don't drain it)
- When the lens is fully worn out or removed, the preview panel disappears immediately
- Fires the **"Arcane Vision"** advancement on first use

**Durability:**
- Max durability: 250 uses
- Can be repaired with **Amethyst Shards** in an anvil (25 durability per shard)

**Advancement:** "Arcane Vision" — Reveal hidden enchantments with the Enchantment Lens

---

### 2. Catalyst System

#### A. Catalyst (Reusable Enchantment Fuel)

**Item:** Catalyst (rare rarity, glint effect)

**Purpose:** Acts as reusable enchantment fuel instead of Lapis Lazuli.

**Mechanics:**
- Place in the **lapis slot** (bottom-right slot) of the enchanting table
- Charged consumable: starts with 10 charges (configurable)
- Each enchantment costs exactly **1 charge** (not the normal `id + 1` lapis rule)
- When all charges are depleted, the item is destroyed
- Catalysts cannot themselves be enchanted
- Supports all three enchantment options (slots 1, 2, 3)

**Charges Component:**
- Stored as a custom data component (`CHARGES`)
- Displayed in the item tooltip: "Charges: X/10"
- Can be repaired with other Catalysts (combines charges)

**Configuration:** `catalystMaxCharges` (default: 10)

#### B. Focus Catalyst

**Item:** Focus Catalyst (very rare rarity, glint effect)

**Purpose:** Forces all enchantment offers to maximum tier (level 30) and improves randomness.

**Mechanics:**
- Place in the **lapis slot** of the enchanting table
- Consumes **1 item per enchant** (single-use, like normal fuels)
- Every offer slot is regenerated as if you had level-30 power, guaranteeing high-tier enchantments
- Seed spreading ensures all three options roll independently for diverse results (fixes vanilla's near-identical seeds for slots 0/1/2)
- **Augments already-enchanted items:** can add compatible enchantments to items that already have enchantments
  - Respects vanilla compatibility rules (e.g., Sharpness and Smite cannot coexist)
  - Won't duplicate existing enchantments or add downgrades
  - Example: Sharpness III sword can receive Unbreaking and Knockback, but not Smite
- Single-use, destroyed after one enchant

**Breeding Chain:**
1. **Awkward Potion + Catalyst** → Potion of Lucky Enchanter I
2. **Potion of Lucky Enchanter I + Focus Catalyst** → Potion of Lucky Enchanter II
3. **Potion of Lucky Enchanter II + Focus Catalyst** → Potion of Lucky Enchanter III

**Configuration:**
- `focusCatalystEnabled` (default: true)
- `focusCatalystLevel` (default: 30 — the tier offered)

#### C. Ancient Catalyst

**Item:** Ancient Catalyst (epic rarity, glint effect)

**Purpose:** Bypasses the vanilla anvil cost limit for repairing/combining enchanted items.

**Mechanics:**
- Hold in the **offhand** while using an anvil
- Removes the "Too Expensive!" limit (vanilla caps at 40 levels)
- Allows repairs and enchantment combinations that would normally exceed the cost threshold
- Single-use: consumed when you apply the first enchantment/repair that would have been too expensive
- Obtained via loot injection (5% chance in certain loot tables)

**Loot Injection:** Adds to the `enchanting_plus:ancient_catalysts` loot table (found in end city chests and similar rare structures by default).

**Configuration:**
- `ancientCatalystEnabled` (default: true)
- `ancientCatalystLootChance` (default: 0.05 — 5% drop rate in injected loot tables)

---

### 3. Lucky Enchanter Potion System

**Effect Name:** Lucky (shortened from "Lucky Enchanter" to prevent HUD overflow)

**Purpose:** Dramatically improves enchantment quality when active.

**Three Tiers (Progressive Bonuses):**

| Tier | Potion | Brewing Path | Power Boost | Amplifier | Duration |
|------|--------|--------------|------------|-----------|----------|
| I | Potion of Lucky Enchanter | Awkward + Catalyst | +15% | 0 | 1 minute (1200 ticks) |
| II | Potion of Lucky Enchanter II | Tier I + Focus Catalyst | +30% | 1 | 1 minute (1200 ticks) |
| III | Potion of Lucky Enchanter III | Tier II + Focus Catalyst | +50% | 2 | 1 minute (1200 ticks) |

**Long Variants:**
- Add **Redstone** to any potion to extend duration to 8 minutes (9600 ticks)
- Example: Potion of Lucky Enchanter I → add Redstone → Potion of Lucky Enchanter I (Long)

**Splash & Lingering:**
- Add **Gunpowder** to any potion to create splash variant
- Combine splash + dragon's breath for lingering potions
- Tipped arrows can be crafted with potions for persistent effects

**Mechanics:**

1. **Effect Application:**
   - Drink the potion to gain the effect
   - Effect syncs to the server (vanilla vanilla sync system)
   - Server-side boost applied during enchantment generation

2. **Enchantment Boost:**
   - **Tier I (+15%):** The enchanting power is multiplied by 1.15 (1 trial generation)
   - **Tier II (+30%):** Power × 1.30 + best-of-3 candidate selection
   - **Tier III (+50%):** Power × 1.50 + best-of-5 candidate selection
   - Boosts are **independent and monotonic**: Tier III always beats Tier II, Tier II always beats Tier I
   - "Best" is judged by: more total enchantments > higher max level
   - Boosts apply to all enchantment offers (table, Lens preview, and final result all agree)

3. **Auto-Reroll on Effect Gain:**
   - When you first drink the potion or receive the effect via splash/lingering, the enchanting table automatically rerolls
   - This ensures the effect immediately applies to fresh offers
   - Works seamlessly if you're at the table when the effect activates

4. **Vanilla Caps Respected:**
   - The boost can never exceed vanilla's hard caps (e.g., Sharpness caps at V)
   - Because the boost runs *inside* vanilla's generation, vanilla's own max-level enforcement applies naturally

5. **Display:**
   - Potion display names follow vanilla pattern: "Potion of Lucky Enchanter", "Splash Potion of Lucky Enchanter", "Arrow of Lucky Enchanter", etc.
   - Effect name shortened to "Lucky" in the HUD to prevent text overflow

**Advancements:**
- **"Lucky Day"** — Gain the Lucky Enchanter effect (any tier)
- **"Master Enchanter"** — Enchant an item while under Lucky Enchanter III (tier 3)

**Configuration:**
- `luckyBoostLevel1` (default: 0.15 → +15%)
- `luckyBoostLevel2` (default: 0.30 → +30%)
- `luckyBoostLevel3` (default: 0.50 → +50%)
- `luckyMaxPower` (default: 30 — the ceiling for boosted power)

---

### 4. Reroll Button

**Location:** Inserted band beneath the enchanting table's item/lapis slots

**Purpose:** Allows players to manually reseed and regenerate the three enchantment offers for a fee.

**Mechanics:**
- Costs **1 XP level** per reroll (configurable)
- Clicking generates a fresh seed and regenerates all three offers
- Works with Lucky Enchanter: if the effect is active, the reroll applies the boost
- Works with Focus Catalyst: reroll creates three new maximum-tier offers
- Works with already-enchanted items + Focus Catalyst: reroll respects compatibility rules
- Button auto-disables when the player can't afford the cost (unless in creative mode)
- Fires the **"Better Odds"** advancement on first use

**Visual Feedback:**
- Button tooltip shows the current cost: "Reroll enchantment offers (1 XP level(s))"
- Centered in the inserted GUI band, clear of the preview panel
- Disabled (grayed out) when unaffordable; enabled when affordable

**Configuration:** `rerollCostLevels` (default: 1)

**Advancement:** "Better Odds" — Reroll enchantment offers for the first time

---

### 5. GUI Enhancements

#### Screen Size & Layout

**Enlargement:**
- The enchanting table GUI is enlarged by **18 pixels** vertically
- A new band is inserted between the item/lapis slots and the player inventory
- Player inventory (and its label) shifts down to accommodate the band

**Background Rendering:**
- Vanilla background texture is redrawn as three slices:
  - **Top:** enchanting area (book, offer panel, item/lapis slots)
  - **Band:** plain grey filler row stretched to fill the inserted gap
  - **Bottom:** player inventory area, shifted down
- Result: seamless, visually consistent GUI (no phantom 4th slot, no texture tearing)

#### Preview Panel

**Location:** Right side of the enchanting table screen (only when Lens is active)

**Display:**
- Shows all three enchantment options (slot 1, 2, 3)
- Each option lists all enchantments that would be added if you clicked that slot
- Format: "Option 1: Sharpness IV, Knockback II" (example)
- Empty slots show "No enchantments available."
- Panel title: "Enchantment Lens"

**Gating:**
- Only appears if a usable Enchantment Lens is held in the offhand
- Disappears instantly when the Lens is removed or fully worn out
- Respects client-side state: no server round-trip needed for immediate disappearance

---

### 6. Focus Catalyst Features

#### Seed Spreading

**Problem Solved:** Vanilla seeds each slot with `seed + slot` (0/1/2), resulting in near-identical seeds. For low-variety items (e.g., axes), all three options collapse to the same set of enchantments.

**Solution:** When Focus Catalyst is active, each slot uses a spread-apart seed:
- Slot 0: `(0+1) × 0x9E3779B9`
- Slot 1: `(1+1) × 0x9E3779B9`
- Slot 2: `(2+1) × 0x9E3779B9`

This uses Knuth's multiplicative hash constant to push seeds far apart, ensuring independent rolls while remaining deterministic.

**Result:** All three Focus Catalyst offers roll independently for every item, providing genuine variety.

#### Compatibility Filtering

**Problem Solved:** Without filtering, Focus Catalyst could apply incompatible enchantments (e.g., Smite + Sharpness on the same sword), which is illegal under vanilla rules.

**Solution:** Every Focus Catalyst offer is filtered against the item's existing enchantments:
- Duplicate enchantments are removed (never downgrade or duplicate)
- Incompatible enchantments are removed (e.g., Smite removed if Sharpness already present)
- Compatible additions stay (e.g., Unbreaking added alongside Sharpness)
- For un-enchanted items, this is a no-op (normal enchanting unaffected)

**Example:**
- Item: Diamond Sword with Sharpness IV
- Offer rolled: Sharpness IV, Smite V, Unbreaking III, Knockback II
- Filtered result: Unbreaking III, Knockback II (Sharpness duplicate removed, Smite removed as incompatible)
- Player sees and can only add: Unbreaking III or Knockback II

---

## Loot Tables & Ancient Catalyst Distribution

### Overview

The Ancient Catalyst is an uncraftable end-game item obtained exclusively through loot injection into vanilla's end-game structure chests. The mod uses Fabric's loot-table modify event to add a chance-based pool to seven curated loot tables, representing the most thematically appropriate treasure locations in Minecraft.

### Injection Mechanism

**How It Works:**
1. On world load, the mod registers a loot-table modify listener
2. When any loot table is accessed, the listener checks if it's in the injection target set
3. If the table is a built-in vanilla table (not a datapack override), the mod adds a single-roll pool with a random-chance condition
4. Each eligible chest gets exactly one extra opportunity to roll an Ancient Catalyst, gated by `ancientCatalystLootChance`
5. The drop rate is configurable per server/world (default: 5%)

**Key Properties:**
- **Server-authoritative:** Loot generation happens server-side only
- **Respects datapacks:** If a datapack overrides a vanilla loot table, the mod does NOT inject (respects pack author's intent)
- **Built-in only:** Injection only applies to built-in vanilla tables
- **Configurable:** Can be disabled entirely or adjusted per-server

### Target Loot Tables

The following seven loot tables receive Ancient Catalyst injection:

#### 1. **Ancient City Chests**
- **Table ID:** `minecraft:chests/ancient_city`
- **Location:** Ancient Cities (deep dark biome structures)
- **Context:** Dangerous end-game exploration, thematic for rare relics
- **Typical Contents:** Amethyst shards, sculk catalysts, enchanted books, diamonds
- **Rationale:** Ancient cities are among the most dangerous structures; an item that breaks anvil limits is valuable here

#### 2. **End City Treasure Chests**
- **Table ID:** `minecraft:chests/end_city_treasure`
- **Location:** End Cities (main treasure chests in the highest towers)
- **Context:** Late-game/post-dragon exploration
- **Typical Contents:** Diamonds, enchanted diamond gear, emeralds, iron ingots
- **Rationale:** End cities are the archetypal end-game treasure; perfect for a powerful crafting component

#### 3. **Stronghold Library Chests**
- **Table ID:** `minecraft:chests/stronghold_library`
- **Location:** Stronghold libraries (3 strongholds per world, multiple library rooms per stronghold)
- **Context:** Mid-to-late game, required for dragon access
- **Typical Contents:** Enchanted books (all enchantments possible), name tags, diamond gear
- **Rationale:** Libraries contain magical knowledge; an enchanting-related item fits thematically

#### 4. **Trial Chamber Reward Chests (Base)**
- **Table ID:** `minecraft:chests/trial_chambers/reward`
- **Location:** Trial chambers (1.21+ structure)
- **Context:** Combat challenge completion rewards
- **Typical Contents:** Enchanted gear, potions, rare items
- **Rationale:** Challenging combat encounters deserve powerful rewards

#### 5. **Trial Chamber Common Rewards**
- **Table ID:** `minecraft:chests/trial_chambers/reward_common`
- **Location:** Trial chamber common-tier chests
- **Context:** Lower-difficulty trial chamber rewards
- **Typical Contents:** Various enchanted items, basic ores
- **Rationale:** Accessible end-game challenges should have a chance at rare items

#### 6. **Trial Chamber Rare Rewards**
- **Table ID:** `minecraft:chests/trial_chambers/reward_rare`
- **Location:** Trial chamber rare-tier chests
- **Context:** Higher-difficulty trial chamber rewards
- **Typical Contents:** High-level enchanted gear, unique items
- **Rationale:** Rare rewards deserve rare crafting components

#### 7. **Trial Chamber Unique Rewards**
- **Table ID:** `minecraft:chests/trial_chambers/reward_unique`
- **Location:** Trial chamber unique-tier chests (boss rewards)
- **Context:** Maximum-difficulty trial chamber rewards
- **Typical Contents:** Legendary gear, one-of-a-kind items
- **Rationale:** The most exclusive rewards; perfect for an exclusive crafting item

### Drop Rate & Probability

**Configuration:**
- `ancientCatalystLootChance` (default: 0.05 = 5%)

**Calculation:**
- Each eligible chest has a **5% chance** to contain an Ancient Catalyst (per roll)
- If the condition passes, exactly **1 Ancient Catalyst** is added to the chest
- Multiple chests in the same structure roll independently

**Examples:**
- Single End City treasure chest: 5% chance to contain 1 Ancient Catalyst
- Stronghold with 4 library chests: ~18% chance of at least one Ancient Catalyst across all four
- Trial chamber with all 7 reward chests: ~30% chance of at least one Ancient Catalyst

**Server Configuration:**
To adjust drop rates globally, edit `config/enchantingplus.json`:
```json
"ancientCatalystLootChance": 0.05
```

Change the value (0.0 to 1.0):
- `0.0` — disables drops entirely
- `0.05` — 5% per chest (default)
- `0.10` — 10% per chest (more common)
- `0.25` — 25% per chest (generous)
- `1.0` — 100% per chest (guaranteed)

### Crafting Alternatives

Ancient Catalyst **cannot be crafted**. It is only obtainable through:
1. **Loot chests** (the primary method)
2. **Creative mode** (for administrators/testing)
3. **Commands** (e.g., `/give @s enchantingplus:ancient_catalyst`)

### Design Philosophy

The mod intentionally avoids adding a crafting recipe for Ancient Catalyst because:

1. **Artifact Scarcity:** Breaking anvil cost limits is powerful; limiting supply via exploration ensures players value the item
2. **Exploration Reward:** Encourages players to engage with end-game content (ancient cities, trial chambers, strongholds)
3. **Single-Use Consumption:** Each catalyst is consumed once, creating natural scarcity recycling
4. **Server Economy:** Prevents infinite catalyst generation via infinite crafting loops

This design keeps the ancient catalyst as a true **rare treasure**, not a routine crafting output.

### Loot Table Configuration (Advanced)

Server administrators can customize which loot tables receive injection by editing the source code at `src/main/java/com/enchantingplus/registry/ModLootTables.java`, modifying the `TARGETS` set:

```java
private static final Set<Identifier> TARGETS = Set.of(
    Identifier.ofVanilla("chests/ancient_city"),
    Identifier.ofVanilla("chests/end_city_treasure"),
    Identifier.ofVanilla("chests/stronghold_library"),
    Identifier.ofVanilla("chests/trial_chambers/reward"),
    Identifier.ofVanilla("chests/trial_chambers/reward_common"),
    Identifier.ofVanilla("chests/trial_chambers/reward_rare"),
    Identifier.ofVanilla("chests/trial_chambers/reward_unique")
);
```

**Custom Loot Tables:**
To add injection to other loot tables (e.g., custom datapack tables), add their Identifier to the set. For example:
```java
Identifier.of("mymod", "chests/my_treasure")
```

After editing, rebuild the mod with `./gradlew build`.

### Datapack Compatibility

The mod **respects datapack-overridden loot tables**:
- If a datapack provides its own version of `minecraft:chests/end_city_treasure`, the mod does NOT inject
- Datapack authors can prevent injection by including their own full table definition
- This ensures modpack creators and datapack authors maintain full control over loot distribution

### Drop Rates by Structure (Expected)

Based on the number of eligible chests per structure (default 5% chance per chest):

| Structure | Approx. Chests | Probability of ≥1 Drop | Expected Catalysts |
|-----------|----------------|------------------------|-------------------|
| **Ancient City** | 1–2 | 5–10% | 0.05–0.10 |
| **End City** | 1–3 | 5–14% | 0.05–0.15 |
| **Stronghold** | 4–8 (libraries) | 18–34% | 0.20–0.40 |
| **Trial Chamber** | 7 (rewards) | ~30% | 0.35 |

**Note:** These are statistical expectations, not guarantees. Individual worlds will vary based on RNG.

### Development & Testing

**Enable/Disable for Testing:**
```json
"ancientCatalystEnabled": false
```

Setting this to `false` in config disables both drops and functionality, useful for testing server behavior without the catalyst.

**Debug Logging:**
The mod logs when injection is registered:
```
[DEBUG] Registered Ancient Catalyst loot injection.
```

Check server logs after startup to confirm registration.

---

## Configuration

All mod settings are stored in `config/enchantingplus.json`. Default values are loaded on first launch.

### Available Options

```json
{
  "rerollCostLevels": 1,
  "lensDurability": 250,
  "lensRepairAmount": 25,
  "brewDuration": 180,
  "brewDurationLong": 480,
  "catalystMaxCharges": 10,
  "luckyBoostLevel1": 0.15,
  "luckyBoostLevel2": 0.30,
  "luckyBoostLevel3": 0.50,
  "luckyMaxPower": 30,
  "focusCatalystEnabled": true,
  "focusCatalystLevel": 30,
  "ancientCatalystEnabled": true,
  "ancientCatalystLootChance": 0.05
}
```

| Option | Default | Description |
|--------|---------|-------------|
| `rerollCostLevels` | 1 | XP levels required to reroll offers |
| `lensDurability` | 250 | Max durability of Enchantment Lens |
| `lensRepairAmount` | 25 | Durability restored per Amethyst Shard in anvil |
| `brewDuration` | 180 | Duration of potions in ticks (1200 = 1 minute) |
| `brewDurationLong` | 480 | Duration of long potions in ticks (9600 = 8 minutes) |
| `catalystMaxCharges` | 10 | Max charges per Catalyst |
| `luckyBoostLevel1` | 0.15 | Tier I boost multiplier (+15%) |
| `luckyBoostLevel2` | 0.30 | Tier II boost multiplier (+30%) |
| `luckyBoostLevel3` | 0.50 | Tier III boost multiplier (+50%) |
| `luckyMaxPower` | 30 | Ceiling for boosted enchanting power |
| `focusCatalystEnabled` | true | Enable/disable Focus Catalyst feature |
| `focusCatalystLevel` | 30 | Tier level for Focus Catalyst offers |
| `ancientCatalystEnabled` | true | Enable/disable Ancient Catalyst feature |
| `ancientCatalystLootChance` | 0.05 | Probability of Ancient Catalyst in loot (5%) |

---

## Advancements

Enchanting Plus adds four advancements to track player progress:

| Title | Description | Trigger |
|-------|-------------|---------|
| **Better Odds** | Reroll enchantment offers for the first time | Click the Reroll button once |
| **Arcane Vision** | Reveal hidden enchantments with the Enchantment Lens | Use Lens preview panel once |
| **Lucky Day** | Gain the Lucky Enchanter effect | Drink any tier of Lucky Enchanter potion |
| **Master Enchanter** | Enchant an item while under the Lucky Enchanter effect | Enchant while Tier III effect is active |

All advancements are located in the "Enchanting Plus" tab in the advancements screen.

---

## Brewing Recipes

### Potion Brewing

The mod registers all Lucky Enchanter potions through Fabric's brewing recipe system. The brewing chain is:

```
Awkward Potion + Catalyst
    ↓
Potion of Lucky Enchanter I
    ↓
+ Focus Catalyst
    ↓
Potion of Lucky Enchanter II
    ↓
+ Focus Catalyst
    ↓
Potion of Lucky Enchanter III
```

**Modifiers:**
- **Redstone** (to any potion) → extends duration to 8 minutes (Long variant)
- **Gunpowder** (to any potion) → creates splash variant
- **Dragon's Breath** (to splash potion) → creates lingering variant

**Vanilla Interactions:**
- Tipped arrows can be crafted with any potion
- All variants integrate seamlessly with vanilla brewing/tipping mechanics
- Works in potion cauldrons

---

## Item Details

### Enchantment Lens
- **Rarity:** Uncommon
- **Max Durability:** 250
- **Repair:** Amethyst Shards (25 durability per shard, anvil only)
- **Enchantable:** No
- **Tooltip:** "Hold in offhand at an enchanting table to reveal all enchantments."

### Catalyst
- **Rarity:** Rare
- **Charges:** 10 (configurable)
- **Charge Display:** "Charges: X/10"
- **Enchantable:** No
- **Tooltip:** Shows current charge count
- **Repairing:** Combine with another Catalyst in anvil to combine charges

### Focus Catalyst
- **Rarity:** Very Rare (pink/magenta color)
- **Glint:** Yes (enchantment shimmer effect)
- **Max Stack:** 1
- **Enchantable:** No
- **Tooltip:**
  - Line 1: "Concentrates magical energy."
  - Line 2: "All enchantment offers become maximum tier."

### Ancient Catalyst
- **Rarity:** Epic (gold/orange color)
- **Glint:** Yes
- **Max Stack:** 1
- **Enchantable:** No
- **Tooltip:**
  - Line 1: "Hold in your offhand while using an anvil."
  - Line 2: "Lifts the \"Too Expensive!\" limit."

---

## Server-Side Authority & Security

All mod logic is **server-authoritative**:

- **Enchantment Generation:** All offers are generated on the server using the server's RNG and registries
- **Boost Application:** Lucky Enchanter boost applied during server-side generation
- **Compatibility Checking:** Focus Catalyst compatibility filtering runs server-side
- **Fuel Consumption:** Catalyst charges and fuel depletion decided server-side
- **Cost Validation:** Reroll costs and ancient catalyst limits validated server-side

**Client-Side Only:**
- Rendering the preview panel
- Rendering the reroll button
- Visual feedback (button state, panel content)
- Effect syncing (vanilla mechanism, not mod-specific)

**Result:** Clients cannot manipulate enchantment generation, duplicate items, bypass costs, or force incompatible enchantments. The server decides all game-critical logic.

---

## Fuel Persistence

**Problem Solved:** Previously, enchanting fuel left in the table would disappear when closing the screen or reloading.

**Solution:** Fuel (Catalyst, Focus Catalyst, or Lapis Lazuli) is now persisted on the enchanting table's block entity:

1. When the table is opened, any stored fuel is loaded into the lapis slot
2. When the table is closed, the current fuel in the lapis slot is stored on the block entity
3. When the world reloads, the fuel is restored

**Behavior:**
- Multiple players can't open the same table simultaneously (fuel is cleared from the block entity while in use, then restored on close)
- If a block entity is destroyed or replaced, its stored fuel is dropped as an item
- Fuel survives world save/load

---

## Vanilla Integration

Enchanting Plus respects all vanilla Minecraft rules and systems:

- **Enchantment Max Levels:** Respects each enchantment's vanilla maximum (Sharpness caps at V, etc.)
- **Incompatibility Rules:** Uses vanilla's `Enchantment.canBeCombined()` for all compatibility checks
- **Loom & Anvil:** Enchanted items work normally in both looms and anvils
- **Crafting & Recipes:** Catalysts and lenses don't interfere with vanilla recipes
- **Enchantment Pools:** The pool of available enchantments is vanilla's full list, filtered by item type and existing enchantments
- **Experience Levels:** Reroll costs use vanilla experience level system
- **Advancements:** Registered as vanilla advancements (appear in main tab)
- **Loot Tables:** Ancient Catalyst injected into vanilla loot tables without replacing them

---

## Known Limitations

- **No Client-Side Bypass:** Clients cannot predict or modify enchantment rolls (intentional for security)
- **Catalyst Stack Size:** Catalyst items don't stack (charges are per-item, not per-stack)
- **Focus Catalyst Single-Use:** Each Focus Catalyst is consumed after one enchant (not reusable like Catalyst)
- **Potion Variants:** Long variants only extend duration (strength doesn't change)
- **Batch Enchanting:** Only one item can be enchanted at a time (vanilla limitation)

---

## Mod Dependencies

- **Fabric Loader:** 0.16.5+
- **Fabric API:** 0.115.0+1.21.1
- **Yarn Mappings:** 1.21.1+build.3
- **Java:** 21+

---

## File Structure

```
enchantingplus/
├── src/main/java/com/enchantingplus/
│   ├── EnchantingPlus.java                 (mod entry point)
│   ├── config/EnchantingPlusConfig.java    (configuration)
│   ├── item/                               (item implementations)
│   │   ├── CatalystItem.java
│   │   ├── FocusCatalystItem.java
│   │   └── AncientCatalystItem.java
│   ├── registry/                           (registrations)
│   │   ├── ModItems.java
│   │   ├── ModPotions.java
│   │   ├── ModEffects.java
│   │   ├── ModBrewing.java
│   │   ├── ModLootTables.java
│   │   └── ModItemGroups.java
│   ├── mixin/                              (game logic)
│   │   ├── EnchantmentScreenHandlerMixin.java  (core enchant boost)
│   │   ├── AnvilScreenHandlerMixin.java        (ancient catalyst)
│   │   ├── EnchantingTableBlockEntityMixin.java (fuel storage)
│   │   ├── EnchantingTableBlockMixin.java       (fuel drop on break)
│   │   ├── EnchantmentLapisSlotMixin.java       (lens repair)
│   │   └── LivingEntityEffectMixin.java         (auto-reroll on effect)
│   └── datagen/                            (data generation)
│       └── ModLanguageProvider.java
├── src/client/java/com/enchantingplus/
│   ├── client/                             (client rendering)
│   │   ├── PreviewPanel.java               (lens preview)
│   │   └── RerollButtonWidget.java         (reroll button)
│   └── mixin/client/
│       ├── EnchantmentScreenMixin.java     (GUI enlargement & button)
│       └── AnvilScreenMixin.java           (anvil cost cap display)
├── src/main/resources/assets/enchantingplus/
│   ├── lang/en_us.json                     (English translations)
│   ├── textures/item/                      (item textures)
│   ├── textures/gui/                       (GUI textures)
│   └── loot_tables/                        (ancient catalyst injection)
└── build.gradle                            (Gradle configuration)
```

---

## Command Reference

No custom commands are added by the mod. All features are accessible through normal gameplay:
- Enchanting table GUI (reroll button, preview panel)
- Anvil screen (ancient catalyst via offhand)
- Brewing stands (potion crafting)
- Configuration file (`config/enchantingplus.json`)

---

## Troubleshooting

### Reroll Button Doesn't Appear
- Ensure the mod jar is in the `mods/` folder
- Verify Fabric Loader is installed and up to date
- Check that `rerollCostLevels` is set to a valid value in config (default: 1)

### Preview Panel Not Showing
- Verify the Enchantment Lens is in your offhand (not main hand)
- Check that the lens has durability remaining
- Ensure `enchantingplus` mod is loaded (check modlist in game)

### Potions Don't Brew
- Verify `modPotions` are registered (check log for errors on startup)
- Ensure you're using the exact ingredients (Awkward + Catalyst, not other variants)
- Check brewing stand output — potions may take time to complete

### Ancient Catalyst Not Consumed in Anvil
- Verify ancient catalyst is in **offhand**, not elsewhere
- Check that the repair/combination would normally exceed the 40-level cap
- Confirm `ancientCatalystEnabled` is true in config

### Catalyst Doesn't Work as Fuel
- Place catalyst in the **lapis slot** (bottom-right of enchanting table)
- Verify catalyst has charges remaining (check tooltip)
- Ensure `catalystMaxCharges` is set to a positive value in config

---

## Version History

**1.0.0 (Initial Release)**
- All core features implemented: Enchantment Lens, Catalyst system, Lucky Enchanter potions, Reroll button, GUI enhancements
- Focus Catalyst with seed spreading and compatibility filtering
- Ancient Catalyst for bypassing anvil cost limits
- Fuel persistence on block entities
- Server-authoritative enchantment generation
- Lucky Enchanter best-of-N tier differentiation
- Four advancements for player progression
- Comprehensive configuration system

---

## Credits & Support

For bug reports, feature requests, or questions, please refer to the mod's repository or issue tracker.

---

**Enjoy enhanced enchanting!**
