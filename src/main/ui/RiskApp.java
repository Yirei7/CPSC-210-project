package ui;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;
import java.util.Scanner;

import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;
import persistence.JsonReader;
import persistence.JsonWriter;

import model.Risk;
import model.RiskRegister;

/**
 * Console UI for Risk Register.
 */
@ExcludeFromJacocoGeneratedReport
public class RiskApp {

    private RiskRegister register;
    private Scanner scanner;
    private JsonWriter jsonWriter;
    private JsonReader jsonReader;
    private static final String JSON_STORE = "./data/riskregister.json";
    
    // EFFECTS: runs risk application
    public RiskApp() {
        register = new RiskRegister("First Register");
        scanner = new Scanner(System.in);
        jsonWriter = new JsonWriter(JSON_STORE);
        jsonReader = new JsonReader(JSON_STORE);
        runApp();
    }

    // MODIFIES: this
    // EFFECTS: runs the main menu loop until the user exits, then closes the scanner
    private void runApp() {
        boolean keepGoing = true;

        while (keepGoing) {
            int choice = promptForMenuChoice();
            keepGoing = handleMenuChoice(choice);
        }

        scanner.close();
    }

    // EFFECTS: prints the menu and returns the user's chosen integer option
    private int promptForMenuChoice() {
        printMenu();
        return readInt("Choose: ");
    }

    // MODIFIES: this
    // EFFECTS: executes the action for the given choice
    //          returns false only when the user chooses to exit
    private boolean handleMenuChoice(int choice) {
        if (choice == 1) {
            addRisk();
        } else if (choice == 2) {
            listOpenRisks();
        } else if (choice == 3) {
            updateRisk();
        } else if (choice == 4) {
            closeRisk();
        } else if (choice == 5) {
            removeRisk();
        } else if (choice == 6) {
            saveRiskRegister();
        } else if (choice == 7) {
            loadRiskRegister();
        } else if (choice == 8) {
            System.out.println("Seeya later!");
            return false;
        } else {
            System.out.println("Invalid choice.");
        }

        return true;
    }

    // EFFECTS: prints menu options
    private void printMenu() {
        System.out.println();
        System.out.println("Risk Register");
        System.out.println("1) Add risk");
        System.out.println("2) List open risks");
        System.out.println("3) Update risk likelihood and impact");
        System.out.println("4) Close risk");
        System.out.println("5) Remove risk");
        System.out.println("6) Save list of risks to file");
        System.out.println("7) Load list of risks from file");
        System.out.println("8) Exit");
    }

    // MODIFIES: this
    // EFFECTS: prompts user for risk info and adds a risk to the register
    private void addRisk() {
        System.out.println("Title: ");
        String title = scanner.nextLine().trim();

        System.out.println("Category: ");
        String category = scanner.nextLine().trim();

        int likelihood = readInt("Likelihood (1 to 5): ");
        int impact = readInt("Impact (1 to 5): ");

        try {
            Risk r = register.addRisk(title, category, likelihood, impact);
            System.out.println("Added: " + r);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // EFFECTS: prints all open risks (in insertion order)
    private void listOpenRisks() {
        List<Risk> open = register.getOpenRisks();

        if (open.isEmpty()) {
            System.out.println("No open risks.");
            return;
        }

        for (Risk r : open) {
            System.out.println(r);
        }
    }

    // MODIFIES: this
    // EFFECTS: prompts for id and new likelihood/impact and updates the risk if possible
    private void updateRisk() {
        int id = readInt("Risk ID: ");
        int likelihood = readInt("New likelihood (1 to 5): ");
        int impact = readInt("New impact (1 to 5): ");

        try {
            boolean ok = register.updateRisk(id, likelihood, impact);
            if (ok) {
                System.out.println("Updated.");
            } else {
                System.out.println("Not found, or already closed.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // MODIFIES: this
    // EFFECTS: prompts for id and closes the risk if possible
    private void closeRisk() {
        int id = readInt("Risk ID to close: ");
        boolean ok = register.closeRisk(id);

        if (ok) {
            System.out.println("Closed.");
        } else {
            System.out.println("Not found, or already closed.");
        }
    }

    // MODIFIES: System.in, System.out
    // EFFECTS: prints prompt, reads an integer, reprompts until valid, and returns it
    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = scanner.nextLine().trim();

            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.println("Please enter an integer.");
            }
        }
    }

    // EFFECTS: saves the risk register to file
    private void saveRiskRegister() {
        try {
            jsonWriter.open();
            jsonWriter.write(register);
            jsonWriter.close();
            System.out.println("Saved " + register.getName() + " to " + JSON_STORE);
        } catch (FileNotFoundException e) {
            System.out.println("Unable to write to file: " + JSON_STORE);
        }
    }

    // MODIFIES: this
    // EFFECTS: loads risk register from file
    private void loadRiskRegister() {
        try {
            register = jsonReader.read();
            System.out.println("Loaded " + register.getName() + " from " + JSON_STORE);
        } catch (IOException e) {
            System.out.println("Unable to read from file: " + JSON_STORE);
        }
    }

    // MODIFIES: this
    // EFFECTS: removes risk from risk register
    private void removeRisk() {
        int id = readInt("ID: ");

        try {
            Risk r = register.removeRisk(id);
            System.out.println("Removed: " + r);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
