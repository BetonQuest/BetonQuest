---
icon: material/variable-box
tags:
  - Placeholder
search:
  boost: 2
---
# Placeholders List

See also: [PlaceHolderAPI](Integrations-List/Administration/PlaceholderAPI.md).

## `Condition`

__Context__: @snippet:placeholder-meta:online-offline-independent@  
__Syntax__: `condition.<id>.[papiMode]`  
__Description__: Represents the specified condition as a boolean value.

You can expose BetonQuest's conditions to 3rd party plugins by using the `condition` placeholder together with the 
[PAPI support](Integrations-List/Administration/PlaceholderAPI.md).
The placeholder will return `true` or `false` by default. If you add `papiMode` to the instruction it will return `yes` or `no`.    
You can translate the papiMode's result by changing the values of `condition_placeholder_met` `condition_placeholder_not_met` in 
the *messages.yml* config.
Whether a profile is required is dependent on the condition.

```scss title="Examples"
%condition.myCondition%
%condition.myCondition.papiMode%
``` 

## `Constant`

__Context__: @snippet:placeholder-meta:independent@  
__Syntax__: `constant.<name>`  
__Description__: Represents the value of the specified constant.

Constants are a bit different from other placeholders, as you can freely define the values of them.
They are defined in the *constants* section like this:

```YAML
constants:
  village_location: 100;200;300;world
  village_name: Concrete
  town:
    village:
      name: MyVillage
```

To use a `constant` placeholder, you must use `%constant.constantName%`:

```scss title="Examples"
%constant.village_location%
%constant.village_name%
%constant.{town.village.name}%
```

If you want to parse a placeholder from a different package,
follow the same syntax as you would [working across packages](https://betonquest.org/3.0-DEV/Documentation/Scripting/Packages-%26-Templates/#defining-features).
The proper syntax is `%questPackage>constant.constantName%`.

## `Experience`
!!! warning 
    @snippet:versions:mc-1.20.6@  

__Context__: @snippet:placeholder-meta:online@  
__Syntax__: `experience.[mode]`  
__Description__: Represents the player's current experience state.

Mode `level` gives the player's current level, 
`total` returns the player's raw total experience points, 
`next` represents the total experience points required to for the next level, 
and `progress` represents current progress towards the next level as decimal between 0 and 1.

| Parameter          | Type                 | Explanation                                                     |
|--------------------|----------------------|-----------------------------------------------------------------|
| mode <br>[ExpMode] | Optional <br>[total] | Selects a specific property of the player's current experience. |

```scss title="Examples"
%experience%
%experience.mode:level%
```

*[ExpMode]: total, level, next, progress

## `Eval`

__Context__: @snippet:placeholder-meta:independent@  
__Syntax__: `eval.<expression>`  
__Description__: Represents the value of the resolved expression.

You need to escape the `%` inside eval with a backslash `\` to prevent it from being interpreted as a delimiter.
You can nest multiple evals, but this leads you to an escape hell.
If you do so, you need to add one escape level with each nesting level,
this means normally you write `\%` and in the next level you need to write `\\\%`.

When using a cross package reference, remember to escape the `>` of a nested placeholder too. More
on this in the [nested package paths](../Basics/Packages-&-Templates.md#nested-package-paths) article.

```scss title="Examples"
%eval.player.\%objective.placeholderStore.displayType\%%
%eval.player.\%eval.objective.\\\%objective.otherStore.targetStore\\\%.displayType\%%
%eval.player.\%OtherPackage\>objective.placeholderStore.displayType\%%
```

## `Function`

__Context__: @snippet:placeholder-meta:online-offline-independent@  
__Syntax__: `function.<identifier>.[assignments...]`  
__Description__: Evaluates a [function](../Advanced/Functions.md) and returns its result.

This placeholder resolves a function by its identifier, evaluates it with the provided assignments, and returns the 
result as a string.  
Parameter values are provided in order of the function's definition. If the function has default values for parameters, they will be used if no assignment is provided.

| Parameter                           | Type     | Explanation                                    |
|-------------------------------------|----------|------------------------------------------------|
| identifier <br>[FunctionIdentifier] | Required | The identifier of the function to evaluate.    |
| assignments <br>List[String]        | Optional | A list of assignments to pass to the function. |

```scss title="Examples"
%function.test_positive.5%
%function.add_numbers.{-1.1}.{1.1}%
%function.add_numbers.{%point.reputation.amount%}.{%constant.bonus%}%
%function.max.67.123.86.-33.44.11%
```

## `GlobalPoint`

__Context__: @snippet:placeholder-meta:independent@  
__Syntax__: `globalpoint.<category>.<amount|left>`  
__Description__: Represents the number of global points in the specified category.
 
It is also possible to display the remaining number of points to reach a certain number of points.
The first argument is the name of a category and the second argument is either `amount` or `left:x`, where `x` is a number.

See also the [`point` placeholder](#point).

```scss title="Examples"
%globalpoint.global_knownusers.amount%
%globalpoint.global_knownusers.left:100%
```

## `GlobalTag`

__Context__: @snippet:placeholder-meta:independent@  
__Syntax__: `globaltag.<name>.[papiMode]`  
__Description__: Represents whether a global tag is set or not as a boolean value.

The placeholder will return true or false by default. If you add papiMode to the instruction it will return yes or no.
You can translate the papiMode's result by changing the values of `condition_placeholder_met` and `condition_placeholder_not_met`
in the messages.yml config.

```scss title="Examples"
%globaltag.test%
%globaltag.test.papiMode%
```

## `Held`

__Context__: @snippet:placeholder-meta:online@  
__Syntax__: `held.<property>.[slot].[cfg].[select].[parser].[def]`  
__Description__: Reads a property from the item in the selected inventory or equipment slot.

If the selected slot is empty or contains air, or if the property reader returns no value for the item, the placeholder returns the `def` value, which is an empty string by default.
Selection indices start at `0`, target the players inventory and ranges are inclusive. The `select` parameter only affects properties that support selecting indexed values.

| Parameter                       | Type                       | Explanation                                                                                                                  |
|---------------------------------|----------------------------|------------------------------------------------------------------------------------------------------------------------------|
| property <br>[String]           | Required                   | The item property to read.                                                                                                   |
| slot <br>[EquipmentSlot/Number] | Optional <br>[HAND]        | An equipment slot name or numeric inventory slot index from which to read the item.                                          |
| cfg <br>[String]                | Optional <br>[None]        | Additional values passed to the property reader; the interpretation depends on the property.                                 |
| select <br>[String]             | Optional <br>[All]         | Selects zero-based indices and inclusive ranges separated by commas, where supported by the property.                        |
| parser <br>[String]             | Optional <br>[From config] | The text parser used by text-valued properties; defaults to the `text_parser` config value (`legacyminimessage` by default). |
| def <br>[String]                | Optional <br>[Empty]       | The value to return if the slot is empty/air or the property reader returns no value.                                        |

??? example "Available Properties"

    | Property      | Config values (default in **bold**)                         | Description                                                                           | Example outputs                 |
    |---------------|-------------------------------------------------------------|---------------------------------------------------------------------------------------|---------------------------------|
    | `amount`      | —                                                           | Current itemstack amount.                                                             | `21`, `42`                      |
    | `banner`      | —                                                           | All banner patterns as comma-separated `color:type` list. (selectable)                | `RED:STRIPE_DOWN,BLUE:CIRCLE`   |
    | `book`        | `author`, `generation`, `pages`, `pages-count`, **`title`** | The property of a book. (pages are selectable)                                        | `My Book`                       |
    | `color`       | —                                                           | Dye color or RGB hex value.                                                           | `RED`, `#43af3b`                |
    | `durability`  | **`remaining`**, `max`                                      | Remaining or maximum durability.                                                      | `240`                           |
    | `enchants`    | `sorted`                                                    | All enchantments as comma-separated `key:level` list. Can be pre-sorted. (selectable) | `minecraft:sharpness:5`         |
    | `firework`    | **`effects`**, `power`                                      | All effects or rocket power. (effects are selectable)                                 | `BALL:RED:BLUE:true:false`      |
    | `flags`       | —                                                           | All item flags. (selectable)                                                          | `HIDE_ATTRIBUTES,HIDE_ENCHANTS` |
    | `head`        | **`name`**, `uuid`, `texture`                               | Owner name, UUID, or texture of a head.                                               | `Notch`                         |
    | `lore`        | —                                                           | All lore lines, separated by commas. (Selectable)                                     | `Line 1,Line 2`                 |
    | `max-stack`   | —                                                           | Maximum stack size associated with the material type.                                 | `16`, `64`                      |
    | `model-data`  | `strings`, `flags`, `floats`, `colors`                      | All model data. (selectable); legacy integer without `cfg` or before 1.21.4.          | `1.0,2.0`                       |
    | `name`        | —                                                           | Serialized (effective) display name, parsed with `parser`.                            | `Epic Sword`                    |
    | `pdc`         | Namespaced key                                              | Stored `byte`, `short`, `integer`, `long`, `float`, `double`, or `string`.            | `my custom value`               |
    | `potion`      | **`type`**, `effects`                                       | The potion effect type; effects use `type:amplifier:duration`. (selectable)           | `speed:1:1200`                  |
    | `type`        | —                                                           | Raw Bukkit material name.                                                             | `DIAMOND_SWORD`                 |
    | `unbreakable` | —                                                           | Whether the item is unbreakable.                                                      | `true`                          |

```scss title="Examples"
%held.name%
%held.name.parser:minedown%
%held.name.slot:OFF_HAND%
%held.name.slot:5.def:unknown%
%held.lore.select:0-2,4.parser:minimessage%
%held.enchants.select:0,2%
%held.flags.select:1-3%
%held.book.cfg:author%
%held.durability.cfg:max%
%held.firework.cfg:power%
%held.head.cfg:uuid%
%held.potion.cfg:effects.select:1%
%held.pdc.cfg:myplugin:custom_value%
```

## `Item`

__Context__: @snippet:placeholder-meta:independent@  
__Syntax__: `item.<id>.<property>`  
__Description__: Represents the specified property of the specified item.

The first argument is the name of the item (as defined in the _items_ section).
The `amount` argument displays the number of items in the players inventory and backpack,
the `left:x` gives the difference to the `x` value (when the amount is higher than the value it will be negative).
The `name` argument simply gives the defined name or an empty String, when not set
and `lore:x` displays the lore row with index `x` (starting with 0).
Just use `lore` to get the whole lore lines separated with newlines, to change them use `delimiter:<yourSeparator>`.
Both `name` and `lore` supports the `raw` subargument to get the text without formatting.

```scss title="Examples"
%item.stick.amount%
%item.stick.left:32%
%item.epic_sword.name%
%item.epic_sword.lore:0.raw%
%item.letter.lore.delimiter:,%
```

## `ItemDurability`

__Context__: @snippet:placeholder-meta:online@  
__Syntax__: `itemdurability.<slot>.[relative].[digits|percent]`  
__Description__: Represents the durability of the item in the specified slot.

The first argument is the slot.
An optional argument is `relative` which will display the durability of the item relative to the maximum
from 0 to 1, where 1 is the maximum. You can specify the amount of digits with the argument `digits:x`,
where `x` is a whole number. This default is 2 digits.
Additionally, you get the output in `percent` (inclusive the '%' symbol).

```scss title="Examples"
%itemdurability.HAND%
%itemdurability.CHEST.relative%
%itemdurability.CHEST.relative.percent%
%itemdurability.HEAD.relative.digits:5%
```

## `Location`

__Context__: @snippet:placeholder-meta:online@  
__Syntax__: `location.<format>.[precision]`  
__Description__: Represents the location of the player in the specified format.

The x, y and z coordinates, the world name, the yaw and pitch (head rotation).
There are also modes for the [Unified Location Formatting](Definition-Encyclopedia.md#unified-location-format) (ULF from now on)
which means that this placeholder can also be used in actions, conditions etc.
If you just specify `%location%` the placeholders will resolve to a ULF with yaw and pitch.
You can add two options to that base, one will give back parts of the ULF and the other will set to how many decimal places 
the placeholder will resolve. 

```scss title="Examples"
%location%           # -> 325;121;814;myWorldName;12;6
%location.xyz%       # -> 325 121 814 
%location.x%         # -> 325
%location.y%         # -> 121
%location.z%         # -> 814
%location.yaw%       # -> 12
%location.pitch%     # -> 6
%location.world%     # -> myWorldName
%location.ulfShort%  # -> 325;121;814;myWorldName
%location.ulfLong%   # -> 325;121;814;myWorldName;12;6

%location.x.2%       # -> 325.16
%location.ulfLong.5% # -> 325.54268;121.32186;814.45824;myWorldName;12.0;6.0
```

## `Npc`

__Context__: @snippet:placeholder-meta:independent@  
__Syntax__: `npc.<id>.<property>`  
__Description__: Represents the specified property of the specified npc.
 
Specifying an argument determines the return: the Npc name, or full name (with formatting).

Arguments:
  
- `name` - Return Npc name  
- `full_name` - Return Npc name with formatting  
- `location` - Return Npc location in the specified format, for details see the [location placeholder](#location).
  The general syntax is `%npc.<id>.location.<mode>.<precision>%`.

```scss title="Examples"
%npc.bob.name%
%npc.bob.full_name%

%npc.mayor.location%           # -> 325;121;814;npcWorldName;12;6
%npc.mayor.location.xyz%       # -> 325 121 814 
%npc.mayor.location.ulfLong.5% # -> 325.54268;121.32186;814.45824;npcWorldName;12.0;6.0
```

## `Objective`

__Context__: @snippet:placeholder-meta:online-offline@  
__Syntax__: `objective.<id>.<property>`  
__Description__: Represents the specified property of the specified objective.

The first argument is an ID of the objective as defined in the _objectives_ section (not the type).
Make sure that the player has this objective active or it will be replaced with nothing ("").
Second argument is the name of a property you want to display.
All properties are described in "Objectives List" chapter.

```scss title="Examples"
%objective.kill_zombies.left%
```

## `Player`

__Context__: @snippet:placeholder-meta:online-offline@  
__Syntax__: `player.<format>`  
__Description__: Represents the player's name in the specified format.

The placeholder `%player%` is the same as `%player.name%` and will display the name of the player.
`%player.display%` will use the display name used in chat and `%player.uuid%` will display the UUID of the player.

```scss title="Examples"
%player%
%player.name%
%player.display%
%player.uuid%
```

## `Point`

__Context__: @snippet:placeholder-meta:online-offline@  
__Syntax__: `point.<category>.<amount|left>`  
__Description__: Represents the number of points in the specified category.

It is also possible to display the remaining number of points to reach a certain number of points.
The first argument is the name of a category and the second argument is either `amount` or `left:x`, where `x` is a number.

See also the [`globalpoint` placeholder](#globalpoint).

```scss title="Examples"
%point.reputation.amount%
%point.reputation.left:15%
```

## `Quester`

__Context__: @snippet:placeholder-meta:online-offline@  
__Syntax__: `quester`  
__Description__: Represents the name of the quester in the current conversation.

If the player is not in a conversation, the placeholder is empty.

```scss title="Examples"
%quester%
```

## `RandomNumber`

__Context__: @snippet:placeholder-meta:independent@  
__Syntax__: `randomnumber.<min>.<max>.[decimal]`  
__Description__: Represents a random number in the specified range.

Without `decimal`, the placeholder returns a whole number.
Use `decimal` for an unrounded decimal, or `decimal:<places>` to round to that many decimal places (`decimal:0` returns
a whole number). If the minimum is higher than the maximum, the minimum is returned.

| Parameter           | Type            | Explanation                                                         |
|---------------------|-----------------|---------------------------------------------------------------------|
| min<br>[Number]     | Required        | The inclusive lower bound of the random number.                     |
| max<br>[Number]     | Required        | The inclusive upper bound of the random number.                     |
| decimal<br>[Number] | Flag<br>[0, -1] | Optional precision; a bare flag leaves the decimal value unrounded. |

```scss title="Examples"
%randomnumber.0.10%
%randomnumber.-70.70%
%randomnumber.{3.3}.112.decimal:2%
%randomnumber.0.{%location.y%}.decimal%
```

## `Section`

__Context__: @snippet:placeholder-meta:independent@  
__Syntax__: `section.<type>.<id>.[select].[limit].{shuffle}`  
__Description__: Represents a section as a list of all its elements as identifiers.

| Parameter               | Type                  | Explanation                                                                                                                    |
|-------------------------|-----------------------|--------------------------------------------------------------------------------------------------------------------------------|
| type<br>[Section]       | Required              | The parent section to target, e.g. `actions`, `conditions` etc.                                                                |
| id<br>[String]          | Required              | The identifier key of the targeted section. Nested sections must be put in `{}`.                                               |
| select<br>[SectionMode] | Optional<br>[first]   | Decides how subsections will be selected to list them. `last` starts with the last element and `random` selects them randomly. |
| limit<br>[Number]       | Optional<br>[NoLimit] | How many elements should be selected at max. Don't use it if you want to have all elements.                                    |
| shuffle<br>[Boolean]    | Flag<br>[false, true] | If the resulting list of elements should be shuffled. This won't be necessary if `select:random` is set.                       |
| count<br>[Boolean]      | Flag<br>[false, true] | If the result should be counted and represented as number instead. Will ignore `shuffle` and `select` if set to `true`.        |

*[SectionMode]: first, last, random
*[NoLimit]: Internally the maximum value for an integer is used, so there effectively is no limit.

```scss title="Examples"
%section.actions.mySection%
%section.actions.mySection.shuffle%
%section.objectives.mySection.select:random.limit:3%
%section.conditions.{my.deeply.nested.section}.select:random.limit:3%
```

??? example "Additional Explanation"

    The `section` placeholder is used to list all elements of a section by their identifier.
    This list might then be used in an action or condition that uses a list of identifiers.
    
    ```yaml
    actions:
      start2RandomObjectives: objective add %section.objectives.quest1.select:random.limit:2%
      startAllObjectives: objective add %section.objectives.quest1%
    objectives:
      quest1:
        a: jump 20
        b: tame HORSE 1
        c: kill 2
    ```
    
    In this example, the action `start2RandomObjectives` will start two random objectives in `quest1`, while the action
    `startAllObjectives` will start all three objectives in `quest1`.

## `Statistic`

__Context__: @snippet:placeholder-meta:online-offline@  
__Syntax__: `statistic.<statistic>.[material].[entity]`    
__Description__: Represents the specified statistic of a player.

There are a couple of statistics that require _either_ a material or an entity as a second argument.
Providing both will result in an error.
For more information about statistics, you can either visit the [Minecraft Wiki](https://minecraft.wiki/w/Statistics)
or the page of [all statistic values](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/Statistic.html).

| Parameter                                                                                            | Type               | Explanation                                              |
|------------------------------------------------------------------------------------------------------|--------------------|----------------------------------------------------------|
| statistic<br>[[Statistic](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/Statistic.html)]       | Required           | The statistic you want to read.                          |
| material<br>[[Material](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/Material.html)]          | Optional<br>[None] | The optional material for material-specific statistics.  |
| entity<br>[[EntityType](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/entity/EntityType.html)] | Optional<br>[None] | The optional entity type for entity-specific statistics. |

```scss title="Examples"
%statistic.jump%
%statistic.mine_block.material:diamond_block%
%statistic.kill_entity.entity:ZOMBIE%
```

## `Sync`

__Context__: @snippet:placeholder-meta:online-offline-independent@  
__Syntax__: `sync.<expression>`  
__Description__: Represents the value of the specified placeholder but resolved on the server's main thread.

Its syntax is identical to the [eval placeholder](#eval), but you should only use it if syncing is required.
If you encapsule multiple evaluations with `sync`, all sub-evaluations will be executed on the server's main thread 
and should be done with `eval` instead.

```scss title="Examples"
%sync.player.\%objective.placeholderStore.displayType\%%
%sync.player.\%eval.objective.\\\%objective.otherStore.targetStore\\\%.displayType\%%
```

## `Tag`

__Context__: @snippet:placeholder-meta:online-offline@  
__Syntax__: `tag.<name>.[papiMode]`  
__Description__: Represents whether a tag is set or not as a boolean value.

The placeholder will return true or false by default. If you add papiMode to the instruction it will return yes or no.
You can translate the papiMode's result by changing the values of `condition_placeholder_met` and `condition_placeholder_not_met`
in the messages.yml config.

```scss title="Examples"
%tag.test%
%tag.test.papiMode%
```

## `Translate`

__Context__: @snippet:placeholder-meta:online-offline-independent@  
__Syntax__: `translate.<name>`  
__Description__: Represents a text of the specified constant.

Translatable [constants](#constant) support language keys similar how conversations do.
Like the other multi-language elements, they use the default language as a fallback if the profile's language is missing.
Placeholder creation fails if the default language is not specified as a key.
They are defined in the *constants* section like this:

```YAML
constants:
  village_name:
    de-DE: Steindorf
    en-US: Stone Village
  town:
    village:
      name:
        de-DE: Dorf
        en-US: Village
```

To use a `translate` placeholder, you must use `%translate.translatableName%`:

```scss title="Examples"
%translate.village_name%
%translate.{town.village.name}%
```

## `Version`

__Context__: @snippet:placeholder-meta:independent@  
__Syntax__: `version.[plugin]`  
__Description__: Represents the version of the specified plugin.

You can optionally add the name of the plugin as an argument to display version of another plugin.

```scss title="Examples"
%version.Citizens%
```

## `World`

__Context__: @snippet:placeholder-meta:online-offline-independent@  
__Syntax__: `world.<property>.[name].[uuid]`  
__Description__: Represents the specified property of a world.

If you don't specify a world by `name` or `uuid`, the placeholder will use the world of the player.
In a player-independent context, you must specify either a `name` or a `uuid` or an error will occur.
You may also never specify both at the same time. A player world will be overwritten by a world specified by `name` or `uuid`.

| Parameter         | Type                | Explanation                                      |
|-------------------|---------------------|--------------------------------------------------|
| property          | Required            | The property to read from the world.             |
| name <br>[String] | Optional <br>[None] | The name of the world to read the property from. |
| uuid <br>[String] | Optional <br>[None] | The UUID of the world to read the property from. |

??? example "Available Properties"
    
    The following properties can be used with the `world` placeholder:
    
    | Property           | Type    | Explanation                                             |
    |--------------------|---------|---------------------------------------------------------|
    | `name`             | String  | The name of the world.                                  |
    | `uuid`             | String  | The unique identifier (UUID) of the world.              |
    | `environment`      | String  | The environment type (NORMAL, NETHER, THE_END, CUSTOM). |
    | `seed`             | Number  | The world seed.                                         |
    | `difficulty`       | String  | The current difficulty level.                           |
    | `time`             | Number  | The relative time on the world.                         |
    | `fulltime`         | Number  | The full time on the world.                             |
    | `gametime`         | Number  | The game time on the world.                             |
    | `playercount`      | Number  | The number of players currently in this world.          |
    | `entitycount`      | Number  | The total number of entities in this world.             |
    | `tileentitycount`  | Number  | The number of tile entities in this world.              |
    | `chunkcount`       | Number  | The total number of chunks in this world.               |
    | `loadedchunkcount` | Number  | The number of chunks that are currently loaded.         |
    | `pvp`              | Boolean | Whether PVP is enabled in this world.                   |
    | `storming`         | Boolean | Whether it is currently storming.                       |
    | `thundering`       | Boolean | Whether it is currently thundering.                     |
    | `weatherduration`  | Number  | The duration of the current weather.                    |

```scss title="Examples"
%world.name%
%world.playercount.name:world_the_end%
```

--8<-- "instruction-datatypes.md"
