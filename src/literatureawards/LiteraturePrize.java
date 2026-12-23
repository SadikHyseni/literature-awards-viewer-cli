package literatureawards;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** The prize for one year. It has no laureates if it was not awarded. */
public class LiteraturePrize {

    private final int year;
    private final List<Laureate> laureates;

    public LiteraturePrize(int year, List<Laureate> laureates) {
        this.year = year;
        this.laureates = Collections.unmodifiableList(new ArrayList<>(laureates));
    }

    public int getYear() {
        return year;
    }

    public List<Laureate> getLaureates() {
        return laureates;
    }

    public boolean isAwarded() {
        return !laureates.isEmpty();
    }
}
