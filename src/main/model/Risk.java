package model;

import persistence.Writable;

import org.json.JSONObject;

/**
 * A single project risk entry.
 * Stores fields for details (title, category), risk factors (likelihood, impact),
 * and a status (OPEN or CLOSED). The priority score is computed as likelihood * impact.
 */
public class Risk implements Writable {

    private int id;
    private String title;
    private String category;
    private int likelihood;
    private int impact;
    private RiskStatus status;

    // REQUIRES: id > 0; title is not null; category is not null; likelihood in [1, 5]; impact in [1, 5]
    // EFFECTS: constructs a risk entry with given id/title/category/likelihood/impact and status
    public Risk(int id, String title, String category, int likelihood, int impact) {
        if (id <= 0) {
            throw new IllegalArgumentException("id must be > 0");
        }
        if (title == null) {
            throw new IllegalArgumentException("title cannot be null");
        }
        if (category == null) {
            throw new IllegalArgumentException("category cannot be null");
        }
        
        this.id = id;
        this.title = title;
        this.category = category;

        setLikelihood(likelihood);
        setImpact(impact);
        
        this.status = RiskStatus.OPEN;
    }

    // EFFECTS: returns this risk's unique id
    public int getId() {
        return id;
    }

    // EFFECTS: returns this risk's title
    public String getTitle() {
        return title;
    }

    // EFFECTS: returns this risk's category
    public String getCategory() {
        return category;
    }

    // EFFECTS: returns this risk's likelihood (1 to 5)
    public int getLikelihood() {
        return likelihood;
    }

    // EFFECTS: returns this risk's impact (1 to 5)
    public int getImpact() {
        return impact;
    }

    // EFFECTS: return this risk's status (OPEN or CLOSED)
    public RiskStatus getStatus() {
        return status;
    }

    // EFFECTS: returns likelihood * impact
    public int getScore() {
        return likelihood * impact;
    }

    // REQUIRES: likelihood is in [1, 5]
    // MODIFIES: this
    // EFFECTS: sets this risk's likelihood to given value
    public void setLikelihood(int likelihood) {
        if (likelihood < 1 || likelihood > 5) {
            throw new IllegalArgumentException("Likelihood must be 1 to 5");
        }
        this.likelihood = likelihood;
    }
    
    // REQUIRES: impact is in [1, 5]
    // MODIFIES: this
    // EFFECTS: sets this risk's impact to the given value
    public void setImpact(int impact) {
        if (impact < 1 || impact > 5) {
            throw new IllegalArgumentException("Impact must be 1 to 5");
        }
        this.impact = impact;
    }

    // MODIFIES: this
    // EFFECTS: sets status to CLOSED
    public void close() {
        status = RiskStatus.CLOSED;
    }

    // EFFECTS: returns a human readable single line summary of risk
    @Override
    public String toString() {
        return String.format(
            "ID %d | %s | Cat: %s | L=%d I=%d | Score=%d | %s",
            id, title, category, likelihood, impact, getScore(), status
        );
    }

    @Override
    public JSONObject toJson() {
        JSONObject json = new JSONObject();
        json.put("id", id);
        json.put("title", title);
        json.put("category", category);
        json.put("likelihood", likelihood);
        json.put("impact", impact);
        json.put("status", status);
        return json;
    }
}
