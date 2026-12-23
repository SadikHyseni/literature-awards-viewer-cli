package literatureawards;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;
import org.junit.Before;
import org.junit.Test;

public class LiteratureAwardsTest {

    private PrizeCollection prizes;

    @Before
    public void loadData() throws Exception {
        prizes = new PrizeCollection(
                new PrizeFileReader().read(Paths.get("literature-prizes.txt")));
    }

    @Test
    public void loadsEveryYear() {
        assertEquals(122, prizes.getAll().size());
        assertEquals(2022, prizes.findByYear(2022).getYear());
        assertNull(prizes.findByYear(1900));
    }

    @Test
    public void readsLaureateDetails() {
        Laureate kipling = prizes.findByYear(1907).getLaureates().get(0);
        assertEquals("Rudyard Kipling", kipling.getName());
        assertEquals("1865-1936", kipling.getLifespan());
        assertEquals("United Kingdom", kipling.getCountries());
        assertEquals("English", kipling.getLanguages());
        assertEquals(Arrays.asList("novel", "short story", "poetry"), kipling.getGenres());
    }

    @Test
    public void readsSharedPrize() {
        assertEquals(2, prizes.findByYear(1904).getLaureates().size());
    }

    @Test
    public void readsYearWithNoAward() {
        assertFalse(prizes.findByYear(1914).isAwarded());
    }

    @Test
    public void searchIgnoresCaseAndAccents() {
        List<PrizeCollection.SearchResult> results = prizes.searchByName("GLUCK");
        assertEquals(1, results.size());
        assertEquals(2020, results.get(0).getYear());
        assertEquals(1, prizes.searchByName("bjornson").size());
    }

    @Test
    public void searchWithNoMatchIsEmpty() {
        assertTrue(prizes.searchByName("zzz").isEmpty());
        assertTrue(prizes.searchByName(" ").isEmpty());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsIncompleteEntry() {
        new PrizeFileReader().parse(Arrays.asList("1999", "Someone (1900-1980)|France|French", "-----"));
    }

    @Test
    public void menuHandlesBadInputAndExits() {
        String output = runMenu("hello\nselect\nabc\nselect\n1914\nexit\n");
        assertTrue(output.contains("Please type List, Select, Search or Exit."));
        assertTrue(output.contains("That is not a year."));
        assertTrue(output.contains("not awarded in 1914"));
        assertTrue(output.contains("Goodbye!"));
    }

    private String runMenu(String typed) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        new Menu(prizes, new Scanner(typed), new PrintStream(bytes)).run();
        return bytes.toString();
    }
}
