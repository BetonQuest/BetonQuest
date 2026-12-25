# Concurrency, Semantics & Lifecycle

- **Server-Owned Scheduling:** Prefer server-managed execution. Follow the `AGENTS.md` Don'ts: do not create or manage
  threads manually (`new Thread(...)`, `ExecutorService`, or `CompletableFuture` for scheduling); use the Paper/Bukkit
  scheduler API (`Bukkit.getScheduler()` with `runTask`, `runTaskLater`, `runTaskTimer`, and their async variants).
  Use async scheduling only for off-thread work such as blocking IO, and return to the main thread before touching
  world, entity, or player state.
- **Observable Behavior:** Preserve observable behavior: action and condition order, conversation flow, quest
  cancellation, persistence, and lifecycle.
- **Async Completion:** Asynchronous work must expose completion where callers depend on it. Sequence dependent steps
  with completion composition (for example `thenCompose`), not independent submissions or fire-and-forget callbacks.
- **Tick-Thread Safety:** Never block a server tick thread: no `get()`, `join()`, latches, sleeps, or polling there.
  Route work to the owning thread or region and chain continuations.
- **Ownership:** Do not assume a thread owns an entity because of an event or a cached location. Check ownership with
  the supported API.
- **Task Lifecycle:** Every scheduled task needs a terminal path for rejection, entity retirement, and plugin disable.
  Do not leave forever-pending futures or silently report success.
- **Failure Handling:** Handle and report failures through the existing exception and logging path. Never swallow an
  error or fabricate a successful result.
