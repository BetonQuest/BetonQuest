---
icon: octicons/code-16
---
## The Problem

Folia splits the server into independently ticking regions. Each entity and each
chunk is owned by one region, and only the thread owning that region may touch
its state. The global tick thread is no longer allowed to move entities or
modify blocks in an arbitrary region. A task scheduled with the Bukkit
scheduler can run on the wrong thread, which causes data races, corrupted
quest state or server crashes.

## Module Layout

The scheduling backend is split by server type. Core and the API never reference Folia classes.

| Module | Package | Role |
|---|---|---|
| `api` | `org.betonquest.betonquest.api.scheduler` | `FoliaCompatibility` (the scheduling interface) and `ScheduledTaskHandle` |
| `core` | `org.betonquest.betonquest.kernel.scheduler` | `BukkitSchedulerCompatibility` (default backend), `CompatibilitySchedulerProvider` (the `SchedulerProvider` used by components), `SchedulerProviderFactory` (selection) |
| `folia` | `org.betonquest.betonquest.folia` | `FoliaRegionCompatibility`, compiled directly against the Folia region schedulers of `paper-api` 1.21.8 |
| `build` | `org.betonquest.betonquest` | `BetonQuestPlugin` detects Folia and supplies the Folia module |

`FoliaCompatibility` has four scheduling primitives, one per thread model, and
three cancellation and thread-ownership checks:

- `runGlobal`, `runAsync`, `runEntity` and `runLocation`, each taking a delay
  and a period in ticks (a period of zero or less runs once).
- `isGlobalThread`, `isOwnedByCurrentRegion(Entity)` and
  `isOwnedByCurrentRegion(Location)`.
- `cancelTasks`.

The `callGlobal`, `callEntity` and `callLocation` helpers are default methods
on the interface. They run the callable inline when the current thread already
owns the target and submit it otherwise, so each backend only implements the
primitives. A call that is rejected by the scheduler, or whose entity is retired
before it runs, completes the returned future exceptionally instead of leaving
it pending forever.

## Detection

`BetonQuestPlugin` creates the scheduling backend before the core components are loaded:

1. `SchedulerProviderFactory.isFolia` checks that the class
   `io.papermc.paper.threadedregions.RegionizedServer` is present. This class
   is only used to select the module.
2. On Folia, `BetonQuestPlugin#createFoliaCompatibility` returns a
   `FoliaRegionCompatibility`. The Folia scheduler calls are ordinary direct
   calls, so a missing Folia API fails at compile time, not at startup.
3. Otherwise `BukkitSchedulerCompatibility` is used, with the `BukkitScheduler`
   of the server.

The Folia classes are loaded only when step 2 runs. Detection happens once at
startup; no code should guess the server type from a version string.

## The SchedulerProvider Abstraction

`SchedulerProvider` is registered as a core component in
`BetonQuest#initPluginDependencies`. Request it from the component loader
instead of scheduling tasks directly:

```java
private final SchedulerProvider schedulerProvider;

public Example(final SchedulerProvider schedulerProvider) {
    this.schedulerProvider = schedulerProvider;
}

public void start() {
    schedulerProvider.runTaskForEntity(player, () -> player.sendMessage("Tick!"));
}
```

`CompatibilitySchedulerProvider` maps each `SchedulerProvider` method onto a
`FoliaCompatibility` primitive. Null tasks and null targets produce a no-op
handle. Entity tasks with a `retired` fallback run that fallback when the
entity is removed before the task runs. `callSync` and `callSyncForEntity`
never leave their future pending: a rejected submission or a retired entity
completes it exceptionally.

- On Bukkit, every method runs on the primary server thread. The entity and
  location variants are the global variants, and the retired fallback is not
  run because entities are never retired from another thread there.
- On Folia, the global, entity, location and async tasks go to the
  `GlobalRegionScheduler`, the `EntityScheduler`, the `RegionScheduler` and the
  `AsyncScheduler`. Ticks are converted to milliseconds for the async
  scheduler. Folia requires a delay of at least one tick for repeating tasks,
  so a zero delay is raised to one tick there.

`ScheduledTaskHandle` is the common cancellation handle returned by every
scheduling method. Calling `cancel()` stops the task; a no-op handle is
returned for null tasks or retired entities.

### Choosing the Right Scheduler

| Work | Method | Bukkit | Folia |
|---|---|---|---|
| Plugin-global, touching no entity or world | `runTask` / `runTaskLater` / `runTaskTimer` | Main thread | `GlobalRegionScheduler` |
| Work on or near one entity | `runTaskForEntity` / `runTaskTimerForEntity` | Main thread | That entity's `EntityScheduler` |
| Work on or near one location, even far from players | `runTaskForLocation` / `runTaskLaterForLocation` / `runTaskTimerForLocation` | Main thread | `RegionScheduler` of the region owning that location |
| Blocking I/O, database or network work | `runTaskAsync` / `runTaskLaterAsync` / `runTaskTimerAsync` | Async scheduler thread | `AsyncScheduler` |
| Computing a value on the owning thread | `callSync` / `callSyncForEntity` | Inline on main thread or scheduled | Inline in the owning region or scheduled |
| Moving an entity | `Entity#teleportAsync` | Paper teleport | Folia region-safe teleport |

Prefer the narrowest scope available: entity tasks over location tasks,
location tasks over global tasks. Async tasks must never read or write Bukkit
state; switch back with `callSync` or an entity/location task if they need to.
Chain follow-up work on the returned futures; never block a region thread
waiting for another region.

Actions that do asynchronous work, such as teleporting a player, return a
future from `executeAsync`. The action processor chains dependent actions and
their condition checks on that future, so none of them runs before the
asynchronous work completes. On a region thread the processor never waits for
the chain: it returns while the chain is pending and the composed continuation
runs the remaining actions in order.

## Testing

- Test provider behaviour with `BukkitSchedulerMock` and `performTick` for
  synchronous tasks. `waitAsyncTasksFinished` waits for async tasks.
- `FoliaRegionCompatibilityTest` mocks the Folia schedulers with Mockito and
  checks which scheduler method each call maps to, including tick-to-millisecond
  conversion and the one-tick minimum delay. It needs no Folia server.
- `FoliaCompatibility` default helpers are tested with a recording backend in
  the `api` module.
- `SchedulerProviderFactoryTest` checks that the Folia backend is created only
  when the Folia class is present.
- Test names use `snake_case`.

## Mandatory Rules for Migrated Code

- Never call `Bukkit.getScheduler()`; inject `SchedulerProvider`.
- Never use `BukkitRunnable` or `BukkitTask`; use `Runnable` and
  `ScheduledTaskHandle`.
- Use `Entity#teleportAsync` directly for moving an entity. Paper provides it
  on the 1.18.2 baseline, and Folia implements it as a region-safe call, so no
  wrapper is needed. Never call `Entity#teleport` from migrated code.
- Never call `Bukkit.isPrimaryThread()` in migrated code; use
  `SchedulerProvider#isPrimaryThread` or `isOwnedByCurrentRegion`.
- Never assume that a repeating task may touch any region after a delay;
  schedule it for the owning entity or location again.
- Keep the existing `BukkitScheduler` component until all call sites are
  migrated. Remove it only when nothing uses it anymore.

### Cancellation Pattern

Repeating tasks that stop themselves need a mutable holder for the handle.
Use an `AtomicReference` so the task and its owner can both see it:

```java
final AtomicReference<ScheduledTaskHandle> handle = new AtomicReference<>();
handle.set(schedulerProvider.runTaskTimerForEntity(player, () -> {
    if (finished(player)) {
        handle.get().cancel();
    }
}, () -> { }, 1L, 20L));
```

Cancelling from inside the task is safe. The handle may be a no-op when the
entity retired, so no null checks are needed.

## Verification Status

- Unit tests run without a Folia server. No live Folia server has been used to
  verify this module yet.
- The Folia module compiles against `paper-api` 1.21.8. Its behaviour on other
  Folia versions is not verified.
