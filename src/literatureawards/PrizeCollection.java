package literatureawards;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/** Holds every prize in memory and answers questions about them. */
public class PrizeCollection {

    /** Year to prize. A TreeMap keeps the years in order. */
    private final Map<Integer, LiteraturePrize> prizesByYear = new TreeMap<>();

    public PrizeCollection(List<LiteraturePrize> prizes) {
        for (LiteraturePrize prize : prizes) {
            prizesByYear.put(prize.getYear(), prize);
        }
    }

    public Collection<LiteraturePrize> getAll() {
        return prizesByYear.values();
    }

    /** Returns null if the year is not in the data. */
    public LiteraturePrize findByYear(int year) {
        return prizesByYear.get(year);
    }

    /**
     * Finds prizes won by anyone whose name contains the text.
     * Ignores upper/lower case and accents, so "gluck" finds "Glück".
     */
    public List<SearchResult> searchByName(String text) {
        List<SearchResult> results = new ArrayList<>();
        String wanted = simplify(text);
        if (wanted.isEmpty()) {
            return results;
        }
        for (LiteraturePrize prize : prizesByYear.values()) {
            for (Laureate laureate : prize.getLaureates()) {
                if (simplify(laureate.getName()).contains(wanted)) {
                    results.add(new SearchResult(prize.getYear(), laureate));
                }
            }
        }
        return results;
    }

    private static String simplify(String text) {
        String withoutAccents = Normalizer.normalize(text.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return withoutAccents.toLowerCase(Locale.ROOT).replace('ø', 'o');
    }

    /** A laureate together with the year they won. */
    public static class SearchResult {

        private final int year;
        private final Laureate laureate;

        SearchResult(int year, Laureate laureate) {
            this.year = year;
            this.laureate = laureate;
        }

        public int getYear() {
            return year;
        }

        public Laureate getLaureate() {
            return laureate;
        }
    }
}
