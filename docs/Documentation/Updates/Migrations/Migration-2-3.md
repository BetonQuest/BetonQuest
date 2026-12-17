---
icon: material/upload
search:
  boost: 0.8
---
This guide explains how to migrate from the latest BetonQuest 2.X version to BetonQuest 3.X.

**The majority of changes will be migrated automatically. However, some things must be migrated manually.**

!!! warning 
    Before you start migrating, you should **back up your server**!

!!! info
    You need to set `legacy` as version in your `package.yml` (for both QuestPackages and -Templates)
    to automatically migrate from "not versioned".
    ```yaml title="Required version"
    package:
      version: legacy
    ```

## Changes

@snippet:migration:migration-types@

- [3.0.0-DEV-58 - Delete messages.yml](#300-dev-58-delete-messagesyml) :thunder_cloud_rain:
- [3.0.0-DEV-65 - Delete menuConfig.yml](#300-dev-65-delete-menuconfigyml) :thunder_cloud_rain:
- [3.0.0-DEV-71 - Renamed Translation Keys](#300-dev-71-renamed-translation-keys) :sun:
- [3.0.0-DEV-99 - BossBar Style](#300-dev-99-bossbar-style) :thunder_cloud_rain:
- [3.0.0-DEV-114 - Npc Rework](#300-dev-114-npc-rework) :thunder_cloud_rain:
- [3.0.0-DEV-135 - Citizens Adaption to NpcID](#300-dev-135-citizens-adaption-to-npcid) :thunder_cloud_rain:
- [3.0.0-DEV-142 - Conversation Sounds](#300-dev-142-conversation-sounds) :thunder_cloud_rain:
- [3.0.0-DEV-217 - Item Type](#300-dev-217-item-type) :sun:
- [3.0.0-DEV-232 - Singular to Plural](#300-dev-232-singular-to-plural) :sun:
- [3.0.0-DEV-233 - `pickrandom` event](#300-dev-233-pickrandom-event) :sun:
- [3.0.0-DEV-244 - Menu Item move](#300-dev-244-menu-item-move) :sun:
- [3.0.0-DEV-267 - MoonPhases rename](#300-dev-267-moonphase-rename) :sun:
- [3.0.0-DEV-274 - String List remove](#300-dev-274-string-list-remove) :sun:
- [3.0.0-DEV-277 - Rename Constants](#300-dev-277-rename-constants) :white_sun_cloud:
- [3.0.0-DEV-284 - Change Head Owner](#300-dev-284-change-head-owner) :sun:
- [3.0.0-DEV-299 - NPC events rename](#300-dev-299-npc-events-rename) :sun:
- [3.0.0-DEV-306 - MMOItems Item Type](#300-dev-306-mmoitems-item-type) :thunder_cloud_rain:
- [3.0.0-DEV-313 - Folder Time Unit](#300-dev-313-folder-time-unit) :white_sun_cloud:
- [3.0.0-DEV-316 - Chest Conversation IO](#300-dev-316-chest-conversation-io) :thunder_cloud_rain:
- [3.0.0-DEV-329 - Delete `menu_conv_io` settings](#300-dev-329-delete-menu_conv_io-settings) :thunder_cloud_rain:
- [3.0.0-DEV-337 - Menu Conversation IO line wrapping](#300-dev-337-menu-conversation-io-components) :white_sun_cloud:
- [3.0.0-DEV-365 - Menu Conversation IO line wrapping rework](#300-dev-365-menu-conversation-io-line-wrapping-rework) :sun:
- [3.0.0-DEV-394 - Cross packages are now referenced with `>` instead of `.`](#300-dev-394-cross-packages-are-now-referenced-with-instead-of) :thunder_cloud_rain:
- [3.0.0-DEV-408 - Journal entry separator](#300-dev-408-journal-entry-separator) :white_sun_cloud:
- [3.0.0-DEV-416 - Simple Item TextParser](#300-dev-416-simple-item-textparser) :thunder_cloud_rain:
- [3.0.0-DEV-444 - Simple Item QuestItem](#300-dev-444-simple-item-questitem) :thunder_cloud_rain:
- [3.0.0-DEV-465 - PacketEvents instead of ProtocolLib](#300-dev-465-packetevents-instead-of-protocollib) :white_sun_cloud:
- [3.0.0-DEV-488 - Remove Legacy Point Multiply](#300-dev-488-remove-legacy-point-multiply) :sun:
- [3.0.0-DEV-494 - Add native `menu` conversation io](#300-dev-494-add-native-menu-conversation-io) :white_sun_cloud:
- [3.0.0-DEV-511 - Dynamize `top:` Hologram Line](#300-dev-511-dynamize-top-hologram-line) :sun:
- [3.0.0-DEV-562 - Rename `events` to `actions`](#300-dev-562-rename-events-to-actions) :sun:
- [3.0.0-DEV-635 - Brewery Item Type](#300-dev-635-brewery-item-type) :thunder_cloud_rain:
- [3.0.0-DEV-673 - `auto-once` Objectives](#300-dev-673-auto-once-objectives) :sun:
- [3.1.0-DEV-13 - Reshape burn action](#310-dev-13-reshape-burn-action) :sun:
- [3.4.0-DEV-7 - Rename EffectLib `particle` action to `el_particle`](#340-dev-7-rename-effectlib-particle-action-to-el_particle) :sun:
- [3.4.0-DEV-15 - `fly`, `sneak` and `burning` conditions](#340-dev-15-fly-sneak-and-burning-conditions) :sun:
- [3.4.0-DEV-22 - Remove `run` action](#340-dev-22-remove-run-action) :sun:
- [3.4.0-DEV-42 - Migrate `check` conditions](#340-dev-42-remove-check-conditions) :sun:
- [3.4.0-DEV-43 - Migrate `randomnumber` placeholder](#340-dev-43-migrate-randomnumber-placeholder) :sun:
- [3.4.0-DEV-51 - Quote `randomnumber` placeholder bounds](#340-dev-51-quote-randomnumber-placeholder-bounds) :sun:
- [3.4.0-DEV-51 - Replace legacy math placeholder](#340-dev-51-replace-legacy-math-placeholder) :sun:
- [3.4.0-DEV-58 - Quote `constant` and `translate` placeholder paths](#340-dev-58-quote-constant-and-translate-placeholder-paths) :sun:

### 3.0.0-DEV-58 - Delete messages.yml :thunder_cloud_rain:

The `messages.yml` file has been removed.
All messages are now stored in the `lang` folder, you can also customize them there and add new languages.
If you still have the old messages.yml file, you get a warning in the console.
If you don't have any custom messages,
you can delete the file safely otherwise you should move the messages to the new location.

### 3.0.0-DEV-65 - Delete menuConfig.yml :thunder_cloud_rain:

The "_menuConfig.yml_" file has been removed.
If you had the option `default_close` configured, you can now find this option in the "_config.yml_" file.
All translations in the config where also moved to the `lang` folder,
so also here you need to move your custom translations.

### 3.0.0-DEV-71 - Renamed Translation Keys :sun:

??? info "Automated Migration"
    *The migration is automated. You shouldn't have to do anything.*
    
    -------------

    All translations where moved from the messages.yml file to individual files in the `lang` folder.
    Also all keys for the langusges have been renamed to match the new lang-region format, where lang and region are always two letters.  
    So the mapping of the old to the new keys is as follows:
    
    | Old Key | New Key | Old Key | New Key | Old Key | New Key | Old Key | New Key |
    |---------|---------|---------|---------|---------|---------|---------|---------|
    | en      | en-US   | de      | de-DE   | es      | es-ES   | fr      | fr-FR   |
    | hu      | hu-HU   | it      | it-IT   | nl      | nl-NL   | pl      | pl-PL   |
    | pt-br   | pt-BR   | pt-pt   | pt-PT   | ru      | ru-RU   | vi      | vi-VN   |
    | cn      | zh-CN   |         |         |         |         |         |         |
    
    If you have custom translations, you need to move them to the new `lang` folder.
    Because the keys have been renamed, you need to rename the keys in some parts of config files and scripts.
    
    ```YAML title="new config.yml"
        language: en-US
    ```
    
    <div class="grid" markdown>
    
    ```YAML title="Old Syntax Events"
    events:
      notify: notify {en} English text {de} Deutscher text
    ```
    
    ```YAML title="New Syntax Events"
    events:
      notify: notify {en-US} English text {de-DE} Deutscher text
    ```
    
    </div>
    
    And the most complicated change is everywhere you used multiple languages in sections, here is only one example:
    
    <div class="grid" markdown>
    
    ```YAML title="Old Conversation"
    conversations:
      unkown:
        quester:
          en: Jane Doe
          de: Erika Mustermann
    ```
    
    ```YAML title="New Conversation"
    conversations:
      unkown:
        quester:
          en-US: Jane Doe
          de-DE: Erika Mustermann
    ```
    
    </div>
    
    The same applies to all other sections where you used multiple languages, this should be a complete list:
    
    - `conversations.*.quester`
    - `conversations.*.NPC_options.*.text`
    - `conversations.*.player_options.*.text`
    - `compass.*.name`
    - `cancel.*.name`
    - `journal.*`
    - `journal_main_page.*.text`
    - `menus.*.items.*.text`

### 3.0.0-DEV-99 - BossBar Style :thunder_cloud_rain:

As the bossbar is now implemented with the adventure API, the style of a bossbar now has different values.
The new ones can be seen here: [Style](https://jd.advntr.dev/api/4.25.0/net/kyori/adventure/bossbar/BossBar.Overlay.html)

<div class="grid" markdown>

```YAML title="Old Syntax"
events:
  bossbar: notify "Time left" io:bossbar
    barColor:purple stay:100 style:SEGMENTED_12
```

```YAML title="New Syntax"
events:
  bossbar: notify "Time left" io:bossbar
    barColor:purple stay:100 style:NOTCHED_12
```

</div>

### 3.0.0-DEV-114 - Npc Rework :thunder_cloud_rain:

To support more Npc plugins than just Citizens the system got a rework.

Npcs are now addressed with IDs and defined in the `npcs` section.
Starting conversations with Npc interaction is moved inside the `npc_conversations` section.

Also, the `teleportnpc` event (now called action) got renamed to `npcteleport`. That change is automated, when updating to version
3.0.0-DEV-299 or newer.

In addition, the `npc` variable (now called placeholder) to get the quester name of the current conversation got
changed to `quester`. That change is automated.

You can keep most of the syntax when you use the Citizens Npc id as their BetonQuest identifier,
but changing the "name" makes the difference more clear.

Also, the `citizens_npcs_by_name` configuration option was removed in favor of the
[`byName`](../../Reference/Integrations-List/NPCs/Citizens.md) argument.

<div class="grid" markdown>

```YAML title="Old Syntax"
npcs:
  '0': "HansConv" #(1)!
  '1': "HansConv"
events:
  teleportNpc: teleportnpc 0 100;200;300;world #(2)!
conditions:
  nearNpc: npcdistance 0 10 #(2)!
  nearNpcTwo: npcdistance 1 10
conversations:
  HansConv: #(3)!
    quester: Hans
    first: Hello
    NPC_options:
      Hello:
        text: Hello Adventurer!
```

1. The conversation the interaction with the Npc will start.
2. The `0` is here the citizens npc id.
3. The conversation name as used in the `npcs` section.

```YAML title="New Syntax"
npcs:
  0: "citizens 0" #(1)!
  HansTwo: "citizens 1" #(2)!
  
npc_conversations:
  0: HansConv #(3)!
  HansTwo: HansConv #(4)!
events:
  teleportNpc: npcteleport 0 100;200;300;world #(3)!
conditions:
  nearNpc: npcdistance 0 10 #(3)!
  nearNpcTwo: npcdistance HansTwo 15 #(4)!
conversations:
  HansConv:
    quester: Hans
    first: Hello
    NPC_options:
      Hello:
        text: Hello Adventurer!
```

1. The `0` before the ':' is now the BetonQuest ID, where the `citizens 0` defines the Npc with id "0" from the 
Citizens integration. 
2. Here we use a name for the id to make the difference more clear.
3. The `0` is here the BetonQuest NpcID but stays the same.
4. An example of a "renamed" reference.
5. The Npcs that start this conversation.
</div>

### 3.0.0-DEV-135 - Citizens Adaption to NpcID :thunder_cloud_rain:

To streamline usage of Npcs the Citizens specific events (now called actions) and objective now also use the NpcID introduced in 3.0.0-DEV-114.

Also, the `movenpc` and `stopnpc` events (now called actions) are renamed into `npcmove` and `npcstop`. These renames are automated, when 
updating to version 3.0.0-DEV-299 or newer.

As in the migration above stated you can either use a descriptive name as the id or use the numeric Citizens id of the Npc.

<div class="grid" markdown>

```YAML title="Old Syntax"
events:
  move: movenpc 0 100;200;300;world #(1)!
  stop: stopnpc 0
objectives:
  kill: npckill 1 amount:5 events:reward
```

1. The `0` is here the citizens npc id.

```YAML title="New Syntax"
npcs:
  0: "citizens 0" #(1)!
  thief: "citizens thief byName"

events:
  move: npcmove 0 100;200;300;world
  stop: npcstop 0 #(2)!
objectives:
  kill: npckill thief amount:5 events:reward
```

1. The `0` before the ':' is now the BetonQuest ID, where the `citizens 0` defines the Npc with id "0" from the 
Citizens integration. 
2. The `0` is here the BetonQuest NpcID but stays the same.
</div>

### 3.0.0-DEV-142 - Conversation Sounds :thunder_cloud_rain:

The start and stop sound in the configuration for conversations were removed in favor of the notification system,
that now also has the two new build in categories `conversation_start` and `conversation_end`.
Also the messages it self are now printed in every conversation and can now be configured with the notification system.

To get the previous sounds back, you need to configure it now like the following in any quest package:

<div class="grid" markdown>

```YAML title="Old Syntax (config.yml)"
sounds:
  start: ENTITY_VILLAGER_AMBIENT
  end: ENTITY_VILLAGER_YES
```

```YAML title="New Syntax"
notifications:
  conversation_start:
    sound: ENTITY_VILLAGER_AMBIENT
  conversation_end:
    sound: ENTITY_VILLAGER_YES
```

</div>

If you want to disable the the start and end message, now you can configure the following:

````YAML title="Disable Messages"
notifications:
  conversation_start:
    io: suppress
  conversation_end:
    io: suppress
````

and if you only want sounds and no message, you use `sound` instead of `suppress` as io.

### 3.0.0-DEV-217 - Item Type :sun:

??? info "Automated Migration"
    *The migration is automated. You shouldn't have to do anything.*
    
    -------------

    To allow usage of 3rd-party items in QuestItems the standard definition is now prefixed with `simple`.
    
    <div class="grid" markdown>
    
    ```YAML title="Old Syntax"
    items:
      blizz: "DIAMOND_SWORD name:The_Blizz lore:Made_of_Ice"
    ```
    
    ```YAML title="New Syntax"
    items:
      blizz: "simple DIAMOND_SWORD name:The_Blizz lore:Made_of_Ice"
    ```

    </div>

### 3.0.0-DEV-232 - Singular to Plural :sun:

??? info "Automated Migration"
    *The migration is automated. You shouldn't have to do anything.*
    
    -------------

    BetonQuest allows a lot of lists (comma separated values) to reference for example events (now called actions) and conditions.
    In the past the key of those lists was always `event` or `condition`.
    Then someone introduced the first plural `events` and `conditions`, and so the project supported both.
    As this leads into a lot of bad code and confusion, we decided to remove the singular version.
    Therefore the follorwing changes were made:
    
    - objectives - `event` and `condition` are now `events` and `conditions`
    - events - `condition` is now `conditions`
    - menus - `condition` is now `conditions`
    - conversations - options `condition`, `event`, `pointer` and `extend` are now `conditions`, `events`, `pointers` and `extends`
    
    <div class="grid" markdown>
    
    ```YAML title="Old Syntax"
    objectives:
      action: action LEFT ANY global persistent event:notify condition:sneak
    ```
    
    ```YAML title="New Syntax"
    objectives:
      action: action LEFT ANY global persistent events:notify conditions:sneak
    ```

    </div>

### 3.0.0-DEV-233 - `pickrandom` event :sun:

??? info "Automated Migration"
    *The migration is automated. You shouldn't have to do anything.*
    
    -------------

    To allow a list of events (now called actions) also containing variables (now called placeholders) in any form, it is not possible
    anymore to use the percentage, instead the tilde `~` is used to separate the chance from the event.
    
    <div class="grid" markdown>
    
    ```YAML title="Old Syntax"
    events:
      pickRandom: pickrandom 1%pickRandom1,2%pickRandom2,3%pickRandom3
    ```
    
    ```YAML title="New Syntax"
    events:
      pickRandom: pickrandom 1~pickRandom1,2~pickRandom2,3~pickRandom3
    ```

    </div>

### 3.0.0-DEV-244 - Menu Item move :sun:

??? info "Automated Migration"
    *The migration is automated. You shouldn't have to do anything.*
    
    -------------

    To use a Menu Item in multiple Menus they are now defined in their own `menu_items` section.
    
    <div class="grid" markdown>
    
    ```YAML title="Old Syntax"
    menus:
      questMenu:
        height: 4
        title: "&6&lQuests"
        bind: "openMenuItem"
        command: "/quests"
        slots:
          4: "reputation"
          5-8: "filler,filler,filler,filler"
    
        items:
          reputation:
            item: "xpBottle"
            amount: 1
            text:
                - "&2Quest Level: &6&l%point.quest_reputation.amount%"
            close: true
          filler:
            text: "&a "
            item: "filler"
    ```
    
    ```YAML title="New Syntax"
    menus:
      questMenu:
        height: 4
        title: "&6&lQuests"
        bind: "openMenuItem"
        command: "/quests"
        slots:
          4: "reputation"
          5-8: "filler,filler,filler,filler"
    
    menu_items:
      reputation:
        item: "xpBottle"
        amount: 1
        text:
            - "&2Quest Level: &6&l%point.quest_reputation.amount%"
        close: true
      filler:
        text: "&a "
        item: "filler"
    ```
    
    </div>

### 3.0.0-DEV-267 - MoonPhase rename :sun:

??? info "Automated Migration"
    *The migration is automated. You shouldn't have to do anything.*
    
    -------------
    
    The `mooncycle` condition was renamed to `moonphase` and instead of numbers, which stood for the mood phases, 
    the names of the moon phases are now used directly.
    
    <div class="grid" markdown>
    
    ```YAML title="Old Syntax"
    conditions:
      mooncycle: mooncycle 1
      otherMooncycle: mooncycle 2 world:world
    ```
    
    ```YAML title="New Syntax"
    conditions:
      moonphase: moonphase NEW_MOON
      otherMoonphase: moonphase FULL_MOON world:world
    ```
    
    </div>

### 3.0.0-DEV-274 - String List remove :sun:

??? info "Automated Migration"
    *The migration is automated. You shouldn't have to do anything.*
    
    -------------
    
    All string lists (lists that are new lines with dashes) at unusual places are now replaced with a comma separated list.
    This includes:
    
    - `npcs` in the `npc_holograms` section
    - `npcs`, `conditions` and `locations` in the `effectlib` section

    <div class="grid" markdown>
    
    ```YAML title="Old Syntax"
    effectlib:
      effect1:
        class: VortexEffect
        npcs:
          - NPC1
          - NPC2
          - NPC3
    ```
    
    ```YAML title="New Syntax"
    effectlib:
      effect1:
        class: VortexEffect
        npcs: NPC1,NPC2,NPC3
    ```
    
    </div>

### 3.0.0-DEV-277 - Rename Constants :white_sun_cloud:

??? info "Automated Migration"
    *The migration is automated. You shouldn't have to do anything.*
    
    -------------
    
    "Global Variables" have been replaced by "Constants" to better reflect their purpose
    and also to integrate them into the existing variable system (now called placeholder system).
    
    <div class="grid" markdown>
    
    ```YAML title="Old Syntax"
    variables:
      MyVariable: Hello
      MyCustomVariable: $MyVariable$ World
    events:
      sendNotify: notify $MyCustomVariable$
    ```
    
    ```YAML title="New Syntax"
    constants:
      MyVariable: Hello
      MyCustomVariable: %constant.MyVariable% World
    events:
      sendNotify: notify %constant.MyCustomVariable%
    ```
    
    </div>

### 3.0.0-DEV-284 - Change Head Owner :sun:

??? info "Automated Migration"
    *The migration is automated. You shouldn't have to do anything.*
    
    -------------
    
    To allow pre-parsing of `constant` variables (now called placeholders) in `simple` Quest Items the `owner:%player%`
    has been replaced with `owner:`.
    
    <div class="grid" markdown>
    
    ```YAML title="Old Syntax"
    items:
      head: simple PLAYER_HEAD owner:%player%
    ```
    
    ```YAML title="New Syntax"
    items:
      head: 'simple PLAYER_HEAD owner:'
    ```
    
    </div>

### 3.0.0-DEV-299 - NPC events rename  :sun:

??? info "Automated Migration"
    *The migration is automated. You shouldn't have to do anything.*
    
    -------------
    
    Some NPC events were renamed in the versions [3.0.0-DEV-114 - Npc Rework](#300-dev-114-npc-rework) and [3.0.
    0-DEV-135 - Citizens Adaption to NpcID](#300-dev-135-citizens-adaption-to-npcid). These renames are automated now.

### 3.0.0-DEV-306 - MMOItems Item Type :thunder_cloud_rain:

MMOItems is now integrated into the item system.

Instead of using mmo specific pickup objectives or item conditions and events (now called actions) it now uses the standard implementations.
The following obsolete implementations were removed:

- `mmoitem` condition
- `mmohand` condition
- `mmoitemgive` event (now called actions)
- `mmoitemtake` event (now called actions)
- `mmoitemcraft` objective

<div class="grid" markdown>

```YAML title="Old Syntax"
conditions:
  hand: mmohand ARMOR SKELETON_CROWN
  inventory: mmoitem ARMOR SKELETON_CROWN
events:
  give: mmoitemgive ARMOR SKELETON_CROWN
  take: mmoitemtake ARMOR SKELETON_CROWN
objectives:
  craft: mmoitemcraft ARMOR SKELETON_CROWN
```

```YAML title="New Syntax"
items:
  crown: mmoitem ARMOR SKELETON_CROWN
conditions:
  hand: hand crown
  inventory: item crown
events:
  give: give crown
  take: take crown
objectives:
  craft: craft crown
```

</div>

The `mmoitemupgrade` and `mmoitemapplygem` objectives exist unchanged.

### 3.0.0-DEV-313 - Folder Time Unit :white_sun_cloud:

??? info "Automated Migration"
    *The migration is automated. You shouldn't have to do anything.*
    
    -------------
    
    To allow variables (now called placeholders) for the time unit in the `folder` event (now called action), the time unit now needs a key `unit`.
    
    <div class="grid" markdown>
    
    ```YAML title="Old Syntax"
    events:
      setBlocks: folder block1,block2,block3 period:10 ticks
    ```
    
    ```YAML title="New Syntax"
    events:
      setBlocks: folder block1,block2,block3 period:10 unit:ticks
    ```
    
    </div>

### 3.0.0-DEV-316 - Chest Conversation IO :thunder_cloud_rain:

To make future changes possible and to improve the possibility to add new features,
the display `item` is now defined in a new section called `properties`.

<div class="grid" markdown>

```YAML title="Old Syntax"
conversations:
  #...
    player_options:
      exampleOption:
        text: "{diamond}This is an example option"
```

```YAML title="New Syntax"
conversations:
  #...
    player_options:
      exampleOption:
        text: "This is an example option"
        properties:
          item: "diamond"
items:
  diamond: "DIAMOND"
```

</div>

### 3.0.0-DEV-329 - Delete `menu_conv_io` settings :thunder_cloud_rain:

All options configured in the `menu_conv_io` section in quest packages,
are now defined in the '_config.yml_' under the path `conversations.io.menu`.

### 3.0.0-DEV-337 - Menu Conversation IO components :white_sun_cloud:

The new used components don't need the settings `conversation.io.menu.option_selected_reset`,
`conversation.io.menu.option_text_reset` and `conversation.io.menu.npc_text_reset` anymore and also the menu
conversation IO text wrapping was reworked.
As a result the `line_length` unit is now in pixels instead of characters.
This means that the old value is multiplied by 6.
As a result, the default value is now 320 pixels instead of 50 characters what is more precise and allows more text.
The default value is migrated automatically, but if you have a custom value, you need to change it manually.
The same applies to all the actual printed texts, all default values are automatically migrated,
but if you have custom configurations, you need to change them manually to the new message parser format.

<div class="grid" markdown>

```YAML title="Old config.yml"
conversation:
  io:
    menu:
      line_length: 50
      npc_text_reset: '&f'
      option_text_reset: '&b'
      option_selected_reset: '&f'
      # More settings...
      npc_text: '&l &r&f{npc_text}'
      # More settings...
```

```YAML title="New config.yml"
conversation:
  io:
    menu:
      line_length: 320
      # More settings...
      npc_text: '@[minimessage] <white>{npc_text}'
      # More settings...
```

</div>

### 3.0.0-DEV-365 - Menu Conversation IO line wrapping rework :sun:

??? info "Automated Migration"
    *The migration is automated. You shouldn't have to do anything.*
    
    -------------
    
    The Menu Conversation IO get a rework to improve and fix some line wrapping behaviors.
    As a result, the following settings were renamed and some new settings were added.
    
    <div class="grid" markdown>
    
    ```YAML title="Old config.yml"
    conversation:
      io:
        menu:
          selection_cooldown: 10
          start_new_lines: 10
          npc_name_newline_separator: true
          npc_text_fill_new_lines: true
          npc_wrap: '@[minimessage] '
          option_wrap: '@[minimessage]    '
          option_selected: '@[minimessage] <gray>» <dark_gray>[ <white><underlined>{option_text}</underlined></white> ]'
          option_selected_wrap: '@[minimessage]    <white><underlined>'
          npc_name_format: '@[minimessage]<yellow>{npc_name}'
    ```
    
    ```YAML title="New config.yml"
    conversation:
      io:
        menu:
          rate_limit: 10
          line_fill_before: 10
          npc_name_seperator: true
          options_seperator: true
          npc_text_wrap: '@[minimessage] '
          option_text_wrap: '@[minimessage]    '
          option_selected_text: '@[minimessage] <gray>» <dark_gray>[ <white><underlined>{option_text}</underlined></white> ]'
          option_selected_text_wrap: '@[minimessage]    <white><underlined>'
          npc_name: '@[minimessage]<yellow>{npc_name}'
          line_count: 10
    ```
    
    </div>

### 3.0.0-DEV-394 - Cross packages are now referenced with `>` instead of `.` :thunder_cloud_rain:

To fix some issues where it was not clear if a variable (now called placeholder) or a package is referenced as both use a dot `.` as separator,
the cross package reference now uses a greater than `>` symbol.
This migration is actually automated, but there are so many edge cases that it is likely that some things are not
migrated correctly. Most cases should bring up a warning or error in the console, you can fix them manually.
But there are also some edge cases that are not detected, you may need to check all cross package references manually.

<div class="grid" markdown>

```YAML title="Old package"
objectives:
  myObjective: login
    conditions:OtherPackage.myCondition
    events:OtherPackage.myEvent
events:
  myEvent: notify Test
    conditions:OtherPackage.myCondition
```

```YAML title="New package"
objectives:
  myObjective: login
    conditions:OtherPackage>myCondition
    events:OtherPackage>myEvent
events:
  myEvent: notify Test
    conditions:OtherPackage>myCondition
```

</div>

That's how to do this in general, but there are a lot of edge cases, so please check all cross package references.
Some well known edge cases are:

- The `run` events (now called actions) is not migrated, as it is too complex
- Variables (now called placeholders) are not migrated:
    - They used `.` as separator what means that they previously conflicted with cross package references so it can not be detected reliably.
    - A special case for variables (now called placeholders) are some `ph` variables and the `math.calc` variable.
      They can contain a `>` as cross package reference or for some other reason.
      It is necessary to escape the `>` with a backslash `\>` inside those variables (now called placeholders).
- Constants are not migrated, as we don't know in which context they are used.
- Commands executed in other scripts are not migrated, as we don't have access to this content.

### 3.0.0-DEV-408 - Journal entry separator :white_sun_cloud:

??? info "Automated Migration"
    *The migration is automated. You shouldn't have to do anything.*
    
    -------------
    
    The journal now does not have a `show_separator` option anymore. Instead only the `separator` setting is used.
    
    If `show_separator` was previously false the `separator` needs to contain a newline.

    <div class="grid" markdown>
    
    ```YAML title="Old config.yml"
    journal:
      separator: "---------------"
      show_separator: false
    ```
    
    ```YAML title="New config.yml"
    journal:
      separator: "@[minimessage]<newline>"
    ```
    
    </div>

    If the option was true, a newline needs to be added before the previous separator.
    
    <div class="grid" markdown>
    
    ```YAML title="Old config.yml"
    journal:
      separator: "---------------"
      show_separator: true
    ```
    
    ```YAML title="New config.yml"
    journal:
      separator: "@[minimessage]<newline>---------------"
    ```
    
    </div>

### 3.0.0-DEV-416 - Simple Item TextParser :thunder_cloud_rain:

The `simple` items now use the text parser for the `name` and `lore` as well as for books the `title`, `author` and `text`.
With that underscores won't be replaced anymore, instead you have to use quoting.

<div class="grid" markdown>

```YAML title="Old items"
items:
  holySword: simple DIAMOND_SWORD
    name:&4Sword_made_of_Holy_Concrete
    lore:&cOnly_this_sword_can_kill_the_Lord_Ruler
  book: simple WRITTEN_BOOK
    title:Malleus_Maleficarum author:&eGallus_Anonymus
    text:Lorem_ipsum_dolor_sit_amet,\nconsectetur_adipiscing_elit.|Pellentesque_ligula_urna(...)
```

```YAML title="New items"
items:
  holySword: simple DIAMOND_SWORD
    "name:&4Sword made of Holy Concrete"
    "lore:<red>Only this sword can kill the Lord Ruler"
  book: simple WRITTEN_BOOK
    "title:Malleus Maleficarum" "author:&eGallus Anonymus"
    "text:Lorem ipsum dolor sit amet, <newline>consectetur adipiscing elit. |Pellentesque ligula urna(...)"
```

</div>

### 3.0.0-DEV-444 - Simple Item QuestItem :thunder_cloud_rain:

The way to identify "QuestItems" which can be stored in the backpack has been changed.

For the `simple` Item that means the `quest-item` tag is used instead of the lore.
That option also adds the lore line in the player's language if you enable `item.quest.lore` in the '_config.yml_'.

All QuestItems in the backpack are migrated automatically and Items in player's inventories will also be migrated
with `item.quest.update_legacy_on_join` enabled in the '_config.yml_'.

<div class="grid" markdown>

```YAML title="Old items (in english)"
items:
  sword: simple DIAMOND_SWORD "lore:&2Quest Item"
```

```YAML title="New items"
items:
  sword: simple DIAMOND_SWORD quest-item
```

</div>

### 3.0.0-DEV-465 - PacketEvents instead of ProtocolLib :white_sun_cloud:

The usage of ProtocolLib was replaced with PacketEvents.
This means you now need to install PacketEvents on your server to use the same features as before.

If you previously disabled the interceptor with the `display_missed` config option that is now removed,
you now need to set the interceptor to `none`.

??? info "Automated Migration"
    *The migration is automated. You shouldn't have to do anything.*
    
    -------------
    
    - `packet` interceptor was renamed to `packetevents`
    - new config option `display_history` defaults to `true`, and only works with packetevents interceptor

### 3.0.0-DEV-488 - Remove Legacy Point Multiply :sun:

??? info "Automated Migration"
    *The migration is automated. You shouldn't have to do anything.*
    
    -------------
    
    To fix certain instruction parsing issues the `money` event (now called actions) no longer allows the `*` in front of the amount
    and instead now has a `multiply` argument.
    
    In practice, this syntax could also be used in the "point", "globalpoint" and "score" events.
    It has now been permanently removed from there as well.
    
    <div class="grid" markdown>
    
    ```YAML title="Old Syntax"
    events:
      winLottery: "money *7 notify"
      applyBonus: "score kill *1.2"
      bigProgress: "globalpoint progress *2"
    ```
    
    ```YAML title="New Syntax"
    events:
      winLottery: "money 7 multiply notify"
      applyBonus: "score kill 1.2 action:multiply"
      bigProgress: "globalpoint progress 2 action:multiply"
    ```
    
    </div>

### 3.0.0-DEV-494 - Add native `menu` conversation io :white_sun_cloud:

With 1.21.4 a Minecraft native input handling was added. That allows to not require PacketEvents for the
`menu` conversation io anymore.

The old `menu` io was renamed to `packetevents` and a new `menu` io was added.
In addition, a new `set_speed` option was added to achieve a zoom effect and disable "rubber banding" in the new `menu`.

When you have set an `conversationIO: menu` and want to use the `packetevents` you have to change it manually.

<div class="grid" markdown>

```YAML title="Old conversation"
conversations:
  HansConv:
    conversationIO: menu
```

```YAML title="New conversation"
conversations:
  HansConv:
    conversationIO: packetevents
```

</div>

??? info "Automated Migration"
    *The migration is automated. You shouldn't have to do anything.*
    
    -------------
    
    The default conversation io was adjusted as following:
    
    <div class="grid" markdown>
    
    ```YAML title="Old config.yml"
    conversation:
      default_io: menu,tellraw
    ```
    
    ```YAML title="New config.yml"
    conversation:
      default_io: menu,packetevents,tellraw
    ```
    
    </div>

### 3.0.0-DEV-511 - Dynamize `top:` Hologram Line :sun:

??? info "Automated Migration"
    *The migration is automated. You shouldn't have to do anything.*
    
    -------------
    
    To properly support new formatting types in the hologram `top` line it is now also formatted individually:
    
    <div class="grid" markdown>
    
    ```YAML title="Old Syntax"
    holograms:
      beton:
        lines:
        - 'top:completed_quests;desc;10;&a;§6;2;&6'
    ```
    
    ```YAML title="New Syntax"
    holograms:
      beton:
        lines:
        - 'top:completed_quests;desc;10;§a{place}. §6{name}§2 - §6{score}'
    ```
    
    </div>

### 3.0.0-DEV-562 - Rename `events` to `actions` :sun:

BetonQuest "Events" are renamed to "Actions".

??? info "Automated Migration"
    *The migration is automated. You shouldn't have to do anything.*
    
    -------------
    
    The `events` section is now called `actions`.
    Also, the phrase "events" is replaced with "actions" in the following places:

    - `objectives`
    - `command` objective `failEvents` to `failActions`
    - `menus` `open_events` to `open_actions` and `close_events` to `close_actions`
    - `cancel`
    - `schedules`
    - `conversations` `final_events` to `final_actions`
    - `conversations` `NPC_options` 
    - `conversations` `player_options`
    - `runForAll`
    - `runIndependent`

    <div class="grid" markdown>
    
    ```YAML title="Old Syntax"
    events:
      addTag: globaltag add test
    schedules:
      Test:
        events: addTag
        ...
    ```
    
    ```YAML title="New Syntax"
    actions:
      addTag: globaltag add test
    schedules:
      Test:
        actions: addTag
        ...
    ```
    
    </div>

### 3.0.0-DEV-635 - Brewery Item Type :thunder_cloud_rain:

Brewery is now integrated into the item system.

Instead of using brewery specific item conditions and actions it now uses the standard implementations.
The following obsolete implementations were removed:

- `hasbrew` condition
- `givebrew` action
- `takebrew` action

<div class="grid" markdown>

```YAML title="Old Syntax"
conditions:
  brewName: hasbrew 2 "Apple Liquor"
  brewId: hasbrew 2 apple_liquor mode:id
actions:
  giveName: givebrew 1 10 "Apple Liquor"
  giveId: givebrew 1 10 apple_liquor mode:id

  takeName: takebrew 2 "Apple Liquor"
  takeId: takebrew 2 apple_liquor mode:id
```

```YAML title="New Syntax"
items:
  brewName: brew "Apple Liquor" 2
  brewId: brew apple_liquor 2 mode:id
conditions:
  brewName: item brewName
  brewId: item brewId
actions:
  giveName: give brewName
  giveId: give brewId

  takeName: take brewName
  takeId: take brewId
```

</div>

### 3.0.0-DEV-673 - `auto-once` Objectives :sun:

The `global` property of objectives has been renamed to `auto-once`.

??? info "Automated Migration"
    *The migration is automated. You shouldn't have to do anything.*
    
    -------------

    <div class="grid" markdown>
    
    ```YAML title="Old Syntax"
    objectives:
      welcome: login global persistent actions:welcome_message
    ```
    
    ```YAML title="New Syntax"
    objectives:
      welcome: login auto-once persistent actions:welcome_message
    ```
    
    </div>

### 3.1.0-DEV-13 - Reshape burn action :sun:

The [burn action](../../Reference/Actions-List.md#burn) has been reshaped.

??? info "Automated Migration"
    *The migration is automated. You shouldn't have to do anything.*
    
    -------------

    The duration has always been a required parameter, but no longer requires the `duration:` prefix.
    In some rare cases, the automatic migration may not work.
    <div class="grid" markdown>
    
    ```YAML title="Old Syntax"
    actions:
      burn: burn duration:60
    ```
    
    ```YAML title="New Syntax"
    actions:
      burn: burn 60
    ```
    
    </div>

### 3.4.0-DEV-7 - Rename EffectLib `particle` action to `el_particle` :sun:

??? info "Automated Migration"
    *The migration is automated. You shouldn't have to do anything.*
    
    -------------

    To avoid conflicts with the new native `particle` action, the `particle` action from the EffectLib integration has been renamed to `el_particle`.

    <div class="grid" markdown>
    
    ```YAML title="Old Syntax"
    actions:
      playEffect: particle beton loc:100;200;300;world
    ```
    
    ```YAML title="New Syntax"
    actions:
      playEffect: el_particle beton loc:100;200;300;world
    ```
    
    </div>

### 3.4.0-DEV-15 - `fly`, `sneak` and `burning` conditions :sun:

??? info "Automated Migration"
    *The migration is automated. You shouldn't have to do anything.*
    
    -------------

    The conditions `fly`, `sneak` and `burning` have been replaced by the `state` condition.
    They are now fully integrated into the `state` condition, which allows for more states to be checked.
    
    <div class="grid" markdown>
    
    ```YAML title="Old Syntax"
    conditions:
      isFlying: fly
      isSneaking: sneak
      isBurning: burning
    ```
    
    ```YAML title="New Syntax"
    conditions:
      isFlying: state GLIDING
      isSneaking: state SNEAKING
      isBurning: state FIRE
    ```
    
    </div>

### 3.4.0-DEV-22 - Remove `run` action :sun:

The `run` action has been removed. It was deprecated in favor of [subsections](../../Basics/About-Scripting.md#subsections),
which provide the same functionality natively through YAML subsections.  
This will massively reduce migrations that effectively fail due to `run` actions.

??? info "Automated Migration"
    *The migration is automated. You shouldn't have to do anything.*
    
    -------------

    All `run` actions in the `actions` section are automatically converted to implicit action sub-sections.
    The original key is preserved, and the actions that were previously chained in the `run` instruction
    are expanded into numbered sub-keys (1, 2, 3, etc.) under the same parent key.
    
    <div class="grid" markdown>
    
    ```YAML title="Old Syntax"
    actions:
      rewardPlayer: "run ^tag add done ^give diamond:1 ^notify You won!"
    ```
    
    ```YAML title="New Syntax"
    actions:
      rewardPlayer:
        1: "tag add done"
        2: "give diamond:1"
        3: "notify You won!"
    ```
    
    </div>

### 3.4.0-DEV-42 - Remove `check` conditions :sun:

??? info "Automated Migration"
    *The migration is automated. You shouldn't have to do anything.*

    -------------

    Legacy `check` conditions are automatically converted to implicit condition subsections.
    The original condition identifier is preserved, and all numbered conditions in the subsection are combined with AND.

    <div class="grid" markdown>

    ```YAML title="Old Syntax"
    conditions:
      hasItems: "check ^item diamond ^item emerald"
    ```

    ```YAML title="New Syntax"
    conditions:
      hasItems:
        1: "item diamond"
        2: "item emerald"
    ```

    </div>

### 3.4.0-DEV-43 - Migrate `randomnumber` placeholder :sun:

The `randomnumber` placeholder now uses dot-separated minimum and maximum arguments, plus an optional `decimal` flag.

??? info "Automated Migration"
    *The migration is automated. You shouldn't have to do anything.*

    -------------

    The old `whole` mode is migrated without a `decimal` flag. The old `decimal` mode without a precision value is
    migrated to the bare `decimal` flag, and a precision value is migrated to `decimal:<places>`. Decimal number
    literals are enclosed in `{}` because dots separate the arguments in the new syntax.

    <div class="grid" markdown>

    ```YAML title="Old Syntax"
    actions:
      whole: 'notify %randomnumber.whole.0~10%'
      decimal: 'notify %randomnumber.decimal.3.3~112%'
      rounded: 'notify %randomnumber.decimal~2.3.3~112%'
    ```

    ```YAML title="New Syntax"
    actions:
      whole: 'notify %randomnumber.0.10%'
      decimal: 'notify %randomnumber.{3.3}.112.decimal%'
      rounded: 'notify %randomnumber.{3.3}.112.decimal:2%'
    ```

    </div>

### 3.4.0-DEV-51 - Quote `randomnumber` placeholder bounds :sun:

Placeholders used as minimum or maximum bounds in the `randomnumber` placeholder must use the quoted placeholder syntax.

??? info "Automated Migration"
    *The migration is automated. You shouldn't have to do anything.*

    -------------

    Bounds wrapped in `{}` are automatically converted to inline placeholders using `{%...%}`.
    Numeric bounds and bounds that already use this syntax are left unchanged.

    <div class="grid" markdown>

    ```YAML title="Old Syntax"
    actions:
      randomY: 'notify %randomnumber.0.{location.y}.decimal%'
    ```

    ```YAML title="New Syntax"
    actions:
      randomY: 'notify %randomnumber.0.{%location.y%}.decimal%'
    ```

    </div>

### 3.4.0-DEV-51 - Replace legacy math placeholder :sun:

The legacy `%math.calc:...%` placeholder has been removed and replaced by functions.

??? info "Automated Migration"
    *The migration is automated. You shouldn't have to do anything.*

    -------------

    Each supported math expression is converted to a generated `math_...` function, and its placeholder is replaced
    by a `function` placeholder. Embedded placeholders become quoted function arguments. Expressions that cannot be
    converted stop the migration with an error.

    <div class="grid" markdown>

    ```YAML title="Old Syntax"
    actions:
      showValue: 'notify %math.calc:100*(15-point.reputation.amount)%'
    ```

    ```YAML title="New Syntax"
    functions:
      math_1: 'f(a) = 100*(15-a)'
    actions:
      showValue: 'notify %function.math_1.{%point.reputation.amount%}%'
    ```

    </div>

### 3.4.0-DEV-58 - Quote `constant` and `translate` placeholder paths :sun:

The `constant` and `translate` placeholders now quote their entire path with `{}`. This keeps dots in a path together
instead of interpreting them as separate placeholder arguments.

??? info "Automated Migration"
    *The migration is automated. You shouldn't have to do anything.*

    -------------

    Unquoted paths in `constant` and `translate` placeholders are automatically wrapped in `{}`. Paths that are
    already quoted are left unchanged.

    <div class="grid" markdown>

    ```YAML title="Old Syntax"
    actions:
      showConstant: 'notify %constant.messages.greeting%'
      showTranslation: 'notify %translate.messages.greeting%'
    ```

    ```YAML title="New Syntax"
    actions:
      showConstant: 'notify %constant.{messages.greeting}%'
      showTranslation: 'notify %translate.{messages.greeting}%'
    ```

    </div>
