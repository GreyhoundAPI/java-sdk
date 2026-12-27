package com.greyhoundapi;

import java.util.Map;

/** Tracks, and what a track does to a race. Reached as {@code greyhounds.tracks}. */
public final class Tracks {
    private final GreyhoundAPI client;

    Tracks(GreyhoundAPI client) { this.client = client; }

    /**
     * {@code GET /v1/tracks}: every track that raced in the last two weeks. Plan: Free.
     *
     * @param options any of {@code ids}, {@code region}
     */
    public Response list(Map<String, ?> options) {
        return client.get("/v1/tracks", GreyhoundAPI.with(options));
    }

    /** {@code GET /v1/tracks}: every track that raced in the last two weeks. Plan: Free. */
    public Response list() { return list(Map.of()); }

    /** {@code GET /v1/tracks/{track_id}}: one track: its distances, grades and place on the map. Plan: Free. */
    public Response get(String trackId) {
        return client.get("/v1/tracks/{track_id}", GreyhoundAPI.with(null, "track_id", trackId));
    }

    /**
     * {@code GET /v1/tracks/{track_id}/races}: the races at one track, by day and status. Plan: Free.
     *
     * @param options any of {@code date_from}, {@code date_to}, {@code status}, {@code cursor}, {@code limit}, {@code page}
     */
    public Response races(String trackId, Map<String, ?> options) {
        return client.get("/v1/tracks/{track_id}/races", GreyhoundAPI.with(options, "track_id", trackId));
    }

    /** {@code GET /v1/tracks/{track_id}/races}: the races at one track, by day and status. Plan: Free. */
    public Response races(String trackId) { return races(trackId, Map.of()); }

    /**
     * {@code GET /v1/tracks/{track_id}/races}: the races at one track, by day and status. Plan: Free.
     *
     * @param options any of {@code status}, {@code cursor}, {@code limit}, {@code page}
     */
    public Response races(String trackId, String dateFrom, String dateTo, Map<String, ?> options) {
        return client.get("/v1/tracks/{track_id}/races", GreyhoundAPI.with(options, "track_id", trackId, "date_from", dateFrom, "date_to", dateTo));
    }

    /** {@code GET /v1/tracks/{track_id}/races}: the races at one track, by day and status. Plan: Free. */
    public Response races(String trackId, String dateFrom, String dateTo) { return races(trackId, dateFrom, dateTo, Map.of()); }

    /**
     * {@code GET /v1/tracks/{track_id}/stats}: how often each trap wins at each distance, and the track records.
     * Plan: Free.
     */
    public Response stats(String trackId) {
        return client.get("/v1/tracks/{track_id}/stats", GreyhoundAPI.with(null, "track_id", trackId));
    }

    /**
     * {@code GET /v1/tracks/{track_id}/trap-history}: whether a trap wins more or less than it did, the last 90 days
     * beside the year before. Plan: Live.
     */
    public Response trapHistory(String trackId, int distanceM) {
        return client.get("/v1/tracks/{track_id}/trap-history", GreyhoundAPI.with(null, "track_id", trackId, "distance_m", distanceM));
    }
}
