package model;

import java.util.ArrayList;
import java.util.List;
import persistence.Writable;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * A collection of risks for a single project.
 * Supports adding risks, listing open risks sorted by priority, updating risk factors,
 * and closing risks so they no longer appear in the open list.
 */
public class RiskRegister implements Writable {

    private List<Risk> risks;
    private int nextId;
    private String name;

    // EFFECTS: constructs empty register (list of risks) with name and nextId set to 1
    public RiskRegister(String name) {
        this.name = name;
        risks = new ArrayList<>();
        nextId = 1;
    }

    // EFFECTS: constructs empty register with name and nextId set to startingId
    public RiskRegister(String name, int startingId) {
        this.name = name;
        if (startingId < 1) {
            throw new IllegalArgumentException("startingId must be >= 1");
        }
        risks = new ArrayList<>();
        nextId = startingId;
    }



    // REQUIRES: title is not null; category is not null; likelihood in [1, 5]; impact in [1, 5]
    // MODIFIES: this
    // EFFECTS: creates a new risk with a fresh id, adds it to the register, increments nextId,
    //          and returns the created risk
    //          Also, it logs this as an event
    public Risk addRisk(String title, String category, int likelihood, int impact) {
        if (title == null) {
            throw new IllegalArgumentException("title cannot be null");
        }
        if (category == null) {
            throw new IllegalArgumentException("category cannot be null");
        }
        
        Risk r = new Risk(nextId, title, category, likelihood, impact);
        nextId++;

        risks.add(r);

        EventLog.getInstance().logEvent(new Event("Risk added to risk register."));

        return r;
    }

    // EFFECTS: returns the risk with matching id, or null if no such risk exists
    public Risk findById(int id) {
        for (Risk r : risks) {
            if (r.getId() == id) {
                return r;
            }
        }
        return null;
    }

    // REQUIRES: likelihood in [1, 5]; impact in [1, 5]
    // MODIFIES: this
    // EFFECTS: if an OPEN risk with the given id exists, updates its likelihood and impact
    //          and returns true;
    //          otherwise returns false and makes no changes
    //          Also, it logs this as an event
    public boolean updateRisk(int id, int likelihood, int impact) {
        Risk r = findById(id);
        if (r == null) {
            return false;
        }
        if (r.getStatus() == RiskStatus.CLOSED) {
            return false;
        }

        r.setImpact(impact);
        r.setLikelihood(likelihood);

        EventLog.getInstance().logEvent(new Event(
                "Updated risk ID " + id + " with likelihood " + likelihood
                    + " and impact " + impact + "."));

        return true;
    }

    // MODIFIES: this
    // EFFECTS: if an OPEN risk with the given id exists, sets its status to CLOSED and
    //          returns true;
    //          otherwise returns false and makes no changes
    //          Also, it logs this as an event
    public boolean closeRisk(int id) {
        Risk r = findById(id);
        if (r == null) {
            return false;
        }
        if (r.getStatus() == RiskStatus.CLOSED) {
            return false;
        }

        r.close();

        EventLog.getInstance().logEvent(new Event("Closed risk ID " + id + "."));

        return true;
    }

    // EFFECTS: returns a new list containing only OPEN risks
    public List<Risk> getOpenRisks() {
        List<Risk> open = new ArrayList<>();

        for (Risk r : risks) {
            if (r.getStatus() == RiskStatus.OPEN) {
                open.add(r);
            }
        }

        return open;
    }

    // EFFECTS: returns all open risks and logs viewing of open risks in register.
    public List<Risk> viewOpenRisks() {
        List<Risk> open = getOpenRisks();

        EventLog.getInstance().logEvent(new Event("Viewed open risks in risk register."));

        return open;
    }


    // EFFECTS: returns a new list containing all risks currently stored in the register
    public List<Risk> getAllRisks() {
        return new ArrayList<>(risks);
    } 

    // EFFECTS: returns name of risk register
    public String getName() {
        return name;
    }

    @Override
    public JSONObject toJson() {
        JSONObject json = new JSONObject();
        json.put("name", name);
        json.put("risks", risksToJson());
        return json;
    }

    // EFFECTS: returns things in this workroom as a JSON array
    private JSONArray risksToJson() {
        JSONArray jsonArray = new JSONArray();

        for (Risk r : risks) {
            jsonArray.put(r.toJson());
        }

        return jsonArray;
    }

    // REQUIRES: removed risk exists
    // MODIFIES: this
    // EFFECTS: removes risk with corresponding id and returns that risk
    //          Also, it logs this as an event
    public Risk removeRisk(int id) {
        Risk r = findById(id);
        if (r == null) {
            throw new IllegalArgumentException("No risk with id " + id);
        }
        risks.remove(r);

        EventLog.getInstance().logEvent(new Event("Risk removed from risk register."));

        return r;
    }
}
