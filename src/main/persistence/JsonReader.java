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
    public JsonReader(String source) {
        this.source = source;
    }

    // EFFECTS: reads risk register from file and returns it;
    // throws IOException if an error occurs reading data from file
    public RiskRegister read() throws IOException {
        String jsonData = readFile(source);
        JSONObject jsonObject = new JSONObject(jsonData);
        return parseRiskRegister(jsonObject);
    }

    // EFFECTS: reads source file as string and returns it
    private String readFile(String source) throws IOException {
        StringBuilder contentBuilder = new StringBuilder();

        try (Stream<String> stream = Files.lines(Paths.get(source), StandardCharsets.UTF_8)) {
            stream.forEach(s -> contentBuilder.append(s));
        }

        return contentBuilder.toString();
    }

    // EFFECTS: parses risk register from JSON object and returns it
    private RiskRegister parseRiskRegister(JSONObject jsonObject) {
        String name = jsonObject.getString("name");
        RiskRegister rr = new RiskRegister(name);
        addRisks(rr, jsonObject);
        return rr;
    }

    // MODIFIES: rr
    // EFFECTS: parses risks from JSON object and adds them to risk register
    private void addRisks(RiskRegister rr, JSONObject jsonObject) {
        JSONArray jsonArray = jsonObject.getJSONArray("risks");
        for (Object json : jsonArray) {
            JSONObject nextRisk = (JSONObject) json;
            addRisk(rr, nextRisk);
        }
    }

    // MODIFIES: rr
    // EFFECTS: parses risk from JSON object and adds it to risk register
    private void addRisk(RiskRegister rr, JSONObject jsonObject) {
        String title = jsonObject.getString("title");
        String category = jsonObject.getString("category");
        int likelihood = jsonObject.getInt("likelihood");
        int impact = jsonObject.getInt("impact");

        rr.addRisk(title, category, likelihood, impact);
    }
}
