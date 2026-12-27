package com.greyhoundapi;

import java.util.Map;

/** Dams and their offspring. Reached as {@code greyhounds.dams}. */
public final class Dams {
    private final GreyhoundAPI client;

    Dams(GreyhoundAPI client) { this.client = client; }

    /**
     * {@code GET /v1/dams}: dams by name, or sorted by runs, wins, early pace and more. Plan: Live.
     *
     * @param options any of {@code name}, {@code sort}, {@code min_runs}, {@code active}, {@code cursor}, {@code limit}
     */
    public Response list(Map<String, ?> options) {
        return client.get("/v1/dams", GreyhoundAPI.with(options));
    }

    /** {@code GET /v1/dams}: dams by name, or sorted by runs, wins, early pace and more. Plan: Live. */
    public Response list() { return list(Map.of()); }

    /** {@code GET /v1/dams/{dam_id}/stats}: how the offspring of a dam run. Plan: Live Plus. */
    public Response stats(String damId) {
        return client.get("/v1/dams/{dam_id}/stats", GreyhoundAPI.with(null, "dam_id", damId));
    }

    /**
     * {@code GET /v1/dams/{dam_id}/progeny}: every offspring of a dam, with its career. Plan: Live.
     *
     * @param options any of {@code cursor}, {@code limit}
     */
    public Response progeny(String damId, Map<String, ?> options) {
        return client.get("/v1/dams/{dam_id}/progeny", GreyhoundAPI.with(options, "dam_id", damId));
    }

    /** {@code GET /v1/dams/{dam_id}/progeny}: every offspring of a dam, with its career. Plan: Live. */
    public Response progeny(String damId) { return progeny(damId, Map.of()); }
}
