package model;

import java.util.ArrayList;
import java.util.List;

/**
 * A collection of risks for a single project.
 * Supports adding risks, listing open risks sorted by priority, updating risk factors,
 * and closing risks so they no longer appear in the open list.
 */
public class RiskRegister {

    // EFFECTS: constructs empty register with nextId set to 1
    public RiskRegister() {
        // stub
    }

    

    // REQUIRES: title is not null; category is not null; likelihood in [1, 5]; impact in [1, 5]
    // MODIFIES: this
    // EFFECTS: creates a new risk with a fresh id, adds it to the register, increments nextId,
    //          and returns the created risk
    public Risk addRisk(String title, String category, int likelihood, int impact) {
        return null;
    }

    // EFFECTS: returns the risk with matching id, or null if no such risk exists
    public Risk findById(int id) {
        return null;
    }

    // REQUIRES: likelihood in [1, 5]; impact in [1, 5]
    // MODIFIES: this
    // EFFECTS: if an OPEN risk with the given id exists, updates its likelihood and impact
    //          and returns true;
    //          otherwise returns false and makes no changes
    public boolean updateRisk(int id, int likelihood, int impact) {
        return false;
    }

    // MODIFIES: this
    // EFFECTS: if an OPEN risk with the given id exists, sets its status to CLOSED and
    //          returns true;
    //          otherwise returns false and makes no changes
    public boolean closeRisk(int id) {
        return false;
    }

    // EFFECTS: returns a new list containing only OPEN risks sorted by priority
    public List<Risk> getOpenRisksSorted() {
        return null;
    }

    // EFFECTS: returns a new list containing all risks currently stored in the register
    public List<Risk> getAllRisks() {
        return null;
    } 
}
