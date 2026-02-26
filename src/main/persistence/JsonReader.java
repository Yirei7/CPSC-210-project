package persistence;

import model.Risk;
import model.RiskRegister;
import model.RiskStatus;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.stream.Stream;

import org.json.*;

// Citation:
// Adapted from CPSC 210's JSONSERIALIZATIONDEMO project's JsonReader.java
// Accessed 2026-02-26 via GitHub
// Modifications: renamed classes, reconfigured implementation to fit RiskRegister

// Represents a reader that reads risk register from JSON data stored in file
public class JsonReader {
    private String source;

    // EFFECTS: constructs reader to read from source file
    public JsonReader() {
    }

    // EFFECTS: reads risk register from file and returns it;
    // throws IOException if an error occurs reading data from file
    public RiskRegister read() throws IOException {
        return null;
    }

    // EFFECTS: reads source file as string and returns it
    private String readFile() throws IOException {
        return "";
    }

    // EFFECTS: parses risk register from JSON object and returns it
    private RiskRegister parseRiskRegister(JSONObject jsonObject) {
        return null;
    }

    // MODIFIES: rr
    // EFFECTS: parses risks from JSON object and adds them to workroom
    private void addRisks() {
    }

    // MODIFIES: rr
    // EFFECTS: parses risk from JSON object and adds it to workroom
    private void addRisk() {
    }
}
