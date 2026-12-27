package com.greyhoundapi;

import java.util.Map;

/** Trainers: record, runners and results. Reached as {@code greyhounds.trainers}. */
public final class Trainers {
    private final GreyhoundAPI client;

    Trainers(GreyhoundAPI client) { this.client = client; }

    /**
     * {@code GET /v1/trainers/search}: trainers by name. Plan: Live.
     *
     * @param options any of {@code cursor}, {@code limit}
     */
    public Response search(String name, Map<String, ?> options) {
        return client.get("/v1/trainers/search", GreyhoundAPI.with(options, "name", name));
    }

    /** {@code GET /v1/trainers/search}: trainers by name. Plan: Live. */
    public Response search(String name) { return search(name, Map.of()); }

    /** {@code GET /v1/trainers/{trainer_id}}: one trainer, with runners and wins over the last 12 months. Plan: Live. */
    public Response get(String trainerId) {
        return client.get("/v1/trainers/{trainer_id}", GreyhoundAPI.with(null, "trainer_id", trainerId));
    }

    /**
     * {@code GET /v1/trainers/{trainer_id}/runners}: every coming runner of a trainer. Plan: Live.
     *
     * @param options any of {@code region}, {@code cursor}, {@code limit}
     */
    public Response runners(String trainerId, Map<String, ?> options) {
        return client.get("/v1/trainers/{trainer_id}/runners", GreyhoundAPI.with(options, "trainer_id", trainerId));
    }

    /** {@code GET /v1/trainers/{trainer_id}/runners}: every coming runner of a trainer. Plan: Live. */
    public Response runners(String trainerId) { return runners(trainerId, Map.of()); }

    /**
     * {@code GET /v1/trainers/{trainer_id}/results}: the results of a trainer, newest first. Plan: Live.
     *
     * @param options any of {@code date_from}, {@code date_to}, {@code cursor}, {@code limit}
     */
    public Response results(String trainerId, Map<String, ?> options) {
        return client.get("/v1/trainers/{trainer_id}/results", GreyhoundAPI.with(options, "trainer_id", trainerId));
    }

    /** {@code GET /v1/trainers/{trainer_id}/results}: the results of a trainer, newest first. Plan: Live. */
    public Response results(String trainerId) { return results(trainerId, Map.of()); }

    /**
     * {@code GET /v1/trainers/{trainer_id}/results}: the results of a trainer, newest first. Plan: Live.
     *
     * @param options any of {@code cursor}, {@code limit}
     */
    public Response results(String trainerId, String dateFrom, String dateTo, Map<String, ?> options) {
        return client.get("/v1/trainers/{trainer_id}/results", GreyhoundAPI.with(options, "trainer_id", trainerId, "date_from", dateFrom, "date_to", dateTo));
    }

    /** {@code GET /v1/trainers/{trainer_id}/results}: the results of a trainer, newest first. Plan: Live. */
    public Response results(String trainerId, String dateFrom, String dateTo) { return results(trainerId, dateFrom, dateTo, Map.of()); }

    /**
     * {@code GET /v1/trainers/{trainer_id}/stats}: a trainer's record split by track, distance, trap and grade. Plan:
     * Live Plus.
     *
     * @param options any of {@code months}, {@code track_id}
     */
    public Response stats(String trainerId, Map<String, ?> options) {
        return client.get("/v1/trainers/{trainer_id}/stats", GreyhoundAPI.with(options, "trainer_id", trainerId));
    }

    /**
     * {@code GET /v1/trainers/{trainer_id}/stats}: a trainer's record split by track, distance, trap and grade. Plan:
     * Live Plus.
     */
    public Response stats(String trainerId) { return stats(trainerId, Map.of()); }
}
