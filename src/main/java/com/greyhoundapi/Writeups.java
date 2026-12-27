package com.greyhoundapi;

import java.util.Map;

/** Previews and reports. Reached as {@code greyhounds.writeups}. */
public final class Writeups {
    private final GreyhoundAPI client;

    Writeups(GreyhoundAPI client) { this.client = client; }

    /**
     * {@code GET /v1/writeups/upcoming}: previews of the races about to run. Plan: Live Plus.
     *
     * @param options any of {@code hours}, {@code region}, {@code cursor}, {@code limit}
     */
    public Response upcoming(Map<String, ?> options) {
        return client.get("/v1/writeups/upcoming", GreyhoundAPI.with(options));
    }

    /** {@code GET /v1/writeups/upcoming}: previews of the races about to run. Plan: Live Plus. */
    public Response upcoming() { return upcoming(Map.of()); }

    /**
     * {@code GET /v1/writeups/results}: reports of races already run. Plan: Live Plus.
     *
     * @param options any of {@code hours}, {@code date}, {@code region}, {@code cursor}, {@code limit}
     */
    public Response results(Map<String, ?> options) {
        return client.get("/v1/writeups/results", GreyhoundAPI.with(options));
    }

    /** {@code GET /v1/writeups/results}: reports of races already run. Plan: Live Plus. */
    public Response results() { return results(Map.of()); }

    /** {@code GET /v1/comments/vocabulary}: every event a comment can hold, with its wording. Plan: Live Plus. */
    public Response vocabulary() {
        return client.get("/v1/comments/vocabulary", GreyhoundAPI.with(null));
    }
}
