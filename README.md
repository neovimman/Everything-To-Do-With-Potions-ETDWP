# **Everything To Do With Potions** `ETDWP`
_Creator: `neovimMan`_

_Platform: `Minecraft Java Edition 26.x & 1.21.x (Paper only)`_

_Latest Version: `1.1.0`_

_This is a plugin that modifies certain vanilla potion / brewing behaviors to fit your server's needs._

## Behavior 1: Extend Potent Durations

**What it does:** `Extends potent / upgraded potion durations`

- `Increases the duration of the configured level-II ("potent") potions to a specified value`
  - For example, a Strength-2 potion's duration is capped at `1:30` in vanilla. Behavior 1 allows you to increase (or decrease) that duration as you please.
    - By default `strength-2`, `speed-2`, and `weaving` potions' durations are increased to `8:00`.
  - Built on the vanilla `minecraft:potion_duration_scale` component, so the tooltip and the applied effect always agree and the potion still brews into splash/lingering forms.
  - Custom effects added by other plugins are kept; vanilla scales them together with the base effect.
  - Instant-only potions (`strong_healing`, `strong_harming`) have no duration and are ignored with a warning if listed.

## Behavior 2: Potion Disabler

**What it does:** `Completely disables certain potions so that they can no longer be brewed, and any existing copies or drops cannot be drunk or thrown.`

- Add any potions that you desire to be disabled via the `config.yml`. You can add any type of potion, whether it be `potent`, `long` (duration increased), or base.
- Partial brews: if only some of the bottles in a brew are disabled, the brew proceeds and only the disabled bottles are left unbrewed. If every bottle is disabled, the brew is cancelled and the ingredient is kept, so a fed brewing stand may keep bubbling until the ingredient runs out.

## Behavior 3: Potion Potency Disabler

**What it does:** `Completely disables desired potion types that are potent / upgraded from being brewed, drank, or thrown.`

- Completely disables the level-II `potent` version of the listed potions: they can no longer be brewed, and existing copies can no longer be drunk or thrown. The base and long versions are left untouched.
- Only `strong_*` keys are accepted here; use Behavior 2 for base or long variants.

## Behavior 4: Potion Stacker

**What it does:** `Allows specified potion types to be stacked to a certain number past the vanilla value of 1.`

- This includes all potion types, whether `potent`, `long`, or base.
- Stack sizes are applied to pre-existing items on the next sweep (within about 30 seconds, or immediately on reload/chunk load). Removing a key reverts the component, but stacks that already contain more than one potion keep their current count until they are split up.

## Behavior 5: Brew Speed

**What it does:** `Allows you to modify the vanilla brewing time.`

- This is 20s by default, and you can increase it or decrease it.
- The multiplier is applied every time a brewing stand starts a brew, so continuously fed stands (hopper/dropper farms) stay fast on every cycle.
- Lingering potions: the area effect cloud vanilla creates uses only 25% of the potion's duration. A configured `8:00` duration becomes about `2:00` in the cloud; this is vanilla behavior, not a plugin bug.

## Notes and limitations

- **Paper only.** The plugin uses Paper's data-component API and will not load on Spigot.
- Potions with no base type (uncraftable / custom-only potions created by commands or other plugins) cannot be matched by any behavior.
- This plugin manages the `minecraft:potion_duration_scale` and `minecraft:max_stack_size` components on potion items that match the configured keys. Removing a key, or disabling the behavior, strips those components again on the next sweep.

## config.yml

```yaml
# ============================================================================
#  Everything To Do With Potions — config.yml
#  Creator: neovimMan
#  Platform: Minecraft Java Edition 26.x and 1.21.x (Paper only)
#
#  Reload changes at runtime with:  /etdwp reload
#  Show the loaded settings with:   /etdwp info
#
#  This plugin manages the `minecraft:potion_duration_scale` and
#  `minecraft:max_stack_size` components on potion items that match the
#  configured keys. Removing a key strips those components on the next sweep.
# ============================================================================

# ----------------------------------------------------------------------------
#  POTION ID FORMAT  (used by all behaviors)
# ----------------------------------------------------------------------------
#  A potion is identified by its registry key, the id stored in the item's
#  `minecraft:potion_contents` data component. It follows one of three forms:
#
#      <effect>          base potion                 e.g. strength
#      long_<effect>     redstone-extended version   e.g. long_strength
#      strong_<effect>   level-II "potent" version   e.g. strong_strength
#
#  One key covers ALL forms of that potion at once: regular, splash, and
#  lingering.
#
#  Friendly forms are also accepted, e.g. "Strength II", "strength 2", or
#  "speed:2" all map to the strong_<effect> key.
#
#  'all_<effect>' matches EVERY variant of that effect: base, long, and
#  strong. For example, 'all_strength' covers strength, long_strength, and
#  strong_strength.
#
#  Available <effect> keys:
#      strength  swiftness  slowness  leaping  poison  regeneration
#      healing   harming    weakness  night_vision  invisibility
#      water_breathing  fire_resistance  slow_falling  luck  turtle_master
#      infested  oozing  weaving  wind_charged
#
#  Potions with a base variant only (no long, no strong):
#      infested  oozing  weaving  wind_charged  luck
#
#  Potions with a potent (strong) variant:
#      strong_harming  strong_healing  strong_leaping  strong_poison
#      strong_regeneration  strong_slowness  strong_strength  strong_swiftness
#      strong_turtle_master
#
#  Notes:
#  - Potions with no base type (uncraftable / custom-only potions created by
#    commands or other plugins) cannot be matched by any behavior.
#  - Lingering potions: the area effect cloud vanilla creates applies only
#    25% of the potion's duration. A configured 8:00 duration becomes about
#    2:00 in the cloud; this is vanilla behavior, not a plugin bug.
#  - Custom effects added by other plugins are kept. Vanilla scales them
#    together with the base potion effects.
# ----------------------------------------------------------------------------

# ----------------------------------------------------------------------------
#  BEHAVIOR 1: Extend potent potion durations
#  Increases the duration of the configured level-II ("potent") potions to the
#  value below, equivalent to how long that potion would last if brewed with
#  redstone instead.
# ----------------------------------------------------------------------------
behavior-1-extend-potent-durations:
  enabled: true

  # New duration for every potion listed below. Format as mm:ss ("8:00") or a
  # plain number of seconds (480). Must be between 0:01 and 24:00:00.
  # Default: 8:00.
  potent-potion-duration: "8:00"

  # Potions whose duration is extended to `potent-potion-duration`.
  # By default only Strength II, Speed II, and Weaving are set.
  # Weaving has no level-II form, so it is listed by its base key.
  #
  # Instant-only potions (strong_healing, strong_harming) have no duration to
  # extend, so they are ignored with a warning if listed.
  #
  # To add more, append keys such as:
  #     strong_poison
  #     strong_regeneration
  #     strong_leaping
  #     Strength II            (friendly form, maps to strong_strength)
  #     all_strength           (all strength variants: strength, long_strength,
  #                             and strong_strength)
  extended-potions:
    - strong_strength
    - strong_swiftness
    - weaving

# ----------------------------------------------------------------------------
#  BEHAVIOR 2: Potion Disabler
#  Completely disables the listed potions: they can no longer be brewed, and
#  any existing copies can no longer be drunk or thrown.
#
#  Partial brews: if only some of the bottles in a brew are disabled, the
#  brew proceeds and only the disabled bottles are left unbrewed. If every
#  bottle is disabled, the brew is cancelled and the ingredient is kept, so a
#  fed brewing stand keeps bubbling until the ingredient runs out.
# ----------------------------------------------------------------------------
behavior-2-potion-disabler:
  enabled: true

  # Potion keys to fully disable. Empty by default.
  #
  # To add a key to the list, remove the brackets '[]', press 'enter' to add a line,
  # press 'tab' to indent, add a dash '-', a space ' ', and then the potion key.
  #
  # Examples:
  #     disabled-potions:
  #       - strong_strength
  #       - long_poison
  #       - infested
  #       - all_harming         (all harming variants)
  disabled-potions: []

# ----------------------------------------------------------------------------
#  BEHAVIOR 3: Potion Potency Disabler
#  Completely disables the listed level-II ("potent") potions: they can no
#  longer be brewed, and any existing copies can no longer be drunk or thrown.
#  The base and long versions are left untouched.
#
#  Only strong_* keys are accepted here; use Behavior 2 to disable base or
#  long variants. The same partial-brew rule as Behavior 2 applies.
# ----------------------------------------------------------------------------
behavior-3-potion-potency-disabler:
  enabled: true

  # Potent (strong_*) potion keys to disable. Empty by default.
  #
  # To add a key to the list, remove the brackets '[]', press 'enter' to add a line,
  # press 'tab' to indent, add a dash '-', a space ' ', and then the potion key.
  #
  # Examples:
  #     disabled-potent-potions:
  #       - strong_strength
  #       - strong_swiftness
  #       - all_strength      (expands to strong_strength here)
  disabled-potent-potions: []

# ----------------------------------------------------------------------------
#  BEHAVIOR 4: Potion Stacker
#  Allows the listed potions to stack above vanilla's limit of 1.
#
#  Stack sizes are applied to existing items on the next sweep (within about
#  30 seconds or on the next reload/chunk load). Removing a key reverts the
#  component, but stacks that already contain more than one potion keep their
#  current count until they are split up.
# ----------------------------------------------------------------------------
behavior-4-potion-stacker:
  enabled: true

  # Map of potion key -> maximum stack size (1-99).
  #
  # To add a key to the map, remove the braces '{}', press 'enter' to add a line,
  # press 'tab' to indent, then the potion key, followed by a colon ':', and
  # finally the desired stack size.
  #
  # Examples:
  #     stack-sizes:
  #       strong_strength: 16
  #       weaving: 64
  #       swiftness: 8
  #       Speed II: 16        (friendly form, maps to strong_swiftness)
  stack-sizes: {}

# ----------------------------------------------------------------------------
#  BEHAVIOR 5: Brew Speed
#  Changes how fast the brewing stand finishes each brewing operation. The
#  multiplier is applied every time a stand starts a brew, so continuously
#  fed brewing stands (hopper/dropper farms) stay fast on every cycle.
# ----------------------------------------------------------------------------
behavior-5-brew-speed:
  enabled: true

  # Multiplier applied to the vanilla 20-second brew time (must be greater
  # than 0 and at most 100).
  #   1.0  = vanilla (20s)
  #   1.5  = 1.5x faster (~13.3s)
  #   2.0  = twice as fast (10s)
  #   0.5  = half speed (40s)
  brew-speed-multiplier: 1.0
```