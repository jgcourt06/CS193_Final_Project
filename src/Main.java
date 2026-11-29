import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;

public class Main {
    private static final String FILE_NAME = "Journal.txt";

    public static void main(String[] args) {
        IO.println("Welcome to the stargazing journal!");

        try {
            String cloudCoverage = IO.readln("Enter the cloud coverage percent as a number, without the percent sign:\n").trim();
            while (!cloudCvgIsDigit(cloudCoverage)) {
                IO.println("Error! Enter cloud coverage as a number without percent sign:\n");
                cloudCoverage = IO.readln().trim();
            }

            String primaryEquipment = IO.readln("Enter the main piece of equipment you used:\n").trim();

            String sessionGoal = IO.readln("Were you mainly looking for stars, constellations, or shooting stars?\n").trim();
            while (!(sessionGoal.equalsIgnoreCase("stars")
                    || sessionGoal.equalsIgnoreCase("constellations")
                    || sessionGoal.equalsIgnoreCase("shooting stars"))) {
                IO.println("Error! Please enter stars, constellations, or shooting stars.");
                sessionGoal = IO.readln("Were you mainly looking for stars, constellations, or shooting stars?\n").trim();
            }

            ArrayList<String> entries = new ArrayList<>();
            File journalFile = new File(FILE_NAME);

            // Step 1: Read existing entries BEFORE opening the file for writing
            if (journalFile.exists()) {
                try (BufferedReader br = new BufferedReader(new FileReader(journalFile))) {
                    String entryLine = br.readLine();
                    while (entryLine != null) {
                        entries.add(entryLine);
                        entryLine = br.readLine();
                    }
                }
            }

            // Step 2: Keep at most the 19 oldest entries so adding 1 stays at 20 max
            while (entries.size() >= 20) {
                entries.remove(0);
            }
            entries.add(cloudCoverage + "," + primaryEquipment + "," + sessionGoal);

            // Step 3: Write the full updated list back to Journal.txt
            try (PrintWriter pw = new PrintWriter(new FileOutputStream(journalFile, false))) {
                for (int i = 0; i < entries.size(); i++) {
                    pw.println(entries.get(i));
                }
            }

            IO.println("Saved entry to " + journalFile.getAbsolutePath());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static boolean cloudCvgIsDigit(String cloudCvg) {
        if (cloudCvg == null || cloudCvg.isEmpty()) {
            return false;
        }
        for (int i = 0; i < cloudCvg.length(); i++) {
            if (!Character.isDigit(cloudCvg.charAt(i))) {
                return false;
            }
        }
        return true;
    }
}