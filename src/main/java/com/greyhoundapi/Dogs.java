package com.greyhoundapi;

import java.util.Map;

/** Dogs: profile, form and figures. Reached as {@code greyhounds.dogs}. */
public final class Dogs {
    private final GreyhoundAPI client;

    Dogs(GreyhoundAPI client) { this.client = client; }

    /**
     * {@code GET /v1/dogs/search}: dogs by name, sire, dam or sex. Plan: Live.
     *
     * @param options any of {@code ids}, {@code name}, {@code sire}, {@code dam}, {@code sex}, {@code cursor}, {@code limit}
     */
    public Response search(Map<String, ?> options) {
        return client.get("/v1/dogs/search", GreyhoundAPI.with(options));
    }

    /** {@code GET /v1/dogs/search}: dogs by name, sire, dam or sex. Plan: Live. */
    public Response search() { return search(Map.of()); }

    /**
     * {@code GET /v1/dogs/search}: dogs by name, sire, dam or sex. Plan: Live.
     *
     * @param options any of {@code ids}, {@code sire}, {@code dam}, {@code sex}, {@code cursor}, {@code limit}
     */
    public Response search(String name, Map<String, ?> options) {
        return client.get("/v1/dogs/search", GreyhoundAPI.with(options, "name", name));
    }

    /** {@code GET /v1/dogs/search}: dogs by name, sire, dam or sex. Plan: Live. */
    public Response search(String name) { return search(name, Map.of()); }

    /** {@code GET /v1/dogs/{dog_id}}: one dog: breeding, colour and career. Plan: Live. */
    public Response get(String dogId) {
        return client.get("/v1/dogs/{dog_id}", GreyhoundAPI.with(null, "dog_id", dogId));
    }

    /**
     * {@code GET /v1/dogs/{dog_id}/form}: every run of a dog, newest first. Plan: Live.
     *
     * @param options any of {@code cursor}, {@code limit}
     */
    public Response form(String dogId, Map<String, ?> options) {
        return client.get("/v1/dogs/{dog_id}/form", GreyhoundAPI.with(options, "dog_id", dogId));
    }

    /** {@code GET /v1/dogs/{dog_id}/form}: every run of a dog, newest first. Plan: Live. */
    public Response form(String dogId) { return form(dogId, Map.of()); }

    /**
     * {@code GET /v1/dogs/{dog_id}/trials}: the trials of a dog, newest first. Plan: Live.
     *
     * @param options any of {@code cursor}, {@code limit}
     */
    public Response trials(String dogId, Map<String, ?> options) {
        return client.get("/v1/dogs/{dog_id}/trials", GreyhoundAPI.with(options, "dog_id", dogId));
    }

    /** {@code GET /v1/dogs/{dog_id}/trials}: the trials of a dog, newest first. Plan: Live. */
    public Response trials(String dogId) { return trials(dogId, Map.of()); }

    /** {@code GET /v1/dogs/{dog_id}/entries}: where a dog runs next. Plan: Live. */
    public Response entries(String dogId) {
        return client.get("/v1/dogs/{dog_id}/entries", GreyhoundAPI.with(null, "dog_id", dogId));
    }

    /**
     * {@code GET /v1/dogs/{dog_id}/head-to-head/{rival_id}}: every race two dogs have run in together, and who
     * finished ahead. Plan: Live.
     */
    public Response headToHead(String dogId, String rivalId) {
        return client.get("/v1/dogs/{dog_id}/head-to-head/{rival_id}", GreyhoundAPI.with(null, "dog_id", dogId, "rival_id", rivalId));
    }

    /**
     * {@code GET /v1/dogs/{dog_id}/stats}: a dog's record split by distance, trap, track, grade, going and trainer.
     * Plan: Live Plus.
     *
     * @param options any of {@code track_id}, {@code distance_m}
     */
    public Response stats(String dogId, Map<String, ?> options) {
        return client.get("/v1/dogs/{dog_id}/stats", GreyhoundAPI.with(options, "dog_id", dogId));
    }

    /**
     * {@code GET /v1/dogs/{dog_id}/stats}: a dog's record split by distance, trap, track, grade, going and trainer.
     * Plan: Live Plus.
     */
    public Response stats(String dogId) { return stats(dogId, Map.of()); }

    /**
     * {@code GET /v1/dogs/{dog_id}/trend}: whether a dog is getting quicker or slower, each run beside what is usual
     * for the race. Plan: Live Plus.
     *
     * @param options any of {@code track_id}, {@code distance_m}, {@code window}
     */
    public Response trend(String dogId, Map<String, ?> options) {
        return client.get("/v1/dogs/{dog_id}/trend", GreyhoundAPI.with(options, "dog_id", dogId));
    }

    /**
     * {@code GET /v1/dogs/{dog_id}/trend}: whether a dog is getting quicker or slower, each run beside what is usual
     * for the race. Plan: Live Plus.
     */
    public Response trend(String dogId) { return trend(dogId, Map.of()); }

    /**
     * {@code GET /v1/dogs/{dog_id}/layoff}: how a dog runs after a break, beside how dogs in general do. Plan: Live
     * Plus.
     */
    public Response layoff(String dogId) {
        return client.get("/v1/dogs/{dog_id}/layoff", GreyhoundAPI.with(null, "dog_id", dogId));
    }

    /**
     * {@code GET /v1/dogs/{dog_id}/pace}: how a dog runs a race: its place at the first bend beside its place at the
     * end. Plan: Live Plus.
     */
    public Response pace(String dogId) {
        return client.get("/v1/dogs/{dog_id}/pace", GreyhoundAPI.with(null, "dog_id", dogId));
    }

    /**
     * {@code GET /v1/dogs/{dog_id}/prices}: the prices of a dog, run by run. Plan: Live.
     *
     * @param options any of {@code cursor}, {@code limit}
     */
    public Response prices(String dogId, Map<String, ?> options) {
        return client.get("/v1/dogs/{dog_id}/prices", GreyhoundAPI.with(options, "dog_id", dogId));
    }

    /** {@code GET /v1/dogs/{dog_id}/prices}: the prices of a dog, run by run. Plan: Live. */
    public Response prices(String dogId) { return prices(dogId, Map.of()); }
}
