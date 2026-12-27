package com.greyhoundapi;

import java.util.Map;

/** Races to come. Reached as {@code greyhounds.racecards}. */
public final class Racecards {
    private final GreyhoundAPI client;

    Racecards(GreyhoundAPI client) { this.client = client; }

    /**
     * {@code GET /v1/racecards/today}: every card of today, with its runners. Plan: Race Day.
     *
     * @param options any of {@code region}, {@code track_id}, {@code grade}, {@code distance_m}, {@code summary},
     * {@code cursor}, {@code limit}, {@code page}
     */
    public Response today(Map<String, ?> options) {
        return client.get("/v1/racecards/today", GreyhoundAPI.with(options));
    }

    /** {@code GET /v1/racecards/today}: every card of today, with its runners. Plan: Race Day. */
    public Response today() { return today(Map.of()); }

    /**
     * {@code GET /v1/racecards/upcoming}: the races of the next hours. Plan: Race Day.
     *
     * @param options any of {@code hours}, {@code region}, {@code track_id}, {@code grade}, {@code dog_id}, {@code trainer_id}, {@code cursor}, {@code limit}, {@code page}
     */
    public Response upcoming(Map<String, ?> options) {
        return client.get("/v1/racecards/upcoming", GreyhoundAPI.with(options));
    }

    /** {@code GET /v1/racecards/upcoming}: the races of the next hours. Plan: Race Day. */
    public Response upcoming() { return upcoming(Map.of()); }
}
