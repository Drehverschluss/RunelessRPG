<p align="center">
  <img src="docs/images/banner.png" alt="RunelessRPG">
</p>

<h1 align="center">RunelessRPG</h1>

<p align="center">
  <img alt="Minecraft 1.21.1" src="https://img.shields.io/badge/Minecraft-1.21.1-5b8731">
  <img alt="NeoForge" src="https://img.shields.io/badge/NeoForge-21.1-e68c37">
  <img alt="License MIT" src="https://img.shields.io/badge/License-MIT-blue">
</p>

🔮 **Spell Engine without runes.** RunelessRPG is a NeoForge mod for Minecraft 1.21.1 (Java 21) that gives every
player a mana pool and makes Spell Engine spells, class skills and weapon skills cost mana instead of runes. Mana comes
back over time, gear, enchantments, potions and affixes make the pool bigger, and a mana display sits next to the
hotbar, docked at Miki's Fantasy HUD when it is installed.

> **Client & Server required.** Mana, costs and the mana display need the mod on the server and on every client, in
> the same version.
>
> **Spell Engine required, everything else optional.** Curios API, Miki's Fantasy HUD, Apotheosis and the RPG Series
> class mods are picked up when they are installed.
>
> **Built for pack developers.** Base values, the cost per spell tier, categories, multipliers and the mana mode are
> config options; categories are spell tags; single spells can get their own cost from a datapack. The full
> documentation is in the [wiki](https://github.com/Drehverschluss/RunelessRPG/wiki).

## Screenshots

![Mana display at Miki's Fantasy HUD](docs/images/overview.png)

| | |
|---|---|
| ![Spell tooltip with mana cost](docs/images/tooltip-spell-costs.png) | ![Layout editor](docs/images/hud-editor.png) |
| ![Attributes on gear](docs/images/tooltip-attributes.png) | ![Mana potions](docs/images/potion-effects.png) |
| ![Mana orbs on the ground](docs/images/mana-orbs.png) | ![Potion of Mana Harvest](docs/images/tooltip-potion-mana-harvest.png) |
| ![Rings and amulets](docs/images/jewelry.png) | ![Set tooltip](docs/images/tooltip-jewelry-set.png) |

## How it works

RunelessRPG hooks into Spell Engine's cost check (`Ammo.ammoForSpell`) on client and server: for every spell it
handles, the rune cost is replaced by a mana cost, and the cast is blocked when the mana is too low. The mana is taken
when Spell Engine finishes the cast, or tick by tick for channeled spells. Other cost items (arrows) stay as they are.

Which spells cost mana is decided by spell tags (`#runelessrpg:cost/*`) and by Spell Engine's rune cost; the amount
comes from a table of costs per spell tier times a multiplier per category, or from a datapack value. The current mana
is stored with the player and sent to the client, so the client can check casts and show costs in the tooltip before
anything is sent to the server.

## Installation

1. Install NeoForge `21.1` for Minecraft `1.21.1`.
2. Install Spell Engine (it brings Spell Power, Cloth Config and playerAnimator).
3. Put `runelessrpg-0.5.0.jar` into the `mods` folder of the **server and of every client**.
4. Optional: install any of the mods below; RunelessRPG picks them up automatically.

| Mod | Tested version | Needed |
|---|---|---|
| Spell Engine | `1.10.9+1.21.1` | **required** (`1.10.0` or newer) |
| Spell Power | `1.6.0+1.21.1` | required by Spell Engine |
| Miki's Fantasy HUD | `1.0.8` | optional (mana display docks at its diamonds) |
| Apotheosis | `1.21.1-8.9.0` | optional (six affixes, own affix type) |
| Apothic Attributes | `1.21.1-2.11.0` | optional (comes with Apotheosis) |
| Placebo | `1.21.1-9.9.4` | optional (comes with Apotheosis) |
| Curios API | `9.5.1+1.21.1` | optional (rings, amulets and sets; also Accessories `1.1.0-beta.54` with its Curios compatibility layer `0.1.13`) |
| Jewelry (RPG Series) | `2.5.1+1.21.1` | optional (the rings and amulets drop with its jewelry) |
| Gearscope | `0.3.0` | optional (shows the attribute icons) |
| Runes | `1.3.2+1.21.1` | optional (rune costs are recognized by its tag) |
| Wizards, Paladins & Priests, Rogues & Warriors, Archers | `3.1.3` | optional (their spells and skills cost mana) |

## What it does

### Mana and costs

Every player has `runelessrpg:max_mana` (20) and `runelessrpg:mana_regen` (0.5 per second). Spells cost the value of
their tier in a cost table (4, 5, 7, 10, 14, 18), times 1.0 for spells, 0.75 for class skills and 0.5 for weapon
skills, times the player's Mana Cost (never below 50 %). Built-in factors balance the RPG Series wizard schools
(Frostbolt and Lightning Bolt × 0.7, the channeled Arcane, Fire and Frost spells × 1.5 or × 2). Spells that cannot be paid are not cast; Spell Engine shows
"missing Mana" and the bar flashes. Debt modes and the Potion of Borrowed Power allow casting below 0. Runes are never
consumed, arrows are. More: [Wiki → Spell costs](https://github.com/Drehverschluss/RunelessRPG/wiki/Spell-Costs),
[Wiki → Mana and attributes](https://github.com/Drehverschluss/RunelessRPG/wiki/Mana-and-Attributes).

### Channeled spells

Channeled spells (Arcane Beam, Blizzard, Whirlwind …) pay tick by tick: stopping early is cheaper, running out of mana
ends the channel. Interrupting a channel by switching items still sets its cooldown. Two other modes pay everything at
the start or at the end. More: [Wiki → Spell costs](https://github.com/Drehverschluss/RunelessRPG/wiki/Spell-Costs#channeled-spells).

### Overcharge and leech

Overcharge makes spells cost more and deal more damage and healing (+20 % cost = +10 % damage by default); summons and
spell clouds keep the bonus they were paid with. Mana Leech turns weapon damage into mana, Spell Mana Leech the damage
of direct spell hits; further targets in the same tick give less, overkill and summons give nothing. Weapon leech gives
at most 2.5 mana per second (configurable). More:
[Wiki → Overcharge and leech](https://github.com/Drehverschluss/RunelessRPG/wiki/Overcharge-and-Leech).

### Mana HUD

Six styles (thin bar, framed bar, vertical bar, half diamond and band at Miki's diamonds), nine screen anchors plus four
anchors at Miki's HUD that follow its scaling, a layout editor (drag, scroll, right click), its own mana number with
automatic fitting, a red flash when mana is missing and a hover tooltip. More:
[Wiki → Mana HUD](https://github.com/Drehverschluss/RunelessRPG/wiki/Mana-HUD).

### Enchantments and potions

Seven enchantments for armor and spell weapons (Max Mana, regeneration, Mana Cost, Overcharge) and two loot-only leech
enchantments, Mana-Thirsty for weapons and Resonant for spell weapons. Potions of Mana I/II (with a short Mana Sickness
that makes the next potion weaker; lingering clouds give a little each second without it), Magical Stability (−15 % Mana Cost) and Borrowed Power (cast into debt, backlash
damage in percent of max health when it ends in debt), with configurable brewing ingredients. The potion tooltips
explain each effect with the values from the server config. Spell Engine's Spell Infinity lowers mana costs. More:
[Wiki → Enchantments](https://github.com/Drehverschluss/RunelessRPG/wiki/Enchantments),
[Wiki → Potions](https://github.com/Drehverschluss/RunelessRPG/wiki/Potions).

### Mana orbs

With the Potion of Mana Harvest, monsters you kill drop blue mana orbs (50 % chance per potion level), and hits on
bosses create orbs on free ground near you (10 % per level, at most one every 3 seconds). An orb restores 3 % of max
mana to whoever picks it up; orbs stay on the ground for 30 seconds and do not fly to players. Up to 5 orbs merge into
one bigger orb, and a touch takes the whole orb at once (5 × 3 % = 15 %), so you see what an orb is worth and decide
whether to take it or leave it to a team mate. Full orbs sparkle gold and pulse gently. Several kills in the same tick
(area spells) give fewer orbs. Without the potion no orbs drop by default; packs can switch on a base chance, per-mob
values and boss tags. More: [Wiki → Mana Orbs](https://github.com/Drehverschluss/RunelessRPG/wiki/Mana-Orbs).

### Rings, amulets and sets

With Curios API there are four unique rings and amulets, for example the Wellspring Band with +20 % Max Mana, and two sets
of a ring and an amulet. **Ascendant**: every spell you cast adds a charge (up to 5) that gives +8 % Overcharge; the
charges are gone 4 seconds after your last cast. **Bloodprice**: missing mana is paid with health, 1 health per 2 mana,
down to 30 %. Every piece can be worn only once, only one set bonus is active at a time, and all of them are loot only.
Without Curios API the items do not exist. More:
[Wiki → Jewelry and sets](https://github.com/Drehverschluss/RunelessRPG/wiki/Jewelry-and-Sets).

### Apotheosis

With Apotheosis, six affixes for the six attributes; the spell weapon affixes only roll on spell weapons thanks to an
own affix type `runelessrpg:attribute` with item filters. If a future Apotheosis version breaks the integration, it is
switched off with one warning and the rest keeps working. More:
[Wiki → Apotheosis affixes](https://github.com/Drehverschluss/RunelessRPG/wiki/Apotheosis-Affixes).

## Configuration

| File | Section | Most important options |
|---|---|---|
| `runelessrpg-server.toml` | `mana` | `baseMaxMana` (20), `baseManaRegen` (0.5) |
| | `casting` | `manaMode` (`FULL_COST` / `DEBT` / `DEBT_LIMIT`), `minManaCostPercent` (50), `creativeFreeCasting` |
| | `costs` | `tierCosts`, `*Enabled` and `*Multiplier` per category |
| | `channel` | `channelCostMode` (`DRAIN` / `START` / `END`), `cooldownOnChannelAbort` |
| | `overcharge`, `mana_leech`, `spell_infinity`, `potions` | Factors and values of these features |
| | `mana_orbs` | `enabled`, `orbManaPercent` (3), `maxOrbsPerStack` (5), `killBaseChancePercent` (0), `killChancePercentPerLevel` (50), `bossHitChancePercentPerLevel` (10), `bossHitCooldownSeconds` (3) |
| `runelessrpg-jewelry-server.toml` (only with Curios API) | one per item, `ascendant_set`, `bloodprice_set`, `loot` | Values of the rings and amulets, `maxCharges` (5), `overchargePercentPerCharge` (8), `chargeSeconds` (4), `manaPerHealth` (2), `minHealthPercent` (30), loot `mode` (`AUTO` / `ALWAYS` / `OFF`), tables and chances |
| `runelessrpg-common.toml` | `brewing` | Brewing ingredients |
| `runelessrpg-client.toml` | `hud`, `text`, `flash`, `mana_orbs` | Style, anchor, offsets, scale, colors, mana number, flash, `fullOrbEffect` (`BOTH` / `SPARKLES` / `PULSE` / `NONE`) |

The server configs are sent to the clients and apply while the game runs. All options:
[Wiki → Configuration](https://github.com/Drehverschluss/RunelessRPG/wiki/Configuration).

## Data-driven customization

| Path | Content |
|---|---|
| `data/<ns>/tags/spell/` → `runelessrpg:cost/spells`, `class_skills`, `weapon_skills`, `item_abilities`, `free` | Which spell belongs to which cost category |
| `data/<ns>/runelessrpg/spell_costs/*.json` | Fixed cost (`"costs"`) or factor on the tier cost (`"factors"`) per spell |
| `data/runelessrpg/runelessrpg/spell_costs/rpg_series.json` | Built-in factors for the RPG Series; a datapack file with the same path replaces it |
| `data/runelessrpg/tags/item/enchantable/armor.json`, `magic_weapon.json`, `weapon.json` | Items for the enchantments and the spell weapon affixes |
| `data/runelessrpg/tags/damage_type/mana_leech/weapon_damage.json` | Damage types that count for Mana Leech |
| `data/runelessrpg/tags/entity_type/no_mana_leech.json` | Entities that never give mana |
| `data/<ns>/runelessrpg/mana_orbs/*.json` | Mana orb chance factor, count and base chance per mob or entity tag |
| `data/runelessrpg/tags/entity_type/no_mana_orbs.json`, `mana_orb_bosses.json` | Mobs that never drop orbs; bosses (orbs from hits, contains `#c:bosses`) |
| `data/runelessrpg/tags/damage_type/mana_orbs/ignored_damage.json` | Damage types that never create orbs from boss hits (thorns) |
| `data/runelessrpg/tags/item/jewelry/uniques.json`, `set_pieces.json` | Rings and amulets in the RPG Series loot tags and in RunelessRPG's own loot |
| `data/runelessrpg/enchantment/*.json`, `data/runelessrpg/affixes/**` | Enchantments and Apotheosis affixes |
| `config/runelessrpg/spell_costs_report.json` | Generated overview of all spells with category and base cost |

More: [Wiki → Datapacks and tags](https://github.com/Drehverschluss/RunelessRPG/wiki/Datapacks-and-Tags). Commands:
`/runelessrpg mana`, `/runelessrpg cost`, `/runelessrpg report`
([Wiki → Commands](https://github.com/Drehverschluss/RunelessRPG/wiki/Commands)); API and events for other mods and
KubeJS: [Wiki → API and events](https://github.com/Drehverschluss/RunelessRPG/wiki/API-and-Events).

## Mod compatibility

- **Spell Engine**: every spell that costs runes costs mana; class and weapon skills through the bundled tags. Spells
  cast by summons and mobs never cost anything.
- **Miki's Fantasy HUD**: four docking anchors, two styles made for its diamonds, drawn behind its artwork with the
  number in front.
- **Curios API**, or Accessories with its Curios compatibility layer: rings, amulets and sets. RunelessRPG gives the player
  one ring and one necklace slot.
- **Jewelry (RPG Series)**: the rings and amulets are in the RPG Series loot tags; without it they have their own loot.
- **Ranged Weapon API**: attack speed and attack damage on the rings also count for bows and crossbows.
- **Apotheosis**: six affixes and the affix type `runelessrpg:attribute`, guarded by the load condition
  `runelessrpg:apotheosis_integration`.
- **RPG Series equipment configs, Dungeon Difficulty, KubeJS**: the attributes are normal attributes; examples in
  [Wiki → Pack integration](https://github.com/Drehverschluss/RunelessRPG/wiki/Pack-Integration).
- **Gearscope** shows the attribute icons.
- **Boss mods**: bosses in `#c:bosses` (Cataclysm, Bosses of Mass Destruction, Mowzie's Mobs, vanilla) use the boss
  rules for mana orbs automatically; others can be added to `#runelessrpg:mana_orb_bosses`.
- **Just Enough Effect Descriptions (JEED)** shows short descriptions of all effects.
- **Other mana systems**: since 0.4.0 an experimental API lets another mod share one mana pool with RunelessRPG
  (replaceable storage, debt account, cost helpers, Spell Mana Leech for its spells, display unit), see
  [Wiki → API and events](https://github.com/Drehverschluss/RunelessRPG/wiki/API-and-Events#other-mana-systems). Since 0.4.1 it also gives the overcharge cost factor and bonus for their spells.
- **RunelessRPG Mana Bridge** uses this API to share one mana pool with Iron's Spells 'n Spellbooks and Ars Nouveau; the pack chooses which mod leads: [CurseForge](https://www.curseforge.com/minecraft/mc-mods/runelessrpg-mana-bridge), [GitHub](https://github.com/Drehverschluss/RunelessRPG-Mana-Bridge), [Wiki](https://github.com/Drehverschluss/RunelessRPG-Mana-Bridge/wiki).

## Project layout

| Package | Content |
|---|---|
| `com.drehverschluss.runelessrpg` | `RunelessRPG` (common entry point) and `RunelessRPGClient` (client entry point) |
| `api` | `RunelessApi`, `ManaCostEvent`, `ManaChangeEvent`, `ManaCategory` |
| `attribute` | The six attributes |
| `mana` | Mana attachment, `ManaManager`, login / respawn / regeneration |
| `cost` | Categories, cost calculation, cast check, channeled spells, datapack costs, cost report |
| `impact` | Overcharge, Mana Leech and Spell Mana Leech, origin of spell hits |
| `potion` | Effects, potions, brewing, Borrowed Power |
| `orb` | Mana orb entity, drop rules for kills and boss hits, per-mob data files |
| `jewelry` | Rings, amulets, set bonuses, their config and loot |
| `item` | The placeholder item `runelessrpg:mana` (shown as the missing item) |
| `config` | Server and common config |
| `command` | `/runelessrpg` |
| `network` | Payloads and their registration |
| `client`, `client.hud`, `client.screen`, `client.config` | Tooltips, mana display, mana number, layout editor, client config, mana orb look and sparkles |
| `compat.*` | Apotheosis and Curios integration; only loaded when the mod is installed |
| `mixin` | Spell Engine and vanilla hooks (no `@Overwrite`, no `@Redirect`) |
| `util` | Cost formatting |

## Development

Requires Java 21.

- Spell Engine and Spell Power are compiled against from the Modrinth Maven (`maven.modrinth:*`), Apotheosis, Apothic
  Attributes and Placebo from the Shadows of Fire Maven, Curios API from the Modrinth Maven. No local jars are needed to build.
- For the dev runs, every jar in `libs/test/` (git-ignored) is added via `localRuntime`, so `runClient` and `runServer`
  behave like the target modpack. Put Spell Engine and the mods you want to test with there; jars in subfolders are not
  loaded.

```
./gradlew build        # jar in build/libs
./gradlew runClient    # dev client (game directory run/)
./gradlew runServer    # dev dedicated server (game directory run/, accept the EULA on first start)
```

### Testing

1. `runClient` with Spell Engine and Wizards in `libs/test/`: a wand's tooltip shows "Mana: 4" for Fireball, no rune
   line. Cast it; the mana goes down by 4 and comes back at 0.5 per second.
2. `/runelessrpg mana @s set 2` and cast Fireball: it is not cast, "Mana" is shown as missing and the bar flashes.
3. Channel Arcane Beam and release it early: only the channeled part is paid. Switch items while channeling: the
   cooldown is still set.
4. `/runelessrpg cost wizards:fireball`, `/runelessrpg cost wizards:frostbolt` (`tier 1: 5 × 0.7 = 3.5 (BUILTIN)`) and
   `/runelessrpg report` (file in `config/runelessrpg/`).
5. Put on gear with `runelessrpg:max_mana`, set mana above the base, relog and die: the mana is kept on relog and full
   after respawn.
6. Bind *Edit HUD Layout*, move and scale the bar and the number, restart: the layout is kept.
7. Brew a Potion of Mana (Awkward Potion + Lapis Lazuli) and drink it twice: the second one restores a quarter while
   Mana Sickness is active.
8. With Apotheosis, Apothic Attributes and Placebo in `libs/test/`: affixed armor and staffs can roll the RunelessRPG
   affixes; staffs never get Mana Leech, swords never get the spell weapon affixes.
9. With Curios API in `libs/test/`: put on both Bloodprice pieces, `/runelessrpg mana @s set 0` and cast Fireball: it costs
   2 health. A second Wellspring Band cannot be put on next to the first one.
10. `runServer` and connect with `runClient` (multiplayer, `localhost`).

## License and credits

MIT, see [LICENSE](LICENSE). Credits and licenses of everything RunelessRPG uses or refers to are in
[CREDITS.md](CREDITS.md).

- The mana item texture and the effect icons are from [RPGMana](https://github.com/cleannrooster/rpgmana) by
  cleannrooster (MIT License, see [CREDITS.md](CREDITS.md)), which was also the idea source for several enchantments and potions (own implementation,
  no code used).
- The attribute icons are my own work.
- The idea of the generated cost report is inspired by Savaru's Mana.
- RunelessRPG is an unofficial add-on and not affiliated with Spell Engine, Miki's Fantasy HUD, Apotheosis or any of
  the other mods.
- Bug reports and suggestions: [issue tracker](https://github.com/Drehverschluss/RunelessRPG/issues).
