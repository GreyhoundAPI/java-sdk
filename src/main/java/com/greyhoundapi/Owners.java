package com.greyhoundapi;

import java.util.Map;

/** Owners and syndicates. Reached as {@code greyhounds.owners}. */
public final class Owners {
    private final GreyhoundAPI client;

    Owners(GreyhoundAPI client) { this.client = client; }

    /**
     * {@code GET /v1/owners/search}: owners and syndicates by name. Plan: Live.
     *
     * @param options any of {@code cursor}, {@code limit}
     */
    public Response search(String name, Map<String, ?> options) {
        return client.get("/v1/owners/search", GreyhoundAPI.with(options, "name", name));
    }

    /** {@code GET /v1/owners/search}: owners and syndicates by name. Plan: Live. */
    public Response search(String name) { return search(name, Map.of()); }

    /** {@code GET /v1/owners/{owner_id}}: one owner: the dogs, their coming races and their results. Plan: Live. */
    public Response get(String ownerId) {
        return client.get("/v1/owners/{owner_id}", GreyhoundAPI.with(null, "owner_id", ownerId));
    }

    /**
     * {@code GET /v1/owners/{owner_id}/stats}: an owner's record by track, distance, trap, grade and trainer. Plan:
     * Live Plus.
     *
     * @param options any of {@code months}, {@code track_id}
     */
    public Response stats(String ownerId, Map<String, ?> options) {
        return client.get("/v1/owners/{owner_id}/stats", GreyhoundAPI.with(options, "owner_id", ownerId));
    }

    /**
     * {@code GET /v1/owners/{owner_id}/stats}: an owner's record by track, distance, trap, grade and trainer. Plan:
     * Live Plus.
     */
    public Response stats(String ownerId) { return stats(ownerId, Map.of()); }
}
