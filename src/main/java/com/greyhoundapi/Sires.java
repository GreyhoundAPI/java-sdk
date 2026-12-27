package com.greyhoundapi;

import java.util.Map;

/** Sires and their offspring. Reached as {@code greyhounds.sires}. */
public final class Sires {
    private final GreyhoundAPI client;

    Sires(GreyhoundAPI client) { this.client = client; }

    /**
     * {@code GET /v1/sires}: sires by name, or sorted by runs, wins, early pace and more. Plan: Live.
     *
     * @param options any of {@code name}, {@code sort}, {@code min_runs}, {@code active}, {@code cursor}, {@code limit}
     */
    public Response list(Map<String, ?> options) {
        return client.get("/v1/sires", GreyhoundAPI.with(options));
    }

    /** {@code GET /v1/sires}: sires by name, or sorted by runs, wins, early pace and more. Plan: Live. */
    public Response list() { return list(Map.of()); }

    /** {@code GET /v1/sires/{sire_id}/stats}: how the offspring of a sire run. Plan: Live Plus. */
    public Response stats(String sireId) {
        return client.get("/v1/sires/{sire_id}/stats", GreyhoundAPI.with(null, "sire_id", sireId));
    }

    /**
     * {@code GET /v1/sires/{sire_id}/progeny}: every offspring of a sire, with its career. Plan: Live.
     *
     * @param options any of {@code cursor}, {@code limit}
     */
    public Response progeny(String sireId, Map<String, ?> options) {
        return client.get("/v1/sires/{sire_id}/progeny", GreyhoundAPI.with(options, "sire_id", sireId));
    }

    /** {@code GET /v1/sires/{sire_id}/progeny}: every offspring of a sire, with its career. Plan: Live. */
    public Response progeny(String sireId) { return progeny(sireId, Map.of()); }
}
