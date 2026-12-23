package literatureawards;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** One person who won the prize. */
public class Laureate {

    private final String name;
    private final String lifespan;
    private final String countries;
    private final String languages;
    private final String citation;
    private final List<String> genres;

    public Laureate(String name, String lifespan, String countries,
            String languages, String citation, List<String> genres) {
        this.name = name;
        this.lifespan = lifespan;
        this.countries = countries;
        this.languages = languages;
        this.citation = citation;
        this.genres = Collections.unmodifiableList(new ArrayList<>(genres));
    }

    public String getName() {
        return name;
    }

    /** For example "1865-1936", or "b. 1940" when no death year is recorded. */
    public String getLifespan() {
        return lifespan;
    }

    public String getCountries() {
        return countries;
    }

    public String getLanguages() {
        return languages;
    }

    public String getCitation() {
        return citation;
    }

    public List<String> getGenres() {
        return genres;
    }
}
