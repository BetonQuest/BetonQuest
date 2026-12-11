---
icon: octicons/clock-16
---
# Schedules
Schedules allow you to run actions periodically at specific times for the entire server.

## Player independent actions
Whenever actions are run from a conversation or an objective, they are always run for a specific player.
For actions run from a schedule this is not the case as there is no specific player involved.   
This means you can only use actions that are player independent, like `setblock` or `globaltag`, in schedules.
The same applies to the conditions used by these actions.

All player-independent actions (and therefore can be used in schedules) are tagged with the **independent** icon 
@snippet:action-meta:independent@ listed in the context section in the docs for each action.

Some actions behave differently when called from a schedule in independent mode.
For example, `tag delete` will include offline players.
A list of all actions that act differently can be found in the [`runIndependent`](../Reference/Actions-List.md#runindependent) docs.

But sometimes you might want your schedule to run a player-dependent action, like `message` or `give` for all players on the server.
To do this, you can use the [`runforall`](../Reference/Actions-List.md#runforall) action. It will run the given actions for all players on the server. 
You can even use conditions to filter out players.

## Realtime schedules

Realtime schedules are, as the name already says, schedules that run at a specific real world time, for example at 12
o'clock each day.
Do not confuse these with Minecraft's ingame time!

The time is provided by the system time of the computer your minecraft server is running on, in the systems time zone.  

### Daily realtime schedule: `realtime-daily`

A super simple to use type of schedule, but also limited in its functionality.  
Just specify the time of the day when the actions should run, and they will run every day at that same time.

!!! warning
    **The time must always be in `''` to avoid problems. It needs leading zero if less than 10.**

=== "Simple Example"

    ```YAML
    schedules:
      sayGoodNight: #(1)!
        type: realtime-daily #(2)!
        time: '22:00' #(3)!
        actions: bell_ring,notify_goodNight #(4)!
    ```

    1.  The name of the schedule.

    2.  The `type` of this schedule is always `realtime-daily`.

    3.  `time` is the time of day when the schedule should be run in format `HH:mm`.

    4.  An action (or multiple separated by `,`) that should run at the given time.

    _Runs every day at 10pm, will ring a bell and wish everyone a good night._

=== "Full Example"

    ```YAML
    # This example works out of the box. Copy-paste to try out how it works.
    actions:
      bell_sound: 'notifyall io:sound sound:block.bell.use'
      bell_ring: 'folder bell_sound,bell_sound,bell_sound,bell_sound period:0.5'
      notify_goodNight: 'notifyall &6Good night, sleep well!'
    schedules:
      sayGoodNight:
        type: realtime-daily
        time: '22:00'
        actions: bell_ring,notify_goodNight
    ```

### Cron realtime schedule: `realtime-cron`

The cron realtime schedule is an incredibly flexible tool to define when actions shall run.  
It is similar to the [`realtime-daily`](#daily-realtime-schedule-realtime-daily) schedule but the time is defined as a
[cron expression](https://en.wikipedia.org/wiki/Cron).  
The supported syntax is identical to the original unix crontab syntax.

!!! tip

    **[Crontab Guru](https://crontab.guru/)**
    is a great tool for learning and testing cron expressions.
    It also provides a long list of
    **[examples](https://crontab.guru/examples.html)**.
    BetonQuest supports all features listed there, **even the non-standard ones!**

=== "Simple Example"

    ```YAML
    schedules:
      sayGoodNight: #(1)!
        type: realtime-cron #(2)!
        time: '0 22 * * *' #(3)!
        actions: bell_ring,notify_goodNight #(4)!
    ```

    1.  The name of the schedule.

    2.  The `type` of this schedule is always `realtime-cron`.

    3.  `time` is the cron expression that defines when the schedule should be run.  
        **Use [crontab.guru](https://crontab.guru/)!**

    4.  An action (or multiple separated by `,`) that should run at the given time.

    _Runs every day at 10pm, will ring a bell and wish everyone a good night._

=== "Full Example"

    ```YAML
    # This example works out of the box. Copy-paste to try out how it works.
    actions:
      bell_sound: 'notifyall io:sound sound:block.bell.use'
      bell_ring: 'folder bell_sound,bell_sound,bell_sound,bell_sound period:0.5'
      notify_goodNight: 'notifyall &6Good night, sleep well!'
    schedules:
      sayGoodNight:
        type: realtime-cron
        time: '0 22 * * *'
        actions: bell_ring,notify_goodNight
    ```

The following special expressions were added for extended functionality or simpler usage:

| Expression              | Description                                                    | Equivalent to |
|:------------------------|:---------------------------------------------------------------|:-------------:|
| `@reboot`               | Run at server startup, before catching up any missed schedules |      _-_      |
| `@hourly`               | Run once an hour at the beginning of the hour                  |  `0 * * * *`  |
| `@daily` / `@midnight`  | Run once a day at 00:00                                        |  `0 0 * * *`  |
| `@weekly`               | Run once a week at 00:00 on Sunday morning                     |  `0 0 * * 0`  |
| `@monthly`              | Run once a month at 00:00 of the first day of the month        |  `0 0 1 * *`  |
| `@yearly` / `@annually` | Run once a year at 00:00 of 1 January                          |  `0 0 1 1 *`  |

## Game-time schedules

Game-time schedules use the time of a specific Minecraft world instead of the server's system clock. They require a
`world` option and use the `minecraft` time source by default. Minecraft's 24,000 ticks map to one calendar day, so
1,000 ticks map to one calendar hour.

Use `skip` to ignore `command`, `plugin`, or `bed` as causes for a schedule, those changes do not trigger catch-up.
Other missed runs follow the schedule's `catchup` strategy.

### Daily game-time schedule: `gametime-daily`

This schedule runs once per Minecraft day at the configured world time.

!!! warning
    **The time must always be in `''` to avoid problems. It needs leading zero if less than 10.**

=== "Simple Example"

    ```YAML
    schedules:
      sayGoodNight: #(1)!
        type: gametime-daily #(2)!
        world: world #(3)!
        time: '22:00' #(4)!
        actions: bell_ring,notify_goodNight #(5)!
        skip: command,plugin,bed #(6)!
    ```

    1.  The name of the schedule.

    2.  The `type` of this schedule is always `gametime-daily`.

    3.  `world` is the world whose game time controls the schedule.

    4.  `time` is the time of day when the schedule should be run in format `HH:mm`.

    5.  An action (or multiple separated by `,`) that should run at the given time.

    6.  Events that skip the catch-up of the schedule.

    _Runs every game-time day at 10pm, will ring a bell and wish everyone a good night._

=== "Full Example"

    ```YAML
    # This example works out of the box when the world is loaded.
    actions:
      bell_sound: 'notifyall io:sound sound:block.bell.use'
      bell_ring: 'folder bell_sound,bell_sound,bell_sound,bell_sound period:0.5'
      notify_goodNight: 'notifyall &6Good night, sleep well!'
    schedules:
      sayGoodNight:
        type: gametime-daily
        world: world
        time: '22:00'
        actions: bell_ring,notify_goodNight
        skip: command,plugin,bed
    ```

### Cron game-time schedule: `gametime-cron`

This schedule uses the same cron syntax as [`realtime-cron`](#cron-realtime-schedule-realtime-cron), evaluated against
the selected world's game-time calendar. It supports all special expressions listed for `realtime-cron`, including `@reboot`.
The calendar starts at `0000-01-01` (1 January, 1 BCE). `epoch` changes the calendar date associated with world time.

=== "Simple Example"

    ```YAML
    schedules:
      sayGoodNight: #(1)!
        type: gametime-cron #(2)!
        world: world #(3)!
        time: '0 22 * * *' #(4)!
        actions: bell_ring,notify_goodNight #(5)!
        skip: command,plugin,bed #(6)!
        epoch: '0000-01-01' #(7)!
    ```

    1.  The name of the schedule.

    2.  The `type` of this schedule is always `gametime-cron`.

    3.  `world` is the world whose game time controls the schedule.

    4.  `time` is the cron expression that defines when the schedule should be run.
        **Use [crontab.guru](https://crontab.guru/)!**

    5.  An action (or multiple separated by `,`) that should run at the given time.
    
    6.  Events that skip the catch-up of the schedule.
    
    7.  The epoch of the schedule, used to calculate the catch-up of the schedule.

    _Runs every game-time day at 10pm, will ring a bell and wish everyone a good night._

=== "Full Example"

    ```YAML
    # This example works out of the box when the world is loaded.
    actions:
      bell_sound: 'notifyall io:sound sound:block.bell.use'
      bell_ring: 'folder bell_sound,bell_sound,bell_sound,bell_sound period:0.5'
      notify_goodNight: 'notifyall &6Good night, sleep well!'
    schedules:
      sayGoodNight:
        type: gametime-cron
        world: world
        time: '0 22 * * *'
        actions: bell_ring,notify_goodNight
        skip: command,plugin,bed
        epoch: '0000-01-01'
    ```

## Interval schedules: `interval`

Interval schedules execute on a fixed rhythm. Use `source: realtime` for elapsed real time, or set `source` to a
registered game-time source and provide its `world`. Intervals accept whole numbers with `ms`, `s`, `m`, `h`, or `d`
units. Realtime intervals support millisecond precision; game-time intervals follow the world's tick resolution.

```YAML
schedules:
  refreshCache:
    type: interval
    interval: 250ms
    source: realtime
    immediate: true
    actions: refreshQuestCache

  worldPulse:
    type: interval
    interval: 10m
    source: minecraft
    world: world
    immediate: false
    actions: runWorldPulse
```

`immediate` defaults to `false`: the first execution happens after one full interval. With `immediate: true`, it runs
when the schedule is activated and then repeats after each interval. Activation and reload reset the interval rhythm;
interval schedules do not use `catchup`. Game-time intervals execute at most once when a time change passes one or more
intervals. They also support `epoch` and `skip` for the selected game-time source.

### Catchup Strategies

Obviously, scheduled actions can't be run while the server is shut down.  
If you want to be sure that a schedule will nevertheless be run, you can define a **catchup strategy**.

On startup, BetonQuest checks which schedules have been missed and (if needed) they will be run on the first tick.  
Schedules of the same type will be run in the order they were missed.
For mixed types the **order** can **not** be **guaranteed**.

=== "NONE"

    ```YAML title="Examples"
    schedules:
      sayGoodNight: 
        type: realtime-daily
        time: '22:00'
        actions: bell_ring,notify_goodNight
        catchup: none #(1)!
    ```

    1.  Don't catch up any missed schedules after reboot.  
        _(default value, can be ommitted)_

    _As it's just an announcement we don't need to repeat it. The right time has passed._

=== "ONE"

    ```YAML title="Examples"
    schedules:
      resetQuarryArea: 
        type: realtime-daily
        time: '03:00'
        actions: pasteQuarry
        catchup: one #(1)!
    ```

    1.  If the schedule was missed (no matter how often) run it **once** after reboot.

    _The quarry should be reset every day at 3am. Even if the server was shut down at that time, run the action once at reboot._

=== "ALL"

    ```YAML title="Examples"
    schedules:
      greedyMarchant: 
        type: realtime-daily
        time: '03:00'
        actions: increaseFuelPrice
        catchup: all #(1)!
    ```

    1.  Run the schedule as often as it was missed after reboot.

    _Inflation! The fuel marchant increases it's price every day at 3am. If the sever was shut down, prices should increase at the same pace._

!!! danger

    **If the server was shut down for a long time, running all missed schedules can be a too heavy task for the server to
    handle.**

    **For example using `realtime-daily` type with a syntax like `* * * * *` (run every minute) and catchup strategy `ALL` will create `86 400` missed shedules per day!**

    **So be very cautious when using `ALL` catchup strategy!**

    By deleting `.cache/schedules.yml` before startup you can make BetonQuest forget about any missed schedules :wink:
