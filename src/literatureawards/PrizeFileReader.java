package literatureawards;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Turns the text file into a list of LiteraturePrize objects. */
public class PrizeFileReader {

    private static final String SEPARATOR = "-----";
    private static final String NOT_AWARDED = "Not awarded";
    private static final int LINES_PER_LAUREATE = 3;

    public List<LiteraturePrize> read(Path file) throws IOException {
        return parse(Files.readAllLines(file, StandardCharsets.UTF_8));
    }

    /** Collects lines into blocks. Each block ends with a separator line. */
    List<LiteraturePrize> parse(List<String> lines) {
        List<LiteraturePrize> prizes = new ArrayList<>();
        List<String> block = new ArrayList<>();

        for (String rawLine : lines) {
            String line = rawLine.trim();
            if (line.equals(SEPARATOR)) {
                if (!block.isEmpty()) {
                    prizes.add(parseBlock(block));
                    block.clear();
                }
            } else if (!line.isEmpty()) {
                block.add(line);
            }
        }
        if (!block.isEmpty()) {
            prizes.add(parseBlock(block));
        }
        return prizes;
    }

    private LiteraturePrize parseBlock(List<String> block) {
        int year = parseYear(block.get(0));
        List<String> details = block.subList(1, block.size());
        List<Laureate> laureates = new ArrayList<>();

        if (details.size() == 1 && details.get(0).equalsIgnoreCase(NOT_AWARDED)) {
            return new LiteraturePrize(year, laureates);
        }
        if (details.isEmpty() || details.size() % LINES_PER_LAUREATE != 0) {
            throw new IllegalArgumentException("Incomplete entry for year " + year);
        }
        for (int i = 0; i < details.size(); i += LINES_PER_LAUREATE) {
            laureates.add(parseLaureate(details.get(i), details.get(i + 1), details.get(i + 2)));
        }
        return new LiteraturePrize(year, laureates);
    }

    private int parseYear(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Expected a year but found: " + text, e);
        }
    }

    /** The first line looks like: Name (birth-death)|Country|Language */
    private Laureate parseLaureate(String personLine, String citation, String genreLine) {
        String[] parts = personLine.split("\\|");
        int open = parts[0].lastIndexOf('(');
        int close = parts[0].lastIndexOf(')');
        if (parts.length != 3 || open < 0 || close < open) {
            throw new IllegalArgumentException("Cannot read laureate: " + personLine);
        }
        return new Laureate(
                parts[0].substring(0, open).trim(),
                parts[0].substring(open + 1, close).trim(),
                String.join(", ", splitByComma(parts[1])),
                String.join(", ", splitByComma(parts[2])),
                citation,
                splitByComma(genreLine));
    }

    private List<String> splitByComma(String text) {
        List<String> values = new ArrayList<>();
        for (String value : text.split(",")) {
            values.add(value.trim());
        }
        return values;
    }
}
