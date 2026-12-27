package com.greyhoundapi;

import java.util.Map;

/** Starting prices and exchange prices. Reached as {@code greyhounds.prices}. */
public final class Prices {
    private final GreyhoundAPI client;

    Prices(GreyhoundAPI client) { this.client = client; }

    /**
     * {@code GET /v1/races/{race_id}/market}: the starting price of every runner, with the last prices before the
     * start. Plan: Race Day.
     */
    public Response race(String raceId) {
        return client.get("/v1/races/{race_id}/market", GreyhoundAPI.with(null, "race_id", raceId));
    }

    /**
     * {@code GET /v1/races/{race_id}/market/history}: the price of every runner through the last three minutes before
     * the start. Plan: Live.
     *
     * @param options any of {@code seconds_before_off}, {@code dog_id}, {@code from}, {@code to}, {@code cursor},
     * {@code limit}
     */
    public Response history(String raceId, Map<String, ?> options) {
        return client.get("/v1/races/{race_id}/market/history", GreyhoundAPI.with(options, "race_id", raceId));
    }

    /**
     * {@code GET /v1/races/{race_id}/market/history}: the price of every runner through the last three minutes before
     * the start. Plan: Live.
     */
    public Response history(String raceId) { return history(raceId, Map.of()); }

    /**
     * {@code GET /v1/markets}: the prices of every runner in the races about to start. Plan: Race Day.
     *
     * @param options any of {@code minutes_to_off}, {@code ids}, {@code region}, {@code changed_since}, {@code cursor}, {@code limit}
     */
    public Response now(Map<String, ?> options) {
        return client.get("/v1/markets", GreyhoundAPI.with(options));
    }

    /** {@code GET /v1/markets}: the prices of every runner in the races about to start. Plan: Race Day. */
    public Response now() { return now(Map.of()); }
}
