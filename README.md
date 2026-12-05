# Hundred Recipes (Forge 1.20.1)

Mod id: `hundredrecipes` · package: `com.sriks.hundredrecipes`

## Crafting grid naming convention

![Crafting grid convention](docs/crafting-grid-convention.png)

Use these names when describing where an item goes in a recipe.

- **Columns** A, B, C run left to right. **Rows** 1, 2, 3 run top to bottom. `A1` is top-left, `B2` is the centre, `C3` is bottom-right.
- **Slot numbers** 1-9 also work: left to right, top to bottom (`A1`=1, `B1`=2, `C1`=3, `A2`=4 ... `C3`=9).
- **2x2 inventory grid** reuses `A1, B1, A2, B2`.
- **Output** slot is called `OUT`.
- **Ranges and lists:** `A1-C1` is the whole top row, `A1, B2, C3` is the diagonal.
- **"Anywhere" / "shapeless"** means any slot and order doesn't matter. If I don't name a slot, I mean shapeless.

### How a grid maps to recipe JSON

A shaped recipe's `pattern` is three rows, top to bottom, with three characters each, left to right:

```json
"pattern": [
  "XYZ",   // row 1: A1 B1 C1
  "XYZ",   // row 2: A2 B2 C2
  "XYZ"    // row 3: A3 B3 C3
]
```

A pattern can be smaller than 3x3, and then it can be placed anywhere in the grid. Say "exact position" if the recipe has to be in a specific slot. Vanilla can't enforce that, so those recipes use this mod's own `hundredrecipes:exact_grid` type (3x3 crafting table only, every item locked to its slot, see `ExactGridRecipe.java`).

## Items so far

| Item | How to get it |
|------|---------------|
| Bonito Flakes (`bonito_flakes`) | Shapeless: 1 cooked cod or cooked salmon, any slot. Edible: 0 hunger, 0.1 saturation. |
| Matcha (`matcha`) | 10% drop from breaking short or tall grass. No drop with shears or Silk Touch. Not edible. |
| Animal Rennet (`animal_rennet`) | Guaranteed drop (1) when a baby cow, goat or sheep dies. |
| Cheese (`cheese`) | Shapeless: 1 milk bucket + 1 animal rennet, any slot (the empty bucket comes back). Edible: same as raw cod (2 hunger, 0.1 saturation modifier). |
| Bucket of Boiling Water (`boiling_water_bucket`) | Smelt a water bucket in a furnace (200 ticks, no XP). Furnace only, not smoker or blast furnace. Stacks to 1. The empty bucket comes back when it's used in a crafting recipe. |
| Matcha Latte (`matcha_latte`) | 3x3 crafting table, exact slots: matcha in B1, milk bucket in B2, glass bottle in B3, sugar in A1 or C1. The empty bucket comes back. Drinkable: restores full health. |
| Chicken Kebab (`chicken_kebab`) | 3x3 crafting table, shaped: cooked chicken in any column of row 1, cooked chicken below it, stick below that. Restores 6 drumsticks (12 hunger points). |

## Project notes

- Source art lives in `Pixel Art/`. Copies used by the mod go in `src/main/resources/assets/hundredrecipes/textures/item/`.
- Recipes go in `src/main/resources/data/hundredrecipes/recipes/`.
- Build with JDK 17: `JAVA_HOME=C:/Users/sriks/.jdks/corretto-17.0.11 ./gradlew build` (or `runClient` to test).
