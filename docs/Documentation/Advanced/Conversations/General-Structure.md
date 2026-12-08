---
icon: material/message-text
tags:
  - Conversation
---
# Conversations
Conversations are the main way to interact with players in BetonQuest. They are used to display text, ask questions and execute commands. This page contains the reference documentation for all conversation related features.

## General Structure
A conversation is a "directed graph" of words/sentences/reactions from npcs and players.

```mermaid
graph LR
  A[NPC:
  Hello Player, would
  you like to do a
  quest?]
  B{{Player:
  Yes, of course.}}
  C{{Player:
  No}}
  D[NPC:
  Great: Go kill 10
  Zombies. Ok?]
  E{{Player:
  Ok, cool.}}
  F{{Player:
  No, that's scary.}}
  G[NPC:
  Ok, see you soon.]
  
  A --> B
  A --> C
  B --> D
  D --> E & F
  E & F --> G
  C ----> G
  
```

It's made
out of dialogues. A dialogue usually contains a npc sentence and one or more options for the player to respond.
You can start a conversation with an event or connect it to a npc from one of the supported npc plugins. 

```YAML title="Example conversation"
conversations_plus: #(1)!
  exampleConv: #(2)!
    first: greeting #(3)!
    conditions: exampleCondition #(4)!
    dialogues: #(5)!
      greeting: #(6)!
        npc: #(7)!
          - text: Hi, who are you? Would you like to introduce yourself?
        player: #(8)!
          - text: Yes, im Player #(9)!
            pointers: quest #(10)!
          - text: no thanks
            pointers: nope
      
      quest:
        npc:
          - text: Cool, would you like to do a quest?
        player:
          - text: yes please
            pointers: questInfo
          - text: no thanks
            pointers: nope

      questInfo:
        npc:
          - text: Ok, go kill 10 Zombies and i get you a sword
            events: startQuest #(11)!

      nope:
        npc:
          - text: Ok, see you next time.
```

1. All conversation are defined in the `conversations_plus` section. 
2. `exampleConv` is the name of the conversation. Which is used to reference the conversation, e.g. when [assigning it to an NPC](#assigning-npcs). 
3. The conversation needs a start. Put the name for your start dialogue behind the `first:` key. 
4. All other parameters that affect everything inside the conversation go here. For example a condition. Conditions get explained [here](#conditions).
5. All dialogues must be defined in the `dialogues` section
6. A dialogue needs a name. This one is `greeting`. It can be anything you want, but needs to be unique inside the current conversation.
7. A dialogue usually starts with a `npc` section. It contains the npc text the npc says. The section is optional if you want the player starting the conversation. You can also add more than one text here. Click [here](#multiple-npc-dialogues-in-a-row) for details.
8. The player section usually contains one or more choices for the player. However, it is optional. You can leave it out if you want the conversation to end after the NPC message or if you want to use multiple NPC messages in a row, click [here](#multiple-npc-dialogues-in-a-row).
9. An option starts with `- ` and needs to contain the `text:` key with the player Option. You can add multiple options with a new `- `. They will appear in game in the same order as here.
10. You set the next dialogue with the `pointers:` It can take one or multiple options. For details click [here](#conditions). When there is no pointer, the conversation will end. 
11. Events can be started from the npc or player option from the dialogue. This one starts a quest, when the player has received the information. 



## Assigning NPCs

Conversations can be assigned to NPCs in the `npc_conversations_plus` section. It is usually placed in the `package.yml`.
The first part is the ID of the NPC. You create the ID in the `npcs` section. Check the [corresponding documentation] WIP Add link to see how that works.
With `name:` you set what name will appear in chat when you talk to the npc. `conversations:` takes one or more conversations and assigns them to the npc.
If you add more than one conversation to a npc, you need to add conditions to the conversations to decide which one will be selected. This gets explained in [Conditions](#conditions).
You can also add `conditions` to the npc itself. If they fail the npc won't start any of the conversations. It is possible to assign conversations from other packages to the NPC. 

```YAML title="NPCList in quest package"
npc_conversations_plus: 
  'npc1': #(1)!
    name: Bob #(2)!
    conversations: exampleConv, secondConv #(3)!
    conditions: quest1active #(4)!
  'npc2':
    name: Alice
    conversations: AliceGreeting
```

1. ID of an NPC defined in your `npcs` section.
2. NPC name set to `Bob` for all conversations. This can be overwritten inside a conversation or dialogue. 
3. Two conversations assigned to the npc. If the condition for the first one fails, the second one will be started.
4. The Condition `quest1active` is assigned to the NPC. If that fails the NPC will not talk.

You can assign conversations from different packages, using the [cross package syntax](#expanded-pointers).
!!! warning "Don't assign conversations to the same npc in multiple packages."

    You can assign conversations to an NPC in only one package. If you want the NPC to use conversations from multiple packages, you need to use the cross-package syntax.


## Conditions

Conditions are the tool that elevate your conversations from being simple screen play scripts to interactive video game conversations that can react to anything that happened. 
They can be utilised at the npc/player option, dialogue, conversation and quest package level. To understand how to create them, check the BetonQuest documentation on [Conditions](https://betonquest.org/RELEASE/Documentation/Scripting/About-Scripting/#conditions).
BetonQuest always starts with the first option in the list and checks if the element has valid conditions. If that is true, it gets selected and the rest of the list gets ignored. If the conditions are false, BetonQuest will check the next item in the list and so on. There is no conversation if all items and conditions fail.
Here is an example that uses them at all possible locations.

```YAML title="Conditions example"
npc_conversations_plus: 
  'npc1':
    name: Bob
    conversations: questFinished, questStart
    conditions: quest1active #(1)!

conversations:
  questStart:
    first: greeting, firstGreeting #(2)!
    dialogues:

      firstGreeting:
        npc:
          - text: Hi, who are you? Would you like to introduce yourself?
        player:
          - text: Yes, im Player
            pointer: quest
            events: setTagKnowsBob
          - text: no thanks
            pointer: nope

      greeting: 
        conditions: bobKnowsPlayer #(3)!
        npc:  
          - text: Hi Player, would you like to do a quest?
        player:
          - text: yes please
            pointer: quest
          - text: no thanks
            pointer: nope
      
      quest:
        npc:
          - text: Cool, would you like to do a quest?
        player:
          - text: yes please
            pointer: questInfo
          - text: no thanks
            pointer: nope

      questInfo:
        npc:
          - text: Ok, go kill 10 Zombies and i get you a sword
            events: startQuest
        player:
          - text: I've already done that
            condition: killed10Zombies #(4)!
            pointer: questFinished.hello

      nope:
        npc:
          - text: Ok, see you next time.

  questFinished:
    first: hello
    conditions: killed10Zombies #(5)!
    dialogues:
      hello:
        npc:
          - text: Hi, player, here is your reward. 
            events: quest1Reward
```

1. This condition decides if the NPC loads any conversation at all.
2. Two dialogues get set as the possible first one. The first one in the list that meets all conditions happens. 
3. This sets the `bobKnowsPlayer` condition for the greeting dialogue. This makes it so that the dialogue will only start if the condition is met. 
4. This sets the `killed10Zombies` condition for the player option. If this condition is met, the dialogue option is available for the player, otherwise it will stay hidden. 
5. This sets the `killed10Zombies` condition for the conversation `questFinished`. This makes it so that the conversation will only start if the condition is met.

Bob has two conversations assigned. `questFinished` and `questStart`. Because `questFinished` is the first conversation in the list it will be checked first. The condition here is `killed10Zombies`. 
That will fail if the player hasn't started the quest and the `questStart` will be checked for conditions. It has no conditions defined which equals a `true` and the conversation `questStart` starts. 
`questStart` has two dialogue options for `first`. If the player knows Bob, the normal greeting will be used, otherwise the first greeting in which the player has to introduce himself will start. 

## Events
BetonQuest Events can be started inside conversations like this:
```YAML title="Event example"
    dialogues:
      hello:
        npc:
          - text: Hi, player, here is your reward. 
            events: quest1Reward,quest1Finished
```
The `events:` key takes one event or a list and executes them. By default, the events fire before the corresponding text appears. To start events after the text appears, you can use `post_events:`
```YAML title="two events example"
    dialogues:
      hello:
        npc:
          - text: Hi, player, here is your reward.
            events: quest1Finished
            post_events: quest1Reward
```
## Player/NPC Only Dialogues
A dialogue usually contains the npc text and the player options, but that might not be right for every situation. That's why it is possible 
to set up a dialogue with only npc text or player options. 
```YAML title="only player options"
    dialogues:
      beggarDoor:
        player:
          - text: Move out of the way you stinky beggar
            events: moveBeggar
          - text: Here, take a coin and let me through good man.
            events: moveBeggar,coinMinus1
```
The dialogue still needs a pointer to a different dialogue, if you don't want to end the conversation at that point. 
```YAML title="only NPC option"
    dialogues:
      exampleDialogue:
        npc:
          - text: I'm Bob
            pointer: welcome
```
To properly use NPC only dialogues, check out [multiple NPC dialogues in a row](#multiple-npc-dialogues-in-a-row).


## Expanded Pointers
If you want to point to other conversations or quest packages, you can do so using the [cross-package syntax](https://betonquest.org/2.2/Documentation/Scripting/Packages-%26-Templates/#working-across-packages).
You can point to different conversations and to a specific dialogue. To address the `first:` dialogue of a conversation, use the conversation name and add a point `.` behind it.
To access a different quest package, add its name as the first part of the pointer. 
```YAML title="Pointer example"
  exampleConversation:
    first: hello
    dialogues:
      hello:
        npc:
          - text: Hi player, i have a new Quest. Are you interested?
        player:
          - text: Yes indeed. 
            pointer: quest2.introConversation.firstDialogue #(1)!
          - text: No, thank you. 
            pointer: genericConversation. #(2)!
```

1. This pointer leads to the quest package `quest2`, the conversation `introConversation` and the dialogue `firstDialogue`
2. This pointer leads to the conversation `genericConversation` in the same quest package as the exampleConversation. With no specific dialogue mentioned, it will use the one defined as `first:`.

## Conversation Config
The conversation.yml is a config file that is positioned right in the BetonQuest plugin folder. It is the highest level to configure conversations.
It allows you to assign NPCs to multiple quest packages and set global options. It is stated in the documentation, if an option can be set on this level. All options are positioned below the `conversation
_options` key.


```YAML title="'conversation.yml' example"
conversation_options:
  remember_on_quit: true
  continue_style: auto
  summary_style: auto
  invincible: false
```
This example shows a conversation config that sets three options for all quest packages.

## Option Levels
Conversations have multiple levels where settings can be configured. Starting from the individual player or npc option up to the `conversation.yml` config file.
The features listed in the documentation mention on which level they can be configured. Most of them can be configured on multiple levels. The option on the higher level affects all levels below.
E.g. setting the `continue_style` at the package level sets it for all conversations in the package. It can be overwritten with a different style on any lower level. So you can set up all options in the quest package the way you want them usually and if you have a special case where you need different settings, just overwrite them on the lower level.

```mermaid
graph
  A[conversation.yml]
  B[Quest Package]
  B1[NPC Definition]
  C[Conversation]
  D[Dialogue]
  E[NPC Option]
  F[Player Option]
 
  
  A --> B
  B --> C
  B1 --> C
  subgraph exclusive or
  B
  B1
  end
  C --> D
  D --> E & F
```

## Package Option Level

The package level options are placed below the `conversation_options:` key, which is below the `package:` key. A good place for this is the `package.yml´.

```YAML title="package.yml example"
package:
  conversation_options:
    continue_style: auto
    summary_style: auto
    invincible: false   

items: #(1)!
  steak: "COOKED_BEEF"
```

1. The `items:` key is included as an example to show the correct placement of the `conversation_options:` key



## Multiple NPC Dialogues in a Row
There are two methods to have multiple npc messages in a row. Either using multiple NPC only dialogues in a row or adding multiple NPC texts to one dialogue.
The first method is good for complex dialogues with events or multiple npc names, the second one for simple texts that are just too long for one message.

```YAML title="multiple npc messages in one dialogue"
  exampleConversation:
    first: hello
    continue_style: continue
    dialogues:
      hello:
        npc:
          - text: Hi, player
            stay: 2s
          - text: let me tell you a story
            conditions: explain
            stay: 3s
          - text: once upon a time
```
The npc texts will be shown in order from top to bottom. You can still add conditions here. If they aren't met, the npc option will be skipped.

```YAML title="multiple npc messages in row with multiple dialogues"
  exampleConversation:
    first: hello
    continue_style: continue
    dialogues:
      hello:
        npc:
          - text: Hi, player
            stay: 2s
            pointer: hello2
      hello2:
        npc:
          - text: let me tell you a story
            conditions: explain
            stay: 3s
            pointer: hello3
      hello3:
        npc:
          - text: once upon a time
```

The `continue_style:` key defines how the next npc message will be displayed. It can be set in the conversation.yml, on the package level, in the conversation or only for the dialogue. The options are:

1. `interact` - uses a configured interaction from the conversation IO.
2. `continue` - a predefined text will appear as a player option. When selected, the next message will appear. You can define the text in the conversation IO.
3. `timed` - the next message will appear automatically after a calculated time. The calculation can be configured in the conversation IO. The delay can be manually set with a `stay:` key in the npc option.
4. `sound` - when a message contains a [sound](Additional-Features.md#openaudiomc-integration-for-voice-acting), the next message will appear automatically once the sound has finished playing.

The `stay:` key can be added to every npc option using every style. After the time runs out, the next message will appear. The duration can be set in minutes, seconds, ticks or `auto`. Auto calculates the time automatically. This can be configured in the conversation IO.
The example uses the continue style with delays. That way people can skip through the messages or wait for the next one to show after the intended time.
Note: if you want to delay player options check [delayed or timed answers](Additional-Features.md#delayed-or-timed-answers).

## Conversations with multiple NPCs at the same time

Using multiple NPCs in a conversation can be done by changing the `name:` of the speaker and using [multiple NPC dialogues in a row](#multiple-npc-dialogues-in-a-row). 
The `name:` key can be set in the npc assignment, conversation, dialogue and npc option [level](#option-levels). The name on the lowest level will be used. 
This gives you freedom on how to separate the different npc lines. If the script is very intertwined, setting the name for each npc option might be the best way for you.

```YAML title="Name set on each NPC option"
  exampleConversation:
    first: hello
    continue_style: continue
    dialogues:
      hello:
        npc:
          - text: Hi player, i'm Bob #(1)!
            stay: 2s
          - text: and i'm Alice 
            name: Alice #(2)!
            stay: 3s
          - text: Together we are Bob and Alice. #(3)!
```

1. The name of the NPC comes from a higher level. For this example, the `npc_conversations_plus` section.
2. This sets the name to Alice, but only for this exact NPC option.
3. The name of the NPC comes from a higher level again. For this example, the `npc_conversations_plus` section.

This conversation starts when you interact with Bob. Bobs name is defined in the `npc_conversations_plus` section and gets used by default in here. The next option sets `name:` as `Alice`.
As this is on the individual option, it only changes it for that one sentence. The next NPC option has no `name:` key again. That results in `Bob` being used again.

If the speaking npc only changes once or twice, the best way might be to use two conversations, set the name on the conversation level and connecting them with [expanded Pointers](#expanded-pointers).
```YAML title="two conversations example"
  bobConversation:
    first: hello
    continue_style: continue
    name: Bob #(1)!
    dialogues:
      hello:
        npc:
          - text: Hi player, i'm Bob
            pointer: aliceConversation.letsGo #(2)!
      bobAndAlice:
        npc:
          - text: Together we are Bob and Alice 
      

  aliceConversation:
    first: hello
    continue_style: continue
    name: Alice #(3)!
    dialogues:
      hello:
        npc:
          - text: and i'm Alice
            pointer: bobConversation.bobAndAlice
  
```

1. Sets the name for `bobConversation` as `Bob`.
2. Points to the next conversation. 
3. Sets the name for `aliceConversation` as `Alice`.

This way uses way more code for this short example, but can save you a lot of `name:` setting in other use cases. 
