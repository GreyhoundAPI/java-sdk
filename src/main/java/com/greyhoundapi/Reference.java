package com.greyhoundapi;

import java.util.Map;

/** What is held, and what the codes mean. Reached as {@code greyhounds.reference}. */
public final class Reference {
    private final GreyhoundAPI client;

    Reference(GreyhoundAPI client) { this.client = client; }

    /** {@code GET /v1/reference}: the codes and what they mean: grades, countries, goings and statuses. Plan: Free. */
    public Response values() {
        return client.get("/v1/reference", GreyhoundAPI.with(null));
    }

    /**
     * {@code GET /v1/coverage}: every track on a day: races carded, run, with a result and abandoned. Plan: Free.
     *
     * @param options any of {@code date}, {@code region}
     */
    public Response coverage(Map<String, ?> options) {
        return client.get("/v1/coverage", GreyhoundAPI.with(options));
    }

    /** {@code GET /v1/coverage}: every track on a day: races carded, run, with a result and abandoned. Plan: Free. */
    public Response coverage() { return coverage(Map.of()); }

    /**
     * {@code GET /v1/archive}: how many races, dogs, trainers and tracks are held. Plan: Free.
     *
     * @param options any of {@code region}
     */
    public Response archive(Map<String, ?> options) {
        return client.get("/v1/archive", GreyhoundAPI.with(options));
    }

    /** {@code GET /v1/archive}: how many races, dogs, trainers and tracks are held. Plan: Free. */
    public Response archive() { return archive(Map.of()); }

    /** {@code GET /v1/status}: how fresh the data is, by country. Plan: Free. */
    public Response status() {
        return client.get("/v1/status", GreyhoundAPI.with(null));
    }
}
