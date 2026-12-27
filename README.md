# Greyhound API: Java client

The official Java client for the [GreyhoundAPI](https://greyhoundapi.com): greyhound racing results, racecards, sectional times, dogs, trainers, tracks, breeding and weather for Great Britain, Ireland and Australia.

[Website](https://greyhoundapi.com) · [Documentation](https://greyhoundapi.com/documentation) · [Get a free key](https://greyhoundapi.com) · [Plans](https://greyhoundapi.com/pricing) · [Support](https://greyhoundapi.com/support)

```java
GreyhoundAPI greyhounds = new GreyhoundAPI("your key");

for (Row race : greyhounds.results.yesterday(Map.of("region", "GB")).items()) {
    Row winner = race.row("result.positions.0");
    System.out.println(race.text("track.name") + ", " + race.whole("distance_m") + " metres: " + winner.text("dog_name") + " in " + winner.decimal("run_time_s"));
}
```

That runs on the free key.

## Contents

- [What the data covers](#what-the-data-covers)
- [Install](#install)
- [Quick start](#quick-start)
- [What the free key opens](#what-the-free-key-opens)
- [Recipes](#recipes): [every winner of a day](#every-winner-of-a-day) · [which trap wins](#which-trap-wins) · [a dog's form](#a-dogs-form) · [days off](#days-off) · [trainers](#trainers) · [sires](#sires) · [find races](#find-races) · [keep a copy up to date](#keep-a-copy-up-to-date)
- [Every method](#every-method)
- [Paging](#paging)
- [Errors](#errors)
- [Limits and retries](#limits-and-retries)
- [Settings](#settings)
- [Questions](#questions)

## What the data covers

| | |
|---|---|
| **Results** | Great Britain from 2012, Ireland from 1999 and Australia from 1990 |
| **Racecards** | Today and the hours ahead, with withdrawals and reserves as they are seen |
| **Times** | Run times, sectionals and distances beaten |
| **Dogs** | Every run on record, trials, breeding, and what comes next |
| **Trainers and owners** | Runners, results and records |
| **Tracks** | Trap records at each distance, the going and the weather |
| **Breeding** | Sires and dams, and how their offspring run |
| **Prices** | Starting prices and exchange prices |

Not every figure is recorded everywhere. Older years hold fewer than recent ones, going is published in Great Britain only, and sire and dam figures cover British and recent Irish racing.

## Install

Java 11 or newer. Nothing else is installed: it uses Java's own HTTP client.

With Maven, through [JitPack](https://jitpack.io/#GreyhoundAPI/java-sdk):

```xml
<repositories>
    <repository>
        <id>jitpack.io</id>
        <url>https://jitpack.io</url>
    </repository>
</repositories>

<dependency>
    <groupId>com.github.GreyhoundAPI</groupId>
    <artifactId>java-sdk</artifactId>
    <version>v1.0.0</version>
</dependency>
```

With Gradle:

```groovy
repositories { maven { url 'https://jitpack.io' } }
dependencies { implementation 'com.github.GreyhoundAPI:java-sdk:v1.0.0' }
```

## Quick start

1. Get a [free key](https://greyhoundapi.com). No card is needed.
2. Set it as `GREYHOUNDAPI_KEY`, or pass it to `new GreyhoundAPI("your key")`.
3. Ask for something:

```java
import com.greyhoundapi.GreyhoundAPI;
import com.greyhoundapi.Row;
import java.util.Map;

public class Tracks {
    public static void main(String[] args) {
        GreyhoundAPI greyhounds = new GreyhoundAPI();
        for (Row track : greyhounds.tracks.list(Map.of("region", "GB")).rows()) {
            System.out.println(track.text("track_id") + " " + track.text("name"));
        }
    }
}
```

One client is enough for a whole program, and threads can share it. An answer holds the data, and also tells you about the call. A dot in a name goes inside, and a number picks from a list: `text("result.positions.0.dog_name")`. A field that is missing comes back as null, and never stops the program:

```java
Response answer = greyhounds.tracks.get("3423913378");
Row romford = answer.data();
System.out.println(romford.text("name"));                // Romford
System.out.println(romford.toMap().keySet());            // every field it has
System.out.println(answer.meta());                       // paging, and notes on the answer
System.out.println(answer.rateLimit().remaining());      // calls left this minute
```

There are more ready-to-run programs in [`examples/`](examples).

## What the free key opens

13 of the 69 endpoints here, marked **Free** in [the table below](#every-method). It reads yesterday's racing at every track.

A call your plan does not reach throws `GreyhoundException.UpgradeRequired`.

## Recipes

### Every winner of a day

```java
for (Row race : greyhounds.results.yesterday(Map.of("region", "IE")).items()) {
    for (Row dog : race.rows("result.positions")) {
        if (!"1".equals(dog.text("position"))) continue;
        System.out.println(race.text("track.name") + " race " + race.whole("race_number") + ": trap " + dog.whole("trap") + ", " + dog.text("dog_name") + ", trained by " + dog.text("trainer.name"));
    }
}
```

### Which trap wins

```java
// Every distance at Romford, on the free key
for (Row distance : greyhounds.tracks.stats("3423913378").data().rows("trap_stats")) {
    System.out.println(distance.whole("distance_m") + " metres, " + distance.whole("races") + " races");
    for (Row t : distance.rows("traps")) System.out.println("  trap " + t.whole("trap") + ": " + t.decimal("win_pct") + "%");
}

// Any question about the whole archive: 400 metres at Romford, by winning trap
for (Row t : greyhounds.results.breakdown("trap", Map.of("track_id", "3423913378", "distance_m", 400)).rows()) {
    System.out.println(t.text("label") + ": " + t.whole("races") + " races, " + t.decimal("share_pct") + "%");
}

// Has a trap changed?
for (Row t : greyhounds.tracks.trapHistory("3423913378", 400).data().rows("traps")) {
    System.out.println("trap " + t.whole("trap") + ": " + t.text("verdict") + (t.has("direction") ? " " + t.text("direction") : ""));
}
```

### A dog's form

```java
String dog = greyhounds.dogs.search("Miami Yeats").rows().get(0).text("dog_id");
for (Row run : greyhounds.dogs.form(dog).items()) {
    System.out.println(run.text("date_local") + " " + run.text("track") + ", " + run.whole("distance_m") + " metres, trap " + run.whole("trap") + ": " + (run.has("position") ? run.text("position") + " in " + run.decimal("run_time_s") : "no place"));
}

System.out.println(greyhounds.dogs.trend(dog).data().row("trend"));      // quicker or slower?
```

### Days off

```java
// Do dogs run worse after a break? Every British race of the last 12 months
for (Row x : greyhounds.results.breakdown("layoff", Map.of("region", "GB", "span", "365")).rows()) {
    System.out.println(x.text("label") + ": " + x.whole("won") + " of " + x.whole("ran") + ", " + x.decimal("win_pct") + "%");
}
```

### Trainers

```java
String trainer = greyhounds.trainers.search("wiley").rows().get(0).text("trainer_id");
for (Row t : greyhounds.trainers.stats(trainer, Map.of("months", 12)).data().rows("by_track")) {
    System.out.println(t.text("track") + ": " + t.whole("wins") + " of " + t.whole("runs") + ", " + t.decimal("win_pct") + "%");
}

for (Row r : greyhounds.trainers.runners(trainer).rows()) {
    System.out.println(r.text("scheduled_start.local") + " " + r.text("track") + ", trap " + r.whole("trap") + ": " + r.text("dog_name"));
}
```

### Sires

```java
for (Row s : greyhounds.sires.list(Map.of("sort", "win_pct", "min_runs", 1000, "active", true, "limit", 10)).rows()) {
    System.out.println(s.text("name") + ": " + s.whole("runs") + " runs, " + s.decimal("win_pct") + "%");
}
```

### Find races

```java
Response races = greyhounds.races.list("2026-11-01", "2026-11-30", Map.of("track_id", "3423913378", "distance_m", 400));
for (Row r : races.items(100)) {
    System.out.println(r.text("race_id") + " " + r.text("scheduled_start.local") + " " + r.text("grade") + ": " + r.text("status"));
}
```

### Keep a copy up to date

```java
String last = java.time.Instant.now().minusSeconds(3600).toString();      // when you last asked
for (Row r : greyhounds.races.list(Map.of("updated_since", last)).items()) {
    System.out.println(r.text("race_id") + " " + r.text("status"));      // into your own database here
}
```

## Every method

What a call must have goes first. Everything else is optional, and goes last as a map with the API's own names: `greyhounds.races.list(Map.of("region", "GB", "limit", 20))`. A day is written `2026-10-31` and a time `2026-10-31T19:00:00Z`. Ids are text; several of them can go as a `List`.

Each endpoint links to its own page in the documentation, with every parameter. **Race Day** and **Live** are open from that plan up, and Live Plus opens everything.

### Results

| Call | Endpoint | What it gives | Plan |
|---|---|---|---|
| `results.yesterday()` | [`GET /v1/results/yesterday`](https://greyhoundapi.com/documentation/results-yesterday) | Every race run yesterday, newest first, with the finishing order, prices and times | Free |
| `results.today()` | [`GET /v1/results/today`](https://greyhoundapi.com/documentation/results-today) | Every race finished today, newest first | Race Day |
| `results.latest()` | [`GET /v1/results/latest`](https://greyhoundapi.com/documentation/latest-results) | Results in the order they arrived, for keeping a copy up to date | Race Day |
| `results.search()` | [`GET /v1/results`](https://greyhoundapi.com/documentation/search-results) | Results by date, country, track, grade, distance, dog, trainer, winning trap, going and more | Live |
| `results.breakdown(by)` | [`GET /v1/results/breakdown`](https://greyhoundapi.com/documentation/results-breakdown) | Every race counted one way: by winning trap, price, going, month, track, distance, days off and more | Live |

### Racecards

| Call | Endpoint | What it gives | Plan |
|---|---|---|---|
| `racecards.today()` | [`GET /v1/racecards/today`](https://greyhoundapi.com/documentation/racecards-today) | Every card of today, with its runners | Race Day |
| `racecards.upcoming()` | [`GET /v1/racecards/upcoming`](https://greyhoundapi.com/documentation/racecards-upcoming) | The races of the next hours | Race Day |

### Races

| Call | Endpoint | What it gives | Plan |
|---|---|---|---|
| `races.list()` | [`GET /v1/races`](https://greyhoundapi.com/documentation/list-races) | Races by date, country, track, grade, distance or status, or those changed since a time | Free |
| `races.get(raceId)` | [`GET /v1/races/{race_id}`](https://greyhoundapi.com/documentation/get-race) | One race in full: the track, grade, distance, going, runners and result | Free |
| `races.runners(raceId)` | [`GET /v1/races/{race_id}/runners`](https://greyhoundapi.com/documentation/race-runners) | Only the runners of one race, with breeding, trainers, weights and times | Free |
| `races.result(raceId)` | [`GET /v1/races/{race_id}/result`](https://greyhoundapi.com/documentation/race-result) | The finishing order of one race, with sectionals, times, distances beaten and dividends | Race Day |
| `races.status(raceId)` | [`GET /v1/races/{race_id}/status`](https://greyhoundapi.com/documentation/race-status) | Where a race stands: scheduled, off, complete, void or abandoned | Race Day |
| `races.changes(raceId)` | [`GET /v1/races/{race_id}/changes`](https://greyhoundapi.com/documentation/race-changes) | Every change to a card or a result, oldest first: withdrawals, reserves, traps and corrections | Race Day |
| `races.weather(raceId)` | [`GET /v1/races/{race_id}/weather`](https://greyhoundapi.com/documentation/race-weather) | The weather at the track in the hour of the race, and the rain before it | Live |
| `races.nextRuns(raceId)` | [`GET /v1/races/{race_id}/next-runs`](https://greyhoundapi.com/documentation/race-next-runs) | How the dogs of one race have run since, and whether more of them won than is usual | Live |
| `races.form(raceId)` | [`GET /v1/races/{race_id}/form`](https://greyhoundapi.com/documentation/race-form) | The card with the latest runs of every dog | Live Plus |
| `races.field(raceId)` | [`GET /v1/races/{race_id}/field`](https://greyhoundapi.com/documentation/race-field) | The whole field side by side: record here, record in the grade, days off and the draw | Live Plus |
| `races.pace(raceId)` | [`GET /v1/races/{race_id}/pace`](https://greyhoundapi.com/documentation/race-pace) | The early speed of each runner at this track and distance | Live Plus |
| `races.conditions(raceId)` | [`GET /v1/races/{race_id}/conditions`](https://greyhoundapi.com/documentation/race-conditions) | How each trap does at this track and distance, and what a winning time looks like | Live Plus |
| `races.analysis(raceId)` | [`GET /v1/races/{race_id}/analysis`](https://greyhoundapi.com/documentation/race-analysis) | Conditions and early speed in one answer | Live Plus |
| `races.precedents(raceId)` | [`GET /v1/races/{race_id}/precedents`](https://greyhoundapi.com/documentation/race-precedents) | Earlier races run under the same conditions, and what happened in them | Live Plus |
| `races.comments(raceId)` | [`GET /v1/races/{race_id}/comments`](https://greyhoundapi.com/documentation/race-comments) | How each dog ran, as events and as one line | Live Plus |
| `races.writeup(raceId)` | [`GET /v1/races/{race_id}/writeup`](https://greyhoundapi.com/documentation/race-writeup) | The written preview and report of a race, with a line for every runner | Live Plus |

### Meetings

| Call | Endpoint | What it gives | Plan |
|---|---|---|---|
| `meetings.list()` | [`GET /v1/meetings`](https://greyhoundapi.com/documentation/list-meetings) | Meetings by day, country or track | Live |
| `meetings.today()` | [`GET /v1/meetings/today`](https://greyhoundapi.com/documentation/meetings-today) | The meetings of today, each with its races | Live |
| `meetings.calendar()` | [`GET /v1/meetings/calendar`](https://greyhoundapi.com/documentation/meetings-calendar) | Which tracks raced on which days | Live |
| `meetings.get(meetingId)` | [`GET /v1/meetings/{meeting_id}`](https://greyhoundapi.com/documentation/get-meeting) | One meeting and every race on it | Live |
| `meetings.analysis(meetingId)` | [`GET /v1/meetings/{meeting_id}/analysis`](https://greyhoundapi.com/documentation/meeting-analysis) | A whole meeting as one: how fast the track ran beside its usual times | Live Plus |

### Dogs

| Call | Endpoint | What it gives | Plan |
|---|---|---|---|
| `dogs.search()` | [`GET /v1/dogs/search`](https://greyhoundapi.com/documentation/search-dogs) | Dogs by name, sire, dam or sex | Live |
| `dogs.get(dogId)` | [`GET /v1/dogs/{dog_id}`](https://greyhoundapi.com/documentation/get-dog) | One dog: breeding, colour and career | Live |
| `dogs.form(dogId)` | [`GET /v1/dogs/{dog_id}/form`](https://greyhoundapi.com/documentation/dog-form) | Every run of a dog, newest first | Live |
| `dogs.trials(dogId)` | [`GET /v1/dogs/{dog_id}/trials`](https://greyhoundapi.com/documentation/dog-trials) | The trials of a dog, newest first | Live |
| `dogs.entries(dogId)` | [`GET /v1/dogs/{dog_id}/entries`](https://greyhoundapi.com/documentation/dog-entries) | Where a dog runs next | Live |
| `dogs.headToHead(dogId, rivalId)` | [`GET /v1/dogs/{dog_id}/head-to-head/{rival_id}`](https://greyhoundapi.com/documentation/dog-head-to-head) | Every race two dogs have run in together, and who finished ahead | Live |
| `dogs.stats(dogId)` | [`GET /v1/dogs/{dog_id}/stats`](https://greyhoundapi.com/documentation/dog-stats) | A dog's record split by distance, trap, track, grade, going and trainer | Live Plus |
| `dogs.trend(dogId)` | [`GET /v1/dogs/{dog_id}/trend`](https://greyhoundapi.com/documentation/dog-trend) | Whether a dog is getting quicker or slower, each run beside what is usual for the race | Live Plus |
| `dogs.layoff(dogId)` | [`GET /v1/dogs/{dog_id}/layoff`](https://greyhoundapi.com/documentation/dog-layoff) | How a dog runs after a break, beside how dogs in general do | Live Plus |
| `dogs.pace(dogId)` | [`GET /v1/dogs/{dog_id}/pace`](https://greyhoundapi.com/documentation/dog-pace) | How a dog runs a race: its place at the first bend beside its place at the end | Live Plus |
| `dogs.prices(dogId)` | [`GET /v1/dogs/{dog_id}/prices`](https://greyhoundapi.com/documentation/dog-prices) | The prices of a dog, run by run | Live |

### Trainers

| Call | Endpoint | What it gives | Plan |
|---|---|---|---|
| `trainers.search(name)` | [`GET /v1/trainers/search`](https://greyhoundapi.com/documentation/search-trainers) | Trainers by name | Live |
| `trainers.get(trainerId)` | [`GET /v1/trainers/{trainer_id}`](https://greyhoundapi.com/documentation/get-trainer) | One trainer, with runners and wins over the last 12 months | Live |
| `trainers.runners(trainerId)` | [`GET /v1/trainers/{trainer_id}/runners`](https://greyhoundapi.com/documentation/trainer-runners) | Every coming runner of a trainer | Live |
| `trainers.results(trainerId)` | [`GET /v1/trainers/{trainer_id}/results`](https://greyhoundapi.com/documentation/trainer-results) | The results of a trainer, newest first | Live |
| `trainers.stats(trainerId)` | [`GET /v1/trainers/{trainer_id}/stats`](https://greyhoundapi.com/documentation/trainer-stats) | A trainer's record split by track, distance, trap and grade | Live Plus |

### Owners

| Call | Endpoint | What it gives | Plan |
|---|---|---|---|
| `owners.search(name)` | [`GET /v1/owners/search`](https://greyhoundapi.com/documentation/search-owners) | Owners and syndicates by name | Live |
| `owners.get(ownerId)` | [`GET /v1/owners/{owner_id}`](https://greyhoundapi.com/documentation/get-owner) | One owner: the dogs, their coming races and their results | Live |
| `owners.stats(ownerId)` | [`GET /v1/owners/{owner_id}/stats`](https://greyhoundapi.com/documentation/owner-stats) | An owner's record by track, distance, trap, grade and trainer | Live Plus |

### Tracks

| Call | Endpoint | What it gives | Plan |
|---|---|---|---|
| `tracks.list()` | [`GET /v1/tracks`](https://greyhoundapi.com/documentation/list-tracks) | Every track that raced in the last two weeks | Free |
| `tracks.get(trackId)` | [`GET /v1/tracks/{track_id}`](https://greyhoundapi.com/documentation/get-track) | One track: its distances, grades and place on the map | Free |
| `tracks.races(trackId)` | [`GET /v1/tracks/{track_id}/races`](https://greyhoundapi.com/documentation/track-races) | The races at one track, by day and status | Free |
| `tracks.stats(trackId)` | [`GET /v1/tracks/{track_id}/stats`](https://greyhoundapi.com/documentation/track-stats) | How often each trap wins at each distance, and the track records | Free |
| `tracks.trapHistory(trackId, distanceM)` | [`GET /v1/tracks/{track_id}/trap-history`](https://greyhoundapi.com/documentation/track-trap-history) | Whether a trap wins more or less than it did, the last 90 days beside the year before | Live |

### Sires

| Call | Endpoint | What it gives | Plan |
|---|---|---|---|
| `sires.list()` | [`GET /v1/sires`](https://greyhoundapi.com/documentation/list-sires) | Sires by name, or sorted by runs, wins, early pace and more | Live |
| `sires.stats(sireId)` | [`GET /v1/sires/{sire_id}/stats`](https://greyhoundapi.com/documentation/sire-stats) | How the offspring of a sire run | Live Plus |
| `sires.progeny(sireId)` | [`GET /v1/sires/{sire_id}/progeny`](https://greyhoundapi.com/documentation/sire-progeny) | Every offspring of a sire, with its career | Live |

### Dams

| Call | Endpoint | What it gives | Plan |
|---|---|---|---|
| `dams.list()` | [`GET /v1/dams`](https://greyhoundapi.com/documentation/list-dams) | Dams by name, or sorted by runs, wins, early pace and more | Live |
| `dams.stats(damId)` | [`GET /v1/dams/{dam_id}/stats`](https://greyhoundapi.com/documentation/dam-stats) | How the offspring of a dam run | Live Plus |
| `dams.progeny(damId)` | [`GET /v1/dams/{dam_id}/progeny`](https://greyhoundapi.com/documentation/dam-progeny) | Every offspring of a dam, with its career | Live |

### Prices

| Call | Endpoint | What it gives | Plan |
|---|---|---|---|
| `prices.race(raceId)` | [`GET /v1/races/{race_id}/market`](https://greyhoundapi.com/documentation/race-market) | The starting price of every runner, with the last prices before the start | Race Day |
| `prices.history(raceId)` | [`GET /v1/races/{race_id}/market/history`](https://greyhoundapi.com/documentation/race-market-history) | The price of every runner through the last three minutes before the start | Live |
| `prices.now()` | [`GET /v1/markets`](https://greyhoundapi.com/documentation/markets) | The prices of every runner in the races about to start | Race Day |

### Previews and reports

| Call | Endpoint | What it gives | Plan |
|---|---|---|---|
| `writeups.upcoming()` | [`GET /v1/writeups/upcoming`](https://greyhoundapi.com/documentation/writeups-upcoming) | Previews of the races about to run | Live Plus |
| `writeups.results()` | [`GET /v1/writeups/results`](https://greyhoundapi.com/documentation/writeups-results) | Reports of races already run | Live Plus |
| `writeups.vocabulary()` | [`GET /v1/comments/vocabulary`](https://greyhoundapi.com/documentation/comments-vocabulary) | Every event a comment can hold, with its wording | Live Plus |

### What is held

| Call | Endpoint | What it gives | Plan |
|---|---|---|---|
| `reference.values()` | [`GET /v1/reference`](https://greyhoundapi.com/documentation/reference) | The codes and what they mean: grades, countries, goings and statuses | Free |
| `reference.coverage()` | [`GET /v1/coverage`](https://greyhoundapi.com/documentation/coverage) | Every track on a day: races carded, run, with a result and abandoned | Free |
| `reference.archive()` | [`GET /v1/archive`](https://greyhoundapi.com/documentation/archive) | How many races, dogs, trainers and tracks are held | Free |
| `reference.status()` | [`GET /v1/status`](https://greyhoundapi.com/documentation/api-status) | How fresh the data is, by country | Free |

### Your key

| Call | Endpoint | What it gives | Plan |
|---|---|---|---|
| `account.usage()` | [`GET /v1/usage`](https://greyhoundapi.com/documentation/usage) | What your key has used, and its limits | Free |

## Paging

Lists come a page at a time, up to 50 rows each. `items()` walks all of them, fetching as it goes, and `rows()` gives only the page in hand:

```java
Response form = greyhounds.dogs.form("885873705");
for (Row run : form.items()) { ... }              // every run
for (Row run : form.items(100)) { ... }           // the last 100
for (Response page : form.pages()) { ... }        // page by page
```

Each page is one call.

## Errors

Every problem is a `GreyhoundException`, which is unchecked. It carries `status()`, `code()` and `requestId()`, and each kind is a class of its own inside it:

| Exception | When |
|---|---|
| `GreyhoundException.Authentication` | No key, or one the API does not know |
| `GreyhoundException.UpgradeRequired` | The endpoint or the day is outside the plan |
| `GreyhoundException.NotFound` | Nothing has that id |
| `GreyhoundException.NoResultYet` | The race has no result yet |
| `GreyhoundException.Validation` | A parameter is missing, malformed or unknown; the message names it |
| `GreyhoundException.RateLimited` | Too many calls this minute, and the retries ran out |
| `GreyhoundException.QuotaExceeded` | The calls the plan includes are spent |
| `GreyhoundException.Server` | Something went wrong on the API's side |
| `GreyhoundException.NoAnswer` | No answer came back |

```java
try {
    Row race = greyhounds.races.get("3901045645").data();
    System.out.println(race.text("track.name"));
} catch (GreyhoundException.NotFound e) {
    System.out.println("No such race");
} catch (GreyhoundException.UpgradeRequired e) {
    System.out.println(e.getMessage());
}
```

## Limits and retries

- Over the minute's limit, the client waits as long as the API asks, then tries again.
- Server errors and lost connections are tried twice more, with a growing wait.
- A spent quota, a bad request or a missing plan is thrown at once.
- `rateLimit()` on any answer holds the limits it reported, and `greyhounds.account.usage()` counts the calls of the day and the month.

The limits for each plan are on the [plans page](https://greyhoundapi.com/pricing).

## Settings

```java
GreyhoundAPI greyhounds = GreyhoundAPI.builder()
        .key("your key")                         // or GREYHOUNDAPI_KEY
        .timeout(Duration.ofSeconds(30))         // for one call
        .retries(2)
        .longestWait(Duration.ofSeconds(60))     // a longer wait is thrown instead
        .build();
```

`transport(...)` takes a sender of your own, for a proxy, another HTTP library, or tests with no network. One client can be shared between threads.

Any path can also be asked for directly: `greyhounds.get("/v1/dogs/{dog_id}/form", Map.of("dog_id", "885873705"))`.

## Questions

**Is there a free greyhound racing API?** Yes. A [free key](https://greyhoundapi.com) reads yesterday's results at every track, with no card.

**Which countries does it cover?** Great Britain (`GB`), Ireland (`IE`) and Australia (`AU`).

**Is there a version for another language?** Yes: [Python, JavaScript, PHP and Go](https://github.com/GreyhoundAPI/sdk).

**Does it work with Kotlin and Android?** With Kotlin on a server, yes. It uses Java's own HTTP client, which Android does not have, so an app there needs a `transport` of its own.

**Can an AI assistant use it?** Yes. The API has its own [MCP server](https://greyhoundapi.com/mcp) for Claude and other assistants.

**Something is wrong or missing.** For the data or your account, use the [support page](https://greyhoundapi.com/support). For this client, open an [issue](https://github.com/GreyhoundAPI/java-sdk/issues).

## Licence

The code is MIT licensed, see [LICENSE](LICENSE). The data is under the [API's terms](https://greyhoundapi.com/terms).
