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
            Integer entryOrPredictions = Integer.parseInt(IO.readln("Would you like to 1) Make a new entry or 2) Get a new session prediction? (Enter number)\n"));
            while(entryOrPredictions != 1 && entryOrPredictions != 2) {
                IO.println("Error! Please enter number 1 or 2.\n");
                entryOrPredictions = Integer.parseInt(IO.readln());
            }
            if(entryOrPredictions == 1) {
                makeNewEntry();
            } else if(entryOrPredictions == 2) {
                makeSessionPrediction();
            }
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }
    }

    public static void makeNewEntry() {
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

            String deemedSuccessful = IO.readln("Would you say this stargazing session was successful? (Yes/No)\n");
            while(!(deemedSuccessful.equalsIgnoreCase("yes") || deemedSuccessful.equalsIgnoreCase("no"))) {
                IO.println("Error! Please enter yes or no.\n");
                deemedSuccessful = IO.readln();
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
            entries.add(cloudCoverage + "," + primaryEquipment + "," + sessionGoal + "," + deemedSuccessful);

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

    public static void makeSessionPrediction() {
        try (BufferedReader br = new BufferedReader(new FileReader("Journal.txt")); PrintWriter pw = new PrintWriter("equipmentRanking.txt")) {
                String newGoal = IO.readln("What are you trying to see this stargazing session? Stars, constellations, or shooting stars?");
                while(!(newGoal.equalsIgnoreCase("stars") || newGoal.equalsIgnoreCase("constellations") || newGoal.equalsIgnoreCase("shooting stars"))) {
                    IO.println("Error! Please enter stars, constellations, or shooting stars.\n");
                    newGoal = IO.readln();
                }
                String line = br.readLine();
                ArrayList<String> equipment = new ArrayList<>();
                ArrayList<Integer> totals = new ArrayList<>();
                ArrayList<Integer> timesEquipmentWasSuccessful = new ArrayList<>();
                while(line != null) {
                    String[] currentEntryLine = line.split(",");
                    if(currentEntryLine[2].equalsIgnoreCase(newGoal)) {
                        if((newGoal.equalsIgnoreCase("stars") && Integer.parseInt(currentEntryLine[0]) <= 50) ||
                                (newGoal.equalsIgnoreCase("constellations") && Integer.parseInt(currentEntryLine[0]) <= 30) ||
                                (newGoal.equalsIgnoreCase("shooting stars") && Integer.parseInt(currentEntryLine[0]) >= 40)) {
                            boolean isUniqueEquipment = true;
                            for (int i = 0; i < equipment.size(); i++) {
                                if ((equipment.get(i).equalsIgnoreCase(currentEntryLine[1]))) {
                                    isUniqueEquipment = false;
                                    totals.set(i, totals.get(i) + 1);
                                    if (currentEntryLine[3].equalsIgnoreCase("yes")) {
                                        timesEquipmentWasSuccessful.set(i, timesEquipmentWasSuccessful.get(i) + 1);
                                    }
                                }

                            }
                            if (isUniqueEquipment) {
                                equipment.add(currentEntryLine[1]);
                                totals.add(1);
                                if (currentEntryLine[3].equalsIgnoreCase("yes")) {
                                    timesEquipmentWasSuccessful.add(1);
                                } else {
                                    timesEquipmentWasSuccessful.add(0);
                                }
                            }
                        }

                    }
                    line = br.readLine();
                }
                ArrayList<Double> successRates = new ArrayList<>();
                for (int i=0; i<equipment.size(); i++) {
                    int total = totals.get(i);
                    int successes = timesEquipmentWasSuccessful.get(i);
                    double rate = (total > 0) ? ((double) successes / total) * 100.0 : 0.0;
                    successRates.add(rate);
                }

                for (int i=0; i<successRates.size()-1; i++) {
                    int bestIdx = i;
                    for (int j = i+1; j<successRates.size(); j++) {
                        if (successRates.get(j)>successRates.get(bestIdx)) {
                            bestIdx = j;
                        }
                    }
                    if (bestIdx != i) {
                        double tempRate = successRates.get(i);
                        successRates.set(i, successRates.get(bestIdx));
                        successRates.set(bestIdx, tempRate);

                        String tempEquip = equipment.get(i);
                        equipment.set(i, equipment.get(bestIdx));
                        equipment.set(bestIdx, tempEquip);

                        int tempTotal = totals.get(i);
                        totals.set(i, totals.get(bestIdx));
                        totals.set(bestIdx, tempTotal);

                        int tempSuccess = timesEquipmentWasSuccessful.get(i);
                        timesEquipmentWasSuccessful.set(i, timesEquipmentWasSuccessful.get(bestIdx));
                        timesEquipmentWasSuccessful.set(bestIdx, tempSuccess);
                    }
                }

                if (equipment.isEmpty()) {
                    pw.println("No matching sessions found for goal: " + newGoal);
                } else {
                    for (int i=0; i<equipment.size(); i++) {
                        pw.println(equipment.get(i));
                    }
                }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}