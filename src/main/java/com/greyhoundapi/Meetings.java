package com.greyhoundapi;

import java.util.Map;

/** A day at a track. Reached as {@code greyhounds.meetings}. */
public final class Meetings {
    private final GreyhoundAPI client;

    Meetings(GreyhoundAPI client) { this.client = client; }

    /**
     * {@code GET /v1/meetings}: meetings by day, country or track. Plan: Live.
     *
     * @param options any of {@code date}, {@code region}, {@code track_id}, {@code cursor}, {@code limit}
     */
    public Response list(Map<String, ?> options) {
        return client.get("/v1/meetings", GreyhoundAPI.with(options));
    }

    /** {@code GET /v1/meetings}: meetings by day, country or track. Plan: Live. */
    public Response list() { return list(Map.of()); }

    /**
     * {@code GET /v1/meetings/today}: the meetings of today, each with its races. Plan: Live.
     *
     * @param options any of {@code region}, {@code cursor}, {@code limit}
     */
    public Response today(Map<String, ?> options) {
        return client.get("/v1/meetings/today", GreyhoundAPI.with(options));
    }

    /** {@code GET /v1/meetings/today}: the meetings of today, each with its races. Plan: Live. */
    public Response today() { return today(Map.of()); }

    /**
     * {@code GET /v1/meetings/calendar}: which tracks raced on which days. Plan: Live.
     *
     * @param options any of {@code date_from}, {@code date_to}, {@code region}, {@code track_id}, {@code limit}
     */
    public Response calendar(Map<String, ?> options) {
        return client.get("/v1/meetings/calendar", GreyhoundAPI.with(options));
    }

    /** {@code GET /v1/meetings/calendar}: which tracks raced on which days. Plan: Live. */
    public Response calendar() { return calendar(Map.of()); }

    /** {@code GET /v1/meetings/{meeting_id}}: one meeting and every race on it. Plan: Live. */
    public Response get(String meetingId) {
        return client.get("/v1/meetings/{meeting_id}", GreyhoundAPI.with(null, "meeting_id", meetingId));
    }

    /**
     * {@code GET /v1/meetings/{meeting_id}/analysis}: a whole meeting as one: how fast the track ran beside its usual
     * times. Plan: Live Plus.
     */
    public Response analysis(String meetingId) {
        return client.get("/v1/meetings/{meeting_id}/analysis", GreyhoundAPI.with(null, "meeting_id", meetingId));
    }
}
