package literatureawards;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Scanner;

/** Starts the program: loads the data once, then opens the menu. */
public class Main {

    private static final Path DATA_FILE = Paths.get("literature-prizes.txt");

    public static void main(String[] args) {
        PrizeCollection prizes;
        try {
            prizes = new PrizeCollection(new PrizeFileReader().read(DATA_FILE));
        } catch (IOException e) {
            System.err.println("Could not read " + DATA_FILE.toAbsolutePath());
            System.err.println("Run the program from the project folder.");
            System.exit(1);
            return;
        } catch (IllegalArgumentException e) {
            System.err.println("Problem in " + DATA_FILE + ": " + e.getMessage());
            System.exit(1);
            return;
        }
        new Menu(prizes, new Scanner(System.in), System.out).run();
    }
}
