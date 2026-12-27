import com.greyhoundapi.GreyhoundAPI;
import com.greyhoundapi.Response;
import com.greyhoundapi.Row;
import java.util.Map;

/** A dog's career and its latest runs. Needs a paid plan. */
public class DogReport {
    public static void main(String[] args) {
        GreyhoundAPI greyhounds = new GreyhoundAPI();
        String name = args.length > 0 ? args[0] : "Miami Yeats";
        Response found = greyhounds.dogs.search(name, Map.of("limit", 5));
        if (found.rows().isEmpty()) {
            System.err.println("No dog is called " + name + ".");
            return;
        }
        String id = found.rows().get(0).text("dog_id");
        Row dog = greyhounds.dogs.get(id).data();
        System.out.printf("%s (%s - %s): %d wins in %d races%n%n", dog.text("name"), dog.text("sire"), dog.text("dam"),
                dog.whole("career.total_wins"), dog.whole("career.total_races"));
        for (Row run : greyhounds.dogs.form(id).items(10)) {
            System.out.printf("  %s  %-20s %4sm  trap %s  %2s  %s%n", run.text("date_local"), run.text("track"), run.text("distance_m"), run.text("trap"),
                    run.has("position") ? run.text("position") : "-", run.has("run_time_s") ? run.text("run_time_s") : "");
        }
    }
}
