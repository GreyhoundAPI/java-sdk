import com.greyhoundapi.GreyhoundAPI;
import com.greyhoundapi.Row;
import java.util.Map;

/** Yesterday's winners, track by track. Works on the free key. */
public class Quickstart {
    public static void main(String[] args) {
        GreyhoundAPI greyhounds = new GreyhoundAPI();
        Map<String, String> tracks = new java.util.TreeMap<>();
        for (Row race : greyhounds.results.yesterday(Map.of("region", args.length > 0 ? args[0] : "GB")).items()) {
            Row first = race.row("result.positions.0");
            String line = String.format("  %-5s %4sm  trap %s  %s%n", race.has("grade") ? race.text("grade") : "", race.text("distance_m"),
                    first.has("trap") ? first.text("trap") : "-", first.has("dog_name") ? first.text("dog_name") : "no result");
            // The newest race comes first, so each one goes before those already there.
            tracks.merge(race.text("track.name"), line, (held, next) -> next + held);
        }
        if (tracks.isEmpty()) System.out.println("No races were run yesterday.");
        tracks.forEach((track, lines) -> System.out.printf("%n%s%n%s", track, lines));
    }
}
