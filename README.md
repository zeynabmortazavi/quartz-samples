Quartz Learning

## 🎯 Overview

Quartz is a powerful, open-source job scheduling library designed for advanced timing workflows where you need durability, clustering, and flexible triggers.

## Key Components

| Component | Responsibilities | Notes |
| --- | --- | --- |
| Scheduler | Registers jobs/triggers, starts/stops execution, manages threads | Instantiate via `StdSchedulerFactory` or Spring Boot autoconfiguration |
| Job | Unit of work that implements `void execute(JobExecutionContext ctx)` | Access runtime data via `JobExecutionContext` / `JobDataMap` |
| JobDetail | Describes how the job should execute (identity, durability, data) | Build via `JobBuilder` and attach `JobDataMap` state |
| Trigger | Specifies *when* a job fires (start/end, interval, cron, priority, misfire policy) | Multiple triggers can point to the same job |
| JobStore | Persists jobs and triggers | `RAMJobStore` (default, in-memory) vs `JDBCJobStore` (database backed) |

### Trigger Lifetime Controls
- **End Time (TTL by date)** – `.endAt(DateBuilder.futureDate(1, HOUR))`
- **Repeat Count (TTL by executions)** – `.withRepeatCount(9)` → initial fire + 9 repeats = 10 total runs

### Trigger Styles

| Trigger | When to use | Highlights |
| --- | --- | --- |
| `SimpleTrigger` | Fixed intervals, limited repeats, “fire once” scenarios | Perfect for demos and predictable cadence work |
| `CronTrigger` | Calendar-aware schedules (business hours, weekdays, nth day) | Uses standard cron syntax such as `0 0 1 * * ?` |

## Misfire Handling

**Why misfires happen:** scheduler shutdowns, depleted thread pools, or application overload.

- **SimpleTrigger policies**
  - `MISFIRE_INSTRUCTION_FIRE_NOW`
  - `MISFIRE_RESCHEDULE_NOW_WITH_EXISTING_REPEAT_COUNT`
  - `MISFIRE_RESCHEDULE_NOW_WITH_REMAINING_REPEAT_COUNT`
  - `MISFIRE_RESCHEDULE_NEXT_WITH_REMAINING_COUNT`
- **CronTrigger policies**
  - `MISFIRE_INSTRUCTION_DO_NOTHING`
  - `MISFIRE_INSTRUCTION_FIRE_ONCE_NOW`
  - `MISFIRE_INSTRUCTION_IGNORE_MISFIRES`

## Project Overview

| Module | Path | What it shows |
| --- | --- | --- |
| Plain Quartz | `quartz-core` | Standalone Java demos: basics, overlapping jobs, stateful jobs |
| Spring Boot | `quartz-spring` | `spring-boot-starter-quartz` integration with `QuartzJobBean`, DI, and YAML config |

## How to Run

### Plain Quartz (`quartz-core`)
1. `cd quartz-samples`
2. Package once: `mvn -pl quartz-core clean package`
3. Run a demo (examples):
   - Basic scheduling: `mvn -pl quartz-core exec:java -Dexec.mainClass=org.example.BasicSchedulingDemo`
   - Overlap demo: `mvn -pl quartz-core exec:java -Dexec.mainClass=org.example.OverlappingJobDemo`
   - Stateful demo: `mvn -pl quartz-core exec:java -Dexec.mainClass=org.example.StatefulJobDemo`

### Spring Boot (`quartz-spring`)
1. `cd quartz-samples/quartz-spring`
2. Start the app: `./mvnw spring-boot:run`
3. Watch logs for `DailyReportJob` executions (every 5s via the demo trigger and daily via cron).

## Class Reference — Plain Java
- `SimplePrintJob` – prints a message from `JobDataMap`; minimal Quartz concepts.
- `OverlappingJob` – simulates long work; safe to run concurrently because each execution is independent.
- `StatefulJob` – uses `@PersistJobDataAfterExecution` and `@DisallowConcurrentExecution` to keep a counter without overlaps.
- `BasicSchedulingDemo` – wires `SimplePrintJob` with a `SimpleTrigger` (and optional `CronTrigger`) to showcase scheduling primitives.
- `OverlappingJobDemo` – configures a 3-thread scheduler so multiple `OverlappingJob` instances can run at once.
- `StatefulJobDemo` – runs `StatefulJob` on the same cadence but guarantees serialized execution.

## Class Reference — Spring Boot
- `DailyReportJob` – `QuartzJobBean` that updates `runCount` and delegates to `ReportService`.
- `QuartzSchedulingConfig` – declares the `JobDetail` plus cron and simple triggers as Spring beans.
- `ReportService` – placeholder business logic (`generateDailyReport()`).
- `SpringIntegrationApplication` – standard Spring Boot bootstrap class.

