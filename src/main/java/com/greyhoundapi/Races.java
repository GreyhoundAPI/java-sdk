package com.greyhoundapi;

import java.util.Map;

/** One race, from every side. Reached as {@code greyhounds.races}. */
public final class Races {
    private final GreyhoundAPI client;

    Races(GreyhoundAPI client) { this.client = client; }

    /**
     * {@code GET /v1/races}: races by date, country, track, grade, distance or status, those changed since a time, or
     * up to a list of them by {@code ids}. Plan: Free.
     *
     * @param options any of {@code ids}, {@code date_from}, {@code date_to}, {@code region}, {@code track_id}, {@code grade}, {@code distance_m}, {@code is_handicap}, {@code status}, {@code updated_since}, {@code cursor}, {@code limit}, {@code page}
     */
    public Response list(Map<String, ?> options) {
        return client.get("/v1/races", GreyhoundAPI.with(options));
    }

    /**
     * {@code GET /v1/races}: races by date, country, track, grade, distance or status, those changed since a time, or
     * up to a list of them by {@code ids}. Plan: Free.
     */
    public Response list() { return list(Map.of()); }

    /**
     * {@code GET /v1/races}: races by date, country, track, grade, distance or status, those changed since a time, or
     * up to a list of them by {@code ids}. Plan: Free.
     *
     * @param options any of {@code ids}, {@code region}, {@code track_id}, {@code grade}, {@code distance_m}, {@code is_handicap}, {@code status}, {@code updated_since}, {@code cursor}, {@code limit}, {@code page}
     */
    public Response list(String dateFrom, String dateTo, Map<String, ?> options) {
        return client.get("/v1/races", GreyhoundAPI.with(options, "date_from", dateFrom, "date_to", dateTo));
    }

    /**
     * {@code GET /v1/races}: races by date, country, track, grade, distance or status, those changed since a time, or
     * up to a list of them by {@code ids}. Plan: Free.
     */
    public Response list(String dateFrom, String dateTo) { return list(dateFrom, dateTo, Map.of()); }

    /**
     * {@code GET /v1/races/{race_id}}: one race in full: the track, grade, distance, going, runners and result. Plan:
     * Free.
     */
    public Response get(String raceId) {
        return client.get("/v1/races/{race_id}", GreyhoundAPI.with(null, "race_id", raceId));
    }

    /**
     * {@code GET /v1/races/{race_id}/runners}: only the runners of one race, with breeding, trainers, weights and
     * times. Plan: Free.
     */
    public Response runners(String raceId) {
        return client.get("/v1/races/{race_id}/runners", GreyhoundAPI.with(null, "race_id", raceId));
    }

    /**
     * {@code GET /v1/races/{race_id}/result}: the finishing order of one race, with sectionals, times, distances
     * beaten and dividends. Plan: Race Day.
     */
    public Response result(String raceId) {
        return client.get("/v1/races/{race_id}/result", GreyhoundAPI.with(null, "race_id", raceId));
    }

    /**
     * {@code GET /v1/races/{race_id}/status}: where a race stands: scheduled, off, complete, void or abandoned. Plan:
     * Race Day.
     */
    public Response status(String raceId) {
        return client.get("/v1/races/{race_id}/status", GreyhoundAPI.with(null, "race_id", raceId));
    }

    /**
     * {@code GET /v1/races/{race_id}/changes}: every change to a card or a result, oldest first: withdrawals,
     * reserves, traps and corrections. Plan: Race Day.
     *
     * @param options any of {@code since}
     */
    public Response changes(String raceId, Map<String, ?> options) {
        return client.get("/v1/races/{race_id}/changes", GreyhoundAPI.with(options, "race_id", raceId));
    }

    /**
     * {@code GET /v1/races/{race_id}/changes}: every change to a card or a result, oldest first: withdrawals,
     * reserves, traps and corrections. Plan: Race Day.
     */
    public Response changes(String raceId) { return changes(raceId, Map.of()); }

    /**
     * {@code GET /v1/races/{race_id}/weather}: the weather at the track in the hour of the race, and the rain before
     * it. Plan: Live.
     */
    public Response weather(String raceId) {
        return client.get("/v1/races/{race_id}/weather", GreyhoundAPI.with(null, "race_id", raceId));
    }

    /**
     * {@code GET /v1/races/{race_id}/next-runs}: how the dogs of one race have run since, and whether more of them
     * won than is usual. Plan: Live.
     *
     * @param options any of {@code as_of}
     */
    public Response nextRuns(String raceId, Map<String, ?> options) {
        return client.get("/v1/races/{race_id}/next-runs", GreyhoundAPI.with(options, "race_id", raceId));
    }

    /**
     * {@code GET /v1/races/{race_id}/next-runs}: how the dogs of one race have run since, and whether more of them
     * won than is usual. Plan: Live.
     */
    public Response nextRuns(String raceId) { return nextRuns(raceId, Map.of()); }

    /**
     * {@code GET /v1/races/{race_id}/form}: the card with the latest runs of every dog. Plan: Live Plus.
     *
     * @param options any of {@code runs}
     */
    public Response form(String raceId, Map<String, ?> options) {
        return client.get("/v1/races/{race_id}/form", GreyhoundAPI.with(options, "race_id", raceId));
    }

    /** {@code GET /v1/races/{race_id}/form}: the card with the latest runs of every dog. Plan: Live Plus. */
    public Response form(String raceId) { return form(raceId, Map.of()); }

    /**
     * {@code GET /v1/races/{race_id}/field}: the whole field side by side: record here, record in the grade, days off
     * and the draw. Plan: Live Plus.
     */
    public Response field(String raceId) {
        return client.get("/v1/races/{race_id}/field", GreyhoundAPI.with(null, "race_id", raceId));
    }

    /**
     * {@code GET /v1/races/{race_id}/pace}: the early speed of each runner at this track and distance. Plan: Live
     * Plus.
     */
    public Response pace(String raceId) {
        return client.get("/v1/races/{race_id}/pace", GreyhoundAPI.with(null, "race_id", raceId));
    }

    /**
     * {@code GET /v1/races/{race_id}/conditions}: how each trap does at this track and distance, and what a winning
     * time looks like. Plan: Live Plus.
     */
    public Response conditions(String raceId) {
        return client.get("/v1/races/{race_id}/conditions", GreyhoundAPI.with(null, "race_id", raceId));
    }

    /** {@code GET /v1/races/{race_id}/analysis}: conditions and early speed in one answer. Plan: Live Plus. */
    public Response analysis(String raceId) {
        return client.get("/v1/races/{race_id}/analysis", GreyhoundAPI.with(null, "race_id", raceId));
    }

    /**
     * {@code GET /v1/races/{race_id}/precedents}: earlier races run under the same conditions, and what happened in
     * them. Plan: Live Plus.
     *
     * @param options any of {@code limit}
     */
    public Response precedents(String raceId, Map<String, ?> options) {
        return client.get("/v1/races/{race_id}/precedents", GreyhoundAPI.with(options, "race_id", raceId));
    }

    /**
     * {@code GET /v1/races/{race_id}/precedents}: earlier races run under the same conditions, and what happened in
     * them. Plan: Live Plus.
     */
    public Response precedents(String raceId) { return precedents(raceId, Map.of()); }

    /** {@code GET /v1/races/{race_id}/comments}: how each dog ran, as events and as one line. Plan: Live Plus. */
    public Response comments(String raceId) {
        return client.get("/v1/races/{race_id}/comments", GreyhoundAPI.with(null, "race_id", raceId));
    }

    /**
     * {@code GET /v1/races/{race_id}/writeup}: the written preview and report of a race, with a line for every
     * runner. Plan: Live Plus.
     */
    public Response writeup(String raceId) {
        return client.get("/v1/races/{race_id}/writeup", GreyhoundAPI.with(null, "race_id", raceId));
    }
}
