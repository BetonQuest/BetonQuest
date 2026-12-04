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

## Detection

`SchedulerProviderFactory` decides at startup which provider to use:

1. `FoliaSchedulerProvider.isFolia(server)` checks that
   `io.papermc.paper.threadedregions.RegionizedServer` can be loaded and that
   the server exposes `getGlobalRegionScheduler` and `getRegionScheduler`.
2. When both checks succeed, all Folia scheduler methods are resolved by
   reflection. A missing method throws an `IllegalStateException` naming it,
   so an incomplete Folia API fails loudly at startup.
3. Otherwise the factory creates a `BukkitSchedulerProvider` with the
   scheduler injected by `BetonQuest`.

Detection happens once; no code should guess the server type from a version
string or from an optional dependency.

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

The two implementations are:

- `BukkitSchedulerProvider` uses the injected `BukkitScheduler` and runs all
  synchronous work on the primary server thread.
- `FoliaSchedulerProvider` routes work through the global, entity, location
  and async region schedulers using cached reflection methods. Ticks are
  converted to milliseconds for the async scheduler, and null return values
  from entity schedulers (retired entities) become no-op handles; Folia delays and periods are clamped to at least
  one tick (one millisecond for async delays), and a retired entity runs its fallback task immediately.

`ScheduledTaskHandle` is the common cancellation handle returned by every
scheduling method. Calling `cancel()` stops the task; a no-op handle is
returned for null tasks or retired entities.

### Choosing the Right Scheduler

| Work | Method | Bukkit | Folia |
|---|---|---|---|
| Plugin-global, touching no entity or world | `runTask` / `runTaskLater` / `runTaskTimer` | Main thread | `GlobalRegionScheduler` |
| Work on or near one entity | `runTaskForEntity` / `runTaskTimerForEntity` | Main thread | That entity's `EntityScheduler` |
| Work on or near one location | `runTaskForLocation` / `runTaskLaterForLocation` / `runTaskTimerForLocation` | Main thread | The region owning that location |
| Blocking I/O, database or network work | `runTaskAsync` / `runTaskLaterAsync` / `runTaskTimerAsync` | Async scheduler thread | `AsyncScheduler` |
| Computing a value on the tick thread | `callSync` / `callSyncForEntity` | Inline on main thread or scheduled | Inline in the owning region or scheduled |
| Moving an entity | `teleportAsync` | Main thread teleport | `Entity#teleportAsync` |

Prefer the narrowest scope available: entity tasks over location tasks,
location tasks over global tasks. Async tasks must never read or write Bukkit
state; switch back with `callSync` or an entity/location task if they need to.

## Why Reflection?

BetonQuest compiles against `paper-api` 1.18.2, which predates Folia's
scheduler and teleport APIs. Adding a Folia dependency is not an option, so
`FoliaSchedulerProvider` resolves all scheduler classes, methods and tasks
with `Class.forName` and `Class#getMethod` when the provider is constructed.
Methods are cached in final fields; reflection is never performed on the hot
path. `InvocationTargetException` is unwrapped so the original cause reaches
the caller.

## Mandatory Rules for Migrated Code

- Never call `Bukkit.getScheduler()`; inject `SchedulerProvider`.
- Never use `BukkitRunnable` or `BukkitTask`; use `Runnable` and
  `ScheduledTaskHandle`.
- Never call `Entity#teleport` from migrated code; use `teleportAsync`.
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

## Testing

- Test provider behaviour with `BukkitSchedulerMock` and `performTick` for
  synchronous tasks. `waitAsyncTasksFinished` waits for async tasks.
- Mock `Bukkit.isPrimaryThread` with a `MockedStatic` when testing the inline
  path of `callSync` or `teleportAsync`.
- Mock `Server` in factory tests to assert that a non-Folia server produces a
  `BukkitSchedulerProvider`.
- Test names use `snake_case`. Do not add a Folia dependency to tests; the
  reflection layer is intentionally not covered by a fake Folia server.

## Prior Art

The routing logic follows the reflection-based FoliaAPI in EssentialsLite:

```text
/run/media/linsaftw/SDD/GitHub/ArkFlame/EssentialsLite/src/main/java/com/arkflame/essentialslite/utils/FoliaAPI.java
```

It is used as a reference for method signatures and tick-to-millisecond
conversion, not as a dependency.
