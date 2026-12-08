---
icon: material/message-text
tags:
  - Conversation
---
# Conversation Features

Conversation Features cover all optional keys that can be used in conversations. Most of them can be placed on multiple levels in the conversation files: dialogue, package, etc.
For more details on how that works check out [option levels](General-Structure.md#option-levels).

## Conversation Variables

You can use variables in the conversations. They will be resolved and displayed to the player when he starts a conversation.
Check the [variables list](https://betonquest.org/RELEASE/Documentation/Scripting/Building-Blocks/Variables-List/) for more information about which variables exist.

!!! note
    If you use a variable incorrectly (for example trying to get a property of an objective which isn't active for the player, or using %npc% in `message` event), the variable will be replaced with empty string ("").

## Translations

Conversation can be fully translated into multiple languages. A players can choose their preferred language with the **/questlang** command. You can translate every NPC option, player option and the NPC's name. This is how it's done:

```YAML
name:
  en: "Innkeeper"
  pl: "Karczmarz"
  de: "Gastwirt"
first: "example1" 
dialogues:
  example:
    npc:
      - text:
          en: "Good day, dear %player%! Welcome back to my town."
          de: "Guten Tag, lieber %player%! Willkommen zurück in meiner Stadt." 
    player:
      - text:
          en: "Thank you your honor, I'm happy to be here."
          de: "Danke, Euer Ehren, ich bin froh, hier zu sein."
```
`en` and `de` are identifiers of languages present in the _messages.yml_ config. If the conversation is not translated in the players' language, the plugin will fall back to the default language, as defined in _config.yml_.

The same syntax can be applied in a few other features, e.g. the journal entries, quest cancelers and `notify` events.

## Chat Interceptors
While engaged in a conversation, it can be distracting when messages from other players or system messages interfere with the dialogue.
A chat interceptor provides a method of intercepting those messages and then sending them after the conversation has ended.

You can specify the default chat interceptor by setting `default_interceptor` inside the `config.yml`.
Additionally, you can overwrite the default by setting the `interceptor` key on the package or conversation level.

The default configuration of BetonQuest sets the `default_interceptor` option to `packet,simple`.
This means that it first tries to use the `packet` interceptor. If that fails it falls back to using the `simple` interceptor.

BetonQuest adds following interceptors: `simple`, `packet` and `none`:

The `simple` interceptor works with every server but only supports very basic functionality and may not work with plugins like Herochat.

The `packet` interceptor requires the ProtocolLib plugin to be installed. It will work well in any kind of situation.

The `none` interceptor is an interceptor that won't intercept messages. That sounds useless until you have a conversation
that you want to be excluded from interception. In this case you can just set `interceptor: none` inside your conversation file.

## Limit How Often an Option Will Be Shown: `limit` 

The `limit:` option applies to the player, controlling how often they can access NPC/player options, dialogues, or conversations. For example, `limit: 1` means a conversation can start once, a dialogue is shown once, and a player option appears unlimited times but can only be selected once before being hidden.
This is very useful for story based quests where each player is supposed to have a conversation only once. Using limit will save you loads of conditions and tags to implement this.
```YAML title="'limit:' example"
  exampleConv:
    first: quest,noQuest
    dialogues:
      quest:
        limit: 1
        npc:
          - text: Hey buddy, do you want to do a quest?
        player:
          - text: yes
            pointer: quest
          - text: no
      noQuest:
        npc:
          - text: Sorry buddy, i don't have a quest. 
```
`limit:` takes any whole number as a parameter. In this example it limits the usage of the `quest` to `1`. The player in the example has only one chance to take
the quest. Remember: If there is no valid option for the conversation to proceed, it will end. This example uses the `noQuest` dialogue as a fallback when the limit is reached. 

!!! note
    A conversation with `limit: 1` can only be started once. It doesn't matter if the player has completed it or not. If you want to make sure that players complete limited conversations, use [complete](#force-completion).
    It is not possible to overwrite a limit on lower levels. It is unique to each

### Limit Condition

The `limit` condition checks if a player has reached the limit. You need to provide the name of the conversation/dialogue/option that you want to check, using the cross conversation the same way as [inherit](#reuse-player-or-npc-options-with-inherit) does it.
This allows you to set up a sequence of conversations where each one becomes available only after the previous one is completed.

Conversations get addressed by their name. To reach a dialogue, add its name behind the conversation, separated by a dot.
Because player/npc options have no names, they get addressed by numbers. Following programming conventions the list starts with 0. So `conversation.dialogue.player[0]` references the first player option, `conversation.dialogue.player[1]` the second one etc.
`conversation.dialogue.npc[0]` addresses the first npc option from a dialogue.

The example condition shows you how to get the limit from a conversation, dialogue and player option. 
!!! example 
    ```
    convLimit: "limit exampleConf"
    dialogueLimit: "limit exampleConf.quest"
    playerOptionLimit: "limit exampleConf.quest.player[0]"
    ```

### Reset Limits

You can alter or reset the limit for individual players with commands or events. BetonQuest uses the integrated points system to keep track of limits.
```
`/q point <PlayerName> add/del <package.conversation.dialogue.player[0]> number`
```

!!! example 
    ```
    /q point <PlayerName> del examplePackage.exampleConv.quest
    ```
The example resets the limit in the conversation example above. For details on how this works with events, check the [point event documentation](https://betonquest.org/DEV/Documentation/Scripting/Building-Blocks/Events-List/#point-point).

## OpenAudioMC Integration for Voice-acting

You can use the `sound:` key inside NPC option to play an audio file for the player. If the player progresses to the next dialogue the audio will stop automatically. You can also use this with [summarized player options](#summaries-of-player-options). The Sound will play when the full text gets displayed.
If you want finer control, use the open audio commands with events. 
```YAML title="'sound:' example"
npc:
  - text: Hey buddy, do you want to do a quest?
    sound: heyBuddy.mp3 {volume:50}
```
The `sound:` key replaces the open audio command `/oa play @a files:background-music.mp3` and takes everything after `files:` as input. 

## Exclusive Conversations

The `exclusive:` key set to `true` limits a dialogue, conversation, package or npc, to only one player on the server at the same time. If any other players try to start the same conversation, dialogue, etc., it will work like a failed condition and either end the conversation or go to the next valid option.
```YAML title="'exclusive:' example"
conversations:
  questStart:
    first: quests
    exclusive: true #(1)!
    dialogues:
      quest:
        exclusive: true #(2)!
        npc:
          - text: Hey buddy, do you want to do a quest?
        player:
          - text: yes
            pointer: quest
          - text: no
```

1. This make the whole conversation exclusive.
2. This makes the dialogue `quest` exclusive. Since the whole conversation is already exclusive it doesn't actually do anything in this example. 

## Summaries of Player Options

The dialogue options, shown to the player, can be different from what the player character actually says, after the option is selected.
This allows more complex writing without overwhelming the player with long options, similar to how big RPGs like Witcher 3 do it.
When selecting the summary, the full message gets shown, with the player name as the speaker. There are multiple ways to continue from this point, defined with the `summary_style` key. It can be set on the dialogue, conversation, package or global level.
The options are:

1. `interact` - uses a configured interaction from the conversation IO.
2. `continue` - a predefined text will appear below the full player message, as a player option. When selected, the conversation continues. You can define the text in the conversation IO.
3. `timed` - the next message will appear automatically after a calculated time. The calculation can be configured in the conversation IO. The delay can be manually set with a `stay:` key in the player option.
4. `sound` - when a message contains a [sound](#openaudiomc-integration-for-voice-acting), the next message will appear automatically once the sound has finished playing.

The summaries are added with the `summary:` key, inside the player option. Without a summary, the summary_style has no effect. This allows mixing summarised and non summarised messages.
The `stay:` key can be added to every player option using every style. It takes a duration in minutes, seconds, ticks or auto. After the time runs out, the next message will appear. Auto calculates the time automatically. The calculation be configured in the conversation IO. The system is very similar to using [multiple NPC dialogues in a row.](General-Structure.md#multiple-npc-dialogues-in-a-row)

It is possible to split the full player text into muliple messages if it is too long. For that, create a dialogue with only one player option inside and point to it from the summarised player option. You also need to set the `summary_style` for the new dialogue, or have it set on a higher level, as shown in the example below. This will result in multiple player messages, connected by the selected `summary_style`. 

```YAML title="player Option summarised"
  exampleConversation:
    first: firstHello
    summary_style: continue #(1)!
    dialogues:
      
      firstHello:
        npc:
          - text: Who are you? Would you like to introduce yourself?
        player:
          - text: I am player... #(2)!
            summary: player #(3)!
            pointer: secondHello
          - text: nope 
            pointer: nope
            
      secondHello:
        player:
          - text: and this is my only name. #{4}!
            pointer: introduction
```

1. Set the summary style to continue for this conversation.
2. Text that gets shown in chat after selecting the option.
3. Text that gets shown to the player as his option.
4. After the player pressed `continue` on the previous message, this message will appear. He needs to press `continue` again to reach the next dialogue. (no longer in the example) The player needs to press `continue` because this is the defined `summary_style`.


## Reuse Player or NPC Options with `inherit:`

If you want to reuse a complete player/NPC option or just parts you can do that with the `inherit:` key. 
```YAML title="'exclusive:' example"
    dialogues: 
      
      firstGreeting:
        npc:
          - text: Hi, who are you? Would you like to introduce yourself?
        player:
          - text: Yes, im Player
            pointer: quest
          - text: no thanks #(1)!
            pointer: nope

      greeting: 
        conditions: bobKnowsPlayer
        npc:  
          - text: Hi Player, would you like to do a quest?
        player:
          - text: yes please
            pointer: questInfo
          - inherit: firstGreeting.player[1] #(2)!
          - inherit: otherConversation.greeting.player[0] #(3)!
          - inherit: otherPackage.conversation.greeting.player[0] #(4)!
          - inherit: firstGreeting.player[1]
            text: no no no #(5)!
```

1. Normal player option that will be reused below.
2. Inherits the player option from above. `firstGreeting` addresses the dialogue. `player[1]` addresses the second player option in the dialogue. 
3. This points to a different conversation to inherit the player option from and takes the first player option.  
4. This points to a different package to inherit the option from. It takes the first player option.
5. Same as the first `inherit`, but the inherited text gets overwritten with the new one.

You can use options from all the existing packages, conversations and dialogues and address them with the [cross conversation syntax](https://betonquest.org/DEV/Documentation/Scripting/Packages-%26-Templates/#working-across-packages).  
Because player/npc options have no names, they get addressed by numbers. Following programming conventions the list starts with `0`. So `dialogue.player[0]` references the first player option, `dialogue.player[1]` the second one etc.

You can overwrite any part of the option that you inherited, or add new keys as you like. 

## Change/Override NPC Names with `name:`

When you assign a conversation to a NPC, you give him a name, but this isn't the only location where you can set or overwrite a name. It can be overwritten on the conversation, dialogue and npc option level.
The name set on the lowest level will be used.
This makes it easy to implement conversations with multiple npcs without using different conversation files.
```YAML title="'name:' example"
  conversations:
    questStart:
      first: firstGreeting
      name: Bob #(1)!
      dialogues:
        firstGreeting:
          name: Bob2 #(2)!
          npc:
            - text: Hi, who are you?
            - text: Would you like to introduce yourself?
              name: Bob3 #(3)!
```

1. Overwrites/sets the npc name for the whole conversation
2. Overwrites/sets the npc name for the `firstGreeting` dialogue
3. Overwrites/sets the npc name for the second npc option of the dialogue. This is only necessary if you use multiple npc messages in a row. 

## Focus Player Camera During Conversations

You can focus the player camera on an NPC or location during a conversation. To activate that, set the `focus:` key to `true`. It can be set on the dialogue, conversation, package or conversation.yml level. You can overwrite it on a lower level with `focus: false`.
The default focus location is the NPC that starts the conversation. This can be changed before or during a conversation with the `focus_location:` key. This key takes NPC IDs or a location as a value. Locations are defined with the [unified location format](https://betonquest.org/RELEASE/Documentation/Scripting/Data-Formats/#unified-location-formating).
```YAML title="'focus:' example"
  exampleConversation:
    first: firstGreeting
    focus: true #(1)!
    dialogues:
      firstGreeting:
        npc:
          - text: Hi, would you like to do a quest in the dark forest?
        player:
          - text: Yes, please. But where is the dark forest?
            pointer: quest
      quest:
        focus_location: 100;60;60;world #(2)!
        npc:
          - text: Its over there.
        player:
          - text: ok cool
            pointer: quest2
      quest2:
        focus_location: 'npc1' #(3)!
        npc:
          - text: Go there and kill 10 Spider.
        player:
          - text: Ok.
```

1. Enables `focus` for this conversation.
2. Changes the default focus from the npc to coordinates.
3. Changes the focus back to the npc, addressing him by his ID.

This example enables the focus for this conversation. The player starts focussed on the NPC. In the second dialogue the focus gets moved to a location in the world, so the player knows where to go. 
In the last dialogue, the focus gets moved back to the NPC. 
This feature is also very useful for conversations with multiple NPCs. 

## Delayed or Timed Answers

You can decide when an option gets shown to the player with `delay:`. This works on the player option and dialogue level. The time can be in minutes, seconds or ticks. If all player options are delayed, the player is stuck in the conversation, if he is [forced to complete it](#force-completion), until they appear.
To remove options, use `remove_after:`. It can be set on the player option and dialogue leve. It removes the options after the provided time. When the option was delayed it counts from the moment it is visible. When all player options get removed, the conversation ends. The remaining time can be visualised by the conversation IO and configured there.
```YAML title="'delay:' & 'remove_after' example"
  exampleConversation:
    first: firstGreeting
    dialogues:
      firstGreeting:
        npc:
          - text: Hi, who are you?
        player:
          - text: Yes, im Player
            pointer: quest
          - text: this answer is delayed
            delay: 3s
            remove_after: 5s
```

## Dialogue Auto-Selection & Time Limits

With auto select dialogues, you can set a time limit in which the player has to select an option. If the player fails to do, all options besides one random or predefined option will disappear. The Player has no other option then to select the left over one.
If you use [summarized options](#summaries-of-player-options) the full text of the auto-selected option will appear instead.
The time limit can be visualized by the conversation IO and configured there.
To use it, add `auto_select:` to the dialogue and set the time limit. If the time runs out, a random option will be selected by default. To predefine one for that case add `select: show` to it.
You can also hide the default answer. For that use `select: hide`. That way it is only visible to the player when the time runs out and not available as a proper option. 
Only one player option in the dialogue can have the `select` key.
```YAML title="'auto_select:' example"
  exampleConversation:
    first: firstGreeting
    dialogues:
      firstGreeting:
        auto_select: 20s
        npc:
          - text: Hi, who are you?
        player:
          - text: Yes, im Player
            pointer: quest
          - text: I don't want to tell you.
            pointer: noQuest
            select: show
```
## Control Player Behavior in Conversations

### Toggle Player Effects, Hunger, and Life

You can control if players are affected by hunger, (potion) effects and damage during conversations. All options can be set on the dialogue, conversation, package or conversation.yml level.

1. `invincible:` can be set to `true` or `false`. If it's set to `true` the player doesn't receive any damage during the conversation.
2. `freeze_hunger:` can be set to `true` or `false`. If it's set to `true` the hunger level is frozen during the conversation.
3. `freeze_effects` can be set to `true` or `false`. If it's set to  `true` all effect timers are frozen during the conversation.

By default, players in a conversation are invincible. You can change that by using `invincible: false`.

`freeze_hunger` and `freeze_effects` are `false` by default and need to be enabled manually.

```YAML title="Toggle Player Effects, Hunger, and Life example"
 conversations: 
  exampleConversation:
    invincible: false #(1)!
    first: firstGreeting
    dialogues:
      firstGreeting:
        invincible: true #(2)!
        freeze_hunger: true #(3)!
        freeze_effects: true #(4)!
        npc:
          - text: Hi
        player:
          - text: hello
```

1. Disables invincibility for the conversation `exampleConversation`
2. Activates invisibility again but only while the player is in the `firstGreeting` dialogue. 
3. Freezes the hunger level while this dialogue is active.
4. Freezes all effects while this dialogue is active.

### Control Player Movement

Players can be frozen in place during a conversation with `freeze: true`. This also sets the [player effects, etc.](#toggle-player-effects-hunger-and-life) options to `true` in the background. 
`freeze` can be set on the dialogue, conversation, package and conversation.yml level. 
If you don't want that, you need to manually set them to `false`. This can be done on the dialogue, conversation, package and conversation.yml level.

### Force Completion
With `remember:` set to `true`, conversations resume where a player left them. This only happens if the conversation ends in an unintended way, for example by disconnecting from the server, or walking away.
If it's set to `false` the conversation gets reset. 

With `complete:` set to `true`, the player is forced to complete the conversation. This also sets `remember` and `freeze` to `true` in the background,
suspending the conversation if the player quits and resume it right after he joins. 
If you don't want that, you need to manually set them to `false`.
Both options can be set on the dialogue, conversation, package and conversation.yml level.
If `complete:` is active and `freeze:` disabled, the player can move but gets teleported back to the npc, if he crosses the `max_npc_distance` option set in the `config.yml`.

```YAML title="'complete:' example"
 conversations: 
  exampleConversation:
    first: firstGreeting 
    complete: true #(1)!
    remember: false #(2)!
    dialogues:
      firstGreeting:
        npc:
          - text: Hi
        player:
          - text: hello
```

1. Players can't cancel this conversation.
2. If a player disconnects, the conversation starts at the beginning.

`freeze` is active in this example, because `complete` is `true` and `freeze` is not explicitly mentioned.

!!! tip
    You can configure a global `remember_on_quit` in the `conversation.yml`. It activates the remember function for all conversations if the player leaves the conversation by quitting the game, or the server shutting down.


## Teleport Behavior

Conversations end by default if the player teleports. This can be changed by using the `teleport_behavior:` key and setting it to `continue`. This can be done at the dialogue, conversation, package or conversation.yml level.
To overwrite this at a lower level, use `teleport_behavior: cancel`. 
```YAML title="'teleport_behavior:' example"
 conversations: 
  exampleConversation:
    first: firstGreeting 
    teleport_behavior: continue #(1)!
    dialogues:
      firstGreeting:
        teleport_behavior: cancel #(2)!
        npc:
          - text: Hi
        player:
          - text: hello
```

1. Sets the teleport behavior to `continue` so that the conversation continues after a teleport.
2. Sets the teleport behavior to `cancel` for the dialogue. If the player teleports during this dialogue, the conversation ends. 


## Conversation Option Merging - WIP
You can chain multiple options together to create a modular ones. 
A Dialogue with only one option can include the key `chain:`, on the option level. It takes a comma-delimited list of other options of the same type. The first option that does not have any false conditions will have its text, pointers and events merged with the first option. The chaine can be extended over multiple options. Infinite loops are detected.
The merged option gets inserted into the dialog where the last `chain:` key points to. 
```YAML title="'chain:' example"
dialogues:
  start:
    npc:
      - text: 'What can I do for you'
        chain: tonight, today
   
  tonight:
    npc:
      - text: ' tonight?'
        conditions: random
        chain: mainMenu
        
  today:
    npc:
      - text: ' today?'
        chain: mainMenu

  mainMenu:
    player:
      - text: 'I have some Questions.'
        pointer: (...)
      - text: 'nothing'
```
The example chains `start`, `tonight`, `today` and `mainMenu` together. 
The condition `random` in the dialogue `tonight` decides if `tonight` or `today` is part of the message.
The combination of the two options is added to the `mainMenu` dialogue, as the NPC option.

