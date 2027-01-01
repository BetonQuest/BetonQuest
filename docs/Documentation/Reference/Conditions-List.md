---
icon: octicons/question-16
tags:
  - Condition
search:
  boost: 2
---
# Conditions List

## `Advancement`

__Context__: @snippet:condition-meta:online@  
__Syntax__: `advancement <name>`  
__Description__: Whether the player has the specified advancement.

| Parameter        | Type     | Explanation                                                                                                                                                                                                                                                           |
|------------------|----------|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| name<br>[String] | Required | The advancement key to check against. The namespace can be omitted for the `minecraft` default namespace. The name must be in the format as configured on your server. [List of all vanilla advancements](https://minecraft.wiki/w/Advancement#List_of_advancements). |

```YAML title="Examples"
conditions:
  killedAllMobs: "advancement adventure/kill_all_mobs"
  killedAMob: "advancement minecraft:adventure/kill_a_mob"
```

## `And`

__Context__: @snippet:condition-meta:independent@  
__Syntax__: `and <conditions>`  
__Description__: The conjunction of the specified conditions.

This means that every condition has to be met in order for conjunction to be true.
Used only in complex alternatives, because conditions generally work as conjunction.
Instruction string is exactly the same as in `alternative`.

| Parameter                                                                  | Type     | Explanation                                                                          |
|----------------------------------------------------------------------------|----------|--------------------------------------------------------------------------------------|
| conditions<br>List[[Identifier]](./Definition-Encyclopedia.md#identifiers) | Required | The conditions to combine, separated by commas. A condition can be negated with `!`. |

```YAML title="Examples"
conditions:
  hasArmor: "and has_helmet,has_chestplate,has_leggings,has_boots"
```

## `Armor`

__Context__: @snippet:condition-meta:online@  
__Syntax__: `armor <item> [slots]`  
__Description__: Whether the player is wearing the specified armor specified in the _items_ section.

If specific `slots` are given, only the specified [EquipmentSlots](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/inventory/EquipmentSlot.html)
are checked instead of the whole equipment.

| Parameter                           | Type               | Explanation                                      |
|-------------------------------------|--------------------|--------------------------------------------------|
| item <br>[Item]                     | Required           | The items with their optional amounts.           |
| slots <br>List[PlayerEquipmentSlot] | Optional <br>[ALL] | The equipment slots in which the item should be. |

```YAML title="Examples"
conditions:
  armorHelmet: "armor helmet_of_concrete"
  legsAreFree: "armor air slots:legs,feet" #(1)!
```

1. `air: simple AIR`

## `Biome`

__Context__: @snippet:condition-meta:online@  
__Syntax__: `biome <biome>`  
__Description__: Whether the player is in the specified biome.

The only argument is the [biome type](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/block/Biome.html).

| Parameter        | Type     | Explanation                      |
|------------------|----------|----------------------------------|
| biome<br>[Biome] | Required | The biome the player must be in. |

```YAML title="Examples"
conditions:
  inSavannaRock: "biome savanna_rock"
```

## `ChestItem`

__Context__: @snippet:condition-meta:independent@  
__Syntax__: `chestitem <location> <items>`  
__Description__: Whether the specified items are in the specified chest.

If there is no chest at specified location the condition won't be met.

| Parameter                                                                      | Type     | Explanation                          |
|--------------------------------------------------------------------------------|----------|--------------------------------------|
| location<br>[[Location]](./Definition-Encyclopedia.md#unified-location-format) | Required | The location of the chest to check.  |
| items<br>List[Item]                                                            | Required | The items that must be in the chest. |

```YAML title="Examples"
conditions:
  emeraldsInChest: "chestitem 100;200;300;world emerald:5,sword"
```

## `Conversation`

__Context__: @snippet:condition-meta:online-offline@  
__Syntax__: `conversation <conversation>`  
__Description__: Whether the conversation has an available starting option.

If no starting option has a condition that returns true then this will return false.

| Parameter                                                                | Type     | Explanation                                  |
|--------------------------------------------------------------------------|----------|----------------------------------------------|
| conversation<br>[[Identifier]](./Definition-Encyclopedia.md#identifiers) | Required | The identifier of the conversation to check. |

```YAML title="Examples"
conditions:
  isInInnkeeperConv: "conversation innkeeper"
```

## `DayOfWeek`

__Context__: @snippet:condition-meta:independent@  
__Syntax__: `dayofweek <day>`  
__Description__: Whether the current day of the week is the specified one.

| Parameter       | Type     | Explanation                                                                                     |
|-----------------|----------|-------------------------------------------------------------------------------------------------|
| day<br>[String] | Required | The day of the week to check for, either by its name or by its number (1 = Monday, 7 = Sunday). |

```YAML title="Examples"
conditions:
  isSunday: "dayofweek sunday"
```

## `Effect`

__Context__: @snippet:condition-meta:online@  
__Syntax__: `effect <effect>`  
__Description__: Whether the player has the specified potion effect.

| Parameter          | Type     | Explanation                                                                                                                                             |
|--------------------|----------|---------------------------------------------------------------------------------------------------------------------------------------------------------|
| effect<br>[String] | Required | The potion effect to check for, e.g. `SPEED`. See [PotionEffectType](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/potion/PotionEffectType.html). |

```YAML title="Examples"
conditions:
  hasSpeed: "effect SPEED"
```

## `Empty`

__Context__: @snippet:condition-meta:online@  
__Syntax__: `empty <amount> {equal}`  
__Description__: Whether the player has at least the specified amount of empty inventory slots.

If you want to check for a specific amount (for example for a full inventory with 0 empty slots) you can append the `equal` argument.

| Parameter          | Type                  | Explanation                                                                              |
|--------------------|-----------------------|------------------------------------------------------------------------------------------|
| amount<br>[Number] | Required              | The amount of empty inventory slots to check for.                                        |
| equal<br>[Boolean] | Flag<br>[false, true] | If the player must have exactly the specified amount of empty slots instead of at least. |

```YAML title="Examples"
conditions:
  hasFiveEmptySlots: "empty 5"
```

## `Entities`

__Context__: @snippet:condition-meta:independent@  
__Syntax__: `entities <entities> <location> <range> [name] [marked]`  
__Description__: Whether there are at least the specified amount of specified entities in the specified area.

Each entity type (taken from [here](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/entity/EntityType.html))
can have an additional amount suffix, for example `ZOMBIE:5,SKELETON:2` means 5 or more zombies and 2 or more skeletons.
The location is defined as usual. The number after the location is the range around the location in which will be checked for these entities. You can also specify additional `name:` argument,
with the name of the required entity. You can use `marked:` argument to check only for entities marked in `spawn` action.

| Parameter                                                                      | Type               | Explanation                                                                                               |
|--------------------------------------------------------------------------------|--------------------|-----------------------------------------------------------------------------------------------------------|
| entities<br>List[String]                                                       | Required           | The entity types to check for, each optionally followed by an amount suffix (e.g. `ZOMBIE:5,SKELETON:2`). |
| location<br>[[Location]](./Definition-Encyclopedia.md#unified-location-format) | Required           | The center location of the area to check.                                                                 |
| range<br>[Number]                                                              | Required           | The radius around the location to check.                                                                  |
| name<br>[String]                                                               | Optional<br>[None] | The custom name the entities must have.                                                                   |
| marked<br>[Identifier]                                                         | Optional<br>[None] | The mark the entities must have, as set by the `spawn` action.                                            |

```YAML title="Examples"
conditions:
  daemonsSpawned: "entities ZOMBIE:2 100;200;300;world 10 name:Daemon"
```

## `Eval`

__Context__: @snippet:condition-meta:independent@  
__Syntax__: `eval <expression>`  
__Description__: Evaluate the expression and checks the resulting condition.

This condition allows you to resolve an expression containing placeholders, and the result will then be interpreted
again as a condition.

| Parameter                | Type     | Explanation                                              |
|--------------------------|----------|----------------------------------------------------------|
| expression<br>[String]   | Required | The expression to evaluate and interpret as a condition. |

```YAML title="Examples"
conditions:
  simpleEval: "eval chestitem -288;64;357;World emerald:5"
  complexEval: "eval point ranking 5 %objective.settings.equal%" #(1)!
```

1. This could evaluate to `point ranking 5 equal` and will be true if the player has 5 points in the ranking category.
   But the placeholder could also be empty, and it could be higher or equal to 5. This is not possible in a normal
   condition.

## `Experience`

__Context__: @snippet:condition-meta:online@  
__Syntax__: `experience <amount>`  
__Description__: Whether the player has the specified amount of experience levels.

You can also define decimal numbers, for example `experience 1.5` will be met when the player has 1.5 or more experience levels.
If you want to check for an absolute amount of experience points you can convert it to decimal levels.

| Parameter          | Type     | Explanation                                                                                  |
|--------------------|----------|----------------------------------------------------------------------------------------------|
| amount<br>[Number] | Required | The minimum number of experience levels the player must have. Decimal numbers are supported. |

```YAML title="Examples"
conditions:
  hasLevel30: "experience 30"
  hasLevel5dot5: "experience 5.5"
```

## `Facing`

__Context__: @snippet:condition-meta:online@  
__Syntax__: `facing <direction>`  
__Description__: Whether the player is facing the specified direction.

UP and DOWN start at a pitch of 60°.

| Parameter                | Type     | Explanation                              |
|--------------------------|----------|------------------------------------------|
| direction<br>[Direction] | Required | The direction the player must be facing. |

```YAML title="Examples"
conditions:
  lookingEast: "facing EAST"
```

*[Direction]: UP, DOWN, NORTH, EAST, WEST, SOUTH

## `Function`

__Context__: @snippet:condition-meta:independent@  
__Syntax__: `function <function> <arguments>`  
__Description__: Whether the specified function called with the specified arguments resolves to true.

See [Functions](../Advanced/Functions.md) for more information about defining functions.
See [Value Interpretation](../Advanced/Functions.md#value-interpretation) for more information about how the results of functions are interpreted.

| Parameter                 | Type     | Explanation                                    |
|---------------------------|----------|------------------------------------------------|
| function<br>[Identifier]  | Required | The function to evaluate.                      |
| arguments<br>List[String] | Required | The list of arguments to pass to the function. |

```YAML title="Examples"
conditions:
  myFunction: "function reward %point.reputation.amount%,15,%tag.questCompleted%"
functions:
  reward: 'b(reputation,reqRep,completed) = completed & reputation > reqRep'
```

## `Gamemode`

__Context__: @snippet:condition-meta:online@  
__Syntax__: `gamemode <gamemode>`  
__Description__: Whether the player is in the specified gamemode.

The first argument is the game mode, i.e. survival, creative, adventure.

| Parameter              | Type     | Explanation                          |
|------------------------|----------|--------------------------------------|
| gamemode<br>[GameMode] | Required | The game mode the player must be in. |

```YAML title="Examples"
conditions:
  isInSurvival: "gamemode survival"
```

*[GameMode]: survival, creative, adventure, spectator

## `GlobalPoint`

__Context__: @snippet:condition-meta:independent@  
__Syntax__: `globalpoint <category> <amount> {equal} {fallback}`  
__Description__: Whether the specified global point category has the specified amount of points.

See also the [`point` condition](#point).

| Parameter                 | Type                   | Explanation                                        |
|---------------------------|------------------------|----------------------------------------------------|
| category <br>[Identifier] | Required               | The point category to check.                       |
| amount <br>[Number]       | Required               | The required amount in the category.               |
| equal <br>[Boolean]       | Flag <br>[false, true] | Accept only exactly equal amount of points.        |
| fallback <br>[Number]     | Flag <br>[None, 0]     | Value to check against if the category is not set. |

```YAML title="Examples"
conditions:
  has100Users: "globalpoint global_knownusers 100"
```

## `GlobalTag`

__Context__: @snippet:condition-meta:independent@  
__Syntax__: `globaltag <tag>`  
__Description__: Whether the specified global tag is set.

| Parameter          | Type     | Explanation                              |
|--------------------|----------|------------------------------------------|
| tag<br>[String]    | Required | The name of the global tag to check for. |

```YAML title="Examples"
conditions:
  areNpcsAggressive: "globaltag global_areNPCsAggressive"
```

## `Hand`

__Context__: @snippet:condition-meta:online@  
__Syntax__: `hand <item> {offhand}`  
__Description__: Whether the player holds the specified quest item in the hand.

Amount cannot be set here, though it may be checked with the `item` condition.

| Parameter            | Type                  | Explanation                                                            |
|----------------------|-----------------------|------------------------------------------------------------------------|
| item<br>[Item]       | Required              | The quest item the player must hold.                                   |
| offhand<br>[Boolean] | Flag<br>[false, true] | If the item should be checked in the offhand instead of the main hand. |

```YAML title="Examples"
conditions:
  holdSword: "hand SpecialSword"
  holdShieldOffhand: "hand QuestShield offhand"
```

## `HasGlobalPoint`

__Context__: @snippet:condition-meta:independent@  
__Syntax__: `hasglobalpoint <category>`  
__Description__: Whether the specified global point category has any amount.

See the [`haspoint` condition](#haspoint) for argument explanation.

| Parameter                                                            | Type     | Explanation                         |
|----------------------------------------------------------------------|----------|-------------------------------------|
| category<br>[[Identifier]](./Definition-Encyclopedia.md#identifiers) | Required | The global point category to check. |

```YAML title="Examples"
conditions:
  hasBetonUsers: "hasglobalpoint beton"
```

## `HasPoint`

__Context__: @snippet:condition-meta:online-offline@  
__Syntax__: `haspoint <category>`  
__Description__: Whether the player has any amount of points in the specified category.

This explicit checks for any set value. `0` is a set value.

See also the [`hasglobalpoint` condition](#hasglobalpoint).

| Parameter                                                            | Type     | Explanation                  |
|----------------------------------------------------------------------|----------|------------------------------|
| category<br>[[Identifier]](./Definition-Encyclopedia.md#identifiers) | Required | The point category to check. |

```YAML title="Examples"
conditions:
  hasBetonPoints: "haspoint beton"
```

## `Health`

__Context__: @snippet:condition-meta:online@  
__Syntax__: `health <amount>`  
__Description__: Whether the player has at least the specified amount health.

The only argument is a number (double).
Players can have 0 to 20 health by default (there are some plugins and commands which change the maximum)
(0 means dead, don't use that since it will only be met when the player sees the red respawn screen).

| Parameter          | Type     | Explanation                                        |
|--------------------|----------|----------------------------------------------------|
| amount<br>[Number] | Required | The minimum amount of health the player must have. |

```YAML title="Examples"
conditions:
  has5dot6Health: "health 5.6"
```

## `Height`

__Context__: @snippet:condition-meta:online@  
__Syntax__: `height <amount>`  
__Description__: Whether the player is _below_ the specified height.

| Parameter                   | Type     | Explanation                                                                                         |
|-----------------------------|----------|-----------------------------------------------------------------------------------------------------|
| amount<br>[Number/Location] | Required | The height to check against. Can be a number or a location, in which case its Y coordinate is used. |

```YAML title="Examples"
conditions:
  isBelow16: "height 16"
  isBelowLocation: "height 100;64;100;world"
```

## `Hunger`

__Context__: @snippet:condition-meta:online@  
__Syntax__: `hunger <amount>`  
__Description__: Whether the player has at least the specified amount of hunger.

If the hunger level is below 7, the player cannot sprint.

| Parameter          | Type     | Explanation                                        |
|--------------------|----------|----------------------------------------------------|
| amount<br>[Number] | Required | The minimum amount of hunger the player must have. |

```YAML title="Examples"
conditions:
  has15orMoreHunger: "hunger 15"
```

## `InConversation`

__Context__: @snippet:condition-meta:online@  
__Syntax__: `inconversation [conversation]`  
__Description__: Whether the player is currently in the specified conversation.

| Parameter                                                                | Type               | Explanation                                                                                                      |
|--------------------------------------------------------------------------|--------------------|------------------------------------------------------------------------------------------------------------------|
| conversation<br>[[Identifier]](./Definition-Encyclopedia.md#identifiers) | Optional<br>[None] | The name of the conversation to check for. If specified, it will only check for the conversation with this name. |

```YAML title="Examples"
conditions:
  isInConversation: "inconversation"
  talksToInnkeeper: "inconversation conversation:innkeeper"
```

## `Item`

__Context__: @snippet:condition-meta:online@  
__Syntax__: `item <items>`  
__Description__: Whether the player has the specified items in his inventory or backpack.

| Parameter           | Type     | Explanation                                                    |
|---------------------|----------|----------------------------------------------------------------|
| items<br>List[Item] | Required | The items the player must have in their inventory or backpack. |

```YAML title="Examples"
conditions:
  emeraldsAndGold: "item emerald:5,gold:10"
```

## `ItemDurability`

__Context__: @snippet:condition-meta:online@  
__Syntax__: `itemdurability <slot> <amount> {relative}`  
__Description__: Whether the player has a certain amount of durability on an item.

This condition returns false when no item is in the given slot or does not have durability, like stone or sticks.

| Parameter                     | Type                  | Explanation                                                                               |
|-------------------------------|-----------------------|-------------------------------------------------------------------------------------------|
| slot<br>[PlayerEquipmentSlot] | Required              | The equipment slot to check.                                                              |
| amount<br>[Number]            | Required              | The durability amount to check for.                                                       |
| relative<br>[Boolean]         | Flag<br>[false, true] | If the amount is relative, where 0 is broken and 1 is the maximum durability of the item. |

```YAML title="Examples"
conditions:
  handOver50: "itemdurability HAND 50"
  chestMoreThan50Percent: "itemdurability CHEST 0.5 relative"
```

## `Journal`

__Context__: @snippet:condition-meta:online-offline@  
__Syntax__: `journal <entry>`  
__Description__: Whether the player has the specified journal entry.

| Parameter             | Type     | Explanation                                       |
|-----------------------|----------|---------------------------------------------------|
| entry<br>[Identifier] | Required | The identifier of the journal entry to check for. |

```YAML title="Examples"
conditions:
  journalHasWoodStarted: "journal wood_started"
```

## `Language`

__Context__: @snippet:condition-meta:online-offline@  
__Syntax__: `language <languages>`  
__Description__: Whether the player has one of the specified languages selected.

| Parameter                 | Type     | Explanation                                                         |
|---------------------------|----------|---------------------------------------------------------------------|
| languages<br>List[String] | Required | The language codes to check for. The player must have at least one. |

```YAML title="Examples"
conditions:
  hasValidLanguage: "language en-US,de-DE,fr-FR"
```

## `Location`

__Context__: @snippet:condition-meta:online@  
__Syntax__: `location <location> <radius>`  
__Description__: Whether the player is at the specified location within the specified radius.

| Parameter                                                                      | Type     | Explanation                                           |
|--------------------------------------------------------------------------------|----------|-------------------------------------------------------|
| location<br>[[Location]](./Definition-Encyclopedia.md#unified-location-format) | Required | The location the player must be near.                 |
| radius<br>[Number]                                                             | Required | The radius around the location the player must be in. |

```YAML title="Examples"
conditions:
  netherEntrance: "location 100;200;300;survival_nether 5"
```

## `Looking`

__Context__: @snippet:condition-meta:online@  
__Syntax__: `looking [loc] [type] {exactMatch}`  
__Description__: Whether the player is looking towards the specified block at the specified location or with the specified material.

You may not specify both `loc` and `type`.

| Parameter                                                                 | Type                  | Explanation                                                                                                                                                 |
|---------------------------------------------------------------------------|-----------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------|
| loc<br>[[Location]](./Definition-Encyclopedia.md#unified-location-format) | Optional<br>[None]    | The location of the block the player must be looking at. Either `loc` or `type` must be specified.                                                          |
| type<br>[[BlockSelector]](./Definition-Encyclopedia.md#block-selectors)   | Optional<br>[None]    | The block selector the looked-at block must match. Either `loc` or `type` must be specified.                                                                |
| exactMatch<br>[Boolean]                                                   | Flag<br>[false, true] | If the looked-at block must match the block selector exactly. Only applies when `type` is used; if `loc` is specified, `type` and `exactMatch` are ignored. |

```YAML title="Examples"
conditions:
  targetingStoneLocation: "looking loc:12.0;14.0;-15.0;world"
  targetingStoneType: "looking type:STONE exactMatch"
```

## `Moonphase`

__Context__: @snippet:condition-meta:independent@  
__Syntax__: `moonphase <moonphase> [world]`  
__Description__: Whether the specified moonphase matches the one in the specified world. 

| Parameter                    | Type                         | Explanation                                                                                                                    |
|------------------------------|------------------------------|--------------------------------------------------------------------------------------------------------------------------------|
| moonphase<br>List[MoonPhase] | Required                     | A list of moon phases to check for. See [MoonPhase](https://jd.papermc.io/paper/1.21.5/io/papermc/paper/world/MoonPhase.html). |
| world<br>[World]            | Optional<br>[player's world] | The world to check for the moon phase. Required for independent use.                                                                                        |


```YAML title="Examples"
conditions:
  fullMoon: "moonphase FULL_MOON"
  darkInHub: "moonphase WANING_CRESCENT,NEW_MOON,WAXING_CRESCENT world:hub"
  playersFirstJoinMoon: "moonphase %ph.player_first_join_moon%"
```

## `NpcDistance`

__Context__: @snippet:condition-meta:online@  
__Syntax__: `npcdistance <npc> <distance>`  
__Description__: Whether the player is inside the specified radius of the specified NPC.

| Parameter            | Type     | Explanation                                          |
|----------------------|----------|------------------------------------------------------|
| npc<br>[Identifier]  | Required | The identifier of the NPC to check the distance to.  |
| distance<br>[Number] | Required | The maximum distance between the player and the NPC. |

```YAML title="Examples"
conditions:
  canHearBandit: "npcdistance bandit 22"
```

## `NpcLocation`

__Context__: @snippet:condition-meta:independent@  
__Syntax__: `npclocation <npc> <location> <distance>`  
__Description__: Whether the specified NPC is at the specified location within the specified radius.

| Parameter                                                                      | Type     | Explanation                                            |
|--------------------------------------------------------------------------------|----------|--------------------------------------------------------|
| npc<br>[Identifier]                                                            | Required | The identifier of the NPC to check.                    |
| location<br>[[Location]](./Definition-Encyclopedia.md#unified-location-format) | Required | The location the NPC must be near.                     |
| distance<br>[Number]                                                           | Required | The maximum distance between the NPC and the location. |

```YAML title="Examples"
conditions:
  nearTarget: "npclocation merchant 4.0;14.0;-20.0;world 22"
```

## `NumberCompare`

__Context__: @snippet:condition-meta:independent@  
__Syntax__: `numbercompare <number1> <operation> <number2>`  
__Description__: This condition compares two numbers.

| Parameter             | Type     | Explanation                                                                 |
|-----------------------|----------|-----------------------------------------------------------------------------|
| number1<br>[Number]   | Required | The first number to compare.                                                |
| operation<br>[String] | Required | The comparison operation. Valid values are `<`, `<=`, `=`, `!=`, `>=`, `>`.  |
| number2<br>[Number]   | Required | The second number to compare.                                               |

```YAML title="Examples"
conditions:
  hasMoreThan100Points: "numbercompare %ph.other_plugin:points% >= 100"
```

## `Objective`

__Context__: @snippet:condition-meta:online-offline@  
__Syntax__: `objective <objective>`  
__Description__: Whether the player has the specified objective.

The only argument is the name of the objective, as defined in the _objectives_ section.

| Parameter                                                             | Type     | Explanation                                   |
|-----------------------------------------------------------------------|----------|-----------------------------------------------|
| objective<br>[[Identifier]](./Definition-Encyclopedia.md#identifiers) | Required | The identifier of the objective to check for. |

```YAML title="Examples"
conditions:
  hasWoodObjective: "objective wood"
```

## `Or`

__Context__: @snippet:condition-meta:independent@  
__Syntax__: `or <conditions>`  
__Description__: The disjunction of the specified conditions.

Only one of the conditions has to be met in order for this condition to be true. 

| Parameter                                                                  | Type     | Explanation                                                                                                    |
|----------------------------------------------------------------------------|----------|----------------------------------------------------------------------------------------------------------------|
| conditions<br>List[[Identifier]](./Definition-Encyclopedia.md#identifiers) | Required | The conditions to combine, separated by commas. At least one must be met. A condition can be negated with `!`. |

```YAML title="Examples"
conditions:
  hasOneRequirement: "or night,rain,!has_armor"
```

## `PartialDate`

__Context__: @snippet:condition-meta:independent@  
__Syntax__: `partialdate [day] [month] [year]`  
__Description__: Whether the current date matches the specified pattern.

You can specify the day of the month, the month or the year it must be that this condition returns true or combine them.
You can also specify multiple days/months/years by just separating them by `,` or an interval by using `-`.
If you have trouble understanding how this works have a look at the example.

The example is true between the 1st and the 5th or on the 20th of each month, but only in the year 2017.

| Parameter         | Type               | Explanation                                                                 |
|-------------------|--------------------|-----------------------------------------------------------------------------|
| day<br>[String]   | Optional<br>[None] | The day of the month to match. Supports ranges with `-` and lists with `,`. |
| month<br>[String] | Optional<br>[None] | The month to match. Supports ranges with `-` and lists with `,`.            |
| year<br>[String]  | Optional<br>[None] | The year to match. Supports ranges with `-` and lists with `,`.             |

```YAML title="Examples"
conditions:
  isEventDate: "partialdate day:1-5,20 year:2017"
```

## `Party`

__Context__: @snippet:condition-meta:independent@  
__Syntax__: `party <radius> <conditions> [location] [every] [any] [count]`  
__Description__: Whether the party members fulfill the specified conditions.

This is part of the [party system](../Advanced/Parties.md).

| Parameter                                                                      | Type                            | Explanation                                                       |
|--------------------------------------------------------------------------------|---------------------------------|-------------------------------------------------------------------|
| radius<br>[Number]                                                             | Required                        | The radius around the center in which party members are searched. |
| conditions<br>List[[Identifier]](./Definition-Encyclopedia.md#identifiers)     | Required                        | The conditions that must be met by the party members.             |
| location<br>[[Location]](./Definition-Encyclopedia.md#unified-location-format) | Optional<br>[player's location] | The center of the party. Required in an independent context.      |
| every<br>List[[Identifier]](./Definition-Encyclopedia.md#identifiers)          | Optional<br>[None]              | Conditions that must be met by every player in the party.         |
| any<br>List[[Identifier]](./Definition-Encyclopedia.md#identifiers)            | Optional<br>[None]              | Conditions that must be met by at least one player in the party.  |
| count<br>[Number]                                                              | Optional<br>[None]              | The minimum number of players in the party.                       |

```YAML title="Examples"
conditions:
  partyRequirements: "party 10 has_tag1,!has_tag2 every:some_item any:some_location,some_other_item count:5"
```

## `Permission`

__Context__: @snippet:condition-meta:online@  
__Syntax__: `permission <permission>`  
__Description__: Whether the player has the specified permission.

The instruction string must contain permission node as the required argument.

| Parameter              | Type     | Explanation                               |
|------------------------|----------|-------------------------------------------|
| permission<br>[String] | Required | The permission node the player must have. |

```YAML title="Examples"
conditions:
  essentialsTpaPermissions: "permission essentials.tpa"
```

## `Point`

__Context__: @snippet:condition-meta:online-offline@  
__Syntax__: `point <category> <amount> {equal} {fallback}`  
__Description__: Whether the player has at least the specified amount of points in the specified category.

Having no point at all never allows this condition to be met.

See also the [`globalpoint` condition](#globalpoint).

| Parameter                 | Type                   | Explanation                                        |
|---------------------------|------------------------|----------------------------------------------------|
| category <br>[Identifier] | Required               | The point category to check.                       |
| amount <br>[Number]       | Required               | The required amount in the category.               |
| equal <br>[Boolean]       | Flag <br>[false, true] | Accept only exactly equal amount of points.        |
| fallback <br>[Number]     | Flag <br>[None, 0]     | Value to check against if the category is not set. |

```YAML title="Examples"
conditions:
  has20BetonPoints: "point beton 20"
  isAtLeastNeutral: "point reputation -100 fallback"
```

## `Random`

__Context__: @snippet:condition-meta:independent@  
__Syntax__: `random <number>`  
__Description__: This condition is met randomly using the specified chance.

There is one argument: two positive numbers like `5-12`. They mean something like that: "It will be true 5 times out of 12".

| Parameter          | Type     | Explanation                                                                         |
|--------------------|----------|-------------------------------------------------------------------------------------|
| number<br>[String] | Required | The chance in the format `n-m`, meaning the condition is true `n` times out of `m`. |

```YAML title="Examples"
conditions:
  twelfthPercent: "random 12-100"
```

## `Rating`

__Context__: @snippet:condition-meta:online@  
__Syntax__: `rating <amount>`  
__Description__: Whether the player wears armor which gives at least the specified amount of protection (armor icons).

The first and only argument should be an integer. One armor point is equal to half armor icon in-game (10 means half of the bar filled).

| Parameter          | Type     | Explanation                                                 |
|--------------------|----------|-------------------------------------------------------------|
| amount<br>[Number] | Required | The minimum armor rating (protection) the player must have. |

```YAML title="Examples"
conditions:
  armorRating10: "rating 10"
```

## `RealTime`

__Context__: @snippet:condition-meta:independent@  
__Syntax__: `realtime <timespan>`  
__Description__: Whether the specified time matches the current real time.

| Parameter            | Type     | Explanation                                                                                                    |
|----------------------|----------|----------------------------------------------------------------------------------------------------------------|
| timespan<br>[String] | Required | Two points of time separated by a dash in the 24-hour format (0 - 24). The minutes are optional (hh or hh:mm). |

```YAML title="Examples"
conditions:
  allDayReal: "realtime 6-19"
  midnightReal: "realtime 23:30-0:30"
  knoppersTimeReal: "realtime 9:30-10"
```

## `RedstonePower`

__Context__: @snippet:condition-meta:independent@    
__Syntax__: `redstonepower <location> <power>`  
__Description__: Whether the block at the specified location is powered by at least the specified amount.

| Parameter                                                                      | Type     | Explanation                                                         |
|--------------------------------------------------------------------------------|----------|---------------------------------------------------------------------|
| location<br>[[Location]](./Definition-Encyclopedia.md#unified-location-format) | Required | The location of the block to check.                                 |
| power<br>[Number]                                                              | Required | The required minimal redstone signal strength. (1 - 15 inclusively) |

```YAML title="Examples"
conditions:
  hasRedstonePower: "redstonepower 100;200;300;world 5"
```

## `Ride`

__Context__: @snippet:condition-meta:online@  
__Syntax__: `ride <entity>`  
__Description__: Whether the player is mounted on the specified [entity](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/entity/EntityType.html).

| Parameter              | Type     | Explanation                                                              |
|------------------------|----------|--------------------------------------------------------------------------|
| entity<br>[EntityType] | Required | The entity type the player must be riding, or `any` to match any entity. |

```YAML title="Examples"
conditions:
  horse: "ride horse"
  anything: "ride any"
```

## `Score`

__Context__: @snippet:condition-meta:online-offline@  
__Syntax__: `score <objective> <count>`  
__Description__: Whether the score in the specified scoreboard objective has at least the specified amount.

| Parameter             | Type     | Explanation                                                  |
|-----------------------|----------|--------------------------------------------------------------|
| objective<br>[String] | Required | The name of the scoreboard objective.                        |
| count<br>[Number]     | Required | The minimum whole number the scoreboard objective must have. |

```YAML title="Examples"
conditions:
  hasAtLeastTenKills: "score kills 10"
```

## `ScoreTag`

__Context__: @snippet:condition-meta:online@  
__Syntax__: `scoretag <tag>`  
__Description__: Whether the player has the specified scoreboard tag.

The kind of tags that are used by vanilla Minecraft and not the [betonquest tags](#tag).

| Parameter       | Type     | Explanation                     |
|-----------------|----------|---------------------------------|
| tag<br>[String] | Required | The name of the scoreboard tag. |

```YAML title="Examples"
conditions:
  hasVanillaTag: "scoretag vanilla_tag"
```

## `Section`

__Context__: @snippet:condition-meta:independent@  
__Syntax__: `section <section> [min] [max]`  
__Description__: The evaluated conditions inside the specified section combined logically.

If neither a minimum nor maximum is given all conditions will be evaluated conjunctively like in the [`and` condition](#and).

You can also use any node directly as condition, which works the same as using this condition without any additional argument.

| Parameter                                                            | Type                | Explanation                                          |
|----------------------------------------------------------------------|---------------------|------------------------------------------------------|
| section <br>[[Identifier]](./Definition-Encyclopedia.md#identifiers) | Required            | The target section with the conditions.              |
| min <br>[Number]                                                     | Optional <br>[None] | The minimum amount of conditions which must be true. |
| max <br>[Number]                                                     | Optional <br>[None] | The maximum amount of conditions which may be true.  |

```YAML title="Examples"
conditions:
  section: "section nested min:1 max:2"
  sectionAll: "section nested"
  nested:
    one: …
    deep:
      two: …
      three: …
  conjunction: "and nested.one,nested.deep.two,nested.deep.three" #(1)!
  implicit: "and nested" #(2)!
```

1. Is equivalent to the "sectionAll" condition.
2. Is equivalent to the "sectionAll" condition.

## `Stage`

__Context__: @snippet:condition-meta:online-offline@  
__Syntax__: `stage <objective> <comparator> <stage>`  
__Description__: Compare the player's current stage with the specified stage using its index numbers.

For more take a look at the [stage objective](Objectives-List.md#stage).

| Parameter                                                             | Type     | Explanation                                                    |
|-----------------------------------------------------------------------|----------|----------------------------------------------------------------|
| objective<br>[[Identifier]](./Definition-Encyclopedia.md#identifiers) | Required | The name of the stage objective.                               |
| comparator<br>[String]                                                | Required | The comparator to use. One of `<`, `<=`, `=`, `!=`, `>=`, `>`. |
| stage<br>[String]                                                     | Required | The name of the stage to compare.                              |

```YAML title="Examples"
conditions:
  isDeliverCookies: "stage bakeCookies = deliverCookies"
  isDeliverCookiesOrAbove: "stage bakeCookies > cookCookies"
```

## `State`

__Context__: @snippet:condition-meta:online@  
__Syntax__: `state <state>`  
__Description__: Whether the player is in the specified state.

| Parameter               | Type     | Explanation             |
|-------------------------|----------|-------------------------|
| state <br>[PlayerState] | Required | The state to check for. |

```YAML title="Examples"
conditions:
  isFlying: "state FLYING"
  isSneaking: "state SNEAKING"
```

??? "Available PlayerStates"

    | State                  | Explanation                                                   |
    |------------------------|---------------------------------------------------------------|
    | `BLOCKING`             | Whether the player is blocking with a shield.                 |
    | `CAN_FLY`              | Whether the player can fly.                                   |
    | `CAN_PICKUP`           | Whether the player can pick up items.                         |
    | `CLIMBING`             | Whether the player is currently climbing.                     |
    | `FIRE`                 | Whether the player is currently on fire.                      |
    | `FLYING`               | Whether the player is flying.                                 |
    | `FROZEN`               | Whether the player is frozen.                                 |
    | `GLIDING`              | Whether the player is gliding with an elytra.                 |
    | `GLOWING`              | Whether the player is currently glowing.                      |
    | `HAND_RAISED`          | Whether the player has their hand raised.                     |
    | `HEALTH_SCALED`        | Whether the player has a health scale applied.                |
    | `INSIDE_VEHICLE`       | Whether the player is inside a vehicle.                       |
    | `INVISIBLE`            | Whether the player is invisible.                              |
    | `INVULNERABLE`         | Whether the player is invulnerable.                           |
    | `IN_BUBBLE_COLUMN`     | Whether the player is in a bubble column.                     |
    | `IN_LAVA`              | Whether the player is in lava.                                |
    | `IN_POWDERED_SNOW`     | Whether the player is in powdered snow.                       |
    | `IN_RAIN`              | Whether the player is in rain.                                |
    | `IN_WATER`             | Whether the player is in water.                               |
    | `JUMPING`              | Whether the player is currently jumping.                      |
    | `LEASHED`              | Whether the player is leashed.                                |
    | `OP`                   | Whether the player is op.                                     |
    | `PLAYER_TIME_RELATIVE` | Whether the player's time is relative to the server time.     |
    | `RIPTIDING`            | Whether the player is currently using riptide.                |
    | `SLEEPING`             | Whether the player is sleeping.                               |
    | `SLEEPING_IGNORED`     | Whether the player is being ignored by the sleep requirement. |
    | `SNEAKING`             | Whether the player is sneaking.                               |
    | `SPRINTING`            | Whether the player is sprinting.                              |
    | `SWIMMING`             | Whether the player is swimming.                               |

## `Tag`

__Context__: @snippet:condition-meta:online-offline@  
__Syntax__: `tag <tag>`  
__Description__: Whether the player has the specified tag.

Together with `!` negation it is one of the most powerful tools when creating conversations. The instruction string must contain tag name.

| Parameter       | Type     | Explanation                       |
|-----------------|----------|-----------------------------------|
| tag<br>[String] | Required | The name of the tag to check for. |

```YAML title="Examples"
conditions:
  questCompleted: "tag quest_completed"
```

## `TestForBlock`

__Context__: @snippet:condition-meta:independent@  
__Syntax__: `testforblock <location> <selector>`  
__Description__: Whether the block at specified location matches the specified material.

First argument is a location, and the second one is a `block selector`.

| Parameter                                                                      | Type     | Explanation                                   |
|--------------------------------------------------------------------------------|----------|-----------------------------------------------|
| location<br>[[Location]](./Definition-Encyclopedia.md#unified-location-format) | Required | The location of the block to check.           |
| selector<br>[[BlockSelector]](./Definition-Encyclopedia.md#block-selectors)    | Required | The block selector that the block must match. |

```YAML title="Examples"
conditions:
  stoneSet: "testforblock 100;200;300;world STONE"
```

## `Time`

__Context__: @snippet:condition-meta:independent@  
__Syntax__: `time <timespan> [world]`  
__Description__: Whether the specific time matches the current time in the specified world.

| Parameter            | Type                         | Explanation                                                                                                    |
|----------------------|------------------------------|----------------------------------------------------------------------------------------------------------------|
| timespan<br>[String] | Required                     | Two points of time separated by a dash in the 24-hour format (0 - 24). The minutes are optional (hh or hh:mm). |
| world<br>[String]    | Optional<br>[player's world] | The world to check for the time. Required for independent use.                                                 |


```YAML title="Examples"
conditions:
  allDay: "time 6-19"
  midnightInOverworld: "time 23:30-0:30 world:overworld"
  knoppersTime: "time 9:30-10"
  exactAtTwelveAtPlayersHome: "time 12-12 world:%ph.player_home_world%"
```

## `Variable`

__Context__: @snippet:condition-meta:independent@  
__Syntax__: `variable <placeholder> <regex> {forceSync}`  
__Description__: Whether the placeholder value matches the specified [regular expression](Definition-Encyclopedia.md#regular-expressions)

| Parameter               | Type                  | Explanation                                                                                                                                       |
|-------------------------|-----------------------|---------------------------------------------------------------------------------------------------------------------------------------------------|
| placeholder<br>[String] | Required              | The placeholder (surrounded by `%` characters).                                                                                                   |
| regex<br>[String]       | Required              | The [regex](Definition-Encyclopedia.md#regular-expressions) that the placeholder value must match. The regex can also be stored in a placeholder. |
| forceSync<br>[Boolean]  | Flag<br>[false, true] | Forces the placeholder to be resolved on the main thread. This may be required by some third party placeholder.                                   |


```YAML title="Examples"
conditions:
  anyNumber: "variable %objective.var.price% -?\\d+" #(1)!
  isPlayer: "variable %ph.parties_members_1% %player%" #(2)!
  denizenPlaceholder: "variable %ph.denizen_<server.match_player[SomeName].has_flag[flag_name]>% true forceSync" #(3)!
  denizenPlaceholderThis: "variable %ph.denizen_<player.has_flag[flag_name]>% true forceSync" #(4)!
```

1. Returns true if the placeholder `%objective.var.price%` contains any number.
2. Returns true if the `parties_members_1` placeholder contains the player's name.
3. Returns true if the `denizen_<server.match_player[SomeName].has_flag[flag_name]>` Denizen placeholder contains `true`.
   This placeholder is resolved on the main thread. <p>The `someName` part can't be a placeholder!
4. Works the same as the `denizenPlaceholder` with the only difference it checks for the player the condition is executed with.

## `Weather`

__Context__: @snippet:condition-meta:independent@  
__Syntax__: `weather <weather> [world]`  
__Description__: Whether the specified weather matches the current weather in the specified world.

Note that `/toggledownfall` does not change the weather, it just does what the name suggests: toggles downfall. 
The rain toggled off will still be considered as rain! Use `/weather clear` instead.

| Parameter           | Type                         | Explanation                                                           |
|---------------------|------------------------------|-----------------------------------------------------------------------|
| weather<br>[String] | Required                     | The weather to check for. Valid values are `sun`, `rain` and `storm`. |
| world<br>[String]   | Optional<br>[player's world] | The world to check for the weather. Required for independent use.     |


```YAML title="Examples"
conditions:
  isSunny: "weather sun"
  weatherInPlayerWorld: "weather rain world:%ph.player_home_world%"
  overworldIsRainy: "weather rain world:overworld"
```

## `World`

__Context__: @snippet:condition-meta:online@  
__Syntax__: `world <world>`  
__Description__: Whether the player is in the specified world.

| Parameter         | Type     | Explanation                                  |
|-------------------|----------|----------------------------------------------|
| world<br>[String] | Required | The name of the world the player must be in. |

```YAML title="Examples"
conditions:
  isInWorld: "world world"
```

--8<-- "instruction-datatypes.md"
