package com.greyhoundapi;

import java.util.Map;

/** Races already run. Reached as {@code greyhounds.results}. */
public final class Results {
    private final GreyhoundAPI client;

    Results(GreyhoundAPI client) { this.client = client; }

    /**
     * {@code GET /v1/results/yesterday}: every race run yesterday, newest first, with the finishing order, prices and
     * times. Plan: Free.
     *
     * @param options any of {@code region}, {@code track_id}, {@code cursor}, {@code limit}, {@code page}
     */
    public Response yesterday(Map<String, ?> options) {
        return client.get("/v1/results/yesterday", GreyhoundAPI.with(options));
    }

    /**
     * {@code GET /v1/results/yesterday}: every race run yesterday, newest first, with the finishing order, prices and
     * times. Plan: Free.
     */
    public Response yesterday() { return yesterday(Map.of()); }

    /**
     * {@code GET /v1/results/today}: every race finished today, newest first. Plan: Race Day.
     *
     * @param options any of {@code region}, {@code track_id}, {@code cursor}, {@code limit}, {@code page}
     */
    public Response today(Map<String, ?> options) {
        return client.get("/v1/results/today", GreyhoundAPI.with(options));
    }

    /** {@code GET /v1/results/today}: every race finished today, newest first. Plan: Race Day. */
    public Response today() { return today(Map.of()); }

    /**
     * {@code GET /v1/results/latest}: results in the order they arrived, for keeping a copy up to date. Plan: Race
     * Day.
     *
     * @param options any of {@code since}, {@code region}, {@code cursor}, {@code limit}, {@code page}
     */
    public Response latest(Map<String, ?> options) {
        return client.get("/v1/results/latest", GreyhoundAPI.with(options));
    }

    /**
     * {@code GET /v1/results/latest}: results in the order they arrived, for keeping a copy up to date. Plan: Race
     * Day.
     */
    public Response latest() { return latest(Map.of()); }

    /**
     * {@code GET /v1/results}: results by date, country, track, grade, distance, dog, trainer, winning trap, going
     * and more. Plan: Live.
     *
     * @param options any of {@code ids}, {@code date_from}, {@code date_to}, {@code region}, {@code track_id}, {@code grade}, {@code distance_m}, {@code dog_id}, {@code trainer_id}, {@code owner_id}, {@code winner_trap}, {@code winner_sp_min}, {@code winner_sp_max}, {@code going}, {@code winner_comment}, {@code comment_place}, {@code cursor}, {@code limit}, {@code page}
     */
    public Response search(Map<String, ?> options) {
        return client.get("/v1/results", GreyhoundAPI.with(options));
    }

    /**
     * {@code GET /v1/results}: results by date, country, track, grade, distance, dog, trainer, winning trap, going
     * and more. Plan: Live.
     */
    public Response search() { return search(Map.of()); }

    /**
     * {@code GET /v1/results}: results by date, country, track, grade, distance, dog, trainer, winning trap, going
     * and more. Plan: Live.
     *
     * @param options any of {@code ids}, {@code region}, {@code track_id}, {@code grade}, {@code distance_m}, {@code dog_id}, {@code trainer_id}, {@code owner_id}, {@code winner_trap}, {@code winner_sp_min}, {@code winner_sp_max}, {@code going}, {@code winner_comment}, {@code comment_place}, {@code cursor}, {@code limit},
     * {@code page}
     */
    public Response search(String dateFrom, String dateTo, Map<String, ?> options) {
        return client.get("/v1/results", GreyhoundAPI.with(options, "date_from", dateFrom, "date_to", dateTo));
    }

    /**
     * {@code GET /v1/results}: results by date, country, track, grade, distance, dog, trainer, winning trap, going
     * and more. Plan: Live.
     */
    public Response search(String dateFrom, String dateTo) { return search(dateFrom, dateTo, Map.of()); }

    /**
     * {@code GET /v1/results/breakdown}: every race counted one way: by winning trap, price, going, month, track,
     * distance, days off and more. Plan: Live.
     *
     * @param options any of {@code span}, {@code month_from}, {@code month_to}, {@code with_months}, {@code region},
     * {@code track_id}, {@code distance_m}, {@code going}, {@code runners}, {@code grade}, {@code winner_trap},
     * {@code winner_price}, {@code favourite}, {@code time_of_day}, {@code layoff}, {@code sex}, {@code last_run},
     * {@code runner_price}
     */
    public Response breakdown(String by, Map<String, ?> options) {
        return client.get("/v1/results/breakdown", GreyhoundAPI.with(options, "by", by));
    }

    /**
     * {@code GET /v1/results/breakdown}: every race counted one way: by winning trap, price, going, month, track,
     * distance, days off and more. Plan: Live.
     */
    public Response breakdown(String by) { return breakdown(by, Map.of()); }
}
