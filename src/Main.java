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
            int entryOrPredictions = Integer.parseInt(IO.readln("Would you like to 1) Make a new entry or 2) Get a new session prediction? (Enter number)\n"));
            while(entryOrPredictions != 1 && entryOrPredictions != 2) {
                IO.println("Error! Please enter number 1 or 2.\n");
                entryOrPredictions = Integer.parseInt(IO.readln());
            }
            if(entryOrPredictions == 1) {
                makeNewEntry();
            } else {
                makeSessionPrediction();
            }
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }
    }

    public static void makeNewEntry() {
        try {
            //Prompting user for session info for entry. Checks for valid input
            String cloudCoverage = IO.readln("Enter the cloud coverage percent as a number, without the percent sign:\n").trim();
            while (!cloudCvgIsDigit(cloudCoverage) || (Integer.parseInt(cloudCoverage) < 0 || Integer.parseInt(cloudCoverage) > 100)) {
                if(cloudCvgIsDigit(cloudCoverage)) {
                    IO.println("Error! Please enter a number between 0 and 100.");
                    cloudCoverage = IO.readln().trim();
                } else {
                    IO.println("Error! Enter cloud coverage as a number without percent sign:\n");
                    cloudCoverage = IO.readln().trim();
                }
            }

            String primaryEquipment = IO.readln("Enter the main piece of equipment you used:\n").trim();
            while(primaryEquipment.isEmpty() || primaryEquipment.equals(" ")) {
                IO.println("Error! Please enter a valid piece of equipment's name.\n");
                primaryEquipment = IO.readln();
            }

            String sessionGoal = IO.readln("Were you mainly looking for stars, constellations, or shooting stars?\n").trim();
            while (!(sessionGoal.equalsIgnoreCase("stars")
                    || sessionGoal.equalsIgnoreCase("constellations")
                    || sessionGoal.equalsIgnoreCase("shooting stars"))) {
                IO.println("Error! Please enter stars, constellations, or shooting stars.");
                sessionGoal = IO.readln("Were you mainly looking for stars, constellations, or shooting stars?\n").trim();
            }

            /* Seeing if a session was deemed successful, because that makes a bias in later equipment calculations to
            favor more the equipment that satisfied the user, rather than just on raw facts and stats about times,
            amount of stars or constellations or shooting stars seen, on public opinions on equipment, etc. This makes
            it easier to code and calculate, and will most likely provide results the user will be happier with. */
            String deemedSuccessful = IO.readln("Would you say this stargazing session was successful? (Yes/No)\n");
            while(!(deemedSuccessful.equalsIgnoreCase("yes") || deemedSuccessful.equalsIgnoreCase("no"))) {
                IO.println("Error! Please enter yes or no.\n");
                deemedSuccessful = IO.readln();
            }

            ArrayList<String> entries = new ArrayList<>();
            File journalFile = new File(FILE_NAME);

            /* Reading the journal file each line and adding each line of entries to the entries ArrayList to allow
            me to check the amount of entries in the journal */
            if (journalFile.exists()) {
                try (BufferedReader br = new BufferedReader(new FileReader(journalFile))) {
                    String entryLine = br.readLine();
                    while (entryLine != null) {
                        entries.add(entryLine);
                        entryLine = br.readLine();
                    }
                }
            }

            /* Checks if amount of entries is over 20, then removes oldest entries until the amount of entries doesn't
            exceed 20, if amount was over 20 to start */
            while (entries.size() >= 20) {
                entries.removeFirst();
            }
            entries.add(cloudCoverage + "," + primaryEquipment + "," + sessionGoal + "," + deemedSuccessful);

            //Printing all entries back to Journal file, after removing oldest entry
            try (PrintWriter pw = new PrintWriter(new FileOutputStream("Journal.txt", false))) {
                for(int i=0; i<entries.size(); i++) {
                    pw.println(entries.get(i));
                }
            } catch (IOException e) {
                e.printStackTrace();
            }

            IO.println("Saved entry to " + journalFile.getAbsolutePath());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    //Checks that cloud coverage is a digit to eliminate repeated code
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

    /* This method takes what the user's goal for the new stargazing session is, and the cloud coverage during the
    session, and calculates what equipment has been best in the past for that specific goal, and ensures there will even
    be enough clear sky for the session and specific goals */
    public static void makeSessionPrediction() {
        try (BufferedReader br = new BufferedReader(new FileReader("Journal.txt")); PrintWriter pw = new PrintWriter(new FileOutputStream("equipmentRanking.txt", false))) {
                String newGoal = IO.readln("What are you trying to see this stargazing session? Stars, constellations, or shooting stars?").trim();
                while(!(newGoal.equalsIgnoreCase("stars") || newGoal.equalsIgnoreCase("constellations") || newGoal.equalsIgnoreCase("shooting stars"))) {
                    IO.println("Error! Please enter stars, constellations, or shooting stars.\n");
                    newGoal = IO.readln().trim();
                }
                String cloudCoverInput = IO.readln("What is the cloud cover for this stargazing session?\n").trim();
                while (!cloudCvgIsDigit(cloudCoverInput)
                        || Integer.parseInt(cloudCoverInput) < 0
                        || Integer.parseInt(cloudCoverInput) > 100) {
                    if (cloudCvgIsDigit(cloudCoverInput)) {
                        IO.println("Error! Please enter a number between 0 and 100.");
                    } else {
                        IO.println("Error! Enter cloud cover as a number without percent sign:");
                    }
                    cloudCoverInput = IO.readln().trim();
                }
                int newSessionCloudCover = Integer.parseInt(cloudCoverInput);
                String line = br.readLine();
                ArrayList<String> equipment = new ArrayList<>();
                ArrayList<Integer> totals = new ArrayList<>();
                ArrayList<Integer> timesEquipmentWasSuccessful = new ArrayList<>();

                /* Running through whole journal file and seeing what equipment there is, what was repeated, and
                checking what was deemed successful and what was not, then noting that all in their respective
                ArrayLists, indexes of totals and timesEquipmentWasUsed matches to the index of it's equipments */
                while(line != null) {
                    String[] currentEntryLine = line.split(",");
                    if(currentEntryLine[2].equalsIgnoreCase(newGoal)) {
                        if((newGoal.equalsIgnoreCase("stars") && Integer.parseInt(currentEntryLine[0]) <= 50) ||
                                (newGoal.equalsIgnoreCase("constellations") && Integer.parseInt(currentEntryLine[0]) <= 30) ||
                                (newGoal.equalsIgnoreCase("shooting stars") && Integer.parseInt(currentEntryLine[0]) <= 40)) {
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

                /* Calculating success rates for each type of equipment using the previously initialized and filled
                ArrayLists on total amount of times the equipment was used and amount of times it was deemed successful.
                I then print the equipment in order from the highest percent of success to the lowest percent into the
                equipmentRanking,txt file */
                ArrayList<Double> successRates = new ArrayList<>();
                for(int i=0; i<equipment.size(); i++) {
                    int total = totals.get(i);
                    int successes = timesEquipmentWasSuccessful.get(i);
                    double rate = (total > 0) ? ((double) successes / total) * 100.0 : 0.0;
                    successRates.add(rate);
                }

                for(int i=0; i<successRates.size()-1; i++) {
                    int bestIdx = i;
                    for(int j = i+1; j<successRates.size(); j++) {
                        if(successRates.get(j)>successRates.get(bestIdx)) {
                            bestIdx = j;
                        }
                    }
                    if(bestIdx != i) {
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

                if(equipment.isEmpty()) {
                    pw.println("No matching sessions found for goal: " + newGoal);
                } else {
                    for(int i=0; i<equipment.size(); i++) {
                        pw.println(equipment.get(i));
                    }
                }
                pw.close();

                BufferedReader equipmentReader = new BufferedReader(new FileReader("equipmentRanking.txt"));
                String equipmentLine = equipmentReader.readLine();
            /* Checking cloud cover user entered and users desired goal to ensure that there isn't too much cloud coverage
            for user to see what they want to see and printing out results and recommendations */
            if((newGoal.equalsIgnoreCase("stars") && newSessionCloudCover <= 50) ||
                    (newGoal.equalsIgnoreCase("constellations") && newSessionCloudCover <= 30) ||
                    (newGoal.equalsIgnoreCase("shooting stars") && newSessionCloudCover <= 40)) {
                if (equipment.isEmpty()) {
                    IO.println("No past sessions matched your goal and cloud-cover filter for " + newGoal + ".");
                } else {
                    int limit = Math.min(3, equipment.size());
                    IO.println("For the best results in looking for " + newGoal + ", these are your top " + limit + " option(s) of equipment, in order:");
                    for (int i = 0; i < limit; i++) {
                        IO.println((i + 1) + ": " + equipment.get(i));
                    }
                }
            } else {
                int cloudCoverMaximum = 0;
                if(newGoal.equalsIgnoreCase("stars")) {
                    cloudCoverMaximum = 50;
                } else if(newGoal.equalsIgnoreCase("constellations")) {
                    cloudCoverMaximum = 30;
                } else if(newGoal.equalsIgnoreCase("shooting stars")) {
                    cloudCoverMaximum = 40;
                }
                IO.println("Sorry! Your cloud cover of " + newSessionCloudCover + " to try to see " + newGoal + " is above the recommended maximum of " + cloudCoverMaximum + " to view " + newGoal + ".");
            }
            equipmentReader.close();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}