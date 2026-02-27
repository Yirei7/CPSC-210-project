package persistence;
import model.RiskRegister;
import org.json.JSONObject;


import java.io.*;

// Citation:
// Adapted from CPSC 210's JSONSERIALIZATIONDEMO project's JsonWriter.java
// Accessed 2026-02-26 via GitHub
// Modifications: renamed classes, reconfigured implementation to fit RiskRegister

// Represents a writer that writes JSON representation of risk register to file
public class JsonWriter {

    // EFFECTS: constructs writer to write to destination file
    public JsonWriter() {
        // stub
    }

    // MODIFIES: this
    // EFFECTS: opens writer; throws FileNotFoundException if destination file cannot
    // be opened for writing
    public void open() throws FileNotFoundException {
        // stub
    }

    // MODIFIES: this
    // EFFECTS: writes JSON representation of risk register to file
    public void write() {
        //stub
    }

    // MODIFIES: this
    // EFFECTS: closes writer
    public void close() {
        // stub
    }

    // MODIFIES: this
    // EFFECTS: writes string to file
    private void saveToFile() {
        // stub
    }
}
