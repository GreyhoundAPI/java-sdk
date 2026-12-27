package com.greyhoundapi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;

class GreyhoundAPITest {
    /** Answers what it is told to, and keeps what it was asked. No network and no key. */
    static final class Fake implements Transport {
        final Deque<Object> answers = new ArrayDeque<>();
        final List<String> asked = new ArrayList<>();
        final List<Map<String, String>> headers = new ArrayList<>();
        String body;

        Fake say(int status, String text, String... h) {
            Map<String, String> m = new java.util.HashMap<>();
            for (int i = 0; i < h.length; i += 2) m.put(h[i], h[i + 1]);
            answers.add(new Result(status, m, text.getBytes(StandardCharsets.UTF_8)));
            return this;
        }

        @Override public Result send(String method, String url, Map<String, String> h, byte[] b) throws IOException {
            asked.add(method + " " + url.replace(GreyhoundAPI.BASE_URL, ""));
            headers.add(h);
            body = b == null ? null : new String(b, StandardCharsets.UTF_8);
            Object a = answers.isEmpty() ? new Result(200, null, "{\"data\":[],\"meta\":{}}".getBytes(StandardCharsets.UTF_8)) : answers.poll();
            if (a instanceof IOException) throw (IOException) a;
            return (Result) a;
        }
    }

    final Fake fake = new Fake();
    final GreyhoundAPI client = GreyhoundAPI.builder().key("test-key").longestWait(Duration.ofSeconds(2)).transport(fake).build();

    void asks(String wanted, Supplier<Response> call) {
        fake.asked.clear();
        call.get();
        assertEquals(wanted, fake.asked.get(0));
    }

    @Test void everyMethodAsksForItsOwnAddress() {
        asks("GET /v1/results/yesterday", () -> client.results.yesterday());
        asks("GET /v1/results/yesterday?region=7", () -> client.results.yesterday(Map.of("region", 7)));
        asks("GET /v1/results/today", () -> client.results.today());
        asks("GET /v1/results/today?region=7", () -> client.results.today(Map.of("region", 7)));
        asks("GET /v1/results/latest", () -> client.results.latest());
        asks("GET /v1/results/latest?since=7", () -> client.results.latest(Map.of("since", 7)));
        asks("GET /v1/results", () -> client.results.search());
        asks("GET /v1/results?ids=7", () -> client.results.search(Map.of("ids", 7)));
        asks("GET /v1/results?date_from=date_from%2Fx&date_to=date_to%2Fx", () -> client.results.search("date_from/x", "date_to/x"));
        asks("GET /v1/results?date_from=date_from%2Fx&date_to=date_to%2Fx&ids=7", () -> client.results.search("date_from/x", "date_to/x", Map.of("ids", 7)));
        asks("GET /v1/results/breakdown?by=by%2Fx", () -> client.results.breakdown("by/x"));
        asks("GET /v1/results/breakdown?by=by%2Fx&span=7", () -> client.results.breakdown("by/x", Map.of("span", 7)));
        asks("GET /v1/racecards/today", () -> client.racecards.today());
        asks("GET /v1/racecards/today?region=7", () -> client.racecards.today(Map.of("region", 7)));
        asks("GET /v1/racecards/upcoming", () -> client.racecards.upcoming());
        asks("GET /v1/racecards/upcoming?hours=7", () -> client.racecards.upcoming(Map.of("hours", 7)));
        asks("GET /v1/races", () -> client.races.list());
        asks("GET /v1/races?ids=7", () -> client.races.list(Map.of("ids", 7)));
        asks("GET /v1/races?date_from=date_from%2Fx&date_to=date_to%2Fx", () -> client.races.list("date_from/x", "date_to/x"));
        asks("GET /v1/races?date_from=date_from%2Fx&date_to=date_to%2Fx&ids=7", () -> client.races.list("date_from/x", "date_to/x", Map.of("ids", 7)));
        asks("GET /v1/races/race_id%2Fx", () -> client.races.get("race_id/x"));
        asks("GET /v1/races/race_id%2Fx/runners", () -> client.races.runners("race_id/x"));
        asks("GET /v1/races/race_id%2Fx/result", () -> client.races.result("race_id/x"));
        asks("GET /v1/races/race_id%2Fx/status", () -> client.races.status("race_id/x"));
        asks("GET /v1/races/race_id%2Fx/changes", () -> client.races.changes("race_id/x"));
        asks("GET /v1/races/race_id%2Fx/changes?since=7", () -> client.races.changes("race_id/x", Map.of("since", 7)));
        asks("GET /v1/races/race_id%2Fx/weather", () -> client.races.weather("race_id/x"));
        asks("GET /v1/races/race_id%2Fx/next-runs", () -> client.races.nextRuns("race_id/x"));
        asks("GET /v1/races/race_id%2Fx/next-runs?as_of=7", () -> client.races.nextRuns("race_id/x", Map.of("as_of", 7)));
        asks("GET /v1/races/race_id%2Fx/form", () -> client.races.form("race_id/x"));
        asks("GET /v1/races/race_id%2Fx/form?runs=7", () -> client.races.form("race_id/x", Map.of("runs", 7)));
        asks("GET /v1/races/race_id%2Fx/field", () -> client.races.field("race_id/x"));
        asks("GET /v1/races/race_id%2Fx/pace", () -> client.races.pace("race_id/x"));
        asks("GET /v1/races/race_id%2Fx/conditions", () -> client.races.conditions("race_id/x"));
        asks("GET /v1/races/race_id%2Fx/analysis", () -> client.races.analysis("race_id/x"));
        asks("GET /v1/races/race_id%2Fx/precedents", () -> client.races.precedents("race_id/x"));
        asks("GET /v1/races/race_id%2Fx/precedents?limit=7", () -> client.races.precedents("race_id/x", Map.of("limit", 7)));
        asks("GET /v1/races/race_id%2Fx/comments", () -> client.races.comments("race_id/x"));
        asks("GET /v1/races/race_id%2Fx/writeup", () -> client.races.writeup("race_id/x"));
        asks("GET /v1/meetings", () -> client.meetings.list());
        asks("GET /v1/meetings?date=7", () -> client.meetings.list(Map.of("date", 7)));
        asks("GET /v1/meetings/today", () -> client.meetings.today());
        asks("GET /v1/meetings/today?region=7", () -> client.meetings.today(Map.of("region", 7)));
        asks("GET /v1/meetings/calendar", () -> client.meetings.calendar());
        asks("GET /v1/meetings/calendar?date_from=7", () -> client.meetings.calendar(Map.of("date_from", 7)));
        asks("GET /v1/meetings/meeting_id%2Fx", () -> client.meetings.get("meeting_id/x"));
        asks("GET /v1/meetings/meeting_id%2Fx/analysis", () -> client.meetings.analysis("meeting_id/x"));
        asks("GET /v1/dogs/search", () -> client.dogs.search());
        asks("GET /v1/dogs/search?ids=7", () -> client.dogs.search(Map.of("ids", 7)));
        asks("GET /v1/dogs/search?name=name%2Fx", () -> client.dogs.search("name/x"));
        asks("GET /v1/dogs/search?name=name%2Fx&ids=7", () -> client.dogs.search("name/x", Map.of("ids", 7)));
        asks("GET /v1/dogs/dog_id%2Fx", () -> client.dogs.get("dog_id/x"));
        asks("GET /v1/dogs/dog_id%2Fx/form", () -> client.dogs.form("dog_id/x"));
        asks("GET /v1/dogs/dog_id%2Fx/form?cursor=7", () -> client.dogs.form("dog_id/x", Map.of("cursor", 7)));
        asks("GET /v1/dogs/dog_id%2Fx/trials", () -> client.dogs.trials("dog_id/x"));
        asks("GET /v1/dogs/dog_id%2Fx/trials?cursor=7", () -> client.dogs.trials("dog_id/x", Map.of("cursor", 7)));
        asks("GET /v1/dogs/dog_id%2Fx/entries", () -> client.dogs.entries("dog_id/x"));
        asks("GET /v1/dogs/dog_id%2Fx/head-to-head/rival_id%2Fx", () -> client.dogs.headToHead("dog_id/x", "rival_id/x"));
        asks("GET /v1/dogs/dog_id%2Fx/stats", () -> client.dogs.stats("dog_id/x"));
        asks("GET /v1/dogs/dog_id%2Fx/stats?track_id=7", () -> client.dogs.stats("dog_id/x", Map.of("track_id", 7)));
        asks("GET /v1/dogs/dog_id%2Fx/trend", () -> client.dogs.trend("dog_id/x"));
        asks("GET /v1/dogs/dog_id%2Fx/trend?track_id=7", () -> client.dogs.trend("dog_id/x", Map.of("track_id", 7)));
        asks("GET /v1/dogs/dog_id%2Fx/layoff", () -> client.dogs.layoff("dog_id/x"));
        asks("GET /v1/dogs/dog_id%2Fx/pace", () -> client.dogs.pace("dog_id/x"));
        asks("GET /v1/dogs/dog_id%2Fx/prices", () -> client.dogs.prices("dog_id/x"));
        asks("GET /v1/dogs/dog_id%2Fx/prices?cursor=7", () -> client.dogs.prices("dog_id/x", Map.of("cursor", 7)));
        asks("GET /v1/trainers/search?name=name%2Fx", () -> client.trainers.search("name/x"));
        asks("GET /v1/trainers/search?name=name%2Fx&cursor=7", () -> client.trainers.search("name/x", Map.of("cursor", 7)));
        asks("GET /v1/trainers/trainer_id%2Fx", () -> client.trainers.get("trainer_id/x"));
        asks("GET /v1/trainers/trainer_id%2Fx/runners", () -> client.trainers.runners("trainer_id/x"));
        asks("GET /v1/trainers/trainer_id%2Fx/runners?region=7", () -> client.trainers.runners("trainer_id/x", Map.of("region", 7)));
        asks("GET /v1/trainers/trainer_id%2Fx/results", () -> client.trainers.results("trainer_id/x"));
        asks("GET /v1/trainers/trainer_id%2Fx/results?date_from=7", () -> client.trainers.results("trainer_id/x", Map.of("date_from", 7)));
        asks("GET /v1/trainers/trainer_id%2Fx/results?date_from=date_from%2Fx&date_to=date_to%2Fx", () -> client.trainers.results("trainer_id/x", "date_from/x", "date_to/x"));
        asks("GET /v1/trainers/trainer_id%2Fx/results?date_from=date_from%2Fx&date_to=date_to%2Fx&cursor=7", () -> client.trainers.results("trainer_id/x", "date_from/x", "date_to/x", Map.of("cursor", 7)));
        asks("GET /v1/trainers/trainer_id%2Fx/stats", () -> client.trainers.stats("trainer_id/x"));
        asks("GET /v1/trainers/trainer_id%2Fx/stats?months=7", () -> client.trainers.stats("trainer_id/x", Map.of("months", 7)));
        asks("GET /v1/owners/search?name=name%2Fx", () -> client.owners.search("name/x"));
        asks("GET /v1/owners/search?name=name%2Fx&cursor=7", () -> client.owners.search("name/x", Map.of("cursor", 7)));
        asks("GET /v1/owners/owner_id%2Fx", () -> client.owners.get("owner_id/x"));
        asks("GET /v1/owners/owner_id%2Fx/stats", () -> client.owners.stats("owner_id/x"));
        asks("GET /v1/owners/owner_id%2Fx/stats?months=7", () -> client.owners.stats("owner_id/x", Map.of("months", 7)));
        asks("GET /v1/tracks", () -> client.tracks.list());
        asks("GET /v1/tracks?ids=7", () -> client.tracks.list(Map.of("ids", 7)));
        asks("GET /v1/tracks/track_id%2Fx", () -> client.tracks.get("track_id/x"));
        asks("GET /v1/tracks/track_id%2Fx/races", () -> client.tracks.races("track_id/x"));
        asks("GET /v1/tracks/track_id%2Fx/races?date_from=7", () -> client.tracks.races("track_id/x", Map.of("date_from", 7)));
        asks("GET /v1/tracks/track_id%2Fx/races?date_from=date_from%2Fx&date_to=date_to%2Fx", () -> client.tracks.races("track_id/x", "date_from/x", "date_to/x"));
        asks("GET /v1/tracks/track_id%2Fx/races?date_from=date_from%2Fx&date_to=date_to%2Fx&status=7", () -> client.tracks.races("track_id/x", "date_from/x", "date_to/x", Map.of("status", 7)));
        asks("GET /v1/tracks/track_id%2Fx/stats", () -> client.tracks.stats("track_id/x"));
        asks("GET /v1/tracks/track_id%2Fx/trap-history?distance_m=2026", () -> client.tracks.trapHistory("track_id/x", 2026));
        asks("GET /v1/sires", () -> client.sires.list());
        asks("GET /v1/sires?name=7", () -> client.sires.list(Map.of("name", 7)));
        asks("GET /v1/sires/sire_id%2Fx/stats", () -> client.sires.stats("sire_id/x"));
        asks("GET /v1/sires/sire_id%2Fx/progeny", () -> client.sires.progeny("sire_id/x"));
        asks("GET /v1/sires/sire_id%2Fx/progeny?cursor=7", () -> client.sires.progeny("sire_id/x", Map.of("cursor", 7)));
        asks("GET /v1/dams", () -> client.dams.list());
        asks("GET /v1/dams?name=7", () -> client.dams.list(Map.of("name", 7)));
        asks("GET /v1/dams/dam_id%2Fx/stats", () -> client.dams.stats("dam_id/x"));
        asks("GET /v1/dams/dam_id%2Fx/progeny", () -> client.dams.progeny("dam_id/x"));
        asks("GET /v1/dams/dam_id%2Fx/progeny?cursor=7", () -> client.dams.progeny("dam_id/x", Map.of("cursor", 7)));
        asks("GET /v1/races/race_id%2Fx/market", () -> client.prices.race("race_id/x"));
        asks("GET /v1/races/race_id%2Fx/market/history", () -> client.prices.history("race_id/x"));
        asks("GET /v1/races/race_id%2Fx/market/history?seconds_before_off=7", () -> client.prices.history("race_id/x", Map.of("seconds_before_off", 7)));
        asks("GET /v1/markets", () -> client.prices.now());
        asks("GET /v1/markets?minutes_to_off=7", () -> client.prices.now(Map.of("minutes_to_off", 7)));
        asks("GET /v1/writeups/upcoming", () -> client.writeups.upcoming());
        asks("GET /v1/writeups/upcoming?hours=7", () -> client.writeups.upcoming(Map.of("hours", 7)));
        asks("GET /v1/writeups/results", () -> client.writeups.results());
        asks("GET /v1/writeups/results?hours=7", () -> client.writeups.results(Map.of("hours", 7)));
        asks("GET /v1/comments/vocabulary", () -> client.writeups.vocabulary());
        asks("GET /v1/reference", () -> client.reference.values());
        asks("GET /v1/coverage", () -> client.reference.coverage());
        asks("GET /v1/coverage?date=7", () -> client.reference.coverage(Map.of("date", 7)));
        asks("GET /v1/archive", () -> client.reference.archive());
        asks("GET /v1/archive?region=7", () -> client.reference.archive(Map.of("region", 7)));
        asks("GET /v1/status", () -> client.reference.status());
        asks("GET /v1/usage", () -> client.account.usage());
    }

    @Test void idsLargerThanAnIntAreKeptWhole() {
        fake.say(200, "{\"data\":[{\"dog_id\":2765720978}]}");
        Row row = client.races.list(Map.of("ids", List.of(2765720978L, "1237493697"))).rows().get(0);
        assertEquals("GET /v1/races?ids=2765720978%2C1237493697", fake.asked.get(0));
        assertEquals("2765720978", row.text("dog_id"));
        assertEquals(Long.valueOf(2765720978L), row.whole("dog_id"));
    }

    @Test void aRaceWithNoResultYetHasAKindOfItsOwn() {
        fake.say(409, "{\"error\":{\"code\":\"result_not_available\",\"message\":\"Not yet.\"}}");
        assertThrows(GreyhoundException.NoResultYet.class, () -> client.races.nextRuns("5"));
        assertEquals(1, fake.asked.size());
    }

    @Test void theKeyGoesInAHeader() {
        client.get("/v1/anything");
        assertEquals("test-key", fake.headers.get(0).get("X-API-Key"));
        assertFalse(fake.asked.get(0).contains("test-key"));
        assertFalse(client.toString().contains("test-key"));
    }

    @Test void theKeyIsNeededAndNeverSentInTheOpen() {
        assertThrows(IllegalArgumentException.class, () -> new GreyhoundAPI("  "));
        assertThrows(IllegalArgumentException.class, () -> GreyhoundAPI.builder().key("k").baseUrl("http://example.com").build());
        assertThrows(IllegalArgumentException.class, () -> GreyhoundAPI.builder().key("k").baseUrl("http://localhost.example.com").build());
    }

    @Test void aMissingIdIsSaidBeforeAnythingIsSent() {
        assertThrows(IllegalArgumentException.class, () -> client.get("/v1/x/{id}"));
        assertThrows(IllegalArgumentException.class, () -> client.get("/v1/x/{id}", Map.of("id", " ")));
        assertTrue(fake.asked.isEmpty());
    }

    @Test void fieldsAreReadByName() {
        fake.say(200, "{\"data\":{\"name\":\"Zo\\u00eb \\\"Z\\\"\",\"age\":31,\"avg\":98.5,\"live\":true,\"gone\":null,\"in\":{\"list\":[{\"a\":1},{\"a\":2}]}},\"meta\":{\"request_id\":\"r1\"}}", "x-ratelimit-remaining", "59");
        Response r = client.get("/v1/x");
        Row d = r.data();
        assertEquals("Zoë \"Z\"", d.text("name"));
        assertEquals(Long.valueOf(31), d.whole("age"));
        assertEquals(Double.valueOf(98.5), d.decimal("avg"));
        assertEquals(Long.valueOf(2), d.whole("in.list.1.a"));
        assertEquals(Long.valueOf(2), Long.valueOf(d.rows("in.list").size()));
        assertTrue(d.flag("live") && !d.has("gone") && d.has("age"));
        assertTrue(d.text("nowhere.at.all") == null && d.whole("name") == null && d.decimal("gone") == null && d.text("in.list.9.a") == null);
        assertTrue(d.row("nowhere").isEmpty() && d.rows("name").isEmpty() && r.rows().isEmpty());
        assertEquals("r1", r.requestId());
        assertEquals(Long.valueOf(59), r.rateLimit().remaining());
        assertTrue(r.rateLimit().limit() == null);
        assertEquals(d.toString(), Row.of(Json.parse(d.toString())).toString());
    }

    @Test void listsPageThemselves() {
        fake.say(200, "{\"data\":[{\"n\":1},{\"n\":2}],\"meta\":{\"next_cursor\":\"c/2\"}}").say(200, "{\"data\":[{\"n\":3}],\"meta\":{\"next_cursor\":null}}");
        StringBuilder got = new StringBuilder();
        for (Row r : client.get("/v1/x", Map.of("limit", 2, "page", 1)).items()) got.append(r.whole("n"));
        assertEquals("123", got.toString());
        assertEquals("GET /v1/x?limit=2&cursor=c%2F2", fake.asked.get(1));
    }

    @Test void noPageIsFetchedBeyondWhatIsWanted() {
        fake.say(200, "{\"data\":[{\"n\":1},{\"n\":2}],\"meta\":{\"next_cursor\":\"c\"}}");
        int n = 0;
        for (Row r : client.get("/v1/x").items(2)) n++;
        assertEquals(2, n);
        assertEquals(1, fake.asked.size());
    }

    @Test void aCursorThatStandsStillEndsTheWalk() {
        for (int i = 0; i < 5; i++) fake.say(200, "{\"data\":[],\"meta\":{\"next_cursor\":\"same\"}}");
        int pages = 0;
        for (Response r : client.get("/v1/x").pages()) pages++;
        assertEquals(1, pages);
        assertEquals(2, fake.asked.size());
    }

    @Test void anAnswerCanSayThatItIsTheLast() {
        fake.say(200, "{\"data\":[{\"n\":1}],\"meta\":{\"next_cursor\":\"keep\",\"has_more\":false}}");
        Response r = client.get("/v1/x");
        assertTrue(!r.hasMore() && r.nextPage() == null);
        assertEquals("keep", r.nextCursor());
    }

    @Test void everyProblemHasItsOwnKind() {
        fake.say(401, "{\"error\":{\"code\":\"unknown_key\",\"message\":\"No.\"}}").say(402, "{\"error\":{\"code\":\"upgrade_required\",\"message\":\"Bigger plan.\",\"plan_needed\":\"pro\",\"request_id\":\"r9\"}}")
            .say(404, "{}").say(400, "<html>").say(302, "").say(200, "not json");
        assertThrows(GreyhoundException.Authentication.class, () -> client.get("/v1/x"));
        GreyhoundException.UpgradeRequired e = assertThrows(GreyhoundException.UpgradeRequired.class, () -> client.get("/v1/x"));
        assertEquals("pro r9 Bigger plan. (request r9)", e.planNeeded() + " " + e.requestId() + " " + e.getMessage());
        assertEquals("http_404", assertThrows(GreyhoundException.NotFound.class, () -> client.get("/v1/x")).code());
        assertThrows(GreyhoundException.Validation.class, () -> client.get("/v1/x"));
        assertEquals(302, assertThrows(GreyhoundException.class, () -> client.get("/v1/x")).status());
        assertEquals("bad_answer", assertThrows(GreyhoundException.class, () -> client.get("/v1/x")).code());
        assertEquals(6, fake.asked.size());
    }

    @Test void whatIsTriedAgain() {
        fake.say(429, "{\"error\":{\"code\":\"rate_limited\",\"message\":\"Wait.\"}}", "retry-after", "0").say(503, "{}", "retry-after", "0").say(200, "{\"data\":{\"ok\":true}}");
        assertTrue(client.get("/v1/x").data().flag("ok"));
        fake.answers.add(new IOException("gone"));
        assertTrue(client.get("/v1/x").rows().isEmpty());
        assertEquals(5, fake.asked.size());
    }

    @Test void whatIsNotTriedAgain() {
        fake.say(429, "{\"error\":{\"code\":\"quota_exceeded\",\"message\":\"Used up.\"}}", "retry-after", "0").say(429, "{\"error\":{\"code\":\"rate_limited\",\"message\":\"Wait.\"}}", "retry-after", "41").say(500, "{}", "retry-after", "0");
        assertThrows(GreyhoundException.QuotaExceeded.class, () -> client.get("/v1/x"));
        assertEquals(Long.valueOf(41), assertThrows(GreyhoundException.RateLimited.class, () -> client.get("/v1/x")).retryAfter());
        assertThrows(GreyhoundException.Server.class, () -> client.request("POST", "/v1/x", Map.of(), Map.of("a", Arrays.asList("b", null)), "cursor"));
        assertEquals(3, fake.asked.size());
        assertEquals("{\"a\":[\"b\",null]}", fake.body);
    }

    @Test void aTextCutShortIsAnErrorOfOurs() {
        for (String s : new String[] {"", "{", "[1,", "\"a", "\"a\\", "\"\\u00", "{\"a\"", "nul", "1 2"}) assertThrows(IllegalArgumentException.class, () -> Json.parse(s));
        assertEquals("[1,-2.5,\"\\t\",{}]", Json.write(Json.parse(" [ 1 , -2.5 , \"\\t\" , { } ] ")));
    }
}
