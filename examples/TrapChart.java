import com.greyhoundapi.GreyhoundAPI;
import com.greyhoundapi.Row;

/** How often each trap wins at a track, as bars. Works on the free key. */
public class TrapChart {
    public static void main(String[] args) {
        GreyhoundAPI greyhounds = new GreyhoundAPI();
        String name = args.length > 0 ? args[0] : "Romford";
        String id = null;
        for (Row t : greyhounds.tracks.list().rows()) if (name.equalsIgnoreCase(t.text("name"))) id = t.text("track_id");
        if (id == null) {
            System.err.println("No track is called " + name + ".");
            return;
        }
        for (Row distance : greyhounds.tracks.stats(id).data().rows("trap_stats")) {
            if (distance.whole("races") < 100) continue;
            System.out.printf("%n%s, %d metres, %d races%n", name, distance.whole("distance_m"), distance.whole("races"));
            for (Row t : distance.rows("traps")) {
                double share = t.has("win_pct") ? t.decimal("win_pct") : 0;
                System.out.printf("  Trap %d  %-32s %.1f%%%n", t.whole("trap"), "#".repeat((int) Math.round(share)), share);
            }
        }
    }
}
