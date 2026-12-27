package com.greyhoundapi;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The Greyhound API client. Get a free key at https://greyhoundapi.com
 *
 * <pre>{@code
 * GreyhoundAPI greyhounds = new GreyhoundAPI("your key");
 * for (Row race : greyhounds.results.yesterday().items()) {
 *     System.out.println(race.text("track.name") + ": " + race.text("result.positions.0.dog_name"));
 * }
 * }</pre>
 *
 * <p>Every endpoint hangs off one of the fields below, and {@link #get(String, Map)} reaches any path directly. One client
 * can be shared between threads.
 */
public final class GreyhoundAPI {
    public static final String VERSION = "1.0.0";
    public static final String BASE_URL = "https://api.greyhoundapi.com";
    private static final Pattern NAME = Pattern.compile("\\{(\\w+)\\}");

    /** Races already run. */
    public final Results results = new Results(this);
    /** Races to come. */
    public final Racecards racecards = new Racecards(this);
    /** One race, from every side. */
    public final Races races = new Races(this);
    /** A day at a track. */
    public final Meetings meetings = new Meetings(this);
    /** Dogs: profile, form and figures. */
    public final Dogs dogs = new Dogs(this);
    /** Trainers: record, runners and results. */
    public final Trainers trainers = new Trainers(this);
    /** Owners and syndicates. */
    public final Owners owners = new Owners(this);
    /** Tracks, and what a track does to a race. */
    public final Tracks tracks = new Tracks(this);
    /** Sires and their offspring. */
    public final Sires sires = new Sires(this);
    /** Dams and their offspring. */
    public final Dams dams = new Dams(this);
    /** Starting prices and exchange prices. */
    public final Prices prices = new Prices(this);
    /** Previews and reports. */
    public final Writeups writeups = new Writeups(this);
    /** What is held, and what the codes mean. */
    public final Reference reference = new Reference(this);
    /** What your key has used. */
    public final Account account = new Account(this);

    private final String key;
    private final String baseUrl;
    private final int retries;
    private final Duration longestWait;
    private final Transport transport;

    /** Reads the key from {@code GREYHOUNDAPI_KEY}. */
    public GreyhoundAPI() { this(builder()); }

    public GreyhoundAPI(String key) { this(builder().key(key)); }

    private GreyhoundAPI(Builder b) {
        String k = b.key != null ? b.key : System.getenv("GREYHOUNDAPI_KEY");
        if (k == null || k.isBlank()) throw new IllegalArgumentException("No API key: pass it to new GreyhoundAPI(\"your key\"), or set GREYHOUNDAPI_KEY. Get a free key at https://greyhoundapi.com");
        key = k.trim();
        baseUrl = b.baseUrl.replaceAll("/+$", "");
        // The key goes with every call, so it is never sent in the open, except to a test on this machine.
        if (!baseUrl.matches("https://.+|http://(localhost|127\\.0\\.0\\.1)(:\\d+)?(/.*)?")) throw new IllegalArgumentException("The address must start with https://");
        retries = Math.max(0, b.retries);
        longestWait = b.longestWait;
        transport = b.transport != null ? b.transport : new HttpTransport(b.timeout);
    }

    public static Builder builder() { return new Builder(); }

    /** The settings. Everything has a default, and the key comes from {@code GREYHOUNDAPI_KEY} when it is not given. */
    public static final class Builder {
        private String key;
        private String baseUrl = BASE_URL;
        private Duration timeout = Duration.ofSeconds(30);
        private Duration longestWait = Duration.ofSeconds(60);
        private int retries = 2;
        private Transport transport;

        private Builder() { }

        public Builder key(String v) { key = v; return this; }
        public Builder baseUrl(String v) { baseUrl = v; return this; }
        /** For one call. 30 seconds. */
        public Builder timeout(Duration v) { timeout = v; return this; }
        /** Further tries after the minute's limit, a server error or a lost connection. 2. */
        public Builder retries(int v) { retries = v; return this; }
        /** When the API asks for a longer wait than this, the error is thrown at once. 60 seconds. */
        public Builder longestWait(Duration v) { longestWait = v; return this; }
        /** A sender of your own. The timeout is then its own affair. */
        public Builder transport(Transport v) { transport = v; return this; }
        public GreyhoundAPI build() { return new GreyhoundAPI(this); }
    }

    /** Any GET path. A name in braces is filled from the options: {@code get("/v1/dogs/{dog_id}/form", Map.of("dog_id", "885873705"))}. */
    public Response get(String path, Map<String, ?> options) { return request("GET", path, options, null, "cursor"); }

    /** Any GET path without options. */
    public Response get(String path) { return get(path, Map.of()); }

    static Map<String, Object> with(Map<String, ?> options, Object... more) {
        Map<String, Object> out = new LinkedHashMap<>();
        for (int i = 0; i < more.length; i += 2) out.put((String) more[i], more[i + 1]);
        if (options != null) options.forEach(out::put);
        return out;
    }

    Response request(String method, String path, Map<String, ?> options, Object body, String cursorName) {
        Map<String, Object> left = with(options);
        StringBuilder url = new StringBuilder(baseUrl);
        Matcher m = NAME.matcher(path.startsWith("/") ? path : "/" + path);
        while (m.find()) {
            Object v = left.remove(m.group(1));
            if (v == null || v.toString().isBlank()) throw new IllegalArgumentException(m.group(1) + " is required for this call.");
            m.appendReplacement(url, Matcher.quoteReplacement(encode(v)));
        }
        m.appendTail(url);
        StringJoiner query = new StringJoiner("&", "?", "").setEmptyValue("");
        left.forEach((k, v) -> { if (v != null) query.add(encode(k) + "=" + encode(v)); });
        Transport.Result r = send(method, url.append(query).toString(), body);
        Object answer = null;
        try { answer = Json.parse(new String(r.body, StandardCharsets.UTF_8)); } catch (IllegalArgumentException e) { /* said below */ }
        if (!(answer instanceof Map) || !((Map<?, ?>) answer).containsKey("data"))
            throw new GreyhoundException("The API sent an answer this client could not read (HTTP " + r.status + ").", r.status, "bad_answer", r.headers.get("x-request-id"), null);
        Map<?, ?> found = (Map<?, ?>) answer;
        return new Response(found.get("data"), Row.of(found.get("meta")), r.headers, !method.equals("GET") ? null : cursor -> {
            Map<String, Object> again = with(options);
            again.remove("page");
            again.put(cursorName, cursor);
            return request(method, path, again, null, cursorName);
        });
    }

    private Transport.Result send(String method, String url, Object body) {
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("X-API-Key", key);
        headers.put("Accept", "application/json");
        headers.put("User-Agent", "greyhoundapi-java/" + VERSION + " java/" + System.getProperty("java.version"));
        byte[] payload = null;
        if (body != null) {
            headers.put("Content-Type", "application/json");
            payload = Json.write(body).getBytes(StandardCharsets.UTF_8);
        }
        for (int attempt = 0; ; attempt++) {
            GreyhoundException problem;
            Long asked = null;
            try {
                Transport.Result r = transport.send(method, url, headers, payload);
                if (r.status >= 200 && r.status < 300) return r;
                problem = problem(r);
                asked = seconds(r.headers.get("retry-after"));
            } catch (IOException e) {
                problem = new GreyhoundException.NoAnswer("Could not reach the Greyhound API: " + e, e);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new GreyhoundException.NoAnswer("Stopped while waiting for the Greyhound API.", e);
            }
            // The minute's limit is refused before anything runs, so any call can go again. After an error only one that reads can.
            boolean again = problem instanceof GreyhoundException.QuotaExceeded ? false : problem instanceof GreyhoundException.RateLimited
                    || method.equals("GET") && (problem instanceof GreyhoundException.Server || problem instanceof GreyhoundException.NoAnswer);
            long wait = asked != null ? 1000 * asked : (long) (500 * Math.pow(2, attempt) * (1 + ThreadLocalRandom.current().nextDouble() / 4));
            if (!again || attempt >= retries || wait > longestWait.toMillis()) throw problem;
            try {
                Thread.sleep(wait);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw problem;
            }
        }
    }

    private static GreyhoundException problem(Transport.Result r) {
        Row error;
        try { error = Row.of(Json.parse(new String(r.body, StandardCharsets.UTF_8))).row("error"); } catch (IllegalArgumentException e) { error = Row.of(null); }
        int s = r.status;
        String code = error.has("code") ? error.text("code") : "http_" + s;
        String id = error.has("request_id") ? error.text("request_id") : r.headers.get("x-request-id");
        String said = (error.has("message") ? error.text("message") : "The API answered HTTP " + s + ".") + (id == null ? "" : " (request " + id + ")");
        if (s == 401) return new GreyhoundException.Authentication(said, s, code, id);
        if (s == 402 || s == 403) return new GreyhoundException.UpgradeRequired(said, s, code, id, error.text("plan_needed"));
        if (s == 404) return new GreyhoundException.NotFound(said, s, code, id);
        if (s == 400 || s == 422) return new GreyhoundException.Validation(said, s, code, id);
        if (code.equals("result_not_available")) return new GreyhoundException.NoResultYet(said, s, code, id);
        Long wait = seconds(r.headers.get("retry-after"));
        if (s == 429) return code.equals("quota_exceeded") ? new GreyhoundException.QuotaExceeded(said, s, code, id, wait) : new GreyhoundException.RateLimited(said, s, code, id, wait);
        return s >= 500 ? new GreyhoundException.Server(said, s, code, id) : new GreyhoundException(said, s, code, id, null);
    }

    private static Long seconds(String v) { return v != null && v.trim().matches("\\d{1,9}") ? Long.valueOf(v.trim()) : null; }

    /** Several ids go as one text, with commas between them. */
    private static String encode(Object v) {
        StringJoiner all = new StringJoiner(",");
        for (Object x : v instanceof Collection ? (Collection<?>) v : List.of(v)) all.add(x.toString());
        return URLEncoder.encode(all.toString(), StandardCharsets.UTF_8).replace("+", "%20");
    }

    @Override public String toString() { return "GreyhoundAPI " + baseUrl; }
}
