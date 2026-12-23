package literatureawards;

import java.io.PrintStream;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/** The text menu. Reads what the user types and prints the answers. */
public class Menu {

    private final PrizeCollection prizes;
    private final Scanner in;
    private final PrintStream out;

    public Menu(PrizeCollection prizes, Scanner in, PrintStream out) {
        this.prizes = prizes;
        this.in = in;
        this.out = out;
    }

    public void run() {
        out.println("Nobel Prize in Literature viewer");
        while (true) {
            out.println();
            out.println("List   - show every year");
            out.println("Select - show the prize for one year");
            out.println("Search - find a laureate by name");
            out.println("Exit   - close the program");
            String choice = ask("Choose an option: ");
            if (choice == null) {
                return;
            }
            switch (choice.toLowerCase(Locale.ROOT)) {
                case "list":
                    list();
                    break;
                case "select":
                    select();
                    break;
                case "search":
                    search();
                    break;
                case "exit":
                    out.println("Goodbye!");
                    return;
                default:
                    out.println("Please type List, Select, Search or Exit.");
            }
        }
    }

    private void list() {
        for (LiteraturePrize prize : prizes.getAll()) {
            out.println(prize.getYear() + "  " + describeWinners(prize));
        }
    }

    private String describeWinners(LiteraturePrize prize) {
        if (!prize.isAwarded()) {
            return "Not awarded";
        }
        StringBuilder names = new StringBuilder();
        for (Laureate laureate : prize.getLaureates()) {
            if (names.length() > 0) {
                names.append(", ");
            }
            names.append(laureate.getName());
        }
        return names.toString();
    }

    private void select() {
        String answer = ask("Year: ");
        if (answer == null) {
            return;
        }
        int year;
        try {
            year = Integer.parseInt(answer);
        } catch (NumberFormatException e) {
            out.println("That is not a year. Try something like 1954.");
            return;
        }
        LiteraturePrize prize = prizes.findByYear(year);
        if (prize == null) {
            out.println("There is no data for " + year + ".");
        } else if (!prize.isAwarded()) {
            out.println("The prize was not awarded in " + year + ".");
        } else {
            for (Laureate laureate : prize.getLaureates()) {
                printLaureate(year, laureate);
            }
        }
    }

    private void search() {
        String text = ask("Name (or part of it): ");
        if (text == null) {
            return;
        }
        if (text.isEmpty()) {
            out.println("Please type at least one letter.");
            return;
        }
        List<PrizeCollection.SearchResult> results = prizes.searchByName(text);
        if (results.isEmpty()) {
            out.println("No laureates found for \"" + text + "\".");
            return;
        }
        out.println("Found: " + results.size());
        for (PrizeCollection.SearchResult result : results) {
            printLaureate(result.getYear(), result.getLaureate());
        }
    }

    private void printLaureate(int year, Laureate laureate) {
        out.println();
        out.println(laureate.getName() + " (" + laureate.getLifespan() + ")");
        out.println("  Year:     " + year);
        out.println("  Country:  " + laureate.getCountries());
        out.println("  Language: " + laureate.getLanguages());
        out.println("  Genres:   " + String.join(", ", laureate.getGenres()));
        out.println("  Citation: " + laureate.getCitation());
    }

    /** Returns the trimmed answer, or null if there is no more input. */
    private String ask(String question) {
        out.print(question);
        out.flush();
        return in.hasNextLine() ? in.nextLine().trim() : null;
    }
}
