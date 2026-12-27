package com.greyhoundapi;

import java.util.Map;

/** What your key has used. Reached as {@code greyhounds.account}. */
public final class Account {
    private final GreyhoundAPI client;

    Account(GreyhoundAPI client) { this.client = client; }

    /** {@code GET /v1/usage}: what your key has used, and its limits. Plan: Free. */
    public Response usage() {
        return client.get("/v1/usage", GreyhoundAPI.with(null));
    }
}
